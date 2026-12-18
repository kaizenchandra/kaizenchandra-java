# Problem 113: Highest Value Palindrome

## 1. Problem overview

| Attribute | Details |
|---|---|
| Problem number | 113 |
| Platform | HackerRank |
| Problem title | Highest Value Palindrome |
| Difficulty | Medium |
| Category | Greedy |
| Primary pattern | Minimum repair then lexicographic upgrades |
| Secondary patterns | Two pointers, budget accounting |
| Data structures | Mutable char array, Boolean pair markers |
| Programming language | Java |
| Java compatibility | Java 17 target, tested on Java 8, 17 and 21 |
| Optimal time complexity | O(n) |
| Auxiliary space complexity | O(n) |
| Problem URL | [Official challenge](https://www.hackerrank.com/challenges/richie-rich/problem) |
| Verification status | Verified |

## 2. Problem statement

Replace at most k digits of an n-digit string to make the largest possible palindrome of the same length. Leading zeroes are allowed and part of the string. Return -1 if no palindrome can be made.

## 3. Constraints

Length n is 1–100,000 and k is 0–100,000. Every character is a decimal digit. Keep the representation as text because the full value can far exceed numeric types.

## 4. Input and output format

### Input format

Read n and k, then the digit string.

### Output format

Return the highest-value palindrome as a string or -1 if impossible.

### Function signature

```java
public static String highestValuePalindrome(String s, int n, int k)
```

### Sample input

Official sample.

```text
4 1
3943
```

### Sample output

```text
3993
```

### Sample explanation

3943 has one mismatched pair, 9 and 4. Spending the only change on the 4 yields 3993.

## 5. Interview explanation

I separate mandatory repairs from optional improvements. A mismatched mirrored pair needs one change, so I repair every such pair to its larger digit and mark which pairs were repaired. If I cannot afford these repairs, there is no valid answer. Then I scan pairs from the outside in, because an earlier digit dominates all choices farther inside. An unmatched original pair can become 99 using two total replacements, so if I already reserved one it costs one additional change. A matching pair generally costs two. When the pair is already 99 it needs nothing. I spend any final unused change on the middle digit if the length is odd. The result remains a string so leading zeros survive. Both passes and the final copy are linear in the string length.

## 6. Algorithmic intuition and pattern recognition

The minimum valid budget is determined pair-by-pair. After reserving that feasible baseline, choices for earlier pairs dominate all later improvements in fixed-length decimal order.

## 7. Approach 1 — Brute-force solution

### Intuition

Enumerate palindromes of length n and measure Hamming distance from the input.

### Algorithm

1. Enumerate all possible left halves including a middle digit if present.
2. Mirror each half into a palindrome.
3. Keep the largest affordable candidate.

### Pseudocode

```text
for all digit prefixes of length ceil(n/2):
    candidate = mirror(prefix)
    if HammingDistance(candidate, s) <= k: maximize candidate
```

### Complexity

Time O(n·10^ceil(n/2)). Auxiliary space O(n).

### Limitations

Only suitable for short strings in an independent test oracle.

## 8. Approach 2 — Improved solution

Count mismatches, then scan once more from the outside, using the original digits to compute baseline and upgrade cost directly.

Time O(n). Auxiliary space O(n). This equivalent variant avoids a Boolean marker array if it retains the original string for comparison. The explicit repair flags map directly to the budget explanation.

## 9. Approach 3 — Optimal solution

### 9.1 Core insight

For each pair, the best minimum-cost digit is its larger original digit. Any strictly better choice needs the same cost as choosing 9.

### 9.2 Algorithm

1. Repair mismatches and reserve one change per repaired pair.
2. If a mismatch has no budget left, return -1.
3. From outermost to innermost upgrade affordable pairs to 99 using their marginal costs.
4. Upgrade the center to 9 when there is spare budget.

### 9.3 Data structure selection

The char array supports in-place symmetric edits. The repair flags record where one unit of the total cost has already been reserved.

### 9.4 Pseudocode

```text
for mirror pairs:
    if unequal: spend one and set both to max; mark repaired
for pairs from the left:
    cost = 1 if repaired else 2
    if digit != 9 and budget >= cost: set both to 9 and spend cost
if odd length and budget remains: set center to 9
```

### 9.5 Algorithm visualization

Section 12 traces mandatory repairs, then prioritization of the earliest affordable upgrade.

## 10. Optimal Java code solution

Replace the supplied `Result` class with the class below. Put its imports with the starter imports and retain the supplied driver.

```java
class Result {
    public static String highestValuePalindrome(String s, int n, int k) {
        char[] digits = s.toCharArray();
        boolean[] repaired = new boolean[n / 2];

        for (int left = 0; left < n / 2; left++) {
            int right = n - 1 - left;
            if (digits[left] != digits[right]) {
                if (k == 0) {
                    return "-1";
                }
                digits[left] = digits[right] = (char) Math.max(digits[left], digits[right]);
                repaired[left] = true;
                k--;
            }
        }

        for (int left = 0; left < n / 2; left++) {
            int cost = repaired[left] ? 1 : 2;
            if (digits[left] != '9' && k >= cost) {
                digits[left] = digits[n - 1 - left] = '9';
                k -= cost;
            }
        }
        if ((n & 1) == 1 && k > 0) {
            digits[n / 2] = '9';
        }
        return new String(digits);
    }
}
```

## 11. Code walkthrough

- Failure is checked before taking each mandatory replacement.
- The second pass uses the price above the reserved baseline rather than counting provisional edits again.
- The center has no partner and can be changed independently with one spare unit.

## 12. Detailed dry run

### Input

```text
5 3
12031
```

### Initial state

The original digits are 1, 2, 0, 3, 1. Three changes are available.

### Step-by-step execution

| Step | Current element/state | Operation | Updated state | Result |
|---:|---|---|---|---|
| 1 | Outer pair 1,1 | Keep the matching pair | 12031, budget 3 | Baseline unchanged |
| 2 | Inner pair 2,3 | Repair to 3,3 | 13031, budget 2 | Inner repaired |
| 3 | Outer upgrade | Spend two on 9,9 | 93039, budget 0 | Earliest digit maximized |
| 4 | Inner and center | No remaining upgrade budget | 93039 | Final |

### Final output

```text
93039
```

## 13. Proof of correctness

Any palindrome replaces at least one position per mismatched pair, and the repair pass meets that lower bound. If a pair is upgraded beyond its minimum-cost larger original digit, the extra cost is one for a repaired pair and two for a matching pair. Any such upgrade can therefore choose 9 at the same cost. Given the earlier fixed digits and reserved later repairs, the greatest affordable current digit leads to a lexicographically maximal continuation. Greedy choice from outermost inward is correct by fixing the first differing left-half digit. The middle is the last significant unresolved choice.

## 14. Time and space complexity analysis

### Time complexity

Let n be the digit count. Both pair passes and result construction are O(n), including conversion to and from char[].

### Space complexity

The editable digits and repair flags occupy O(n) auxiliary memory. The returned string is O(n) output.

### Approach comparison

| Approach | Time | Auxiliary space | Trade-off |
|---|---|---|---|
| Baseline | O(n·10^ceil(n/2)) | O(n) | Exact budget check against all candidates |
| Count and use original digits | O(n) | O(n) | Computes costs from immutable input |
| Recommended | O(n) | O(n) | Preserves feasibility and maximizes the earliest digit |

## 15. Edge cases and boundary conditions

- With zero budget only an existing palindrome succeeds.
- An odd palindrome can use one spare change at the center.
- A pair containing one existing 9 reaches 99 during mandatory repair.

## 16. Test cases and expected results

The fixtures below ran locally on all three Java runtimes. Input and output cells preserve line order.

| Test case | Input | Expected output | Purpose | Verification |
|---|---|---|---|---|
| TC01 | 4 1<br>3943 | 3993 | Official sample | TESTED |
| TC02 | 6 3<br>092282 | 992299 | Official sample | TESTED |
| TC03 | 4 1<br>0011 | -1 | Official sample | TESTED |
| TC04 | 1 1<br>4 | 9 | Singleton with available budget | TESTED |
| TC05 | 4 0<br>0110 | 0110 | Existing palindrome with zero budget | TESTED |
| TC06 | 5 3<br>12031 | 93039 | Detailed dry run | TESTED |
| TC07 | Full-length upgrade (generated) | 999999999999999999999999… (100000 characters) | Full-length upgrade | TESTED |

## 17. Common mistakes and interview pitfalls

- Spending on upgrades before reserving mandatory changes can make a feasible case fail.
- Charging two more changes on an already repaired pair underuses the budget.
- Converting to an integer loses leading zeroes and overflows at realistic lengths.

## 18. Interview follow-up questions and answers

- **How can the Boolean array be removed?** Compare the original mirrored digits while evaluating the upgrade pass.
- **What changes if replacing each index has a different cost?** Compute the cheapest baseline and incremental cost for each possible digit at each pair, then pick the largest affordable digit while preserving remaining minimum costs.
- **What if exactly k positions must differ?** Track attainable remaining costs instead of reserving only the minimum.

## 19. Key takeaways and revision notes

Reserve feasibility first. Spend optional budget where the earliest output digit benefits most.

- Time O(n).
- Auxiliary space O(n).

## 20. References and validation status

- Official specification and Java starter. [HackerRank — Highest Value Palindrome](https://www.hackerrank.com/challenges/richie-rich/problem)
- **VERIFIED**. The public statement and Java submission contract agree for the implemented behavior.
- **COMPILED**. JDK 17 compiled the code in Java 8 and Java 17 release modes.
- **TESTED**. 3 official sample fixture(s), 2 additional fixture(s), the dry run and 1 stress or numeric-width fixture(s) passed on each of Java 8, 17 and 21.
- **DIFFERENTIAL_TESTED**. 100 generated comparisons passed on each JVM with seed 1729. The reference used descending exhaustive palindrome generation and Hamming-distance checking.
- HackerRank acceptance **UNVERIFIED**. No platform submission was made.
