# Problem 3: Sherlock and Array

## 1. Problem overview

| Attribute | Details |
|---|---|
| Problem number | 3 |
| Platform | HackerRank |
| Problem title | Sherlock and Array |
| Difficulty | Easy |
| Category | Prefix sums |
| Primary pattern | Rolling prefix and suffix sums |
| Secondary patterns | Equilibrium index |
| Data structures | Two scalar sums |
| Programming language | Java |
| Java compatibility | Java 17 target. Execution checked on Java 8, 17 and 21. |
| Optimal time complexity | O(n) |
| Auxiliary space complexity | O(1) |
| Problem URL | [Official HackerRank challenge](https://www.hackerrank.com/challenges/sherlock-and-array/problem) |
| Verification status | Partial |

## 2. Problem statement

Given several arrays, decide whether any element has the same sum strictly to its left and strictly to its right. An empty side contributes zero. Return `YES` if a pivot exists, otherwise `NO`.

## 3. Constraints

- 1 ≤ T ≤ 10 arrays.
- 1 ≤ n ≤ 100,000 per array.
- The printed bound is 1 ≤ arr[i] ≤ 20,000. Official sample 1 contains zeros, which the implementation supports.
- Array positions range from 0 to n − 1.

Recomputing both sides for each pivot is too expensive at 100,000 elements. The written maximum total is 2,000,000,000. Using long for the running sums also makes the arithmetic robust to broader integer inputs.

## 4. Input and output format

### Input format

Read T. For each case read n on its own line and the n elements on the next line.

### Output format

Return the uppercase decision for one array. The driver writes one line per case.

### Function signature


```java
public static String balancedSums(List<Integer> arr)
```

The first official example is shown below.

### Sample input


```text
2
3
1 2 3
4
1 2 3 3
```

### Sample output


```text
NO
YES
```

### Sample explanation

In `[1,2,3]` no pivot works. At index 2 in `[1,2,3,3]`, the excluded pivot has a sum of 3 on both sides.

## 5. Interview explanation

I need the two sums that exclude each candidate element. I could add both sides from scratch for every index, but adjacent candidates share nearly all of their elements. I first compute the total and keep two running sums. At each pivot I subtract its value from the right side, compare the two sides, and add the pivot to the left side for the next iteration. Those updates keep both sums equal to the segments they represent. We return as soon as a match appears. This takes two linear passes, which are still O(n), and the method holds just two sums, so auxiliary space is constant. I start with an empty left side, so the first element is a candidate. A single-element array succeeds immediately because both sides are empty.

## 6. Algorithmic intuition and pattern recognition

Adjacent pivots move exactly one value across each boundary. This turns a prefix-sum lookup into a running state, a standard optimization when every query is visited in index order.

## 7. Approach 1 — Brute-force solution

### Intuition

Try each pivot with fresh sums.

### Algorithm

1. For each index sum the elements before it.
2. Independently sum the elements after it.
3. Return YES on equality, otherwise continue.

### Pseudocode


```text
for pivot in indices:
    if sum(before pivot) == sum(after pivot): return YES
return NO
```

### Complexity

- Time O(n²).
- Auxiliary space O(1).

### Limitations

Without a matching pivot, n − 1 values are summed for each of n candidates.

## 8. Approach 2 — Improved solution

Build a prefix sum array P with P[0] = 0. The two sides at index i are P[i] and P[n] − P[i + 1]. This takes two linear passes and n + 1 auxiliary entries. A table is useful when pivot queries arrive in arbitrary order.

## 9. Approach 3 — Optimal solution

### 9.1 Core insight

Just before the comparison, moving the current value out of right leaves the sum exclusively after the pivot.

### 9.2 Algorithm

1. Sum the whole list into right and initialize left to zero.
2. Subtract the pivot from right and compare left with right.
3. On a mismatch add the pivot to left and continue.
4. Return NO if the scan ends.

### 9.3 Data structure selection

Two long variables cover all arithmetic. Enhanced for loops give linear traversal even for sequential Java lists.

### 9.4 Pseudocode


```text
left = 0; right = sum(array)
for pivot in array:
    right -= pivot
    if left == right: return YES
    left += pivot
return NO
```

### 9.5 Algorithm visualization

The state transitions are shown in the dry-run table in section 12.

## 10. Optimal Java code solution

Replace the starter `Result` class with this class. Keep the supplied `Solution` driver. 


```java
import java.util.List;

class Result {
    public static String balancedSums(List<Integer> arr) {
        long right = 0;
        for (int value : arr) {
            right += value;
        }
        long left = 0;
        for (int pivot : arr) {
            right -= pivot;
            if (left == right) {
                return "YES";
            }
            left += pivot;
        }
        return "NO";
    }
}
```

## 11. Code walkthrough

The first loop puts the entire list in right. The second moves the pivot in two phases to exclude it during the equality check. A successful comparison returns without traversing later candidates.

## 12. Detailed dry run

### Input


```text
1
4
1 2 3 3
```

### Initial state

left = 0 and right = 9 before the pivot scan.

### Step-by-step execution

| Pivot index | Value | Right after subtraction | Left at comparison | Outcome |
|---:|---:|---:|---:|---|
| 0 | 1 | 8 | 0 | Advance with left = 1 |
| 1 | 2 | 6 | 1 | Advance with left = 3 |
| 2 | 3 | 3 | 3 | Return YES |

### Final output


```text
YES
```

## 13. Proof of correctness

At entry to iteration i, left sums indices below i and right sums indices at least i. Initialization establishes this for i = 0. Subtracting arr[i] gives the sum strictly above i, so an equal comparison is sound. Adding arr[i] to left restores the invariant for i + 1. If the loop ends all candidates have failed their exact comparison.

## 14. Time and space complexity analysis

Let n be the number of elements in one case.

### Time complexity

The first pass always reads n elements. The second reads at most n, so runtime is Θ(n) even when a match comes early.

### Space complexity

The two long values and loop state take constant auxiliary space. The input list is supplied by the driver.

### Approach comparison

| Approach | Time complexity | Auxiliary space | Advantages | Limitations |
|---|---|---|---|---|
| Baseline | O(n²) | O(1) | Direct specification | Repeats sums across nearby pivots |
| Prefix table | O(n) | O(n) | Constant-time pivot lookup | Stores every prefix |
| Recommended | O(n) | O(1) | Constant auxiliary space | Requires a total before the pivot scan |

## 15. Edge cases and boundary conditions

- A singleton always works since both sides are empty.
- Zeros can allow an endpoint or several indices to work.
- All-positive arrays of length two have no pivot.

## 16. Test cases and expected results

A slash in the input or output column separates lines. Every listed case was executed locally through the HackerRank Java 8 starter driver. Additional examples were independently derived before execution.

| Test case | Input | Expected output | Purpose | Verification |
|---|---|---|---|---|
| TC01 | `2 / 3 / 1 2 3 / 4 / 1 2 3 3` | `NO / YES` | Official sample 1 | TESTED |
| TC02 | `3 / 5 / 1 1 4 1 1 / 4 / 2 0 0 0 / 4 / 0 0 2 0` | `YES / YES / YES` | Official sample 2 | TESTED |
| TC03 | `1 / 1 / 7` | `YES` | Singleton | TESTED |
| TC04 | `1 / 2 / 5 5` | `NO` | Two positives | TESTED |
| TC05 | `1 / 3 / 0 0 0` | `YES` | All zeros as extension supported by samples | TESTED |

## 17. Common mistakes and interview pitfalls

- Comparing before subtracting includes the pivot on one side.
- Testing only interior indices misses valid endpoints.
- Adding the pivot to left too early changes the comparison.

## 18. Interview follow-up questions and answers

- Would negatives break the approach? No. The invariant is algebraic and assumes no ordering.
- Can you return every pivot? Accumulate the index on equality and continue moving the pivot.
- Can you do this on a one-shot stream? Replay the stream or buffer the values unless the total comes with the stream.

## 19. Key takeaways and revision notes

For a comparison around an excluded pivot, subtract from right, compare, then add to left. Time O(n), auxiliary space O(1).

## 20. References and validation status

- Specification **PARTIAL**. The written lower element bound is 1, while official sample 1 contains zeros. The solver and validation cover both. [HackerRank challenge](https://www.hackerrank.com/challenges/sherlock-and-array/problem).
- Java **COMPILED**. JDK 17 built the assembled starter with both `--release 8` and `--release 17`. The Java 8 build ran on JDK 8. The Java 17 build ran on JDK 17 and JDK 21.
- Official samples **TESTED**. 2 official sample input/output sets passed.
- Additional cases **TESTED**. 3 table cases and the dry run passed. 1 stress cases passed.
- Differential testing **DIFFERENTIAL_TESTED**. 100 generated stdin cases matched an independent reference using seed 1729. Reference method — Independent sums on both sides of each candidate index.
- HackerRank submission **UNVERIFIED**. No submission was made.
