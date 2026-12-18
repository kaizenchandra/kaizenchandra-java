# Problem 88: Caesar Cipher

## 1. Problem overview

| Attribute | Details |
|---|---|
| Problem number | 88 |
| Platform | HackerRank |
| Problem title | Caesar Cipher |
| Difficulty | Easy |
| Category | Strings |
| Primary pattern | Modular alphabet rotation |
| Secondary patterns | ASCII case preservation |
| Data structures | StringBuilder |
| Programming language | Java |
| Java compatibility | Java 17 target. Executed locally on Java 8, 17, and 21. |
| Optimal time complexity | O(n) |
| Auxiliary space complexity | O(n) including output buffer |
| Problem URL | [Official HackerRank challenge](https://www.hackerrank.com/challenges/caesar-cipher-1/problem) |
| Verification status | Verified |

## 2. Problem statement

Rotate each ASCII English letter forward by k places with wraparound. Keep its original case and leave every other character unchanged.

## 3. Constraints

- 1 ≤ n ≤ 100.
- 0 ≤ k ≤ 100.
- Input is an ASCII string without spaces.

Reduce the shift modulo 26 first. Use the uppercase or lowercase alphabet base before applying the offset.

## 4. Input and output format

### Input format

Read n, the string, and k on separate lines.

### Output format

Return the rotated string.

### Function signature

```java
public static String caesarCipher(String s, int k)
```

### Sample input

The first official sample is shown below.

```text
11
middle-Outz
2
```

### Sample output

```text
okffng-Qwvb
```

### Sample explanation

With shift 2, lowercase z wraps to b, uppercase O becomes Q, and the hyphen stays unchanged.

## 5. Interview explanation

I handle letters as positions in a 26-character cycle. For lowercase use a as the base, and for uppercase use A. Subtracting the base gives a zero-based offset, so I can add the reduced shift, take the result modulo twenty-six, and then add the original base back. That preserves case and wraps a letter near the end to the beginning. I append nonletters without applying any rotation. A pre-sized builder avoids repeated string copies, and the output has exactly the same length as the input. Since each character is transformed independently, the method takes one pass. A shift of twenty-seven is equivalent to a shift of one, so uppercase Z becomes uppercase A.

## 6. Algorithmic intuition and pattern recognition

Modular indexing models cyclic movement. Using an explicit case-specific base is what preserves the two alphabet ranges.

## 7. Approach 1 — Brute-force solution

### Intuition

Apply a one-letter alphabet shift k times.

### Algorithm

1. Identify each letter’s case.
2. Advance it one position, wrapping at the end.
3. Repeat k times.

### Pseudocode

```text
for ch in s: repeat k times if letter: ch = successor in its alphabet
```

### Complexity

- Time O(nk).
- Auxiliary space O(n) for the output builder.

### Limitations

Repeated full rotations redo work; only k mod 26 matters.

## 8. Approach 2 — Improved solution

Precompute a 52-entry substitution table for a fixed shift. It has the same O(n) time and can help reuse one shift across many strings.

## 9. Approach 3 — Optimal solution

### 9.1 Core insight

The rotated offset is (old offset + k) mod 26 in the original case range.

### 9.2 Algorithm

1. Reduce k modulo 26.
2. Choose a base for each ASCII letter.
3. Append its rotated result or copy the nonletter.

### 9.3 Data structure selection

StringBuilder stores the transformed characters without repeated concatenation.

### 9.4 Pseudocode

```text
shift = k mod 26
for c:
    choose base a or A if letter
    append base+(c-base+shift)%26, otherwise c
```

### 9.5 Algorithm visualization

The problem-specific trace in section 12 shows the state transitions.

## 10. Optimal Java code solution

Replace the supplied Result class and keep the driver. Put any imports above the class. 

```java
class Result {
    public static String caesarCipher(String s, int k) {
        int shift = k % 26;
        StringBuilder encoded = new StringBuilder(s.length());
        for (int i = 0; i < s.length(); i++) {
            char ch = s.charAt(i);
            if (ch >= 'a' && ch <= 'z') {
                encoded.append(rotated(ch, 'a', shift));
            } else if (ch >= 'A' && ch <= 'Z') {
                encoded.append(rotated(ch, 'A', shift));
            } else {
                encoded.append(ch);
            }
        }
        return encoded.toString();
    }

    private static char rotated(char ch, char base, int shift) {
        return (char) (base + (ch - base + shift) % 26);
    }
}
```

## 11. Code walkthrough

Both charset checks are explicit ASCII ranges. The helper is only called after classifying a letter.

## 12. Detailed dry run

### Input

```text
6
Zz-a9A
27
```

### Initial state

27 mod 26 = 1. The output builder starts empty.

### Step-by-step execution

| Character | Case and transformation | Output so far |
|---|---|---|
| Z | uppercase 25→0 | A |
| z | lowercase 25→0 | Aa |
| - | unchanged | Aa- |
| a | lowercase 0→1 | Aa-b |
| 9 | unchanged | Aa-b9 |
| A | uppercase 0→1 | Aa-b9B |

### Final output

```text
Aa-b9B
```

## 13. Proof of correctness

For a letter, the offset from its case base is in 0..25. Adding k modulo 26 gives the exact cyclic rotation of that offset, and adding the same base returns a letter in the original case. Nonletters take the unchanged branch. Each input character contributes one output character at the same position, so the full result meets the contract.

## 14. Time and space complexity analysis

n is the input length.

### Time complexity

There is one bounded amount of work per character. The shift normalization is constant time.

### Space complexity

The builder stores n transformed characters before the returned String is materialized. Scalar working state apart from the output buffer is constant.

### Approach comparison

| Approach | Time | Auxiliary space | Advantages | Limitations |
|---|---|---|---|---|
| Baseline | O(nk) | O(n) for the output builder | Direct correctness reference | Repeated full rotations redo work; only k mod 26 matters. |
| Substitution table | O(n+U) | O(U+n) | Reusable for a fixed shift | Builds a separate alphabet table |
| Recommended | O(n) | O(n) including output buffer | The rotated offset is (old offset + k) mod 26 in the original case range. | Uses the verified input contract |

## 15. Edge cases and boundary conditions

- k=0 or a multiple of 26 leaves everything unchanged.
- Z and z wrap to their own cases.
- Digits and punctuation pass through.

## 16. Test cases and expected results

Slashes in test inputs and outputs separate lines. Additional expected results were independently derived and then compared through the Java driver.

| Test | Input | Expected output | Purpose | Verification |
|---|---|---|---|---|
| TC01 | `11 / middle-Outz / 2` | `okffng-Qwvb` | Official sample 1 | TESTED |
| TC02 | `3 / Az! / 0` | `Az!` | No shift | TESTED |
| TC03 | `3 / a-Z / 26` | `a-Z` | Full cycle | TESTED |
| TC04 | `6 / Zz-a9A / 27` | `Aa-b9B` | Case wrap and untouched symbols | TESTED |
| TC05 | `3 / Aaz / 100` | `Wwv` | Shift above one cycle | TESTED |

## 17. Common mistakes and interview pitfalls

- Rotate from the case base, not the raw character number.
- Leave punctuation unchanged.
- Do not normalize the entire input to one case.

## 18. Interview follow-up questions and answers

- How do you reverse the rotation? Rotate forward by (26−k mod 26) mod 26.
- Are extra Unicode letters supported? The verified rule is ASCII; another alphabet would need its own order.
- Can you do this in place? Yes with a caller-owned mutable character array.

## 19. Key takeaways and revision notes

Subtract the case base, rotate modulo 26, then add that same base back. Time O(n), extra space O(n) including output buffer.

## 20. References and validation status

- Specification **VERIFIED**. The canonical challenge page supplies the problem statement, difficulty, constraints, examples, and Java starter. [Official HackerRank challenge](https://www.hackerrank.com/challenges/caesar-cipher-1/problem).
- Compilation **COMPILED**. JDK 17 compiled Java 8 and Java 17 builds, which ran locally on Java 8, 17, and 21.
- Samples and additional cases **TESTED**. 1 official sample set, 4 additional cases, the dry run, and 0 separate stress cases passed.
- Differential testing **DIFFERENTIAL_TESTED**. 100 generated comparisons passed with seed 1729. Reference method — Apply an independently built ASCII translation table.
- HackerRank submission **UNVERIFIED**. No submission was made.
