# Problem 16: Common Child

## 1. Problem overview

| Attribute | Details |
|---|---|
| Problem number | 16 |
| Platform | HackerRank |
| Problem title | Common Child |
| Difficulty | Medium |
| Category | Dynamic programming |
| Primary pattern | Longest common subsequence |
| Secondary patterns | Rolling 2D recurrence |
| Data structures | One primitive DP row |
| Programming language | Java |
| Java compatibility | Java 17 target. Execution checked on Java 8, 17 and 21. |
| Optimal time complexity | O(nm) |
| Auxiliary space complexity | O(min(n,m)) |
| Problem URL | [Official HackerRank challenge](https://www.hackerrank.com/challenges/common-child/problem) |
| Verification status | Verified |

## 2. Problem statement

Find the largest length of a subsequence present in both strings. You may delete letters while keeping order, so retained letters need not be adjacent.

## 3. Constraints

- 1 ≤ n,m ≤ 5,000.
- The challenge specifies equal-length strings made from uppercase ASCII A–Z.

The full DP table would contain about 25 million ints at maximum size. Only one live row and one saved diagonal value are needed for the length.

## 4. Input and output format

### Input format

Read two lines containing the input strings.

### Output format

Return their longest common subsequence length as an int.

### Function signature


```java
public static int commonChild(String s1, String s2)
```

The first official example is shown below.

### Sample input


```text
HARRY
SALLY
```

### Sample output


```text
2
```

### Sample explanation

HARRY and SALLY share the subsequence AY, and their only shared letter types are A and Y. The result is 2.

## 5. Interview explanation

I model this as longest common subsequence, since both strings preserve order after deletions. Enumerating subsequences grows exponentially. Instead I ask for the best result for each pair of prefixes. If the last letters match, I can extend the diagonal result by one. Otherwise at least one of those last letters must be skipped, so I take the larger of the two cases. I only need the previous row, the current row’s left value and the previous diagonal. I therefore use one array and a saved diagonal before overwriting a cell. This gives quadratic time for equal lengths and linear auxiliary space. For the empty-prefix base case I keep column zero unchanged. At a mismatch the above cell still belongs to the previous row, while the left cell belongs to the current row.

## 6. Algorithmic intuition and pattern recognition

The input describes choices over two sequences with order preserved. Pair-prefix states capture the choices, and the dependency directions determine whether old rows can be discarded.

## 7. Approach 1 — Brute-force solution

### Intuition

Enumerate subsequences of the shorter string and test them against the longer.

### Algorithm

1. Enumerate subsets of shorter-string positions.
2. For each candidate, scan the other string in order to test subsequence membership.
3. Keep the longest matching candidate.

### Pseudocode


```text
for each subsequence child of the shorter string:
    if child is a subsequence of the longer string: update best
```

### Complexity

- Time O((n + m) × 2^min(n,m)).
- Auxiliary space O(min(n,m)).

### Limitations

Exponential number of candidates.

## 8. Approach 2 — Improved solution

Fill a table over pairs of prefixes with empty-prefix base cases. This gives O(nm) time and space. Saving the table is useful if the interview asks to recover the subsequence.

## 9. Approach 3 — Optimal solution

### 9.1 Core insight

Each recurrence needs only the cell above, left and diagonally above-left.

### 9.2 Algorithm

1. Use the shorter string on the column axis and initialize an empty-prefix row of zeroes.
2. For each row, set diagonal to zero.
3. Visit columns left to right, preserve the old cell, and update using the matching or skipping recurrence.
4. Return the last column after the final row.

### 9.3 Data structure selection

A primitive int array holds the updating row. diagonal holds the old value from the preceding column.

### 9.4 Pseudocode


```text
for a in row string:
    diagonal = 0
    for j from 1 through column length:
        above = dp[j]
        dp[j] = diagonal + 1 if a matches b[j-1], else max(above, dp[j-1])
        diagonal = above
return dp[last]
```

### 9.5 Algorithm visualization

The state transitions are shown in the dry-run table in section 12.

## 10. Optimal Java code solution

Replace the starter `Result` class with this class. Keep the supplied `Solution` driver. 


```java
class Result {
    public static int commonChild(String s1, String s2) {
        if (s1.length() < s2.length()) {
            String temporary = s1;
            s1 = s2;
            s2 = temporary;
        }
        int[] dp = new int[s2.length() + 1];
        for (int i = 0; i < s1.length(); i++) {
            int diagonal = 0;
            char rowLetter = s1.charAt(i);
            for (int j = 1; j < dp.length; j++) {
                int above = dp[j];
                if (rowLetter == s2.charAt(j - 1)) {
                    dp[j] = diagonal + 1;
                } else {
                    dp[j] = Math.max(above, dp[j - 1]);
                }
                diagonal = above;
            }
        }
        return dp[s2.length()];
    }
}
```

## 11. Code walkthrough

dp[0] remains zero for the empty prefix. Saving above before assignment preserves the previous-row diagonal for the next column. Using the shorter string for columns also handles unequal lengths locally.

## 12. Detailed dry run

### Input


```text
ABCD
ABDC
```

### Initial state

Column prefixes are empty, A, AB, ABD, ABDC. The row initially contains only zeroes.

### Step-by-step execution

| Row prefix | Updated DP row | Example transition |
|---|---|---|
| Empty | [0,0,0,0,0] | Base cases |
| A | [0,1,1,1,1] | A matches column A |
| AB | [0,1,2,2,2] | B extends diagonal 1 |
| ABC | [0,1,2,2,3] | C extends the old ABD cell |
| ABCD | [0,1,2,3,3] | D matches column 3; column 4 retains 3 |

### Final output


```text
3
```

## 13. Proof of correctness

The LCS length is zero when either prefix is empty. When the last letters agree, appending that letter to an optimal solution for the shorter prefixes attains diagonal + 1. No common subsequence can exceed that value because removing its final symbol leaves a common subsequence that fits both shorter prefixes. If the last letters differ, a match cannot use both last positions, so at least one is skipped and the maximum of the two smaller states suffices. Induction on prefix sizes gives the recurrence. During an update, the left cell is current, the old cell is above, and diagonal stores the old left cell. Thus the optimized code evaluates the same recurrence.

## 14. Time and space complexity analysis

Let n and m be the two lengths.

### Time complexity

The code evaluates exactly nm prefix states in constant time per state. This rolling-row method is chosen for clarity and the verified bounds. Bit-parallel LCS can improve throughput using word-level operations.

### Space complexity

Only min(n,m) + 1 DP entries and scalar state are allocated. No traceback table or subsequence is retained.

### Approach comparison

| Approach | Time complexity | Auxiliary space | Advantages | Limitations |
|---|---|---|---|---|
| Baseline | O((n + m) × 2^min(n,m)) | O(min(n,m)) | Simple specification check | Exponential number of candidates. |
| Full DP table | O(nm) | O(nm) | Supports simple traceback | Large table for length alone |
| Recommended | O(nm) | O(min(n,m)) | Avoids quadratic memory | Returns length only |

## 15. Edge cases and boundary conditions

- One-character strings give zero or one.
- Disjoint alphabets give zero.
- Identical strings give their full length.
- Repeated letters can shift several optimal alignments.

## 16. Test cases and expected results

A slash in the input or output column separates lines. Every listed case was executed locally through the HackerRank Java 8 starter driver. Additional examples were independently derived before execution.

| Test case | Input | Expected output | Purpose | Verification |
|---|---|---|---|---|
| TC01 | `HARRY / SALLY` | `2` | Official sample 1 | TESTED |
| TC02 | `AA / BB` | `0` | Official sample 2 | TESTED |
| TC03 | `SHINCHAN / NOHARAAA` | `3` | Official sample 3 | TESTED |
| TC04 | `ABCDEF / FBDAMN` | `2` | Official sample 4 | TESTED |
| TC05 | `A / A` | `1` | Minimum equal | TESTED |
| TC06 | `A / B` | `0` | Minimum different | TESTED |
| TC07 | `AABA / BAAA` | `3` | Repeated letters | TESTED |

## 17. Common mistakes and interview pitfalls

- A subsequence can skip characters anywhere.
- Read and save above before overwriting it.
- Reset diagonal to zero at the beginning of each row.

## 18. Interview follow-up questions and answers

- Can you recover the string? Keep the full table or use Hirschberg’s divide-and-conquer algorithm for linear working memory.
- Can equal repeated letters cause two positions to be reused? No. A matching recurrence advances both prefixes past their chosen positions.
- Can bit operations accelerate it? Yes. Character masks and packed row differences can evaluate blocks of positions per word.

## 19. Key takeaways and revision notes

Order-preserving matching of two strings suggests an LCS over prefixes. Time O(nm), auxiliary space O(min(n,m)).

## 20. References and validation status

- Specification **VERIFIED**. The canonical challenge page supplies the statement, constraints, samples, and Java 8 starter. [HackerRank challenge](https://www.hackerrank.com/challenges/common-child/problem).
- Java **COMPILED**. JDK 17 built the assembled starter with both `--release 8` and `--release 17`. The Java 8 build ran on JDK 8. The Java 17 build ran on JDK 17 and JDK 21.
- Official samples **TESTED**. 4 official sample input/output sets passed.
- Additional cases **TESTED**. 3 table cases and the dry run passed. 1 stress cases passed.
- Differential testing **DIFFERENTIAL_TESTED**. 100 generated stdin cases matched an independent reference using seed 1729. Reference method — Enumerating first-string subsequences and checking them against the second.
- HackerRank submission **UNVERIFIED**. No submission was made.
