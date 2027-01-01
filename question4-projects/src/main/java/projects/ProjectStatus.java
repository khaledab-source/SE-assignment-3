package projects;

public enum ProjectStatus {
    IN_REVIEW("בבדיקה"), APPROVED("מאושר"), REJECTED("נדחה"), IN_PROGRESS("בביצוע");

    private final String label;

    ProjectStatus(String label) { this.label = label; }

    public String label() { return label; }
}
