
# Security Policy

## Overview

CipherVault is a security-focused Java web application
designed for encrypted file storage, controlled access,
and security auditing.

Security is a core consideration throughout the
development and maintenance of this project.

## Supported Versions

Security updates currently target the main branch.

Once stable releases are published, this section will
be updated to identify supported release versions.

## Reporting a Vulnerability

If you discover a security vulnerability in CipherVault,
please report it responsibly.

Use GitHub Private Vulnerability Reporting through
the repository's Security tab, when available.

Please do not disclose sensitive vulnerabilities
through public GitHub issues.

Include the following information:

- A description of the vulnerability.
- The affected version or commit.
- Steps to reproduce the issue.
- Potential security impact.
- Suggested remediation, if available.

Do not include real user data, passwords, encryption
keys, API tokens, or other sensitive credentials.

## Responsible Disclosure

Security researchers are encouraged to:

- Test only systems they own or are authorized to test.
- Avoid accessing or modifying other users' data.
- Avoid denial-of-service activities.
- Allow reasonable time for investigation and remediation
  before public disclosure.

## Security Practices

CipherVault incorporates security controls including:

- AES-256-GCM authenticated file encryption.
- External encryption key management.
- PBKDF2-based password hashing.
- Authentication and authorization controls.
- CSRF protection.
- Login and registration rate limiting.
- Secure session configuration.
- Parameterized SQL queries.
- Security headers.
- File validation and ownership verification.
- Security audit logging.
- Automated dependency vulnerability scanning.

## Dependency Security

GitHub Actions and OWASP Dependency-Check are used
to identify known dependency vulnerabilities.

The CI security gate is configured to fail when
reported vulnerabilities meet or exceed CVSS 7.0.

Passing automated security checks does not guarantee
the absence of vulnerabilities.

## Deployment Responsibility

Production operators are responsible for:

- HTTPS configuration.
- Secure environment variables.
- Database access restrictions.
- Encryption key protection and backups.
- Security monitoring.
- Timely dependency and platform updates.

## Security Disclaimer

CipherVault uses server-side encryption and is not
a zero-knowledge or end-to-end encrypted service.

No software can guarantee absolute security.
Independent security assessment is recommended
before handling sensitive production data.

## Maintainer

Tashak Srivastava

GitHub: https://github.com/tashaksrivastava
