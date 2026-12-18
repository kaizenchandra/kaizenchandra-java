# Problem 132: Misère Nim

## 1. Problem overview

| Attribute | Details |
|---|---|
| Problem number | 132 |
| Platform | HackerRank |
| Problem title | Misère Nim |
| Difficulty | Easy |
| Category | Mathematics |
| Primary pattern | Misère Nim xor and parity |
| Secondary patterns | Game theory, bit manipulation |
| Data structures | XOR accumulator and all-one flag |
| Programming language | Java |
| Java compatibility | Java 17 target, tested on Java 8, 17 and 21 |
| Optimal time complexity | O(n) |
| Auxiliary space complexity | O(1) |
| Problem URL | [Official challenge](https://www.hackerrank.com/challenges/misere-nim-1/problem) |
| Verification status | Verified |

## 2. Problem statement

On a turn, remove any positive number of stones from exactly one pile. The player taking the last stone loses. Determine who wins if both players play optimally.

## 3. Constraints

There are 1–100 test cases, with 1–100 piles each and 1–10⁹ stones per pile. Simulation across all possible removals is infeasible, but xor fits int.

## 4. Input and output format

### Input format

Read T, then a pile count and that many positive sizes for each game.

### Output format

Return First or Second with the exact capitalization.

### Function signature

```java
public static String misereNim(List<Integer> s)
```

### Sample input

Official sample.

```text
2
2
1 1
3
2 1 3
```

### Sample output

```text
First
Second
```

### Sample explanation

With two singleton piles, First leaves one stone for Second to take and lose. In [2,1,3] there are larger piles and the xor is zero, making Second the winner.

## 5. Interview explanation

I split the state by whether every pile has size one. In that terminal phase each move removes exactly one pile, so an even number lets the first player avoid taking the last stone. If there are bigger piles, the ordinary Nim xor still determines the winner, but I need to explain the transition. With at least two large piles, a normal xor-zero move leaves at least one large pile. With just one large pile, I can reduce it to zero or one so the opponent gets an odd number of singleton piles. A position with a large pile and xor zero necessarily has at least two large piles. These facts establish the losing-state characterization, and a single scan gives both the xor and the all-one flag.

## 6. Algorithmic intuition and pattern recognition

Misère play changes the singleton endgame. The xor invariant remains valid in positions with large piles, provided the move into the singleton phase hands over an odd count.

## 7. Approach 1 — Brute-force solution

### Intuition

Explore every removal with exact minimax.

### Algorithm

1. For each pile try all smaller sizes, including zero.
2. Determine whether the opponent wins after that move.
3. A player with no stones left to remove wins because the previous player took the last one.

### Pseudocode

```text
win(empty) = true
win(state) = any legal successor with win(successor) == false
```

### Complexity

Time Exponential game-tree work. Auxiliary space O(S+n) with in-place recursion.

### Limitations

With S total stones, even initial branching is too large at the published pile sizes.

## 8. Approach 2 — Improved solution

Memoize multisets of pile sizes and reuse equivalent successor outcomes.

Time O(S·product(s[i]+1)) upper bound. Auxiliary space O(n·product(s[i]+1)). Canonicalizing heaps saves repeated positions, but the number of subconfigurations is still prohibitive.

## 9. Approach 3 — Optimal solution

### 9.1 Core insight

Losing positions are odd all-one states and xor-zero states with a large pile.

### 9.2 Algorithm

1. Compute the xor of all piles and track whether every size is one.
2. If all piles are one, return First exactly when their count is even.
3. Otherwise return First exactly when the xor is nonzero.

### 9.3 Data structure selection

Store only the xor and whether a pile bigger than one has appeared.

### 9.4 Pseudocode

```text
X = xor of piles
if all piles are one: firstWins = count is even
else: firstWins = X != 0
```

### 9.5 Algorithm visualization

Section 12 traces the transition from a large pile to an odd all-one state.

## 10. Optimal Java code solution

Replace the supplied `Result` class with the class below. Put its imports with the starter imports and retain the supplied driver.

```java
import java.util.*;

class Result {
    public static String misereNim(List<Integer> s) {
        int xor = 0;
        boolean allOne = true;
        for (int stones : s) {
            xor ^= stones;
            allOne &= stones == 1;
        }
        boolean firstWins = allOne ? s.size() % 2 == 0 : xor != 0;
        return firstWins ? "First" : "Second";
    }
}
```

## 11. Code walkthrough

- The running xor remembers parity of each bit across the piles.
- The all-one rule overrides the usual Nim criterion only when every size is one.
- The ternary selects exact output text after classifying the position.

## 12. Detailed dry run

### Input

```text
1
4
1 1 1 4
```

### Initial state

The xor is zero and allOne is true before scanning.

### Step-by-step execution

| Step | Current element/state | Operation | Updated state | Result |
|---:|---|---|---|---|
| 1 | Three singleton piles | XOR 1 three times | X=1, allOne=true | — |
| 2 | Pile 4 | XOR 4 and clear allOne | X=5 | First can win |
| 3 | Witness move | Remove the entire size-four pile | Three singleton piles for Second | Second takes last |

### Final output

```text
First
```

## 13. Proof of correctness

Odd all-one positions can only move to even all-one positions. Even all-one states with at least one move can give an odd state to the opponent. A zero-xor state with a large pile always has at least two large piles, since one large value xor a singleton parity bit cannot be zero. Any move changes its xor and retains a large pile, so it moves to a winning class.

A nonzero-xor state with at least two large piles has a zero-xor move: choose a pile containing the highest set bit of X and replace value a with a xor X, which is smaller. At least one large pile remains. With exactly one large pile, reduce it to zero or one to yield an odd singleton count. This exhausts all nonempty positions and proves the classification.

## 14. Time and space complexity analysis

### Time complexity

For n piles one xor and classification check per pile costs O(n).

### Space complexity

The accumulators use O(1) auxiliary space. The input sizes and scalar return are separate.

### Approach comparison

| Approach | Time | Auxiliary space | Trade-off |
|---|---|---|---|
| Baseline | Exponential game-tree work | O(S+n) with in-place recursion | Explicit misère rules |
| Memoized minimax | O(S·product(s[i]+1)) upper bound | O(n·product(s[i]+1)) | Useful only for small heaps |
| Recommended | O(n) | O(1) | Solves the game in one scan |

## 15. Edge cases and boundary conditions

- One singleton is immediately losing for First.
- A single pile larger than one is winning for First.
- Equal large pairs have xor zero and give Second the win.

## 16. Test cases and expected results

The fixtures below ran locally on all three Java runtimes. Input and output cells preserve line order.

| Test case | Input | Expected output | Purpose | Verification |
|---|---|---|---|---|
| TC01 | 2<br>2<br>1 1<br>3<br>2 1 3 | First<br>Second | Official sample | TESTED |
| TC02 | 1<br>1<br>1 | Second | One singleton | TESTED |
| TC03 | 1<br>1<br>9 | First | One large pile | TESTED |
| TC04 | 1<br>2<br>7 7 | Second | Two equal large piles | TESTED |
| TC05 | 1<br>4<br>1 1 1 4 | First | Detailed dry run | TESTED |
| TC06 | Maximum pile size and count (generated) | Second | Maximum pile size and count | TESTED |

## 17. Common mistakes and interview pitfalls

- Using ordinary Nim on all-one states reverses the result.
- An xor-zero state is about bit parity, not sum parity.
- Stopping after seeing a large pile skips the rest of the xor calculation.

## 18. Interview follow-up questions and answers

- **How can you return a winning move?** Leave an odd singleton count when only one large pile remains, otherwise use the highest differing bit to force xor zero.
- **What if the last move wins?** Drop the all-one exception and use ordinary Nim xor only.
- **Why can an xor-zero state never have exactly one large pile?** Singleton piles only affect bit zero, leaving a high bit of the large pile uncanceled.

## 19. Key takeaways and revision notes

Detect the forced all-one endgame first. Away from it, xor-zero versus nonzero classifies the position.

- Time O(n).
- Auxiliary space O(1).

## 20. References and validation status

- Official specification and Java starter. [HackerRank — Misère Nim](https://www.hackerrank.com/challenges/misere-nim-1/problem)
- **VERIFIED**. The public statement and Java submission contract agree for the implemented behavior.
- **COMPILED**. JDK 17 compiled the code in Java 8 and Java 17 release modes.
- **TESTED**. 1 official sample or worked-example fixture(s), 3 additional fixture(s), the dry run and 1 stress or numeric-width fixture(s) passed on each of Java 8, 17 and 21.
- **DIFFERENTIAL_TESTED**. 100 generated comparisons passed on each JVM with seed 1729. The reference used recursive minimax over small sorted pile multisets with the last move losing.
- HackerRank acceptance **UNVERIFIED**. No platform submission was made.
