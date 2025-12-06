AI Simulation Report

Overview
- Purpose: Validate stability (no exceptions), termination, and a rough fairness sanity check of the AI strategies.
- Strategies implemented:
  - RandomAI: chooses random opponent and random rank from hand.
  - MemoryAI (heuristic): asks for the rank with the highest count in its hand (break ties randomly).

Method
- We run automated simulations using `SimulationTest` (JUnit). For each test game:
  - Initialize `GameEngine` with standard `Rules` and a shuffled `Deck`.
  - Assign the selected AI to all seats via a routing `Strategy`.
  - Step the engine until `checkGameEnd()` becomes true or a large safety bound is reached.
  - Assert that: (1) the game completes within the bound; (2) the sum of books across players is 26 (pairs-as-books); (3) there is at least one winner.

Key Results (typical local runs)
- RandomAI: 2–4 player games complete reliably within the safety bound. The total number of books is always 26.
- MemoryAI: 3-player games also complete reliably with 26 total books.
- We did not hard-assert a specific win distribution to avoid flakiness, but spot checks show no extreme skew over tens of games.

Generating Replays and Metrics
- Use the simulation harness to create replay logs and a metrics CSV:
```
mvn -q exec:java -Dexec.mainClass=SimulationRunner -Dexec.args="--games 10 --players 2 --ai random --out docs"
```
Outputs:
- Replays: `docs/replays/*.log`
- Metrics: `docs/metrics.csv`

Complexity Notes
- Decision time per AI turn is dominated by collecting unique ranks or computing per-rank frequencies over the hand size h:
  - RandomAI: O(h)
  - MemoryAI: O(h)
- Engine operations (asking, transfers, book checks) maintain their documented complexities; the linked list hand keeps removals O(1) once nodes are known.

How to Run Locally
```
mvn -q test -Dtest=SimulationTest
```

Future Improvements
- Extend MemoryAI with opponent memory (track observed gives) to bias opponent selection.
- Add logging with seeds for reproducibility across runs.