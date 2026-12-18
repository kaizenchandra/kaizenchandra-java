# Problem 197: The Longest Common Subsequence

## 1. Problem overview

| Attribute | Details |
|---|---|
| Problem number | 197 |
| Platform | HackerRank |
| Problem title | The Longest Common Subsequence |
| Difficulty | Medium |
| Category | Dynamic programming |
| Primary pattern | Suffix LCS table and traceback |
| Secondary patterns | Optimal substructure, witness reconstruction |
| Data structures | Two primitive input arrays and a two-dimensional DP |
| Programming language | Java |
| Java compatibility | Java 17 target, tested on Java 8, 17 and 21 |
| Optimal time complexity | O(nm) |
| Auxiliary space complexity | O(nm) |
| Problem URL | [Official challenge](https://www.hackerrank.com/challenges/dynamic-programming-classics-the-longest-common-subsequence/problem) |
| Verification status | Verified |

## 2. Problem statement

Return one longest common subsequence of two integer sequences. A subsequence preserves order while allowing skipped elements. Any longest witness is acceptable.

## 3. Constraints

Each sequence has 1–100 values in 0–999. The statement guarantees at least one nonempty common subsequence.

## 4. Input and output format

### Input format

Read n and m, then n values of A and m of B on separate rows.

### Output format

Return the values of one longest common subsequence in order. The starter writes them on one line.

### Function signature

```java
public static List<Integer> longestCommonSubsequence(List<Integer> a, List<Integer> b)
```

### Sample input

Official sample.

```text
5 6
1 2 3 4 1
3 4 1 2 1 3
```

### Sample output

```text
1 2 3
```

### Sample explanation

For A=[1,2,3,4,1] and B=[3,4,1,2,1,3], [1,2,3] is common and has the maximum length three.

## 5. Interview explanation

I define each DP cell as the length of the best common subsequence of the suffixes starting at positions i and j. If their first numbers match, I can take that value and add the best length after advancing both positions. If they differ, any valid subsequence omits at least one of those two positions, so I take the better of the two skipped suffixes. I fill the table backward and then walk forward to reconstruct the actual values. When equal inputs match, I emit the value. On a mismatch I follow a neighboring cell with the same optimal score, choosing to advance the second sequence on ties. That keeps the output deterministic. At the verified size the full table is small and makes reconstruction transparent.

## 6. Algorithmic intuition and pattern recognition

Every state is determined by two remaining suffixes. The same subproblem appears after different patterns of skips, so store its optimum once.

## 7. Approach 1 — Brute-force solution

### Intuition

Enumerate all subsequences of the shorter input and test each against the other.

### Algorithm

1. Generate choices of indices in the shorter sequence.
2. Check each candidate's values in order against the other sequence.
3. Return one of the longest successes.

### Pseudocode

```text
for candidate from shorter input:
    if candidate is a subsequence of the other: retain if longer
```

### Complexity

Time O((n+m)·2^min(n,m)). Auxiliary space O(n+m).

### Limitations

The number of candidate subsequences grows exponentially despite simple membership tests.

## 8. Approach 2 — Improved solution

Compute LCS length with rolling DP rows.

Time O(nm). Auxiliary space O(min(n,m)). This finds length efficiently but discards the entries needed for direct traceback. A divide-and-conquer reconstruction can recover a witness using linear space when needed.

## 9. Approach 3 — Optimal solution

### 9.1 Core insight

Use a full suffix-length table so the same recurrence provides an explicit route to a longest witness.

### 9.2 Algorithm

1. Leave the empty-suffix row and column at zero.
2. Fill from the last indices toward zero, matching or skipping according to the recurrence.
3. Start traceback from indices zero and zero.
4. Emit matched numbers and on mismatches follow a suffix whose score maintains optimal length.

### 9.3 Data structure selection

best[i][j] stores the suffix optimum. A result list accumulates only values consumed by diagonal match steps.

### 9.4 Pseudocode

```text
if A[i]==B[j]: best[i][j]=1+best[i+1][j+1]
else best[i][j]=max(best[i+1][j],best[i][j+1])
walk from (0,0) emitting matches and following optimal skips
```

### 9.5 Algorithm visualization

Section 12 traces how traceback follows a tie and then emits the common values.

## 10. Optimal Java code solution

Replace the supplied `Result` class with the class below. Put its imports with the starter imports and retain the supplied driver.

```java
import java.util.*;

class Result {
    public static List<Integer> longestCommonSubsequence(List<Integer> a, List<Integer> b) {
        int[] left = a.stream().mapToInt(Integer::intValue).toArray();
        int[] right = b.stream().mapToInt(Integer::intValue).toArray();
        int[][] best = new int[left.length + 1][right.length + 1];
        for (int i = left.length - 1; i >= 0; i--) {
            for (int j = right.length - 1; j >= 0; j--) {
                if (left[i] == right[j]) {
                    best[i][j] = 1 + best[i + 1][j + 1];
                } else {
                    best[i][j] = Math.max(best[i + 1][j], best[i][j + 1]);
                }
            }
        }

        List<Integer> answer = new ArrayList<>(best[0][0]);
        int i = 0;
        int j = 0;
        while (i < left.length && j < right.length) {
            if (left[i] == right[j]) {
                answer.add(left[i]);
                i++;
                j++;
            } else if (best[i + 1][j] > best[i][j + 1]) {
                i++;
            } else {
                j++;
            }
        }
        return answer;
    }
}
```

## 11. Code walkthrough

- Primitive arrays guarantee constant-time random access to both sequences.
- The last row and column are correct base cases with no remaining common elements.
- Traceback advances j on ties, reproducing the official sample witness.

## 12. Detailed dry run

### Input

```text
4 4
1 3 2 3
3 1 2 3
```

### Initial state

The suffix table gives best[0][0]=3, best[1][0]=3 and best[0][1]=3.

### Step-by-step execution

| Step | Current element/state | Operation | Updated state | Result |
|---:|---|---|---|---|
| 1 | A[0]=1, B[0]=3 | Mismatch with tied skips | Advance B to index 1 | — |
| 2 | A[0]=1, B[1]=1 | Emit 1 and advance both | Move to (1,2) | 1 |
| 3 | A[1]=3, B[2]=2 | Skipping A preserves optimum 2 | Move to (2,2) | 1 |
| 4 | A[2]=2, B[2]=2 | Emit 2 | Move to (3,3) | 1 2 |
| 5 | Last matching 3 | Emit and finish | Both sequences exhausted | 1 2 3 |

### Final output

```text
1 2 3
```

## 13. Proof of correctness

An empty suffix has LCS length zero. If the leading values differ, at least one cannot appear as the first matched pair using those two positions, so an optimal witness lies in one skipped suffix. If they match, an optimal witness can start with that value: if a longest witness already starts with it, use the earliest positions in both; if it starts differently and skips both leading positions, prepending the common value would improve it. Thus matching both leaves an optimal remaining suffix. Backward iteration computes the recurrence exactly. During traceback, skips preserve the remaining score and matches reduce it by one while appending a common value. The resulting witness therefore has the optimal length.

## 14. Time and space complexity analysis

### Time complexity

The table has nm inner states, each constant-time, and traceback is O(n+m). Total O(nm).

### Space complexity

The table uses O(nm) auxiliary entries; primitive input copies use O(n+m). The output length is at most min(n,m).

### Approach comparison

| Approach | Time | Auxiliary space | Trade-off |
|---|---|---|---|
| Baseline | O((n+m)·2^min(n,m)) | O(n+m) | Independent optimal-length oracle |
| Rolling length-only DP | O(nm) | O(min(n,m)) | Uses less memory for length queries |
| Recommended | O(nm) | O(nm) | Keeps enough state to reconstruct a longest witness |

## 15. Edge cases and boundary conditions

- A single shared value produces a one-element result.
- Duplicates may be important and must retain sequence order.
- Several optimal witnesses can satisfy the same input.

## 16. Test cases and expected results

The fixtures below ran locally on all three Java runtimes. Input and output cells preserve line order.

| Test case | Input | Expected output | Purpose | Verification |
|---|---|---|---|---|
| TC01 | 5 6<br>1 2 3 4 1<br>3 4 1 2 1 3 | 1 2 3 | Official sample | TESTED |
| TC02 | 1 1<br>0<br>0 | 0 | One matching zero | TESTED |
| TC03 | 4 3<br>2 2 2 2<br>2 2 2 | 2 2 2 | Repeated values | TESTED |
| TC04 | 3 3<br>1 8 4<br>2 8 3 | 8 | One shared interior element | TESTED |
| TC05 | 4 4<br>1 3 2 3<br>3 1 2 3 | 1 2 3 | Detailed dry run | TESTED |
| TC06 | Maximum equal sequences and complete traceback (generated) | 7 7 7 7 7 7 7 7 7 7 7 7 … (199 characters) | Maximum equal sequences and complete traceback | TESTED |

## 17. Common mistakes and interview pitfalls

- Taking a set intersection ignores order and repeat counts.
- Always skipping the same side on mismatches can reduce the optimum.
- Returning only the computed length omits the requested witness.

## 18. Interview follow-up questions and answers

- **When is Hirschberg's algorithm worth using?** For much larger sequences, it reconstructs a longest witness in linear auxiliary space using divide and conquer.
- **How would you return any shortest common supersequence?** Merge the unmatched portions around an LCS witness and include each matched value once.
- **Can the tie choice affect correctness?** Only the selected witness changes when both moves preserve the same optimum.

## 19. Key takeaways and revision notes

Fill the LCS table for both suffix indices, then reconstruct a witness by following match steps and optimum-preserving skips.

- Time O(nm).
- Auxiliary space O(nm).

## 20. References and validation status

- Official specification and Java starter. [HackerRank — The Longest Common Subsequence](https://www.hackerrank.com/challenges/dynamic-programming-classics-the-longest-common-subsequence/problem)
- **VERIFIED**. The public statement and Java submission contract agree for the implemented behavior.
- **COMPILED**. JDK 17 compiled the code in Java 8 and Java 17 release modes.
- **TESTED**. 1 official sample or worked-example fixture(s), 3 additional fixture(s), the dry run and 1 stress or numeric-width fixture(s) passed on each of Java 8, 17 and 21.
- **DIFFERENTIAL_TESTED**. 100 generated comparisons passed on each JVM with seed 1729. The reference used exhaustive subsequence optimal lengths plus validation that the returned witness is a subsequence of both inputs.
- HackerRank acceptance **UNVERIFIED**. No platform submission was made.
