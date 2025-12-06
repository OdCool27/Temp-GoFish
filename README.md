Go Fish — Console (Java)

Overview
- This project implements the classic “Go Fish” card game with a focus on data structures:
  - Deck: fixed array + Fisher–Yates shuffle
  - Draw stack: stack layered over the deck
  - Hand: custom doubly linked list with O(1) removals and rank counters
  - Turn order: queue
  - Rank index demo: TreeMap

What’s Included
- Core game logic (`GameEngine`, `Rules`, `Player`)
- CLI for interactive play (`CLI`, `CLIUtils`, launched via `GoFishDriver`)
- Unit and integration tests (JUnit 5)
- Documentation: `docs/design.md` and `docs/rules.md`
 - AIs: `RandomAI`, `MemoryAI`, `BotPlayer`; simulation tests and report

Requirements
- Java 17+
- Maven 3.8+

Build & Test
```
mvn -q -e -DskipTests=false test
```

Run the CLI
```
mvn -q exec:java
# or explicitly
mvn -q exec:java -Dexec.mainClass=GoFishDriver
```

Rules
See the full rules in `docs/rules.md`.

AI & Simulations
- Two AI strategies are provided:
  - `RandomAI` — random opponent and random valid rank from hand.
  - `MemoryAI` — picks the rank you have the most copies of (random tie-break).
- Automated simulations validate stable completion and outcomes. Quick options:
  - Run the test-only simulation:
    ```
    mvn -q test -Dtest=SimulationTest
    ```
  - Produce replay logs and a metrics CSV with the simulation harness:
    ```
    mvn -q exec:java -Dexec.mainClass=SimulationRunner -Dexec.args="--games 10 --players 2 --ai random --out docs"
    ```
    Outputs:
    - Replays: `docs/replays/*.log`
    - Metrics CSV: `docs/metrics.csv`
    You can customize with flags: `--games <N>`, `--players 2|3|4`, `--ai random|memory`, `--seed <long>`, `--out <dir>`.
See `docs/SimulationReport.md` for notes.

Gameplay Rules (Summary)
- 2 players dealt 7 cards; 3–4 players dealt 5 cards.
- On your turn, ask a specific opponent for a rank you hold.
- If they have any, they must give all of them; you continue your turn.
- If not, “Go Fish” (draw 1). If it matches your asked rank, go again; otherwise next player.
- Make books as pairs (two of the same rank) to score points.
- If your hand becomes empty during play, draw up to 4 cards from the pile.
- Game ends when all 26 pair-books have been formed; most books wins.

Sample Session (excerpt)
```
==== Go Fish ====
1) New Game
2) Rules
3) Exit
Choose an option: 1
Number of players (2-4): 2
Starting a game with 2 player(s). You will be Player 1.
P1 hand: [Q of Hearts, 7 of Spades, ...]
Books:
 - P1: 0
 - P2: 0
Opponents:
1) P2
Choose opponent number: 1
Choose rank to ask for (Q, 7, ...): Q
P1 hand size: 7
P2 hand size: 7
----
...
Game over! Final books:
P2: 4
P1: 3
Winner: P2
Play again? (y/n): n
```

Project Structure (selected)
- `src/main/java`:
  - `Card`, `Deck`, `DrawStack`
  - `HandNode`, `HandLinkedList`
  - `Player`, `Rules`, `GameEngine`
  - `CLIUtils`, `CLI`, `GoFishDriver`
  - `Main` (CLI launcher), `GameController` (legacy placeholder; GUI removed)
- `src/test/java`: JUnit 5 tests for deck, stack, hand, rules, engine, and CLI utilities
- `src/test/java/SimulationTest.java`: runs many full games with AIs for stability
- `docs/design.md`: DS rationale + complexities
- `docs/rules.md`: complete rules
- `docs/SimulationReport.md`: AI approaches + basic results
 - `docs/ComplexityReport.md`: summarized Big-O and light measurement guidance

Code Style & CI
- Standard Java conventions. Tests use JUnit 5 and Maven Surefire.
- GitHub Actions workflow at `.github/workflows/ci.yml` builds and tests on push/PR with JDK 17.

Notes
- The CLI keeps things simple: Player 1 is human; other seats are random bots.
- For deterministic testing, use `GameEngine.startGameWithDeck` in tests to inject custom decks.
 - JavaFX GUI was removed for this project; the game runs in the console via `GoFishDriver`.
