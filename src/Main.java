import java.io.*;
import java.nio.file.*;
import java.security.MessageDigest;
import java.time.LocalDate;
import java.util.*;

/**
 * Campus Placement Management System - Terminal Edition
 * Pure Core Java: Scanner, OOP, Collections, File I/O, Serialization.
 * No GUI, database, JDBC, framework, or third-party library.
 */
public class Main {
    private static final Scanner SC = new Scanner(System.in);
    private static final String DATA_FILE = "data/campus-placement.dat";
    private static Store store;
    private static User loggedIn;

    public static void main(String[] args) {
        store = Store.load(DATA_FILE);
        seedDemoData();
        System.out.println("\n==============================================");
        System.out.println("     CAMPUS PLACEMENT MANAGEMENT SYSTEM");
        System.out.println("==============================================");
        boolean running = true;
        while (running) {
            System.out.println("\n--------------- MAIN MENU -------------------");
            System.out.println("1. Admin Login");
            System.out.println("2. Student Login");
            System.out.println("3. Company Login");
            System.out.println("4. Student Registration");
            System.out.println("5. Company Registration");
            System.out.println("6. Exit");
            int choice = readInt("Enter your choice: ");
            switch (choice) {
                case 1 -> login(Role.ADMIN);
                case 2 -> login(Role.STUDENT);
                case 3 -> login(Role.COMPANY);
                case 4 -> registerStudent();
                case 5 -> registerCompany();
                case 6 -> { running = false; System.out.println("Thank you for using CPMS."); }
                default -> System.out.println("Invalid choice. Please try again.");
            }
        }
        SC.close();
    }

    // ---------------------- LOGIN / REGISTRATION ----------------------

    private static void login(Role expectedRole) {
        System.out.println("\n------------- " + expectedRole + " LOGIN -------------");
        String email = readLine("Email: ").toLowerCase();
        String password = readLine("Password: ");
        User user = store.users.get(email);
        if (user == null || user.role != expectedRole || !user.passwordHash.equals(hash(password))) {
            System.out.println("Invalid credentials or incorrect account type.");
            return;
        }
        loggedIn = user;
        System.out.println("\nLogin successful. Welcome, " + loggedIn.name + "!");
        switch (expectedRole) {
            case ADMIN -> adminMenu();
            case STUDENT -> studentMenu();
            case COMPANY -> companyMenu();
        }
        loggedIn = null;
    }

    private static void registerStudent() {
        System.out.println("\n------------- STUDENT REGISTRATION -------------");
        String name = required("Full name: ");
        String email = newEmail();
        String password = required("Create password: ");
        String roll = required("Roll number: ");
        String department = required("Department: ");
        int year = readInt("Graduation year: ");
        double cgpa = readDouble("CGPA (0-10): ");
        int backlogs = readInt("Active backlogs: ");
        String phone = readLine("Phone number: ");
        if (cgpa < 0 || cgpa > 10 || backlogs < 0 || year < 2000) {
            System.out.println("Invalid academic details. Registration cancelled.");
            return;
        }
        if (rollExists(roll)) {
            System.out.println("This roll number is already registered.");
            return;
        }
        store.users.put(email, new User(name, email, hash(password), Role.STUDENT));
        store.students.put(email, new Student(roll, department, year, cgpa, backlogs, phone));
        save();
        System.out.println("Student registration completed successfully.");
    }

    private static void registerCompany() {
        System.out.println("\n------------- COMPANY REGISTRATION -------------");
        String name = required("Company name: ");
        String email = newEmail();
        String password = required("Create password: ");
        String industry = readLine("Industry: ");
        String website = readLine("Website (optional): ");
        store.users.put(email, new User(name, email, hash(password), Role.COMPANY));
        store.companies.put(email, new Company(name, industry, website));
        save();
        System.out.println("Company registration completed. You can now log in.");
    }

    private static String newEmail() {
        while (true) {
            String email = required("Email: ").toLowerCase();
            if (!email.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$")) {
                System.out.println("Please enter a valid email.");
            } else if (store.users.containsKey(email)) {
                System.out.println("This email is already registered.");
            } else return email;
        }
    }

    // ---------------------- ADMIN ----------------------

    private static void adminMenu() {
        boolean back = false;
        while (!back) {
            System.out.println("\n=============== ADMIN DASHBOARD ===============");
            System.out.println("1. View Dashboard Statistics");
            System.out.println("2. View All Students");
            System.out.println("3. View All Companies");
            System.out.println("4. View All Jobs");
            System.out.println("5. View All Applications");
            System.out.println("6. Close a Job");
            System.out.println("7. Search Student");
            System.out.println("8. Logout");
            switch (readInt("Choose an option: ")) {
                case 1 -> dashboardStats();
                case 2 -> listStudents();
                case 3 -> listCompanies();
                case 4 -> listJobs(false, null);
                case 5 -> listApplications(null);
                case 6 -> closeJob(null, true);
                case 7 -> searchStudent();
                case 8 -> back = true;
                default -> System.out.println("Invalid choice.");
            }
        }
    }

    private static void dashboardStats() {
        long openJobs = store.jobs.stream().filter(j -> isJobOpen(j)).count();
        long selected = store.applications.stream().filter(a -> a.status == ApplicationStatus.SELECTED).count();
        System.out.println("\n--------------- PLACEMENT STATISTICS ---------------");
        System.out.println("Registered students : " + store.students.size());
        System.out.println("Registered companies: " + store.companies.size());
        System.out.println("Total jobs           : " + store.jobs.size());
        System.out.println("Open jobs            : " + openJobs);
        System.out.println("Applications         : " + store.applications.size());
        System.out.println("Selected applications: " + selected);
    }

    private static void listStudents() {
        System.out.println("\n---------------- STUDENT RECORDS ----------------");
        if (store.students.isEmpty()) { System.out.println("No students registered."); return; }
        for (Map.Entry<String, Student> entry : store.students.entrySet()) {
            Student s = entry.getValue();
            User u = store.users.get(entry.getKey());
            System.out.printf("Name: %s | Email: %s | Roll: %s | Dept: %s | Year: %d | CGPA: %.2f | Backlogs: %d%n",
                    u == null ? "-" : u.name, entry.getKey(), s.rollNo, s.department,
                    s.graduationYear, s.cgpa, s.backlogs);
        }
    }

    private static void listCompanies() {
        System.out.println("\n---------------- COMPANY RECORDS ----------------");
        if (store.companies.isEmpty()) { System.out.println("No companies registered."); return; }
        for (Map.Entry<String, Company> e : store.companies.entrySet()) {
            Company c = e.getValue();
            System.out.printf("Company: %s | Email: %s | Industry: %s | Website: %s%n",
                    c.name, e.getKey(), c.industry, c.website);
        }
    }

    private static void searchStudent() {
        String query = required("Enter student name, email or roll number: ").toLowerCase();
        boolean found = false;
        for (Map.Entry<String, Student> e : store.students.entrySet()) {
            User u = store.users.get(e.getKey());
            Student s = e.getValue();
            if (e.getKey().contains(query) || s.rollNo.toLowerCase().contains(query)
                    || (u != null && u.name.toLowerCase().contains(query))) {
                System.out.printf("%s | %s | Roll: %s | Department: %s | CGPA: %.2f%n",
                        u == null ? "-" : u.name, e.getKey(), s.rollNo, s.department, s.cgpa);
                found = true;
            }
        }
        if (!found) System.out.println("No matching student found.");
    }

    // ---------------------- STUDENT ----------------------

    private static void studentMenu() {
        boolean back = false;
        while (!back) {
            System.out.println("\n============== STUDENT DASHBOARD ==============");
            System.out.println("1. View My Profile");
            System.out.println("2. Update My Profile");
            System.out.println("3. View Available Jobs");
            System.out.println("4. Apply for a Job");
            System.out.println("5. View My Applications");
            System.out.println("6. Change Password");
            System.out.println("7. Logout");
            switch (readInt("Choose an option: ")) {
                case 1 -> viewMyProfile();
                case 2 -> updateStudentProfile();
                case 3 -> listJobs(true, loggedIn.email);
                case 4 -> applyForJob();
                case 5 -> listApplications(loggedIn.email);
                case 6 -> changePassword();
                case 7 -> back = true;
                default -> System.out.println("Invalid choice.");
            }
        }
    }

    private static void viewMyProfile() {
        Student s = store.students.get(loggedIn.email);
        if (s == null) { System.out.println("Profile not found."); return; }
        System.out.println("\n---------------- MY PROFILE ----------------");
        System.out.println("Name            : " + loggedIn.name);
        System.out.println("Email           : " + loggedIn.email);
        System.out.println("Roll number     : " + s.rollNo);
        System.out.println("Department      : " + s.department);
        System.out.println("Graduation year : " + s.graduationYear);
        System.out.printf("CGPA            : %.2f%n", s.cgpa);
        System.out.println("Active backlogs : " + s.backlogs);
        System.out.println("Phone           : " + s.phone);
    }

    private static void updateStudentProfile() {
        Student old = store.students.get(loggedIn.email);
        if (old == null) { System.out.println("Profile not found."); return; }
        System.out.println("Press Enter to keep an existing value.");
        String roll = readOptional("Roll number [" + old.rollNo + "]: ", old.rollNo);
        String dept = readOptional("Department [" + old.department + "]: ", old.department);
        int year = readOptionalInt("Graduation year [" + old.graduationYear + "]: ", old.graduationYear);
        double cgpa = readOptionalDouble("CGPA [" + old.cgpa + "]: ", old.cgpa);
        int backlogs = readOptionalInt("Active backlogs [" + old.backlogs + "]: ", old.backlogs);
        String phone = readOptional("Phone [" + old.phone + "]: ", old.phone);
        if (cgpa < 0 || cgpa > 10 || backlogs < 0 || year < 2000) {
            System.out.println("Invalid values. Profile was not updated."); return;
        }
        for (Map.Entry<String, Student> e : store.students.entrySet()) {
            if (!e.getKey().equals(loggedIn.email) && e.getValue().rollNo.equalsIgnoreCase(roll)) {
                System.out.println("That roll number belongs to another student."); return;
            }
        }
        store.students.put(loggedIn.email, new Student(roll, dept, year, cgpa, backlogs, phone));
        save();
        System.out.println("Profile updated successfully.");
    }

    private static void applyForJob() {
        Student student = store.students.get(loggedIn.email);
        if (student == null) { System.out.println("Complete your profile first."); return; }
        listJobs(true, loggedIn.email);
        int id = readInt("Enter Job ID to apply (0 to cancel): ");
        if (id == 0) return;
        Job job = findJob(id);
        if (job == null || !isJobOpen(job)) { System.out.println("Job not found or closed."); return; }
        if (student.cgpa < job.minCgpa || student.backlogs > job.maxBacklogs) {
            System.out.println("Sorry, you do not meet this job's eligibility criteria.");
            System.out.printf("Required CGPA: %.2f | Your CGPA: %.2f | Maximum backlogs: %d | Your backlogs: %d%n",
                    job.minCgpa, student.cgpa, job.maxBacklogs, student.backlogs);
            return;
        }
        for (Application a : store.applications) {
            if (a.jobId == id && a.studentEmail.equals(loggedIn.email)) {
                System.out.println("You have already applied for this job."); return;
            }
        }
        store.applications.add(new Application(store.nextApplicationId++, id, loggedIn.email,
                LocalDate.now(), ApplicationStatus.APPLIED));
        save();
        System.out.println("Application submitted successfully!");
    }

    // ---------------------- COMPANY ----------------------

    private static void companyMenu() {
        boolean back = false;
        while (!back) {
            System.out.println("\n============== COMPANY DASHBOARD ==============");
            System.out.println("1. View Company Profile");
            System.out.println("2. Post a Job");
            System.out.println("3. View My Job Postings");
            System.out.println("4. View Applicants");
            System.out.println("5. Update Applicant Status");
            System.out.println("6. Close a Job");
            System.out.println("7. Change Password");
            System.out.println("8. Logout");
            switch (readInt("Choose an option: ")) {
                case 1 -> viewCompanyProfile();
                case 2 -> postJob();
                case 3 -> listJobs(false, loggedIn.email);
                case 4 -> listApplicationsForCompany();
                case 5 -> updateApplicantStatus();
                case 6 -> closeJob(loggedIn.email, false);
                case 7 -> changePassword();
                case 8 -> back = true;
                default -> System.out.println("Invalid choice.");
            }
        }
    }

    private static void viewCompanyProfile() {
        Company c = store.companies.get(loggedIn.email);
        if (c == null) { System.out.println("Company profile not found."); return; }
        System.out.println("\nCompany name: " + c.name);
        System.out.println("Email       : " + loggedIn.email);
        System.out.println("Industry    : " + c.industry);
        System.out.println("Website     : " + c.website);
    }

    private static void postJob() {
        System.out.println("\n---------------- POST A JOB ----------------");
        String title = required("Job title: ");
        String description = required("Job description: ");
        String location = required("Job location: ");
        double packageLpa = readDouble("Package (LPA): ");
        double minCgpa = readDouble("Minimum CGPA (0-10): ");
        int maxBacklogs = readInt("Maximum allowed backlogs: ");
        LocalDate deadline;
        try { deadline = LocalDate.parse(required("Application deadline (YYYY-MM-DD): ")); }
        catch (Exception e) { System.out.println("Invalid date. Use YYYY-MM-DD."); return; }
        if (packageLpa < 0 || minCgpa < 0 || minCgpa > 10 || maxBacklogs < 0
                || deadline.isBefore(LocalDate.now())) {
            System.out.println("Invalid job details. Job was not posted."); return;
        }
        Job job = new Job(store.nextJobId++, loggedIn.email, title, description, location,
                packageLpa, minCgpa, maxBacklogs, deadline, true);
        store.jobs.add(job);
        save();
        System.out.println("Job posted successfully. Job ID: " + job.id);
    }

    private static void listApplicationsForCompany() {
        System.out.println("\n---------------- APPLICANTS ----------------");
        boolean found = false;
        for (Application a : store.applications) {
            Job j = findJob(a.jobId);
            if (j == null || !j.companyEmail.equals(loggedIn.email)) continue;
            printApplication(a, j);
            found = true;
        }
        if (!found) System.out.println("No applicants for your job postings yet.");
    }

    private static void updateApplicantStatus() {
        listApplicationsForCompany();
        int id = readInt("Enter Application ID to update (0 to cancel): ");
        if (id == 0) return;
        Application selected = null;
        for (Application a : store.applications) {
            Job j = findJob(a.jobId);
            if (a.id == id && j != null && j.companyEmail.equals(loggedIn.email)) {
                selected = a; break;
            }
        }
        if (selected == null) { System.out.println("Application not found under your company."); return; }
        System.out.println("1. APPLIED  2. SHORTLISTED  3. REJECTED  4. SELECTED");
        int choice = readInt("New status: ");
        if (choice < 1 || choice > 4) { System.out.println("Invalid status."); return; }
        selected.status = ApplicationStatus.values()[choice - 1];
        save();
        System.out.println("Application status updated.");
    }

    // ---------------------- SHARED JOB / APPLICATION FEATURES ----------------------

    private static void listJobs(boolean allOpen, String ownerEmail) {
        System.out.println("\n---------------- JOB LIST ----------------");
        boolean found = false;
        for (Job j : store.jobs) {
            if (allOpen && !isJobOpen(j)) continue;
            if (ownerEmail != null && !j.companyEmail.equals(ownerEmail)) continue;
            Company c = store.companies.get(j.companyEmail);
            System.out.printf("ID: %d | Company: %s | Role: %s | Location: %s | Package: %.2f LPA | Min CGPA: %.2f | Max Backlogs: %d | Deadline: %s | %s%n",
                    j.id, c == null ? j.companyEmail : c.name, j.title, j.location,
                    j.packageLpa, j.minCgpa, j.maxBacklogs, j.deadline, isJobOpen(j) ? "OPEN" : "CLOSED");
            System.out.println("   Description: " + j.description);
            if (allOpen && loggedIn != null && loggedIn.role == Role.STUDENT) {
                Student s = store.students.get(loggedIn.email);
                if (s != null) System.out.println("   Your eligibility: "
                        + (s.cgpa >= j.minCgpa && s.backlogs <= j.maxBacklogs ? "ELIGIBLE" : "NOT ELIGIBLE"));
            }
            found = true;
        }
        if (!found) System.out.println("No matching job postings found.");
    }

    private static void listApplications(String studentEmail) {
        System.out.println("\n---------------- APPLICATION RECORDS ----------------");
        boolean found = false;
        for (Application a : store.applications) {
            if (studentEmail != null && !a.studentEmail.equals(studentEmail)) continue;
            Job j = findJob(a.jobId);
            printApplication(a, j);
            found = true;
        }
        if (!found) System.out.println("No applications found.");
    }

    private static void printApplication(Application a, Job j) {
        User student = store.users.get(a.studentEmail);
        Company company = j == null ? null : store.companies.get(j.companyEmail);
        System.out.printf("Application ID: %d | Student: %s (%s) | Job: %s | Company: %s | Applied: %s | Status: %s%n",
                a.id, student == null ? "-" : student.name, a.studentEmail,
                j == null ? "Removed job" : j.title, company == null ? "-" : company.name,
                a.appliedOn, a.status);
    }

    private static void closeJob(String ownerEmail, boolean admin) {
        listJobs(false, ownerEmail);
        int id = readInt("Enter Job ID to close (0 to cancel): ");
        if (id == 0) return;
        Job j = findJob(id);
        if (j == null || (!admin && !j.companyEmail.equals(ownerEmail))) {
            System.out.println("Job not found or you do not have permission."); return;
        }
        j.open = false;
        save();
        System.out.println("Job closed successfully.");
    }

    private static boolean isJobOpen(Job j) {
        return j.open && !j.deadline.isBefore(LocalDate.now());
    }

    private static Job findJob(int id) {
        for (Job j : store.jobs) if (j.id == id) return j;
        return null;
    }

    private static boolean rollExists(String roll) {
        for (Student s : store.students.values()) if (s.rollNo.equalsIgnoreCase(roll)) return true;
        return false;
    }

    private static void changePassword() {
        String oldPassword = required("Current password: ");
        if (!loggedIn.passwordHash.equals(hash(oldPassword))) {
            System.out.println("Current password is incorrect."); return;
        }
        String newPassword = required("New password: ");
        if (newPassword.length() < 6) {
            System.out.println("Use at least 6 characters."); return;
        }
        loggedIn.passwordHash = hash(newPassword);
        save();
        System.out.println("Password changed successfully.");
    }

    // ---------------------- INPUT HELPERS ----------------------

    private static String readLine(String prompt) {
        System.out.print(prompt);
        return SC.nextLine().trim();
    }

    private static String required(String prompt) {
        while (true) {
            String value = readLine(prompt);
            if (!value.isEmpty()) return value;
            System.out.println("This field cannot be empty.");
        }
    }

    private static int readInt(String prompt) {
        while (true) {
            try { return Integer.parseInt(required(prompt)); }
            catch (NumberFormatException e) { System.out.println("Enter a valid whole number."); }
        }
    }

    private static double readDouble(String prompt) {
        while (true) {
            try { return Double.parseDouble(required(prompt)); }
            catch (NumberFormatException e) { System.out.println("Enter a valid number."); }
        }
    }

    private static String readOptional(String prompt, String oldValue) {
        String value = readLine(prompt);
        return value.isEmpty() ? oldValue : value;
    }

    private static int readOptionalInt(String prompt, int oldValue) {
        String value = readLine(prompt);
        if (value.isEmpty()) return oldValue;
        try { return Integer.parseInt(value); }
        catch (NumberFormatException e) { System.out.println("Invalid number; keeping previous value."); return oldValue; }
    }

    private static double readOptionalDouble(String prompt, double oldValue) {
        String value = readLine(prompt);
        if (value.isEmpty()) return oldValue;
        try { return Double.parseDouble(value); }
        catch (NumberFormatException e) { System.out.println("Invalid number; keeping previous value."); return oldValue; }
    }

    // ---------------------- PERSISTENCE / DEMO DATA ----------------------

    private static void seedDemoData() {
        if (!store.users.isEmpty()) return;
        store.users.put("admin@campus.edu",
                new User("System Administrator", "admin@campus.edu", hash("Admin@123"), Role.ADMIN));
        store.users.put("student@campus.edu",
                new User("Demo Student", "student@campus.edu", hash("Student@123"), Role.STUDENT));
        store.users.put("company@campus.edu",
                new User("Demo Technologies", "company@campus.edu", hash("Company@123"), Role.COMPANY));
        store.students.put("student@campus.edu",
                new Student("STU001", "Computer Science", 2027, 8.2, 0, "9876543210"));
        store.companies.put("company@campus.edu",
                new Company("Demo Technologies", "IT Services", "https://example.com"));
        store.jobs.add(new Job(store.nextJobId++, "company@campus.edu", "Java Developer",
                "Entry-level role for candidates with Core Java and OOP knowledge.",
                "Kolkata", 4.5, 7.0, 0, LocalDate.now().plusDays(30), true));
        save();
    }

    private static String hash(String password) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            return Base64.getEncoder().encodeToString(digest.digest(password.getBytes("UTF-8")));
        } catch (Exception e) { throw new IllegalStateException("Password hashing failed.", e); }
    }

    private static void save() {
        store.save(DATA_FILE);
    }

    enum Role { ADMIN, STUDENT, COMPANY }
    enum ApplicationStatus { APPLIED, SHORTLISTED, REJECTED, SELECTED }

    static class User implements Serializable {
        private static final long serialVersionUID = 1L;
        String name, email, passwordHash;
        Role role;
        User(String name, String email, String passwordHash, Role role) {
            this.name=name; this.email=email; this.passwordHash=passwordHash; this.role=role;
        }
    }
    static class Student implements Serializable {
        private static final long serialVersionUID = 1L;
        String rollNo, department, phone;
        int graduationYear, backlogs;
        double cgpa;
        Student(String rollNo, String department, int year, double cgpa, int backlogs, String phone) {
            this.rollNo=rollNo; this.department=department; this.graduationYear=year;
            this.cgpa=cgpa; this.backlogs=backlogs; this.phone=phone;
        }
    }
    static class Company implements Serializable {
        private static final long serialVersionUID = 1L;
        String name, industry, website;
        Company(String name, String industry, String website) {
            this.name=name; this.industry=industry; this.website=website;
        }
    }
    static class Job implements Serializable {
        private static final long serialVersionUID = 1L;
        int id, maxBacklogs;
        String companyEmail, title, description, location;
        double packageLpa, minCgpa;
        LocalDate deadline;
        boolean open;
        Job(int id, String companyEmail, String title, String description, String location,
            double packageLpa, double minCgpa, int maxBacklogs, LocalDate deadline, boolean open) {
            this.id=id; this.companyEmail=companyEmail; this.title=title; this.description=description;
            this.location=location; this.packageLpa=packageLpa; this.minCgpa=minCgpa;
            this.maxBacklogs=maxBacklogs; this.deadline=deadline; this.open=open;
        }
    }
    static class Application implements Serializable {
        private static final long serialVersionUID = 1L;
        int id, jobId;
        String studentEmail;
        LocalDate appliedOn;
        ApplicationStatus status;
        Application(int id, int jobId, String studentEmail, LocalDate appliedOn, ApplicationStatus status) {
            this.id=id; this.jobId=jobId; this.studentEmail=studentEmail;
            this.appliedOn=appliedOn; this.status=status;
        }
    }
    static class Store implements Serializable {
        private static final long serialVersionUID = 1L;
        Map<String, User> users = new LinkedHashMap<>();
        Map<String, Student> students = new LinkedHashMap<>();
        Map<String, Company> companies = new LinkedHashMap<>();
        List<Job> jobs = new ArrayList<>();
        List<Application> applications = new ArrayList<>();
        int nextJobId=1, nextApplicationId=1;

        static Store load(String file) {
            Path path = Paths.get(file);
            if (!Files.exists(path)) return new Store();
            try (ObjectInputStream in = new ObjectInputStream(Files.newInputStream(path))) {
                Object obj = in.readObject();
                if (obj instanceof Store) return (Store)obj;
            } catch (Exception e) {
                System.out.println("Could not load saved data: " + e.getMessage());
                System.out.println("Starting with a new data file.");
            }
            return new Store();
        }
        void save(String file) {
            try {
                Path path = Paths.get(file);
                Files.createDirectories(path.getParent());
                Path temp = Paths.get(file + ".tmp");
                try (ObjectOutputStream out = new ObjectOutputStream(Files.newOutputStream(temp))) {
                    out.writeObject(this);
                }
                try { Files.move(temp, path, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE); }
                catch (IOException e) { Files.move(temp, path, StandardCopyOption.REPLACE_EXISTING); }
            } catch (IOException e) {
                System.out.println("ERROR: Could not save data: " + e.getMessage());
            }
        }
    }
}
