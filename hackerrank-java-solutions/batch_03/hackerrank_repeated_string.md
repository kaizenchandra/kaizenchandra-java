# Problem 57: Repeated String

## 1. Problem overview

| Attribute | Details |
|---|---|
| Problem number | 57 |
| Platform | HackerRank |
| Problem title | Repeated String |
| Difficulty | Easy |
| Category | Strings |
| Primary pattern | Period decomposition |
| Secondary patterns | Quotient and remainder |
| Data structures | Scalar counters |
| Programming language | Java |
| Java compatibility | Java 17 target. Executed locally on Java 8, 17, and 21. |
| Optimal time complexity | O(L) |
| Auxiliary space complexity | O(1) |
| Problem URL | [Official HackerRank challenge](https://www.hackerrank.com/challenges/repeated-string/problem) |
| Verification status | Verified |

## 2. Problem statement

Count occurrences of a in the first n characters of the infinite periodic repetition of s.

## 3. Constraints

- 1 ≤ L = length(s) ≤ 100.
- 1 ≤ n ≤ 10¹².
- s contains lowercase English letters.

Materializing the repeated string is impractical. A long holds the count because it is at most n.

## 4. Input and output format

### Input format

Read s on the first line and n on the second.

### Output format

Return a long count.

### Function signature

```java
public static long repeatedString(String s, long n)
```

### Sample input

The first official sample is shown below.

```text
aba
10
```

### Sample output

```text
7
```

### Sample explanation

The ten characters contain three copies of aba and the prefix a. That gives 2×3+1 = 7.

## 5. Interview explanation

I split the requested prefix into complete copies of the base string and one incomplete copy. Dividing n by the base length gives the number of complete copies, and the remainder is the length of the final prefix. I scan the base string once and count all a characters, as well as the ones at positions before that remainder. Multiplying the first count by the number of complete copies and adding the second count gives the answer. There’s no need to generate any repeated text. The result may be as large as a trillion, so I keep the repetition count and the product in long. The remainder can be zero, so the tail calculation naturally contributes nothing when the length is an exact multiple.

## 6. Algorithmic intuition and pattern recognition

Periodicity makes every complete copy contribute the same count. Only the fragment at the final boundary needs a separate contribution.

## 7. Approach 1 — Brute-force solution

### Intuition

Inspect every position of the requested repeated prefix.

### Algorithm

1. Loop over positions from zero to n−1.
2. Take each position modulo the period length.
3. Count the corresponding a entries.

### Pseudocode

```text
for i in 0..n-1: count if s[i mod length] == a
```

### Complexity

- Time O(n).
- Auxiliary space O(1).

### Limitations

A trillion simulated positions are too many.

## 8. Approach 2 — Improved solution

For many queries on the same s, build prefix letter counts once, then answer each query in constant time. A single query needs no prefix array.

## 9. Approach 3 — Optimal solution

### 9.1 Core insight

Complete periods repeat one count, and the remainder uses just the first r positions.

### 9.2 Algorithm

1. Find n / L and n % L.
2. Scan s, count every a and also count those before the remainder boundary.
3. Return total per period times copies plus residual count.

### 9.3 Data structure selection

Two int counters hold at most L. The quotient and final arithmetic use long.

### 9.4 Pseudocode

```text
q,r = divide n by L
return q * count a in s + count a in s[0:r]
```

### 9.5 Algorithm visualization

The problem-specific trace in section 12 shows the state transitions.

## 10. Optimal Java code solution

Replace the supplied Result class and keep the driver. Put any imports above the class. 

```java
class Result {
    public static long repeatedString(String s, long n) {
        int length = s.length();
        int remainder = (int) (n % length);
        int full = 0;
        int prefix = 0;
        for (int i = 0; i < length; i++) {
            if (s.charAt(i) == 'a') {
                full++;
                if (i < remainder) {
                    prefix++;
                }
            }
        }
        return (n / length) * full + prefix;
    }
}
```

## 11. Code walkthrough

Because n is long, division promotes L to long. The remainder safely casts to int as it is less than L.

## 12. Detailed dry run

### Input

```text
abaca
13
```

### Initial state

Two full periods and a three-character tail; both counters start at zero.

### Step-by-step execution

| Index | Letter | Full count | Tail count |
|---|---|---|---|
| 0 | a | 1 | 1 |
| 1 | b | 1 | 1 |
| 2 | a | 2 | 2 |
| 3 | c | 2 | 2 |
| 4 | a | 3 | 2 |

### Final output

```text
8
```

## 13. Proof of correctness

The first n positions partition into floor(n/L) consecutive full periods and a prefix of length n mod L. These ranges are disjoint and cover every requested character. The method counts all a occurrences in one period and in that prefix, then combines their exact contributions.

## 14. Time and space complexity analysis

L is the base-string length, and n is the requested prefix length.

### Time complexity

The code inspects L characters once. Arithmetic is constant time on the supported ranges.

### Space complexity

Counters occupy constant space. The repeated string is never allocated.

### Approach comparison

| Approach | Time | Auxiliary space | Advantages | Limitations |
|---|---|---|---|---|
| Baseline | O(n) | O(1) | Direct correctness reference | A trillion simulated positions are too many. |
| Cached prefix counts | O(L) build, O(1) query | O(L) | Reuses one period across queries | Needs a table |
| Recommended | O(L) | O(1) | Complete periods repeat one count, and the remainder uses just the first r positions. | Uses the verified input contract |

## 15. Edge cases and boundary conditions

- A remainder of zero adds nothing.
- All a characters can produce the maximum n.
- A base with no a returns zero.

## 16. Test cases and expected results

Slashes in test inputs and outputs separate lines. Additional expected results were independently derived and then compared through the Java driver.

| Test | Input | Expected output | Purpose | Verification |
|---|---|---|---|---|
| TC01 | `aba / 10` | `7` | Official sample 1 | TESTED |
| TC02 | `a / 1000000000000` | `1000000000000` | Official sample 2 | TESTED |
| TC03 | `bcb / 15` | `0` | No matches | TESTED |
| TC04 | `aba / 3` | `2` | Exactly one period | TESTED |
| TC05 | `baaaa / 1` | `0` | Truncated base | TESTED |

## 17. Common mistakes and interview pitfalls

- Avoid constructing a long repeated string.
- Only indices strictly below the remainder belong to the tail.
- Preserve long arithmetic in the product.

## 18. Interview follow-up questions and answers

- What if many n queries share one s? Cache prefix counts.
- What if counting another letter? Change the match predicate.
- Can you count in an arbitrary periodic interval? Subtract two prefix counts.

## 19. Key takeaways and revision notes

Count complete periods, then the unfinished prefix. Time O(L), extra space O(1).

## 20. References and validation status

- Specification **VERIFIED**. The statement describes an integer answer generically. The Java starter supplies long, which is needed at n=10¹². [Official HackerRank challenge](https://www.hackerrank.com/challenges/repeated-string/problem).
- Compilation **COMPILED**. JDK 17 compiled Java 8 and Java 17 builds, which ran locally on Java 8, 17, and 21.
- Samples and additional cases **TESTED**. 2 official sample sets, 3 additional cases, the dry run, and 0 separate stress cases passed.
- Differential testing **DIFFERENTIAL_TESTED**. 100 generated comparisons passed with seed 1729. Reference method — Materialize the small periodic prefix and count characters.
- HackerRank submission **UNVERIFIED**. No submission was made.
