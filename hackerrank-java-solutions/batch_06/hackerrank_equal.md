# Problem 147: Equal

## 1. Problem overview

| Attribute | Details |
|---|---|
| Problem number | 147 |
| Platform | HackerRank |
| Problem title | Equal |
| Difficulty | Medium |
| Category | Greedy |
| Primary pattern | Equalization by fixed denominations |
| Secondary patterns | Equivalent decrease model, modulo-five baselines |
| Data structures | Minimum amount and move accumulators |
| Programming language | Java |
| Java compatibility | Java 17 target, tested on Java 8, 17 and 21 |
| Optimal time complexity | O(n) |
| Auxiliary space complexity | O(1) |
| Problem URL | [Official challenge](https://www.hackerrank.com/challenges/equal/problem) |
| Verification status | Verified |

## 2. Problem statement

An operation adds 1, 2 or 5 chocolates to everyone except one person. Find the fewest operations that make all amounts equal.

## 3. Constraints

There are 1–100 cases, 1–10,000 colleagues per case, and each initial number of chocolates is less than 1,000. The algorithm compares differences and may use a negative translated target.

## 4. Input and output format

### Input format

Read t and then a length and a line of chocolate amounts for each case.

### Output format

Return the minimum number of operations as int.

### Function signature

```java
public static int equal(List<Integer> arr)
```

### Sample input

Official sample.

```text
1
4
2 2 3 7
```

### Sample output

```text
2
```

### Sample explanation

For [2,2,3,7], treat the moves as reducing the different entries to 2. One decrement by 1 and one by 5 are enough.

## 5. Interview explanation

Adding d to everyone except one person is equivalent, for equality, to subtracting d from that person and then adding d to everyone. I drop the common addition and solve the decrease-only problem. For a chosen target, each person's gap is filled with the fewest 5s, 2s and 1s, in that order. The target must be at or below the original minimum. I only need to try the minimum and the next four values below it, because lowering a target by a further five increases each gap's optimal cost by exactly one. These five scans are linear in the number of colleagues. The negative targets in the transformed problem are fine because the real operation keeps adding to the group.

## 6. Algorithmic intuition and pattern recognition

A common offset never changes equality. Removing it converts a group update into one decrement on one coordinate, and residues modulo five bound the target search.

## 7. Approach 1 — Brute-force solution

### Intuition

Run BFS over normalized state vectors, with an edge for each possible excluded colleague and increment.

### Algorithm

1. Represent a state by its sorted amounts relative to its minimum.
2. Generate all legal updates and normalize again.
3. Return the first distance to all equal.

### Pseudocode

```text
BFS from normalized amounts:
    generate all 3n updates
    normalize and enqueue unseen states
```

### Complexity

Time O(S·n² log(n+1)) over S explored states. Auxiliary space O(Sn).

### Limitations

The space of relative offsets can grow quickly. This is only a small-instance checker with bounded exploration.

## 8. Approach 2 — Improved solution

For each of the five candidate targets, use a coin-change DP to compute the best cost for each needed difference.

Time O(n+D). Auxiliary space O(D). D is the largest candidate gap. DP generalizes arbitrary denominations, but 5, 2 and 1 have a direct optimum calculation.

## 9. Approach 3 — Optimal solution

### 9.1 Core insight

Discard the common offset, then optimize each gap independently. A target more than four below the minimum is dominated by the target five above it.

### 9.2 Algorithm

1. Find the minimum amount.
2. For each offset 0 through 4, compute each gap to minimum−offset.
3. Count fives, then twos and ones for the remainder.
4. Return the smallest summed move count.

### 9.3 Data structure selection

The function only needs one target offset, its running total, and the running best.

### 9.4 Pseudocode

```text
for offset in 0..4:
    cost = 0
    for amount:
        d = amount-minimum+offset
        cost += d div 5 + (d mod 5) div 2 + (d mod 5) mod 2
    best = min(best,cost)
```

### 9.5 Algorithm visualization

Section 12 traces a case where translating the target below the minimum saves a move.

## 10. Optimal Java code solution

Replace the supplied `Result` class with the class below. Put its imports with the starter imports and retain the supplied driver.

```java
import java.util.*;

class Result {
    public static int equal(List<Integer> arr) {
        int minimum = Collections.min(arr);
        int best = Integer.MAX_VALUE;
        for (int offset = 0; offset < 5; offset++) {
            int moves = 0;
            for (int amount : arr) {
                int difference = amount - minimum + offset;
                moves += difference / 5;
                difference %= 5;
                moves += difference / 2 + difference % 2;
            }
            best = Math.min(best, moves);
        }
        return best;
    }
}
```

## 11. Code walkthrough

- The minimum gives the highest possible translated target.
- Each shift retains nonnegative gaps even if the target itself is negative.
- After counting fives, the residue needs only twos and an optional one.

## 12. Detailed dry run

### Input

```text
1
3
1 5 5
```

### Initial state

The minimum is 1. Consider targets 1, 0, −1, −2 and −3.

### Step-by-step execution

| Step | Current element/state | Operation | Updated state | Result |
|---:|---|---|---|---|
| 1 | Target 1 | Gaps 0,4,4 | Costs 0,2,2 | Best 4 |
| 2 | Target 0 | Gaps 1,5,5 | Costs 1,1,1 | Best 3 |
| 3 | Target −1 | Gaps 2,6,6 | Costs 1,2,2 | Best 3 |
| 4 | Target −2 | Gaps 3,7,7 | Costs 2,2,2 | Best 3 |
| 5 | Target −3 | Gaps 4,8,8 | Costs 2,3,3 | Best 3 |

### Final output

```text
3
```

## 13. Proof of correctness

At every step the real amounts and transformed amounts differ by the same accumulated addition, hence have the same equality status. For a fixed difference d, using q=floor(d/5) fives yields q+ceil((d mod 5)/2) moves. Replacing one five with non-five denominations adds five to the remainder and needs at least two more small coins while removing one large coin, so it cannot improve the count. For the remaining difference, twos and at most one one minimize moves. Thus f(d+5)=f(d)+1. A target at least five below the minimum can be raised by five, reducing each person's cost by one. The tested targets cover every undominated possibility.

## 14. Time and space complexity analysis

### Time complexity

For n amounts, the minimum pass and five fixed target passes cost O(n).

### Space complexity

The iterators and numeric accumulators use O(1) auxiliary space.

### Approach comparison

| Approach | Time | Auxiliary space | Trade-off |
|---|---|---|---|
| Baseline | O(S·n² log(n+1)) over S explored states | O(Sn) | Direct move-rule exploration |
| Difference DP | O(n+D) | O(D) | Handles non-greedy denomination sets |
| Recommended | O(n) | O(1) | Constant number of candidate targets |

## 15. Edge cases and boundary conditions

- A single person or already equal amounts need no moves.
- The best translated target may be below the original minimum.
- Differences of four use two twos.

## 16. Test cases and expected results

The fixtures below ran locally on all three Java runtimes. Input and output cells preserve line order.

| Test case | Input | Expected output | Purpose | Verification |
|---|---|---|---|---|
| TC01 | 1<br>4<br>2 2 3 7 | 2 | Official sample | TESTED |
| TC02 | 1<br>1<br>999 | 0 | Minimum colleagues | TESTED |
| TC03 | 1<br>3<br>2 2 2 | 0 | All already equal | TESTED |
| TC04 | 1<br>3<br>1 2 6 | 2 | Two distinct gaps | TESTED |
| TC05 | 1<br>3<br>1 5 5 | 3 | Detailed dry run | TESTED |
| TC06 | Maximum colleagues already equal (generated) | 0 | Maximum colleagues already equal | TESTED |

## 17. Common mistakes and interview pitfalls

- Choosing only the original minimum can miss a better residue.
- Applying the greedy denomination rule to arbitrary coin sets need not be valid.
- Adding to everyone rather than excluding one changes no relative amount.

## 18. Interview follow-up questions and answers

- **How would you handle arbitrary steps?** Use coin-change DP and establish a separate finite target bound, rather than assuming period five.
- **Can you recover an operation sequence?** For the best target, emit one excluded-person action per chosen denomination.
- **Could you compute all target costs from one input pass?** After knowing the minimum, keep five running totals instead of making five separate passes.

## 19. Key takeaways and revision notes

Subtract the common increment from the model. Search one period of target offsets and optimize independent gaps.

- Time O(n).
- Auxiliary space O(1).

## 20. References and validation status

- Official specification and Java starter. [HackerRank — Equal](https://www.hackerrank.com/challenges/equal/problem)
- **VERIFIED**. The public statement and Java submission contract agree for the implemented behavior.
- **COMPILED**. JDK 17 compiled the code in Java 8 and Java 17 release modes.
- **TESTED**. 1 official sample or worked-example fixture(s), 3 additional fixture(s), the dry run and 1 stress or numeric-width fixture(s) passed on each of Java 8, 17 and 21.
- **DIFFERENTIAL_TESTED**. 100 generated comparisons passed on each JVM with seed 1729. The reference used BFS on tiny normalized chocolate configurations using the original group-add moves.
- HackerRank acceptance **UNVERIFIED**. No platform submission was made.
