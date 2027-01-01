package bridgeProject;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import acptTests.auxiliary.DBRegisteredProjectInfo;
import acptTests.auxiliary.DBSuggestedProjectInfo;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** Checks the translation and the two assumptions of the bridge. The business rules are tested in package projects. */
class RealBridgeTest {
    private final RealBridge bridge = new RealBridge();

    @BeforeEach
    void users() {
        bridge.registerNewTechnicalAdviser("adviser", "a");
        for (String s : List.of("dana", "omar", "noa", "sami")) bridge.addNewStudent(s, "p");
    }

    private int project(String name) {
        DBSuggestedProjectInfo info = new DBSuggestedProjectInfo();
        info.firstName = "Dana"; info.lastName = "Levi"; info.phone = "050"; info.email = "d@x"; info.organization = null;
        info.projectName = name; info.description = "text"; info.numberOfHours = 250;
        return bridge.addNewProject("adviser", "a", info);
    }

    private int register(String student, int project, String... ids) {
        DBRegisteredProjectInfo info = new DBRegisteredProjectInfo();
        info.projectId = project; info.academicAdviser = "Dr. Cohen"; info.studentList = new ArrayList<>(List.of(ids));
        return bridge.registerToProject(student, "p", info);
    }

    @Test
    void addedProjectIsOpenForRegistration() { assertTrue(register("dana", project("A"), "1", "2") > 0); }

    @Test
    void wrongPasswordOfAStudentIsRejected() {
        DBRegisteredProjectInfo info = new DBRegisteredProjectInfo();
        info.projectId = project("A"); info.academicAdviser = "Dr. Cohen"; info.studentList = new ArrayList<>(List.of("1", "2"));
        assertEquals(0, bridge.registerToProject("dana", "wrong", info));
    }

    @Test
    void anIdKeepsItsStudentAfterASuccessfulRegistration() {
        assertTrue(register("dana", project("A"), "1", "2") > 0);
        // 1 and 2 already belong to dana and omar, so noa is not part of this team
        assertEquals(0, register("noa", project("B"), "1", "2"));
    }

    @Test
    void aRejectedRegistrationDoesNotMatchIds() {
        assertEquals(0, register("dana", project("A"), "1"));
        assertTrue(register("omar", project("B"), "1", "2") > 0);
    }

    @Test
    void theSameIdTwiceIsNotATeam() { assertEquals(0, register("dana", project("A"), "1", "1")); }

    @Test
    void moreIdsThanStudentsAreRejected() {
        assertTrue(register("dana", project("A"), "1", "2") > 0);
        assertTrue(register("noa", project("B"), "3", "4") > 0);
        assertEquals(0, register("dana", project("C"), "1", "5"));
    }

    @Test
    void codesOfDifferentProjectsDiffer() { assertNotEquals(project("A"), project("B")); }
}
