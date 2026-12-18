# Problem 56: Two Strings

## 1. Problem overview

| Attribute | Details |
|---|---|
| Problem number | 56 |
| Platform | HackerRank |
| Problem title | Two Strings |
| Difficulty | Easy |
| Category | Strings |
| Primary pattern | Alphabet intersection |
| Secondary patterns | Bit masks |
| Data structures | One int mask |
| Programming language | Java |
| Java compatibility | Java 17 target. Executed locally on Java 8, 17, and 21. |
| Optimal time complexity | O(n + m) |
| Auxiliary space complexity | O(1) |
| Problem URL | [Official HackerRank challenge](https://www.hackerrank.com/challenges/two-strings/problem) |
| Verification status | Verified |

## 2. Problem statement

Decide whether two lowercase strings share any nonempty contiguous substring, including a substring of length one.

## 3. Constraints

- 1 ≤ p ≤ 10 pairs.
- Each string is 1 to 100,000 characters.
- The alphabet is lowercase ASCII a–z.

Only individual character membership is needed. The 26 possible letters fit in one int.

## 4. Input and output format

### Input format

Read p and then two string lines per pair.

### Output format

Return YES or NO for each pair.

### Function signature

```java
public static String twoStrings(String s1, String s2)
```

### Sample input

The first official sample is shown below.

```text
2
hello
world
hi
world
```

### Sample output

```text
YES
NO
```

### Sample explanation

hello and world share l and o. hi and world share neither h nor i.

## 5. Interview explanation

I first ask what the shortest valid witness can be. A shared substring can be just one character, and any longer common substring contains at least one shared character. So I only need to test whether the sets of letters intersect. I build a bit mask from the first string, using one bit per lowercase English letter. Then I scan the second string and return YES as soon as its letter’s bit is set. If the scan is exhausted, the sets are disjoint. This avoids enumerating or comparing substrings. Worst-case work is linear in the combined length, and the alphabet restriction lets me keep the membership information in a single integer. With Unicode or another larger alphabet, the same idea works with a set of code points in place of a bit mask.

## 6. Algorithmic intuition and pattern recognition

A witness of length one makes the general common-substring problem collapse to membership. A fixed alphabet favors a small dense representation over hashing.

## 7. Approach 1 — Brute-force solution

### Intuition

Test every pair of character positions.

### Algorithm

1. Choose each character in the first string.
2. Compare it with each character in the other.
3. Return YES on the first equal pair.

### Pseudocode

```text
for x in s1:
    for y in s2:
        if x == y: return YES
```

### Complexity

- Time O(nm).
- Auxiliary space O(1).

### Limitations

Disjoint strings require every comparison.

## 8. Approach 2 — Improved solution

A boolean array of length 26 gives the same time and space. A set generalizes to a larger or unfamiliar alphabet.

## 9. Approach 3 — Optimal solution

### 9.1 Core insight

A single shared letter is necessary and sufficient.

### 9.2 Algorithm

1. Build the first letter mask with OR.
2. Scan letters from the second string.
3. Return YES on a matching bit or NO at the end.

### 9.3 Data structure selection

Position 0 represents a and position 25 represents z.

### 9.4 Pseudocode

```text
mask = OR of first string letter bits
for y in second string:
    if its bit occurs in mask: return YES
return NO
```

### 9.5 Algorithm visualization

The problem-specific trace in section 12 shows the state transitions.

## 10. Optimal Java code solution

Replace the supplied Result class and keep the driver. Put any imports above the class. 

```java
class Result {
    public static String twoStrings(String s1, String s2) {
        int letters = 0;
        for (int i = 0; i < s1.length(); i++) {
            letters |= 1 << (s1.charAt(i) - 'a');
        }
        for (int i = 0; i < s2.length(); i++) {
            if ((letters & (1 << (s2.charAt(i) - 'a'))) != 0) {
                return "YES";
            }
        }
        return "NO";
    }
}
```

## 11. Code walkthrough

The subtraction from a makes a zero-based index. AND tests membership without changing the mask.

## 12. Detailed dry run

### Input

```text
1
abc
zzc
```

### Initial state

The first scan records bits a,b,c.

### Step-by-step execution

| Second index | Letter | In mask | Action |
|---|---|---|---|
| 0 | z | No | continue |
| 1 | z | No | continue |
| 2 | c | Yes | return YES |

### Final output

```text
YES
```

## 13. Proof of correctness

A common substring contains a letter present in both strings. Conversely any shared letter forms a common substring of length one. The mask contains precisely the first string’s letters since every occurrence sets its own bit, and the second scan succeeds iff it finds one of those bits. Thus the returned decision is equivalent to the required condition.

## 14. Time and space complexity analysis

n and m are the first and second lengths.

### Time complexity

The first scan always visits n letters. The second visits at most m, giving O(n+m).

### Space complexity

The mask and indices are constant-sized, and the output is one constant-size token.

### Approach comparison

| Approach | Time | Auxiliary space | Advantages | Limitations |
|---|---|---|---|---|
| Baseline | O(nm) | O(1) | Direct correctness reference | Disjoint strings require every comparison. |
| Boolean alphabet flags | O(n+m) | O(1) | Easy membership tests | Needs one cell per letter |
| Recommended | O(n + m) | O(1) | A single shared letter is necessary and sufficient. | Uses the verified input contract |

## 15. Edge cases and boundary conditions

- A single shared character is enough.
- Repeats never create new membership.
- Completely disjoint alphabets return NO.

## 16. Test cases and expected results

Slashes in test inputs and outputs separate lines. Additional expected results were independently derived and then compared through the Java driver.

| Test | Input | Expected output | Purpose | Verification |
|---|---|---|---|---|
| TC01 | `2 / hello / world / hi / world` | `YES / NO` | Official sample 1 | TESTED |
| TC02 | `1 / z / z` | `YES` | Singleton match | TESTED |
| TC03 | `1 / a / b` | `NO` | Singleton mismatch | TESTED |
| TC04 | `1 / abc / zzc` | `YES` | Last position matches | TESTED |
| TC05 | `1 / aaaa / a` | `YES` | Repeats preserve membership | TESTED |

## 17. Common mistakes and interview pitfalls

- Use OR to set bits rather than XOR, which would toggle repeated letters.
- A common subsequence algorithm is unnecessary.
- Use the exact uppercase return tokens.

## 18. Interview follow-up questions and answers

- What changes for general Unicode? Iterate code points and store them in a set.
- What if the common substring must contain two letters? Compare adjacent two-character keys.
- Can you return a witness? Return the matched character when its bit first appears.

## 19. Key takeaways and revision notes

Length-one witnesses reduce common substring existence to alphabet intersection. Time O(n + m), extra space O(1).

## 20. References and validation status

- Specification **VERIFIED**. The canonical challenge page supplies the problem statement, difficulty, constraints, examples, and Java starter. [Official HackerRank challenge](https://www.hackerrank.com/challenges/two-strings/problem).
- Compilation **COMPILED**. JDK 17 compiled Java 8 and Java 17 builds, which ran locally on Java 8, 17, and 21.
- Samples and additional cases **TESTED**. 1 official sample sets, 4 additional cases, the dry run, and 0 separate stress cases passed.
- Differential testing **DIFFERENTIAL_TESTED**. 100 generated comparisons passed with seed 1729. Reference method — Compare all pairs of characters.
- HackerRank submission **UNVERIFIED**. No submission was made.
