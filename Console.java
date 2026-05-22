import java.util.List;
import java.util.Scanner;

public class Console {

    private static final DBManager db = new DBManager();
    private static User currentUser = null;

    public static void main(String[] args) {
        if (!DatabaseConfig.testConnection()) {
            System.err.println("Cannot connect to database. Check DatabaseConfig.java settings.");
            System.exit(1);
        }
        Scanner sc = new Scanner(System.in);
        printBanner();
        login(sc);
        if (currentUser != null) {
            currentUser.RoleDashb();
            mainMenu(sc);
        }
        DatabaseConfig.closeConnection();
        System.out.println("\nGoodbye.");
    }

    private static void printBanner() {
        System.out.println("\n" + "=".repeat(60));
        System.out.println("      DOJ CASE RECORD MANAGEMENT SYSTEM");
        System.out.println("      Department of Justice · Philippines");
        System.out.println("=".repeat(60));
    }

    private static void login(Scanner sc) {
        int attempts = 0;
        while (attempts < 3) {
            System.out.print("\n  Username: ");
            String username = sc.nextLine().trim();
            System.out.print("  Password: ");
            String password = sc.nextLine().trim();

            currentUser = db.validateUser(username, password);
            if (currentUser != null) {
                db.writeAuditLog(username, "LOGIN", "Logged in as " + currentUser.getRole());
                System.out.println("\n  Login successful. Welcome, " +
                    currentUser.getFullName() + " [" + currentUser.getRole() + "]");
                return;
            }
            attempts++;
            System.out.println("  Invalid credentials. " + (3-attempts) + " attempt(s) remaining.");
        }
        System.out.println("  Too many failed attempts. Exiting.");
        System.exit(0);
    }

    private static void mainMenu(Scanner sc) {
        boolean running = true;
        while (running) {
            System.out.println("\n" + "─".repeat(50));
            System.out.println("  MAIN MENU  [" + currentUser.getRole() + ": " + currentUser.getFullName() + "]");
            System.out.println("─".repeat(50));

            if (currentUser.isAdmin() || currentUser.isStaff()) {
                System.out.println("  [1] Case Management");
                System.out.println("  [2] Search Cases");
                System.out.println("  [3] Schedule & Hearings");
            }
            if (currentUser.isProsecutor()) {
                System.out.println("  [1] My Assigned Cases");
                System.out.println("  [2] Search My Cases");
                System.out.println("  [3] My Hearing Schedule");
            }
            if (currentUser.isAdmin()) {
                System.out.println("  [4] User Management");
                System.out.println("  [5] Audit Log");
            }
            System.out.println("  [6] Change Password");
            System.out.println("  [0] Logout");
            System.out.print("  Choice: ");

            String choice = sc.nextLine().trim();
            switch (choice) {
                case "1" -> {
                    if (currentUser.isProsecutor()) myAssignedCases(sc);
                    else caseManagementMenu(sc);
                }
                case "2" -> searchCasesMenu(sc);
                case "3" -> scheduleMenu(sc);
                case "4" -> { if (currentUser.isAdmin()) userManagementMenu(sc); else invalid(); }
                case "5" -> { if (currentUser.isAdmin()) viewAuditLog();          else invalid(); }
                case "6" -> changePassword(sc);
                case "0" -> {
                    running = false;
                }
                default  -> invalid();
            }
        }
    }


    private static void caseManagementMenu(Scanner sc) {
        boolean back = false;
        while (!back) {
            System.out.println("\n── CASE MANAGEMENT ──────────────────────────");
            System.out.println("  [1] View All Cases");
            System.out.println("  [2] Register New Case");
            System.out.println("  [3] Update Case");
            System.out.println("  [4] View Case Details");
            if (currentUser.isAdmin())
                System.out.println("  [5] Delete Case");
            System.out.println("  [0] Back");
            System.out.print("  Choice: ");

            switch (sc.nextLine().trim()) {
                case "1" -> viewAllCases();
                case "2" -> registerCase(sc);
                case "3" -> updateCaseMenu(sc);
                case "4" -> viewCaseDetails(sc);
                case "5" -> { if (currentUser.isAdmin()) deleteCase(sc); else invalid(); }
                case "0" -> back = true;
                default  -> invalid();
            }
        }
    }

    private static void viewAllCases() {
        List<CaseRec> cases = db.getAllCases();
        printCaseTable(cases, "ALL CASES");
    }

    private static void myAssignedCases(Scanner sc) {
        List<CaseRec> cases = db.getCasesByProsecutor(currentUser.getFullName());
        printCaseTable(cases, "MY ASSIGNED CASES");
        System.out.println("\n  [U] Update a case status    [0] Back");
        System.out.print("  Choice: ");
        String c = sc.nextLine().trim();
        if ("U".equalsIgnoreCase(c)) updateCaseMenu(sc);
    }

    private static void printCaseTable(List<CaseRec> cases, String title) {
        System.out.println("\n" + "=".repeat(100));
        System.out.println("  " + title + " (" + cases.size() + " records)");
        System.out.println("─".repeat(100));
        System.out.printf("  %-18s %-22s %-16s %-14s %-18s %-12s%n",
            "Case ID","Accused","Case Type","Status","Prosecutor","Filing Date");
        System.out.println("─".repeat(100));
        if (cases.isEmpty()) {
            System.out.println("  No records found.");
        } else {
            for (CaseRec c : cases) {
                System.out.printf("  %-18s %-22s %-16s %-14s %-18s %-12s%n",
                    c.getCaseID(), truncate(c.getAccused(),20),
                    truncate(c.getCaseType(),14), c.getStatus(),
                    truncate(c.getProsecutor()!=null?c.getProsecutor():"Unassigned",16),
                    c.getFileDate());
            }
        }
        System.out.println("=".repeat(100));
    }

    private static void registerCase(Scanner sc) {
        if (!currentUser.canManageCases()) { invalid(); return; }
        System.out.println("\n── REGISTER NEW CASE ────────────────────────");

        String caseID = prompt(sc, "Case Number (e.g. CR-2024-001)");
        if (caseID.isEmpty()) { System.out.println("  Cancelled."); return; }
        if (db.getCaseByCaseID(caseID) != null) {
            System.out.println("  Error: Case ID already exists."); return;
        }

        String caseType   = promptChoice(sc,"Case Type",
            new String[]{"Criminal","Civil","Violations","Administrative","Others"});
        String caseNature = prompt(sc,"Nature/Offense (e.g. Theft)");
        String fileDate   = prompt(sc,"Filing Date (YYYY-MM-DD)");
        String accused    = prompt(sc,"Accused Name");
        String complainant= prompt(sc,"Complainant Name");
        String prosecutor = promptProsecutor(sc);
        String witness    = prompt(sc,"Witness (optional, press Enter to skip)");
        String evidence   = prompt(sc,"Evidence description (optional)");
        String hearing    = prompt(sc,"Next Hearing Date (YYYY-MM-DD, optional)");

        System.out.println("\n  Summary:");
        System.out.println("  Case ID  : " + caseID);
        System.out.println("  Type     : " + caseType + " — " + caseNature);
        System.out.println("  Accused  : " + accused);
        System.out.println("  Prosecutor: " + prosecutor);
        System.out.print("\n  Confirm? (y/n): ");
        if (!"y".equalsIgnoreCase(sc.nextLine().trim())) {
            System.out.println("  Cancelled."); return;
        }

        db.addCase(caseID, caseType, caseNature, fileDate, accused, complainant,
                   "Ongoing", prosecutor, witness, evidence, hearing,
                   currentUser.getUsername());
    }

    private static void updateCaseMenu(Scanner sc) {
        System.out.print("\n  Enter Case ID to update: ");
        String caseID = sc.nextLine().trim();
        CaseRec c = db.getCaseByCaseID(caseID);
        if (c == null) { System.out.println("  Case not found."); return; }

        // Prosecutor can only update their own cases
        if (currentUser.isProsecutor() &&
            !currentUser.getFullName().equalsIgnoreCase(c.getProsecutor())) {
            System.out.println("  Access denied: this case is not assigned to you.");
            return;
        }

        System.out.println("\n  Case: " + c.getSummary());
        System.out.println("  [1] Update Status");
        System.out.println("  [2] Update Hearing Date");
        if (currentUser.canManageCases()) {
            System.out.println("  [3] Assign Prosecutor");
            System.out.println("  [4] Update Judge");
            System.out.println("  [5] Update Witness");
            System.out.println("  [6] Update Evidence");
            System.out.println("  [7] Update Nature/Details");
        }
        System.out.println("  [0] Back");
        System.out.print("  Choice: ");

        switch (sc.nextLine().trim()) {
            case "1" -> {
                String status = promptChoice(sc, "New Status",
                    new String[]{"Ongoing","Delayed","Resolved","Dismissed","Archived"});
                db.updateStatus(caseID, status, currentUser.getUsername());
                System.out.println("  Status updated to: " + status);
            }
            case "2" -> {
                String hd = prompt(sc, "New Hearing Date (YYYY-MM-DD)");
                db.updateHearingDate(caseID, hd, currentUser.getUsername());
                System.out.println("  Hearing date updated.");
            }
            case "3" -> {
                if (!currentUser.canManageCases()) { invalid(); return; }
                String p = promptProsecutor(sc);
                db.updateProsecutor(caseID, p, currentUser.getUsername());
                System.out.println("  Prosecutor updated to: " + p);
            }
            case "4" -> {
                if (!currentUser.canManageCases()) { invalid(); return; }
                String j = prompt(sc, "Judge Name");
                db.updateJudge(caseID, j, currentUser.getUsername());
                System.out.println("  Judge updated.");
            }
            case "5" -> {
                if (!currentUser.canManageCases()) { invalid(); return; }
                String w = prompt(sc, "Witness Info");
                db.updateWitness(caseID, w, currentUser.getUsername());
                System.out.println("  Witness updated.");
            }
            case "6" -> {
                if (!currentUser.canManageCases()) { invalid(); return; }
                String e = prompt(sc, "Evidence Description");
                db.updateEvidence(caseID, e, currentUser.getUsername());
                System.out.println("  Evidence updated.");
            }
            case "7" -> {
                if (!currentUser.canManageCases()) { invalid(); return; }
                String n = prompt(sc, "Nature/Details");
                db.updateNature(caseID, n, currentUser.getUsername());
                System.out.println("  Nature updated.");
            }
            case "0" -> {}
            default -> invalid();
        }
    }

    private static void viewCaseDetails(Scanner sc) {
        System.out.print("\n  Enter Case ID: ");
        String caseID = sc.nextLine().trim();
        CaseRec c = db.getCaseByCaseID(caseID);
        if (c == null) { System.out.println("  Case not found."); return; }

        if (currentUser.isProsecutor() &&
            !currentUser.getFullName().equalsIgnoreCase(c.getProsecutor())) {
            System.out.println("  Access denied: not your assigned case.");
            return;
        }

        System.out.println("\n" + "=".repeat(60));
        System.out.println("  CASE DETAILS: " + c.getCaseID());
        System.out.println("=".repeat(60));
        System.out.println("  Case Type     : " + c.getCaseType());
        System.out.println("  Nature        : " + c.getCaseNature());
        System.out.println("  Accused       : " + c.getAccused());
        System.out.println("  Complainant   : " + c.getComplainant());
        System.out.println("  Status        : " + c.getStatus());
        System.out.println("  Prosecutor    : " + (c.getProsecutor()!=null?c.getProsecutor():"—"));
        System.out.println("  Judge         : " + (c.getJudge()!=null&&!c.getJudge().isEmpty()?c.getJudge():"—"));
        System.out.println("  Filing Date   : " + c.getFileDate());
        System.out.println("  Hearing Date  : " + (c.getHearingDate()!=null&&!c.getHearingDate().isEmpty()?c.getHearingDate():"—"));
        System.out.println("  Witness       : " + (c.getWitness()!=null&&!c.getWitness().isEmpty()?c.getWitness():"—"));
        System.out.println("  Evidence      : " + (c.getEvidence()!=null&&!c.getEvidence().isEmpty()?c.getEvidence():"—"));
        System.out.println("=".repeat(60));

        // Show schedules
        List<Schedules> scheds = db.getSchedulesByCaseID(caseID);
        if (!scheds.isEmpty()) {
            System.out.println("  SCHEDULES:");
            for (Schedules s : scheds) System.out.println("    → " + s);
        }
    }

    private static void deleteCase(Scanner sc) {
        System.out.print("\n  Enter Case ID to DELETE: ");
        String caseID = sc.nextLine().trim();
        CaseRec c = db.getCaseByCaseID(caseID);
        if (c == null) { System.out.println("  Case not found."); return; }
        System.out.println("  Case: " + c.getSummary());
        System.out.print("  Type 'DELETE' to confirm: ");
        if (!"DELETE".equals(sc.nextLine().trim())) {
            System.out.println("  Cancelled."); return;
        }
        if (db.deleteCase(caseID, currentUser.getUsername()))
            System.out.println("  Case deleted.");
        else
            System.out.println("  Failed to delete case.");
    }

    private static void searchCasesMenu(Scanner sc) {
        System.out.println("\n── SEARCH CASES ─────────────────────────────");
        System.out.println("  (Press Enter to skip any field)");
        String caseID     = prompt(sc,"Case ID");
        String accused    = prompt(sc,"Accused Name");
        String caseType   = prompt(sc,"Case Type");
        String status     = prompt(sc,"Status");
        String prosecutor = currentUser.isProsecutor() ? currentUser.getFullName() :
                            prompt(sc,"Prosecutor");

        // Prosecutors are restricted to their cases only
        String forProsc = currentUser.isProsecutor() ? currentUser.getFullName() : null;
        List<CaseRec> results = db.searchCases(caseID, accused, caseType, "",
            "", prosecutor, status, "", forProsc);
        printCaseTable(results, "SEARCH RESULTS");
    }

    private static void scheduleMenu(Scanner sc) {
        boolean back = false;
        while (!back) {
            System.out.println("\n── SCHEDULE & HEARINGS ─────────────────────");
            System.out.println("  [1] View Upcoming Schedules");
            System.out.println("  [2] Add Schedule to Case");
            System.out.println("  [3] Reschedule Hearing");
            System.out.println("  [4] View Schedules for a Case");
            System.out.println("  [0] Back");
            System.out.print("  Choice: ");

            switch (sc.nextLine().trim()) {
                case "1" -> {
                    List<Schedules> upcoming = db.getUpcomingSchedules();
                    System.out.println("\n  UPCOMING SCHEDULES (" + upcoming.size() + "):");
                    upcoming.forEach(s -> System.out.println("  → " + s));
                    if (upcoming.isEmpty()) System.out.println("  No upcoming schedules.");
                }
                case "2" -> {
                    String caseID = prompt(sc, "Case ID");
                    if (db.getCaseByCaseID(caseID) == null) { System.out.println("  Case not found."); break; }
                    String dt = prompt(sc, "Date & Time (YYYY-MM-DD HH:MM:SS)");
                    if (db.addSched(caseID, dt, currentUser.getUsername()))
                        System.out.println("  Schedule added.");
                }
                case "3" -> {
                    System.out.print("  Schedule ID to reschedule: ");
                    int id;
                    try { id = Integer.parseInt(sc.nextLine().trim()); }
                    catch (NumberFormatException e) { System.out.println("  Invalid ID."); break; }
                    String newDt  = prompt(sc, "New Date & Time (YYYY-MM-DD HH:MM:SS)");
                    String reason = prompt(sc, "Reason for reschedule");
                    if (db.reschedule(id, newDt, reason, currentUser.getUsername()))
                        System.out.println("  Rescheduled successfully.");
                    else System.out.println("  Schedule not found.");
                }
                case "4" -> {
                    String caseID = prompt(sc, "Case ID");
                    List<Schedules> list = db.getSchedulesByCaseID(caseID);
                    System.out.println("\n  Schedules for " + caseID + ":");
                    list.forEach(s -> System.out.println("  [" + s.getDbId() + "] " + s));
                    if (list.isEmpty()) System.out.println("  No schedules found.");
                }
                case "0" -> back = true;
                default  -> invalid();
            }
        }
    }

    private static void userManagementMenu(Scanner sc) {
        boolean back = false;
        while (!back) {
            System.out.println("\n── USER MANAGEMENT (Admin) ──────────────────");
            System.out.println("  [1] View All Users");
            System.out.println("  [2] Register New User");
            System.out.println("  [3] Deactivate User");
            System.out.println("  [4] Reactivate User");
            System.out.println("  [5] Reset User Password");
            System.out.println("  [0] Back");
            System.out.print("  Choice: ");

            switch (sc.nextLine().trim()) {
                case "1" -> db.ViewUserList();
                case "2" -> registerUser(sc);
                case "3" -> {
                    System.out.print("  Username to deactivate: ");
                    db.DeactivateUser(sc.nextLine().trim());
                }
                case "4" -> {
                    System.out.print("  Username to reactivate: ");
                    db.ReactivateUser(sc.nextLine().trim());
                }
                case "5" -> {
                    System.out.print("  Username to reset password: ");
                    String u = sc.nextLine().trim();
                    String pw = prompt(sc, "New Password");
                    if (db.UpdatePassword(u, pw))
                        System.out.println("  Password updated.");
                    else
                        System.out.println("  User not found.");
                }
                case "0" -> back = true;
                default  -> invalid();
            }
        }
    }

    private static void registerUser(Scanner sc) {
        System.out.println("\n── REGISTER NEW USER ──────────────────────────");
        String username = prompt(sc, "Username");
        if (username.isEmpty()) { System.out.println("  Cancelled."); return; }
        String fullName = prompt(sc, "Full Name");
        String email    = prompt(sc, "Email (optional)");
        String role     = promptChoice(sc, "Role",
            new String[]{"Staff","Prosecutor","Admin"});
        String password = prompt(sc, "Password");

        System.out.println("\n  New User: " + username + " [" + role + "] — " + fullName);
        System.out.print("  Confirm? (y/n): ");
        if (!"y".equalsIgnoreCase(sc.nextLine().trim())) {
            System.out.println("  Cancelled."); return;
        }
        boolean ok = db.AddUser(username, password, role, fullName, email);
        if (ok) db.writeAuditLog(currentUser.getUsername(), "CREATE_USER",
            "Created user: " + username + " [" + role + "]");
    }

    private static void changePassword(Scanner sc) {
        System.out.println("\n── CHANGE PASSWORD ──────────────────────────");
        String current = prompt(sc, "Current Password");
        User check = db.validateUser(currentUser.getUsername(), current);
        if (check == null) { System.out.println("  Incorrect current password."); return; }

        String newPw  = prompt(sc, "New Password");
        String confirm= prompt(sc, "Confirm New Password");
        if (!newPw.equals(confirm)) { System.out.println("  Passwords do not match."); return; }
        if (newPw.length() < 6)    { System.out.println("  Password must be at least 6 characters."); return; }

        if (db.UpdatePassword(currentUser.getUsername(), newPw)) {
            System.out.println("  Password changed successfully.");
            db.writeAuditLog(currentUser.getUsername(), "CHANGE_PASSWORD", "Password changed");
        }
    }

    private static String prompt(Scanner sc, String label) {
        System.out.print("  " + label + ": ");
        return sc.nextLine().trim();
    }

    private static String promptChoice(Scanner sc, String label, String[] options) {
        System.out.println("  " + label + ":");
        for (int i = 0; i < options.length; i++)
            System.out.println("    [" + (i+1) + "] " + options[i]);
        System.out.print("  Choice (1-" + options.length + "): ");
        try {
            int idx = Integer.parseInt(sc.nextLine().trim()) - 1;
            if (idx >= 0 && idx < options.length) return options[idx];
        } catch (NumberFormatException ignored) {}
        return options[0];
    }

    private static String promptProsecutor(Scanner sc) {
        List<String> prosecutors = db.getProsecutorList();
        if (prosecutors.isEmpty()) {
            System.out.print("  Prosecutor Name (no prosecutors registered): ");
            return sc.nextLine().trim();
        }
        return promptChoice(sc, "Assign Prosecutor",
            prosecutors.toArray(new String[0]));
    }

    private static void invalid() {
        System.out.println("  Invalid option or insufficient permissions.");
    }

    private static String truncate(String s, int max) {
        if (s == null) return "";
        return s.length() > max ? s.substring(0, max-1) + "…" : s;
    }
}