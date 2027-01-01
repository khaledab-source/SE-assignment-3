package projects;

/** Contact details of the person who proposes a project. The organization is optional. */
public record Proposer(String firstName, String lastName, String email, String phone, String organization) { }
