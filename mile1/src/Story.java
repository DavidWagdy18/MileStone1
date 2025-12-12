import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

 class Story extends WorkItem {
    private final List<Task> subTasks = new ArrayList<>();
    public Story(String title, String description, User reporter, int estimatedPoints) {
        super(title, description, reporter, estimatedPoints);
    }
    public void addSubTask(Task t) { subTasks.add(t); }
    public List<Task> getSubTasks() { return Collections.unmodifiableList(subTasks); }
    @Override public String toString() {
        return super.toString() + "SubTasks:" + subTasks.size() + "\n";
    }
}