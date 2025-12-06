import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class Deck {
    Card[] deck = new Card[52];//An array of 52 Cards
    private int topIndex = 51;
    private Random rand = new Random();

    public static final Card.SUIT[] SUITS = {Card.SUIT.Clubs, Card.SUIT.Hearts, Card.SUIT.Spades, Card.SUIT.Diamonds};
    public static final String[] RANKS = {"A", "2", "3", "4", "5", "6", "7", "8", "9", "10", "J", "Q", "K"};


    //Constructors
    public Deck(){
        int index = 0;
        for(Card.SUIT suit : SUITS){
            for(String rank : RANKS){
                deck[index++] = new Card(rank, suit);
            }
        }
    }

    public boolean isEmpty(){
        return topIndex < 0;
    }

    public int remainingCards(){
        return topIndex + 1;
    }

    public void shuffle(){
        // Fisher–Yates shuffle O(n)
        for (int i = topIndex; i > 0; i--) {
            int j = rand.nextInt(i + 1); // 0..i
            Card tmp = deck[j];
            deck[j] = deck[i];
            deck[i] = tmp;
        }
        topIndex = 51; // Resets the draw pointer to full deck after shuffling
    }


    //Draws the top card like a stack pop
    public Card drawCard(){
        if(isEmpty()){
            return null;
        }
        return deck[topIndex--];
    }

    // Deal n cards efficiently as a slice from the top (no element shifting). O(n) to materialize list
    public List<Card> deal(int n) {
        int toDeal = Math.min(n, remainingCards());
        List<Card> hand = new ArrayList<>(toDeal);
        for (int i = 0; i < toDeal; i++) {
            hand.add(drawCard());
        }
        return hand;
    }


    public void printDeck(){
        for(int i = 0; i < topIndex+1; i++){
            System.out.println(deck[i]);
        }
    }




}
