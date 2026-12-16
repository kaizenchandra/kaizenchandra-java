# Problem 24: Max Min

## 1. Problem overview

| Attribute | Details |
|---|---|
| Problem number | 24 |
| Platform | HackerRank |
| Problem title | Max Min |
| Difficulty | Medium |
| Category | Sorting and scanning |
| Primary pattern | Fixed-size window after sorting |
| Secondary patterns | Range minimization |
| Data structures | Primitive sorted array |
| Programming language | Java |
| Java compatibility | Java 17 target. Execution checked on Java 8, 17 and 21. |
| Optimal time complexity | O(n log n) |
| Auxiliary space complexity | O(n) |
| Problem URL | [Official HackerRank challenge](https://www.hackerrank.com/challenges/angry-children/problem) |
| Verification status | Verified |

## 2. Problem statement

Select exactly k positions from the array. Minimize the difference between the largest and smallest selected elements. Duplicate values at distinct positions are selectable separately.

## 3. Constraints

- 2 ≤ n ≤ 100,000.
- 2 ≤ k ≤ n.
- 0 ≤ arr[i] ≤ 1,000,000,000.

Selection does not require adjacency in the original array. Sorting lets us reduce the search to contiguous length-k windows, and range subtraction fits int.

## 4. Input and output format

### Input format

Read n and k on separate lines, then one value per line.

### Output format

Return the minimum range as int.

### Function signature


```java
public static int maxMin(int k, List<Integer> arr)
```

The first official example is shown below.

### Sample input


```text
7
3
10
100
300
200
1000
20
30
```

### Sample output


```text
20
```

### Sample explanation

From the first sample, choose 10, 20, and 30 for a span of 20. No length-three sorted window has a smaller span.

## 5. Interview explanation

Only the smallest and largest chosen values matter. Checking all k-element subsets is expensive. I sort the values and ask what happens if an optimal selection skips points inside its range. The span already contains at least k sorted positions. I can use the first k positions starting at its left endpoint and the resulting maximum is no larger than the original maximum. Thus some optimum is a contiguous block of k sorted positions. I scan all those blocks and subtract their first value from their last. Sorting dominates runtime at O(n log n) and I preserve the original data with a primitive copy. For example, choosing three values within a span of five guarantees three consecutive sorted positions in that span. Those positions can replace the original choice without widening it.

## 6. Algorithmic intuition and pattern recognition

When optimizing a range width, unselected items inside the same range can often replace selected endpoints. Sorting converts this to a window over ranks.

## 7. Approach 1 — Brute-force solution

### Intuition

Enumerate all k-position combinations.

### Algorithm

1. Generate every size-k subset of positions.
2. Compute its minimum and maximum values.
3. Keep the best difference.

### Pseudocode


```text
for each subset of k positions:
    answer = min(answer, subset maximum - subset minimum)
```

### Complexity

- Time O(k × C(n,k)).
- Auxiliary space O(k).

### Limitations

Combinatorial number of selections.

## 8. Approach 2 — Improved solution

Sorting already gives a direct scan. A separate feasibility search over candidate range sizes would repeat window processing.

## 9. Approach 3 — Optimal solution

### 9.1 Core insight

Among selected endpoints in sorted order, at least k positions fit. The first k give a range no wider than the original.

### 9.2 Algorithm

1. Copy the values to an int array and sort it.
2. Read the difference between first and last positions of each sorted size-k window.
3. Return the minimum, ending early when it reaches zero.

### 9.3 Data structure selection

The sorted array gives constant-time access to both endpoints. The search retains a single best range.

### 9.4 Pseudocode


```text
sort values
best = infinity
for left = 0 through n-k:
    best = min(best, values[left+k-1] - values[left])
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
    public static int maxMin(int k, List<Integer> arr) {
        int[] values = new int[arr.size()];
        int position = 0;
        for (int value : arr) {
            values[position++] = value;
        }
        Arrays.sort(values);

        int best = Integer.MAX_VALUE;
        for (int right = k - 1; right < values.length; right++) {
            int range = values[right] - values[right - k + 1];
            best = Math.min(best, range);
            if (best == 0) {
                return 0;
            }
        }
        return best;
    }
}
```

## 11. Code walkthrough

An enhanced for loop copies the input list without assuming random access. Iterating by each window’s right index yields left = right − k + 1.

## 12. Detailed dry run

### Input


```text
7
3
8
1
12
4
6
10
7
```

### Initial state

The sorted values are [1,4,6,7,8,10,12].

### Step-by-step execution

| Window | Endpoints | Range | Best |
|---|---|---|---|
| [1,4,6] | 1 and 6 | 5 | 5 |
| [4,6,7] | 4 and 7 | 3 | 3 |
| [6,7,8] | 6 and 8 | 2 | 2 |
| [7,8,10] | 7 and 10 | 3 | 2 |
| [8,10,12] | 8 and 12 | 4 | 2 |

### Final output


```text
2
```

## 13. Proof of correctness

Every contiguous size-k sorted window is a feasible selection, so its range cannot beat the global optimum. Conversely, for any feasible sorted selection with leftmost index i and rightmost index j, j ≥ i + k − 1. The contiguous block starting at i ends no farther right than j and has no greater range. Hence scanning the windows finds a range at most the global optimum and exactly matches it.

## 14. Time and space complexity analysis

Let n be the list length and k the requested selection size.

### Time complexity

Copying is Θ(n), sorting takes O(n log n), and up to n−k+1 windows are inspected in constant time each.

### Space complexity

The primitive copy and any sorting workspace are O(n). The input list is unmodified.

### Approach comparison

| Approach | Time complexity | Auxiliary space | Advantages | Limitations |
|---|---|---|---|---|
| Baseline | O(k × C(n,k)) | O(k) | Directly explores choices | Combinatorial number of selections. |
| Recommended | O(n log n) | O(n) | Simple endpoint-only scan | Uses a sorted copy |

## 15. Edge cases and boundary conditions

- When k = n, the full range is the only choice.
- At least k duplicate values can yield zero.
- Values can span 0 to 1,000,000,000 without int overflow.

## 16. Test cases and expected results

A slash in the input or output column separates lines. Every listed case was executed locally through the HackerRank Java 8 starter driver. Additional examples were independently derived before execution.

| Test case | Input | Expected output | Purpose | Verification |
|---|---|---|---|---|
| TC01 | `7 / 3 / 10 / 100 / 300 / 200 / 1000 / 20 / 30` | `20` | Official sample 1 | TESTED |
| TC02 | `10 / 4 / 1 / 2 / 3 / 4 / 10 / 20 / 30 / 40 / 100 / 200` | `3` | Official sample 2 | TESTED |
| TC03 | `5 / 2 / 1 / 2 / 1 / 2 / 1` | `0` | Official sample 3 | TESTED |
| TC04 | `2 / 2 / 0 / 1000000000` | `1000000000` | Minimum n and full numeric range | TESTED |
| TC05 | `4 / 4 / 8 / 2 / 6 / 3` | `6` | All values must be used | TESTED |
| TC06 | `4 / 3 / 5 / 5 / 2 / 5` | `0` | Sorted ties reach zero | TESTED |

## 17. Common mistakes and interview pitfalls

- The windows are contiguous only after sorting.
- Do not deduplicate, because duplicates represent selectable positions.
- A k-element window ends at left + k − 1.

## 18. Interview follow-up questions and answers

- Can you output selected positions? Sort value-index pairs and recover indices from the best window.
- How would a bounded tiny value range help? A histogram can grow a narrow interval over bucket counts.
- What if the subset must be contiguous in original order? Use two monotone deques to maintain window minima and maxima.

## 19. Key takeaways and revision notes

After sorting, an optimal k-selection can be represented by its tightest contiguous window. Time O(n log n), auxiliary space O(n).

## 20. References and validation status

- Specification **VERIFIED**. The canonical challenge page supplies the statement, constraints, samples, and Java 8 starter. [HackerRank challenge](https://www.hackerrank.com/challenges/angry-children/problem).
- Java **COMPILED**. JDK 17 built the assembled starter with both `--release 8` and `--release 17`. The Java 8 build ran on JDK 8. The Java 17 build ran on JDK 17 and JDK 21.
- Official samples **TESTED**. 3 official sample input/output sets passed.
- Additional cases **TESTED**. 3 table cases and the dry run passed. 1 stress cases passed.
- Differential testing **DIFFERENTIAL_TESTED**. 100 generated stdin cases matched an independent reference using seed 1729. Reference method — Enumerating k-position combinations.
- HackerRank submission **UNVERIFIED**. No submission was made.
- Java reference. [Java 17 primitive array sorting](https://docs.oracle.com/en/java/javase/17/docs/api/java.base/java/util/Arrays.html#sort(int%5B%5D)).
