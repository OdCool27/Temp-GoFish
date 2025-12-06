
/**
 * DrawStack wraps a {@link Deck} and provides stack-like semantics on top of it.
 *
 * The stack "top" is composed of any cards pushed via {@link #push(Card)}
 * layered above the remaining cards in the underlying deck. Pop/peek will
 * consume from the pushed stack first, then fall-through to the deck.
 *
 * Operations:
 * - push: O(1)
 * - pop: Amortized O(1)
 * - peek: O(1)
 * - isEmpty: O(1)
 * - size: O(1)
 */
public class DrawStack {
    private final Deck deck;
    private final LinkedStack<Card> pushed = new LinkedStack<>();

    public DrawStack(Deck deck) {
        this.deck = deck;
    }

    public void push(Card card) {
        if (card != null) {
            pushed.push(card);
        }
    }

    public Card pop() {
        if (!pushed.isEmpty()) {
            return pushed.pop();
        }
        return deck.drawCard();
    }

    public Card peek() {
        if (!pushed.isEmpty()) {
            return pushed.peek();
        }
        // Peek the deck's top without removing; we can simulate by temporary pop then push back.
        Card c = deck.drawCard();
        if (c != null) {
            // place it back as top by pushing to our stack
            pushed.push(c);
        }
        return c;
    }

    public boolean isEmpty() {
        return pushed.isEmpty() && deck.isEmpty();
    }

    public int size() {
        return pushed.size() + deck.remainingCards();
    }
}
