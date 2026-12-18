# Problem 6: Game of Thrones - I

## 1. Problem overview

| Attribute | Details |
|---|---|
| Problem number | 6 |
| Platform | HackerRank |
| Problem title | Game of Thrones - I |
| Difficulty | Easy |
| Category | Strings |
| Primary pattern | Frequency parity |
| Secondary patterns | Bit manipulation |
| Data structures | 26-bit integer mask |
| Programming language | Java |
| Java compatibility | Java 17 target. Execution checked on Java 8, 17 and 21. |
| Optimal time complexity | O(n) |
| Auxiliary space complexity | O(1) |
| Problem URL | [Official HackerRank challenge](https://www.hackerrank.com/challenges/game-of-thrones/problem) |
| Verification status | Verified |

## 2. Problem statement

Decide whether the letters of a string can be rearranged into a palindrome. Return the uppercase decision.

## 3. Constraints

- 1 ≤ n ≤ 100,000.
- Letters are lowercase ASCII a–z.

There are only 26 possible letters, so their odd/even states fit in one int.

## 4. Input and output format

### Input format

Read one line containing s.

### Output format

Return `YES` or `NO`.

### Function signature


```java
public static String gameOfThrones(String s)
```

The first official example is shown below.

### Sample input


```text
aaabbbb
```

### Sample output


```text
YES
```

### Sample explanation

In `aaabbbb`, the single odd-count letter a occupies the center. The remaining occurrences form mirrored pairs.

## 5. Interview explanation

A palindrome uses two equal letters at each mirrored pair of positions and has at most one center. That means the whole decision reduces to the number of letters with odd frequency. Enumerating permutations would repeat the same frequency information. I toggle one bit per letter as I scan the input, so an even count clears a bit and an odd count leaves it set. At the end a zero mask or a mask with one set bit qualifies. The condition is also sufficient since I can distribute every pair symmetrically and put the odd letter at the center. It takes one scan and one integer of extra storage. For example, three copies of one letter and two of another work. The two even pairs can sit on opposite sides of the center, leaving one letter unpaired there.

## 6. Algorithmic intuition and pattern recognition

Parity is all the information the palindrome invariant needs. Use a bitmask when independent boolean states fit naturally into a machine word.

## 7. Approach 1 — Brute-force solution

### Intuition

Enumerate rearrangements and test each one.

### Algorithm

1. Generate permutations by choosing the next unused letter.
2. Test each arrangement by comparing mirrored positions.

### Pseudocode


```text
for each distinct permutation p of s:
    if p is a palindrome: return YES
return NO
```

### Complexity

- Time O(n × n!).
- Auxiliary space O(n).

### Limitations

Factorial enumeration on distinct arrangements in the unrestricted case. With 26 letters, balanced repeated counts still give exponentially many arrangements.

## 8. Approach 2 — Improved solution

Count using int[26], then count odd entries. This is linear and constant space under the given alphabet. The bitmask stores parity directly and offers the same asymptotic cost.

## 9. Approach 3 — Optimal solution

### 9.1 Core insight

Pairing consumes letters two at a time and leaves at most one unpaired letter.

### 9.2 Algorithm

1. Set mask to zero.
2. XOR the bit for each letter.
3. Return YES when the mask has zero or one set bit.

### 9.3 Data structure selection

An ordinary int provides at least the 26 bits needed. No sign bit participates.

### 9.4 Pseudocode


```text
odd = 0
for letter in s: odd ^= 1 shifted by letter index
return YES if (odd & (odd - 1)) == 0 else NO
```

### 9.5 Algorithm visualization

The state transitions are shown in the dry-run table in section 12.

## 10. Optimal Java code solution

Replace the starter `Result` class with this class. Keep the supplied `Solution` driver. 


```java
class Result {
    public static String gameOfThrones(String s) {
        int odd = 0;
        for (int i = 0; i < s.length(); i++) {
            odd ^= 1 << (s.charAt(i) - 'a');
        }
        return (odd & (odd - 1)) == 0 ? "YES" : "NO";
    }
}
```

## 11. Code walkthrough

XOR toggles a letter’s bit. Subtracting one from a nonzero mask allows the AND to erase its least significant set bit. The comparison also yields true when the mask starts at zero.

## 12. Detailed dry run

### Input


```text
abbacbc
```

### Initial state

The parity mask is zero. Column masks show bits c, b, a.

### Step-by-step execution

| Index | Letter | Mask | Odd letters |
|---|---|---|---|
| 0 | a | 001 | a |
| 1 | b | 011 | a,b |
| 2 | b | 001 | a |
| 3 | a | 000 | none |
| 4 | c | 100 | c |
| 5 | b | 110 | b,c |
| 6 | c | 010 | b |

### Final output


```text
YES
```

## 13. Proof of correctness

Each bit starts clear and changes on every occurrence of its letter. Thus the final set bits correspond exactly to odd counts. A palindrome can have at most one odd count since only the center is unpaired. Conversely, arrange all equal-letter pairs in mirror positions and place the one remaining letter, if any, in the center. The mask test therefore implements a necessary and sufficient condition.

## 14. Time and space complexity analysis

Let n be the string length.

### Time complexity

Reading and updating parity costs Θ(n). The final mask test is constant time.

### Space complexity

The mask and loop counter are constant-sized. The input string is supplied by the driver.

### Approach comparison

| Approach | Time complexity | Auxiliary space | Advantages | Limitations |
|---|---|---|---|---|
| Baseline | O(n × n!) | O(n) | Direct construction | Factorial enumeration on distinct arrangements in the unrestricted case. With 26 letters, balanced repeated counts still give exponentially many arrangements. |
| Frequency array | O(n) | O(1) | Easy to generalize to actual counts | Retains counts that the decision does not need |
| Recommended | O(n) | O(1) | Single pass and one mask | Assumes the specified alphabet |

## 15. Edge cases and boundary conditions

- A singleton always succeeds.
- All even counts succeed.
- Two or more odd counts fail.

## 16. Test cases and expected results

A slash in the input or output column separates lines. Every listed case was executed locally through the HackerRank Java 8 starter driver. Additional examples were independently derived before execution.

| Test case | Input | Expected output | Purpose | Verification |
|---|---|---|---|---|
| TC01 | `aaabbbb` | `YES` | Official sample 1 | TESTED |
| TC02 | `cdefghmnopqrstuvw` | `NO` | Official sample 2 | TESTED |
| TC03 | `cdcdcdcdeeeef` | `YES` | Official sample 3 | TESTED |
| TC04 | `z` | `YES` | Minimum length | TESTED |
| TC05 | `ab` | `NO` | Two odd counts | TESTED |

## 17. Common mistakes and interview pitfalls

- Equal frequency across different letters is unnecessary.
- Parity depends on letter counts, not how characters are arranged.
- Plain OR would leave a bit set after a second occurrence.

## 18. Interview follow-up questions and answers

- Can chunks be combined? XOR their parity masks.
- What about Unicode? Iterate code points and toggle membership in a set.
- How could you build a palindrome? Retain full counts and emit half, a center if needed, and the reverse half.

## 19. Key takeaways and revision notes

Mirrored pairs leave at most one odd letter. Time O(n), auxiliary space O(1).

## 20. References and validation status

- Specification **VERIFIED**. The canonical challenge page supplies the statement, constraints, samples, and Java 8 starter. [HackerRank challenge](https://www.hackerrank.com/challenges/game-of-thrones/problem).
- Java **COMPILED**. JDK 17 built the assembled starter with both `--release 8` and `--release 17`. The Java 8 build ran on JDK 8. The Java 17 build ran on JDK 17 and JDK 21.
- Official samples **TESTED**. 3 official sample input/output sets passed.
- Additional cases **TESTED**. 2 table cases and the dry run passed. 1 stress cases passed.
- Differential testing **DIFFERENTIAL_TESTED**. 100 generated stdin cases matched an independent reference using seed 1729. Reference method — Enumerating candidate palindromes using every unique ordering of the first half.
- HackerRank submission **UNVERIFIED**. No submission was made.
