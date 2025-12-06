/**
 * HandNode is a node in a doubly-linked list representing a player's hand.
 * It stores a {@link Card} payload and prev/next links so removal is O(1)
 * when the node reference is known.
 */
public class HandNode {
    HandNode prev;
    HandNode next;
    private final Card card;

    public HandNode(Card card) {
        this.card = card;
    }

    public Card getCard() {
        return card;
    }
}
