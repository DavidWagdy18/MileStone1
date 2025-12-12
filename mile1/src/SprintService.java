import java.time.LocalDate;

 class SprintService {
    public Sprint createSprint(LocalDate start, LocalDate end, String objective) {
        Sprint s = new Sprint(start, end, objective);
        Database.sprints.add(s);
        return s;
    }
    public Sprint findById(String id) {
        return Database.sprints.stream().filter(x -> x.getId().equals(id)).findFirst().orElse(null);
    }
}
