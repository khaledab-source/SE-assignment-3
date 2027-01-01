package projects;

/** Outcome of a request: a positive code on success, a non-empty reason on failure. */
public record Result(boolean success, int code, String reason) {
    static Result ok(int code) { return new Result(true, code, ""); }

    static Result fail(String reason) { return new Result(false, 0, reason); }
}
