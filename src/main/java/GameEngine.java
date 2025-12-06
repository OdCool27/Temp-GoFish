import java.util.*;

/**
 * GameEngine coordinates the Go Fish gameplay: turn order, asking, transfers, books, and end state.
 *
 * Data structures:
 * - Queue: LinkedQueue<Player> for turn rotation (custom node-based queue).
 * - Hand: HandLinkedList per player (linked list for O(1) removal by node).
 * - Rank index: TreeMap<String, List<HandNode>> constructed as needed to illustrate tree usage.
 */
public class GameEngine {
    public static class Config {
        public boolean enableLogging = false;
        public int drawWhenEmptyCount = 4; // rule default
    }

    public interface Strategy {
        /** Choose whom to ask among opponents. */
        Player chooseOpponent(Player self, List<Player> opponents);
        /** Choose a rank (must be present in self hand per rules). */
        String chooseRank(Player self);
    }

    private final Rules rules;
    private final Config config;
    private final List<Player> players = new ArrayList<>();
    private final LinkedQueue<Player> turnOrder = new LinkedQueue<>();
    private DrawStack stack;
    private final StringBuilder log = new StringBuilder();

    public GameEngine(Rules rules, Config config) {
        this.rules = rules == null ? new Rules() : rules;
        this.config = config == null ? new Config() : config;
    }

    public List<Player> getPlayers() { return players; }

    public DrawStack getStack() { return stack; }

    public String getLog() { return log.toString(); }

    /** Build a rank index (TreeMap) for a player's current hand. */
    public TreeMap<String, List<HandNode>> buildRankIndex(Player p) {
        TreeMap<String, List<HandNode>> index = new TreeMap<>();
        for (Card c : p.getHand()) {
            String r = c.getRank();
            // We cannot get nodes via iterator over cards; perform a scan for nodes of this rank once per unique rank
            if (!index.containsKey(r)) {
                List<HandNode> nodes = p.getHand().findByRank(r);
                index.put(r, nodes);
            }
        }
        return index;
    }

    /** Start a game with a freshly shuffled deck. */
    public void startGame(int playerCount) {
        Deck d = new Deck();
        d.shuffle();
        startGameWithDeck(d, playerCount);
    }

    /** Start a game with an injected deck (useful for deterministic tests). */
    public void startGameWithDeck(Deck deck, int playerCount) {
        if (playerCount < 2 || playerCount > 4) throw new IllegalArgumentException("players 2-4");
        players.clear();
        turnOrder.clear();
        for (int i = 1; i <= playerCount; i++) {
            Player p = new Player("P" + i);
            players.add(p);
            turnOrder.add(p);
        }
        stack = new DrawStack(deck);
        dealInitial();
    }

    private void dealInitial() {
        int deal = rules.initialDealCount(players.size());
        for (Player p : players) {
            p.getHand().drawFrom(stack, deal);
            p.checkAndExtractBooks();
        }
    }

    /** Execute a single turn using the given strategy. Returns the player who will act next. */
    public Player handleTurn(Strategy strategy) {
        if (turnOrder.isEmpty()) return null;
        Player current = turnOrder.peek();
        if (current == null) return null;

        // If player has empty hand:
        // - If deck has cards, enforce empty-hand rule BEFORE asking (draw up to 4)
        // - If deck is empty, skip the turn safely
        if (current.isHandEmpty()) {
            if (stack != null && !stack.isEmpty()) {
                enforceEmptyHandRule(current);
            }
            if (current.isHandEmpty()) { // still empty -> nothing to do this turn
                rotateTurn();
                return turnOrder.peek();
            }
        }

        // Choose target and rank
        List<Player> opponents = new ArrayList<>();
        for (Player p : players) if (p != current) opponents.add(p);
        if (opponents.isEmpty()) return current;
        Player target = strategy.chooseOpponent(current, opponents);
        String rank = strategy.chooseRank(current);

        // Validate per rules
        rules.assertValidAsk(current, rank);
        boolean success = askForRank(current, target, rank);
        if (!success) {
            // Go Fish draws one card
            Card fished = goFish(current);
            // If the fished card matches asked rank, player gets another turn (common rule)
            if (fished != null && rank.equals(fished.getRank())) {
                // current stays on turn
                return current;
            } else {
                rotateTurn();
            }
        }
        // On success, same player continues
        return turnOrder.peek();
    }

    private void rotateTurn() {
        Player p = turnOrder.poll();
        if (p != null) turnOrder.offer(p);
    }

    /**
     * Ask target for all cards of rank. Transfers cards if any found, checks for books. Returns true if any were transferred.
     */
    public boolean askForRank(Player from, Player to, String rank) {
        List<Card> taken = to.removeAllOfRank(rank);
        if (!taken.isEmpty()) {
            from.addCards(taken);
            int formed = from.checkAndExtractBooks();
            if (config.enableLogging) log.append(from.getName()).append(" took ").append(taken.size())
                    .append(" of ").append(rank).append(" from ").append(to.getName())
                    .append("; books +").append(formed).append('\n');
            enforceEmptyHandRule(to);
            return true;
        }
        if (config.enableLogging) log.append(from.getName()).append(" asked ").append(to.getName())
                .append(" for ").append(rank).append(" – Nope! Go Fish!\n");
        return false;
    }

    /** Draw one card from the stack into the player's hand and apply book checks and empty-hand rule. */
    public Card goFish(Player p) {
        if (stack == null || stack.isEmpty()) return null;
        Card c = stack.pop();
        if (c != null) {
            p.addCard(c);
            p.checkAndExtractBooks();
            enforceEmptyHandRule(p);
        }
        return c;
    }

    private void enforceEmptyHandRule(Player p) {
        if (p.isHandEmpty() && stack != null && !stack.isEmpty()) {
            int want = Math.min(config.drawWhenEmptyCount, stack.size());
            for (int i = 0; i < want; i++) {
                Card c = stack.pop();
                if (c == null) break;
                p.addCard(c);
            }
            p.checkAndExtractBooks();
        }
    }

    /** Returns true when game should end per confirmed project rules: all books have been formed. */
    public boolean checkGameEnd() {
        // End when all pair-books (26 total in a standard deck) have been completed
        int books = 0;
        for (Player p : players) books += p.getBooksCompleted();
        return books >= 26; // pairs-as-books -> 26 total books
    }

    /** Return players ordered by books (desc). */
    public List<Player> getWinnersByBooks() {
        List<Player> sorted = new ArrayList<>(players);
        sorted.sort((a, b) -> Integer.compare(b.getBooksCompleted(), a.getBooksCompleted()));
        return sorted;
    }
}
