import org.junit.jupiter.api.Test;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

public class SimulationTest {

    /**
     * Strategy router that delegates to per-player strategies so we can run bots with different AIs.
     */
    static class RoutingStrategy implements GameEngine.Strategy {
        private final Map<Player, GameEngine.Strategy> byPlayer;
        private final GameEngine.Strategy defaultStrategy;

        RoutingStrategy(Map<Player, GameEngine.Strategy> byPlayer, GameEngine.Strategy defaultStrategy) {
            this.byPlayer = byPlayer;
            this.defaultStrategy = defaultStrategy;
        }

        private GameEngine.Strategy pick(Player self) {
            GameEngine.Strategy s = byPlayer.get(self);
            return s != null ? s : defaultStrategy;
        }

        @Override
        public Player chooseOpponent(Player self, List<Player> opponents) {
            return pick(self).chooseOpponent(self, opponents);
        }

        @Override
        public String chooseRank(Player self) {
            return pick(self).chooseRank(self);
        }
    }

    private void simulateGame(int players, GameEngine.Strategy defaultStrategy) {
        Rules rules = new Rules();
        GameEngine engine = new GameEngine(rules, new GameEngine.Config());
        engine.startGame(players);
        Map<Player, GameEngine.Strategy> map = new HashMap<>();
        // Assign default strategy to all players (could mix AIs if desired)
        for (Player p : engine.getPlayers()) map.put(p, defaultStrategy);
        RoutingStrategy router = new RoutingStrategy(map, defaultStrategy);

        int safety = 20000; // plenty of turns for completion
        while (!engine.checkGameEnd() && safety-- > 0) {
            engine.handleTurn(router);
        }
        assertTrue(engine.checkGameEnd(), "Game did not finish within safety limit");
        // Validate total books sum to 26 for a standard deck (pairs as books)
        int books = 0;
        for (Player p : engine.getPlayers()) books += p.getBooksCompleted();
        assertEquals(26, books, "All 26 pair-books should be formed by end of game");
        // Winners must be at least one
        assertFalse(engine.getWinnersByBooks().isEmpty());
    }

    @Test
    void manyGamesRunToCompletion_randomAI() {
        RandomAI ai = new RandomAI();
        for (int players : new int[]{2, 3, 4}) {
            for (int i = 0; i < 20; i++) { // 60 total games across player counts
                simulateGame(players, ai);
            }
        }
    }

    @Test
    void memoryAi_gamesRunToCompletion() {
        MemoryAI ai = new MemoryAI();
        for (int i = 0; i < 10; i++) {
            simulateGame(3, ai);
        }
    }
}
