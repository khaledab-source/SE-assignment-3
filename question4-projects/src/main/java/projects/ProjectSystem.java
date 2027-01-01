package projects;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.function.Supplier;

/** In-memory management of final projects: proposing a project and registering a team. */
public class ProjectSystem {
    static final int MIN_HOURS = 200;
    static final int MAX_HOURS = 300;
    static final int TEAM_SIZE = 2;

    private final Supplier<LocalDate> today;
    private final Map<String, String> passwords = new HashMap<>();
    private final Set<String> students = new HashSet<>();
    private final Map<Integer, Project> projects = new LinkedHashMap<>();
    private String loggedIn;
    private int nextProjectCode = 1;
    private int nextAccessCode = 1001;

    public ProjectSystem() { this(LocalDate::now); }

    /** Tests pass their own date source instead of changing the computer clock. */
    public ProjectSystem(Supplier<LocalDate> today) { this.today = today; }

    // ---------- users ----------
    public void addUser(String id, String password) {
        if (isBlank(id) || isBlank(password)) throw new IllegalArgumentException("id and password are required");
        if (passwords.putIfAbsent(id, password) != null) throw new IllegalArgumentException("user already exists");
    }

    public void addStudent(String id, String password) {
        addUser(id, password);
        students.add(id);
    }

    public boolean login(String id, String password) {
        boolean valid = id != null && password != null && password.equals(passwords.get(id));
        loggedIn = valid ? id : null;
        return valid;
    }

    public void logout() { loggedIn = null; }

    // ---------- story 1: add a project ----------
    public Result addProject(String name, String description, int hours, Proposer proposer) {
        if (loggedIn == null) return Result.fail("יש להזדהות לפני הוספת פרויקט");
        if (isBlank(name)) return Result.fail("חסר שם פרויקט");
        if (isBlank(description)) return Result.fail("חסר תיאור");
        if (hours < MIN_HOURS || hours > MAX_HOURS) return Result.fail("היקף הפרויקט חייב להיות 200 עד 300 שעות");
        if (proposer == null || isBlank(proposer.firstName()) || isBlank(proposer.lastName())
                || isBlank(proposer.email()) || isBlank(proposer.phone())) {
            return Result.fail("חסרים פרטי המציע");
        }
        LocalDate date = today.get();
        String cleanName = name.strip();
        if (nameTaken(cleanName, date.getYear())) return Result.fail("כבר הוצע פרויקט בשם זה השנה");

        Project project = new Project(nextProjectCode++, cleanName, description, hours, proposer, date);
        projects.put(project.code(), project);
        return Result.ok(project.code());
    }

    private boolean nameTaken(String name, int year) {
        return projects.values().stream().anyMatch(p -> p.name().equals(name) && p.createdOn().getYear() == year);
    }

    // ---------- project page and management ----------
    public Optional<Project> findProject(int code) { return Optional.ofNullable(projects.get(code)); }

    public void approve(int code) { decide(code, ProjectStatus.APPROVED); }

    public void reject(int code) { decide(code, ProjectStatus.REJECTED); }

    private void decide(int code, ProjectStatus decision) {
        Project project = findProject(code).orElseThrow();
        if (project.status() != ProjectStatus.IN_REVIEW) throw new IllegalStateException("project is not in review");
        project.setStatus(decision);
    }

    public void assignSupervisor(int code, String supervisor) {
        if (isBlank(supervisor)) throw new IllegalArgumentException("supervisor is required");
        findProject(code).orElseThrow().setSupervisor(supervisor.strip());
    }

    // ---------- story 2: register a team ----------
    /** Every rule is checked before anything is stored, so a rejected request changes nothing. */
    public Result registerTeam(int projectCode, List<String> team, String supervisor) {
        if (loggedIn == null || !students.contains(loggedIn)) return Result.fail("יש להזדהות כסטודנט רשום");
        Project project = projects.get(projectCode);
        if (project == null) return Result.fail("הפרויקט לא קיים");
        if (!project.team().isEmpty()) return Result.fail("כבר נרשם צוות לפרויקט");
        if (project.status() != ProjectStatus.APPROVED) return Result.fail("הפרויקט לא מאושר לרישום");
        if (team == null || team.size() != TEAM_SIZE || Objects.equals(team.get(0), team.get(1))) {
            return Result.fail("צוות חייב לכלול שני סטודנטים שונים");
        }
        if (!students.containsAll(team)) return Result.fail("כל חברי הצוות חייבים להיות סטודנטים רשומים");
        if (!team.contains(loggedIn)) return Result.fail("הסטודנט המבצע חייב להיות חלק מהצוות");
        if (isBlank(supervisor)) return Result.fail("חסר שם מנחה");
        String cleanSupervisor = supervisor.strip();
        if (project.supervisor() != null && !project.supervisor().equals(cleanSupervisor)) {
            return Result.fail("לפרויקט כבר שויך מנחה אחר");
        }
        project.start(team, cleanSupervisor);
        return Result.ok(nextAccessCode++);
    }

    private static boolean isBlank(String text) { return text == null || text.isBlank(); }
}
