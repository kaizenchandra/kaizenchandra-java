# Problem 133: Tower Breakers

## 1. Problem overview

| Attribute | Details |
|---|---|
| Problem number | 133 |
| Platform | HackerRank |
| Problem title | Tower Breakers |
| Difficulty | Easy |
| Category | Mathematics |
| Primary pattern | Symmetry and parity |
| Secondary patterns | Game theory, mirror strategy |
| Data structures | Scalar parity and height checks |
| Programming language | Java |
| Java compatibility | Java 17 target, tested on Java 8, 17 and 21 |
| Optimal time complexity | O(1) |
| Auxiliary space complexity | O(1) |
| Problem URL | [Official challenge](https://www.hackerrank.com/challenges/tower-breakers-1/problem) |
| Verification status | Verified |

## 2. Problem statement

There are n identical towers of initial height m. A move changes one tower to a strictly smaller positive divisor of its current height. Player 1 starts, and whoever has no move loses.

## 3. Constraints

There are 1–100 cases with 1≤n,m≤10⁶. Positive tower heights strictly decrease on any move.

## 4. Input and output format

### Input format

Read t, then a line n m for each game.

### Output format

Return 1 if the first player wins or 2 if the second player wins.

### Function signature

```java
public static int towerBreakers(int n, int m)
```

### Sample input

Official sample.

```text
2
2 2
1 4
```

### Sample output

```text
2
1
```

### Sample explanation

Two towers of height 2 can be played as a mirror pair by Player 2. A single tower of height 4 can be reduced directly to 1 by Player 1.

## 5. Interview explanation

If all towers start at height one, Player 1 cannot move and loses. Otherwise I look at the parity of the number of identical towers. With an even count, Player 2 arranges them in pairs. Whatever divisor Player 1 chooses on one tower, Player 2 can make the same move on its equally high partner. That restores the pair invariant after every response. With an odd count, Player 1 reduces one tower to height one on the opening move, then uses the same mirror strategy on the even number of active towers. Heights strictly decrease, so the game terminates and the player maintaining the pairs gets the last move. The answer is constant-time and does not depend on factoring the heights. A prime height behaves the same as a composite one for this starting position because both can be reduced to one.

## 6. Algorithmic intuition and pattern recognition

Identical starting heights allow paired responses. A height-one tower has no legal moves, so it can neutralize the odd leftover tower.

## 7. Approach 1 — Brute-force solution

### Intuition

Solve every reduced tower configuration by minimax.

### Algorithm

1. For each tower enumerate its proper positive divisors.
2. Try changing exactly that tower.
3. A state wins if at least one successor loses.

### Pseudocode

```text
win(state):
    return any valid divisor move with not win(successor)
```

### Complexity

Time Exponential in game-tree depth. Auxiliary space O(n + depth).

### Limitations

Enumerating divisors and move sequences cannot scale to one million towers.

## 8. Approach 2 — Improved solution

Memoize games on sorted tower heights.

Time O(M·n·m) upper bound. Auxiliary space O(nM). M is the number of reachable height multisets and can still be enormous. Symmetry proves the result without exploring it.

## 9. Approach 3 — Optimal solution

### 9.1 Core insight

The player moving second from a position consisting of identical pairs can always respond in the same pair until the first player has no move.

### 9.2 Algorithm

1. If m is one, return 2.
2. If n is even, return 2.
3. Otherwise return 1 because the opener can reduce one tower to one and leave pairs.

### 9.3 Data structure selection

The conclusion uses just the starting height and parity of the number of towers.

### 9.4 Pseudocode

```text
if m == 1 or n mod 2 == 0: return 2
return 1
```

### 9.5 Algorithm visualization

Section 12 traces one mirrored response after the first player creates pairs.

## 10. Optimal Java code solution

Replace the supplied `Result` class with the class below. Put its imports with the starter imports and retain the supplied driver.

```java
class Result {
    public static int towerBreakers(int n, int m) {
        return m == 1 || n % 2 == 0 ? 2 : 1;
    }
}
```

## 11. Code walkthrough

- The m=1 check handles states with no opening move.
- Modulo determines whether all active towers can initially be paired.
- For odd n with m>1, choosing divisor one is always legal.

## 12. Detailed dry run

### Input

```text
1
3 6
```

### Initial state

The three towers have heights [6,6,6].

### Step-by-step execution

| Step | Current element/state | Operation | Updated state | Result |
|---:|---|---|---|---|
| 1 | Player 1 | Reduce the first tower to 1 | [1,6,6] | Pair available |
| 2 | Player 2, example response | Reduce the second tower to 3 | [1,3,6] | Pair temporarily broken |
| 3 | Player 1 | Mirror the division on the third | [1,3,3] | Pair restored |
| 4 | Next pair of turns | A reduction to 1 followed by its mirror | [1,1,1] | Player 1 wins |

### Final output

```text
1
```

## 13. Proof of correctness

In an even multiset of identical-height pairs, a move on any member has an identical legal reply on its equally high partner. This maintains paired equality. The strictly decreasing sum of tower heights guarantees termination. The opponent of the mirroring player runs out of moves first. For odd n with m>1, the first player makes one tower inactive and can then mirror the remaining pairs. For m=1 there is no legal initial move, regardless of parity.

## 14. Time and space complexity analysis

### Time complexity

The method performs one height comparison and one parity check, O(1) per case.

### Space complexity

There is no auxiliary storage beyond scalar parameters.

### Approach comparison

| Approach | Time | Auxiliary space | Trade-off |
|---|---|---|---|
| Baseline | Exponential in game-tree depth | O(n + depth) | Direct test oracle for tiny states |
| Memoized game search | O(M·n·m) upper bound | O(nM) | Reuses equivalent height multisets only |
| Recommended | O(1) | O(1) | Exact result without factoring |

## 15. Edge cases and boundary conditions

- A single tower of height one is losing.
- A single tower of any larger height can go immediately to one.
- For any even n the second player wins irrespective of prime or composite height.

## 16. Test cases and expected results

The fixtures below ran locally on all three Java runtimes. Input and output cells preserve line order.

| Test case | Input | Expected output | Purpose | Verification |
|---|---|---|---|---|
| TC01 | 2<br>2 2<br>1 4 | 2<br>1 | Official sample | TESTED |
| TC02 | 1<br>3 1 | 2 | Already inactive | TESTED |
| TC03 | 1<br>1 9 | 1 | One active tower | TESTED |
| TC04 | 1<br>4 7 | 2 | Even active count | TESTED |
| TC05 | 1<br>3 6 | 1 | Detailed dry run | TESTED |
| TC06 | Near-maximum count, maximum height (generated) | 1 | Near-maximum count, maximum height | TESTED |

## 17. Common mistakes and interview pitfalls

- Omitting m=1 incorrectly predicts a win on odd numbers of already inactive towers.
- Assuming a divisor must be prime would exclude valid moves and distort the explanation.
- A factorization-based solution misses the much simpler starting symmetry.

## 18. Interview follow-up questions and answers

- **Would the parity rule work for arbitrary starting heights?** Only the matched-pair strategy generalizes directly; unmatched heights require further analysis.
- **Why can the mirror strategy always respond?** The partner starts the two-move sequence at the exact same height.
- **Can we find a specific first move for a winning state?** Yes, reduce any one tower to height one.

## 19. Key takeaways and revision notes

When identical game components can be paired, mirror their moves. Neutralize a single unmatched component when possible.

- Time O(1).
- Auxiliary space O(1).

## 20. References and validation status

- Official specification and Java starter. [HackerRank — Tower Breakers](https://www.hackerrank.com/challenges/tower-breakers-1/problem)
- **VERIFIED**. The public statement and Java submission contract agree for the implemented behavior.
- **COMPILED**. JDK 17 compiled the code in Java 8 and Java 17 release modes.
- **TESTED**. 1 official sample or worked-example fixture(s), 3 additional fixture(s), the dry run and 1 stress or numeric-width fixture(s) passed on each of Java 8, 17 and 21.
- **DIFFERENTIAL_TESTED**. 100 generated comparisons passed on each JVM with seed 1729. The reference used minimax over legal proper-divisor moves on small height multisets.
- HackerRank acceptance **UNVERIFIED**. No platform submission was made.
