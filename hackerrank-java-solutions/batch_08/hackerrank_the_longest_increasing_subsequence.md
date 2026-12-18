# Problem 196: The Longest Increasing Subsequence

## 1. Problem overview

| Attribute | Details |
|---|---|
| Problem number | 196 |
| Platform | HackerRank |
| Problem title | The Longest Increasing Subsequence |
| Difficulty | Advanced |
| Category | Dynamic programming |
| Primary pattern | Minimum tails with lower bound |
| Secondary patterns | Binary search, subsequence dominance |
| Data structures | Primitive tail array by length |
| Programming language | Java |
| Java compatibility | Java 17 target, tested on Java 8, 17 and 21 |
| Optimal time complexity | O(n log(L+1)) |
| Auxiliary space complexity | O(min(n,U)) |
| Problem URL | [Official challenge](https://www.hackerrank.com/challenges/longest-increasing-subsequent/problem) |
| Verification status | Verified |

## 2. Problem statement

Find the length of the longest strictly increasing subsequence. Chosen values must retain input order, but need not occupy consecutive positions.

## 3. Constraints

There are 1–1,000,000 integers, each from 1 through 100,000. Strictness means duplicates cannot extend a subsequence, and no subsequence can have more distinct positions than the size U of the value domain.

## 4. Input and output format

### Input format

Read n followed by n values, one per line in the starter contract.

### Output format

Return the length of the longest strictly increasing subsequence.

### Function signature

```java
public static int longestIncreasingSubsequence(List<Integer> arr)
```

### Sample input

Official sample.

```text
5
2
7
4
3
8
```

### Sample output

```text
3
```

### Sample explanation

For [2,7,4,3,8], one longest subsequence is [2,3,8], with length 3.

## 5. Interview explanation

I keep the smallest tail value I have seen for each attainable subsequence length. A smaller tail dominates a larger tail for future extensions, because anything bigger than the old tail can also follow the smaller one. For each new element I binary-search the first stored tail greater than or equal to it. The preceding tail, if any, is strictly smaller, so the element can end a subsequence one position longer than that preceding state. I replace the located tail, or append the element when all tails are smaller. Using greater than or equal rather than strictly greater ensures duplicates do not grow the answer. The active number of tails is the LIS length; the tails themselves need not describe one input-order subsequence.

## 6. Algorithmic intuition and pattern recognition

Subsequences of the same length need not all be remembered. The one with the least ending value leaves the most room for future growth.

## 7. Approach 1 — Brute-force solution

### Intuition

Enumerate subsequences and test whether each is increasing.

### Algorithm

1. Choose every subset of positions.
2. Read the selected values in index order.
3. Keep the longest one whose values strictly increase.

### Pseudocode

```text
for subsequence:
    if strictly increasing: maximize length
```

### Complexity

Time O(n·2ⁿ). Auxiliary space O(n).

### Limitations

The number of selections grows exponentially.

## 8. Approach 2 — Improved solution

Compute the longest increasing subsequence ending at each index by examining every prior smaller value.

Time O(n²). Auxiliary space O(n). The ending-index recurrence is easy to derive and can track parents, but quadratic scans are too expensive at a million entries.

## 9. Approach 3 — Optimal solution

### 9.1 Core insight

Keep only the minimum tail for each length and use lower bound to find the longest prefix that the new value can extend.

### 9.2 Algorithm

1. Allocate a tail array and start with zero active slots.
2. For each value, binary-search the first active tail at least as large.
3. Replace that slot or append a new slot.
4. Return the final number of active slots.

### 9.3 Data structure selection

tail[i] is the minimum ending value of a subsequence of length i+1. The active tails are strictly increasing and allow binary search.

### 9.4 Pseudocode

```text
for value in input order:
    i = first active index with tail[i] >= value, or active length
    tail[i] = value
    if i == active length: active length++
return active length
```

### 9.5 Algorithm visualization

Section 12 traces a duplicate that replaces an equal tail rather than adding a slot.

## 10. Optimal Java code solution

Replace the supplied `Result` class with the class below. Put its imports with the starter imports and retain the supplied driver.

```java
import java.util.*;

class Result {
    public static int longestIncreasingSubsequence(List<Integer> arr) {
        int[] tail = new int[Math.min(arr.size(), 100_000)];
        int length = 0;
        for (int value : arr) {
            int low = 0;
            int high = length;
            while (low < high) {
                int mid = low + (high - low) / 2;
                if (tail[mid] < value) {
                    low = mid + 1;
                } else {
                    high = mid;
                }
            }
            tail[low] = value;
            if (low == length) {
                length++;
            }
        }
        return length;
    }
}
```

## 11. Code walkthrough

- The search uses a half-open interval over active slots.
- A duplicate lands at the existing equal element, not after it.
- The allocated limit is safe because strict subsequences cannot repeat a value.

## 12. Detailed dry run

### Input

```text
7
5
1
4
2
2
3
6
```

### Initial state

No tails are active.

### Step-by-step execution

| Step | Current element/state | Operation | Updated state | Result |
|---:|---|---|---|---|
| 1 | 5 then 1 | Append 5 then replace the first tail by 1 | [1] | 1 |
| 2 | 4 | Append because 4 exceeds all active tails | [1,4] | 2 |
| 3 | 2 then 2 | Replace index 1 first with smaller 2, then with equal 2 | [1,2] | 2 |
| 4 | 3 then 6 | Append each beyond the active range | [1,2,3,6] | 4 |

### Final output

```text
4
```

## 13. Proof of correctness

Assume each active tail is the minimum attainable ending value for its length in the processed prefix. These minima strictly increase with length: a witness of a longer subsequence contains a shorter prefix with a strictly smaller ending value. For a new value v, let i be the first tail at least v, or the active length if absent. If i>0, the tail for length i is less than v, so v can end length i+1. It cannot end anything longer because a preceding subsequence of length i+1 would need a tail below v. For shorter lengths, existing tails are already smaller than v. Replacing or appending exactly slot i therefore preserves all minima and the greatest attainable length.

## 14. Time and space complexity analysis

### Time complexity

For n inputs and final LIS length L, each search costs at most O(log(L+1)). Including array initialization gives O(n log(L+1)).

### Space complexity

The implementation allocates min(n,U) primitive slots where U=100,000. Only L entries become active. Input storage is separate.

### Approach comparison

| Approach | Time | Auxiliary space | Trade-off |
|---|---|---|---|
| Baseline | O(n·2ⁿ) | O(n) | Direct oracle for tiny arrays |
| Ending-index DP | O(n²) | O(n) | Useful for explaining the underlying optimal substructure |
| Recommended | O(n log(L+1)) | O(min(n,U)) | Finds the exact length without tracking every endpoint |

## 15. Edge cases and boundary conditions

- All equal input yields one, not n.
- A descending sequence continually replaces the first tail.
- An increasing sequence extends on every element.

## 16. Test cases and expected results

The fixtures below ran locally on all three Java runtimes. Input and output cells preserve line order.

| Test case | Input | Expected output | Purpose | Verification |
|---|---|---|---|---|
| TC01 | 5<br>2<br>7<br>4<br>3<br>8 | 3 | Official sample | TESTED |
| TC02 | 6<br>2<br>4<br>3<br>7<br>4<br>5 | 4 | Official sample | TESTED |
| TC03 | 1<br>100000 | 1 | Single element | TESTED |
| TC04 | 4<br>8<br>8<br>8<br>8 | 1 | Only duplicates | TESTED |
| TC05 | 4<br>4<br>3<br>2<br>1 | 1 | Strictly descending | TESTED |
| TC06 | 7<br>5<br>1<br>4<br>2<br>2<br>3<br>6 | 4 | Detailed dry run | TESTED |
| TC07 | Million values repeating the full domain (generated) | 100000 | Million values repeating the full domain | TESTED |

## 17. Common mistakes and interview pitfalls

- Searching for the first tail strictly greater than the value allows duplicates to extend a strict subsequence.
- Returning the last tail value instead of the number of active slots gives the wrong quantity.
- Sorting the input first loses the subsequence order constraint.

## 18. Interview follow-up questions and answers

- **How could you recover the actual subsequence?** Store the index realizing each tail and predecessor links from input indices, then backtrack from the longest tail.
- **What changes for a nondecreasing subsequence?** Search for the first tail strictly greater than the value.
- **Could the bounded domain support a Fenwick tree?** Yes, query the maximum length at strictly smaller values and update the current rank.

## 19. Key takeaways and revision notes

Maintain one minimum tail per achievable length. Lower bound distinguishes replacement from strict extension.

- Time O(n log(L+1)).
- Auxiliary space O(min(n,U)).

## 20. References and validation status

- Official specification and Java starter. [HackerRank — The Longest Increasing Subsequence](https://www.hackerrank.com/challenges/longest-increasing-subsequent/problem)
- **VERIFIED**. The public statement and Java submission contract agree for the implemented behavior.
- **COMPILED**. JDK 17 compiled the code in Java 8 and Java 17 release modes.
- **TESTED**. 2 official sample or worked-example fixture(s), 3 additional fixture(s), the dry run and 1 stress or numeric-width fixture(s) passed on each of Java 8, 17 and 21.
- **DIFFERENTIAL_TESTED**. 100 generated comparisons passed on each JVM with seed 1729. The reference used enumerating increasing subsequences on short generated inputs.
- HackerRank acceptance **UNVERIFIED**. No platform submission was made.
