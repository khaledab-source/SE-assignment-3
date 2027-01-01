import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

/*
 * מחלקות השקילות של המספרים המוכרזים:
 *   1. לא מתחלק ב-3 ולא ב-5  -> המספר עצמו
 *   2. מתחלק ב-3 בלבד        -> Fizz
 *   3. מתחלק ב-5 בלבד        -> Buzz
 *   4. מתחלק ב-3 וגם ב-5     -> FizzBuzz
 * מחלקות השקילות של הקלט n: קטן מ-1 (לא חוקי), 1 עד 100 (חוקי), גדול מ-100 (לא חוקי).
 * הבדיקות כתובות לפי סדר ההוספה: כל בדיקה דורשת התנהגות שעוד לא הייתה.
 */
class FizzBuzzTest {

    // מקרה קצה: הקלט החוקי הקטן ביותר. איבר יחיד, ולכן אין פסיק.
    @Test
    void oneIsAnnouncedAsItself() {
        assertEquals("1", FizzBuzz.play(1));
    }

    // מחלקה 1 ודרישת הפורמט: פסיק בין איברים, בלי רווחים ובלי פסיק בסוף.
    @Test
    void numbersAreSeparatedByCommaWithoutSpaces() {
        assertEquals("1,2", FizzBuzz.play(2));
    }

    // מחלקה 2: הכפולה הראשונה של 3.
    @Test
    void multipleOfThreeIsFizz() {
        assertEquals("1,2,Fizz", FizzBuzz.play(3));
    }

    // מחלקה 3: הכפולה הראשונה של 5.
    @Test
    void multipleOfFiveIsBuzz() {
        assertEquals("1,2,Fizz,4,Buzz", FizzBuzz.play(5));
    }

    // כפולה שנייה של 3 (6): מוודאת שהכלל הוא חלוקה ב-3 ולא השוואה למספר 3.
    @Test
    void laterMultipleOfThreeIsAlsoFizz() {
        assertEquals("1,2,Fizz,4,Buzz,Fizz", FizzBuzz.play(6));
    }

    // מחלקה 4: המספר הראשון שמתחלק בשניהם. זו גם הדוגמה מהדרישות.
    @Test
    void multipleOfThreeAndFiveIsFizzBuzz() {
        assertEquals("1,2,Fizz,4,Buzz,Fizz,7,8,Fizz,Buzz,11,Fizz,13,14,FizzBuzz", FizzBuzz.play(15));
    }

    // מקרה קצה: הקלט החוקי הגדול ביותר. 100 איברים, והאחרון מתחלק ב-5 בלבד.
    @Test
    void hundredIsAllowed() {
        String result = FizzBuzz.play(100);
        assertEquals(100, result.split(",").length);
        assertTrue(result.endsWith(",98,Fizz,Buzz"));
    }

    // מקרה קצה: הערך הראשון מתחת לטווח.
    @Test
    void zeroIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> FizzBuzz.play(0));
    }

    // מקרה קצה: הערך הראשון מעל הטווח.
    @Test
    void hundredAndOneIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> FizzBuzz.play(101));
    }
}
