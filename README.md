# Student Management System

A web-based Student Management System built with **Spring Boot**, **MySQL**, and **Bootstrap 5**. It provides role-based access for Admins, Teachers, and Students to manage academic data, assignments, marks, and more.

## Features
- **Admin**: Manage departments, academic years, classes, sections, subjects, teachers, students, and assignments.
- **Teacher**: View assigned classes/subjects, enter and update student marks, view student lists.
- **Student**: View personal profile, enrolled subjects, and marks.
- **Authentication**: Secure login for all roles with session management.
- **REST API**: All operations are performed via a RESTful API.
- **Responsive UI**: Modern, mobile-friendly interface using Bootstrap 5.

## Technologies Used
- Java 17
- Spring Boot 3.2.5
- Spring Data JPA
- Spring Security
- MySQL
- Bootstrap 5, Bootstrap Icons
- Vanilla JavaScript (modularized)

## Getting Started

### Prerequisites
- Java 17+
- Maven
- MySQL Server

### Database Setup
1. Create the database and tables (optional, Spring Boot can auto-create):
   - Edit `src/main/resources/application.properties` to match your MySQL username/password.
   - Run the SQL script in `database/schema.sql` using MySQL Workbench or CLI:
     ```sql
     SOURCE database/schema.sql;
     ```
   - Or let Spring Boot auto-create tables with `spring.jpa.hibernate.ddl-auto=update`.

### Application Setup
1. Build and run the application:
   ```sh
   mvn spring-boot:run
   ```
   The app will start on [http://localhost:8080](http://localhost:8080).

2. Access the login page at `/login.html`.

### Default Roles
- **Admin**: Full access to all modules
- **Teacher**: Access to assigned classes/subjects and marks entry
- **Student**: Access to own profile, subjects, and marks

> **Note:** Initial user accounts must be inserted into the `users` table manually or via an admin interface.

## Project Structure
```
student-management-system/
├── pom.xml
├── database/
│   └── schema.sql
├── src/
│   ├── main/
│   │   ├── java/com/school/sms/...
│   │   └── resources/
│   │       ├── application.properties
│   │       └── static/
│   │           ├── *.html
│   │           ├── css/
│   │           └── js/
│   └── test/
└── README.md
```

## Usage
- **Admins**: Manage all academic entities and users via the admin dashboard.
- **Teachers**: Log in to view classes, subjects, and enter marks.
- **Students**: Log in to view profile, subjects, and marks.

## Customization
- Update styles in `static/css/style.css`.
- Modify frontend logic in `static/js/`.
- Extend backend features in `src/main/java/com/school/sms/`.

## License
This project is licensed under the MIT License.

---
