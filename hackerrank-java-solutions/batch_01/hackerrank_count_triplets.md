# Problem 12: Count Triplets

## 1. Problem overview

| Attribute | Details |
|---|---|
| Problem number | 12 |
| Platform | HackerRank |
| Problem title | Count Triplets |
| Difficulty | Medium |
| Category | Hashing |
| Primary pattern | Pending subsequence counts |
| Secondary patterns | Geometric progressions |
| Data structures | Two maps of long counts |
| Programming language | Java |
| Java compatibility | Java 17 target. Execution checked on Java 8, 17 and 21. |
| Optimal time complexity | O(n) expected |
| Auxiliary space complexity | O(n) |
| Problem URL | [Official HackerRank challenge](https://www.hackerrank.com/challenges/count-triplets-1/problem) |
| Verification status | Verified |

## 2. Problem statement

Count index triples i < j < k in which both steps multiply the previous value by the supplied common ratio r. Equal values at different indices are separate choices.

## 3. Constraints

- 1 ≤ n ≤ 100,000.
- 1 ≤ r ≤ 1,000,000,000.
- 1 ≤ arr[i] ≤ 1,000,000,000.

The worst-case count C(100,000,3) exceeds int. A single expected product arr[i] × r fits long, but computing two speculative products is unnecessary.

## 4. Input and output format

### Input format

Read n and r, then n space-separated values.

### Output format

Return a long count.

### Function signature


```java
static long countTriplets(List<Long> arr, long r)
```

The first official example is shown below.

### Sample input


```text
4 2
1 2 2 4
```

### Sample output


```text
2
```

### Sample explanation

For [1,2,2,4] and r = 2, either occurrence of 2 can occupy the middle index.

## 5. Interview explanation

An exhaustive triple loop is too large, and a set would lose the multiplicity of indices. As I scan the array I keep two maps keyed by the next required value. The first counts started subsequences that need a second element. The second counts ordered pairs waiting for their third element. On each value I finish existing pairs, extend existing singles, and then start a new single. That order is important when the ratio is one because the same index must not fill several positions. Each completed triple is counted at its last index. This gives expected linear time and linear worst-case storage. When all elements are the same and the ratio is one, every choice of three positions qualifies. This explains why the result and the pending pair counts use long.

## 6. Algorithmic intuition and pattern recognition

Treat each position as advancing a short subsequence only when its next value matches. Maintaining pending states often turns nested loops into a single left-to-right pass.

## 7. Approach 1 — Brute-force solution

### Intuition

Try every triple of increasing indices.

### Algorithm

1. Choose i, then j after i.
2. If arr[j] is arr[i] × r, try each k after j.
3. Count triples satisfying the second multiplication.

### Pseudocode


```text
for i < j < k:
    if a[j] == a[i] * r and a[k] == a[j] * r: answer++
```

### Complexity

- Time O(n³).
- Auxiliary space O(1).

### Limitations

Even moderate arrays can generate too many triples.

## 8. Approach 2 — Improved solution

Initialize right frequencies and keep left frequencies during a scan. For middle x, remove it from the right side, then multiply left[x/r] by right[x*r] when x is divisible by r. Add x to the left side. This is expected linear time and linear space, with a preliminary input pass.

## 9. Approach 3 — Optimal solution

### 9.1 Core insight

Read pending state before writing state derived from the current index.

### 9.2 Algorithm

1. For current x, add pairs waiting for x to the total.
2. Extend singles waiting for x into pairs waiting for x × r.
3. Record the current x as a single waiting for x × r.

### 9.3 Data structure selection

HashMap<Long,Long> supplies expected constant-time access by required value and preserves large counts.

### 9.4 Pseudocode


```text
for x in arr:
    total += needThird[x]
    needThird[x*r] += needSecond[x]
    needSecond[x*r] += 1
return total
```

### 9.5 Algorithm visualization

The state transitions are shown in the dry-run table in section 12.

## 10. Optimal Java code solution

`countTriplets` and its helpers belong inside the supplied `Solution` class. Put any imports above the class. 


```java
import java.util.HashMap;
import java.util.List;
import java.util.Map;

static long countTriplets(List<Long> arr, long r) {
    Map<Long, Long> needSecond = new HashMap<>();
    Map<Long, Long> needThird = new HashMap<>();
    long total = 0;
    for (long value : arr) {
        total += needThird.getOrDefault(value, 0L);
        long next = value * r;
        long singles = needSecond.getOrDefault(value, 0L);
        if (singles > 0) {
            needThird.merge(next, singles, Long::sum);
        }
        needSecond.merge(next, 1L, Long::sum);
    }
    return total;
}
```

## 11. Code walkthrough

The code skips creating a third-target entry when there is no matching single. The multiplication uses long operands, and merge accumulates all possible prior index choices.

## 12. Detailed dry run

### Input


```text
4 2
1 2 2 4
```

### Initial state

Both maps are empty, and total = 0.

### Step-by-step execution

| Value | Pairs completed | New pairs waiting | New singles waiting | Total |
|---|---|---|---|---|
| 1 | 0 | None | One for 2 | 0 |
| 2 | 0 | One for 4 | One for 4 | 0 |
| 2 | 0 | One more for 4 | One more for 4 | 0 |
| 4 | 2 | Two for 8 | One for 8 | 2 |

### Final output


```text
2
```

## 13. Proof of correctness

Before each index, needSecond counts earlier single indices by their next required value. needThird counts earlier ordered pairs with the right ratio by their next required value. The current element completes all and only the waiting pairs for its value. It extends all and only earlier matching singles, then becomes a new single itself. This maintains both invariants and counts a valid triple exactly when its final index is scanned.

## 14. Time and space complexity analysis

Let n be the array length.

### Time complexity

The pass performs a constant number of hash operations per element, for expected O(n) time. Hash collisions can raise lookup costs.

### Space complexity

Each map holds at most n target keys, including targets that might exceed the permitted input values. The input list and constant-size return value are separate.

### Approach comparison

| Approach | Time complexity | Auxiliary space | Advantages | Limitations |
|---|---|---|---|---|
| Baseline | O(n³) | O(1) | Direct index semantics | Even moderate arrays can generate too many triples. |
| Middle-element counting | O(n) expected | O(n) | Explicit left/right index split | Requires initial right counts |
| Recommended | O(n) expected | O(n) | One forward scan | Boxed counts and targets |

## 15. Edge cases and boundary conditions

- Arrays shorter than three return zero.
- When r is one, occurrences can fill different roles only at different indices.
- Large products need long even if they are never matched.

## 16. Test cases and expected results

A slash in the input or output column separates lines. Every listed case was executed locally through the HackerRank Java 8 starter driver. Additional examples were independently derived before execution.

| Test case | Input | Expected output | Purpose | Verification |
|---|---|---|---|---|
| TC01 | `4 2 / 1 2 2 4` | `2` | Official sample 1 | TESTED |
| TC02 | `6 3 / 1 3 9 9 27 81` | `6` | Official sample 2 | TESTED |
| TC03 | `5 5 / 1 5 5 25 125` | `4` | Official sample 3 | TESTED |
| TC04 | `1 2 / 1` | `0` | Minimum length | TESTED |
| TC05 | `4 1 / 7 7 7 7` | `4` | Ratio one | TESTED |
| TC06 | `3 1000000000 / 1000000000 1000000000 1000000000` | `0` | Large unmatched product | TESTED |

## 17. Common mistakes and interview pitfalls

- Starting a single before extending pairs can reuse the same index for r = 1.
- Int counters can overflow with repeated values.
- Order matters even if three values form a progression when sorted.

## 18. Interview follow-up questions and answers

- Can the problem be streamed? Yes. Carry the two pending maps between chunks.
- What about general length k? Update pending counts for longer subsequences before shorter ones at each index.
- Can oversized targets be discarded? Yes when they exceed a verified upper value bound.

## 19. Key takeaways and revision notes

Consume the longest pending state before creating shorter ones. Time O(n) expected, auxiliary space O(n).

## 20. References and validation status

- Specification **VERIFIED**. The public narrative uses generic int labels, while the Java 8 starter declares `List<Long>` and a long return. The verified count bound needs long. [HackerRank challenge](https://www.hackerrank.com/challenges/count-triplets-1/problem).
- Java **COMPILED**. JDK 17 built the assembled starter with both `--release 8` and `--release 17`. The Java 8 build ran on JDK 8. The Java 17 build ran on JDK 17 and JDK 21.
- Official samples **TESTED**. 3 official sample input/output sets passed.
- Additional cases **TESTED**. 3 table cases and the dry run passed. 1 stress cases passed.
- Differential testing **DIFFERENTIAL_TESTED**. 100 generated stdin cases matched an independent reference using seed 1729. Reference method — Enumerating all increasing index triples.
- HackerRank submission **UNVERIFIED**. No submission was made.
- Java reference. [Java 17 HashMap API and complexity assumptions](https://docs.oracle.com/en/java/javase/17/docs/api/java.base/java/util/HashMap.html).
