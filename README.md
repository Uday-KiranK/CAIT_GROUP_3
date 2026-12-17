# Student Course & Enrollment Management System

A Spring Boot mini project for managing students, instructors, courses, and course enrollments. It uses a layered structure (Controller, Service, Repository), REST APIs, Spring Data JPA/Hibernate, MySQL, validation, and session-based Spring Security.

The browser interface is plain HTML, CSS, and JavaScript served by Spring Boot. It calls the REST APIs and does not use Angular or React.

## Requirements and setup

- Java 17 or newer
- Maven
- MySQL 8 or compatible MySQL server

Set the MySQL credentials in PowerShell, then start the app:

```powershell
$env:DB_USERNAME = "root"
$env:DB_PASSWORD = "your MySQL password"
# If port 8080 is already in use, choose another port:
# $env:SERVER_PORT = "8081"
mvn spring-boot:run
```

The app connects to `student_course_db`. MySQL creates the database if needed, and Hibernate creates or updates the tables. Open [http://localhost:8080](http://localhost:8080).

To reset the demo database, stop the app and run this command for this project database only:

```powershell
mysql -u root -p -e "DROP DATABASE IF EXISTS student_course_db;"
```

Start the app again. It recreates the schema and inserts the sample accounts and records if the database is empty. Set `app.seed.enabled=false` to skip seeding.

## Demo accounts

These accounts are created only when the database has no users:

| Role | Username | Password |
| --- | --- | --- |
| Admin | `admin` | `admin123` |
| Instructor | `prof.sharma` | `instructor123` |
| Instructor | `prof.mehta` | `instructor123` |
| Student | `student1` | `student123` |
| Student | `student2` | `student123` |

Use these only for the local classroom demonstration. Passwords are stored in MySQL using BCrypt.

## Roles and features

- **Admin:** create, view, edit, and delete students, instructors, and courses; assign instructors to courses; enroll students; view all enrollments and course summaries; and remove a grade when needed.
- **Instructor:** view only courses assigned to them; choose a course from the teaching-course dropdown; view that course's student roster; update enrollment status and letter grades; and remove a grade while keeping the enrollment status.
- **Student:** register, update their own profile, search the course catalog, view remaining seats, enroll in a course, track their enrollments, and drop an active enrollment. A dropped enrollment can be taken again if the course has space.

Course capacity and duplicate enrollment checks are handled by the service layer. Instructors can only view or update enrollments for courses assigned to them.

## Main API routes

| Method | Path | Access |
| --- | --- | --- |
| POST | `/api/auth/register` | Public; creates a student account |
| POST | `/api/auth/login` | Public |
| POST | `/api/auth/logout` | Public; clears the current session |
| GET | `/api/auth/me` | Logged-in user |
| GET/POST/PUT/DELETE | `/api/students` | Admin manages records; student reads or updates their own profile |
| GET/POST/PUT/DELETE | `/api/instructors` | Admin manages records; logged-in users can view instructor information |
| GET/POST/PUT/DELETE | `/api/courses` | Admin manages courses; students browse the catalog; instructors receive only their assigned courses |
| GET | `/api/courses/mine` | Instructor; assigned courses only |
| GET | `/api/courses/summaries` | Admin sees all summaries; instructor sees assigned course summaries |
| POST | `/api/enrollments` | Student enrolls self; admin enrolls a specified student |
| GET | `/api/enrollments/mine` | Student |
| GET | `/api/enrollments/course/{courseId}` | Admin or instructor assigned to that course |
| GET | `/api/enrollments/teaching` | Instructor; assigned courses only |
| GET | `/api/enrollments` | Admin |
| PUT | `/api/enrollments/{id}/grade` | Admin or instructor of the course; updates status and/or grade |
| DELETE | `/api/enrollments/{id}/grade` | Admin or instructor of the course; clears the grade |
| PUT | `/api/enrollments/{id}/drop` | Enrolled student or admin |

Invalid input returns `400` with field errors. Duplicate usernames, emails, roll numbers, and course codes return `409`. Missing records return `404`; forbidden role or record access returns `403`.

The session cookie is HTTP-only and uses `SameSite=Lax`. The built-in CSRF filter is disabled for this same-origin classroom demo UI; add CSRF token handling before exposing the app on a public site.
