# Problem 109: Permutation game

## 1. Problem overview

| Attribute | Details |
|---|---|
| Problem number | 109 |
| Platform | HackerRank |
| Problem title | Permutation game |
| Difficulty | Medium |
| Category | Dynamic programming |
| Primary pattern | Subset minimax |
| Secondary patterns | Inversion masks, bit manipulation |
| Data structures | Boolean state arrays, bit masks |
| Programming language | Java |
| Java compatibility | Java 17 target, tested on Java 8, 17 and 21 |
| Optimal time complexity | O(n² + n·2ⁿ) |
| Auxiliary space complexity | O(2ⁿ) |
| Problem URL | [Official challenge](https://www.hackerrank.com/challenges/permutation-game/problem) |
| Verification status | Verified |

## 2. Problem statement

Alice and Bob alternate removing one entry from a permutation while preserving the order of the others. The first move that leaves a strictly increasing nonempty sequence wins. Alice starts. Return the winner under optimal play.

## 3. Constraints

There are 1–100 cases with 2–15 entries. Each is a permutation of 1 through n and contains at least one inversion initially.

## 4. Input and output format

### Input format

Read t, then n followed by n permutation entries for each case.

### Output format

Return Alice or Bob with the stated capitalization.

### Function signature

```java
public static String permutationGame(List<Integer> arr)
```

### Sample input

Official sample.

```text
2
3
1 3 2
5
5 3 2 1 4
```

### Sample output

```text
Alice
Bob
```

### Sample explanation

For [1,3,2], Alice can delete 3 and win immediately. In the second sample Bob can force the win after any opening deletion.

## 5. Interview explanation

I encode the remaining positions as a bit mask. Different deletion orders can leave the same positions, and the next player’s prospects only depend on that set. That makes memoized game search or bottom-up subset DP a good fit for fifteen elements. An already increasing state is losing for the player who would move next because the previous player has won. For other states, one deletion to a losing child makes the current state winning. I classify masks as increasing by looking at the first retained element and checking its precomputed later inversions against the remainder. Every child clears a bit so it has a lower numeric mask, which lets me evaluate iteratively. The worst case is n times two to the n states and moves, with two Boolean flags per mask. I would test a descending triple because its opening player loses.

## 6. Algorithmic intuition and pattern recognition

The future game depends only on which indices remain. Inversion masks let the increasing-state test reuse the classification of the subset without its first position.

## 7. Approach 1 — Brute-force solution

### Intuition

Recursively try every legal deletion sequence until the retained sequence is increasing.

### Algorithm

1. Check whether the remaining sequence is increasing.
2. If not, remove each element in turn and solve the reduced game.
3. Win if at least one child is losing.

### Pseudocode

```text
win(seq):
    if seq is sorted: return false
    for each retained position i:
        if not win(seq without i): return true
    return false
```

### Complexity

Time O(n·n!) upper bound. Auxiliary space O(n²) with copied lists.

### Limitations

Different orders repeatedly reach the same subset, and recursive copies add allocation cost.

## 8. Approach 2 — Improved solution

Memoize visited bit masks in a top-down search and scan retained elements to test increasing order.

Time O(n·2ⁿ). Auxiliary space O(2ⁿ). Top-down evaluation can visit fewer masks. The bottom-up implementation has predictable work and computes sortedness in constant time per mask after preprocessing.

## 9. Approach 3 — Optimal solution

### 9.1 Core insight

A state is losing if it is terminal or every available child is winning. Both decreasing mask size and increasing numeric mask order respect the dependencies.

### 9.2 Algorithm

1. Build a mask of smaller values appearing after each index.
2. For every mask remove its least significant bit to compute the increasing flag from the rest.
3. If still unsorted, check the winning flag of every one-removal child.
4. Return the player indicated by the full-mask flag.

### 9.3 Data structure selection

Bit masks encode indices without materializing subsequences. Separate booleans distinguish a terminal state from an unsorted losing state during evaluation.

### 9.4 Pseudocode

```text
increasing[0] = true
for mask from 1 up to full:
    rest = mask without its first position
    increasing[mask] = increasing[rest] and no first-to-rest inversion
    if not increasing[mask]:
        winning[mask] = any child from deleting one bit is losing
```

### 9.5 Algorithm visualization

Section 12 traces why each single-deletion child of a descending triple is winning.

## 10. Optimal Java code solution

Replace the supplied `Result` class with the class below. Put its imports with the starter imports and retain the supplied driver.

```java
import java.util.*;

class Result {
    public static String permutationGame(List<Integer> arr) {
        int[] values = arr.stream().mapToInt(Integer::intValue).toArray();
        int[] smallerLater = new int[values.length];
        for (int i = 0; i < values.length; i++) {
            for (int j = i + 1; j < values.length; j++) {
                if (values[i] > values[j]) {
                    smallerLater[i] |= 1 << j;
                }
            }
        }

        int states = 1 << values.length;
        boolean[] increasing = new boolean[states];
        boolean[] winning = new boolean[states];
        increasing[0] = true;
        for (int mask = 1; mask < states; mask++) {
            int first = Integer.numberOfTrailingZeros(mask);
            int rest = mask & (mask - 1);
            increasing[mask] = increasing[rest] && (smallerLater[first] & rest) == 0;
            if (increasing[mask]) {
                continue;
            }
            for (int choices = mask; choices != 0; choices &= choices - 1) {
                int chosen = Integer.lowestOneBit(choices);
                if (!winning[mask ^ chosen]) {
                    winning[mask] = true;
                    break;
                }
            }
        }
        return winning[states - 1] ? "Alice" : "Bob";
    }
}
```

## 11. Code walkthrough

- smallerLater contains only inversions originating at its indexed position.
- Clearing the lowest bit gives the remainder and its already computed increasing flag.
- The choices loop visits exactly the set bits, stopping if a losing child is found.

## 12. Detailed dry run

### Input

```text
1
3
3 2 1
```

### Initial state

Masks use bits 0, 1 and 2 for values 3, 2 and 1. Empty and singleton masks are increasing.

### Step-by-step execution

| Step | Current element/state | Operation | Updated state | Result |
|---:|---|---|---|---|
| 1 | 001, 010, 100 | Identify terminal singletons | All lose for the would-be next player | Losing |
| 2 | 011, 101, 110 | Each descending pair can delete to a singleton | All pairs marked winning | Winning |
| 3 | 111 | Try deleting one index | Every child is a winning pair | Full mask losing for Alice |

### Final output

```text
Bob
```

## 13. Proof of correctness

For a nonempty mask, its retained sequence is increasing exactly if the remainder is increasing and the first retained value forms no inversion with the remainder. The inversion test establishes this equivalence for every mask by induction. A terminal state is losing for the next player by the game rule. For every nonterminal state, game optimality gives a win precisely when a move leaves a losing state. Each successor mask is smaller, so the table computes this recurrence exactly. The full mask starts with Alice to move.

## 14. Time and space complexity analysis

### Time complexity

There are 2ⁿ masks for n entries. Each checks up to n deletions after an O(n²) inversion preprocessing pass, for O(n²+n·2ⁿ).

### Space complexity

The two boolean arrays cover 2ⁿ states and the inversion masks hold n ints. There is no recursion stack.

### Approach comparison

| Approach | Time | Auxiliary space | Trade-off |
|---|---|---|---|
| Baseline | O(n·n!) upper bound | O(n²) with copied lists | Direct game-tree recurrence |
| Memoized minimax | O(n·2ⁿ) | O(2ⁿ) | May visit fewer states, incurs recursion |
| Recommended | O(n² + n·2ⁿ) | O(2ⁿ) | Iterative state reuse and constant-time terminal checks |

## 15. Edge cases and boundary conditions

- Any valid two-element input is descending and Alice wins.
- An unsorted state can be losing despite having moves.
- An increasing child ends the game immediately, even when several entries remain.

## 16. Test cases and expected results

The fixtures below ran locally on all three Java runtimes. Input and output cells preserve line order.

| Test case | Input | Expected output | Purpose | Verification |
|---|---|---|---|---|
| TC01 | 2<br>3<br>1 3 2<br>5<br>5 3 2 1 4 | Alice<br>Bob | Official sample | TESTED |
| TC02 | 1<br>2<br>2 1 | Alice | Minimum permutation | TESTED |
| TC03 | 1<br>4<br>1 2 4 3 | Alice | One deletion creates a longer increasing sequence | TESTED |
| TC04 | 1<br>4<br>4 3 2 1 | Alice | Even-length decreasing permutation | TESTED |
| TC05 | 1<br>3<br>3 2 1 | Bob | Detailed dry run | TESTED |
| TC06 | Maximum 15-element game (generated) | Bob | Maximum 15-element game | TESTED |

## 17. Common mistakes and interview pitfalls

- Continuing play from an increasing state changes the winning condition.
- A mask must preserve original index order, since sorting the retained values destroys the game state.
- Using only the remaining element count misses different states with distinct inversion patterns.

## 18. Interview follow-up questions and answers

- **How would you recover a winning move?** Store a bit whose removal reaches a losing child or rescan the full mask after computing the table.
- **What if equal values were allowed in a strictly increasing game?** Treat earlier values greater than or equal to a later value as conflicts.
- **Can you avoid full table traversal?** Yes. Top-down memoization only solves children explored from the starting mask.

## 19. Key takeaways and revision notes

If actions remove items without reordering them, position subsets often remove duplicate game-tree states.

- Time O(n² + n·2ⁿ).
- Auxiliary space O(2ⁿ).

## 20. References and validation status

- Official specification and Java starter. [HackerRank — Permutation game](https://www.hackerrank.com/challenges/permutation-game/problem)
- **VERIFIED**. The public statement and Java submission contract agree for the implemented behavior.
- **COMPILED**. JDK 17 compiled the code in Java 8 and Java 17 release modes.
- **TESTED**. 1 official sample fixture(s), 3 additional fixture(s), the dry run and 1 stress or numeric-width fixture(s) passed on each of Java 8, 17 and 21.
- **DIFFERENTIAL_TESTED**. 100 generated comparisons passed on each JVM with seed 1729. The reference used recursive minimax over materialized sequences.
- HackerRank acceptance **UNVERIFIED**. No platform submission was made.
