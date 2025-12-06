Complexity Report — Go Fish Engine and Operations

Overview
- Purpose: Summarize the time/space complexities of key operations and provide light measurement guidance using the existing test/simulation harnesses.
- Date: 2025-11-19

Data Structures Recap
- Deck: fixed array of 52 cards; Fisher–Yates shuffle.
- DrawStack: custom `LinkedStack` layered above the deck for push/pop/peek.
- Hand: custom doubly linked list with per-rank counters.
- Turn queue: custom `LinkedQueue<Player>`.
- Rank index (illustrative): `TreeMap<String, List<HandNode>>`.

Theoretical Complexities
- Shuffle (Fisher–Yates): O(n) time, O(1) space over the active range; n ≤ 52.
- Draw a card: O(1).
- Deal k cards: O(k) time, O(k) space for result list.
- Hand add/remove by node: O(1) each; maintain counters in O(1).
- Find by rank: O(h), where h = hand size.
- Book detection: O(1) by counter; extraction removes four in O(h) scan worst-case.
- Ask transfer: O(k) to remove/transfer k cards of a rank (each removal O(1) with linked nodes) plus O(1)–O(h) to check/extract books.
- Go Fish: O(1) draw + O(1)/O(h) to update counters and check a book for the drawn rank.
- Empty-hand rule: up to 4 draws, O(1) each.
- Turn rotation: O(1) per rotation.

Measurement Approach (Lightweight)
1) Enable engine logging: set `GameEngine.Config.enableLogging = true` when constructing the engine. This records high-level actions (asks, transfers) in the engine log via `engine.getLog()`.
2) Run a short game (e.g., via `SimulationTest` or a small driver) and inspect:
   - Number of turns processed
   - Number of successful transfers and Go Fish events
   - Total books formed (= 13 at end of a full game)
3) Since the deck is size 52 and operations are O(1) or linear in hand size, empirical run time grows modestly with player count and remains bounded.

Example (Illustrative Log Excerpt)
```
P1 asked P2 for 7 – Go Fish!
P1 took 2 of 9 from P3; books +0
P1 asked P2 for A – Go Fish!
P2 took 3 of K from P1; books +1
...
```

Interpreting Results
- Transfers and fish events dominate action counts; each is O(1) to O(h) with small constants.
- With 2–4 players, simulation tests in `SimulationTest` complete rapidly and consistently form 13 books, indicating the engine scales appropriately for the problem size.

How to Reproduce
1) Run unit/integration tests (includes simulations):
```
mvn -q test
```
2) To experiment manually with logging, modify the CLI or a small main to construct the engine with `enableLogging = true` and print `engine.getLog()` after the session.

Notes
- The TreeMap rank index is demonstrated via `GameEngine.buildRankIndex(Player)` and is not required for runtime operations.
- For deeper benchmarking, a micro-benchmark harness (e.g., JMH) could be introduced; not necessary for this project’s scope.
