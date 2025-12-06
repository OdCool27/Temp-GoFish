import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * RandomAI: chooses a random valid opponent and a random rank from self's hand.
 * Complexity: O(h) to collect unique ranks (h = hand size), O(1) choice.
 */
public class RandomAI implements GameEngine.Strategy {
    private final Random rng = new Random();

    @Override
    public Player chooseOpponent(Player self, List<Player> opponents) {
        if (opponents == null || opponents.isEmpty()) return null;
        return opponents.get(rng.nextInt(opponents.size()));
    }

    @Override
    public String chooseRank(Player self) {
        // Collect unique ranks in hand
        List<String> ranks = new ArrayList<>();
        for (Card c : self.getHand()) {
            String r = c.getRank();
            if (!ranks.contains(r)) ranks.add(r);
        }
        if (ranks.isEmpty()) return Deck.RANKS[0];
        return ranks.get(rng.nextInt(ranks.size()));
    }
}
