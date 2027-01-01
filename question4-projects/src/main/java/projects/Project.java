package projects;

import java.time.LocalDate;
import java.util.List;

public class Project {
    private final int code;
    private final String name;
    private final String description;
    private final int hours;
    private final Proposer proposer;
    private final LocalDate createdOn;
    private ProjectStatus status = ProjectStatus.IN_REVIEW;
    private String supervisor;
    private List<String> team = List.of();

    Project(int code, String name, String description, int hours, Proposer proposer, LocalDate createdOn) {
        this.code = code;
        this.name = name;
        this.description = description;
        this.hours = hours;
        this.proposer = proposer;
        this.createdOn = createdOn;
    }

    public int code() { return code; }
    public String name() { return name; }
    public String description() { return description; }
    public int hours() { return hours; }
    public Proposer proposer() { return proposer; }
    public LocalDate createdOn() { return createdOn; }
    public ProjectStatus status() { return status; }
    public String supervisor() { return supervisor; }
    public List<String> team() { return team; }

    void setStatus(ProjectStatus status) { this.status = status; }
    void setSupervisor(String supervisor) { this.supervisor = supervisor; }

    /** The only place where a team is stored, so a registration is saved completely or not at all. */
    void start(List<String> students, String supervisorName) {
        team = List.copyOf(students);
        supervisor = supervisorName;
        status = ProjectStatus.IN_PROGRESS;
    }
}
