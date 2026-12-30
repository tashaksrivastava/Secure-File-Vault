# CipherVault Security Logging and Monitoring

## Overview

CipherVault implements centralized security event logging
to support audit investigations, suspicious activity
detection and security monitoring.

The application records authentication events, file
operations and rejected requests in a dedicated MySQL
audit table.

## Security Objectives

- Maintain an audit trail of sensitive operations.
- Record successful and failed authentication attempts.
- Detect repeated unauthenticated access.
- Support investigation of unusual file activity.
- Preserve file references after deletion.
- Reduce exposure of sensitive information in logs.

## Logging Architecture

```text
Client Request
       |
       v
AuthenticationFilter
       |
       v
Application Servlet
       |
       v
Operation Result
       |
       v
AuthenticationFilter
       |
       v
ActivityLogDAO
       |
       v
MySQL activity_logs
```

Unauthenticated requests to protected endpoints are
logged directly by the authentication filter before
redirection to the login page.

Servlets provide operation results through request
attributes. The filter collects these results and
records the corresponding audit event.

## Audit Log Structure

| Column | Purpose |
|---|---|
| log_id | Unique audit event identifier |
| user_id | Authenticated user identifier when available |
| action | Security event or operation |
| status | SUCCESS or FAILED |
| ip_address | Request source address observed by the server |
| file_reference | Associated file identifier when available |
| event_time | Timestamp of the recorded event |

## Monitored Events

### Authentication Events

- LOGIN
- LOGIN_REJECTED
- LOGOUT
- REGISTER

### File Operations

- UPLOAD
- DOWNLOAD
- DELETE

### Rejected Requests

- DASHBOARD_UNAUTHENTICATED
- UPLOAD_UNAUTHENTICATED
- DOWNLOAD_UNAUTHENTICATED
- DELETE_UNAUTHENTICATED
- LOGOUT_FORBIDDEN
- DELETE_FORBIDDEN
- DELETE_METHOD_REJECTED

Additional failure events are generated according
to the operation and response status.

## Security Detection Rules

The following SQL queries support manual investigation
of suspicious activity.

| Rule | Detection condition | Window |
|---|---|---|
| Repeated unauthenticated access | 3 or more requests per IP | 5 minutes |
| Repeated failed logins | 3 or more failures per IP | 5 minutes |
| Login following failures | Successful login after 3 or more failures from the same IP | Previous 5 minutes |
| Unusual download activity | 3 or more downloads per user and IP | 5 minutes |
| Unusual deletion activity | 3 or more distinct files deleted per user and IP | 5 minutes |

These thresholds are intended for development testing.
Production thresholds should reflect normal usage
patterns and operational requirements.

## Investigation Procedure

1. Open MySQL Workbench using an authorized account
   with permission to read audit records.
2. Open `database/detection-queries.sql`.
3. Select the investigation time window.
4. Execute the configuration statements.
5. Execute the required detection queries.
6. Review matching events and surrounding activity.

## Sensitive Data Handling

The audit logging implementation excludes the following
information from its database records.

- Plaintext passwords
- Password hashes
- Encryption keys
- Keystore passwords
- CSRF tokens
- Session identifiers
- File contents
- Original file names

File operations are recorded using numeric file
references.

## Database Access Control

The application database account is granted INSERT
permission on the activity_logs table.

Audit log investigation is performed using a separate
authorized database account.

Restricting application permissions reduces the ability
of the application account to modify or remove existing
audit records.

## Validation

The following scenarios were exercised during local
development.

- Successful and rejected authentication logging
- Audit timestamps and file references
- Upload, download and deletion lifecycle logging
- Unauthenticated access logging
- Forbidden request logging during CSRF testing
- Repeated unauthenticated access detection
- Repeated failed login detection
- Successful login following failed attempts
- Repeated file download detection
- Multiple file deletion detection

## Current Limitations

- Detection queries require manual execution.
- IP addresses can be shared by multiple users.
- Rejected login events do not identify an account.
- Detection results require further investigation.
- Audit writes are best effort and can fail independently.
- Database administrators retain control over audit data.
- Automated alerts and retention policies are pending.

## Future Improvements

- Automated security alerts
- Authentication rate limiting
- Centralized log collection
- SIEM integration
- Audit log retention policies
- Security monitoring dashboard
- Tamper-resistant external log storage