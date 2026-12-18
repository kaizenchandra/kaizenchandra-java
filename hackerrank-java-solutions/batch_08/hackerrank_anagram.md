# Problem 177: Anagram

## 1. Problem overview

| Attribute | Details |
|---|---|
| Problem number | 177 |
| Platform | HackerRank |
| Problem title | Anagram |
| Difficulty | Easy |
| Category | Hashing |
| Primary pattern | Frequency surplus |
| Secondary patterns | Anagram matching and replacements |
| Data structures | Signed balance array for 26 letters |
| Programming language | Java |
| Java compatibility | Java 17 target, tested on Java 8, 17 and 21 |
| Optimal time complexity | O(n) |
| Auxiliary space complexity | O(1) |
| Problem URL | [Official challenge](https://www.hackerrank.com/challenges/anagram/problem) |
| Verification status | Verified |

## 2. Problem statement

Split the input into equal left and right halves. Find the fewest characters to replace in the first half so that its letters can be rearranged to equal the second half. Odd-length inputs return −1.

## 3. Constraints

There are 1–100 queries, each containing 1–10,000 lowercase English letters. The alphabet is fixed.

## 4. Input and output format

### Input format

Read q followed by q strings.

### Output format

Return the minimum replacement count or −1 for odd length.

### Function signature

```java
public static int anagram(String s)
```

### Sample input

Official sample.

```text
6
aaabbb
ab
abc
mnop
xyyx
xaxbbbxx
```

### Sample output

```text
3
1
-1
2
0
1
```

### Sample explanation

aaabbb has fully disjoint halves, requiring three replacements. ab requires one, abc cannot be split evenly, mnop requires two, xyyx needs none, and xaxbbbxx needs one.

## 5. Interview explanation

Anagrams depend on counts rather than on the order of letters. I first reject an odd total length, because substitutions cannot change the size of a half. Then I count the first half positively and the second half negatively in one array. A positive entry is a letter that occurs too often in the first half. Each such excess copy must be replaced. Because the halves have equal size, the total surplus exactly equals the total deficit, and every surplus character can be changed into one missing character. So summing positive entries gives both a lower bound and a construction that meets it. I scan the string once and use constant storage for the alphabet. For a quick check, if the two halves use entirely different letters, the surplus sum equals their common length.

## 6. Algorithmic intuition and pattern recognition

Match the copies already shared by the halves. Every unmatched copy on one side can be converted to any unmatched value needed on that side.

## 7. Approach 1 — Brute-force solution

### Intuition

For each character in the first half, look for an unused equal character in the second half.

### Algorithm

1. Reject odd lengths.
2. Search the second half for each first-half letter and mark used positions.
3. Count first-half characters without a partner.

### Pseudocode

```text
for x in first half:
    if unused x exists in second half: mark its position
    else: edits++
```

### Complexity

Time O(n²). Auxiliary space O(n).

### Limitations

Repeated searching can revisit nearly all positions for each letter.

## 8. Approach 2 — Improved solution

Sort both halves and use two pointers to count equal values.

Time O(n log n). Auxiliary space O(n). Sorting generalizes to a wider alphabet, but the fixed alphabet makes direct counts cheaper.

## 9. Approach 3 — Optimal solution

### 9.1 Core insight

The minimum changes equal the first half's total positive frequency surplus.

### 9.2 Algorithm

1. Reject odd total length.
2. Count the first half up and the second half down.
3. Add positive entries in the resulting balance table.
4. Return their sum.

### 9.3 Data structure selection

Index a letter by its offset from a. One counter table represents the difference of both frequency vectors.

### 9.4 Pseudocode

```text
if n odd: return -1
for i in first half:
    balance[s[i]]++
    balance[s[i+n/2]]--
return sum of positive balances
```

### 9.5 Algorithm visualization

Section 12 traces how a first-half surplus is balanced by two distinct deficits.

## 10. Optimal Java code solution

Replace the supplied `Result` class with the class below. Put its imports with the starter imports and retain the supplied driver.

```java
class Result {
    public static int anagram(String s) {
        if ((s.length() & 1) != 0) {
            return -1;
        }
        int half = s.length() / 2;
        int[] balance = new int[26];
        for (int i = 0; i < half; i++) {
            balance[s.charAt(i) - 'a']++;
            balance[s.charAt(i + half) - 'a']--;
        }
        int edits = 0;
        for (int delta : balance) {
            edits += Math.max(0, delta);
        }
        return edits;
    }
}
```

## 11. Code walkthrough

- Both halves are updated in one loop, with the second index shifted by half.
- Positive deltas are paid-for edits; negative deltas specify the recipients.
- Summing absolute values without dividing by two would count every edit twice.

## 12. Detailed dry run

### Input

```text
1
aabcbccd
```

### Initial state

The halves are aabc and bccd. All balances start zero.

### Step-by-step execution

| Step | Current element/state | Operation | Updated state | Result |
|---:|---|---|---|---|
| 1 | Compare counts of a | First 2, second 0 | Balance +2 | Two copies need reassignment |
| 2 | Compare counts of b | Each half has one | Balance 0 | No edit |
| 3 | Compare c and d | Balances −1 and −1 | Two missing copies altogether | Deficit 2 |
| 4 | Apply replacements | Change the two a copies to c and d | Both halves have the same multiset | 2 |

### Final output

```text
2
```

## 13. Proof of correctness

For each letter with positive balance, at least its surplus copies must change because the target half has fewer of that letter. One replacement removes only one surplus copy, so their sum is a lower bound. The total balance is zero because both halves have the same length. Therefore each surplus copy can be reassigned to a deficit, with exactly one replacement per surplus copy. This meets the lower bound and proves the result.

## 14. Time and space complexity analysis

### Time complexity

For n characters, counting takes O(n) and scanning the 26 counters takes constant time.

### Space complexity

The fixed alphabet table uses O(1) auxiliary space.

### Approach comparison

| Approach | Time | Auxiliary space | Trade-off |
|---|---|---|---|
| Baseline | O(n²) | O(n) | Simple independent matching oracle |
| Sorted letter multisets | O(n log n) | O(n) | Avoids a bounded counter table |
| Recommended | O(n) | O(1) | Exact edit count without arranging the letters |

## 15. Edge cases and boundary conditions

- A single-character input is impossible.
- Anagram halves already require zero changes.
- Disjoint equal-sized halves require changing every first-half letter.

## 16. Test cases and expected results

The fixtures below ran locally on all three Java runtimes. Input and output cells preserve line order.

| Test case | Input | Expected output | Purpose | Verification |
|---|---|---|---|---|
| TC01 | 6<br>aaabbb<br>ab<br>abc<br>mnop<br>xyyx<br>xaxbbbxx | 3<br>1<br>-1<br>2<br>0<br>1 | Official sample | TESTED |
| TC02 | 1<br>a | -1 | Minimum odd length | TESTED |
| TC03 | 1<br>abba | 0 | Identical letter multiset in another order | TESTED |
| TC04 | 1<br>mmnn | 2 | Two totally disjoint halves | TESTED |
| TC05 | 1<br>aabcbccd | 2 | Detailed dry run | TESTED |
| TC06 | Maximum-length disjoint halves (generated) | 5000 | Maximum-length disjoint halves | TESTED |

## 17. Common mistakes and interview pitfalls

- Comparing aligned indices overcounts differences that rearrangement fixes.
- Summing both positive and negative magnitudes doubles the answer.
- Splitting odd-length strings with integer division silently ignores a character.

## 18. Interview follow-up questions and answers

- **How would a large Unicode alphabet affect storage?** Count code points in a map keyed by character.
- **Could you return example edits?** Collect first-half positions from surplus groups and assign them to needed letters.
- **What if adjacent swaps were the only allowed action?** Swaps preserve frequencies and order costs matter; this formula would no longer measure the operations.

## 19. Key takeaways and revision notes

Anagram equality is equality of counts. Change exactly the excess copies to the missing copies.

- Time O(n).
- Auxiliary space O(1).

## 20. References and validation status

- Official specification and Java starter. [HackerRank — Anagram](https://www.hackerrank.com/challenges/anagram/problem)
- **VERIFIED**. The public statement and Java submission contract agree for the implemented behavior.
- **COMPILED**. JDK 17 compiled the code in Java 8 and Java 17 release modes.
- **TESTED**. 1 official sample or worked-example fixture(s), 3 additional fixture(s), the dry run and 1 stress or numeric-width fixture(s) passed on each of Java 8, 17 and 21.
- **DIFFERENTIAL_TESTED**. 100 generated comparisons passed on each JVM with seed 1729. The reference used matching individual unused letters in the second half.
- HackerRank acceptance **UNVERIFIED**. No platform submission was made.
