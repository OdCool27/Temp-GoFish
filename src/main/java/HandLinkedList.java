import java.util.*;

/**
 * HandLinkedList represents a player's hand using a custom doubly-linked list.
 *
 * Operations complexity:
 * - addCard: O(1)
 * - removeNode (when node known): O(1)
 * - findByRank: O(n)
 * - size: O(1)
 * - iterator: O(1) to create; O(n) to traverse
 *
 * Additionally maintains a per-rank counter map to support O(1) book detection.
 */
public class HandLinkedList implements Iterable<Card> {
    private HandNode head;
    private HandNode tail;
    private int size;
    private final Map<String, Integer> rankCount = new HashMap<>();

    public HandLinkedList() {}

    /** Add card to the end of the hand; returns created node for optional external tracking. */
    public HandNode addCard(Card card) {
        if (card == null) throw new IllegalArgumentException("card cannot be null");
        HandNode node = new HandNode(card);
        if (head == null) {
            head = tail = node;
        } else {
            tail.next = node;
            node.prev = tail;
            tail = node;
        }
        size++;
        rankCount.merge(card.getRank(), 1, Integer::sum);
        return node;
    }

    /** Remove the given node from the list in O(1). Safe to call with null (no-op). */
    public void removeNode(HandNode node) {
        if (node == null) return;
        // If node has no links and is not head or tail, it's not part of this list; ignore.
        if (node.prev == null && node.next == null && node != head && node != tail) {
            return;
        }
        // unlink
        if (node.prev != null) node.prev.next = node.next; else head = node.next;
        if (node.next != null) node.next.prev = node.prev; else tail = node.prev;
        node.prev = null; node.next = null;
        size--;
        Card c = node.getCard();
        String r = c.getRank();
        rankCount.computeIfPresent(r, (k, v) -> (v <= 1 ? null : v - 1));
    }

    /** Return nodes containing cards with the given rank. O(n). */
    public List<HandNode> findByRank(String rank) {
        List<HandNode> result = new ArrayList<>();
        if (rank == null) return result;
        HandNode cur = head;
        while (cur != null) {
            if (rank.equals(cur.getCard().getRank())) {
                result.add(cur);
            }
            cur = cur.next;
        }
        return result;
    }

    public boolean hasBook(String rank) {
        Integer cnt = rankCount.get(rank);
        // Pair-based books: a book exists whenever there are at least two of the rank
        return cnt != null && cnt >= 2;
    }

    /**
     * Remove two cards of the given rank if present and return them as a list (in list order).
     * If fewer than two exist, nothing is removed and an empty list is returned.
     */
    public List<Card> extractBook(String rank) {
        if (!hasBook(rank)) return Collections.emptyList();
        List<Card> removed = new ArrayList<>(2);
        int toRemove = 2;
        HandNode cur = head;
        while (cur != null && toRemove > 0) {
            HandNode next = cur.next;
            if (rank.equals(cur.getCard().getRank())) {
                removed.add(cur.getCard());
                removeNode(cur);
                toRemove--;
            }
            cur = next;
        }
        return removed;
    }

    public int size() { return size; }

    /** Create an iterator over the cards in hand from head to tail. */
    @Override
    public Iterator<Card> iterator() {
        return new Iterator<Card>() {
            private HandNode cur = head;
            @Override public boolean hasNext() { return cur != null; }
            @Override public Card next() {
                if (cur == null) throw new NoSuchElementException();
                Card c = cur.getCard();
                cur = cur.next;
                return c;
            }
        };
    }

    /** Snapshot the current hand into a list of cards preserving order. */
    public List<Card> toList() {
        List<Card> out = new ArrayList<>(size);
        for (Card c : this) out.add(c);
        return out;
    }

    /** Build a hand from a list of cards by adding each to the tail. */
    public static HandLinkedList fromList(List<Card> cards) {
        HandLinkedList hand = new HandLinkedList();
        if (cards != null) {
            for (Card c : cards) hand.addCard(c);
        }
        return hand;
    }

    /** Convenience: move up to count cards from the draw stack into this hand. */
    public int drawFrom(DrawStack stack, int count) {
        int drawn = 0;
        while (drawn < count && stack != null && !stack.isEmpty()) {
            Card c = stack.pop();
            if (c == null) break;
            addCard(c);
            drawn++;
        }
        return drawn;
    }
}
