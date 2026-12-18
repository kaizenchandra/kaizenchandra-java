# Problem 89: Strong Password

## 1. Problem overview

| Attribute | Details |
|---|---|
| Problem number | 89 |
| Platform | HackerRank |
| Problem title | Strong Password |
| Difficulty | Easy |
| Category | Strings |
| Primary pattern | Category coverage and length lower bound |
| Secondary patterns | Greedy construction |
| Data structures | Four counters encoded in one int mask |
| Programming language | Java |
| Java compatibility | Java 17 target. Executed locally on Java 8, 17, and 21. |
| Optimal time complexity | O(n) |
| Auxiliary space complexity | O(1) |
| Problem URL | [Official HackerRank challenge](https://www.hackerrank.com/challenges/strong-password/problem) |
| Verification status | Verified |

## 2. Problem statement

Under the challenge’s rules, a valid password has length at least six and includes a lowercase letter, uppercase letter, digit, and listed special character. Find the smallest number of added characters needed.

## 3. Constraints

- 1 ≤ n ≤ 100.
- The declared character categories are ASCII lowercase, uppercase, decimal digits, and !@#$%^&*()-+.

A character added to fill a category can also fill one position toward the length threshold. Take the larger of the two deficits.

## 4. Input and output format

### Input format

Read n, then the password on the next line.

### Output format

Return the minimum additional character count.

### Function signature

```java
public static int minimumNumber(int n, String password)
```

### Sample input

The first official sample is shown below.

```text
3
Ab1
```

### Sample output

```text
3
```

### Sample explanation

Ab1 needs a special character and three more positions to reach length six. Adding three characters suffices.

## 5. Interview explanation

I check which of the four categories the input already contains. The number of missing categories is one lower bound because a single addition can fill at most one category. Six minus the current length, clamped at zero if needed, is a second lower bound. They are not independent costs. I can add one representative for each absent category, and those same additions increase the length. If I still need more positions, I can fill them with any allowed character. So the larger of the two deficits is both necessary and achievable. I use ASCII checks and the exact special character list stated by the challenge. When all categories are present and the input has six or more characters, both lower bounds allow zero additions.

## 6. Algorithmic intuition and pattern recognition

When one edit can simultaneously satisfy two requirements, summing separate lower bounds can overcount. Show a construction that achieves the stronger bound.

## 7. Approach 1 — Brute-force solution

### Intuition

Try all addition strings in increasing length.

### Algorithm

1. Generate all allowed candidate additions of length r.
2. Test the concatenated password against every rule.
3. Stop at the first feasible r.

### Pseudocode

```text
for r from 0 upward:
    for candidate of length r: if valid after append, return r
```

### Complexity

- Time O(A⁶(n+6)) upper bound.
- Auxiliary space O(n+6).

### Limitations

The rules can be satisfied directly without exploring candidate combinations.

## 8. Approach 2 — Improved solution

Four independent scans or Boolean flags also work. A single pass over the string collects all category information.

## 9. Approach 3 — Optimal solution

### 9.1 Core insight

Every missing category can occupy one of the positions also needed to meet the length.

### 9.2 Algorithm

1. Scan the password to set category flags.
2. Count missing flags.
3. Calculate the length deficit.
4. Return the larger deficit.

### 9.3 Data structure selection

Use four bits and the exact ASCII special-character string.

### 9.4 Pseudocode

```text
for c: set its category bit if valid
missing=4-bitCount(mask)
return max(missing,6-n)
```

### 9.5 Algorithm visualization

The problem-specific trace in section 12 shows the state transitions.

## 10. Optimal Java code solution

Replace the supplied Result class and keep the driver. Put any imports above the class. 

```java
class Result {
    public static int minimumNumber(int n, String password) {
        int classes = 0;
        String special = "!@#$%^&*()-+";
        for (int i = 0; i < password.length(); i++) {
            char ch = password.charAt(i);
            if (ch >= 'a' && ch <= 'z') {
                classes |= 1;
            } else if (ch >= 'A' && ch <= 'Z') {
                classes |= 2;
            } else if (ch >= '0' && ch <= '9') {
                classes |= 4;
            } else if (special.indexOf(ch) >= 0) {
                classes |= 8;
            }
        }
        return Math.max(4 - Integer.bitCount(classes), 6 - n);
    }
}
```

## 11. Code walkthrough

The explicit special check only sets the fourth bit for a character from the specified set. The missing count is nonnegative, so a long-enough password needs no explicit separate clamp.

## 12. Detailed dry run

### Input

```text
5
2bbbb
```

### Initial state

Initially no categories are marked in the scan.

### Step-by-step execution

| Input slice | Category flags | Consequence |
|---|---|---|
| 2 | digit | one category present |
| bbbb | digit and lowercase | two categories missing |
| Final | uppercase and special missing | max(2,6−5)=2 |

### Final output

```text
2
```

## 13. Proof of correctness

Any acceptable result must include one addition for each missing category because the categories are disjoint. It must also increase the length to at least six. Thus the maximum deficit is a lower bound. Add one appropriate character for each missing category, then append arbitrary allowed characters until the length requirement holds. This uses exactly that lower bound and proves minimality.

## 14. Time and space complexity analysis

n is password length and A is the fixed allowed alphabet size used by the baseline.

### Time complexity

Character classification checks fixed ASCII ranges and a constant-size special set. Total scan time is Θ(n).

### Space complexity

The mask and constant special string do not grow with n.

### Approach comparison

| Approach | Time | Auxiliary space | Advantages | Limitations |
|---|---|---|---|---|
| Baseline | O(A⁶(n+6)) upper bound | O(n+6) | Direct correctness reference | The rules can be satisfied directly without exploring candidate combinations. |
| Four category scans | O(n) | O(1) | Checks each category independently | Scans the password repeatedly |
| Recommended | O(n) | O(1) | Every missing category can occupy one of the positions also needed to meet the length. | Uses the verified input contract |

## 15. Edge cases and boundary conditions

- A valid password already needs zero.
- Missing categories can dominate when length is sufficient.
- Length can dominate when categories are present.
- The hyphen and plus sign are recognized specials.

## 16. Test cases and expected results

Slashes in test inputs and outputs separate lines. Additional expected results were independently derived and then compared through the Java driver.

| Test | Input | Expected output | Purpose | Verification |
|---|---|---|---|---|
| TC01 | `3 / Ab1` | `3` | Official sample 1 | TESTED |
| TC02 | `11 / #HackerRank` | `1` | Official sample 2 | TESTED |
| TC03 | `6 / Ab1+xy` | `0` | Already valid | TESTED |
| TC04 | `6 / abcdef` | `3` | Long but three categories missing | TESTED |
| TC05 | `4 / Ab1-` | `2` | All categories present but short | TESTED |
| TC06 | `5 / 2bbbb` | `2` | Categories dominate | TESTED |

## 17. Common mistakes and interview pitfalls

- Do not add both deficits.
- Keep lowercase and uppercase distinct.
- Only the stated special characters satisfy the fourth category.

## 18. Interview follow-up questions and answers

- Can you construct a shortest extension? Append one representative per missing category, then arbitrary characters until length six.
- Why is counting categories sufficient? They are disjoint and the task permits any additions.
- How would limits on allowed append characters change it? Check that each missing category has an available representative.

## 19. Key takeaways and revision notes

Take the maximum of category and length deficits because additions serve both. Time O(n), extra space O(1).

## 20. References and validation status

- Specification **VERIFIED**. The canonical challenge page supplies the problem statement, difficulty, constraints, examples, and Java starter. [Official HackerRank challenge](https://www.hackerrank.com/challenges/strong-password/problem).
- Compilation **COMPILED**. JDK 17 compiled Java 8 and Java 17 builds, which ran locally on Java 8, 17, and 21.
- Samples and additional cases **TESTED**. 2 official sample sets, 4 additional cases, the dry run, and 0 separate stress cases passed.
- Differential testing **DIFFERENTIAL_TESTED**. 100 generated comparisons passed with seed 1729. Reference method — Enumerate short extensions drawn from the allowed categories.
- HackerRank submission **UNVERIFIED**. No submission was made.
