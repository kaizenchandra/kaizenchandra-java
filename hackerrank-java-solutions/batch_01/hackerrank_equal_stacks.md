# Problem 5: Equal Stacks

## 1. Problem overview

| Attribute | Details |
|---|---|
| Problem number | 5 |
| Platform | HackerRank |
| Problem title | Equal Stacks |
| Difficulty | Easy |
| Category | Greedy |
| Primary pattern | Remove from the tallest stack |
| Secondary patterns | Monotone intersection |
| Data structures | Three iterators and three totals |
| Programming language | Java |
| Java compatibility | Java 17 target. Execution checked on Java 8, 17 and 21. |
| Optimal time complexity | O(N) |
| Auxiliary space complexity | O(1) |
| Problem URL | [Official HackerRank challenge](https://www.hackerrank.com/challenges/equal-stacks/problem) |
| Verification status | Verified |

## 2. Problem statement

Three stacks contain cylinders of positive heights. You may discard only the current top cylinder of a stack. Return the greatest common height achievable by all three. An emptied stack has height zero.

## 3. Constraints

- 1 to 100,000 initial cylinders per stack.
- Each cylinder height is 1 through 100.

Each removal strictly decreases its total. A maximum initial total of 10,000,000 fits int. One iterator per stack supports a constant-space merge of their descending height sequences.

## 4. Input and output format

### Input format

Read the three stack sizes. The next three lines give the respective heights, top cylinder first.

### Output format

Return the maximum common height as an int.

### Function signature


```java
public static int equalStacks(List<Integer> h1, List<Integer> h2, List<Integer> h3)
```

The first official example is shown below.

### Sample input


```text
5 3 4
3 2 1 1 1
4 3 2
1 1 4 1
```

### Sample output


```text
5
```

### Sample explanation

From totals 8, 9 and 7, remove the top of stacks 1 and 2 and the top two of stack 3 to reach height 5.

## 5. Interview explanation

Every stack yields a descending list of reachable heights as I pop cylinders. A direct baseline could store all reachable heights in sets and intersect them. I can do the same merge without materializing those sets. First I total each stack. Whenever their totals differ, a tallest stack has a height that cannot be matched by at least one shorter stack. Its next removal is therefore safe. Repeating preserves all feasible common heights until all three match, at which point every stack could only get shorter. This gives O(N) work across all cylinders and constant auxiliary space with three iterators. If two stacks tie for tallest while the third is shorter, choosing either one is safe. The loop removes at least one cylinder per step and can always finish at zero.

## 6. Algorithmic intuition and pattern recognition

Each top removal advances along a sorted sequence of reachable heights. The same merge strategy finds the first common item in several descending iterators.

## 7. Approach 1 — Brute-force solution

### Intuition

Enumerate removal counts for each stack and compare their suffix sums.

### Algorithm

1. Precompute each remaining height after zero or more pops.
2. Try every triple of removal counts.
3. Keep the largest height when the three heights agree.

### Pseudocode


```text
build suffix-height arrays including zero
best = 0
for each triple of heights:
    if all equal: best = max(best, common height)
return best
```

### Complexity

- Time O(n₁n₂n₃).
- Auxiliary space O(N).

### Limitations

Each stack may contribute over 100,000 reachable heights.

## 8. Approach 2 — Improved solution

Populate two sets with reachable heights, including zero. Scan the third stack from its initial total downward until a value appears in both sets. This is expected O(N) time with O(N) auxiliary storage.

## 9. Approach 3 — Optimal solution

### 9.1 Core insight

If a stack is taller than some other stack, its current height is impossible as a common final height.

### 9.2 Algorithm

1. Compute the three totals and obtain iterators in top-to-bottom order.
2. While heights differ, select a tallest stack and subtract its next cylinder.
3. Return the equal height.

### 9.3 Data structure selection

Three boxed-list iterators advance once per popped cylinder without modifying any list. The totals themselves are primitive ints.

### 9.4 Pseudocode


```text
sum each stack
while totals differ:
    choose a stack of maximum total
    subtract its next top cylinder
return the common total
```

### 9.5 Algorithm visualization

The state transitions are shown in the dry-run table in section 12.

## 10. Optimal Java code solution

Replace the starter `Result` class with this class. Keep the supplied `Solution` driver. 


```java
import java.util.Iterator;
import java.util.List;

class Result {
    public static int equalStacks(List<Integer> h1, List<Integer> h2, List<Integer> h3) {
        int first = total(h1);
        int second = total(h2);
        int third = total(h3);
        Iterator<Integer> top1 = h1.iterator();
        Iterator<Integer> top2 = h2.iterator();
        Iterator<Integer> top3 = h3.iterator();

        while (first != second || second != third) {
            if (first >= second && first >= third) {
                first -= top1.next();
            } else if (second >= third) {
                second -= top2.next();
            } else {
                third -= top3.next();
            }
        }
        return first;
    }

    private static int total(List<Integer> stack) {
        int sum = 0;
        for (int height : stack) {
            sum += height;
        }
        return sum;
    }
}
```

## 11. Code walkthrough

Each iterator starts at the input’s first cylinder. The comparisons implement a deterministic tie order, choosing the first available tallest stack. During an unequal state the selected stack has positive total and therefore a next entry.

## 12. Detailed dry run

### Input


```text
5 3 4
3 2 1 1 1
4 3 2
1 1 4 1
```

### Initial state

The three totals are (8, 9, 7). No iterator has consumed a cylinder.

### Step-by-step execution

| Step | Current totals | Removed top | Updated totals |
|---:|---|---|---|
| 1 | (8,9,7) | 4 from stack 2 | (8,5,7) |
| 2 | (8,5,7) | 3 from stack 1 | (5,5,7) |
| 3 | (5,5,7) | 1 from stack 3 | (5,5,6) |
| 4 | (5,5,6) | 1 from stack 3 | (5,5,5) |

### Final output


```text
5
```

## 13. Proof of correctness

Let H be the maximum common height still attainable. All totals are upper bounds on H because all removals decrease height. During an unequal state a tallest total exceeds at least one other total and hence exceeds H. Any path to H must pop the selected stack at least once, so that pop preserves attainability. Each iteration removes a cylinder and zero is always reachable, guaranteeing termination. At equality the common total is feasible and is an upper bound on every future common height.

## 14. Time and space complexity analysis

Let n₁, n₂ and n₃ be the three sizes and N their sum.

### Time complexity

The initial sums read N entries. At most N pops occur and choosing a stack costs constant time, giving Θ(N).

### Space complexity

Only the three iterators and running totals are retained. There is no recursion, mutation or materialized suffix array.

### Approach comparison

| Approach | Time complexity | Auxiliary space | Advantages | Limitations |
|---|---|---|---|---|
| Baseline | O(n₁n₂n₃) | O(N) | Enumerates all outcomes | Cross-product search |
| Hash-set intersection | O(N) expected | O(N) | Simple membership checks | Stores reachable heights |
| Recommended | O(N) | O(1) | One merge with constant state | Uses the monotone height property |

## 15. Edge cases and boundary conditions

- Equal initial heights need no removals.
- A stack can reach zero, in which case only zero can be common.
- Tied tallest stacks may be popped in either order when the third is shorter.
- Each total fits int at the upper bounds.

## 16. Test cases and expected results

A slash in the input or output column separates lines. Every listed case was executed locally through the HackerRank Java 8 starter driver. Additional examples were independently derived before execution.

| Test case | Input | Expected output | Purpose | Verification |
|---|---|---|---|---|
| TC01 | `5 3 4 / 3 2 1 1 1 / 4 3 2 / 1 1 4 1` | `5` | Official sample 1 | TESTED |
| TC02 | `1 1 1 / 4 / 4 / 4` | `4` | Single cylinder per stack | TESTED |
| TC03 | `1 1 1 / 1 / 2 / 3` | `0` | No positive overlap | TESTED |
| TC04 | `2 2 1 / 3 2 / 3 2 / 2` | `2` | Tied tallest stacks | TESTED |
| TC05 | `2 1 2 / 1 3 / 4 / 2 2` | `4` | Already equal despite different shapes | TESTED |

## 17. Common mistakes and interview pitfalls

- Interpret the first cylinder as the top.
- Popping a shorter stack can discard the best attainable height.
- An initially nonempty input still permits zero as the result.

## 18. Interview follow-up questions and answers

- Can the number of stacks vary? Yes. Maintain the tallest in a heap and the current minimum to detect equality.
- What if cylinder heights could be negative? Remaining totals could increase and the greedy argument would fail.
- How can the algorithm return removal counts? Increment the corresponding count each time an iterator advances.

## 19. Key takeaways and revision notes

Reachable heights descend. Remove from a tallest stack until all totals meet. Time O(N), auxiliary space O(1).

## 20. References and validation status

- Specification **VERIFIED**. The canonical challenge page supplies the statement, constraints, samples, and Java 8 starter. [HackerRank challenge](https://www.hackerrank.com/challenges/equal-stacks/problem).
- Java **COMPILED**. JDK 17 built the assembled starter with both `--release 8` and `--release 17`. The Java 8 build ran on JDK 8. The Java 17 build ran on JDK 17 and JDK 21.
- Official samples **TESTED**. 1 official sample input/output sets passed.
- Additional cases **TESTED**. 4 table cases and the dry run passed. 1 stress cases passed.
- Differential testing **DIFFERENTIAL_TESTED**. 100 generated stdin cases matched an independent reference using seed 1729. Reference method — Intersection of the sets of reachable suffix heights.
- HackerRank submission **UNVERIFIED**. No submission was made.
