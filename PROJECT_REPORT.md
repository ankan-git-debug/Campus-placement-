# Project Report: Campus Placement Management System Using Core Java

## 1. Abstract
The Campus Placement Management System is a terminal-based application developed using Core Java. It supports the management of student profiles, company details, job vacancies and placement applications. The system provides separate role-based menus for administrators, students and recruiters. Students can view vacancies, check eligibility based on CGPA and active backlogs, apply for suitable jobs and track application progress. Companies can post vacancies, view applicants and update selection status. Administrators can monitor records and placement statistics. Java Collections are used for managing records during execution, while object serialization provides local data persistence without a database.

## 2. Objectives
- Maintain student and company records.
- Allow recruiters to publish job opportunities.
- Automate basic eligibility checks.
- Track applications and recruitment status.
- Demonstrate Core Java and object-oriented programming.

## 3. Modules
1. Admin module
2. Student module
3. Company module
4. Job management module
5. Application management module
6. File persistence module

## 4. Software Requirements
- JDK 17 or later
- Command Prompt / Terminal
- Java IDE (optional)

## 5. Core Java Concepts Used
Classes and objects, encapsulation, enums, collections, Scanner, file handling, object serialization, exception handling, LocalDate, and basic password hashing.

## 6. Data Storage
The application stores its data in `data/campus-placement.dat` using Java object serialization. No database or JDBC is used.

## 7. Testing Suggestions
- Test login with valid and invalid credentials.
- Register a student and reject duplicate email/roll number.
- Post a job with valid and invalid eligibility criteria.
- Confirm eligible students can apply.
- Confirm ineligible students cannot apply.
- Confirm duplicate applications are blocked.
- Update an application to shortlisted, rejected or selected.
- Close a job and verify students can no longer apply.
- Restart the application and verify saved records remain.

## 8. Limitations and Future Scope
The current system is intended for a single-computer academic demonstration. Future enhancements may include resume file attachment, CSV report export, more advanced search, password recovery, audit history, automated email notifications and a networked multi-user version.
