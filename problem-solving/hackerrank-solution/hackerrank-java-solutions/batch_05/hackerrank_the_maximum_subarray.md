# Problem 105: The Maximum Subarray

## 1. Problem overview

| Attribute | Details |
|---|---|
| Problem number | 105 |
| Platform | HackerRank |
| Problem title | The Maximum Subarray |
| Difficulty | Medium |
| Category | Dynamic programming |
| Primary pattern | Kadane's recurrence and positive summation |
| Secondary patterns | Nonempty subarray and subsequence |
| Data structures | Four running accumulators |
| Programming language | Java |
| Java compatibility | Java 17 target, tested on Java 8, 17 and 21 |
| Optimal time complexity | O(n) |
| Auxiliary space complexity | O(1) |
| Problem URL | [Official challenge](https://www.hackerrank.com/challenges/maxsubarray/problem) |
| Verification status | Verified |

## 2. Problem statement

From one sequence, compute the largest sum of any nonempty contiguous slice and the largest sum of any nonempty subsequence. A subsequence can skip elements while retaining the order of those it selects.

## 3. Constraints

There are 1–10 cases, each containing 1–100,000 values from −10,000 through 10,000. The largest possible sum is 1,000,000,000, within int.

## 4. Input and output format

### Input format

Read t, then n and a row of n integers for every test case.

### Output format

Return a list of two integers, contiguous sum first and subsequence sum second. The driver writes two space-separated values per case.

### Function signature

```java
public static List<Integer> maxSubarray(List<Integer> arr)
```

### Sample input

Official sample.

```text
2
4
1 2 3 4
6
2 -1 2 3 4 -5
```

### Sample output

```text
10 10
10 11
```

### Sample explanation

The first case keeps all four values for 10 in both variants. In the second, the best contiguous slice ends at 4 and sums to 10, while skipping negative values gives 11.

## 5. Interview explanation

I solve the two objectives in the same pass because they have different rules. For a contiguous slice ending at the current position, I either start at the current value or extend the best slice ending one position earlier. Extending helps precisely when that earlier sum is positive. I keep the maximum of those ending sums across the scan. For a subsequence, positives can all be selected in their original order because gaps are allowed. If no positive exists, I select the single largest element to meet the nonempty requirement. I track that largest element separately, so an all-negative array returns its strongest negative twice. This reads each entry once and uses constant extra state. For a sanity check, two large positives separated by a small negative can contribute to both answers, though the contiguous result has to include the negative.

## 6. Algorithmic intuition and pattern recognition

Contiguity couples each decision only to the preceding ending state. The subsequence objective removes that coupling, so independent contributions determine the result.

## 7. Approach 1 — Brute-force solution

### Intuition

Enumerate contiguous intervals and all nonempty subsequences directly.

### Algorithm

1. Sum every contiguous slice.
2. Try all nonempty index subsets and sum their values.
3. Take the maximum of each family.

### Pseudocode

```text
bestInterval = max(sum every nonempty interval)
bestSequence = max(sum every nonempty index subset)
return [bestInterval, bestSequence]
```

### Complexity

Time O(n³ + n·2ⁿ). Auxiliary space O(n).

### Limitations

Subsequence enumeration grows exponentially and is feasible only for small reference cases.

## 8. Approach 2 — Improved solution

Extend each interval from its start with a running sum and independently add all positive values for the subsequence.

Time O(n²). Auxiliary space O(1). The subsequence part becomes linear. The contiguous part still visits all O(n²) boundary pairs.

## 9. Approach 3 — Optimal solution

### 9.1 Core insight

All intervals ending at i either start at i or extend an interval ending at i−1.

### 9.2 Algorithm

1. Initialize maxima below any valid value and the positive sum to zero.
2. For each value update endingHere from the greater of its extension and a restart.
3. Track the best ending sum anywhere, largest element and sum of positive values.
4. Use the largest element for the subsequence when there are no positives.

### 9.3 Data structure selection

A single ending-sum state replaces a DP table. The other three accumulators track the best completed interval, largest value and positive sum.

### 9.4 Pseudocode

```text
for x in input:
    ending = max(0, ending) + x
    best = max(best, ending)
    largest = max(largest, x)
    if x > 0: positive += x
return [best, positive if positive > 0 else largest]
```

### 9.5 Algorithm visualization

Section 12 traces where the contiguous state restarts and where the subsequence skips negatives.

## 10. Optimal Java code solution

Replace the supplied `Result` class with the class below. Put its imports with the starter imports and retain the supplied driver.

```java
import java.util.*;

class Result {
    public static List<Integer> maxSubarray(List<Integer> arr) {
        int endingHere = 0;
        int bestSubarray = Integer.MIN_VALUE;
        int largestElement = Integer.MIN_VALUE;
        int positiveSum = 0;
        for (int value : arr) {
            endingHere = Math.max(endingHere, 0) + value;
            bestSubarray = Math.max(bestSubarray, endingHere);
            largestElement = Math.max(largestElement, value);
            if (value > 0) {
                positiveSum += value;
            }
        }
        int bestSubsequence = positiveSum > 0 ? positiveSum : largestElement;
        return Arrays.asList(bestSubarray, bestSubsequence);
    }
}
```

## 11. Code walkthrough

- endingHere begins at zero as a recurrence seed. bestSubarray begins at the smallest int to enforce nonemptiness.
- All positive contributions enter positiveSum, while largestElement is updated on every input.
- The result list is created in the same order the driver prints it.

## 12. Detailed dry run

### Input

```text
1
7
-4 3 -2 5 -9 4 1
```

### Initial state

The ending sum is zero, the global and element maxima are unset, and positiveSum is zero.

### Step-by-step execution

| Step | Current element/state | Operation | Updated state | Result |
|---:|---|---|---|---|
| 1 | −4 | Start a slice | Ending −4, positive 0 | Best −4 |
| 2 | 3 | Restart at 3 | Ending 3, positive 3 | Best 3 |
| 3 | −2 | Extend | Ending 1, positive 3 | Best 3 |
| 4 | 5 | Extend | Ending 6, positive 8 | Best 6 |
| 5 | −9 | Extend | Ending −3, positive 8 | Best 6 |
| 6 | 4 | Restart | Ending 4, positive 12 | Best 6 |
| 7 | 1 | Extend | Ending 5, positive 13 | Best 6 |

### Final output

```text
6 13
```

## 13. Proof of correctness

For the first element the best ending interval contains exactly that element. Inductively an interval ending at the next index either starts there or extends an earlier interval ending at its predecessor. Taking the better of these options preserves the recurrence, and the largest ending sum over all indices covers all nonempty intervals.

A maximum subsequence can contain every positive element and omit every negative element. If there are no positives, no nonempty selection exceeds its largest element, which is attainable alone. The second result follows.

## 14. Time and space complexity analysis

### Time complexity

For n values, each recurrence and accumulation step costs O(1), so the pass costs O(n).

### Space complexity

The four running variables and iterator use O(1) auxiliary space. The input list and fixed two-item output are separate.

### Approach comparison

| Approach | Time | Auxiliary space | Trade-off |
|---|---|---|---|
| Baseline | O(n³ + n·2ⁿ) | O(n) | Defines both objectives directly |
| Running interval sums | O(n²) | O(1) | Avoids recomputing each interval sum |
| Recommended | O(n) | O(1) | One pass for both nonempty objectives |

## 15. Edge cases and boundary conditions

- All negatives return the largest negative in both columns.
- A zero beats every negative and still forms a nonempty choice.
- Large positive input reaches 10⁹ in each column and fits the Java return type.

## 16. Test cases and expected results

The fixtures below ran locally on all three Java runtimes. Input and output cells preserve line order.

| Test case | Input | Expected output | Purpose | Verification |
|---|---|---|---|---|
| TC01 | 2<br>4<br>1 2 3 4<br>6<br>2 -1 2 3 4 -5 | 10 10<br>10 11 | Official sample | TESTED |
| TC02 | 1<br>5<br>-2 -3 -1 -4 -6 | -1 -1 | Official sample | TESTED |
| TC03 | 1<br>1<br>-6 | -6 -6 | Single negative value | TESTED |
| TC04 | 1<br>3<br>-4 0 -7 | 0 0 | Zero beats negative values | TESTED |
| TC05 | 1<br>5<br>8 -20 6 -1 7 | 12 21 | Different contiguous and noncontiguous winners | TESTED |
| TC06 | 1<br>7<br>-4 3 -2 5 -9 4 1 | 6 13 | Detailed dry run | TESTED |
| TC07 | Maximum published positive sum (generated) | 1000000000 1000000000 | Maximum published positive sum | TESTED |

## 17. Common mistakes and interview pitfalls

- Seeding the global best with zero incorrectly permits an empty result.
- Using the best overall slice as the preceding ending state can join disconnected intervals.
- Keeping only contiguous positive runs misses slices improved by crossing a small negative value.

## 18. Interview follow-up questions and answers

- **How can you return the optimal interval?** Track the start of the current ending state and copy its boundaries when the global best improves.
- **Can both results be streamed?** Yes. Four accumulators are sufficient.
- **What if an empty result is permitted?** Allow zero as the global maximum and as the subsequence fallback.

## 19. Key takeaways and revision notes

Track the best sum ending here for contiguity and take every positive for the subsequence, with a largest-element fallback.

- Time O(n).
- Auxiliary space O(1).

## 20. References and validation status

- Official specification and Java starter. [HackerRank — The Maximum Subarray](https://www.hackerrank.com/challenges/maxsubarray/problem)
- **VERIFIED**. The public statement and Java submission contract agree for the implemented behavior.
- **COMPILED**. JDK 17 compiled the code in Java 8 and Java 17 release modes.
- **TESTED**. 2 official sample fixture(s), 3 additional fixture(s), the dry run and 1 stress or numeric-width fixture(s) passed on each of Java 8, 17 and 21.
- **DIFFERENTIAL_TESTED**. 100 generated comparisons passed on each JVM with seed 1729. The reference used enumeration of every nonempty interval and index subset.
- HackerRank acceptance **UNVERIFIED**. No platform submission was made.
