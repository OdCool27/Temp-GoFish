import org.junit.jupiter.api.Test;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

public class DeckTest {

    @Test
    void build_has52UniqueCards() {
        Deck deck = new Deck();
        Set<Card> set = new HashSet<>();
        // Draw all 52 cards without shuffle and ensure uniqueness
        for (int i = 0; i < 52; i++) {
            Card c = deck.drawCard();
            assertNotNull(c, "Deck should supply 52 cards");
            assertTrue(set.add(c), "Duplicate card encountered: " + c);
        }
        assertTrue(deck.isEmpty(), "Deck should be empty after 52 draws");
    }

    @Test
    void shuffle_changesOrderWithHighProbability() {
        Deck deck1 = new Deck();
        Deck deck2 = new Deck();
        deck1.shuffle();
        deck2.shuffle();

        // Draw sequences
        List<Card> seq1 = new ArrayList<>();
        List<Card> seq2 = new ArrayList<>();
        for (int i = 0; i < 52; i++) {
            seq1.add(deck1.drawCard());
            seq2.add(deck2.drawCard());
        }

        // Count positions equal
        int equalPositions = 0;
        for (int i = 0; i < 52; i++) {
            if (seq1.get(i).equals(seq2.get(i))) equalPositions++;
        }

        // Expect far fewer than 52 equal positions; allow up to, say, 8 as sanity threshold
        assertTrue(equalPositions < 8, "Shuffles look too similar; equal positions: " + equalPositions);
    }

    @Test
    void deal_returnsRequestedCountOrRemaining() {
        Deck deck = new Deck();
        deck.shuffle();
        List<Card> hand = deck.deal(7);
        assertEquals(7, hand.size());
        assertEquals(45, deck.remainingCards());

        // Deal more than remaining
        List<Card> big = deck.deal(60);
        assertEquals(45, big.size());
        assertTrue(deck.isEmpty());
    }
}
