import org.junit.jupiter.api.Test;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class CLIUtilsTest {

    @Test
    void readIntInRange_rejectsInvalid_thenAcceptsValid() {
        String input = "abc\n9\n2\n"; // invalid string, out of range 1-3, then valid 2
        ByteArrayInputStream in = new ByteArrayInputStream(input.getBytes(StandardCharsets.UTF_8));
        ByteArrayOutputStream outBytes = new ByteArrayOutputStream();
        PrintStream out = new PrintStream(outBytes);

        CLIUtils io = new CLIUtils(in, out);
        int val = io.readIntInRange("Choose:", 1, 3);
        assertEquals(2, val);
        String output = outBytes.toString(StandardCharsets.UTF_8);
        assertTrue(output.contains("Invalid number"));
        assertTrue(output.contains("between 1 and 3"));
    }

    @Test
    void readNonEmptyLine_skipsEmpty() {
        String input = "\n   \nHello\n";
        ByteArrayInputStream in = new ByteArrayInputStream(input.getBytes(StandardCharsets.UTF_8));
        ByteArrayOutputStream outBytes = new ByteArrayOutputStream();
        PrintStream out = new PrintStream(outBytes);

        CLIUtils io = new CLIUtils(in, out);
        String s = io.readNonEmptyLine("Enter:");
        assertEquals("Hello", s);
        String output = outBytes.toString(StandardCharsets.UTF_8);
        assertTrue(output.contains("cannot be empty"));
    }

    @Test
    void readRankChoice_onlyAllowsFromSet() {
        List<String> allowed = Arrays.asList("A", "2", "3");
        String input = "K\nQ\nA\n";
        ByteArrayInputStream in = new ByteArrayInputStream(input.getBytes(StandardCharsets.UTF_8));
        ByteArrayOutputStream outBytes = new ByteArrayOutputStream();
        PrintStream out = new PrintStream(outBytes);

        CLIUtils io = new CLIUtils(in, out);
        String rank = io.readRankChoice("Rank:", allowed);
        assertEquals("A", rank);
        String output = outBytes.toString(StandardCharsets.UTF_8);
        assertTrue(output.contains("Please choose one of"));
    }

    @Test
    void formatHand_rendersReadable() {
        List<Card> cards = Arrays.asList(
                new Card("A", Card.SUIT.Spades),
                new Card("10", Card.SUIT.Hearts)
        );
        String s = CLIUtils.formatHand(cards);
        assertTrue(s.startsWith("["));
        assertTrue(s.contains("A of Spades"));
        assertTrue(s.contains("10 of Hearts"));
        assertTrue(s.endsWith("]"));
    }
}
