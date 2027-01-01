import java.util.StringJoiner;

public class FizzBuzz {
    static final int MIN = 1;
    static final int MAX = 100;

    /** Returns the announcements from 1 to n, separated by commas. */
    public static String play(int n) {
        if (n < MIN || n > MAX) {
            throw new IllegalArgumentException("n must be between " + MIN + " and " + MAX);
        }
        StringJoiner result = new StringJoiner(",");
        for (int i = MIN; i <= n; i++) {
            result.add(say(i));
        }
        return result.toString();
    }

    private static String say(int number) {
        String word = "";
        if (number % 3 == 0) word += "Fizz";
        if (number % 5 == 0) word += "Buzz";
        return word.isEmpty() ? String.valueOf(number) : word;
    }
}
