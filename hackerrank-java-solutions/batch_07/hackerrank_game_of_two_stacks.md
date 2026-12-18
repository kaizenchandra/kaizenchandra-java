# Problem 160: Game of Two Stacks

## 1. Problem overview

| Attribute | Details |
|---|---|
| Problem number | 160 |
| Platform | HackerRank |
| Problem title | Game of Two Stacks |
| Difficulty | Medium |
| Category | Greedy |
| Primary pattern | Two monotone prefix pointers |
| Secondary patterns | Nonnegative prefix sums, sliding budget |
| Data structures | Reverse-capable A iterator and running sum |
| Programming language | Java |
| Java compatibility | Java 17 target, tested on Java 8, 17 and 21 |
| Optimal time complexity | O(n+m) |
| Auxiliary space complexity | O(1) |
| Problem URL | [Official challenge](https://www.hackerrank.com/challenges/game-of-two-stacks/problem) |
| Verification status | Verified |

## 2. Problem statement

Repeatedly remove the top item of either stack without letting the total removed value exceed maxSum. Return the greatest possible number of removals.

## 3. Constraints

There are 1–50 games, stacks of length 1–100,000, entries 0–10⁶ and 1≤maxSum≤10⁹. Each list starts with the top of its stack, and values are nonnegative.

## 4. Input and output format

### Input format

Read g, then n m maxSum and the two lists for each game.

### Output format

Return the maximum number of removed items as int.

### Function signature

```java
public static int twoStacks(int maxSum, List<Integer> a, List<Integer> b)
```

### Sample input

Official sample.

```text
1
5 4 10
4 2 4 6 1
2 1 8 5
```

### Sample output

```text
4
```

### Sample explanation

With budget 10, choose the first two values from A and the first two from B for a total of 9 and four removals.

## 5. Interview explanation

Any play takes a prefix of each stack. Because values are nonnegative, if those two prefix sums fit the budget, every intermediate sum fits as well, no matter how the selections are interleaved. I start with the longest affordable prefix of A. Then I take items from B one at a time. Whenever the budget is exceeded, I shorten the chosen A prefix from its end until the pair fits. An increase in B's prefix sum cannot make a longer A prefix affordable again, so I never need to move the A boundary forward after that first pass. At each B length I have the longest feasible A length and can update the best total. This uses two linear traversals and constant auxiliary state.

## 6. Algorithmic intuition and pattern recognition

Represent a play by two prefix lengths. The boundary between feasible and infeasible pairs is monotone when all values are nonnegative.

## 7. Approach 1 — Brute-force solution

### Intuition

Try every pair of prefix lengths and compute the combined value.

### Algorithm

1. Generate all A and B prefix sums.
2. Check every pair whose total is within budget.
3. Maximize the combined prefix length.

### Pseudocode

```text
for i in 0..n:
    for j in 0..m:
        if prefixA[i]+prefixB[j] <= maxSum: maximize i+j
```

### Complexity

Time O(nm+n+m). Auxiliary space O(n+m).

### Limitations

The largest inputs would yield around ten billion prefix pairs.

## 8. Approach 2 — Improved solution

Build prefix sums and binary-search the largest feasible A length for each B prefix.

Time O(n+m log(n+1)). Auxiliary space O(n+m). Binary search exploits monotonicity within a row of prefix choices. The linear method also exploits monotonicity between B lengths.

## 9. Approach 3 — Optimal solution

### 9.1 Core insight

For increasing B prefix length, the maximum affordable A prefix length never increases.

### 9.2 Algorithm

1. Move A's iterator through the longest feasible prefix with B empty.
2. Add the next B value.
3. Retreat the A iterator while the combined sum is too high.
4. Update the maximum feasible count, or stop if even B alone exceeds the limit.

### 9.3 Data structure selection

A bidirectional ListIterator stores the selected A boundary without indexed access. The running sum holds the combined prefix values.

### 9.4 Pseudocode

```text
take longest affordable prefix of A
for each next b in B:
    add b
    while over budget and A prefix nonempty: remove last selected A value
    if still over budget: break
    maximize selected A count plus selected B count
```

### 9.5 Algorithm visualization

Section 12 traces the movement of both prefix boundaries as B items arrive.

## 10. Optimal Java code solution

Replace the supplied `Result` class with the class below. Put its imports with the starter imports and retain the supplied driver.

```java
import java.util.*;

class Result {
    public static int twoStacks(int maxSum, List<Integer> a, List<Integer> b) {
        ListIterator<Integer> selectedA = a.listIterator();
        long sum = 0;
        while (selectedA.hasNext()) {
            int value = selectedA.next();
            if (sum + value > maxSum) {
                selectedA.previous();
                break;
            }
            sum += value;
        }

        int best = selectedA.nextIndex();
        int takenB = 0;
        for (int value : b) {
            takenB++;
            sum += value;
            while (sum > maxSum && selectedA.hasPrevious()) {
                sum -= selectedA.previous();
            }
            if (sum > maxSum) {
                break;
            }
            best = Math.max(best, selectedA.nextIndex() + takenB);
        }
        return best;
    }
}
```

## 11. Code walkthrough

- When the initial A scan reads an unaffordable item, it steps back so nextIndex stays the number selected.
- Each later previous call subtracts an item that was previously included.
- The loop can stop on an unaffordable B-only prefix because later B sums are no smaller.

## 12. Detailed dry run

### Input

```text
1
4 4 8
4 2 3 1
1 1 4 2
```

### Initial state

The longest initial A prefix is [4,2], with sum 6 and count 2.

### Step-by-step execution

| Step | Current element/state | Operation | Updated state | Result |
|---:|---|---|---|---|
| 1 | B item 1 | Total 7 fits | A length 2, B length 1 | Best 3 |
| 2 | B item 1 | Total 8 fits | A length 2, B length 2 | Best 4 |
| 3 | B item 4 | Total 12; remove 2 then 4 from A | A length 0, B length 3, sum 6 | Best 4 |
| 4 | B item 2 | Total 8 fits | A length 0, B length 4 | Best 4 |

### Final output

```text
4
```

## 13. Proof of correctness

A sequence of moves always removes exactly one prefix per stack. Conversely any pair of prefixes with combined sum at most maxSum is feasible, since all interim sums are no greater than the final one. For empty B the initialization finds the maximal feasible A length. When extending B, lengths beyond the previous A boundary remain infeasible because B's sum has not decreased. Retiring A items until the total fits finds the new longest feasible A length. The algorithm checks the best pair for every feasible B length, so the maximum is exact.

## 14. Time and space complexity analysis

### Time complexity

For lengths n and m, A is scanned forward at most n times and backward at most n times; B once. Total O(n+m).

### Space complexity

The iterators and sum/count accumulators use O(1) auxiliary space.

### Approach comparison

| Approach | Time | Auxiliary space | Trade-off |
|---|---|---|---|
| Baseline | O(nm+n+m) | O(n+m) | Exact small-case oracle |
| Prefix arrays and binary search | O(n+m log(n+1)) | O(n+m) | Independent budget queries are easy |
| Recommended | O(n+m) | O(1) | One monotone boundary walk |

## 15. Edge cases and boundary conditions

- All zero-valued items can be removed even if the running sum equals the budget.
- If both stack tops exceed the budget, the answer is zero.
- The best play can take only one stack.

## 16. Test cases and expected results

The fixtures below ran locally on all three Java runtimes. Input and output cells preserve line order.

| Test case | Input | Expected output | Purpose | Verification |
|---|---|---|---|---|
| TC01 | 1<br>5 4 10<br>4 2 4 6 1<br>2 1 8 5 | 4 | Official sample | TESTED |
| TC02 | 1<br>1 1 1<br>2<br>3 | 0 | Both top items too expensive | TESTED |
| TC03 | 1<br>3 2 3<br>3 0 0<br>0 8 | 4 | Exact sum and trailing zeroes | TESTED |
| TC04 | 1<br>2 3 4<br>5 1<br>1 1 1 | 3 | Second stack alone | TESTED |
| TC05 | 1<br>4 4 8<br>4 2 3 1<br>1 1 4 2 | 4 | Detailed dry run | TESTED |
| TC06 | Maximum stacks of zeroes (generated) | 200000 | Maximum stacks of zeroes | TESTED |

## 17. Common mistakes and interview pitfalls

- Greedily removing the smaller current top can hide a long cheaper prefix behind a larger top.
- Using strict less-than rejects a legal sum equal to the limit.
- The prefix argument does not hold for negative values.

## 18. Interview follow-up questions and answers

- **What if entries could be negative?** Feasible total prefixes would no longer ensure safe intermediate play or a monotone boundary.
- **Why use ListIterator instead of get(i)?** It maintains single-pass complexity even when a caller supplies a linked list.
- **Can you return the selected prefix lengths?** Store both indices whenever the best count increases.

## 19. Key takeaways and revision notes

Translate interleaved moves into nonnegative prefix choices, then walk the monotone cost boundary.

- Time O(n+m).
- Auxiliary space O(1).

## 20. References and validation status

- Official specification and Java starter. [HackerRank — Game of Two Stacks](https://www.hackerrank.com/challenges/game-of-two-stacks/problem)
- **VERIFIED**. The public statement and Java submission contract agree for the implemented behavior.
- **COMPILED**. JDK 17 compiled the code in Java 8 and Java 17 release modes.
- **TESTED**. 1 official sample or worked-example fixture(s), 3 additional fixture(s), the dry run and 1 stress or numeric-width fixture(s) passed on each of Java 8, 17 and 21.
- **DIFFERENTIAL_TESTED**. 100 generated comparisons passed on each JVM with seed 1729. The reference used enumeration of every pair of prefix lengths.
- HackerRank acceptance **UNVERIFIED**. No platform submission was made.
