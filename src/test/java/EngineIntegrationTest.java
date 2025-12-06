import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class EngineIntegrationTest {

    static class TestRules extends Rules {
        @Override
        public int initialDealCount(int players) { return 0; }
        @Override
        public int drawWhenEmptyCount() { return 4; }
    }

    static class EmptyDeck extends Deck {
        @Override public boolean isEmpty() { return true; }
        @Override public int remainingCards() { return 0; }
        @Override public Card drawCard() { return null; }
        @Override public void shuffle() { /* no-op */ }
    }

    static class SmallDeck extends Deck {
        private final Card[] cards;
        private int index; // next index to draw

        SmallDeck(List<Card> orderTopFirst) {
            // We'll draw from 0..n-1 in order
            this.cards = orderTopFirst.toArray(new Card[0]);
            this.index = 0;
        }

        @Override public boolean isEmpty() { return index >= cards.length; }
        @Override public int remainingCards() { return Math.max(0, cards.length - index); }
        @Override public Card drawCard() { return isEmpty() ? null : cards[index++]; }
        @Override public void shuffle() { /* deterministic; no-op */ }
    }

    @Test
    void transfer_creates_book_and_keeps_turn() {
        Rules rules = new TestRules();
        GameEngine.Config cfg = new GameEngine.Config();
        GameEngine engine = new GameEngine(rules, cfg);
        engine.startGameWithDeck(new EmptyDeck(), 2);

        Player p1 = engine.getPlayers().get(0);
        Player p2 = engine.getPlayers().get(1);

        // P1 has two Aces; P2 has two Aces
        p1.addCard(new Card("A", Card.SUIT.Clubs));
        p1.addCard(new Card("A", Card.SUIT.Diamonds));
        p2.addCard(new Card("A", Card.SUIT.Hearts));
        p2.addCard(new Card("A", Card.SUIT.Spades));

        boolean success = engine.askForRank(p1, p2, "A");
        assertTrue(success, "Should transfer when target has rank");
        // With pairs-as-books, four-of-a-kind produces two books
        assertEquals(2, p1.getBooksCompleted(), "P1 should form two books of Aces (pairs)");
        // After extracting book, no Aces remain in hand
        assertFalse(p1.hasRank("A"));
        // P2 became empty and deck was empty, so stays at 0
        assertEquals(0, p2.getHand().size());
    }

    @Test
    void empty_hand_draws_four_when_possible() {
        Rules rules = new TestRules();
        GameEngine.Config cfg = new GameEngine.Config();
        // Prepare a small deck that will be used by the engine's DrawStack
        SmallDeck smallDeck = new SmallDeck(Arrays.asList(
                new Card("2", Card.SUIT.Clubs),
                new Card("3", Card.SUIT.Diamonds),
                new Card("4", Card.SUIT.Hearts),
                new Card("5", Card.SUIT.Spades),
                new Card("6", Card.SUIT.Clubs)
        ));
        GameEngine engine = new GameEngine(rules, cfg);
        engine.startGameWithDeck(smallDeck, 2); // no initial deal due to TestRules

        Player p1 = engine.getPlayers().get(0);
        Player p2 = engine.getPlayers().get(1);

        // Give P2 two cards of rank "K"; P1 none
        p2.addCard(new Card("K", Card.SUIT.Clubs));
        p2.addCard(new Card("K", Card.SUIT.Diamonds));

        // P1 asks P2 for K -> transfers 2, P2 becomes empty and should auto-draw 4 from deck
        boolean success = engine.askForRank(p1, p2, "K");
        assertTrue(success);
        assertEquals(4, p2.getHand().size(), "Empty hand should trigger draw-4 when deck available");
        assertTrue(engine.getStack().size() <= 1, "Deck should have consumed up to 4 cards");
    }
}
