import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

 class Epic extends WorkItem {
    private final List<Story> stories = new ArrayList<>();
    public Epic(String title, String description, User reporter, int estimatedPoints) {
        super(title, description, reporter, estimatedPoints);
    }
    public void addStory(Story s) { stories.add(s); }
    public List<Story> getStories() { return Collections.unmodifiableList(stories); }
    @Override public String toString() {
        return super.toString() + "Stories:" + stories.size() + "\n";
    }
}