Deck and Draw Stack Design

Overview
- Data structures used:
  - Deck: fixed-size array of 52 `Card` objects. The array provides O(1) indexing and cache-friendly iteration.
  - Draw pointer (`topIndex`): integer that moves downward from 51 to -1 as cards are drawn. This enables O(1) draw operations with no element shifting.
  - DrawStack: a small custom stack (LinkedStack) layered on top of the deck to provide push/pop/peek semantics while still consuming from the deck when the pushed stack is empty.

Card
- Fields: `rank` (String), `suit` (enum `Card.SUIT`).
- Equality: Two cards are equal if both rank and suit match. `equals`/`hashCode` implemented to support set membership and test assertions.
- `toString`: "<rank> of <suit>" for readable display.

Deck
- Backing store: `Card[] deck = new Card[52]` initialized with ranks A..K for each suit.
- Construction: Single pass fill over suits and ranks → O(52) = O(n).
- Shuffle: Fisher–Yates in-place shuffle implemented as:
  - For i from topIndex down to 1: swap element i with element j chosen uniformly from [0, i].
  - Complexity: O(n) time, O(1) extra space. This produces a uniform random permutation assuming a good RNG.
- Draw: `drawCard()` returns `deck[topIndex--]` unless empty.
  - Complexity: O(1) time, O(1) space, no array element shifts.
- Deal: `deal(int n)` repeatedly calls `drawCard()` up to `n` times or until empty, collecting into an `ArrayList` sized to `n`.
  - Complexity: O(k) where k = min(n, remaining), O(k) space for the returned list.

DrawStack
- Purpose: Provide stack semantics (push/pop/peek/isEmpty/size) above the deck for game mechanics that temporarily place cards back on the draw pile or implement special rules.
- Design: Maintains `LinkedStack<Card> pushed` for cards explicitly pushed. `pop()` and `peek()` first consult `pushed`; if empty, they fall through to the deck (for `peek`, we pop one from the deck and push it back to `pushed` to simulate a true peek without consumption).
- Complexity:
  - push: O(1)
  - pop: amortized O(1)
  - peek: O(1)
  - isEmpty/size: O(1)

Algorithm Notes and Rationale
- Fisher–Yates is chosen for its uniformity and O(n) performance. We shuffle over the entire active range [0..topIndex] to guarantee all remaining cards are permuted uniformly; afterwards `topIndex` is reset so the deck is full again.
- Using an array with a moving pointer for draw operations avoids any cost of removal from the middle or front of a list structure; no compaction is necessary.
- `DrawStack` uses a custom node-based `LinkedStack` for efficient stack operations and avoids boxing or synchronization overhead.

Complexity Summary
- Build deck: O(n), n=52.
- Shuffle: O(n) time, O(1) space.
- Draw single: O(1).
- Deal k cards: O(k).
- DrawStack push/pop/peek: O(1) (amortized for pop).

Testing Summary
- Deck build uniqueness: draw all 52 cards and assert uniqueness by `equals/hashCode`.
- Shuffle sanity: two shuffles compared position-wise; expects far fewer than identical positions across full sequence, as a loose randomness sanity check.
- Deal correctness: requesting 7 returns 7, remaining count updated; requesting more than remaining returns only available cards and empties the deck.
- DrawStack behavior: verifies push/pop/peek ordering, size, isEmpty, and exhausting behavior.

Hand (Linked List) Design

Overview
- Data structure: custom doubly linked list of `HandNode` storing `Card` payloads.
- Maintains a per-rank counter map for O(1) book detection and O(1) updates on add/remove.

Operations & Complexity
- addCard(Card): O(1) — append to tail; update `rankCount`.
- removeNode(HandNode): O(1) — unlink using node's prev/next; update `rankCount`.
- findByRank(String): O(n) — linear scan collecting nodes with the given rank.
- hasBook(String): O(1) — check counter equals 4.
- extractBook(String): O(n) in worst case — scans/removes four nodes of that rank; updates counters.
- iterator(): O(1) to create, O(n) to traverse.

Rationale
- Linked list enables O(1) removal when the exact node is known (useful when transferring specific cards between players or forming books).
- Keeping rank counters avoids repeated O(n) scans just to know if a book exists.

Testing Summary (Hand)
- Add/remove/search: verify size changes, node removal correctness, and search results.
- Book formation: adding four of the same rank triggers `hasBook`; `extractBook` removes them.
- Empty-hand behaviors: iterator over empty hand, `findByRank` returns empty, size is 0.
- Drawing into empty hand: helper `drawFrom` draws up to N cards from `DrawStack` (e.g., 4 when empty).

Game Engine & Rules Design

Overview
- The `GameEngine` orchestrates turns, asks, transfers, books, and the end-of-game condition.
- Data structures used:
  - Turn order: custom `LinkedQueue<Player>` for O(1) rotation.
  - Hands: `HandLinkedList` per player for O(1) removal by node and O(1) book checks via counters.
  - Rank index (illustrative): `TreeMap<String, List<HandNode>>` to show a tree-based mapping from rank to nodes.
- `Rules` encapsulates configuration and validations:
  - Initial deal count: 2 players → 7; 3–4 players → 5.
  - Draw-when-empty count: 4 cards (during play only).
  - Ask validation: a player may only ask for a rank they currently hold.

Key Methods
- `startGame(int players)`/`startGameWithDeck(Deck, int)`: initializes players, shuffles deck, wraps into `DrawStack`, deals initial hands, and extracts immediate books.
- `handleTurn(Strategy)`: runs a single turn according to a decision `Strategy` (human/bot). Enforces “extra turn on match after Go Fish”.
- `askForRank(from, to, rank)`: transfers all matching cards; checks for books; applies empty-hand rule to the target when they become empty.
- `goFish(Player)`: draws one card and checks for books; applies empty-hand rule to the acting player if they become empty.
- `checkGameEnd()`: true when pile is empty and all hands are empty.
- `getWinnersByBooks()`: descending order by completed books.

Complexities
- Turn queue rotation: O(1) per rotation.
- Asking for a rank: O(k) to remove/transfer k cards (each removal O(1) with linked list nodes), plus book extraction scans by rank; overall O(h + k) in worst-case per ask where h is hand size to collect ranks for checks.
- `goFish`: O(1) draw + O(h) to update counters and check possible book for the drawn rank.
- Empty-hand rule: draws up to 4 cards one-by-one, O(1) each.
- TreeMap index build (illustrative): O(h log r) to insert r unique ranks if used; our implementation scans unique ranks and attaches node lists.

Design Rationale
- Custom queue provides simple, efficient turn rotation.
- Linked list hands keep removals constant-time when nodes are known, which is beneficial during rank transfers.
- A TreeMap-based rank index is included as a demonstrative tree structure; the engine does not require it for correctness but shows how it could be built.

Testing Summary (Engine & Rules)
- `RulesTest`: initial deal counts; draw-when-empty constant; ask validation.
- `EngineIntegrationTest`: card transfer forming a book; enforcing draw-4 when a hand becomes empty mid-game using a deterministic small deck.

CLI & Packaging

Overview
- `CLI` is a console interface that lets a human play against random bots. It displays a simple menu (New Game, Rules, Exit) and runs a game loop using `GameEngine`.
- `CLIUtils` handles input parsing and hand formatting.
- Entry point is `GoFishDriver` (configured via Maven `exec-maven-plugin`).

Flow
1. User selects “New Game” (2–4 players). Player 1 is human by convention.
2. Engine is started and initial hands dealt.
3. On each iteration, Player 1 is prompted for opponent and rank; bot players act using a random choice strategy.
4. When the game ends, a summary of books and winner(s) is shown, and the user can play again.

AI Strategies (Person E)
- `RandomAI`: picks a random opponent and a random valid rank from the hand.
- `MemoryAI`: computes per-rank frequencies in the hand and asks for the most frequent rank (random tie-break).
- Complexity per decision: O(h) where h is the hand size.

Artifacts & CI
- Simulation tests (`SimulationTest`) run many complete games across player counts to validate stability and correctness (total books = 13).
- GitHub Actions workflow (`.github/workflows/ci.yml`) builds and tests on push/PR using JDK 17.
