import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

 class WorkItemService {
    public Task createTask(String title, String desc, User reporter, int points) {
        Task t = new Task(title, desc, reporter, points);
        Database.tasks.add(t);
        return t;
    }
    public Bug createBug(String title, String desc, User reporter, int points, String severity) {
        Bug b = new Bug(title, desc, reporter, points, severity);
        Database.bugs.add(b);
        return b;
    }
    public Story createStory(String title, String desc, User reporter, int points) {
        Story s = new Story(title, desc, reporter, points);
        Database.stories.add(s);
        return s;
    }
    public Epic createEpic(String title, String desc, User reporter, int points) {
        Epic e = new Epic(title, desc, reporter, points);
        Database.epics.add(e);
        return e;
    }
    public WorkItem findById(String id) {
        Optional<? extends WorkItem> opt;
        opt = Database.tasks.stream().filter(t -> t.getId().equals(id)).findFirst();
        if (opt.isPresent()) return opt.get();
        opt = Database.bugs.stream().filter(b -> b.getId().equals(id)).findFirst();
        if (opt.isPresent()) return opt.get();
        opt = Database.stories.stream().filter(s -> s.getId().equals(id)).findFirst();
        if (opt.isPresent()) return opt.get();
        opt = Database.epics.stream().filter(e -> e.getId().equals(id)).findFirst();
        if (opt.isPresent()) return opt.get();
        return null;
    }

    /**
     * Assign work item to assignee; if sprint provided, check capacity
     */
    public void assignWorkItemToUser(WorkItem w, User assignee, Sprint sprint, User performedBy) {
        // role check for assignment: only ScrumMaster or performedBy==assignee allowed to perform assignment
        if (performedBy.getRole() != Main.Role.SCRUM_MASTER && !performedBy.getId().equals(assignee.getId())) {
            throw new RuntimeException("Only ScrumMaster can assign others. Developers can self-assign.");
        }
        if (!(assignee.getRole() == Main.Role.DEVELOPER || assignee.getRole() == Main.Role.QA_ENGINEER)) {
            throw new RuntimeException("Assignee must be Developer or QA Engineer.");
        }
        if (sprint != null) {
            int existing = sprint.getWorkItems().stream()
                    .filter(x -> x.getAssignee() != null && x.getAssignee().getId().equals(assignee.getId()))
                    .mapToInt(WorkItem::getEstimatedPoints).sum();
            if (existing + w.getEstimatedPoints() > assignee.getCapacityPerSprint()) {
                throw new RuntimeException("Assignee capacity exceeded for sprint.");
            }
            sprint.addWorkItem(w);
        }
        w.setAssignee(assignee);
    }

    /**
     * Change status with simple workflow rules.
     */
    public void changeStatus(WorkItem w, Main.WorkItemStatus newStatus, User byUser) {
        Main.WorkItemStatus cur = w.getStatus();
        // Valid transitions: NEW -> TO_DO -> IN_PROGRESS -> IN_REVIEW -> DONE -> CLOSED
        // Rules:
        // - Only assignee or ScrumMaster can move TO_DO -> IN_PROGRESS
        // - Only assignee can move IN_PROGRESS -> IN_REVIEW
        // - Only QA or ScrumMaster can move IN_REVIEW -> DONE
        // - Only ScrumMaster can CLOSE
        switch (cur) {
            case NEW:
            case TO_DO:
                if (newStatus == Main.WorkItemStatus.IN_PROGRESS) {
                    if (!(Objects.equals(byUser.getId(), w.getAssignee() != null ? w.getAssignee().getId() : "") || byUser.getRole() == Main.Role.SCRUM_MASTER)) {
                        throw new RuntimeException("Only assignee or ScrumMaster can start work.");
                    }
                }
                break;
            case IN_PROGRESS:
                if (newStatus == Main.WorkItemStatus.IN_REVIEW) {
                    if (!Objects.equals(byUser.getId(), w.getAssignee()!=null?w.getAssignee().getId():""))
                        throw new RuntimeException("Only assignee can request review.");
                }
                break;
            case IN_REVIEW:
                if (newStatus == Main.WorkItemStatus.DONE) {
                    if (!(byUser.getRole() == Main.Role.QA_ENGINEER || byUser.getRole() == Main.Role.SCRUM_MASTER))
                        throw new RuntimeException("Only QA or ScrumMaster can mark DONE.");
                }
                break;
            default:
                break;
        }
        // Let ScrumMaster always perform any transition except where we purposely block closing by others
        if (newStatus == Main.WorkItemStatus.CLOSED && byUser.getRole() != Main.Role.SCRUM_MASTER) {
            throw new RuntimeException("Only ScrumMaster can close items.");
        }
        // Accept transition
        w.setStatus(newStatus);
    }

    public List<Task> listAllTasks() { return Collections.unmodifiableList(Database.tasks); }
    public List<Bug> listAllBugs() { return Collections.unmodifiableList(Database.bugs); }
    public List<Story> listAllStories() { return Collections.unmodifiableList(Database.stories); }
    public List<Epic> listAllEpics() { return Collections.unmodifiableList(Database.epics); }
}
