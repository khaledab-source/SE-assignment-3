package projects;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;

class RegisterTeamTest {
    private static final List<String> TEAM = List.of("111", "222");
    private ProjectSystem system;
    private int code;

    @BeforeEach
    void approvedProjectAndLoggedInStudent() {
        system = new ProjectSystem(() -> LocalDate.of(2026, 12, 20));
        system.addUser("dana", "pw");
        for (String id : List.of("111", "222", "333")) system.addStudent(id, "pw");
        code = addProject("מערכת");
        system.approve(code);
        system.login("111", "pw");
    }

    private int addProject(String name) {
        system.login("dana", "pw");
        return system.addProject(name, "תיאור", 250, new Proposer("דנה", "לוי", "d@e", "050", null)).code();
    }

    private Project project() { return system.findProject(code).orElseThrow(); }

    private void assertRejectedWithoutChange(Result result) {
        assertFalse(result.success());
        assertFalse(result.reason().isBlank());
        assertEquals(ProjectStatus.APPROVED, project().status());
        assertTrue(project().team().isEmpty());
        assertNull(project().supervisor());
    }

    @Test
    void successStoresTeamAndSupervisorAndReturnsAccessCode() {
        Result result = system.registerTeam(code, TEAM, "ד\"ר כהן");
        assertTrue(result.success());
        assertTrue(result.code() > 0);
        assertEquals(ProjectStatus.IN_PROGRESS, project().status());
        assertEquals(TEAM, project().team());
        assertEquals("ד\"ר כהן", project().supervisor());
    }

    @Test
    void visitorAndNonStudentAreRejected() {
        system.logout();
        assertRejectedWithoutChange(system.registerTeam(code, TEAM, "כהן"));
        system.login("dana", "pw");
        assertRejectedWithoutChange(system.registerTeam(code, TEAM, "כהן"));
    }

    @Test
    void actingStudentMustBeInTheTeam() {
        assertRejectedWithoutChange(system.registerTeam(code, List.of("222", "333"), "כהן"));
    }

    @Test
    void teamMustBeExactlyTwoDifferentRegisteredStudents() {
        assertRejectedWithoutChange(system.registerTeam(code, null, "כהן"));
        assertRejectedWithoutChange(system.registerTeam(code, List.of("111"), "כהן"));
        assertRejectedWithoutChange(system.registerTeam(code, List.of("111", "222", "333"), "כהן"));
        assertRejectedWithoutChange(system.registerTeam(code, List.of("111", "111"), "כהן"));
        assertRejectedWithoutChange(system.registerTeam(code, List.of("111", "999"), "כהן"));
        assertRejectedWithoutChange(system.registerTeam(code, List.of("111", "dana"), "כהן"));
        assertRejectedWithoutChange(system.registerTeam(code, Arrays.asList("111", null), "כהן"));
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(strings = {"", "  "})
    void supervisorIsRequired(String supervisor) {
        assertRejectedWithoutChange(system.registerTeam(code, TEAM, supervisor));
    }

    @Test
    void assignedSupervisorCannotBeReplaced() {
        system.assignSupervisor(code, "כהן");
        assertFalse(system.registerTeam(code, TEAM, "לוי").success());
        assertEquals("כהן", project().supervisor());
        assertEquals(ProjectStatus.APPROVED, project().status());
        assertTrue(system.registerTeam(code, TEAM, "כהן").success());
    }

    @Test
    void unknownInReviewAndRejectedProjectsAreClosedForRegistration() {
        assertFalse(system.registerTeam(999, TEAM, "כהן").success());
        int other = addProject("אחר");
        system.login("111", "pw");
        assertFalse(system.registerTeam(other, TEAM, "כהן").success());
        system.reject(other);
        assertFalse(system.registerTeam(other, TEAM, "כהן").success());
        assertEquals(ProjectStatus.REJECTED, system.findProject(other).orElseThrow().status());
    }

    @Test
    void secondTeamIsRejectedAndTheFirstIsKept() {
        system.registerTeam(code, TEAM, "כהן");
        system.login("333", "pw");
        assertFalse(system.registerTeam(code, List.of("333", "222"), "כהן").success());
        assertEquals(TEAM, project().team());
    }
}
