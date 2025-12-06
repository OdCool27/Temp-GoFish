import java.util.*;

/**
 * MemoryAI: a slightly smarter AI that prefers asking for the rank it has the
 * most copies of (max-frequency heuristic). If multiple ranks tie, pick one at
 * random. Opponent selection is random among available opponents.
 *
 * Complexity: O(h) to compute rank frequencies per decision (h = hand size).
 */
public class MemoryAI implements GameEngine.Strategy {
    private final Random rng = new Random();

    @Override
    public Player chooseOpponent(Player self, List<Player> opponents) {
        if (opponents == null || opponents.isEmpty()) return null;
        return opponents.get(rng.nextInt(opponents.size()));
    }

    @Override
    public String chooseRank(Player self) {
        Map<String, Integer> freq = new HashMap<>();
        for (Card c : self.getHand()) {
            freq.merge(c.getRank(), 1, Integer::sum);
        }
        if (freq.isEmpty()) return Deck.RANKS[0];
        int best = -1;
        List<String> candidates = new ArrayList<>();
        for (Map.Entry<String, Integer> e : freq.entrySet()) {
            int f = e.getValue();
            if (f > best) {
                best = f;
                candidates.clear();
                candidates.add(e.getKey());
            } else if (f == best) {
                candidates.add(e.getKey());
            }
        }
        return candidates.get(rng.nextInt(candidates.size()));
    }
}
