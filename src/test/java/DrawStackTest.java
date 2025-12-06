import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class DrawStackTest {

    @Test
    void pushPopPeekAndIsEmptyWork() {
        Deck deck = new Deck();
        deck.shuffle();
        DrawStack stack = new DrawStack(deck);

        assertFalse(stack.isEmpty());
        int initialSize = stack.size();

        Card c1 = new Card("A", Card.SUIT.Spades);
        Card c2 = new Card("K", Card.SUIT.Hearts);
        stack.push(c1);
        stack.push(c2);

        assertEquals(initialSize + 2, stack.size());
        assertEquals(c2, stack.peek(), "Peek should see last pushed");
        assertEquals(c2, stack.pop(), "Pop should remove last pushed");
        assertEquals(c1, stack.pop(), "Pop should then remove previous pushed");

        // Now should continue popping from deck
        Card topFromDeck = stack.peek();
        assertNotNull(topFromDeck);
        assertEquals(initialSize, stack.size(), "Two pushes and two pops should restore size");
    }

    @Test
    void popAllExhausts() {
        Deck deck = new Deck();
        DrawStack stack = new DrawStack(deck);
        int count = 0;
        while (!stack.isEmpty()) {
            assertNotNull(stack.pop());
            count++;
        }
        assertEquals(52, count);
        assertNull(stack.pop());
        assertNull(stack.peek());
        assertTrue(stack.isEmpty());
        assertEquals(0, stack.size());
    }
}
