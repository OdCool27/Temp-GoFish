import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class HandLinkedListTest {

    @Test
    void add_remove_search_basic() {
        HandLinkedList hand = new HandLinkedList();
        HandNode n1 = hand.addCard(new Card("A", Card.SUIT.Clubs));
        HandNode n2 = hand.addCard(new Card("5", Card.SUIT.Hearts));
        HandNode n3 = hand.addCard(new Card("A", Card.SUIT.Spades));

        assertEquals(3, hand.size());

        List<HandNode> aces = hand.findByRank("A");
        assertEquals(2, aces.size());

        hand.removeNode(n2);
        assertEquals(2, hand.size());

        List<HandNode> fives = hand.findByRank("5");
        assertEquals(0, fives.size());

        // Removing same node again should be safe (no-op)
        hand.removeNode(n2);
        assertEquals(2, hand.size());
    }

    @Test
    void forms_book_and_detection() {
        HandLinkedList hand = new HandLinkedList();
        hand.addCard(new Card("K", Card.SUIT.Clubs));
        hand.addCard(new Card("K", Card.SUIT.Diamonds));

        assertTrue(hand.hasBook("K"), "Should detect a book (pair) of Kings");

        List<Card> book = hand.extractBook("K");
        assertEquals(2, book.size());
        assertEquals(0, hand.size());
        assertFalse(hand.hasBook("K"));
    }

    @Test
    void empty_hand_behaviors_and_iterator() {
        HandLinkedList hand = new HandLinkedList();
        assertEquals(0, hand.size());
        assertTrue(hand.findByRank("A").isEmpty());

        // iterator has no elements
        int count = 0;
        for (Card ignored : hand) count++;
        assertEquals(0, count);
    }

    @Test
    void draw_four_when_empty() {
        Deck deck = new Deck();
        deck.shuffle();
        DrawStack stack = new DrawStack(deck);

        HandLinkedList hand = new HandLinkedList();
        int drawn = hand.drawFrom(stack, 4);
        assertEquals(4, drawn);
        assertEquals(4, hand.size());
    }
}
