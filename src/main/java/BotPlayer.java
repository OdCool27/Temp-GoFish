/**
 * BotPlayer is a Player with an associated Strategy for automated decisions.
 */
public class BotPlayer extends Player {
    private final GameEngine.Strategy strategy;

    public BotPlayer(String name, GameEngine.Strategy strategy) {
        super(name);
        this.strategy = strategy;
    }

    public GameEngine.Strategy getStrategy() {
        return strategy;
    }
}
