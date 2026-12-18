# Problem 15: Sherlock and the Valid String

## 1. Problem overview

| Attribute | Details |
|---|---|
| Problem number | 15 |
| Platform | HackerRank |
| Problem title | Sherlock and the Valid String |
| Difficulty | Medium |
| Category | Strings |
| Primary pattern | Frequency classes |
| Secondary patterns | One-deletion case analysis |
| Data structures | 26 counts and extrema |
| Programming language | Java |
| Java compatibility | Java 17 target. Execution checked on Java 8, 17 and 21. |
| Optimal time complexity | O(n) |
| Auxiliary space complexity | O(1) |
| Problem URL | [Official HackerRank challenge](https://www.hackerrank.com/challenges/sherlock-and-valid-string/problem) |
| Verification status | Verified |

## 2. Problem statement

A string qualifies when all letters it contains have the same frequency, or when deleting one occurrence makes them equal. Return the uppercase decision.

## 3. Constraints

- 1 ≤ n ≤ 100,000.
- Only lowercase English letters a–z are allowed.

There are at most 26 positive frequencies to inspect. Only one frequency may change and its letter can disappear only if its count is one.

## 4. Input and output format

### Input format

Read one line containing s.

### Output format

Return `YES` or `NO`.

### Function signature


```java
public static String isValid(String s)
```

The first official example is shown below.

### Sample input


```text
aabbcd
```

### Sample output


```text
NO
```

### Sample explanation

In aabbcd, removing only one occurrence leaves frequencies from both groups. Two low-frequency letters prevent the one-deletion repair.

## 5. Interview explanation

I start with frequencies because deleting a single occurrence changes exactly one letter’s count. I could try every possible deletion and recount, but all occurrences of the same letter make the same change. From the nonzero counts I find the minimum and maximum and count how many letters attain them. If the values are equal, the string already qualifies. Otherwise either one singleton must disappear or one maximum must drop by one. In both cases, every unaffected letter must already be in the target group. That last check rules out hidden middle-frequency groups. With 26 letters the extra state is constant and the scan is linear. For example, counts two, two and three work by reducing the unique three. Counts one, two and three fail because an edit can fix only one of those entries.

## 6. Algorithmic intuition and pattern recognition

One edit gives a small number of ways to repair a frequency distribution. Use extrema and their multiplicities to enforce the unaffected majority.

## 7. Approach 1 — Brute-force solution

### Intuition

Try no deletion and each deletion index.

### Algorithm

1. Build the frequencies for the unchanged string.
2. For every skipped index, recount the remaining string.
3. Return YES on any uniform positive counts.

### Pseudocode


```text
for optional skipped index:
    count all letters except that index
    if positive counts equal: return YES
return NO
```

### Complexity

- Time O(n²).
- Auxiliary space O(1).

### Limitations

Repeats scans for equivalent deletions.

## 8. Approach 2 — Improved solution

Build counts once, then decrement each nonzero count temporarily and test the resulting histogram against equality. This takes O(n + σ²) time and O(σ) space. It is also linear for the given fixed alphabet.

## 9. Approach 3 — Optimal solution

### 9.1 Core insight

An unequal valid histogram can only lose a unique singleton or lower a unique maximum by one.

### 9.2 Algorithm

1. Count letters, ignoring zero entries when finding min and max.
2. Count distinct letters at each extreme.
3. Accept equal frequencies, or a legal repair with every other letter at the target frequency.

### 9.3 Data structure selection

An array tracks letter frequencies. Four scalar counters track the extremes and their multiplicities along with the distinct count.

### 9.4 Pseudocode


```text
compute min, max and how many letters attain each
if min == max: return YES
if countMin + countMax != distinct: return NO
if min == 1 and countMin == 1: return YES
if max == min+1 and countMax == 1: return YES
return NO
```

### 9.5 Algorithm visualization

The state transitions are shown in the dry-run table in section 12.

## 10. Optimal Java code solution

Replace the starter `Result` class with this class. Keep the supplied `Solution` driver. 


```java
class Result {
    public static String isValid(String s) {
        int[] counts = new int[26];
        for (int i = 0; i < s.length(); i++) {
            counts[s.charAt(i) - 'a']++;
        }
        int min = s.length();
        int max = 0;
        int distinct = 0;
        for (int count : counts) {
            if (count > 0) {
                distinct++;
                min = Math.min(min, count);
                max = Math.max(max, count);
            }
        }
        if (min == max) {
            return "YES";
        }
        int atMin = 0;
        int atMax = 0;
        for (int count : counts) {
            if (count == min) {
                atMin++;
            } else if (count == max) {
                atMax++;
            }
        }
        if (atMin + atMax == distinct
                && ((min == 1 && atMin == 1) || (max == min + 1 && atMax == 1))) {
            return "YES";
        }
        return "NO";
    }
}
```

## 11. Code walkthrough

The first histogram scan accumulates distinct count and the two extrema. The second counts their multiplicities. Summing group sizes detects a third frequency class.

## 12. Detailed dry run

### Input


```text
aabbccc
```

### Initial state

Start with 26 zero counts.

### Step-by-step execution

| Stage | Relevant state | Decision |
|---|---|---|
| Histogram | a=2, b=2, c=3 | Three letters present |
| Find extrema | min=2, max=3 | Already equal fails |
| Count classes | atMin=2, atMax=1 | All letters covered |
| Repair | Lower unique c count by one | YES |

### Final output


```text
YES
```

## 13. Proof of correctness

A deletion either removes a letter of frequency one or reduces a positive frequency by one. Every unaffected letter must have the same positive count. In the remove case, the deleted letter is a unique singleton and all other counts equal the maximum. In the reduce case, the original count is exactly one above the common remaining count, so that maximum is unique. Each tested condition enables precisely its indicated deletion. Equal counts need no edits.

## 14. Time and space complexity analysis

Let n be string length and σ the alphabet size.

### Time complexity

Counting takes Θ(n). Both histogram scans total O(σ), which is constant at σ = 26.

### Space complexity

The array has σ entries and the scalar counters add constant space.

### Approach comparison

| Approach | Time complexity | Auxiliary space | Advantages | Limitations |
|---|---|---|---|---|
| Baseline | O(n²) | O(1) | Exhausts allowed edits | Repeats scans for equivalent deletions. |
| Try each distinct letter | O(n + σ²) | O(σ) | Direct exhaustive reasoning over possible edits | Multiple histogram scans |
| Recommended | O(n) | O(1) | Explicit complete repair conditions | Assumes at most one edit |

## 15. Edge cases and boundary conditions

- A single distinct letter always qualifies.
- A unique singleton may disappear even when the other group is much larger.
- A third positive frequency class is impossible to repair in one deletion.

## 16. Test cases and expected results

A slash in the input or output column separates lines. Every listed case was executed locally through the HackerRank Java 8 starter driver. Additional examples were independently derived before execution.

| Test case | Input | Expected output | Purpose | Verification |
|---|---|---|---|---|
| TC01 | `aabbcd` | `NO` | Official sample 1 | TESTED |
| TC02 | `aabbccddeefghi` | `NO` | Official sample 2 | TESTED |
| TC03 | `abcdefghhgfedecba` | `YES` | Official sample 3 | TESTED |
| TC04 | `a` | `YES` | Singleton | TESTED |
| TC05 | `aabbbc` | `NO` | Three frequency classes | TESTED |
| TC06 | `aaaabbbbc` | `YES` | Drop the only singleton | TESTED |
| TC07 | `aabbccc` | `YES` | Lower unique maximum | TESTED |

## 17. Common mistakes and interview pitfalls

- Zeros represent absent letters and must be excluded from the minimum.
- A gap of one alone is insufficient if the maximum repeats.
- Checking extremes alone misses intermediate frequency classes.

## 18. Interview follow-up questions and answers

- Can you return the position to delete? Record the qualifying letter and find any occurrence of it.
- What if two deletions are allowed? For each candidate target frequency, drop or trim each letter and test total cost.
- How do you avoid the second scan? Maintain multiplicities of extrema as they are first computed over the histogram.

## 19. Key takeaways and revision notes

Only one histogram entry may change, and every other positive count must already agree. Time O(n), auxiliary space O(1).

## 20. References and validation status

- Specification **VERIFIED**. The canonical challenge page supplies the statement, constraints, samples, and Java 8 starter. [HackerRank challenge](https://www.hackerrank.com/challenges/sherlock-and-valid-string/problem).
- Java **COMPILED**. JDK 17 built the assembled starter with both `--release 8` and `--release 17`. The Java 8 build ran on JDK 8. The Java 17 build ran on JDK 17 and JDK 21.
- Official samples **TESTED**. 3 official sample input/output sets passed.
- Additional cases **TESTED**. 4 table cases and the dry run passed. 1 stress cases passed.
- Differential testing **DIFFERENTIAL_TESTED**. 100 generated stdin cases matched an independent reference using seed 1729. Reference method — Recounting after omitting each possible index or keeping all letters.
- HackerRank submission **UNVERIFIED**. No submission was made.
