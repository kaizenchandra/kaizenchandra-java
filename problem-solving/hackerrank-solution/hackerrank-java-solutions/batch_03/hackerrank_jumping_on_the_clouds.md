# Problem 58: Jumping on the Clouds

## 1. Problem overview

| Attribute | Details |
|---|---|
| Problem number | 58 |
| Platform | HackerRank |
| Problem title | Jumping on the Clouds |
| Difficulty | Easy |
| Category | Greedy |
| Primary pattern | Farthest safe jump |
| Secondary patterns | Exchange argument |
| Data structures | Current cloud index |
| Programming language | Java |
| Java compatibility | Java 17 target. Executed locally on Java 8, 17, and 21. |
| Optimal time complexity | O(n) |
| Auxiliary space complexity | O(1) |
| Problem URL | [Official HackerRank challenge](https://www.hackerrank.com/challenges/jumping-on-the-clouds/problem) |
| Verification status | Verified |

## 2. Problem statement

Starting at cloud 0, reach the last cloud with the fewest jumps. A jump goes forward one or two positions and must land on a safe zero.

## 3. Constraints

- 2 ≤ n ≤ 100.
- c[i] is 0 for safe or 1 for blocked.
- Both endpoints are safe and a route always exists.

The maximum jump is two positions and transitions only move forward. A greedy local choice suffices under this specific rule.

## 4. Input and output format

### Input format

Read n followed by n zero/one entries on the second line.

### Output format

Return the minimum jump count as int.

### Function signature

```java
public static int jumpingOnClouds(List<Integer> c)
```

### Sample input

The first official sample is shown below.

```text
7
0 0 1 0 0 1 0
```

### Sample output

```text
4
```

### Sample explanation

The sample route 0→1→3→4→6 reaches the destination in four jumps.

## 5. Interview explanation

I try the two-step jump whenever the landing cloud is safe. If a route would use a one-step jump instead, it can only go from that immediate neighbor to the second cloud or the third cloud next. In the first case, the direct two-step jump saves a move. In the second case, I can reach the third cloud from my two-step landing using one more jump, so the route does not become longer. When the two-step landing is blocked or beyond the end, the one-step move is the only option. Repeating this safe local choice produces the optimum in one forward pass. The last cloud is safe and the input guarantees a route, which is why a forced one-step move can be taken without a separate failure branch.

## 6. Algorithmic intuition and pattern recognition

This is a shortest path on a forward graph with a special two-edge structure. The exchange proof is why the greedy choice works for this problem.

## 7. Approach 1 — Brute-force solution

### Intuition

Enumerate all safe jump sequences.

### Algorithm

1. Try both in-range safe landings.
2. Recurse from each.
3. Take the minimum successful route length.

### Pseudocode

```text
dist(i) = 1 + min(dist(i+1),dist(i+2)) over safe moves
```

### Complexity

- Time O(2ⁿ) upper bound.
- Auxiliary space O(n).

### Limitations

Many branch suffixes are explored repeatedly.

## 8. Approach 2 — Improved solution

Compute shortest remaining distances from right to left in O(n) time. Storing two rolling distances is enough for the count, or retain the table to recover a route.

## 9. Approach 3 — Optimal solution

### 9.1 Core insight

A safe two-step landing can replace the first part of an optimal route without increasing jumps.

### 9.2 Algorithm

1. Start at cloud 0.
2. Test a two-position landing if it is in range.
3. Take two when safe, otherwise one.
4. Repeat until on the last cloud.

### 9.3 Data structure selection

Use the index and jump count. The supplied driver builds an indexable list.

### 9.4 Pseudocode

```text
position = 0
while position < n-1:
    position += 2 if next-two landing is in range and safe, else 1
    jumps++
```

### 9.5 Algorithm visualization

The problem-specific trace in section 12 shows the state transitions.

## 10. Optimal Java code solution

Replace the supplied Result class and keep the driver. Put any imports above the class. 

```java
import java.util.List;

class Result {
    public static int jumpingOnClouds(List<Integer> c) {
        int last = c.size() - 1;
        int position = 0;
        int jumps = 0;
        while (position < last) {
            int twoAhead = position + 2;
            position += twoAhead <= last && c.get(twoAhead) == 0 ? 2 : 1;
            jumps++;
        }
        return jumps;
    }
}
```

## 11. Code walkthrough

The out-of-range guard protects the lookahead. If there is no safe two-step move, the route guarantee makes the one-step move legal.

## 12. Detailed dry run

### Input

```text
7
0 1 0 0 0 1 0
```

### Initial state

Position 0 is safe. Jump count is zero.

### Step-by-step execution

| Position | Two-ahead landing | Move | Count |
|---|---|---|---|
| 0 | 2 safe | 0→2 | 1 |
| 2 | 4 safe | 2→4 | 2 |
| 4 | 6 safe | 4→6 | 3 |

### Final output

```text
3
```

## 13. Proof of correctness

At position i, suppose i+2 is a safe in-range landing. If an optimal route goes to i+1, its following landing must be i+2 or i+3, since the final index is at least i+2. Replacing its first two jumps by a direct jump to i+2, or by a jump to i+2 followed by a one-step jump to i+3, is legal and no longer. Thus some optimal route begins with the greedy move. If the two-step option is unavailable, the one-step move is forced. Applying the argument at each landing proves optimality.

## 14. Time and space complexity analysis

n is the number of clouds.

### Time complexity

Position advances at least once per iteration. Random-access lookups in the supplied driver are O(1), so total work is O(n).

### Space complexity

Only the current index, lookahead and count are held.

### Approach comparison

| Approach | Time | Auxiliary space | Advantages | Limitations |
|---|---|---|---|---|
| Baseline | O(2ⁿ) upper bound | O(n) | Direct correctness reference | Many branch suffixes are explored repeatedly. |
| Backward rolling DP | O(n) | O(1) | Handles more local rules | More transition state |
| Recommended | O(n) | O(1) | A safe two-step landing can replace the first part of an optimal route without increasing jumps. | Uses the verified input contract |

## 15. Edge cases and boundary conditions

- Two clouds require one jump.
- With all clouds safe, the answer is ceil((n−1)/2).
- Blocking the lookahead can force a one-step move.

## 16. Test cases and expected results

Slashes in test inputs and outputs separate lines. Additional expected results were independently derived and then compared through the Java driver.

| Test | Input | Expected output | Purpose | Verification |
|---|---|---|---|---|
| TC01 | `7 / 0 0 1 0 0 1 0` | `4` | Official sample 1 | TESTED |
| TC02 | `6 / 0 0 0 0 1 0` | `3` | Official sample 2 | TESTED |
| TC03 | `2 / 0 0` | `1` | Two endpoints | TESTED |
| TC04 | `3 / 0 1 0` | `1` | Blocked middle | TESTED |
| TC05 | `7 / 0 1 0 1 0 1 0` | `3` | Alternating blocked clouds | TESTED |

## 17. Common mistakes and interview pitfalls

- Never land on a blocked lookahead.
- A two-step move may go over a blocked cloud.
- Bound-check before accessing the lookahead.

## 18. Interview follow-up questions and answers

- Could you support arbitrary jump lengths? Use shortest-path DP or BFS unless the new rule admits its own exchange proof.
- Can you output the path? Record each chosen index.
- What if no route is guaranteed? Check both landings and define a failure result.

## 19. Key takeaways and revision notes

Take the farthest safe landing only because the one-or-two jump rule supports the exchange. Time O(n), extra space O(1).

## 20. References and validation status

- Specification **VERIFIED**. The canonical challenge page supplies the problem statement, difficulty, constraints, examples, and Java starter. [Official HackerRank challenge](https://www.hackerrank.com/challenges/jumping-on-the-clouds/problem).
- Compilation **COMPILED**. JDK 17 compiled Java 8 and Java 17 builds, which ran locally on Java 8, 17, and 21.
- Samples and additional cases **TESTED**. 2 official sample sets, 3 additional cases, the dry run, and 0 separate stress cases passed.
- Differential testing **DIFFERENTIAL_TESTED**. 100 generated comparisons passed with seed 1729. Reference method — Compute shortest hops with breadth-first search.
- HackerRank submission **UNVERIFIED**. No submission was made.
