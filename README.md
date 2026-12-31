# CipherVault — Secure File Vault

**Encrypted file storage · Controlled access · Security auditing**

[![CI and Security](https://github.com/tashaksrivastava/Secure-File-Vault/actions/workflows/ci.yml/badge.svg?branch=main)](https://github.com/tashaksrivastava/Secure-File-Vault/actions/workflows/ci.yml)
![Java](https://img.shields.io/badge/Java-21-orange)
![Encryption](https://img.shields.io/badge/Encryption-AES--256--GCM-blue)
![Database](https://img.shields.io/badge/Database-MySQL-4479A1)
![Build](https://img.shields.io/badge/Build-Maven-C71A36)

## Overview

CipherVault is a security-focused Java web application for storing, retrieving and managing encrypted files. It demonstrates secure application development through authenticated encryption, password hashing, session protection, database access controls, audit logging and automated dependency scanning.

The application uses **server-side encryption**, not end-to-end encryption or zero-knowledge storage. It is a portfolio project under active development; production deployment and operational hardening are pending.

## Features

- Account registration, login and logout.
- Authenticated dashboard with paginated file listings.
- Encrypted upload, authorized download and deletion.
- PDF, PNG, JPEG and TXT file validation, with a 5 MiB per-file limit.
- Security event logging and SQL-based suspicious activity investigation.
- Separate local, test and production database configurations.
- Automated Maven build and OWASP dependency security gate through GitHub Actions.

## Security architecture

| Control | Implementation |
| --- | --- |
| File encryption | AES-256-GCM, random 96-bit IVs and 128-bit authentication tags |
| Metadata integrity | Additional authenticated data binds file metadata to ciphertext |
| Key management | External PKCS12 keystore with versioned AES keys |
| Password storage | PBKDF2-HMAC-SHA256, 600,000 iterations and random salts |
| Authentication | Login and registration rate limiting; session fixation protection |
| Session protection | HttpOnly, SameSite=Lax, 15-minute inactivity timeout; Secure cookies in production |
| Request protection | CSRF validation, security headers and production HTTPS enforcement |
| Authorization | Ownership-scoped file operations and protected routes |
| SQL security | JDBC prepared statements and dedicated database accounts |
| Database transport | TLS required locally; certificate and hostname verification in production |
| Audit logging | Authentication, rejected requests and file-operation events |

File contents are encrypted at rest in the database. File names, sizes and other operational metadata are not necessarily confidential. File format checks are not malware scanning. Key versioning supports retaining older keys for decryption; it does not automatically re-encrypt existing files.

## Architecture

```mermaid
flowchart TD
    A[Browser / JSP interface] --> B[Security headers and authentication filters]
    B --> C[Jakarta Servlets]
    C --> D[Application services]
    D --> E[FileCryptoService]
    K[External PKCS12 keystore] --> E
    D --> F[Data access objects]
    E --> F
    B --> G[ActivityLogDAO]
    F --> H[HikariCP / JDBC]
    G --> H
    H --> I[(MySQL database)]
```


## Application Showcase

> Your files. Your privacy. Our responsibility.

### Home Page

![CipherVault Home Page](docs/screenshots/home.webp)

### Authentication

| Login | Registration |
| :---: | :---: |
| ![Login](docs/screenshots/login.webp) | ![Registration](docs/screenshots/register.webp) |

### Personal Vault Dashboard

![CipherVault Dashboard](docs/screenshots/dashboard.webp)

### File Upload

![CipherVault File Upload](docs/screenshots/upload.webp)

### File Management

![CipherVault File Management](docs/screenshots/file-management.webp)


## Technology stack

| Component | Technology |
| --- | --- |
| Language | Java 21 |
| Web layer | Jakarta Servlet 6.0, JSP, JSTL, HTML, CSS and JavaScript |
| Servlet container | Tomcat 10.1 or compatible Servlet 6.0 container |
| Database | MySQL |
| JDBC driver | MySQL Connector/J 26.10.0 |
| Connection pool | HikariCP 7.0.2 |
| Logging | SLF4J / java.util.logging |
| Build | Maven, WAR packaging |
| CI and security | GitHub Actions, OWASP Dependency-Check 13.1.0 |

## Repository structure

```text
.github/workflows/ci.yml       CI and dependency security scan
database/detection-queries.sql Security investigation queries
docs/security-logging.md       Audit logging documentation
src/main/java/com/securefilevault/
  dao/                         Database access
  filter/                      Authentication and security headers
  listener/                    Database and session lifecycle
  model/                       Domain models
  service/                     Business logic and encryption
  servlet/                     HTTP request handlers
  util/                        Password, database and keystore utilities
src/main/webapp/               JSP views and static assets
src/test/java/                 Standalone Java test programs
pom.xml                        Maven configuration
```

## Database design

| Table | Purpose | Key fields used by the application |
| --- | --- | --- |
| `users` | Accounts and password hashes | `user_id`, `username`, `email`, `password_hash`, `created_at` |
| `vault_files` | Encrypted files and metadata | `file_id`, `user_id`, `file_name`, `file_size`, `file_type`, `encrypted_data`, `iv`, `key_version`, `uploaded_at` |
| `activity_logs` | Security audit trail | `log_id`, `user_id`, `action`, `status`, `ip_address`, `file_reference`, `event_time` |

The repository currently does not include a database initialization schema. Provision a compatible schema before starting the application. Use unique account identifiers, appropriate foreign keys and indexes, and a binary column capable of storing a 5 MiB file plus its authentication tag. The detection SQL is not a schema installer.

## Local development

### Prerequisites

- JDK 21, Maven and Git.
- MySQL with TLS enabled and a compatible database schema.
- Tomcat 10.1 or a compatible Servlet 6.0 container.
- A dedicated database account and an external AES keystore.

### 1. Clone the repository

```bash
git clone https://github.com/tashaksrivastava/Secure-File-Vault.git
cd Secure-File-Vault
```

### 2. Provision the database

For local development, the application expects MySQL at `127.0.0.1:3306`, database `ciphervault_db`, and account `cipher_app`. Configure the schema and grant only the permissions needed by the DAOs. Use a separate account for administrative and audit investigation operations. Do not use the root account for application access.

### 3. Create a development keystore

For a new installation only, generate a 256-bit AES key in a PKCS12 keystore outside the repository:

```bash
keytool -genseckey -alias cipher-v1 -keyalg AES -keysize 256 -storetype PKCS12 -keystore /path/outside/repository/ciphervault.p12
```

Enter the keystore password when prompted. Never overwrite an existing keystore containing keys needed to decrypt stored files. Keep encrypted backups and retain older key versions.

### 4. Configure the environment

Set the following variables in the environment of the process that starts Tomcat. Use your own secret values, not literal placeholders.

| Variable | Local value / purpose |
| --- | --- |
| `CIPHERVAULT_ENV` | `local` |
| `CIPHERVAULT_DB_PASSWORD` | Local database account password |
| `CIPHERVAULT_KEYSTORE_PATH` | Absolute path to the PKCS12 keystore |
| `CIPHERVAULT_KEYSTORE_PASSWORD` | Keystore password |
| `CIPHERVAULT_ACTIVE_KEY_VERSION` | `1` for a new `cipher-v1` key |

For database tests, use `ciphervault_test`, account `cipher_test`, the `CIPHERVAULT_TEST_DB_PASSWORD` environment variable and the JVM property `-Dciphervault.test=true`. Never enable test mode against production.

### 5. Build and deploy locally

```bash
mvn clean verify
```

Deploy `target/vault.war` to the servlet container (for Tomcat, its `webapps` directory), then start the container with the configured environment. With the default Tomcat HTTP port and WAR context, open `http://localhost:8080/vault/`.

## Production configuration

Set `CIPHERVAULT_ENV=production` and provide the keystore variables listed above, plus:

| Variable | Purpose |
| --- | --- |
| `CIPHERVAULT_DB_HOST` | Database hostname |
| `CIPHERVAULT_DB_PORT` | Database port |
| `CIPHERVAULT_DB_NAME` | Production database name |
| `CIPHERVAULT_DB_USER` | Dedicated production database account |
| `CIPHERVAULT_PROD_DB_PASSWORD` | Production database password |
| `CIPHERVAULT_HSTS` | Optional HSTS setting; enable only after HTTPS is verified |

Configure trusted database certificates for `VERIFY_IDENTITY`, persistent keystore storage, secure backups and HTTPS. When using a reverse proxy, configure the servlet container to recognize trusted HTTPS forwarding correctly. Validate database connectivity, session cookies and file operations before exposing the service publicly.

## Security monitoring

CipherVault records authentication and file operations in `activity_logs`, including success/failure, source IP and file references where available. Audit writes are best effort. The included SQL queries support manual investigation of repeated login failures, unauthenticated requests and unusual download or deletion activity.

- [Security logging documentation](docs/security-logging.md)
- [Detection queries](database/detection-queries.sql)

These queries are investigation aids, not an automated intrusion detection or alerting system.

## Testing and continuous integration

The repository includes standalone Java test programs for file cryptography, password handling, login rate limiting, database connectivity and user services. Database tests require an isolated test database. The standalone `main()` methods are not automatically executed merely by running `mvn verify`.

GitHub Actions builds the WAR using Java 21 and runs OWASP Dependency-Check with a CVSS failure threshold of 7.0. Build and security report artifacts are available from workflow runs. Configure `NVD_API_KEY` as a GitHub Actions secret for authenticated NVD requests; never commit the key.

The MySQL driver was upgraded from 9.7.0 to 26.10.0 following high-severity dependency scan findings. A passing security gate is not proof that the application is vulnerability-free.

## Roadmap and limitations

- Add a version-controlled database initialization schema and migrations.
- Implement and verify transactional per-user storage quotas.
- Automate standalone and database integration tests in CI.
- Add audit retention, alerting and centralized monitoring.
- Evaluate malware scanning and distributed rate limiting.
- Complete production deployment and operational security verification.

## Author

Developed by [Tashak Srivastava](https://github.com/tashaksrivastava).

## License and security reporting

A project-wide license and dedicated security reporting policy have not yet been added. Do not assume that public source availability grants permission to redistribute or modify the project. Avoid posting credentials, private data or exploitable vulnerability details in public issues.
