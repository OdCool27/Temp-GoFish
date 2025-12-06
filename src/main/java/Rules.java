import java.util.Objects;

/**
 * Rules defines constants and helpers for Go Fish game configuration and rule checks.
 */
public class Rules {

    /** Number of cards each player is initially dealt based on player count. */
    public int initialDealCount(int players) {
        if (players < 2 || players > 4) {
            throw new IllegalArgumentException("Supported players: 2-4");
        }
        return players == 2 ? 7 : 5; // 2 players -> 7, 3-4 players -> 5
    }

    /** When a hand becomes empty, draw this many cards (if available). */
    public int drawWhenEmptyCount() {
        return 4;
    }

    /** Validate a player may ask for the given rank: must hold at least one card of that rank. */
    public void assertValidAsk(Player asker, String rank) {
        Objects.requireNonNull(asker, "asker");
        Objects.requireNonNull(rank, "rank");
        if (!asker.hasRank(rank)) {
            throw new IllegalStateException("Invalid ask: player does not hold rank " + rank);
        }
    }
}
