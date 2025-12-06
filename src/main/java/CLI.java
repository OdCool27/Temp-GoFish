import java.io.InputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

/**
 * CLI entry point for playing Go Fish in the console.
 * Simple menu: New Game, Rules, Exit. Supports 2-4 players with 1 human and the rest bots.
 */
public class CLI {
    private final CLIUtils io;
    private final PrintStream out;
    private final InputStream in;

    public CLI(InputStream in, PrintStream out) {
        this.in = in;
        this.out = out;
        this.io = new CLIUtils(in, out);
    }

    public static void main(String[] args) {
        new CLI(System.in, System.out).run();
    }

    public void run() {
        while (true) {
            out.println("==== Go Fish ====");
            out.println("1) New Game");
            out.println("2) Rules");
            out.println("3) Exit");
            int choice = io.readIntInRange("Choose an option:", 1, 3);
            if (choice == 1) {
                startNewGame();
            } else if (choice == 2) {
                showRules();
            } else {
                out.println("Goodbye!");
                return;
            }
        }
    }

    private void showRules() {
        out.println("\n-- Rules (summary) --");
        out.println("- 2 players are dealt 7 cards. 3-4 players are dealt 5 cards.");
        out.println("- On your turn, ask a specific opponent for a rank you hold.");
        out.println("- If they have any, they must give all of that rank; you go again.");
        out.println("- If not, Go Fish: draw one card. If it matches your requested rank, go again; otherwise next player's turn.");
        out.println("- When you collect a pair (two of the same rank), it forms a book and is set aside for a point.");
        out.println("- If your hand becomes empty during play, draw up to 4 cards from the pile (if available).");
        out.println("- Game ends when all 26 pair-books have been made. Most books wins.\n");
    }

    private void startNewGame() {
        int players = io.readIntInRange("Number of players (2-4):", 2, 4);
        out.println("Starting a game with " + players + " player(s). You will be Player 1.");

        GameEngine.Config cfg = new GameEngine.Config();
        cfg.enableLogging = true; // show per-ask feedback to the user
        GameEngine engine = new GameEngine(new Rules(), cfg);
        engine.startGame(players);

        List<Player> plist = engine.getPlayers();

        // Set up replay buffer (for file logging at end of game)
        StringBuilder replay = new StringBuilder();
        LocalDateTime startTs = LocalDateTime.now();
        replay.append("CLI game replay\n");
        replay.append("players=").append(players)
                .append(", mode=cli, started=")
                .append(startTs.format(DateTimeFormatter.ISO_LOCAL_DATE_TIME))
                .append("\n");

        // Unified strategy: if the acting player is Player 1, prompt human; otherwise random bot.
        Random rng = new Random();
        GameEngine.Strategy strategy = new GameEngine.Strategy() {
            @Override
            public Player chooseOpponent(Player self, List<Player> opponents) {
                if (self == plist.get(0)) {
                    out.println("Opponents:");
                    for (int i = 0; i < opponents.size(); i++) {
                        out.println((i + 1) + ") " + opponents.get(i).getName());
                    }
                    int idx = io.readIntInRange("Choose opponent number:", 1, opponents.size());
                    return opponents.get(idx - 1);
                }
                return opponents.get(rng.nextInt(opponents.size()));
            }

            @Override
            public String chooseRank(Player self) {
                List<String> ranks = uniqueRanks(self);
                if (ranks.isEmpty()) return Deck.RANKS[0];
                if (self == plist.get(0)) {
                    return io.readRankChoice("Choose rank to ask for", ranks);
                }
                return ranks.get(rng.nextInt(ranks.size()));
            }
        };

        // Turn loop
        int lastLogLen = 0; // track engine log progress to print only new messages
        while (!engine.checkGameEnd()) {
            Player current = plist.get(0); // engine maintains queue internally; peek via handleTurn return
            Player next;

            // Show state for human
            Player p1 = plist.get(0);
            io.printHand(p1.getName(), p1.getHand().toList());
            out.println("Books: ");
            for (Player p : plist) {
                out.println(" - " + p.getName() + ": " + p.getBooksCompleted());
            }

            // Use unified strategy; engine will pass the current acting player as `self`
            next = engine.handleTurn(strategy);

            // Print any new engine log lines (includes successful takes and "Nope! Go Fish!" cases)
            String log = engine.getLog();
            if (log.length() > lastLogLen) {
                out.print(log.substring(lastLogLen));
                // capture new portion into replay buffer as well
                replay.append(log, lastLogLen, log.length());
                lastLogLen = log.length();
            }

            // Print brief action log if enabled (could enable in config); show minimal feedback
            // For now, we display updated hand sizes
            for (Player p : plist) {
                out.println(p.getName() + " hand size: " + p.getHand().size());
            }
            out.println("----");
        }

        // Game ended: show winners
        List<Player> winners = engine.getWinnersByBooks();
        out.println("Game over! Final books:")
        ;
        for (Player p : winners) {
            out.println(p.getName() + ": " + p.getBooksCompleted());
        }
        // Append final books to replay
        replay.append("Final books:\n");
        for (Player p : engine.getPlayers()) {
            replay.append(p.getName()).append(":").append(p.getBooksCompleted()).append('\n');
        }

        // Persist replay to docs/replays
        try {
            Path dir = Paths.get("docs", "replays");
            Files.createDirectories(dir);
            String fileName = "game_cli_" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss_SSS")) + ".log";
            Path file = dir.resolve(fileName);
            Files.write(file, replay.toString().getBytes(StandardCharsets.UTF_8));
            out.println("Replay saved to: " + file.toString());
        } catch (Exception e) {
            out.println("[WARN] Failed to save replay file: " + e.getMessage());
        }
        if (!winners.isEmpty()) {
            int top = winners.get(0).getBooksCompleted();
            List<Player> topPlayers = new ArrayList<>();
            for (Player p : winners) if (p.getBooksCompleted() == top) topPlayers.add(p);
            if (topPlayers.size() == 1) {
                out.println("Winner: " + topPlayers.get(0).getName());
            } else {
                out.print("Tie between: ");
                for (int i = 0; i < topPlayers.size(); i++) {
                    out.print(topPlayers.get(i).getName());
                    if (i < topPlayers.size() - 1) out.print(", ");
                }
                out.println();
            }
        }

        // Play again prompt
        String again = io.readNonEmptyLine("Play again? (y/n):");
        if (again.equalsIgnoreCase("y")) {
            startNewGame();
        }
    }

    private Player getCurrent(GameEngine engine) {
        // We can't directly peek; we can simulate by calling handleTurn with a no-op strategy?
        // Instead, we rely on interaction at each loop iteration when human acts.
        // For display purposes, find a player that has a non-empty hand or someone will be chosen by engine internally.
        // We'll just return Player 1 reference when it's their turn, but since we can't know, we proceed.
        // Fallback to player 1; engine will enforce rules.
        return engine.getPlayers().get(0);
    }

    private static List<String> uniqueRanks(Player self) {
        List<String> ranks = new ArrayList<>();
        for (Card c : self.getHand()) {
            String r = c.getRank();
            if (!ranks.contains(r)) ranks.add(r);
        }
        return ranks;
    }
}
