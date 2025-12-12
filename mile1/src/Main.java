import java.time.LocalDate;
import java.util.*;

public class Main {

    enum Role { STAKEHOLDER, DEVELOPER, QA_ENGINEER, SCRUM_MASTER }
    enum WorkItemStatus { NEW, TO_DO, IN_PROGRESS, IN_REVIEW, DONE, CLOSED }

    private static final Scanner SC = new Scanner(System.in);
    private static final AuthService auth = new AuthService();
    private static final WorkItemService wiService = new WorkItemService();
    private static final SprintService sprintService = new SprintService();
    private static User currentUser = null;

    public static void main(String[] args) {
        seedDemoData();

        println("=== Enterprise Agile Task Coordinator - Milestone 1 Demo ===");
        while (true) {
            try {
                if (currentUser == null) showAuthMenu();
                else showMainMenu();
            } catch (RuntimeException ex) {
                println("Error: " + ex.getMessage());
            } catch (Exception ex) {
                println("Unexpected error: " + ex.getMessage());
                ex.printStackTrace();
            }
        }
    }

    private static void seedDemoData() {
        try {
            // Create initial users
            User sm = auth.register("alice", "alicepw", Role.SCRUM_MASTER);
            User dev = auth.register("bob", "bobpw", Role.DEVELOPER);
            User qa = auth.register("carol", "carolpw", Role.QA_ENGINEER);
            User stake = auth.register("dave", "davepw", Role.STAKEHOLDER);

            // Create a sprint
            Sprint s1 = sprintService.createSprint(LocalDate.now(), LocalDate.now().plusWeeks(2), "Initial sprint");
            s1.addTeamMember(dev);
            s1.addTeamMember(qa);

            // Create items
            Epic epic = wiService.createEpic("Payment Flow", "Top-level payment epic", stake, 40);
            Story story = wiService.createStory("Checkout story", "User checkout", stake, 13);
            Task t = wiService.createTask("Implement checkout API", "Provide endpoints & validation", sm, 8);
            Bug bug = wiService.createBug("Fix decimal rounding", "Rounding issue in totals", qa, 3, "MAJOR");

            // Assign t to dev under sprint
            wiService.assignWorkItemToUser(t, dev, s1, sm);

            println("Demo seeded with sample users, sprint and tasks.");
        } catch (Exception ex) {
            println("Seeding error: " + ex.getMessage());
        }
    }

    // AUTH MENU
    private static void showAuthMenu() {
        println("\n--- Authentication ---");
        println("1) Register");
        println("2) Login");
        println("0) Exit");
        print("Choose: ");
        String c = SC.nextLine().trim();
        switch (c) {
            case "1" -> doRegister();
            case "2" -> doLogin();
            case "0" -> { println("Bye!"); System.exit(0); }
            default -> println("Unknown option");
        }
    }

    private static void doRegister() {
        print("Username: "); String uname = SC.nextLine().trim();
        print("Password: "); String pwd = SC.nextLine().trim();
        println("Role options: STAKEHOLDER, DEVELOPER, QA_ENGINEER, SCRUM_MASTER");
        print("Role: "); String r = SC.nextLine().trim().toUpperCase();
        Role role;
        try { role = Role.valueOf(r); }
        catch (Exception ex) { println("Invalid role"); return; }
        User u = auth.register(uname, pwd, role);
        println("Registered: " + u);
    }

    private static void doLogin() {
        print("Username: "); String uname = SC.nextLine().trim();
        print("Password: "); String pwd = SC.nextLine().trim();
        User u = auth.login(uname, pwd);
        if (u == null) println("Login failed");
        else { currentUser = u; println("Logged in as: " + currentUser); }
    }

    // MAIN MENU
    private static void showMainMenu() {
        println("\n--- Main Menu (" + currentUser.getUsername() + " - " + currentUser.getRole() + ") ---");
        println("1) Create Work Item (Epic/Story/Task/Bug)");
        println("2) List Work Items");
        println("3) Create Sprint");
        println("4) List Sprints");
        println("5) Assign Work Item to User");
        println("6) Change Work Item Status");
        println("7) Logout");
        println("0) Exit");
        print("Choose: ");
        String c = SC.nextLine().trim();
        switch (c) {
            case "1" -> menuCreateWorkItem();
            case "2" -> menuListWorkItems();
            case "3" -> menuCreateSprint();
            case "4" -> menuListSprints();
            case "5" -> menuAssignWorkItem();
            case "6" -> menuChangeStatus();
            case "7" -> { currentUser = null; println("Logged out."); }
            case "0" -> { println("Bye!"); System.exit(0); }
            default -> println("Unknown option");
        }
    }

    private static void menuCreateWorkItem() {
        println("Create type: 1) Epic 2) Story 3) Task 4) Bug");
        print("Choose: ");
        String type = SC.nextLine().trim();
        print("Title: "); String title = SC.nextLine().trim();
        print("Description: "); String desc = SC.nextLine().trim();
        print("Estimated Points (int): ");
        int pts = Integer.parseInt(SC.nextLine().trim());
        try {
            switch (type) {
                case "1" -> {
                    if (!currentUser.canCreateHighLevelRequest()) throw new RuntimeException("Not allowed to create Epic");
                    Epic e = wiService.createEpic(title, desc, currentUser, pts);
                    println("Created Epic: " + e.getId());
                }
                case "2" -> {
                    if (!currentUser.canCreateHighLevelRequest()) throw new RuntimeException("Not allowed to create Story");
                    Story s = wiService.createStory(title, desc, currentUser, pts);
                    println("Created Story: " + s.getId());
                }
                case "3" -> {
                    Task t = wiService.createTask(title, desc, currentUser, pts);
                    println("Created Task: " + t.getId());
                }
                case "4" -> {
                    print("Severity (MINOR/MAJOR/CRITICAL): "); String sev = SC.nextLine().trim();
                    Bug b = wiService.createBug(title, desc, currentUser, pts, sev);
                    println("Created Bug: " + b.getId());
                }
                default -> println("Unknown type");
            }
        } catch (RuntimeException ex) { println("Create Error: " + ex.getMessage()); }
    }

    private static void menuListWorkItems() {
        println("\n--- Epics ---");
        Database.epics.forEach(e -> println(e.brief()));
        println("\n--- Stories ---");
        Database.stories.forEach(s -> println(s.brief()));
        println("\n--- Tasks ---");
        Database.tasks.forEach(t -> println(t.brief()));
        println("\n--- Bugs ---");
        Database.bugs.forEach(b -> println(b.brief()));
    }

    private static void menuCreateSprint() {
        print("Start date (YYYY-MM-DD): "); LocalDate start = LocalDate.parse(SC.nextLine().trim());
        print("End date (YYYY-MM-DD): "); LocalDate end = LocalDate.parse(SC.nextLine().trim());
        print("Objective: "); String obj = SC.nextLine().trim();
        Sprint s = sprintService.createSprint(start, end, obj);
        println("Created sprint: " + s.getId());
        println("Add team members by username (comma separated), leave empty to skip:");
        String line = SC.nextLine().trim();
        if (!line.isEmpty()) {
            var names = line.split(",");
            for (String n: names) {
                Optional<User> u = Database.users.stream().filter(x -> x.getUsername().equals(n.trim())).findFirst();
                if (u.isPresent()) s.addTeamMember(u.get());
            }
        }
        println("Sprint created: " + s);
    }

    private static void menuListSprints() {
        if (Database.sprints.isEmpty()) println("No sprints.");
        else Database.sprints.forEach(s -> {
            println(s.toString());
            println(" Team: " + String.join(", ", s.getAssignedTeam().stream().map(User::getUsername).toList()));
            println(" Items: ");
            s.getWorkItems().forEach(w -> println("   - " + w.brief()));
        });
    }

    private static void menuAssignWorkItem() {
        print("Enter WorkItem ID (paste full ID): "); String id = SC.nextLine().trim();
        WorkItem w = wiService.findById(id);
        if (w == null) { println("Work item not found"); return; }
        print("Assign to username: "); String uname = SC.nextLine().trim();
        User assignee = Database.users.stream().filter(x -> x.getUsername().equals(uname)).findFirst().orElse(null);
        if (assignee == null) { println("User not found"); return; }
        println("Assign under a sprint? (y/n): ");
        String under = SC.nextLine().trim().toLowerCase();
        Sprint chosenSprint = null;
        if (under.equals("y") || under.equals("yes")) {
            println("Available sprints:");
            Database.sprints.forEach(s -> println(" - " + s.getId() + " : " + s));
            print("Enter Sprint ID: "); String sid = SC.nextLine().trim();
            chosenSprint = Database.sprints.stream().filter(x -> x.getId().equals(sid)).findFirst().orElse(null);
            if (chosenSprint == null) { println("Sprint not found"); return; }
        }
        try {
            wiService.assignWorkItemToUser(w, assignee, chosenSprint, currentUser);
            println("Assigned " + w.getTitle() + " to " + assignee.getUsername() + (chosenSprint!=null?(" in sprint "+chosenSprint.getId()):""));
        } catch (RuntimeException ex) {
            println("Assign failed: " + ex.getMessage());
        }
    }

    private static void menuChangeStatus() {
        print("Enter WorkItem ID: "); String id = SC.nextLine().trim();
        WorkItem w = wiService.findById(id);
        if (w == null) { println("Not found"); return; }
        println("Current status: " + w.getStatus());
        println("Available statuses: NEW, TO_DO, IN_PROGRESS, IN_REVIEW, DONE, CLOSED");
        print("Enter new status: "); String ns = SC.nextLine().trim().toUpperCase();
        WorkItemStatus newStatus;
        try { newStatus = WorkItemStatus.valueOf(ns); }
        catch (Exception ex) { println("Bad status"); return; }
        try {
            wiService.changeStatus(w, newStatus, currentUser);
            println("Status changed: " + w.getStatus());
        } catch (RuntimeException ex) {
            println("Change failed: " + ex.getMessage());
        }
    }

    /* ----------------------------
       Small helpers
       ---------------------------- */
    private static void println(String s) { System.out.println(s); }
    private static void print(String s) { System.out.print(s); }
}
