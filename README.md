# Campus Placement Management System — Terminal Edition

Pure Core Java console application. No UI framework, database, JDBC, Spring Boot, or external library.

## Requirements
- JDK 17 or later
- Terminal / Command Prompt / Eclipse / IntelliJ / VS Code

## Compile and run
Open a terminal in this folder:

```bash
javac -encoding UTF-8 -d out src/Main.java
java -cp out Main
```

Windows: you can also double-click `run-windows.bat`.
Linux/macOS: run `chmod +x run-linux-macos.sh` once, then `./run-linux-macos.sh`.

## Demo accounts
| Role | Email | Password |
|---|---|---|
| Admin | admin@campus.edu | Admin@123 |
| Student | student@campus.edu | Student@123 |
| Company | company@campus.edu | Company@123 |

The first launch creates a demo student, company, and Java Developer job.
New students and companies can register from the main menu.

## Modules
### Admin
- View dashboard statistics
- View all students and companies
- View all job postings and applications
- Close job postings
- Search students by name, email or roll number

### Student
- Register and log in
- View and update academic profile
- Browse open jobs
- Check CGPA and backlog eligibility
- Apply once per job
- Track application status
- Change password

### Company
- Register and log in
- Post job vacancies
- View its job postings
- View applicants
- Shortlist, reject or select applicants
- Close job postings
- Change password

## Data persistence
All records are stored in `data/campus-placement.dat` using Java object serialization. The file is created automatically. To reset the sample data, close the application and delete this file.

## Core Java concepts
- Classes, objects, constructors, encapsulation
- Enums and methods
- ArrayList, LinkedHashMap and iteration
- Scanner input
- File I/O and object serialization
- Exception handling and input validation
- LocalDate
- Basic SHA-256 password hashing

## Academic project limitations
This is a single-computer learning/demo application. It is not designed for simultaneous multi-user access or production use. SHA-256 is included as a simple demonstration; production password storage should use a password-specific KDF with unique salts. Keep the serialized data file private and back it up.
