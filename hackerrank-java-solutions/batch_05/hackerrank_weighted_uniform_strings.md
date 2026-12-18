# Problem 108: Weighted Uniform Strings

## 1. Problem overview

| Attribute | Details |
|---|---|
| Problem number | 108 |
| Platform | HackerRank |
| Problem title | Weighted Uniform Strings |
| Difficulty | Easy |
| Category | Strings |
| Primary pattern | Run-length accumulation and membership |
| Secondary patterns | Direct-address bit set |
| Data structures | BitSet, output list |
| Programming language | Java |
| Java compatibility | Java 17 target, tested on Java 8, 17 and 21 |
| Optimal time complexity | O(n + q) |
| Auxiliary space complexity | O(26n) bits |
| Problem URL | [Official challenge](https://www.hackerrank.com/challenges/weighted-uniform-string/problem) |
| Verification status | Verified |

## 2. Problem statement

Letter weights run from a=1 to z=26. For each positive query weight, decide whether it equals the sum of some contiguous substring made of a single repeated letter.

## 3. Constraints

The statement gives a 100,000 length bound and query values from 1 through 10,000,000. Lowercase ASCII implies a maximum possible substring weight of 26 times the string length.

## 4. Input and output format

### Input format

Read s, then the number q of queries, then one integer per line.

### Output format

Return Yes or No for each query, in order. The driver writes one result per line.

### Function signature

```java
public static List<String> weightedUniformStrings(String s, List<Integer> queries)
```

### Sample input

Official sample.

```text
abccddde
6
1
3
12
5
9
10
```

### Sample output

```text
Yes
Yes
Yes
Yes
No
No
```

### Sample explanation

The runs a, b, cc, ddd and e produce weights 1, 2, 3, 6, 4, 8, 12 and 5. The queried weights 9 and 10 are absent.

## 5. Interview explanation

A uniform substring lies entirely inside one run of the same letter. If a run has length L and its letter has weight w, it contributes w, 2w and so on through Lw. I can generate those weights as I scan: reset the running value whenever the character changes, then add the current letter’s weight and mark it. A bit set fits the upper bound of 26 times the string length and answers queries by index. It also collapses cases where different runs yield the same weight, since only membership matters. Queries beyond the representable run weights are simply absent. For a score like four, a run of two b characters and a single d can both produce it. The bit set keeps one flag for either source. The total work is linear in the text and query counts.

## 6. Algorithmic intuition and pattern recognition

All uniform substrings ending at one position share the same letter. Marking just the longest at each ending position is enough, since every shorter run length appears at an earlier ending in that run.

## 7. Approach 1 — Brute-force solution

### Intuition

Grow substrings from every position until the letter changes, storing every observed weight.

### Algorithm

1. Choose each starting position.
2. Extend while the letter remains the same and add its weight.
3. Mark every weight and answer membership queries.

### Pseudocode

```text
for i in positions:
    weight = 0
    for j from i while s[j] == s[i]:
        weight += value(s[j])
        mark weight
```

### Complexity

Time O(n² + q). Auxiliary space O(26n) bits.

### Limitations

A single uniform string causes quadratic repeated discovery of the same weights.

## 8. Approach 2 — Improved solution

Record the maximum run length per letter. For each query, check if any letter divides it with quotient at most its maximum run length.

Time O(n + 26q). Auxiliary space O(26). This is a practical low-memory alternative. The BitSet version replaces up to 26 divisions per query with direct access.

## 9. Approach 3 — Optimal solution

### 9.1 Core insight

Record each successive multiple inside a run once per occurrence in that scan. The bit set answers membership without searches.

### 9.2 Algorithm

1. Create a bit set sized for the maximum possible weight.
2. Scan s and reset running weight at a character change.
3. Add the current letter weight and mark the result.
4. Map each input query to Yes or No in order.

### 9.3 Data structure selection

BitSet stores presence in packed words. A running char and weight identify the current run.

### 9.4 Pseudocode

```text
for char c in s:
    if c differs from previous: weight = 0
    weight += value(c)
    seen[weight] = true
    previous = c
return membership of queries in seen
```

### 9.5 Algorithm visualization

Section 12 traces how equal-letter extensions add weight and how changing letters resets it.

## 10. Optimal Java code solution

Replace the supplied `Result` class with the class below. Put its imports with the starter imports and retain the supplied driver.

```java
import java.util.*;

class Result {
    public static List<String> weightedUniformStrings(String s, List<Integer> queries) {
        BitSet weights = new BitSet(26 * s.length() + 1);
        char previous = 0;
        int weight = 0;

        for (int i = 0; i < s.length(); i++) {
            char letter = s.charAt(i);
            if (letter != previous) {
                weight = 0;
            }
            weight += letter - 'a' + 1;
            weights.set(weight);
            previous = letter;
        }

        List<String> answer = new ArrayList<>(queries.size());
        for (int query : queries) {
            answer.add(weights.get(query) ? "Yes" : "No");
        }
        return answer;
    }
}
```

## 11. Code walkthrough

- Characters map to weights via letter − 'a' + 1.
- The running value is reset before counting the first character of each run.
- BitSet.get safely returns false for positive queries beyond its allocated words.

## 12. Detailed dry run

### Input

```text
abbbaa
5
2
3
4
6
8
```

### Initial state

No weights are marked. Current weight is zero.

### Step-by-step execution

| Step | Current element/state | Operation | Updated state | Result |
|---:|---|---|---|---|
| 1 | a | Start run and add 1 | Mark 1 | {1} |
| 2 | bbb | Reset on first b, add 2 per b | Mark 2,4,6 | {1,2,4,6} |
| 3 | aa | Reset on first a, add 1 per a | Mark 1,2 again | {1,2,4,6} |
| 4 | Queries | Read the bit for each weight | Present 2,4,6 | Yes, No, Yes, Yes, No |

### Final output

```text
Yes
No
Yes
Yes
No
```

## 13. Proof of correctness

Within a maximal run of letter c, the j-th position has running weight j times value(c), by induction. A uniform substring lies inside one such run and has a length from 1 through that run length. Every possible multiple is therefore marked, and every marked multiple corresponds to a real substring. Bit lookup gives the requested membership result.

## 14. Time and space complexity analysis

### Time complexity

With n characters and q queries, allocated bit storage is linear at fixed alphabet size, and each scan step and membership query costs O(1). Total time is O(n+q).

### Space complexity

The bit set has at most 26n+1 meaningful bits, plus word rounding and constant scalar state. The result list uses O(q) output references.

### Approach comparison

| Approach | Time | Auxiliary space | Trade-off |
|---|---|---|---|
| Baseline | O(n² + q) | O(26n) bits | Enumerates each uniform substring |
| Per-letter run maxima | O(n + 26q) | O(26) | Minimizes memory, checks up to 26 letters |
| Recommended | O(n + q) | O(26n) bits | Constant-time exact membership |

## 15. Edge cases and boundary conditions

- A single z produces weight 26 only.
- The same weight may come from different characters or different runs.
- Large queries beyond 26n yield No without expanding the set.

## 16. Test cases and expected results

The fixtures below ran locally on all three Java runtimes. Input and output cells preserve line order.

| Test case | Input | Expected output | Purpose | Verification |
|---|---|---|---|---|
| TC01 | abccddde<br>6<br>1<br>3<br>12<br>5<br>9<br>10 | Yes<br>Yes<br>Yes<br>Yes<br>No<br>No | Official sample | TESTED |
| TC02 | aaabbbbcccddd<br>5<br>9<br>7<br>8<br>12<br>5 | Yes<br>No<br>Yes<br>Yes<br>No | Official sample | TESTED |
| TC03 | z<br>4<br>26<br>1<br>52<br>10000000 | Yes<br>No<br>No<br>No | One highest-weight letter | TESTED |
| TC04 | aba<br>2<br>2<br>3 | Yes<br>No | Separated equal letters | TESTED |
| TC05 | abbbaa<br>5<br>2<br>3<br>4<br>6<br>8 | Yes<br>No<br>Yes<br>Yes<br>No | Detailed dry run | TESTED |
| TC06 | Maximum string and weights (generated) | Yes<br>No<br>No | Maximum string and weights | TESTED |

## 17. Common mistakes and interview pitfalls

- Combining separated runs can mark nonexistent substrings.
- Keeping only maximal run weights misses valid shorter strings inside each run.
- Returning lowercase yes or no fails the exact output contract.

## 18. Interview follow-up questions and answers

- **What if letter weights were arbitrary and very large?** Use a set of observed weights or per-letter maximum runs instead of indexing a massive bit set.
- **Would a substring count require more information?** A run of length L contributes L−k+1 substrings of length k.
- **Can you answer streamed queries?** Yes, after processing s, query order is arbitrary.

## 19. Key takeaways and revision notes

A uniform substring weight comes from one run. Within a run, every length from one to its full length exists.

- Time O(n + q).
- Auxiliary space O(26n) bits.

## 20. References and validation status

- Official specification and Java starter. [HackerRank — Weighted Uniform Strings](https://www.hackerrank.com/challenges/weighted-uniform-string/problem)
- [Oracle Java 17 BitSet](https://docs.oracle.com/en/java/javase/17/docs/api/java.base/java/util/BitSet.html)
- **VERIFIED**. The public statement and Java submission contract agree for the implemented behavior.
- **COMPILED**. JDK 17 compiled the code in Java 8 and Java 17 release modes.
- **TESTED**. 2 official sample fixture(s), 2 additional fixture(s), the dry run and 1 stress or numeric-width fixture(s) passed on each of Java 8, 17 and 21.
- **DIFFERENTIAL_TESTED**. 100 generated comparisons passed on each JVM with seed 1729. The reference used testing every substring for uniformity and explicitly summing its weights.
- HackerRank acceptance **UNVERIFIED**. No platform submission was made.
