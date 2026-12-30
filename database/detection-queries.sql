/*
 ============================================================
 CipherVault - Security Detection Queries
 ============================================================

 Database: MySQL
 Purpose: Security monitoring and audit log analysis

 Detection Rules:
 01. Repeated unauthenticated access
 02. Repeated failed login attempts
 03. Successful login following failed attempts
 04. Suspicious file download activity
 05. Suspicious file deletion activity

 The thresholds are intended for development and testing.
 Adjust them according to normal application activity.

 ============================================================
*/

USE ciphervault_db;


/* ==========================================================
   CONFIGURATION
   ========================================================== */

-- End of the investigation window

SET @as_of = NOW();

-- Beginning of the five-minute investigation window

SET @window_start = @as_of - INTERVAL 5 MINUTE;


/* ==========================================================
   RULE 01 - REPEATED UNAUTHENTICATED ACCESS
   ========================================================== */

SELECT
    ip_address,
    COUNT(*) AS unauthenticated_requests,
    MIN(event_time) AS first_attempt,
    MAX(event_time) AS last_attempt,

    TIMESTAMPDIFF(
        SECOND,
        MIN(event_time),
        MAX(event_time)
    ) AS duration_seconds

FROM activity_logs

WHERE event_time BETWEEN @window_start AND @as_of

AND status = 'FAILED'

AND action IN (
    'DASHBOARD_UNAUTHENTICATED',
    'UPLOAD_UNAUTHENTICATED',
    'DOWNLOAD_UNAUTHENTICATED',
    'DELETE_UNAUTHENTICATED'
)

GROUP BY ip_address

HAVING COUNT(*) >= 3;


/* ==========================================================
   RULE 02 - REPEATED FAILED LOGIN ATTEMPTS
   ========================================================== */

SELECT
    ip_address,
    COUNT(*) AS failed_attempts,
    MIN(event_time) AS first_attempt,
    MAX(event_time) AS last_attempt,

    TIMESTAMPDIFF(
        SECOND,
        MIN(event_time),
        MAX(event_time)
    ) AS duration_seconds

FROM activity_logs

WHERE event_time BETWEEN @window_start AND @as_of

AND action = 'LOGIN_REJECTED'

AND status = 'FAILED'

GROUP BY ip_address

HAVING COUNT(*) >= 3;


/* ==========================================================
   RULE 03 - SUCCESSFUL LOGIN FOLLOWING FAILED ATTEMPTS
   ========================================================== */

SELECT
    s.log_id,
    s.ip_address,
    s.user_id,
    COUNT(*) AS previous_failures,
    MIN(f.event_time) AS first_failure,
    MAX(f.event_time) AS last_failure,
    s.event_time AS successful_login

FROM activity_logs AS s

JOIN activity_logs AS f

    ON f.ip_address = s.ip_address

    AND f.event_time BETWEEN
        s.event_time - INTERVAL 5 MINUTE
        AND s.event_time

    AND f.log_id < s.log_id

WHERE s.action = 'LOGIN'

AND s.status = 'SUCCESS'

AND f.action = 'LOGIN_REJECTED'

AND f.status = 'FAILED'

AND s.event_time BETWEEN @window_start AND @as_of

GROUP BY
    s.log_id,
    s.ip_address,
    s.user_id,
    s.event_time

HAVING COUNT(*) >= 3

ORDER BY s.event_time DESC;


/* ==========================================================
   RULE 04 - SUSPICIOUS FILE DOWNLOAD ACTIVITY
   ========================================================== */

SELECT
    user_id,
    ip_address,
    COUNT(*) AS total_downloads,

    COUNT(DISTINCT file_reference)
        AS unique_files,

    MIN(event_time) AS first_download,
    MAX(event_time) AS last_download,

    TIMESTAMPDIFF(
        SECOND,
        MIN(event_time),
        MAX(event_time)
    ) AS duration_seconds

FROM activity_logs

WHERE event_time BETWEEN @window_start AND @as_of

AND action = 'DOWNLOAD'

AND status = 'SUCCESS'

GROUP BY
    user_id,
    ip_address

HAVING COUNT(*) >= 3;


/* ==========================================================
   RULE 05 - SUSPICIOUS FILE DELETION ACTIVITY
   ========================================================== */

SELECT
    user_id,
    ip_address,
    COUNT(*) AS total_deletions,

    COUNT(DISTINCT file_reference)
        AS unique_files_deleted,

    MIN(event_time) AS first_deletion,
    MAX(event_time) AS last_deletion,

    TIMESTAMPDIFF(
        SECOND,
        MIN(event_time),
        MAX(event_time)
    ) AS duration_seconds

FROM activity_logs

WHERE event_time BETWEEN @window_start AND @as_of

AND action = 'DELETE'

AND status = 'SUCCESS'

GROUP BY
    user_id,
    ip_address

HAVING COUNT(DISTINCT file_reference) >= 3;