import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/**
 * Player holds a hand and tracks completed books (pairs: two of the same rank).
 */
public class Player {
    private final String name;
    private final HandLinkedList hand = new HandLinkedList();
    private int booksCompleted = 0;

    public Player(String name) {
        this.name = name;
    }

    public String getName() { return name; }

    public HandLinkedList getHand() { return hand; }

    public boolean hasRank(String rank) {
        return !hand.findByRank(rank).isEmpty();
    }

    public void addCard(Card c) { hand.addCard(c); }

    public void addCards(List<Card> cards) {
        if (cards == null) return;
        for (Card c : cards) {
            hand.addCard(c);
        }
    }

    /** Remove all cards of the given rank from this player's hand and return them. */
    public List<Card> removeAllOfRank(String rank) {
        List<Card> removed = new ArrayList<>();
        List<HandNode> nodes = hand.findByRank(rank);
        for (HandNode n : nodes) {
            removed.add(n.getCard());
            hand.removeNode(n);
        }
        return removed;
    }

    /** Scan the hand and extract any completed books, incrementing count. Returns number of books formed now. */
    public int checkAndExtractBooks() {
        int formed = 0;
        // Iterate through possible ranks by looking at current cards
        // Gather unique ranks present
        List<String> ranksSeen = new ArrayList<>();
        for (Card c : hand) {
            String r = c.getRank();
            if (!ranksSeen.contains(r)) ranksSeen.add(r);
        }
        for (String r : ranksSeen) {
            while (hand.hasBook(r)) {
                List<Card> book = hand.extractBook(r);
                if (!book.isEmpty()) {
                    booksCompleted++;
                    formed++;
                } else {
                    break;
                }
            }
        }
        return formed;
    }

    public int getBooksCompleted() { return booksCompleted; }

    public boolean isHandEmpty() { return hand.size() == 0; }
}
