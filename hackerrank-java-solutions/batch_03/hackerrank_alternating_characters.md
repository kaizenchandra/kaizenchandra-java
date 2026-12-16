# Problem 62: Alternating Characters

## 1. Problem overview

| Attribute | Details |
|---|---|
| Problem number | 62 |
| Platform | HackerRank |
| Problem title | Alternating Characters |
| Difficulty | Easy |
| Category | Strings |
| Primary pattern | Count equal adjacent pairs |
| Secondary patterns | Maximal runs |
| Data structures | Scalar deletion count |
| Programming language | Java |
| Java compatibility | Java 17 target. Executed locally on Java 8, 17, and 21. |
| Optimal time complexity | O(n) |
| Auxiliary space complexity | O(1) |
| Problem URL | [Official HackerRank challenge](https://www.hackerrank.com/challenges/alternating-characters/problem) |
| Verification status | Verified |

## 2. Problem statement

Delete as few characters as possible so that consecutive remaining characters alternate between A and B.

## 3. Constraints

- 1 ≤ q ≤ 10.
- 1 ≤ n ≤ 100,000 per string.
- Every character is A or B.

Every maximal equal-character run can contribute at most one survivor. Adjacent checks count all extra characters directly.

## 4. Input and output format

### Input format

Read q, then one string per line.

### Output format

Return the number of deletions for each string.

### Function signature

```java
public static int alternatingCharacters(String s)
```

### Sample input

The first official sample is shown below.

```text
5
AAAA
BBBBB
ABABABAB
BABABA
AAABBB
```

### Sample output

```text
3
4
0
0
4
```

### Sample explanation

AAAA and BBBBB need all but one character removed. Already alternating strings need none. AAABBB reduces to AB with four deletions.

## 5. Interview explanation

I think in terms of maximal runs of a single letter. In a valid alternating subsequence, I can keep at most one letter from each original run because there is no other letter between its occurrences to separate them. Keeping exactly one from every run is feasible, since neighboring runs alternate. So the number of deletions is the total length minus the number of runs. I don’t have to construct the runs explicitly. Every same-letter adjacent pair marks one extra character in its run, which I count with a single scan. That gives linear time and constant memory, including for one long repeated run. For instance, AAABBBAA keeps ABA and discards five letters, with each run contributing its length minus one.

## 6. Algorithmic intuition and pattern recognition

Run boundaries capture exactly where the pattern changes. Adjacent equality within each run is an easy way to count its excess length.

## 7. Approach 1 — Brute-force solution

### Intuition

Try deleting every subset of positions, keeping the longest valid remainder.

### Algorithm

1. Enumerate subsets.
2. Test adjacent letters in each remainder.
3. Return n minus the maximum feasible remainder length.

### Pseudocode

```text
for each subsequence: check strict alternation and keep its maximum length
```

### Complexity

- Time O(n 2ⁿ).
- Auxiliary space O(n).

### Limitations

Exponential candidate count.

## 8. Approach 2 — Improved solution

Run-length encoding also finds each contribution in linear time. Materializing the runs is unnecessary when only their total excess is needed.

## 9. Approach 3 — Optimal solution

### 9.1 Core insight

A run of length r contributes exactly r−1 deletions.

### 9.2 Algorithm

1. Start at index one.
2. Compare each character to the preceding one.
3. Increment the deletion count whenever they are equal.

### 9.3 Data structure selection

Use only the index and an integer count.

### 9.4 Pseudocode

```text
for i from 1 to n−1:
    if s[i] == s[i−1]: deletions++
```

### 9.5 Algorithm visualization

The problem-specific trace in section 12 shows the state transitions.

## 10. Optimal Java code solution

Replace the supplied Result class and keep the driver. Put any imports above the class. 

```java
class Result {
    public static int alternatingCharacters(String s) {
        int deletions = 0;
        for (int i = 1; i < s.length(); i++) {
            if (s.charAt(i) == s.charAt(i - 1)) {
                deletions++;
            }
        }
        return deletions;
    }
}
```

## 11. Code walkthrough

The method reads the original string and does not remove anything during scanning. Equality on the original run boundaries is all it needs.

## 12. Detailed dry run

### Input

```text
1
AAABBBAA
```

### Initial state

There are maximal runs AAA, BBB, AA.

### Step-by-step execution

| Run | Adjacent equalities | Total so far |
|---|---|---|
| AAA | 2 | 2 |
| BBB | 2 | 4 |
| AA | 1 | 5 |

### Final output

```text
5
```

## 13. Proof of correctness

Within an original run, any two selected characters of the run would be adjacent among its selected occurrences, with no different letter between them. An alternating result therefore retains at most one per run. Keeping one from every run is valid because adjacent runs have different letters. The algorithm counts the r−1 required deletions for each run by counting equal neighbors, proving minimality.

## 14. Time and space complexity analysis

n is the length of one string.

### Time complexity

There are exactly n−1 adjacent comparisons.

### Space complexity

Only scalar loop state is retained.

### Approach comparison

| Approach | Time | Auxiliary space | Advantages | Limitations |
|---|---|---|---|---|
| Baseline | O(n 2ⁿ) | O(n) | Direct correctness reference | Exponential candidate count. |
| Explicit run lengths | O(n) | O(n) | Stores run boundaries | Stores more than the count needs |
| Recommended | O(n) | O(1) | A run of length r contributes exactly r−1 deletions. | Uses the verified input contract |

## 15. Edge cases and boundary conditions

- Length one gives zero.
- All identical letters give n−1.
- Already alternating input gives zero.

## 16. Test cases and expected results

Slashes in test inputs and outputs separate lines. Additional expected results were independently derived and then compared through the Java driver.

| Test | Input | Expected output | Purpose | Verification |
|---|---|---|---|---|
| TC01 | `5 / AAAA / BBBBB / ABABABAB / BABABA / AAABBB` | `3 / 4 / 0 / 0 / 4` | Official sample 1 | TESTED |
| TC02 | `1 / A` | `0` | Singleton | TESTED |
| TC03 | `1 / AAABBBAA` | `5` | Two runs | TESTED |
| TC04 | `1 / ABBA` | `1` | One duplicate pair | TESTED |
| TC05 | `1 / BABA` | `0` | Alternating starting at B | TESTED |

## 17. Common mistakes and interview pitfalls

- Do not remove an entire run unless required by a changed problem.
- Count equalities, not changes.
- Start the comparison at index one.

## 18. Interview follow-up questions and answers

- Can you output the alternating string? Append the first character of each run.
- Does the same proof work for arbitrary alphabets if adjacent values must differ? Yes.
- What if a fixed target pattern ABAB is required to start with A? A leading B run would need separate handling.

## 19. Key takeaways and revision notes

Keep one per run and count every surplus occurrence. Time O(n), extra space O(1).

## 20. References and validation status

- Specification **VERIFIED**. The canonical challenge page supplies the problem statement, difficulty, constraints, examples, and Java starter. [Official HackerRank challenge](https://www.hackerrank.com/challenges/alternating-characters/problem).
- Compilation **COMPILED**. JDK 17 compiled Java 8 and Java 17 builds, which ran locally on Java 8, 17, and 21.
- Samples and additional cases **TESTED**. 1 official sample sets, 4 additional cases, the dry run, and 1 separate stress cases passed.
- Differential testing **DIFFERENTIAL_TESTED**. 100 generated comparisons passed with seed 1729. Reference method — Enumerate subsequences and find the greatest alternating length.
- HackerRank submission **UNVERIFIED**. No submission was made.
