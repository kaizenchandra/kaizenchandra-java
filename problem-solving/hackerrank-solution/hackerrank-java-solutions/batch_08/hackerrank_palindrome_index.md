# Problem 176: Palindrome Index

## 1. Problem overview

| Attribute | Details |
|---|---|
| Problem number | 176 |
| Platform | HackerRank |
| Problem title | Palindrome Index |
| Difficulty | Easy |
| Category | Strings |
| Primary pattern | Two pointers at the first mismatch |
| Secondary patterns | Palindrome feasibility, two deletion candidates |
| Data structures | String indices and constant local state |
| Programming language | Java |
| Java compatibility | Java 17 target, tested on Java 8, 17 and 21 |
| Optimal time complexity | O(n) |
| Auxiliary space complexity | O(1) |
| Problem URL | [Official challenge](https://www.hackerrank.com/challenges/palindrome-index/problem) |
| Verification status | Verified |

## 2. Problem statement

Return a zero-based index whose character can be deleted to leave a palindrome. Either valid index is accepted when more than one works. Return −1 if the input is already palindromic or a single deletion cannot fix it.

## 3. Constraints

There are 1–20 queries, strings contain lowercase ASCII letters, and length is 1–100,005. Avoid building a new string for every possible deletion.

## 4. Input and output format

### Input format

Read q, then one string per query.

### Output format

Return the deletion index or −1. The driver prints one integer per query.

### Function signature

```java
public static int palindromeIndex(String s)
```

### Sample input

Official sample.

```text
3
aaab
baa
aaa
```

### Sample output

```text
3
0
-1
```

### Sample explanation

Deleting b at index 3 from aaab or index 0 from baa leaves only a letters. The already-palindromic aaa returns −1.

## 5. Interview explanation

I compare matching characters from the ends and move inward. If those pointers cross, the original string is already a palindrome and the task calls for minus one. Otherwise the first mismatch gives two candidates: delete the left character or delete the right one. I test those remaining ranges by ordinary two-pointer scans. The matching outer pairs can stay as they are. A deletion strictly between the mismatching endpoints would leave both different characters facing each other. A successful deletion in an already matched outer region can only shift that side across a run of equal characters, so deleting the corresponding boundary character gives the same result. That leaves at most two full checks, linear time, and no copied strings.

## 6. Algorithmic intuition and pattern recognition

The first mismatch is the only place where a delete-and-continue alignment can change the unresolved palindrome.

## 7. Approach 1 — Brute-force solution

### Intuition

Remove each character in turn and test the resulting string.

### Algorithm

1. Check if the original is already a palindrome.
2. Build a candidate string for each deletion index.
3. Check candidates for symmetry and return any success.

### Pseudocode

```text
if palindrome(s): return -1
for deletion index:
    if palindrome(copy without index): return index
return -1
```

### Complexity

Time O(n²). Auxiliary space O(n).

### Limitations

Retesting original matching pairs for every deletion causes quadratic work.

## 8. Approach 2 — Improved solution

Try each removal through a virtual skip rather than copying strings.

Time O(n²). Auxiliary space O(1). This saves allocations but still tries up to n redundant deletion indices.

## 9. Approach 3 — Optimal solution

### 9.1 Core insight

At the first unequal pair, it suffices to test removing one of those two characters.

### 9.2 Algorithm

1. Advance both endpoints while their characters match.
2. Return −1 if the pointers meet or cross.
3. Test the inner range after skipping the left endpoint; if that fails, skip the right one.
4. Return −1 when neither remaining range is a palindrome.

### 9.3 Data structure selection

All tests use inclusive endpoints on the original immutable string.

### 9.4 Pseudocode

```text
find first mismatch at left,right
if none: return -1
if palindrome(left+1,right): return left
if palindrome(left,right-1): return right
return -1
```

### 9.5 Algorithm visualization

Section 12 traces the rejected left deletion and accepted right deletion.

## 10. Optimal Java code solution

Replace the supplied `Result` class with the class below. Put its imports with the starter imports and retain the supplied driver.

```java
class Result {
    public static int palindromeIndex(String s) {
        int left = 0;
        int right = s.length() - 1;
        while (left < right && s.charAt(left) == s.charAt(right)) {
            left++;
            right--;
        }
        if (left >= right) {
            return -1;
        }
        if (isPalindrome(s, left + 1, right)) {
            return left;
        }
        return isPalindrome(s, left, right - 1) ? right : -1;
    }

    private static boolean isPalindrome(String s, int left, int right) {
        while (left < right) {
            if (s.charAt(left++) != s.charAt(right--)) {
                return false;
            }
        }
        return true;
    }
}
```

## 11. Code walkthrough

- The outer loop stops immediately on the first differing mirrored pair.
- The helper needs no skip bookkeeping because each candidate excludes an endpoint of the unresolved range.
- The implementation chooses left first when both work.

## 12. Detailed dry run

### Input

```text
1
abbca
```

### Initial state

The pointers begin at indices 0 and 4.

### Step-by-step execution

| Step | Current element/state | Operation | Updated state | Result |
|---:|---|---|---|---|
| 1 | Indices 0 and 4 | Both contain a | Advance to 1 and 3 | Match |
| 2 | Indices 1 and 3 | b differs from c | Unresolved bbc | Try a deletion |
| 3 | Delete index 1 conceptually | Range bc is unequal | Reject left | — |
| 4 | Delete index 3 conceptually | Range bb is symmetric | Original becomes abba | Return 3 |

### Final output

```text
3
```

## 13. Proof of correctness

Matching outer pairs need no change if either endpoint deletion leaves a palindromic interior. Conversely, deleting strictly inside the mismatching boundaries keeps both unequal endpoints opposite one another. For a successful deletion at position i left of the mismatch, the shifted characters from i+1 through left must each equal the old mirrored partner of their preceding position. Those preceding positions were matching, so s[i] through s[left] are equal. Deleting left therefore has the same effect as deleting i. The right case is symmetric. Thus some valid boundary check succeeds whenever a deletion exists, and each returned candidate has been verified.

## 14. Time and space complexity analysis

### Time complexity

The initial scan and at most two symmetry checks each cost O(n).

### Space complexity

Only pointers and scalar values are used, O(1) auxiliary space.

### Approach comparison

| Approach | Time | Auxiliary space | Trade-off |
|---|---|---|---|
| Baseline | O(n²) | O(n) | Independent exhaustive validator |
| Virtual index deletion | O(n²) | O(1) | No new strings, repeated scans |
| Recommended | O(n) | O(1) | Two candidate checks after the first mismatch |

## 15. Edge cases and boundary conditions

- One character is already a palindrome.
- An end character can be the only valid deletion.
- When both endpoints work either answer is allowed.

## 16. Test cases and expected results

The fixtures below ran locally on all three Java runtimes. Input and output cells preserve line order.

| Test case | Input | Expected output | Purpose | Verification |
|---|---|---|---|---|
| TC01 | 3<br>aaab<br>baa<br>aaa | 3<br>0<br>-1 | Official sample | TESTED |
| TC02 | 1<br>x | -1 | Single character | TESTED |
| TC03 | 1<br>abca | 1 | Either index works; implementation chooses left | TESTED |
| TC04 | 1<br>abc | -1 | No valid single deletion | TESTED |
| TC05 | 1<br>abbca | 3 | Detailed dry run | TESTED |
| TC06 | Maximum-length deletion at final index (generated) | 100004 | Maximum-length deletion at final index | TESTED |

## 17. Common mistakes and interview pitfalls

- Returning an index for an already palindromic input breaks the explicit rule.
- Greedily deleting the first matching-looking endpoint without checking the interior can fail.
- Reporting one-based indices shifts the required result.

## 18. Interview follow-up questions and answers

- **Why not test every skip position?** Only two representative boundary deletions can matter after the first mismatch.
- **What if up to two deletions were allowed?** Branch on both endpoints at each mismatch while tracking the remaining budget.
- **Does the algorithm support streamed input?** The method needs access to both ends, so a simple forward-only stream would need buffering.

## 19. Key takeaways and revision notes

Find the first mismatch, then verify both endpoint deletions without copying the string.

- Time O(n).
- Auxiliary space O(1).

## 20. References and validation status

- Official specification and Java starter. [HackerRank — Palindrome Index](https://www.hackerrank.com/challenges/palindrome-index/problem)
- **VERIFIED**. The public statement and Java submission contract agree for the implemented behavior.
- **COMPILED**. JDK 17 compiled the code in Java 8 and Java 17 release modes.
- **TESTED**. 1 official sample or worked-example fixture(s), 3 additional fixture(s), the dry run and 1 stress or numeric-width fixture(s) passed on each of Java 8, 17 and 21.
- **DIFFERENTIAL_TESTED**. 100 generated comparisons passed on each JVM with seed 1729. The reference used independent removal of every index with validation against the entire palindrome.
- HackerRank acceptance **UNVERIFIED**. No platform submission was made.
