# Problem 31: Abbreviation

## 1. Problem overview

| Attribute | Details |
|---|---|
| Problem number | 31 |
| Platform | HackerRank |
| Problem title | Abbreviation |
| Difficulty | Medium |
| Category | Dynamic programming |
| Primary pattern | Prefix reachability |
| Secondary patterns | Case-aware subsequence |
| Data structures | Boolean DP row |
| Programming language | Java |
| Java compatibility | Java 17 target. Execution checked on Java 8, 17 and 21. |
| Optimal time complexity | O(nm) |
| Auxiliary space complexity | O(m) |
| Problem URL | [Official HackerRank challenge](https://www.hackerrank.com/challenges/abbr/problem) |
| Verification status | Verified |

## 2. Problem statement

Transform a into uppercase target b by capitalizing selected lowercase letters and deleting all other lowercase letters. Original uppercase letters must be kept in order. Return whether the transformation exists.

## 3. Constraints

- 1 ≤ q ≤ 10.
- 1 ≤ n,m ≤ 1,000.
- a contains ASCII letters in either case, b contains uppercase ASCII letters.

Deleting only lowercase characters makes this stricter than an ordinary subsequence check. A boolean table of prefix pairs suffices, and a single rolling row fits easily.

## 4. Input and output format

### Input format

Read q followed by two lines per case, a then b.

### Output format

Return uppercase YES or NO for each case.

### Function signature


```java
public static String abbreviation(String a, String b)
```

The first official example is shown below.

### Sample input


```text
1
daBcd
ABC
```

### Sample output


```text
YES
```

### Sample explanation

Delete the two outer d letters and capitalize a and c. The original uppercase B stays in the middle.

## 5. Interview explanation

I need to account for both options on a lowercase source character: keep it in uppercase if it matches the next target character, or delete it. An uppercase source character has only the keep option. A greedy subsequence scan can make the wrong match because an uppercase character later may need that target position. I track whether a processed source prefix can produce each target prefix. The transitions read the previous row at the same column when deleting and at the previous column when keeping. I visit columns from right to left so both old states are still available. This uses O(m) space and O(nm) time. Even after matching the whole target, any remaining uppercase source must still be handled. That final-column check matters when I matched the target early but the remaining source includes an uppercase character that cannot be deleted.

## 6. Algorithmic intuition and pattern recognition

When several valid partial matches can lead to different futures, retain all reachable prefix lengths. Here deletions depend on the source character’s case.

## 7. Approach 1 — Brute-force solution

### Intuition

Recursively try both choices for each lowercase character.

### Algorithm

1. At each lowercase character, branch on deletion or matching its uppercase form.
2. At uppercase characters require an exact target match.
3. Accept only if both strings are fully processed.

### Pseudocode


```text
search(i,j):
    if i == n: return j == m
    try keeping if next target equals uppercase(a[i])
    also try skipping when a[i] is lowercase
```

### Complexity

- Time O(2ⁿ) upper bound.
- Auxiliary space O(n).

### Limitations

Repeated prefix states and exponential branching.

## 8. Approach 2 — Improved solution

Build all DP[i][j] states in O(nm) time and space. The table permits tracing which lowercase letters were dropped or capitalized.

## 9. Approach 3 — Optimal solution

### 9.1 Core insight

The same-column and previous-column predecessors both come from the old source row.

### 9.2 Algorithm

1. Set only reachable[0] initially true.
2. For each source character, scan target columns descending.
3. Keep the old same-column value only for lowercase deletion, or use the old previous-column value on a case-adjusted match.
4. Update column zero and return the final column.

### 9.3 Data structure selection

One boolean array stores prefix reachability, and reverse iteration preserves the previous row’s needed cells.

### 9.4 Pseudocode


```text
reachable[0] = true
for source c:
    for j from m down to 1:
        reachable[j] = (lowercase(c) and reachable[j]) or (upper(c) == b[j-1] and reachable[j-1])
    reachable[0] &= lowercase(c)
return reachable[m]
```

### 9.5 Algorithm visualization

The state transitions are shown in the dry-run table in section 12.

## 10. Optimal Java code solution

Replace the starter `Result` class with this class. Keep the supplied `Solution` driver. 


```java
class Result {
    public static String abbreviation(String a, String b) {
        if (b.length() > a.length()) {
            return "NO";
        }
        boolean[] reachable = new boolean[b.length() + 1];
        reachable[0] = true;
        for (int i = 0; i < a.length(); i++) {
            char source = a.charAt(i);
            boolean canDelete = source >= 'a' && source <= 'z';
            char upper = Character.toUpperCase(source);
            for (int j = b.length(); j >= 1; j--) {
                reachable[j] = (canDelete && reachable[j])
                        || (upper == b.charAt(j - 1) && reachable[j - 1]);
            }
            reachable[0] &= canDelete;
        }
        return reachable[b.length()] ? "YES" : "NO";
    }
}
```

## 11. Code walkthrough

A source uppercase can never leave column zero reachable. Descending iteration prevents one character from matching multiple target positions during the same row.

## 12. Detailed dry run

### Input


```text
1
daBcd
ABC
```

### Initial state

Reachable target prefixes initially contain only the empty string.

### Step-by-step execution

| Source processed | Reachable target prefixes | Reason |
|---|---|---|
| d | empty | Delete d |
| da | empty, A | Delete or capitalize a |
| daB | AB | B must be kept |
| daBc | AB, ABC | Delete or capitalize c |
| daBcd | AB, ABC | Delete the final d |

### Final output


```text
YES
```

## 13. Proof of correctness

For the empty source only the empty target is reachable. For any nonempty source prefix, its last character is either deleted, which is allowed only for lowercase, or kept as the last target character after any legal capitalization. These disjoint cases are exhaustive and match the two transitions. The previous row values remain available in the descending scan, so the recurrence is evaluated exactly. The final state decides whether all source characters can legally yield the target.

## 14. Time and space complexity analysis

Let n = a.length() and m = b.length().

### Time complexity

The main loop evaluates nm boolean states. It can return immediately when m > n.

### Space complexity

The row uses m + 1 Booleans stored as primitives. No recursion or substring allocations are needed.

### Approach comparison

| Approach | Time complexity | Auxiliary space | Advantages | Limitations |
|---|---|---|---|---|
| Baseline | O(2ⁿ) upper bound | O(n) | Mirrors allowed operations | Repeated prefix states and exponential branching. |
| Full prefix table | O(nm) | O(nm) | Can reconstruct decisions | Stores rows no longer needed for the boolean answer |
| Recommended | O(nm) | O(m) | Avoids quadratic table storage | Does not retain a transformation witness |

## 15. Edge cases and boundary conditions

- An exact uppercase match succeeds.
- An extra original uppercase letter can make an otherwise matching target impossible.
- Lowercase letters can all be discarded only when the target permits it.
- Matching must preserve source order.

## 16. Test cases and expected results

A slash in the input or output column separates lines. Every listed case was executed locally through the official HackerRank Java 8 starter driver. Additional examples were independently derived before execution.

| Test case | Input | Expected output | Purpose | Verification |
|---|---|---|---|---|
| TC01 | `1 / daBcd / ABC` | `YES` | Official sample 1 | TESTED |
| TC02 | `1 / ABC / ABC` | `YES` | Exact uppercase match | TESTED |
| TC03 | `1 / a / AA` | `NO` | Target too long | TESTED |
| TC04 | `1 / aBA / AB` | `NO` | Cannot discard uppercase | TESTED |
| TC05 | `1 / aA / A` | `YES` | Use the late required match | TESTED |

## 17. Common mistakes and interview pitfalls

- Do not delete uppercase source letters.
- Iterating left to right can reuse one source character.
- Update the empty-target state on each incoming uppercase.

## 18. Interview follow-up questions and answers

- Can you reconstruct the edits? Keep choices for a full DP table and traceback.
- Would simple case-insensitive subsequence checking suffice? It would wrongly accept deletions of required uppercase letters.
- What about less memory with very long ASCII strings? Bitsets can pack reachable prefix states into words.

## 19. Key takeaways and revision notes

Track all reachable target prefixes and let only lowercase characters remain in the same column. Time O(nm), auxiliary space O(m).

## 20. References and validation status

- Specification **VERIFIED**. The canonical challenge page supplies the statement, constraints, samples, and Java 8 starter. [HackerRank challenge](https://www.hackerrank.com/challenges/abbr/problem).
- Java **COMPILED**. JDK 17 built the Java solution and its execution driver with both `--release 8` and `--release 17`. The Java 8 build ran on JDK 8. The Java 17 build ran on JDK 17 and JDK 21.
- Official samples **TESTED**. 1 official sample input/output sets passed.
- Additional cases **TESTED**. 4 table cases and the dry run passed. 1 stress cases passed.
- Differential testing **DIFFERENTIAL_TESTED**. 100 generated stdin cases matched an independent reference using seed 1729. Reference method — Enumerate every allowed transformation by choosing lowercase deletions.
- HackerRank submission **UNVERIFIED**. No submission was made.
