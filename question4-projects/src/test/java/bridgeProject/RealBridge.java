package bridgeProject;

import acptTests.auxiliary.DBRegisteredProjectInfo;
import acptTests.auxiliary.DBSuggestedProjectInfo;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import projects.Proposer;
import projects.ProjectSystem;
import projects.Result;

/**
 * Connects the acceptance tests to ProjectSystem. It only translates calls: the business rules stay in ProjectSystem.
 *
 * Two assumptions are needed because the tests give no data for them:
 * 1. A project that was added successfully is approved right away. The tests state this assumption themselves,
 *    and the bridge has no "approve" operation.
 * 2. The team is given by ID numbers, but students are added with a user name only. An unknown ID is therefore
 *    matched to the acting student first, and then to the next registered student that has no ID yet.
 *    The match is kept only if the registration succeeds.
 */
public class RealBridge implements BridgeProject {
    private static final int FAILED = 0;

    private final ProjectSystem system = new ProjectSystem();
    private final List<String> students = new ArrayList<>();
    private Map<String, String> userOfId = new HashMap<>();

    @Override
    public void registerNewTechnicalAdviser(String user, String password) { system.addUser(user, password); }

    @Override
    public void addNewStudent(String user, String password) {
        system.addStudent(user, password);
        students.add(user);
    }

    @Override
    public int addNewProject(String user, String pass, DBSuggestedProjectInfo info) {
        if (!system.login(user, pass)) return FAILED;
        Proposer proposer = new Proposer(info.firstName, info.lastName, info.email, info.phone, info.organization);
        Result result = system.addProject(info.projectName, info.description, info.numberOfHours, proposer);
        system.logout();
        if (result.success()) system.approve(result.code());
        return result.code();
    }

    @Override
    public int registerToProject(String user, String pass, DBRegisteredProjectInfo info) {
        if (!system.login(user, pass)) return FAILED;
        Map<String, String> matched = new HashMap<>(userOfId);
        List<String> team = new ArrayList<>();
        for (String id : info.studentList) team.add(findUser(id, user, matched));
        Result result = system.registerTeam(info.projectId, team, info.academicAdviser);
        system.logout();
        if (result.success()) userOfId = matched;
        return result.code();
    }

    /** Returns the ID itself when no student is left to match, and then ProjectSystem rejects the team. */
    private String findUser(String id, String actingUser, Map<String, String> matched) {
        if (matched.containsKey(id)) return matched.get(id);
        List<String> candidates = new ArrayList<>(students);
        if (candidates.remove(actingUser)) candidates.add(0, actingUser);
        for (String student : candidates) {
            if (!matched.containsValue(student)) {
                matched.put(id, student);
                return student;
            }
        }
        return id;
    }
}
