# Problem 84: Maximum Perimeter Triangle

## 1. Problem overview

| Attribute | Details |
|---|---|
| Problem number | 84 |
| Platform | HackerRank |
| Problem title | Maximum Perimeter Triangle |
| Difficulty | Easy |
| Category | Greedy |
| Primary pattern | Descending scan of sorted triples |
| Secondary patterns | Triangle inequality and tie ordering |
| Data structures | Primitive sorted copy |
| Programming language | Java |
| Java compatibility | Java 17 target. Executed locally on Java 8, 17, and 21. |
| Optimal time complexity | O(n log n) |
| Auxiliary space complexity | O(n) |
| Problem URL | [Official HackerRank challenge](https://www.hackerrank.com/challenges/maximum-perimeter-triangle/problem) |
| Verification status | Verified |

## 2. Problem statement

Return an ascending triple of distinct stick occurrences forming a nondegenerate triangle with maximum perimeter. Break a perimeter tie by largest longest side, then largest shortest side. If none exists, return [−1].

## 3. Constraints

- 3 ≤ n ≤ 50.
- Stick lengths are integers from 1 through 10⁹.

Perimeters can exceed int. The algorithm avoids computing them and checks the triangle inequality in long.

## 4. Input and output format

### Input format

Read n and the line of n stick lengths.

### Output format

Return the selected three lengths in ascending order, or one entry −1.

### Function signature

```java
public static List<Integer> maximumPerimeterTriangle(List<Integer> sticks)
```

### Sample input

The first official sample is shown below.

```text
5
1 1 1 3 3
```

### Sample output

```text
1 3 3
```

### Sample explanation

The sample sticks admit 1,3,3, which has higher perimeter than 1,1,1.

## 5. Interview explanation

I sort the sticks so every candidate can be viewed as short, middle, and long. Fix one stick as the longest by its sorted index. The two entries immediately before it are the largest possible other sticks. If their sum cannot exceed the longest side, no smaller pair with that same longest index can make a triangle. I scan longest indices downward and return the first valid consecutive triple. Any triple whose longest index is earlier has components no larger than these three in sorted order, so it cannot beat its perimeter. The same dominance also satisfies the prescribed longest-side and shortest-side tie-breakers. The first feasible triple dominates every remaining candidate side by side, so a separate tie-resolution pass is unnecessary.

## 6. Algorithmic intuition and pattern recognition

With sorted side lengths there is only one triangle inequality to test. The best possible prefix triple dominates all triples using that prefix.

## 7. Approach 1 — Brute-force solution

### Intuition

Enumerate every set of three distinct sticks.

### Algorithm

1. Visit every index triple.
2. Sort its three lengths and test feasibility.
3. Compare by perimeter, longest side and shortest side.

### Pseudocode

```text
for each triple: if a+b>c, compare (perimeter,c,a)
```

### Complexity

- Time O(n³).
- Auxiliary space O(1) excluding output.

### Limitations

Examines triples whose sides cannot improve on the strongest nearby values.

## 8. Approach 2 — Improved solution

Fix the largest index after sorting and search all possible smaller pairs. The two immediately preceding entries already maximize the pair sum, so that search can be skipped.

## 9. Approach 3 — Optimal solution

### 9.1 Core insight

For a fixed maximum index, its two nearest previous sticks are componentwise greatest among the available smaller indices.

### 9.2 Algorithm

1. Sort a copied array.
2. From the end, check consecutive triples using strict inequality.
3. Return the first valid triple or singleton −1.

### 9.3 Data structure selection

Use an int array for lengths and promote the sum before comparison.

### 9.4 Pseudocode

```text
sort sticks
for r from n-1 down to 2:
    if a[r-2]+a[r-1]>a[r]: return those three in order
return [-1]
```

### 9.5 Algorithm visualization

The problem-specific trace in section 12 shows the state transitions.

## 10. Optimal Java code solution

Replace the supplied Result class and keep the driver. Put any imports above the class. 

```java
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

class Result {
    public static List<Integer> maximumPerimeterTriangle(List<Integer> sticks) {
        int[] lengths = new int[sticks.size()];
        int position = 0;
        for (int value : sticks) {
            lengths[position++] = value;
        }
        Arrays.sort(lengths);

        for (int right = lengths.length - 1; right >= 2; right--) {
            int a = lengths[right - 2];
            int b = lengths[right - 1];
            int c = lengths[right];
            if ((long) a + b > c) {
                return Arrays.asList(a, b, c);
            }
        }
        return Collections.singletonList(-1);
    }
}
```

## 11. Code walkthrough

The descending index scan requires no perimeter variable. The returned list already satisfies ascending order.

## 12. Detailed dry run

### Input

```text
6
2 3 3 5 9 20
```

### Initial state

Sorted sticks are [2,3,3,5,9,20].

### Step-by-step execution

| Longest | Two preceding | Check | Decision |
|---|---|---|---|
| 20 | 5,9 | 14 < 20 | reject |
| 9 | 3,5 | 8 < 9 | reject |
| 5 | 3,3 | 6 > 5 | return |

### Final output

```text
3 3 5
```

## 13. Proof of correctness

For any longest index r, the two preceding entries dominate every other pair of indices below r in sorted component order. If those entries fail the inequality, no triangle with that longest index exists. At the first feasible r, every valid triangle has largest index at most r and each of its ordered sides is no larger than the corresponding side of the selected consecutive triple. Its perimeter therefore cannot be greater. If perimeters tie, all three sides must agree because all three comparison inequalities point in the same direction, satisfying both tie-breakers.

## 14. Time and space complexity analysis

n is the number of sticks.

### Time complexity

Copying and checking triples take O(n). Sorting dominates at O(n log n).

### Space complexity

The sorted primitive copy and the sorting workspace fit O(n) auxiliary space.

### Approach comparison

| Approach | Time | Auxiliary space | Advantages | Limitations |
|---|---|---|---|---|
| Baseline | O(n³) | O(1) excluding output | Direct correctness reference | Examines triples whose sides cannot improve on the strongest nearby values. |
| Sorted shorter-pair scan | O(n³) | O(n) | Uses sorted side order | Still enumerates redundant pairs |
| Recommended | O(n log n) | O(n) | For a fixed maximum index, its two nearest previous sticks are componentwise greatest among the available smaller indices. | Uses the verified input contract |

## 15. Edge cases and boundary conditions

- A length equality a+b=c is degenerate.
- Equal lengths can be used when distinct sticks exist.
- Return −1 if all triples fail.
- Very large sides may produce perimeter above two billion.

## 16. Test cases and expected results

Slashes in test inputs and outputs separate lines. Additional expected results were independently derived and then compared through the Java driver.

| Test | Input | Expected output | Purpose | Verification |
|---|---|---|---|---|
| TC01 | `5 / 1 1 1 3 3` | `1 3 3` | Official sample 1 | TESTED |
| TC02 | `3 / 1 2 3` | `-1` | Official sample 2 | TESTED |
| TC03 | `6 / 1 1 1 2 3 5` | `1 1 1` | Official sample 3 | TESTED |
| TC04 | `3 / 1000000000 1000000000 1000000000` | `1000000000 1000000000 1000000000` | Largest lengths fit safely | TESTED |
| TC05 | `6 / 2 3 3 5 9 20` | `3 3 5` | Large outliers must be skipped | TESTED |
| TC06 | `3 / 4 6 10` | `-1` | Equal sum is degenerate | TESTED |

## 17. Common mistakes and interview pitfalls

- Use a strict inequality.
- Return lengths in ascending order.
- Avoid selecting a stick occurrence twice.

## 18. Interview follow-up questions and answers

- How could you output the original stick IDs? Sort lengths together with their indices.
- Why are other triangle inequalities automatic? All sides are positive and c is the longest.
- Does choosing the largest two individually always make a triangle? No, the descending scan may skip large outliers.

## 19. Key takeaways and revision notes

Check consecutive sorted triples from largest to smallest and stop at the first valid one. Time O(n log n), extra space O(n).

## 20. References and validation status

- Specification **VERIFIED**. The canonical challenge page supplies the problem statement, difficulty, constraints, examples, and Java starter. [Official HackerRank challenge](https://www.hackerrank.com/challenges/maximum-perimeter-triangle/problem).
- Compilation **COMPILED**. JDK 17 compiled Java 8 and Java 17 builds, which ran locally on Java 8, 17, and 21.
- Samples and additional cases **TESTED**. 3 official sample sets, 3 additional cases, the dry run, and 0 separate stress cases passed.
- Differential testing **DIFFERENTIAL_TESTED**. 100 generated comparisons passed with seed 1729. Reference method — Enumerate all stick triples and compare the full perimeter and tie-break tuple.
- HackerRank submission **UNVERIFIED**. No submission was made.
