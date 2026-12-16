# Problem 29: Merge Sort: Counting Inversions

## 1. Problem overview

| Attribute | Details |
|---|---|
| Problem number | 29 |
| Platform | HackerRank |
| Problem title | Merge Sort: Counting Inversions |
| Difficulty | Hard |
| Category | Sorting |
| Primary pattern | Merge-sort inversion counting |
| Secondary patterns | Divide and conquer |
| Data structures | Array copy and shared merge buffer |
| Programming language | Java |
| Java compatibility | Java 17 target. Execution checked on Java 8, 17 and 21. |
| Optimal time complexity | O(n log n) |
| Auxiliary space complexity | O(n) |
| Problem URL | [Official HackerRank challenge](https://www.hackerrank.com/challenges/ctci-merge-sort/problem) |
| Verification status | Verified |

## 2. Problem statement

Count pairs of indices i < j for which arr[i] is strictly greater than arr[j]. Equal values do not count.

## 3. Constraints

- 1 ≤ d ≤ 15 test cases.
- 1 ≤ n ≤ 100,000.
- 1 ≤ arr[i] ≤ 10,000,000.

At 100,000 elements a reverse array produces 4,999,950,000 inversions. Use long for counts and a single reusable merge buffer.

## 4. Input and output format

### Input format

Read d, then per case n and a line of n values.

### Output format

Return the inversion count as long.

### Function signature


```java
public static long countInversions(List<Integer> arr)
```

The first official example is shown below.

### Sample input


```text
2
5
1 1 1 2 2
5
2 1 3 1 2
```

### Sample output


```text
0
4
```

### Sample explanation

The first array is ordered. In the second, the first 2 contributes two inversions, and 3 contributes two more.

## 5. Interview explanation

A pairwise scan states the rule clearly but does quadratic comparisons. Merge sort already divides positions into earlier and later halves, so I count each half recursively and then count cross-half pairs during merging. If the smallest unmerged right value is below the smallest unmerged left value, it is below every remaining left value because that half is sorted. I can add their whole count at once. Choosing the left value on a tie keeps equal pairs out of the count. Each merge is linear and each pair belongs either to one child or to the cross-half case. I use long because a descending array exceeds the int limit. Even a descending array of 100,000 distinct values produces almost five billion pairs, so I store the count as a long from the start.

## 6. Algorithmic intuition and pattern recognition

Use sorted subproblems to aggregate cross-boundary comparisons. The same divide-and-conquer layout works for related pair-count predicates when they are monotone over sorted halves.

## 7. Approach 1 — Brute-force solution

### Intuition

Check each index pair directly.

### Algorithm

1. Iterate each earlier index.
2. Inspect every later index.
3. Increment the count when the earlier value exceeds the later value.

### Pseudocode


```text
for every i < j:
    if a[i] > a[j]: count++
```

### Complexity

- Time O(n²).
- Auxiliary space O(1).

### Limitations

Quadratic even for sorted input.

## 8. Approach 2 — Improved solution

Coordinate-compress values, scan right to left and query how many existing values are strictly below the current rank. This also gives O(n log n) time and O(n) auxiliary space, with an explicit index for ranks.

## 9. Approach 3 — Optimal solution

### 9.1 Core insight

Taking a strictly smaller right value creates an inversion with every unmerged left value.

### 9.2 Algorithm

1. Copy the list to a primitive array.
2. Recursively sort and count both half-open halves.
3. Merge them, adding the number of remaining left values whenever the next right value is strictly smaller.
4. Copy the merged interval back and return the combined count.

### 9.3 Data structure selection

A shared auxiliary array holds merged output. The recursion stores only ranges and accumulates long totals.

### 9.4 Pseudocode


```text
count(lo, hi):
    if hi-lo <= 1: return 0
    total = count(lo, mid) + count(mid, hi)
    merge sorted halves, adding mid-i when taking a smaller right value
    copy merged interval back and return total
```

### 9.5 Algorithm visualization

The state transitions are shown in the dry-run table in section 12.

## 10. Optimal Java code solution

Replace the starter `Result` class with this class. Keep the supplied `Solution` driver. 


```java
import java.util.List;

class Result {
    public static long countInversions(List<Integer> arr) {
        int[] values = new int[arr.size()];
        int index = 0;
        for (int value : arr) {
            values[index++] = value;
        }
        return sortAndCount(values, new int[values.length], 0, values.length);
    }

    private static long sortAndCount(int[] values, int[] buffer, int lo, int hi) {
        if (hi - lo <= 1) {
            return 0;
        }
        int mid = lo + (hi - lo) / 2;
        long count = sortAndCount(values, buffer, lo, mid)
                + sortAndCount(values, buffer, mid, hi);
        if (values[mid - 1] <= values[mid]) {
            return count;
        }
        int left = lo;
        int right = mid;
        int write = lo;
        while (left < mid && right < hi) {
            if (values[left] <= values[right]) {
                buffer[write++] = values[left++];
            } else {
                buffer[write++] = values[right++];
                count += mid - left;
            }
        }
        while (left < mid) {
            buffer[write++] = values[left++];
        }
        while (right < hi) {
            buffer[write++] = values[right++];
        }
        System.arraycopy(buffer, lo, values, lo, hi - lo);
        return count;
    }
}
```

## 11. Code walkthrough

The helper sorts in place inside the private array. Copying back completes the sorted-state contract for the calling merge. The shortcut when the boundary is ordered skips a merge that adds no cross inversions.

## 12. Detailed dry run

### Input


```text
1
5
2 1 3 1 2
```

### Initial state

The copied array is [2,1,3,1,2]. All ranges are half-open.

### Step-by-step execution

| Merge or shortcut | Left and right sorted before merging | Cross count | Sorted result |
|---|---|---|---|
| [0,2) | [2] and [1] | 1 | [1,2] |
| [3,5) | [1] and [2] | 0 | [1,2] |
| [2,5) | [3] and [1,2] | 2 | [1,2,3] |
| [0,5) | [1,2] and [1,2,3] | 1 (2 exceeds right 1) | [1,1,2,2,3] |

### Final output


```text
4
```

## 13. Proof of correctness

By induction each child returns the exact count for pairs inside that child and leaves its values sorted. Every remaining pair has an earlier index in the left child and a later index in the right child. Taking a right value smaller than the current left creates inversions with exactly the remaining left values, since earlier merged left entries are at most that value. Taking a left value creates no inverse pair with any later right entry. Each right occurrence is merged once, so all and only cross pairs are added. Summing the disjoint pair classes yields the answer.

## 14. Time and space complexity analysis

Let n be array length for a case.

### Time complexity

Each recursion level touches O(n) entries and the depth is O(log n), giving worst-case O(n log n). Already sorted input skips each merge and takes Θ(n).

### Space complexity

Both primitive arrays use O(n) storage and the stack depth is O(log n). The original list is unchanged.

### Approach comparison

| Approach | Time complexity | Auxiliary space | Advantages | Limitations |
|---|---|---|---|---|
| Baseline | O(n²) | O(1) | Direct correctness oracle | Quadratic even for sorted input. |
| Fenwick tree | O(n log n) | O(n) | Supports streaming after ranks are known | Needs rank compression |
| Recommended | O(n log n) | O(n) | Aggregates many pairs at each merge | Uses a full-size merge buffer |

## 15. Edge cases and boundary conditions

- A singleton produces zero.
- Equal pairs contribute zero even across the split.
- Strictly descending input reaches n(n−1)/2.
- Repeated runs of equal numbers still need a stable tie decision.

## 16. Test cases and expected results

A slash in the input or output column separates lines. Every listed case was executed locally through the official HackerRank Java 8 starter driver. Additional examples were independently derived before execution.

| Test case | Input | Expected output | Purpose | Verification |
|---|---|---|---|---|
| TC01 | `2 / 5 / 1 1 1 2 2 / 5 / 2 1 3 1 2` | `0 / 4` | Official sample 1 | TESTED |
| TC02 | `1 / 1 / 1` | `0` | Singleton | TESTED |
| TC03 | `1 / 5 / 3 3 3 3 3` | `0` | All equal | TESTED |
| TC04 | `1 / 5 / 5 4 3 2 1` | `10` | Reverse order | TESTED |
| TC05 | `1 / 4 / 2 2 1 1` | `4` | Repeated descending values | TESTED |

## 17. Common mistakes and interview pitfalls

- Counting ties overstates the answer.
- Add all remaining left values, not only the compared one.
- Return long throughout recursion and accumulation.

## 18. Interview follow-up questions and answers

- Can the input be sorted as a side effect? Yes, merge directly into a mutable array if allowed.
- How would you count only local inversions? Compare adjacent pairs directly.
- Can sorted ranks support dynamic additions? A Fenwick tree can count new inversions with known ranks.

## 19. Key takeaways and revision notes

During a merge, one smaller right occurrence can account for an entire left suffix. Time O(n log n), auxiliary space O(n).

## 20. References and validation status

- Specification **VERIFIED**. The canonical challenge page supplies the statement, constraints, samples, and Java 8 starter. [HackerRank challenge](https://www.hackerrank.com/challenges/ctci-merge-sort/problem).
- Java **COMPILED**. JDK 17 built the Java solution and its execution driver with both `--release 8` and `--release 17`. The Java 8 build ran on JDK 8. The Java 17 build ran on JDK 17 and JDK 21.
- Official samples **TESTED**. 1 official sample input/output sets passed.
- Additional cases **TESTED**. 4 table cases and the dry run passed. 1 stress cases passed.
- Differential testing **DIFFERENTIAL_TESTED**. 100 generated stdin cases matched an independent reference using seed 1729. Reference method — Enumerate every pair of indices and count strict inversions.
- HackerRank submission **UNVERIFIED**. No submission was made.
