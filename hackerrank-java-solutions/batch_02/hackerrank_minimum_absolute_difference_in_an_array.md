# Problem 47: Minimum Absolute Difference in an Array

## 1. Problem overview

| Attribute | Details |
|---|---|
| Problem number | 47 |
| Platform | HackerRank |
| Problem title | Minimum Absolute Difference in an Array |
| Difficulty | Easy |
| Category | Sorting |
| Primary pattern | Adjacent-pair scan |
| Secondary patterns | Order statistics |
| Data structures | Primitive sorted array copy |
| Programming language | Java |
| Java compatibility | Java 17 target. Execution checked on Java 8, 17 and 21. |
| Optimal time complexity | O(n log n) |
| Auxiliary space complexity | O(n) |
| Problem URL | [Official HackerRank challenge](https://www.hackerrank.com/challenges/minimum-absolute-difference-in-an-array/problem) |
| Verification status | Verified |

## 2. Problem statement

Find the smallest absolute difference between any two distinct positions in an integer array. Duplicates at different positions are valid pairs.

## 3. Constraints

- 2 ≤ n ≤ 100,000.
- −1,000,000,000 ≤ arr[i] ≤ 1,000,000,000.

A sorted difference can be as large as 2,000,000,000 and still fits int. Sorting avoids a quadratic number of pair comparisons.

## 4. Input and output format

### Input format

Read n, then n space-separated integers.

### Output format

Return the minimum absolute difference as int.

### Function signature


```java
public static int minimumAbsoluteDifference(List<Integer> arr)
```

The first official example is shown below.

### Sample input


```text
3
3 -7 0
```

### Sample output


```text
3
```

### Sample explanation

Sorting [3,−7,0] gives [−7,0,3], whose gaps are 7 and 3. The smallest is 3.

## 5. Interview explanation

I could compare every pair, but sorting lets me focus on neighbors. A pair spanning several positions has a total gap equal to the sum of the intervening nonnegative gaps. At least one adjacent pair there is no farther apart, so some minimum pair will be adjacent in sorted order. I sort a primitive copy, inspect each neighboring gap, and stop early if I see a zero, since no smaller result is possible. The value bounds keep the sorted subtraction within int. Sorting accounts for O(n log n) time and the copy preserves the supplied list. The key argument is that any wider pair spans consecutive gaps, and those gaps are all nonnegative after sorting.

## 6. Algorithmic intuition and pattern recognition

A minimum gap is a local property once values are ordered. Sorting lets one scan replace pair enumeration.

## 7. Approach 1 — Brute-force solution

### Intuition

Evaluate all distinct position pairs.

### Algorithm

1. Choose each i and all larger j.
2. Compute their absolute difference.
3. Keep the minimum.

### Pseudocode


```text
for every i < j: best = min(best, abs(arr[i] - arr[j]))
```

### Complexity

- Time O(n²).
- Auxiliary space O(1).

### Limitations

Does far more comparisons than needed.

## 8. Approach 2 — Improved solution

Insert each value into a TreeSet, checking its current predecessor and successor. Detect a duplicate at insertion and return zero. This supports a stream and costs O(n log n) time and O(n) auxiliary space.

## 9. Approach 3 — Optimal solution

### 9.1 Core insight

Every nonadjacent sorted gap contains an adjacent gap no larger than itself.

### 9.2 Algorithm

1. Copy values into an int array and sort it.
2. Compute the difference of each consecutive pair.
3. Return the minimum or exit early at zero.

### 9.3 Data structure selection

A primitive array supports efficient sorting and adjacent access. One int tracks the best gap.

### 9.4 Pseudocode


```text
sort copied array
for i from 1 through n-1:
    best = min(best, a[i]-a[i-1])
    if best == 0: return 0
return best
```

### 9.5 Algorithm visualization

The state transitions are shown in the dry-run table in section 12.

## 10. Optimal Java code solution

Replace the starter `Result` class with this class. Keep the supplied `Solution` driver. 


```java
import java.util.Arrays;
import java.util.List;

class Result {
    public static int minimumAbsoluteDifference(List<Integer> arr) {
        int[] values = new int[arr.size()];
        int index = 0;
        for (int value : arr) {
            values[index++] = value;
        }
        Arrays.sort(values);
        int best = Integer.MAX_VALUE;
        for (int i = 1; i < values.length; i++) {
            best = Math.min(best, values[i] - values[i - 1]);
            if (best == 0) {
                return 0;
            }
        }
        return best;
    }
}
```

## 11. Code walkthrough

Nonnegative subtraction follows from the sorted order. The inclusive numeric bounds guarantee safe int arithmetic.

## 12. Detailed dry run

### Input


```text
5
8 -4 3 -2 9
```

### Initial state

Sorted array is [−4,−2,3,8,9]. Best starts at Integer.MAX_VALUE.

### Step-by-step execution

| Adjacent pair | Gap | Best |
|---|---|---|
| −4,−2 | 2 | 2 |
| −2,3 | 5 | 2 |
| 3,8 | 5 | 2 |
| 8,9 | 1 | 1 |

### Final output


```text
1
```

## 13. Proof of correctness

For any sorted indices i < j, their difference is the sum of adjacent gaps from i to j. All gaps are nonnegative, so the difference is at least the minimum adjacent gap. Every adjacent pair is itself a legal pair of positions, so the global minimum equals the minimum adjacent gap. The scan checks each such gap, unless zero already proves an optimum.

## 14. Time and space complexity analysis

Let n be array length.

### Time complexity

Copy and scan take Θ(n). The primitive sort takes O(n log n) on the target Java runtime.

### Space complexity

The primitive copy and sorting workspace use O(n) auxiliary space. The input remains unchanged.

### Approach comparison

| Approach | Time complexity | Auxiliary space | Advantages | Limitations |
|---|---|---|---|---|
| Baseline | O(n²) | O(1) | Direct pairwise computation | Does far more comparisons than needed. |
| Ordered insertion | O(n log n) | O(n) | Online updates to the best gap | Balanced-tree overhead |
| Recommended | O(n log n) | O(n) | Simple deterministic comparison-sort approach | Needs a sorted view of the values |

## 15. Edge cases and boundary conditions

- With two positions there is exactly one gap.
- Any duplicate yields zero.
- Negative and positive keys can be adjacent.
- The widest supported gap fits int.

## 16. Test cases and expected results

A slash in the input or output column separates lines. Every listed case was executed locally through the official HackerRank Java 8 starter driver. Additional examples were independently derived before execution.

| Test case | Input | Expected output | Purpose | Verification |
|---|---|---|---|---|
| TC01 | `3 / 3 -7 0` | `3` | Official sample 1 | TESTED |
| TC02 | `10 / -59 -36 -13 1 -53 -92 -2 -96 -54 75` | `1` | Official sample 2 | TESTED |
| TC03 | `5 / 1 -3 71 68 17` | `3` | Official sample 3 | TESTED |
| TC04 | `2 / -1000000000 1000000000` | `2000000000` | Two numeric extremes | TESTED |
| TC05 | `3 / 1 5 1` | `0` | Duplicate values | TESTED |
| TC06 | `4 / -20 -3 -4 -11` | `1` | All negative | TESTED |

## 17. Common mistakes and interview pitfalls

- Do not drop duplicates before sorting.
- Compare adjacent sorted values, not adjacent original values.
- Use long for subtraction if generalized to arbitrary int values.

## 18. Interview follow-up questions and answers

- Can you return the original indices? Sort value-and-index pairs and keep the IDs of the best adjacent pair.
- What if values arrive as a stream? Maintain an ordered set and check incoming neighbors.
- Can a small bounded domain be faster? Use a histogram and scan the nonempty buckets in order.

## 19. Key takeaways and revision notes

Sort once and scan adjacent gaps. Time O(n log n), auxiliary space O(n).

## 20. References and validation status

- Specification **VERIFIED**. The canonical challenge page supplies the statement, constraints, samples, and Java 8 starter. [HackerRank challenge](https://www.hackerrank.com/challenges/minimum-absolute-difference-in-an-array/problem).
- Java **COMPILED**. JDK 17 built the Java solution and its execution driver with both `--release 8` and `--release 17`. The Java 8 build ran on JDK 8. The Java 17 build ran on JDK 17 and JDK 21.
- Official samples **TESTED**. 3 official sample input/output sets passed.
- Additional cases **TESTED**. 3 table cases and the dry run passed. 1 stress cases passed.
- Differential testing **DIFFERENTIAL_TESTED**. 100 generated stdin cases matched an independent reference using seed 1729. Reference method — Compare absolute differences for every pair of positions.
- HackerRank submission **UNVERIFIED**. No submission was made.
- Java API reference. [Java 17 Arrays.sort(int[])](https://docs.oracle.com/en/java/javase/17/docs/api/java.base/java/util/Arrays.html#sort(int%5B%5D)).
