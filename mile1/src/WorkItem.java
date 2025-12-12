import java.time.LocalDateTime;
import java.util.UUID;

abstract class WorkItem {
    protected final String id = UUID.randomUUID().toString();
    protected String title;
    protected String description;
    protected final User reporter;
    protected User assignee;
    protected Main.WorkItemStatus status = Main.WorkItemStatus.NEW;
    protected final LocalDateTime createdAt = LocalDateTime.now();
    protected LocalDateTime updatedAt = LocalDateTime.now();
    protected int estimatedPoints;

    public WorkItem(String title, String description, User reporter, int estimatedPoints) {
        this.title = title;
        this.description = description;
        this.reporter = reporter;
        this.estimatedPoints = estimatedPoints;
    }
    public String getId() { return id; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public User getReporter() { return reporter; }
    public User getAssignee() { return assignee; }
    public void setAssignee(User u) { this.assignee = u; this.updatedAt = LocalDateTime.now(); }
    public Main.WorkItemStatus getStatus() { return status; }
    public void setStatus(Main.WorkItemStatus s) { this.status = s; this.updatedAt = LocalDateTime.now(); }
    public int getEstimatedPoints() { return estimatedPoints; }
    public String brief() {
        return String.format("[%s] %s - %s (est:%d) reporter:%s assignee:%s", id.substring(0,6), title, status, estimatedPoints,
                reporter.getUsername(), assignee==null?"-":assignee.getUsername());
    }
    @Override public String toString() {
        return String.format("ID:%s\nTitle:%s\nDesc:%s\nReporter:%s\nAssignee:%s\nStatus:%s\nPoints:%d\nCreated:%s\nUpdated:%s\n",
                id, title, description,
                reporter.getUsername(),
                assignee==null?"-":assignee.getUsername(),
                status, estimatedPoints,
                createdAt, updatedAt);
    }
}