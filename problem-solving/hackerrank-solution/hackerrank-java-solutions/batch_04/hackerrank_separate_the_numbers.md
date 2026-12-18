# Problem 86: Separate the Numbers

## 1. Problem overview

| Attribute | Details |
|---|---|
| Problem number | 86 |
| Platform | HackerRank |
| Problem title | Separate the Numbers |
| Difficulty | Easy |
| Category | Strings |
| Primary pattern | First-prefix enumeration |
| Secondary patterns | Deterministic decimal parsing |
| Data structures | Scalar state and one token string |
| Programming language | Java |
| Java compatibility | Java 17 target. Executed locally on Java 8, 17, and 21. |
| Optimal time complexity | O(n²) |
| Auxiliary space complexity | O(n) |
| Problem URL | [Official HackerRank challenge](https://www.hackerrank.com/challenges/separate-the-numbers/problem) |
| Verification status | Verified |

## 2. Problem statement

Determine whether a digit string is a concatenation of at least two consecutive positive integers in increasing order, without leading zeros. Print the smallest possible starting value when one exists.

## 3. Constraints

- 1 ≤ q ≤ 10.
- 1 ≤ n ≤ 32.
- The input uses digits 0..9.
- The sequence contains at least two positive numbers.

Only the first number’s width is unknown. Its width is at most 16, which makes Java long sufficient for the starting candidate and every tested successor.

## 4. Input and output format

### Input format

Read q, then one numeric string per case.

### Output format

Print YES followed by the first number, or NO, for each case.

### Function signature

```java
public static void separateNumbers(String s)
```

### Sample input

The first official sample is shown below.

```text
7
1234
91011
99100
101103
010203
13
1
```

### Sample output

```text
YES 1
YES 9
YES 99
NO
NO
NO
NO
```

### Sample explanation

The first samples include 1,2,3,4; 9,10,11; and 99,100. A leading zero or a gap between neighbors invalidates a split.

## 5. Interview explanation

I only have to guess the first number. Once I choose it, the next token must be exactly the decimal text for that number plus one, so there is no branching over later splits. I reject a leading zero immediately, then try first-token widths from one through half the string length. The half-length bound follows because a successor’s decimal representation cannot be shorter than its predecessor’s. I walk through matching successor strings until either one fails or I consume the exact input. Shorter nonzero prefixes are numerically smaller than longer ones, so the first successful candidate satisfies the required minimum. Exact consumption matters when the first few tokens match and the input ends partway through the next number.

## 6. Algorithmic intuition and pattern recognition

A constraint on differences makes the entire remaining sequence deterministic after its first token. Comparing expected decimal text also validates width changes and excludes leading zeros.

## 7. Approach 1 — Brute-force solution

### Intuition

Enumerate all ways to split digit boundaries.

### Algorithm

1. Choose a subset of the n−1 internal boundaries.
2. Parse each candidate sequence and reject invalid jumps or leading zeros.
3. Select the least successful first value.

### Pseudocode

```text
for each split mask: verify every adjacent pair and keep minimum start
```

### Complexity

- Time O(n·2ⁿ).
- Auxiliary space O(n).

### Limitations

Splits are exponential even though the successor is determined by the first token.

## 8. Approach 2 — Improved solution

Build the expected concatenation until it reaches the target length, then compare once. Matching the next token in place exits sooner on a bad prefix and avoids building the whole candidate.

## 9. Approach 3 — Optimal solution

### 9.1 Core insight

A first token uniquely determines every later token.

### 9.2 Algorithm

1. Reject impossible leading zero or length one.
2. Extend the first value one digit at a time up to n/2 characters.
3. Match increasing decimal successor strings at the current cursor.
4. Print the first candidate that consumes the whole input.

### 9.3 Data structure selection

The candidate and successor fit long. A short decimal token holds the current expected successor.

### 9.4 Pseudocode

```text
for width from 1 through n/2:
    first = parse prefix
    repeatedly match decimal(++current) at next index
    if index == n: return YES first
return NO
```

### 9.5 Algorithm visualization

The problem-specific trace in section 12 shows the state transitions.

## 10. Optimal Java code solution

Replace the supplied Result class and keep the driver. Put any imports above the class. 

```java
class Result {
    public static void separateNumbers(String s) {
        if (s.length() < 2 || s.charAt(0) == '0') {
            System.out.println("NO");
            return;
        }

        long first = 0;
        for (int width = 1; width <= s.length() / 2; width++) {
            first = first * 10 + s.charAt(width - 1) - '0';
            long current = first;
            int offset = width;
            while (offset < s.length()) {
                String next = Long.toString(++current);
                if (!s.startsWith(next, offset)) {
                    break;
                }
                offset += next.length();
            }
            if (offset == s.length()) {
                System.out.println("YES " + first);
                return;
            }
        }
        System.out.println("NO");
    }
}
```

## 11. Code walkthrough

String.startsWith(token,offset) checks the exact location and fails if the token would overrun the string. Incremental prefix parsing avoids repeatedly allocating the same prefix.

## 12. Detailed dry run

### Input

```text
1
9899100
```

### Initial state

First-token widths 1,2,3 are candidates.

### Step-by-step execution

| Width | Start | Matched successors or failure | Result |
|---|---|---|---|
| 1 | 9 | expected 10 at index 1, got prefix 8 | reject |
| 2 | 98 | match 99 at index 2, then 100 at index 4 | consume all |

### Final output

```text
YES 98
```

## 13. Proof of correctness

Any valid first token is nonzero and uses at most half the input, since it is followed by a number with at least as many digits. The loop covers every possible such prefix in increasing numeric order. For a candidate, the only permissible continuation is its decimal successor, so an unsuccessful cursor match rules out that candidate. Exact consumption proves a valid concatenation of at least two tokens without leading zeros. The earliest successful candidate is therefore minimum.

## 14. Time and space complexity analysis

n is the number of digits in one input.

### Time complexity

There are O(n) first-token widths. A verified or rejected attempt compares and produces at most O(n) decimal characters including its last attempted token, so the total is O(n²).

### Space complexity

Only one temporary successor string is live at a time and its length is O(n). The input itself is unchanged.

### Approach comparison

| Approach | Time | Auxiliary space | Advantages | Limitations |
|---|---|---|---|---|
| Baseline | O(n·2ⁿ) | O(n) | Direct correctness reference | Splits are exponential even though the successor is determined by the first token. |
| Construct each whole candidate | O(n²) | O(n) | Allows a final equality check | Keeps building after an early mismatch |
| Recommended | O(n²) | O(n) | A first token uniquely determines every later token. | Uses the verified input contract |

## 15. Edge cases and boundary conditions

- Length one is impossible.
- An initial zero is invalid.
- A successor can gain a digit at powers of ten.
- A 16-digit starting token is still within long.

## 16. Test cases and expected results

Slashes in test inputs and outputs separate lines. Additional expected results were independently derived and then compared through the Java driver.

| Test | Input | Expected output | Purpose | Verification |
|---|---|---|---|---|
| TC01 | `7 / 1234 / 91011 / 99100 / 101103 / 010203 / 13 / 1` | `YES 1 / YES 9 / YES 99 / NO / NO / NO / NO` | Official sample 1 | TESTED |
| TC02 | `4 / 99910001001 / 7891011 / 9899100 / 999100010001` | `YES 999 / YES 7 / YES 98 / NO` | Official sample 2 | TESTED |
| TC03 | `1 / 0123` | `NO` | Starts with zero | TESTED |
| TC04 | `1 / 9899100` | `YES 98` | Double width change | TESTED |
| TC05 | `1 / 12345678901234561234567890123457` | `YES 1234567890123456` | Maximum length with large first token | TESTED |
| TC06 | `1 / 9910` | `NO` | Incomplete successor | TESTED |

## 17. Common mistakes and interview pitfalls

- Do not assume every token has the same width.
- Do not accept partial consumption.
- Print the first token, not the last one.

## 18. Interview follow-up questions and answers

- What if the input length grew past the long bound? Increment a decimal string manually or use BigInteger.
- How would you recover the full sequence? Rerun the deterministic successor walk on the winning start.
- Why can you stop after finding one candidate? Width order is numeric order when the first digit is nonzero.

## 19. Key takeaways and revision notes

Guess one prefix, then validate every exact decimal successor. Time O(n²), extra space O(n).

## 20. References and validation status

- Specification **VERIFIED**. The canonical challenge page supplies the problem statement, difficulty, constraints, examples, and Java starter. [Official HackerRank challenge](https://www.hackerrank.com/challenges/separate-the-numbers/problem).
- Compilation **COMPILED**. JDK 17 compiled Java 8 and Java 17 builds, which ran locally on Java 8, 17, and 21.
- Samples and additional cases **TESTED**. 2 official sample sets, 4 additional cases, the dry run, and 0 separate stress cases passed.
- Differential testing **DIFFERENTIAL_TESTED**. 100 generated comparisons passed with seed 1729. Reference method — Try each candidate start and construct the entire numerical sequence for comparison.
- HackerRank submission **UNVERIFIED**. No submission was made.
