public class Card {
    private String rank;
    private SUIT suit;

    public enum SUIT {Clubs, Diamonds, Hearts, Spades}

    //Constructors
    public Card(){
        this.rank = "";
        this.suit = null;
    }

    public Card(String rank, SUIT suit) {
        this.rank = rank;
        this.suit = suit;
    }

    public Card(Card card){
        this.rank = card.rank;
        this.suit = card.suit;
    }

    //Setters & Getters

    public String getRank() {
        return rank;
    }

    public void setRank(String rank) {
        this.rank = rank;
    }

    public SUIT getSuit() {
        return suit;
    }

    public void setSuit(SUIT suit) {
        this.suit = suit;
    }

    @Override
    public String toString() {
        return rank + " of " + suit;
    }

    //DISPLAY METHOD
    public void display(){
        System.out.println(this);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Card card = (Card) o;
        if (rank == null) {
            if (card.rank != null) return false;
        } else if (!rank.equals(card.rank)) {
            return false;
        }
        return suit == card.suit;
    }

    @Override
    public int hashCode() {
        int result = rank != null ? rank.hashCode() : 0;
        result = 31 * result + (suit != null ? suit.hashCode() : 0);
        return result;
    }
}
