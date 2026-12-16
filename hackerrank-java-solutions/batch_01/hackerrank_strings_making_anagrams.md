# Problem 14: Strings: Making Anagrams

## 1. Problem overview

| Attribute | Details |
|---|---|
| Problem number | 14 |
| Platform | HackerRank |
| Problem title | Strings: Making Anagrams |
| Difficulty | Easy |
| Category | Strings |
| Primary pattern | Frequency difference |
| Secondary patterns | Multiset intersection |
| Data structures | 26-element signed count array |
| Programming language | Java |
| Java compatibility | Java 17 target. Execution checked on Java 8, 17 and 21. |
| Optimal time complexity | O(n + m) |
| Auxiliary space complexity | O(1) |
| Problem URL | [Official HackerRank challenge](https://www.hackerrank.com/challenges/ctci-making-anagrams/problem) |
| Verification status | Verified |

## 2. Problem statement

Delete characters from either string so that the survivors are anagrams. Return the minimum total deletions. The surviving strings can be empty if there are no shared letters.

## 3. Constraints

- 1 ≤ n,m ≤ 10,000.
- Only lowercase ASCII letters a–z occur.

An array of 26 counts is sufficient. The answer is bounded by n + m ≤ 20,000.

## 4. Input and output format

### Input format

Read two lines, one string per line.

### Output format

Return the minimum deletions as int.

### Function signature


```java
public static int makeAnagram(String a, String b)
```

The first official example is shown below.

### Sample input


```text
cde
abc
```

### Sample output


```text
4
```

### Sample explanation

From cde and abc, keep c in both and delete d, e, a and b.

## 5. Interview explanation

The order of the remaining characters is irrelevant because they only need to be anagrams. For each letter I can retain as many copies in both strings as the lower of the two counts. Every excess copy must be deleted. I could match occurrences by scanning one string for each letter of the other, but counting gives the same result without repeated searches. I add each first-string letter to a balance array and subtract each second-string letter. Summing absolute balances yields the deletion count. Each letter is independent, so this also proves minimality. The runtime is linear and the 26 entries are constant space. For a letter present four times in one string and twice in the other, keeping two on each side is feasible and forces exactly two deletions.

## 6. Algorithmic intuition and pattern recognition

For multiset equality after deletions, align each frequency separately and pay its absolute imbalance. This is the L1 distance between the two count vectors.

## 7. Approach 1 — Brute-force solution

### Intuition

Explicitly match occurrences of the same letter.

### Algorithm

1. For each letter in the first string look for an unused equal letter in the second.
2. Mark both as matched when possible.
3. Count unmatched letters in both strings.

### Pseudocode


```text
matched = 0
for letter in a: find and mark an unused matching letter in b
return n + m - 2*matched
```

### Complexity

- Time O(nm).
- Auxiliary space O(m).

### Limitations

Searches repeatedly.

## 8. Approach 2 — Improved solution

Sort character copies, advance two pointers, and match equal letters. Unmatched characters contribute deletions. This takes O(n log n + m log m) time at comparison-sort rates and O(n + m) storage for the copies.

## 9. Approach 3 — Optimal solution

### 9.1 Core insight

The minimum deletions for one letter equal the absolute difference of its counts.

### 9.2 Algorithm

1. Initialize 26 zero balances.
2. Increment for letters in a and decrement for letters in b.
3. Sum the absolute balances.

### 9.3 Data structure selection

A primitive array represents the difference of two histograms using one slot per letter.

### 9.4 Pseudocode


```text
for c in first: balance[c]++
for c in second: balance[c]--
return sum of abs(balance[c])
```

### 9.5 Algorithm visualization

The state transitions are shown in the dry-run table in section 12.

## 10. Optimal Java code solution

Replace the starter `Result` class with this class. Keep the supplied `Solution` driver. 


```java
class Result {
    public static int makeAnagram(String a, String b) {
        int[] balance = new int[26];
        for (int i = 0; i < a.length(); i++) {
            balance[a.charAt(i) - 'a']++;
        }
        for (int i = 0; i < b.length(); i++) {
            balance[b.charAt(i) - 'a']--;
        }
        int deletions = 0;
        for (int difference : balance) {
            deletions += Math.abs(difference);
        }
        return deletions;
    }
}
```

## 11. Code walkthrough

Direct charAt loops avoid copying both strings. The final pass is over the fixed alphabet, and the maximum possible difference is far from int overflow.

## 12. Detailed dry run

### Input


```text
aaabbc
abbddd
```

### Initial state

All letter balances start at zero.

### Step-by-step execution

| Stage | Balances for a,b,c,d | Contribution |
|---|---|---|
| Read aaabbc | 3, 2, 1, 0 | — |
| Read a and bb | 2, 0, 1, 0 | — |
| Read ddd | 2, 0, 1, −3 | — |
| Sum absolute differences | 2, 0, 1, −3 | 2 + 0 + 1 + 3 = 6 |

### Final output


```text
6
```

## 13. Proof of correctness

For any letter, both survivors must end with an equal count no larger than the lower original count. Keeping that lower count in each string is achievable and minimizes deletions for that letter. Choices for different letters do not interact. The balance records the signed difference, so its magnitude is exactly the cost of preserving the maximum match for each letter.

## 14. Time and space complexity analysis

Let n and m be the input lengths.

### Time complexity

The two scans take Θ(n + m). Summing 26 differences adds constant work and reading all characters is necessary in the worst case.

### Space complexity

The balance has 26 ints plus constant loop state. Neither string is copied.

### Approach comparison

| Approach | Time complexity | Auxiliary space | Advantages | Limitations |
|---|---|---|---|---|
| Baseline | O(nm) | O(m) | Shows which occurrences pair | Searches repeatedly. |
| Sort and merge | O(n log n + m log m) | O(n + m) | Works without an alphabet bound | Requires sorted copies |
| Recommended | O(n + m) | O(1) | Single fixed-size histogram | Direct indexing assumes a–z |

## 15. Edge cases and boundary conditions

- Equal multisets yield zero even in reverse order.
- Disjoint alphabets require deleting every letter.
- Highly repeated letters contribute by multiplicity.

## 16. Test cases and expected results

A slash in the input or output column separates lines. Every listed case was executed locally through the HackerRank Java 8 starter driver. Additional examples were independently derived before execution.

| Test case | Input | Expected output | Purpose | Verification |
|---|---|---|---|---|
| TC01 | `cde / abc` | `4` | Official sample 1 | TESTED |
| TC02 | `a / a` | `0` | Minimum equal | TESTED |
| TC03 | `a / b` | `2` | Minimum disjoint | TESTED |
| TC04 | `aab / aba` | `0` | Reordered anagrams | TESTED |
| TC05 | `aaa / a` | `2` | Multiplicity on one side | TESTED |

## 17. Common mistakes and interview pitfalls

- Subtracting only the string lengths misses imbalances among letters.
- Summing signed counts cancels unrelated letters.
- Ordering constraints would require a different problem model.

## 18. Interview follow-up questions and answers

- Can you output which letters to delete? Use each balance’s sign and magnitude to identify the source and number.
- What if order must match? The cost becomes n + m − 2 × LCS length.
- Can input chunks be processed in parallel? Yes. Sum their signed frequency arrays before taking absolute values.

## 19. Key takeaways and revision notes

Take absolute differences per letter before summing. Time O(n + m), auxiliary space O(1).

## 20. References and validation status

- Specification **VERIFIED**. The canonical challenge page supplies the statement, constraints, samples, and Java 8 starter. [HackerRank challenge](https://www.hackerrank.com/challenges/ctci-making-anagrams/problem).
- Java **COMPILED**. JDK 17 built the assembled starter with both `--release 8` and `--release 17`. The Java 8 build ran on JDK 8. The Java 17 build ran on JDK 17 and JDK 21.
- Official samples **TESTED**. 1 official sample input/output sets passed.
- Additional cases **TESTED**. 4 table cases and the dry run passed. 1 stress cases passed.
- Differential testing **DIFFERENTIAL_TESTED**. 100 generated stdin cases matched an independent reference using seed 1729. Reference method — Explicit deletion of matched occurrences from a mutable list.
- HackerRank submission **UNVERIFIED**. No submission was made.
