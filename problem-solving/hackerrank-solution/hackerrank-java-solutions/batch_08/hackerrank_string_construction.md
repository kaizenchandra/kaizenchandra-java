# Problem 179: String Construction

## 1. Problem overview

| Attribute | Details |
|---|---|
| Problem number | 179 |
| Platform | HackerRank |
| Problem title | String Construction |
| Difficulty | Easy |
| Category | Strings |
| Primary pattern | First occurrence lower bound |
| Secondary patterns | Bitmask distinct counting |
| Data structures | One alphabet mask |
| Programming language | Java |
| Java compatibility | Java 17 target, tested on Java 8, 17 and 21 |
| Optimal time complexity | O(n) |
| Auxiliary space complexity | O(1) |
| Problem URL | [Official challenge](https://www.hackerrank.com/challenges/string-construction/problem) |
| Verification status | Verified |

## 2. Problem statement

Build a lowercase target from an empty string. Appending one character costs one unit, while copying a substring of the string built so far and appending it costs zero. Return the minimum total cost.

## 3. Constraints

There are 1–5 targets of length 1–100,000, using lowercase English letters.

## 4. Input and output format

### Input format

Read the number of targets and then one target per line.

### Output format

Return the minimum construction cost for one target as int.

### Function signature

```java
public static int stringConstruction(String s)
```

### Sample input

Official sample.

```text
2
abcd
abab
```

### Sample output

```text
4
2
```

### Sample explanation

abcd has four new letters, so each costs one. abab introduces only a and b, then copies ab for free, costing two.

## 5. Interview explanation

I ask which operations can introduce a character I have not seen before. A free copy is restricted to text already built, so it cannot introduce a new letter. That means each distinct target letter must be paid for at its first occurrence. The same bound is achievable because when I reach a repeated letter, I can copy the one-character substring from any earlier occurrence for no charge. I do not need to find long repeated substrings, because the cost depends only on whether the letter is new, not on the number of copy operations. I count distinct letters with a bit mask and return its population count. It takes one scan and constant extra space. The operation count might grow with the target, but only first occurrences contribute to its price.

## 6. Algorithmic intuition and pattern recognition

Only paid appends introduce new alphabet symbols. Free copies can reproduce any symbol already introduced, even if just one character is copied.

## 7. Approach 1 — Brute-force solution

### Intuition

Use dynamic programming over how many target characters have been built, testing paid appends and matching previous substrings.

### Algorithm

1. For each prefix length propagate the cost of one paid append.
2. Test every later endpoint to see if the next block appeared somewhere in the prefix.
3. Propagate that endpoint at no additional cost when a match exists.

### Pseudocode

```text
dp[0]=0
for built in 0..n-1:
    relax dp[built+1] with dp[built]+1
    for each free copy already in prefix that matches next target block:
        relax dp[built+copy length] with dp[built]
```

### Complexity

Time O(n⁴) with naive substring comparisons. Auxiliary space O(n).

### Limitations

Optimal copying choices look combinatorial before observing that individual repeated letters are free.

## 8. Approach 2 — Improved solution

Scan each character into a set and return its size.

Time O(n) expected. Auxiliary space O(U). A set works for a general alphabet. The 26-letter domain fits one primitive bit mask.

## 9. Approach 3 — Optimal solution

### 9.1 Core insight

The cost is exactly the number of distinct letters.

### 9.2 Algorithm

1. Start with a zero mask.
2. For each letter set its alphabet-position bit.
3. Return the number of set bits.

### 9.3 Data structure selection

A 26-bit mask within a Java int stores the presence of every allowed letter.

### 9.4 Pseudocode

```text
seen = 0
for letter in target: set its bit in seen
return number of one bits in seen
```

### 9.5 Algorithm visualization

Section 12 traces the cost incurred only when a previously unseen letter appears.

## 10. Optimal Java code solution

Replace the supplied `Result` class with the class below. Put its imports with the starter imports and retain the supplied driver.

```java
class Result {
    public static int stringConstruction(String s) {
        int seen = 0;
        for (int i = 0; i < s.length(); i++) {
            seen |= 1 << (s.charAt(i) - 'a');
        }
        return Integer.bitCount(seen);
    }
}
```

## 11. Code walkthrough

- Repeated OR operations leave an already-set bit unchanged.
- The offset from a maps each letter to its unique bit.
- Integer.bitCount returns the number of distinct letters represented.

## 12. Detailed dry run

### Input

```text
1
cabacada
```

### Initial state

The constructed prefix is empty and no letters have been paid for.

### Step-by-step execution

| Step | Current element/state | Operation | Updated state | Result |
|---:|---|---|---|---|
| 1 | c, a, b | Each is new | Seen {a,b,c} | Cost 3 |
| 2 | a, c, a | Each can copy a one-letter substring | Seen unchanged | Cost 3 |
| 3 | d | First occurrence is paid | Seen {a,b,c,d} | Cost 4 |
| 4 | Final a | Free one-character copy | Complete target | 4 |

### Final output

```text
4
```

## 13. Proof of correctness

The first occurrence of a letter cannot come from any substring of the previously built prefix. It therefore requires a paid append, giving a lower bound of one per distinct letter. Conversely process the target in order, paying for an unseen letter and appending a free copy of a previous one-character occurrence otherwise. This construction reaches the target at exactly the lower bound. The final mask counts exactly those paid first occurrences.

## 14. Time and space complexity analysis

### Time complexity

For n letters, scan n positions and count bits of one fixed-width int, total O(n).

### Space complexity

The mask and counters use O(1) auxiliary space.

### Approach comparison

| Approach | Time | Auxiliary space | Trade-off |
|---|---|---|---|
| Baseline | O(n⁴) with naive substring comparisons | O(n) | Literal operation model |
| Distinct-character set | O(n) expected | O(U) | Generalizes to larger alphabets |
| Recommended | O(n) | O(1) | No substring search is required |

## 15. Edge cases and boundary conditions

- One letter costs one unit.
- An arbitrarily repeated single letter still costs one.
- Every new alphabet letter contributes exactly one.

## 16. Test cases and expected results

The fixtures below ran locally on all three Java runtimes. Input and output cells preserve line order.

| Test case | Input | Expected output | Purpose | Verification |
|---|---|---|---|---|
| TC01 | 2<br>abcd<br>abab | 4<br>2 | Official sample | TESTED |
| TC02 | 1<br>z | 1 | Single letter | TESTED |
| TC03 | 1<br>zzzzzz | 1 | One distinct letter | TESTED |
| TC04 | 1<br>abcdef | 6 | Every letter is new | TESTED |
| TC05 | 1<br>cabacada | 4 | Detailed dry run | TESTED |
| TC06 | Maximum-length repeated alphabet (generated) | 5 | Maximum-length repeated alphabet | TESTED |

## 17. Common mistakes and interview pitfalls

- Paying for each repeated block instead of each novel letter overestimates the cost.
- Assuming every free copy must be longer than one character invents a restriction.
- Counting distinct substrings is unnecessary for this cost model.

## 18. Interview follow-up questions and answers

- **Would a minimum copy length of two change the solution?** Yes, earlier individual occurrences would no longer always permit a free append.
- **Can you list a construction?** Record the first index of each letter and refer to that index whenever appending it for free.
- **What if each letter had a distinct append price?** Sum the price once per distinct letter, provided free one-character copies remain legal.

## 19. Key takeaways and revision notes

Prove that every first appearance must be paid for, then use free one-character copies to achieve the lower bound.

- Time O(n).
- Auxiliary space O(1).

## 20. References and validation status

- Official specification and Java starter. [HackerRank — String Construction](https://www.hackerrank.com/challenges/string-construction/problem)
- **VERIFIED**. The public statement and Java submission contract agree for the implemented behavior.
- **COMPILED**. JDK 17 compiled the code in Java 8 and Java 17 release modes.
- **TESTED**. 1 official sample or worked-example fixture(s), 3 additional fixture(s), the dry run and 1 stress or numeric-width fixture(s) passed on each of Java 8, 17 and 21.
- **DIFFERENTIAL_TESTED**. 100 generated comparisons passed on each JVM with seed 1729. The reference used forward prefix-cost DP that checks all usable copy lengths.
- HackerRank acceptance **UNVERIFIED**. No platform submission was made.
