# Employee Management System (EMS)

A console-based Employee Management System (EMS) written in Java 17, using JDBC for MySQL database access, and structured following the Model-View separation of concerns (MVC/MVP patterns).

---

## 📑 Table of Contents
1. [Features](#-features)
2. [Project Architecture](#-project-architecture)
3. [Database Schema](#-database-schema)
4. [Prerequisites](#-prerequisites)
5. [Getting Started](#-getting-started)
   - [Database Setup](#1-database-setup)
   - [Configuration](#2-configuration)
   - [Build and Run](#3-build-and-run)
6. [Role-Based Workflows](#-role-based-workflows)
7. [Directory Structure](#-directory-structure)

---

## ✨ Features

- **Role-Based Access Control (RBAC):** Supports three distinct roles: `ADMIN`, `MANAGER`, and `EMPLOYEE`.
- **User Management:**
  - `ADMIN` can view, create, and delete `MANAGER` accounts.
  - `MANAGER` can create `EMPLOYEE` accounts.
- **Task Management:**
  - Managers can create and assign tasks to other Managers or Employees.
  - Set priorities (`P1`, `P2`, `P3`) and optional due dates.
  - Employees (and Managers) can view their assigned tasks and update task status (`OPEN`, `IN_PROGRESS`, `COMPLETED`).
- **Audit Logs:** Automatically logs status change history for tasks, recording the timestamp, who changed the status, and the old & new status.

---

## 🏗️ Project Architecture

The application is modularized to ensure separation of concerns:

- **Features (`com.ems.features`):** Subdivided into functional modules (e.g., `employee`, `home`, `login`, `task`). Each module implements its own Model (business logic/validation) and View (console I/O user interface) components.
- **Data Transfer Objects (`com.ems.data.dto`):** Plain Java objects representing core entities:
  - `Employee`: ID, Name, Email, Password, Role.
  - `Task`: ID, Title, Description, Assignee IDs, Priority, Status, Due Date.
  - `TaskAuditLog`: Audit logs tracking task status modifications.
- **Data Access Layer (`com.ems.data.repository`):** `EmsDB` serves as a singleton repository wrapper executing SQL operations over active JDBC database connections.
- **Utilities (`com.ems.util`):** Helper classes for parsing dates (`ParseHelper`), managing database connections (`DatabaseConfig`), and capturing input (`ConsoleInput`).

---

## 🗄️ Database Schema

The database `ems_db` is relational, containing three key tables:

```mermaid
erDiagram
    EMPLOYEE {
        BIGINT id PK
        VARCHAR name
        VARCHAR email UK
        VARCHAR password
        ENUM role
    }
    TASK {
        BIGINT id PK
        VARCHAR title
        TEXT description
        BIGINT assigned_by FK
        BIGINT assigned_to FK
        ENUM priority
        ENUM status
        BIGINT due_date
    }
    TASK_AUDIT_LOG {
        BIGINT id PK
        BIGINT task_id FK
        ENUM old_status
        ENUM new_status
        VARCHAR changed_by
        BIGINT timestamp
    }

    EMPLOYEE ||--o{ TASK : "assigns (assigned_by)"
    EMPLOYEE ||--o{ TASK : "performs (assigned_to)"
    TASK ||--o{ TASK_AUDIT_LOG : "audited under"
```

Refer to [schema.sql](schema.sql) for the exact CREATE statements and seed script.

---

## 🛠️ Prerequisites

To run this application, ensure you have installed:
- **Java Development Kit (JDK) 17** or higher
- **Maven** (Apache Build Automation tool)
- **MySQL Database Server**

---

## 🚀 Getting Started

### 1. Database Setup
Start your MySQL server and run the script [schema.sql](schema.sql) to initialize the database:
```bash
mysql -u root -p < schema.sql
```
*Note: This script will create a database named `ems_db` and insert a default administrator account:*
- **Email:** `admin@ems.com`
- **Password:** `admin123`

### 2. Configuration
Open [DatabaseConfig.java](com/ems/util/DatabaseConfig.java) and verify/update the database credentials to match your MySQL server configuration:
```java
private static final String URL = "jdbc:mysql://localhost:3306/ems_db";
private static final String USER = "root";
private static final String PASSWORD = "your_mysql_password"; // Set your password here
```

### 3. Build and Run
Build the project using Maven:
```bash
mvn clean compile
```

Run the application:
```bash
mvn exec:java -Dexec.mainClass="Main"
```

---

## 👥 Role-Based Workflows

### Admin Workflow (`ADMIN`)
1. Log in with `admin@ems.com` / `admin123`.
2. Manage manager accounts (list, create, or delete).
3. Log out.

### Manager Workflow (`MANAGER`)
1. Log in with a manager's credentials.
2. View tasks assigned to them.
3. Manage tasks (create and assign new tasks to employees or other managers, view all supervised tasks and task audit history).
4. Create employee accounts.
5. Log out.

### Employee Workflow (`EMPLOYEE`)
1. Log in with an employee's credentials.
2. View tasks assigned to them.
3. Select an assigned task to update its status (`OPEN` / `IN_PROGRESS` / `COMPLETED`).
4. Log out.

---

## 📁 Directory Structure

```text
src/
├── Main.java                        # Main entry point
├── pom.xml                          # Maven build dependencies
├── schema.sql                       # Database schema definition
└── com/
    └── ems/
        ├── EmsApplication.java      # Application startup & DB verify
        ├── data/
        │   ├── dto/                 # Data Transfer Objects (Employee, Task, etc.)
        │   ├── enums/               # Status/Role/Priority Enums
        │   └── repository/          # Singleton EmsDB JDBC repository
        ├── features/                # Domain features (Models and Views)
        │   ├── employee/            # Manager and Employee management UI/Logic
        │   ├── home/                # Main menu router based on Role
        │   ├── login/               # User authentication UI/Logic
        │   └── task/                # Task management and logs UI/Logic
        └── util/                    # Helper classes (SQL, Scanner, Parsing)
```
