import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class RulesTest {

    @Test
    void initialDealCountByPlayers() {
        Rules r = new Rules();
        assertEquals(7, r.initialDealCount(2));
        assertEquals(5, r.initialDealCount(3));
        assertEquals(5, r.initialDealCount(4));
        assertThrows(IllegalArgumentException.class, () -> r.initialDealCount(1));
        assertThrows(IllegalArgumentException.class, () -> r.initialDealCount(5));
    }

    @Test
    void drawWhenEmptyIsFour() {
        Rules r = new Rules();
        assertEquals(4, r.drawWhenEmptyCount());
    }

    @Test
    void assertValidAskChecksHand() {
        Rules r = new Rules();
        Player p = new Player("P");
        // No rank yet
        assertThrows(IllegalStateException.class, () -> r.assertValidAsk(p, "A"));
        p.addCard(new Card("A", Card.SUIT.Clubs));
        assertDoesNotThrow(() -> r.assertValidAsk(p, "A"));
    }
}
