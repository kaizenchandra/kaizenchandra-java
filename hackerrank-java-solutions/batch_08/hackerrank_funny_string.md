# Problem 181: Funny String

## 1. Problem overview

| Attribute | Details |
|---|---|
| Problem number | 181 |
| Platform | HackerRank |
| Problem title | Funny String |
| Difficulty | Easy |
| Category | Strings |
| Primary pattern | Mirrored adjacent differences |
| Secondary patterns | Two pointers, ASCII distances |
| Data structures | Original string and two indices |
| Programming language | Java |
| Java compatibility | Java 17 target, tested on Java 8, 17 and 21 |
| Optimal time complexity | O(n) |
| Auxiliary space complexity | O(1) |
| Problem URL | [Official challenge](https://www.hackerrank.com/challenges/funny-string/problem) |
| Verification status | Verified |

## 2. Problem statement

A string is Funny if the sequence of absolute differences between adjacent ASCII character values is identical for the original string and its reversal.

## 3. Constraints

There are 1–10 queries, each of length 2–10,000. The problem compares ASCII values.

## 4. Input and output format

### Input format

Read q and one string per query.

### Output format

Return the exact text Funny or Not Funny.

### Function signature

```java
public static String funnyString(String s)
```

### Sample input

Official sample.

```text
2
acxz
bcxz
```

### Sample output

```text
Funny
Not Funny
```

### Sample explanation

acxz has differences [2,21,2], which read the same both ways. bcxz gives [1,21,2], which does not.

## 5. Interview explanation

Reversing the string reverses the order of adjacent pairs and also swaps the two characters within each pair. The value of an absolute difference does not change when its arguments are swapped. So the required check reduces to whether the original sequence of adjacent differences is a palindrome. I compare its first difference with its last, then move inward. I compute each difference directly from the original string as needed. If they differ, I can return immediately. A center difference, when present, compares with itself and needs no work. This takes linear time in the string length and uses no reverse copy or difference arrays. It also handles two characters naturally, because their one difference is always symmetric. This also distinguishes the requirement from a palindrome test on the text itself. The characters can differ while the distances match.

## 6. Algorithmic intuition and pattern recognition

Reversal preserves each pair's distance but mirrors where the pair appears. Check the symmetry of differences directly.

## 7. Approach 1 — Brute-force solution

### Intuition

Construct the reversed text and both difference arrays, then compare the arrays.

### Algorithm

1. Reverse the input.
2. Compute the full adjacent-difference sequence for each string.
3. Return whether the sequences match.

### Pseudocode

```text
forward = differences(s)
backward = differences(reverse(s))
return Funny if forward equals backward
```

### Complexity

Time O(n). Auxiliary space O(n).

### Limitations

The work is already linear, but both arrays and reversed text are unnecessary.

## 8. Approach 2 — Improved solution

Build only the forward difference array and verify that it is palindromic.

Time O(n). Auxiliary space O(n). This removes the reversed string; direct mirrored lookups also remove the array.

## 9. Approach 3 — Optimal solution

### 9.1 Core insight

Mirror an edge between two neighboring characters, regardless of the direction used to read them.

### 9.2 Algorithm

1. Place indices at the first and last characters.
2. Compare the first remaining pair's absolute difference with the last remaining pair's.
3. Stop on a mismatch, otherwise move both pointers inward.
4. Return Funny after all distinct mirrored pairs match.

### 9.3 Data structure selection

Only two character indices and their computed differences are needed.

### 9.4 Pseudocode

```text
while left < right-1:
    if abs(s[left+1]-s[left]) != abs(s[right]-s[right-1]): return Not Funny
    move both endpoints inward
return Funny
```

### 9.5 Algorithm visualization

Section 12 traces a symmetric distance sequence in a string that is not itself a palindrome.

## 10. Optimal Java code solution

Replace the supplied `Result` class with the class below. Put its imports with the starter imports and retain the supplied driver.

```java
class Result {
    public static String funnyString(String s) {
        int left = 0;
        int right = s.length() - 1;
        while (left < right - 1) {
            int forward = Math.abs(s.charAt(left + 1) - s.charAt(left));
            int backward = Math.abs(s.charAt(right) - s.charAt(right - 1));
            if (forward != backward) {
                return "Not Funny";
            }
            left++;
            right--;
        }
        return "Funny";
    }
}
```

## 11. Code walkthrough

- The endpoints identify two adjacent pairs, not two single characters.
- left<right−1 avoids comparing an edge with itself.
- The absolute value makes backward pair direction irrelevant.

## 12. Detailed dry run

### Input

```text
1
abdc
```

### Initial state

The original adjacent distances are [1,2,1].

### Step-by-step execution

| Step | Current element/state | Operation | Updated state | Result |
|---:|---|---|---|---|
| 1 | Outer pair of distances | Compare a→b and d→c, both one | Advance pointers | Equal |
| 2 | Center difference | b→d is the same edge in both directions | No further check | Funny |

### Final output

```text
Funny
```

## 13. Proof of correctness

For original edge i, the corresponding edge in the reversed string uses the original characters at indices n−1−i and n−2−i. Its absolute difference is precisely the original distance at n−2−i. Thus the two sequences agree if and only if the original edge distances are palindromic. The algorithm compares each distinct mirrored pair and skips only an automatically equal center, proving its decision.

## 14. Time and space complexity analysis

### Time complexity

At most floor((n−1)/2) comparisons are made, O(n), with possible early exit.

### Space complexity

The scan uses O(1) auxiliary space.

### Approach comparison

| Approach | Time | Auxiliary space | Trade-off |
|---|---|---|---|
| Baseline | O(n) | O(n) | Direct definition |
| Single difference array | O(n) | O(n) | Useful if the distances are reused |
| Recommended | O(n) | O(1) | Checks distance symmetry without copying |

## 15. Edge cases and boundary conditions

- Every two-character input is Funny.
- An all-equal string has only zero differences.
- Funny strings need not be palindromes themselves.

## 16. Test cases and expected results

The fixtures below ran locally on all three Java runtimes. Input and output cells preserve line order.

| Test case | Input | Expected output | Purpose | Verification |
|---|---|---|---|---|
| TC01 | 2<br>acxz<br>bcxz | Funny<br>Not Funny | Official sample | TESTED |
| TC02 | 1<br>az | Funny | Minimum length | TESTED |
| TC03 | 1<br>aaaa | Funny | Zero distances | TESTED |
| TC04 | 1<br>abdd | Not Funny | Outer distances differ | TESTED |
| TC05 | 1<br>abdc | Funny | Detailed dry run | TESTED |
| TC06 | Maximum-length alternating differences (generated) | Funny | Maximum-length alternating differences | TESTED |

## 17. Common mistakes and interview pitfalls

- Comparing raw characters tests a different property.
- Using signed differences makes reversal change the values.
- Comparing distance arrays in opposite orders after already reversing both can wrongly accept everything.

## 18. Interview follow-up questions and answers

- **Would Unicode change the code?** If distances were defined over Unicode code points, decode points first instead of comparing UTF-16 units.
- **Can a normal palindrome ever fail?** No, mirrored characters then give mirrored edge distances.
- **How could you report the first differing distance?** Return or record the edge index when the comparison fails.

## 19. Key takeaways and revision notes

Reversal reverses the distance sequence. Check its symmetry instead of materializing it.

- Time O(n).
- Auxiliary space O(1).

## 20. References and validation status

- Official specification and Java starter. [HackerRank — Funny String](https://www.hackerrank.com/challenges/funny-string/problem)
- **VERIFIED**. The public statement and Java submission contract agree for the implemented behavior.
- **COMPILED**. JDK 17 compiled the code in Java 8 and Java 17 release modes.
- **TESTED**. 1 official sample or worked-example fixture(s), 3 additional fixture(s), the dry run and 1 stress or numeric-width fixture(s) passed on each of Java 8, 17 and 21.
- **DIFFERENTIAL_TESTED**. 100 generated comparisons passed on each JVM with seed 1729. The reference used explicit difference sequences for the original and reversed text.
- HackerRank acceptance **UNVERIFIED**. No platform submission was made.
