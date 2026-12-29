# 🚀 Campus GIG

### A Full-Stack Freelancing Platform Connecting Clients with GIGs

Campus GIG is a freelancing platform designed to connect clients with skilled GIGs. Clients can post jobs, review proposals, shortlist candidates, and hire GIGs. GIGs can build their profiles, showcase their skills, explore opportunities, and work on projects through a structured contract system.

This repository contains the **Backend implementation** of Campus GIG, developed using Java and Spring Boot.

---

## ✨ Key Features

### 🔐 1. Authentication & Security

- User registration and login.
- JWT-based authentication.
- Access Token and Refresh Token mechanism.
- Role-Based Access Control (CLIENT, GIG, ADMIN).
- Email verification using OTP.
- Forgot password and password reset.
- Secure password encryption.
- Profile management and profile image upload.

### 💼 2. Job Management

- Clients can publish, edit, and delete jobs.
- Save, update, retrieve, and delete job drafts.
- Search and filter jobs.
- Pagination and sorting.
- Manage posted jobs and their statuses.
- View job applicants.
- Redis-based job draft management.

### 👨‍💻 3. GIG Management

- Become a GIG through profile registration.
- Create and update GIG profiles.
- Add and manage skills.
- Browse and search job opportunities.
- Submit job proposals.
- Update and withdraw proposals.
- View and manage submitted proposals.
- Bookmark jobs for later.

### 🤝 4. Job Application & Hiring

- Clients can view job applications.
- Shortlist job proposals.
- Accept or reject proposals.
- GIGs can withdraw applications.
- Application status management.

### 📑 5. Contract Management

- Contract creation after proposal acceptance.
- Contract activation and progress tracking.
- Contract completion.
- Contract cancellation and withdrawal.
- Contract history and detailed information.
- Filtering, sorting, and pagination.

### 💬 6. Real-Time Communication

- WebSocket-based real-time messaging.
- STOMP messaging protocol.
- Conversation and message history.
- Real-time typing indicators.
- Message read receipts.
- Contract-based chat access.

### 🔔 7. Notification System

- Notifications for CLIENT and GIG.
- Real-time notification delivery.
- View paginated notifications.
- Unread notification count.
- Mark individual notifications as read.
- Mark all notifications as read.

### 🛠️ 8. Reporting & Technical Support

- CLIENT and GIG can submit reports.
- View submitted reports.
- Raise technical support requests.
- View personal support requests and their details.
- Admin can manage reports and support requests.
- Support request status management.

### 📊 9. Admin Dashboard & Management

- Separate Admin authentication.
- Admin registration, login, and token refresh.
- Admin access management.
- CLIENT and GIG management.
- Job and job application monitoring.
- Skill approval and management.
- Report management and status updates.
- Technical support management.
- Dashboard statistics.
- Most popular jobs analytics.
- Platform growth charts.
- Filterable and paginated management APIs.

### ⚡ 10. Performance & Infrastructure

- Redis caching for improved performance.
- Redis-based temporary data storage.
- API rate limiting using Bucket4j.
- MySQL database integration.
- Docker containerization.
- Environment-based configuration.
- Global exception handling.
- API documentation using Swagger/OpenAPI.

---

## 🧰 Technology Stack

| Category                   | Technologies               |
|----------------------------|----------------------------|
| ☕ Language                | Java 21                    |
| ⚙️ Backend Framework       | Spring Boot                |
| 🔐 Security                | Spring Security, JWT       |
| 🗄️ ORM                     | Spring Data JPA, Hibernate |
| 🐬 Database                | MySQL 8.0                  |
| ⚡ Caching                 | Redis 7                    |
| 💬 Real-Time Communication | WebSocket, STOMP           |
| 🚦 Rate Limiting           | Bucket4j                   |
| 📖 API Documentation       | Swagger / OpenAPI          |
| 🐳 Containerization        | Docker, Docker Compose     |
| 🔨 Build Tool              | Maven                      |
| 🌿 Version Control         | Git, GitHub                |

---

## 🏗️ Project Structure

The backend follows a layered architecture with separate packages for controllers, services, repositories, entities, DTOs, security, and configurations.

```text
Campus-GIG/
│
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── org/riteshingle/campusgig/
│   │   │       ├── AdminRequestDTO/
│   │   │       ├── AdminResponseDTO/
│   │   │       ├── Configuration/
│   │   │       ├── Controller/
│   │   │       ├── Enum/
│   │   │       ├── Exception/
│   │   │       ├── JwtUtils/
│   │   │       ├── Model/
│   │   │       ├── Repository/
│   │   │       ├── RequestDTO/
│   │   │       ├── ResponseDTO/
│   │   │       ├── Security/
│   │   │       ├── Service/
│   │   │       ├── Specification/
│   │   │       └── CampusGigApplication.java
│   │   │
│   │   └── resources/
│   │
│   └── test/
│
├── .gitignore
├── docker-compose.yml
├── Dockerfile
├── HELP.md
├── mvnw
├── mvnw.cmd
├── pom.xml
└── README.md
```

### 🧩 Architecture Overview

- **Controller:** Handles HTTP requests and API responses.
- **Service:** Contains business logic and application workflows.
- **Repository:** Handles database operations using Spring Data JPA.
- **Model:** Contains JPA entities.
- **RequestDTO / ResponseDTO:** Manages API request and response structures.
- **Security:** Handles authentication and authorization.
- **Configuration:** Contains application and infrastructure configurations.
- **Specification:** Implements dynamic filtering and searching.
- **Exception:** Handles global exception handling.
- **Enum:** Contains predefined application statuses and types.
- **JwtUtils:** Handles JWT-related utilities.

---

## 🚀 Getting Started

### 📋 Prerequisites

Make sure you have the following installed:

- Java 21
- Docker Desktop
- Git

### 1️⃣ Clone the Repository

```bash
git clone <github.com/riteshingle472/Campus-GIG>
cd Campus-GIG
```

### 2️⃣ Configure Environment Variables

Create a `.env` file in the root directory.

Add the required environment variables:

```env
# Database
DB_ROOT_PASSWORD=your_root_password
DB_USERNAME=your_database_username
DB_PASSWORD=your_database_password

# Main Admin Configuration
MAIN_ADMIN_EMAIL=your_admin_email
MAIN_ADMIN_PASSWORD=your_admin_password
MAIN_ADMIN_NAME=your_admin_name
MAIN_ADMIN_CONTACT=your_admin_contact

# Email Configuration
MAIL_USERNAME=your_email
MAIL_PASSWORD=your_email_app_password
```

These credentials are used by Docker Compose to configure the MySQL database, application, main admin account, and SMTP email service.

**Important:** Never commit your actual `.env` file or credentials to GitHub.

### 3️⃣ Build the Spring Boot Application

The Dockerfile copies the packaged JAR from the `target` directory.

Build the application before running Docker Compose.

**Windows:**

```bash
.\mvnw.cmd clean package -DskipTests
```

**Linux / macOS:**

```bash
./mvnw clean package -DskipTests
```

### 4️⃣ Run Using Docker Compose

Build and start the application along with MySQL and Redis:

```bash
docker compose up -d --build
```

Docker Compose starts three services:

| Service     | Container        | Purpose                       |
| ----------- | ---------------- | ----------------------------- |
| MySQL       | campus-gig-mysql | Database                      |
| Redis       | campus-gig-redis | Caching and temporary storage |
| Spring Boot | campus-gig-app   | Backend application           |

### 5️⃣ Verify Running Containers

```bash
docker ps
```

View application logs:

```bash
docker logs -f campus-gig-app
```

View all service logs:

```bash
docker compose logs -f
```

### 6️⃣ Stop the Application

```bash
docker compose down
```

To stop containers and remove persistent database and Redis volumes:

```bash
docker compose down -v
```

**Warning:** The second command deletes the persisted MySQL and Redis data.

---

## 📖 API Documentation

Campus GIG uses Swagger/OpenAPI for API documentation and testing.

After successfully starting the backend, open:

### 🔗 Swagger UI

```text
http://localhost:8080/swagger-ui/index.html
```

### 🌐 Backend Base URL

```text
http://localhost:8080
```

Swagger UI allows developers to explore available API endpoints, understand request and response structures, and test backend functionality.

---

## 🔒 Security

Campus GIG implements:

- JWT-based stateless authentication.
- Access and refresh token management.
- Role-based endpoint authorization.
- Password encryption.
- OTP-based email verification.
- Protected API endpoints.
- API rate limiting.

---

## 👨‍💻 Backend Development

The backend implementation focuses on:

- Designing RESTful APIs.
- Implementing authentication and authorization.
- Developing job and proposal management workflows.
- Managing contract lifecycles.
- Building real-time communication using WebSockets.
- Integrating MySQL and Redis.
- Implementing caching and performance optimization.
- Global exception handling.
- Containerizing and deploying backend services using Docker.

---

## 📌 Project Status

**Backend Development:** Core backend features implemented and Docker deployment completed.

---

🚀 Campus GIG

**Connecting Talent with Opportunities.**
