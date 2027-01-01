package projects;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDate;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;

class AddProjectTest {
    private static final Proposer DANA = new Proposer("דנה", "לוי", "dana@example.com", "050-0000000", "ארגון");
    private LocalDate today = LocalDate.of(2026, 12, 31);
    private ProjectSystem system;

    @BeforeEach
    void loggedInUser() {
        system = new ProjectSystem(() -> today);
        system.addUser("dana", "pw");
        assertTrue(system.login("dana", "pw"));
    }

    private Result add(String name) { return system.addProject(name, "תיאור", 250, DANA); }

    private void assertRejected(Result result) {
        assertFalse(result.success());
        assertFalse(result.reason().isBlank());
        assertTrue(system.findProject(1).isEmpty(), "no partial project may be stored");
    }

    @Test
    void validProjectIsStoredInReviewWithDateAndPositiveCode() {
        Result result = add("מערכת");
        assertTrue(result.success());
        assertTrue(result.code() > 0);
        Project project = system.findProject(result.code()).orElseThrow();
        assertEquals(ProjectStatus.IN_REVIEW, project.status());
        assertEquals(today, project.createdOn());
        assertEquals(DANA, project.proposer());
    }

    @Test
    void codesAreUnique() { assertNotEquals(add("א").code(), add("ב").code()); }

    @Test
    void anonymousUserIsRejected() {
        system.logout();
        assertRejected(add("מערכת"));
    }

    @Test
    void failedLoginDoesNotIdentifyTheUser() {
        assertFalse(system.login("dana", "wrong"));
        assertRejected(add("מערכת"));
    }

    @ParameterizedTest
    @ValueSource(ints = {200, 300})
    void hoursAtTheEdgesAreAccepted(int hours) {
        assertTrue(system.addProject("מערכת", "תיאור", hours, DANA).success());
    }

    @ParameterizedTest
    @ValueSource(ints = {199, 301, 0, -250})
    void hoursOutsideTheRangeAreRejected(int hours) {
        assertRejected(system.addProject("מערכת", "תיאור", hours, DANA));
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(strings = {"", "   "})
    void everyRequiredTextFieldMustHaveContent(String bad) {
        assertRejected(system.addProject(bad, "תיאור", 250, DANA));
        assertRejected(system.addProject("מערכת", bad, 250, DANA));
        assertRejected(system.addProject("מערכת", "תיאור", 250, new Proposer(bad, "לוי", "d@e", "050", null)));
        assertRejected(system.addProject("מערכת", "תיאור", 250, new Proposer("דנה", bad, "d@e", "050", null)));
        assertRejected(system.addProject("מערכת", "תיאור", 250, new Proposer("דנה", "לוי", bad, "050", null)));
        assertRejected(system.addProject("מערכת", "תיאור", 250, new Proposer("דנה", "לוי", "d@e", bad, null)));
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(strings = {"", "   "})
    void organizationIsOptional(String organization) {
        Proposer proposer = new Proposer("דנה", "לוי", "d@e", "050", organization);
        assertTrue(system.addProject("מערכת", "תיאור", 250, proposer).success());
    }

    @Test
    void sameNameInTheSameYearIsRejectedEvenWithSpacesAndAnotherProposer() {
        add("System");
        Proposer other = new Proposer("נועם", "כהן", "n@e", "052", "אחר");
        assertFalse(system.addProject("  System ", "תיאור", 250, other).success());
        assertTrue(system.findProject(2).isEmpty());
    }

    @Test
    void nameComparisonIsCaseSensitive() {
        add("System");
        assertTrue(add("system").success());
    }

    @Test
    void sameNameIsAllowedOnTheFirstDayOfTheNextYear() {
        add("System");
        today = LocalDate.of(2027, 1, 1);
        assertTrue(add("System").success());
    }
}
