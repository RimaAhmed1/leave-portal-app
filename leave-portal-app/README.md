# Leave Portal Application

A full-stack Leave Management System built with Spring Boot and integrated with Oracle Database, OCI Object Storage, Google OAuth 2.0, and AI-powered leave categorization using Gemini.

The application allows employees to securely submit leave request documents, automatically categorize leave requests, store uploaded files in Oracle Cloud Infrastructure (OCI) Object Storage, persist leave metadata in Oracle Database, and allow authorized users to list and download stored documents.

The application has been deployed to an OCI Compute Instance running Oracle Linux and is configured using external environment variables so that no credentials are hardcoded in the source code.

---

## Features

### Employee

- Sign in securely using Google OAuth 2.0
- Upload leave request documents
- Upload TXT and PDF files
- Automatic leave categorization using Gemini
- Store original documents in OCI Object Storage
- View personal leave requests
- List uploaded files
- Download personal leave documents
- Track leave request status

### HR

- Sign in securely using Google OAuth 2.0
- View employee leave requests
- View pending requests
- Approve leave requests
- Reject leave requests
- View leave metadata
- List uploaded leave documents
- Download leave documents

### Administrator

- Sign in securely using Google OAuth 2.0
- View system overview
- Manage users
- Assign user roles
- View all leave requests and their statuses
- List uploaded leave documents
- Download leave documents

Supported roles:

- `EMPLOYEE`
- `HR`
- `ADMIN`

---

## Leave Categories

The application supports the following leave categories:

- Sick Leave
- Annual Leave
- Emergency Leave
- Maternity Leave
- Unpaid Leave
- Other

---

## Technologies Used

### Backend

- Java 17
- Spring Boot
- Spring MVC
- Spring Data JPA
- Spring Security
- OAuth 2.0
- OCI Java SDK

### Database

- Oracle Free Database
- Oracle Database container
- Spring Data JPA / Hibernate

### Cloud

- Oracle Cloud Infrastructure (OCI)
- OCI Compute Instance
- OCI Object Storage
- Oracle Linux 9

### AI

- Google Gemini API

### Document Processing

- Apache PDFBox

### Frontend

- Thymeleaf
- HTML
- CSS
- JavaScript

### Build and Deployment

- Maven
- Maven Wrapper
- systemd
- OCI Compute

---

## Architecture

The deployed application follows this general flow:

```text
User Browser
     |
     v
Google OAuth 2.0
     |
     v
Spring Boot Application
OCI Compute - Oracle Linux
Port 8083
     |
     +--------------------+
     |                    |
     v                    v
Oracle Free DB       OCI Object Storage
Leave Metadata       Original Documents
```

Oracle Database stores information about leave requests, while OCI Object Storage stores the actual uploaded files.

---

## Authentication and Authorization

The application uses Google OAuth 2.0 for authentication and Spring Security for authorization.

After authentication, users are assigned one of the following roles:

| Role | Access |
| --- | --- |
| `EMPLOYEE` | Submit and view personal leave requests and files |
| `HR` | Review requests and access leave documents |
| `ADMIN` | Manage users and roles and access system-wide leave information |

Protected operations require an authenticated user.

The deployed application uses the OAuth callback:

```text
http://leaveportal-app.myvnc.com:8083/login/oauth2/code/google
```

The redirect URI must also be registered in the Google OAuth client configuration.

---

## Leave Request Processing

The main leave request workflow is:

1. User signs in using Google OAuth 2.0.
2. The authenticated user uploads a TXT or PDF leave document.
3. The application validates the uploaded file.
4. Text is extracted from the document.
5. Gemini analyzes the leave request.
6. The leave request is categorized.
7. Leave information is extracted.
8. The original document is uploaded to OCI Object Storage.
9. Upload metadata is persisted in Oracle Database.
10. The stored document is associated with its OCI object name.
11. Authorized users can list available documents.
12. Authorized users can download documents through the Spring Boot application.
13. HR can review and update leave request status.

---

## Database Persistence

Oracle Database is used to persist leave request metadata.

The stored metadata includes information such as:

- User email
- Attached filename
- Reason for leave
- Leave category
- Creation timestamp
- OCI object name
- OCI object identifier
- OCI bucket name
- Leave request status

The database stores metadata only. The actual uploaded documents are stored in OCI Object Storage.

---

## OCI Object Storage

Uploaded leave documents are stored in the shared OCI bucket:

```text
leave-bucket-pair-01
```

Object isolation is implemented using an object-name prefix.

This deployment uses:

```text
rima/
```

Example object name:

```text
rima/<generated-id>_leave-request.txt
```

The prefix prevents objects belonging to different peer deployments from being mixed together.

The application uses the OCI Java SDK to communicate with Object Storage.

Supported Object Storage operations include:

- Upload object
- List objects
- Download object

---

## List and Download

Part 2 adds support for retrieving files from OCI Object Storage.

### List

The application retrieves objects belonging to the configured OCI prefix and combines the Object Storage information with database metadata.

The UI can display information such as:

- Original filename
- Leave category
- Uploader
- Upload timestamp

### Download

Authorized users can select a file from the UI and download it.

The Spring Boot application retrieves the object from OCI Object Storage and returns it as a downloadable HTTP response with the appropriate filename and response headers.

---

## Supported File Types

The application supports:

- `.txt`
- `.pdf`

Maximum upload size:

```text
10 MB
```

---

## Project Structure

```text
leave-portal-app/
|
├── src/main/java/com/agileoracles/leave_portal_app/
│   ├── config/
│   ├── controller/
│   ├── dto/
│   ├── exception/
│   ├── model/
│   ├── repository/
│   ├── service/
│   └── LeavePortalAppApplication.java
│
├── src/main/resources/
│   ├── templates/
│   ├── application.properties
│   └── application-example.properties
│
├── pom.xml
└── README.md
```

---

## Configuration Management

Environment-specific configuration is externalized.

No database passwords, OAuth client secrets, Gemini API keys, OCI private keys, or other credentials should be committed to Git.

`application.properties` references environment variables:

```properties
server.port=${SERVER_PORT:8080}

spring.datasource.url=${DB_URL}
spring.datasource.username=${DB_USERNAME}
spring.datasource.password=${DB_PASSWORD}

spring.security.oauth2.client.registration.google.client-id=${GOOGLE_CLIENT_ID}
spring.security.oauth2.client.registration.google.client-secret=${GOOGLE_CLIENT_SECRET}

oci.region=${OCI_REGION}
oci.namespace=${OCI_NAMESPACE}
oci.bucket-name=${OCI_BUCKET_NAME}
oci.config-file=${OCI_CONFIG_FILE}
oci.profile=${OCI_PROFILE:DEFAULT}
oci.object-prefix=${OCI_OBJECT_PREFIX}

gemini.api-key=${GEMINI_API_KEY}
gemini.model=${GEMINI_MODEL}

app.admin-email=${ADMIN_EMAIL}
```

`application-example.properties` provides a safe configuration template without real credentials.

---

## Required Environment Variables

The application requires the following environment-specific values:

```text
SERVER_PORT

DB_URL
DB_USERNAME
DB_PASSWORD

GOOGLE_CLIENT_ID
GOOGLE_CLIENT_SECRET

OCI_REGION
OCI_NAMESPACE
OCI_BUCKET_NAME
OCI_CONFIG_FILE
OCI_PROFILE
OCI_OBJECT_PREFIX

GEMINI_API_KEY
GEMINI_MODEL

ADMIN_EMAIL
```

Never commit the real values of these variables.

---

## Local Development

### 1. Clone the repository

```bash
git clone <YOUR_GITHUB_REPOSITORY_URL>
```

### 2. Navigate to the application

```bash
cd leave-portal-app
```

### 3. Configure environment variables

Provide the required environment variables using your local development environment or IDE configuration.

Do not commit local credentials to Git.

### 4. Build the application

Linux / WSL:

```bash
./mvnw clean package
```

Windows:

```powershell
.\mvnw.cmd clean package
```

### 5. Run the application

Linux / WSL:

```bash
./mvnw spring-boot:run
```

Windows:

```powershell
.\mvnw.cmd spring-boot:run
```

---

# OCI Compute Deployment

The production application is deployed to an OCI Compute Instance running Oracle Linux 9.

## Deployment Configuration

Assigned application port:

```text
8083
```

Assigned Oracle Database port:

```text
1522
```

OCI Object Storage bucket:

```text
leave-bucket-pair-01
```

Object Storage prefix:

```text
rima/
```

---

## 1. Build the JAR

From the project directory:

```bash
./mvnw clean package
```

The executable JAR is generated under:

```text
target/
```

---

## 2. Transfer the JAR to OCI Compute

The JAR is transferred securely to the OCI Compute Instance and stored under:

```text
/home/opc/rima-leave/
```

Example:

```text
/home/opc/rima-leave/leave_portal_app-0.0.1-SNAPSHOT.jar
```

---

## 3. OCI Credentials

OCI SDK configuration is stored outside the application repository.

On the OCI Compute Instance:

```text
/home/opc/.oci/config
```

The associated OCI private key is also stored securely outside the Git repository.

File permissions should restrict access to the OCI credentials.

---

## 4. Production Environment Configuration

Production environment variables are stored outside the JAR using:

```text
/etc/sysconfig/rima-leave
```

Example structure:

```text
SERVER_PORT=8083

DB_URL=<DATABASE_URL>
DB_USERNAME=<DATABASE_USERNAME>
DB_PASSWORD=<DATABASE_PASSWORD>

GOOGLE_CLIENT_ID=<GOOGLE_CLIENT_ID>
GOOGLE_CLIENT_SECRET=<GOOGLE_CLIENT_SECRET>

OCI_REGION=<OCI_REGION>
OCI_NAMESPACE=<OCI_NAMESPACE>
OCI_BUCKET_NAME=leave-bucket-pair-01
OCI_CONFIG_FILE=/home/opc/.oci/config
OCI_PROFILE=DEFAULT
OCI_OBJECT_PREFIX=rima/

GEMINI_API_KEY=<GEMINI_API_KEY>
GEMINI_MODEL=<GEMINI_MODEL>

ADMIN_EMAIL=<ADMIN_EMAIL>
```

Real values must never be committed to the repository.

---

## 5. systemd Service

The Spring Boot application runs as a `systemd` service so that it continues running after the SSH session is closed and can start automatically with the VM.

Service name:

```text
rima-leave.service
```

Useful commands:

```bash
sudo systemctl daemon-reload
sudo systemctl enable rima-leave
sudo systemctl start rima-leave
sudo systemctl status rima-leave
```

Restart:

```bash
sudo systemctl restart rima-leave
```

Stop:

```bash
sudo systemctl stop rima-leave
```

---

## Logs

Application logs can be viewed using:

```bash
sudo journalctl -u rima-leave
```

To follow logs in real time:

```bash
sudo journalctl -u rima-leave -f
```

---

## Verify Application Port

To confirm that Spring Boot is listening on the assigned port:

```bash
ss -tlnp | grep 8083
```

Expected result:

```text
*:8083
```

---

## OCI Object Storage Verification

OCI CLI can be used on the Compute Instance to verify objects stored under the application prefix:

```bash
oci os object list \
  --bucket-name leave-bucket-pair-01 \
  --prefix rima/ \
  --config-file /home/opc/.oci/config \
  --profile DEFAULT
```

This confirms that uploaded objects are stored in the correct shared bucket and isolated using the configured prefix.

---

## Deployed Application

The deployed application is accessible at:

```text
http://leaveportal-app.myvnc.com:8083
```

Google OAuth authentication has been configured for the deployed application URL.

---

## Security

The project uses:

- Google OAuth 2.0 authentication
- Spring Security
- Role-Based Access Control (RBAC)
- Protected REST endpoints
- Environment-based configuration
- OCI Object Storage
- OCI object prefix isolation
- Database schema isolation
- `.gitignore` protection for local credentials and private keys
- `systemd` environment configuration for production secrets

The following must never be committed:

```text
.env
OCI private keys
*.pem
Database passwords
Google OAuth client secrets
Gemini API keys
Production environment files
```

---

## Deployment Verification

The deployed environment has been verified for:

- Spring Boot running on the assigned port
- Application accessible outside the OCI VM
- Oracle Database connectivity
- Google OAuth login
- Uploading leave documents
- Persisting upload metadata
- Uploading files to OCI Object Storage
- Listing stored files
- Downloading stored files
- Employee, HR, and Admin role-based access
- Running the application using systemd

---

## Part 2 Deployment Summary

Part 2 extends the original local application into a cloud-deployed system.

The application now demonstrates:

- OCI Compute deployment
- Oracle Linux application hosting
- Oracle Free Database persistence
- OCI Object Storage integration
- Shared bucket isolation using prefixes
- File upload, list, and download
- Google OAuth authentication in the deployed environment
- Role-based access control
- Externalized configuration
- Persistent application execution using systemd

---

## Author

Developed by Rima Ahmed as a full-stack Spring Boot application integrating Oracle Database, OCI Object Storage, OAuth 2.0, and AI-powered leave categorization.
