import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

/**
 * SimulationRunner: runs batches of Go Fish games to produce replay logs and a metrics CSV.
 *
 * Usage (examples):
 *   mvn -q exec:java -Dexec.mainClass=SimulationRunner -Dexec.args="--games 10 --players 2 --ai random --out docs"
 *   mvn -q exec:java -Dexec.mainClass=SimulationRunner -Dexec.args="--games 5 --players 3 --ai memory --out docs --seed 12345"
 */
public class SimulationRunner {
    public static void main(String[] args) throws Exception {
        Map<String, String> opts = parseArgs(args);
        int games = parseInt(opts.getOrDefault("--games", "10"), 1, 100000, "--games");
        int players = parseInt(opts.getOrDefault("--players", "2"), 2, 4, "--players");
        String aiName = opts.getOrDefault("--ai", "random");
        String outDir = opts.getOrDefault("--out", "docs");
        long baseSeed = parseLong(opts.getOrDefault("--seed", String.valueOf(System.currentTimeMillis())), Long.MIN_VALUE, Long.MAX_VALUE, "--seed");

        Path out = Paths.get(outDir);
        Path replaysDir = out.resolve("replays");
        Files.createDirectories(replaysDir);

        Path metricsCsv = out.resolve("metrics.csv");
        boolean writeHeader = !Files.exists(metricsCsv);

        try (BufferedWriter metrics = Files.newBufferedWriter(metricsCsv, StandardCharsets.UTF_8,
                Files.exists(metricsCsv) ? java.nio.file.StandardOpenOption.APPEND : java.nio.file.StandardOpenOption.CREATE)) {
            if (writeHeader) {
                metrics.write("timestamp,seed,players,ai,gameIndex,turns,total_books");
                // dynamic player book columns
                for (int i = 1; i <= players; i++) metrics.write(",p" + i + "_books");
                metrics.write(",winners\n");
            }

            for (int i = 0; i < games; i++) {
                long seed = baseSeed + i;
                Result r = runSingleGame(players, aiName, seed);

                // write replay log
                String name = String.format("game_p%d_%s_%d.log", players, aiName, i + 1);
                Path replayFile = replaysDir.resolve(name);
                Files.write(replayFile, r.log.getBytes(StandardCharsets.UTF_8));

                // write metrics row
                String ts = LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME);
                metrics.write(ts + "," + seed + "," + players + "," + aiName + "," + (i + 1) + "," + r.turns + "," + r.totalBooks);
                for (int p = 0; p < players; p++) metrics.write("," + r.booksByPlayer.get(p));
                metrics.write("," + String.join("|", r.winnerNames));
                metrics.write("\n");
            }
        }

        System.out.println("Simulation complete. Metrics: " + metricsCsv + ", replays: " + replaysDir);
    }

    private static class Result {
        int turns;
        int totalBooks;
        List<Integer> booksByPlayer = new ArrayList<>();
        List<String> winnerNames = new ArrayList<>();
        String log;
    }

    private static Result runSingleGame(int players, String aiName, long seed) {
        Random rng = new Random(seed);
        Rules rules = new Rules();
        GameEngine.Config cfg = new GameEngine.Config();
        cfg.enableLogging = true;
        GameEngine engine = new GameEngine(rules, cfg);
        engine.startGame(players);

        // pick AI
        GameEngine.Strategy strategy;
        if ("memory".equalsIgnoreCase(aiName)) {
            strategy = new MemoryAI();
        } else {
            strategy = new RandomAI();
        }

        // Route same strategy to all players
        int turns = 0;
        int safety = 20000;
        while (!engine.checkGameEnd() && safety-- > 0) {
            engine.handleTurn(strategy);
            turns++;
        }

        Result result = new Result();
        result.turns = turns;
        int totalBooks = 0;
        List<Player> plist = engine.getPlayers();
        for (Player p : plist) {
            int b = p.getBooksCompleted();
            totalBooks += b;
            result.booksByPlayer.add(b);
        }
        result.totalBooks = totalBooks;

        // Determine winners
        List<Player> winners = engine.getWinnersByBooks();
        int top = winners.isEmpty() ? 0 : winners.get(0).getBooksCompleted();
        for (Player p : winners) if (p.getBooksCompleted() == top) result.winnerNames.add(p.getName());

        // Capture replay text
        StringBuilder sb = new StringBuilder();
        sb.append("Simulation replay\n");
        sb.append("players=").append(players).append(", ai=").append(aiName).append(", seed=").append(seed).append("\n");
        sb.append(engine.getLog());
        sb.append("Final books:\n");
        for (Player p : plist) sb.append(p.getName()).append(':').append(p.getBooksCompleted()).append('\n');
        result.log = sb.toString();

        return result;
    }

    private static Map<String, String> parseArgs(String[] args) {
        Map<String, String> map = new HashMap<>();
        for (int i = 0; i < args.length; i++) {
            String a = args[i];
            if (a.startsWith("--")) {
                String val = (i + 1 < args.length && !args[i + 1].startsWith("--")) ? args[++i] : "true";
                map.put(a, val);
            }
        }
        return map;
    }

    private static int parseInt(String s, int min, int max, String name) {
        try {
            int v = Integer.parseInt(s);
            if (v < min || v > max) throw new IllegalArgumentException(name + " out of range: " + v);
            return v;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Invalid integer for " + name + ": " + s);
        }
    }

    private static long parseLong(String s, long min, long max, String name) {
        try {
            long v = Long.parseLong(s);
            if (v < min || v > max) throw new IllegalArgumentException(name + " out of range: " + v);
            return v;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Invalid long for " + name + ": " + s);
        }
    }
}
