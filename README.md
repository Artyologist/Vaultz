# 🗄️ Vaultz

[![License: MIT](https://img.shields.io/badge/License-MIT-yellow.svg)](https://opensource.org/licenses/MIT)
[![Spring Boot](https://img.shields.io/badge/Spring_Boot-3.1.2-6DB33F?logo=springboot&logoColor=white)](https://spring.io/projects/spring-boot)
[![PostgreSQL](https://img.shields.io/badge/PostgreSQL-Runtime-4169E1?logo=postgresql&logoColor=white)](https://www.postgresql.org/)
[![Java](https://img.shields.io/badge/Java-17-ED8B00?logo=openjdk&logoColor=white)](https://www.java.com/)
[![Thymeleaf](https://img.shields.io/badge/Thymeleaf-HTML5-005F0F?logo=thymeleaf&logoColor=white)](https://www.thymeleaf.org/)

> **Secure File Storage Solution.** A Spring Boot web application for safely uploading, renaming, downloading, and managing personal files with PostgreSQL metadata persistence.

Vaultz is a full-stack file management platform built with Spring Boot and Thymeleaf. It provides robust user sessions, localized file storage, and persistent relational metadata tracking using Spring Data JPA and PostgreSQL.

## 🌐 Live Application

This application currently runs on localhost. See Local Development Setup below to run it.

---

## ✨ Key Features

- **Robust File Management** — Complete CRUD operations for files: secure uploads, seamless downloading, file renaming, and deletion.
- **Relational Metadata Tracking** — Extensive file properties (original name, human-readable size, extensions, timestamp, owner) are stored in PostgreSQL.
- **Session-Based Authentication** — User login state is securely managed via standard HTTP Session (`HttpSession`), persisting access across requests.
- **Localized Disk Storage** — Binary file blobs are safely managed inside a localized `uploads/` directory to decouple DB storage costs from raw file capacity.
- **Dynamic Thymeleaf Views** — Server-side rendered HTML views adapt seamlessly to user state, injecting personalized data into the DOM structure.
- **Flash Attributes Integration** — Graceful success and error dialog coordination via standard Spring MVC RedirectAttributes.

---

## 🛠 Tech Stack

| Technology | Version | Purpose |
|---|---|---|
| Java | 17 | Core runtime |
| Spring Boot | Starter | MVC Framework & Server |
| Spring Data JPA | Starter | Hibernate ORM |
| PostgreSQL | Driver | Database integration |
| Thymeleaf | Starter | Template engine |
| Maven | Toolchain| Dependency resolution |

---

## 📁 Repository Structure

```
Vaultz/
├── vaultz/
│   ├── .mvn/                   # Maven wrapper configs
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/com/example/vaultz/
│   │   │   │   ├── VaultzApplication.java   # Spring Boot entry point
│   │   │   │   ├── HomeController.java      # Routing for landing, login
│   │   │   │   ├── AuthController.java      # Registration and Sessions
│   │   │   │   ├── FileController.java      # Upload, Rename, Download logic
│   │   │   │   ├── StoredFile.java          # File metadata model
│   │   │   │   ├── User.java                # User account model
│   │   │   │   ├── FileRepository.java      # Spring Data interface (Files)
│   │   │   │   └── UserRepository.java      # Spring Data interface (Users)
│   │   │   └── resources/
│   │   │       ├── application.properties   # DB & Server configuration
│   │   │       ├── static/                  # CSS/JS Assets
│   │   │       └── templates/               # Thymeleaf HTML files
│   │   └── test/               # JUnit tests
│   ├── uploads/                # Local directory for stored file blobs
│   └── pom.xml                 # Maven dependencies
└── README.md
```

---

## ⚙️ Core Engine & Architecture

### Request Handling & Controllers
The core application flow utilizes multiple `@Controller` classes. `FileController.java` manages Multipart requests out of the browser, dumping binary outputs into `java.nio.file.Path` constructs locally while instantiating `StoredFile.java` ORM objects to reflect the upload to the database dynamically. 

### File Read/Write Operations
Standard `Files.copy()` streams raw payloads into the dynamic `uploads/` folder alongside unique timestamp prefixes (`System.currentTimeMillis() + "_" + originalName`) avoiding collision on simultaneous uploads with identical names.

### Security via Sessions
State is governed natively by storing User objects inside server memory using `jakarta.servlet.http.HttpSession`. Without the key `loggedInUser`, routers deflect inbound requests back via standard URI redirects. 

---

## 🗄️ Database Schema

### `User` Table
| Field | Type | Description |
|---|---|---|
| `id` | Long | Primary key |
| `username` | String | User display handle |
| `password` | String | User secret string |

### `StoredFile` Table (Files)
| Field | Type | Description |
|---|---|---|
| `id` | Long (PK) | Primary key, serial ID |
| `user_id` | Long | Relation to owner user ID |
| `name` | String | Custom assigned name |
| `original_name` | String | Original uploaded filename |
| `size_bytes` | Long | File dimension tracking |
| `size_readable` | String | Preformatted string (e.g., "120 KB") |
| `extension` | String | Extracted filetype (e.g. ".pdf") |
| `added_at` | LocalDateTime | Timestamp of upload |
| `file_path` | String | Path locator logic |

---

## 🔒 Security

- **Route Locks:** Every private endpoint conditionally verifies the `HttpSession`.
- **Restricted Access:** File downloads trigger against the user's specific context; arbitrary file downloads without context are prohibited in UI layout filtering.

---

## 🚀 Local Development Setup

### Prerequisites

- Java 17
- PostgreSQL 14+
- Maven 3+

### 1. Database Configuration

Create a local PostgreSQL database with the following details or update your `application.properties`:
- **DB Name:** `vaultz_db`
- **User:** `postgres`
- **Password:** `password`

### 2. Run the App

1. **Clone the repo:**
   ```bash
   git clone https://github.com/Artyologist/Vaultz.git
   cd Vaultz/vaultz
   ```
2. **Build and start Spring Boot:**
   ```bash
   ./mvnw spring-boot:run
   ```
3. Open your browser to `http://localhost:8087`

The database schema will auto-generate via Hibernate (`ddl-auto=update`).

---

## 📊 Project Stats

| Metric | Value |
|---|---|
| **Port** | `8087` |
| **Entities** | User, StoredFile |
| **Controllers** | Home, Auth, File |
| **View Engine** | Thymeleaf (`cache=false` for DEV) |

---

## 📄 License

This project is licensed under the **MIT License**.
