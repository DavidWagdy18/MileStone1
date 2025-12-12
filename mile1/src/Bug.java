 class Bug extends WorkItem {
    private final String severity;
    public Bug(String title, String description, User reporter, int estimatedPoints, String severity) {
        super(title, description, reporter, estimatedPoints);
        this.severity = severity;
    }
    public String getSeverity() { return severity; }
    @Override public String toString() {
        return super.toString() + "Severity:" + severity + "\n";
    }
}