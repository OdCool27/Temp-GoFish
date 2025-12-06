import java.io.InputStream;
import java.io.PrintStream;
import java.util.HashSet;
import java.util.List;
import java.util.Scanner;
import java.util.Set;

/**
 * CLIUtils contains small helpers for reading and validating user input
 * and for pretty-printing hands.
 */
public class CLIUtils {
    private final Scanner in;
    private final PrintStream out;

    public CLIUtils(InputStream input, PrintStream out) {
        this.in = new Scanner(input);
        this.out = out;
    }

    public int readIntInRange(String prompt, int min, int max) {
        while (true) {
            out.print(prompt + " ");
            String line = safeNextLine();
            try {
                int val = Integer.parseInt(line.trim());
                if (val < min || val > max) {
                    out.println("Please enter a number between " + min + " and " + max + ".");
                } else {
                    return val;
                }
            } catch (NumberFormatException e) {
                out.println("Invalid number. Try again.");
            }
        }
    }

    public String readNonEmptyLine(String prompt) {
        while (true) {
            out.print(prompt + " ");
            String line = safeNextLine();
            if (line.trim().isEmpty()) {
                out.println("Input cannot be empty. Try again.");
            } else {
                return line.trim();
            }
        }
    }

    /** Read a rank that must be in allowedRanks (case-sensitive ranks like A,2..K). */
    public String readRankChoice(String prompt, List<String> allowedRanks) {
        Set<String> set = new HashSet<>(allowedRanks);
        while (true) {
            out.print(prompt + " (" + String.join(", ", allowedRanks) + ") ");
            String line = safeNextLine().trim();
            if (set.contains(line)) return line;
            out.println("Please choose one of: " + String.join(", ", allowedRanks));
        }
    }

    public void printHand(String playerName, List<Card> cards) {
        out.println(playerName + " hand: " + formatHand(cards));
    }

    public static String formatHand(List<Card> cards) {
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < cards.size(); i++) {
            sb.append(cards.get(i).toString());
            if (i < cards.size() - 1) sb.append(", ");
        }
        sb.append("]");
        return sb.toString();
    }

    private String safeNextLine() {
        try {
            if (in.hasNextLine()) return in.nextLine();
        } catch (Exception ignored) {}
        return "";
    }
}
