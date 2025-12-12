import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

 class Sprint {
    private final String id = UUID.randomUUID().toString();
    private final LocalDate startDate;
    private final LocalDate endDate;
    private final String objective;
    private final List<User> assignedTeam = new ArrayList<>();
    private final List<WorkItem> workItems = new ArrayList<>();

    public Sprint(LocalDate start, LocalDate end, String objective) {
        this.startDate = start;
        this.endDate = end;
        this.objective = objective;
    }
    public String getId() { return id; }
    public void addTeamMember(User u) { assignedTeam.add(u); }
    public void addWorkItem(WorkItem w) { workItems.add(w); }
    public List<User> getAssignedTeam() { return Collections.unmodifiableList(assignedTeam); }
    public List<WorkItem> getWorkItems() { return Collections.unmodifiableList(workItems); }
    @Override public String toString() {
        return String.format("Sprint %s [%s -> %s] objective:%s team:%d items:%d",
                id.substring(0,6), startDate, endDate, objective, assignedTeam.size(), workItems.size());
    }
}