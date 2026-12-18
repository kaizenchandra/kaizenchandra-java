# Problem 13: Frequency Queries

## 1. Problem overview

| Attribute | Details |
|---|---|
| Problem number | 13 |
| Platform | HackerRank |
| Problem title | Frequency Queries |
| Difficulty | Medium |
| Category | Hashing |
| Primary pattern | Frequency-of-frequency index |
| Secondary patterns | Online updates |
| Data structures | HashMap and primitive bucket array |
| Programming language | Java |
| Java compatibility | Java 17 target. Execution checked on Java 8, 17 and 21. |
| Optimal time complexity | O(q) expected |
| Auxiliary space complexity | O(q) |
| Problem URL | [Official HackerRank challenge](https://www.hackerrank.com/challenges/frequency-queries/problem) |
| Verification status | Verified |

## 2. Problem statement

Process insert, single-occurrence delete and frequency-existence queries on an initially empty multiset. Return 1 for each type-3 query whose requested positive frequency occurs, and 0 otherwise.

## 3. Constraints

- 1 ≤ q ≤ 100,000.
- Query types are 1, 2 and 3.
- The second field is between 1 and 1,000,000,000 for all types.

Values need a sparse map, but no frequency can exceed q. A q + 1 bucket array supports direct existence checks.

## 4. Input and output format

### Input format

Read q, then two integers per query, preserving order.

### Output format

Return the type-3 results in order. The driver writes them on separate lines.

### Function signature


```java
static List<Integer> freqQuery(List<List<Integer>> queries)
```

The first official example is shown below.

### Sample input


```text
8
1 5
1 6
3 2
1 10
1 10
1 6
2 5
3 2
```

### Sample output


```text
0
1
```

### Sample explanation

At the first frequency-2 query no value occurs twice. At the second, 10 and 6 both do.

## 5. Interview explanation

I need both the count of each current value and whether a count is present anywhere. A single frequency map supports updates cheaply, but scanning it on every check can cost quadratic time. I keep a second index where slot f counts the number of distinct values with frequency f. Each insertion or deletion moves one value between adjacent frequency buckets. Deleting an absent value does nothing. For a request greater than q I can return zero, because there have been no more than q inserts. This makes checks constant time and total processing expected linear, with one sparse map and one bounded array. A frequency bucket stores how many distinct values have that count. If two values share a bucket and one is deleted, the other can still keep an existence check true.

## 6. Algorithmic intuition and pattern recognition

When a query asks about an aggregate derived from many mutable values, maintain that aggregate incrementally by removing the old contribution and adding the new one.

## 7. Approach 1 — Brute-force solution

### Intuition

Keep frequencies and rescan them on each query.

### Algorithm

1. Process inserts and deletes in a frequency map.
2. For every type-3 query scan current frequency values until a match is found.

### Pseudocode


```text
update value frequencies for types 1 and 2
for type 3, scan all existing counts for equality
```

### Complexity

- Time O(q²) expected.
- Auxiliary space O(q).

### Limitations

Large numbers of checks repeatedly scan the same state.

## 8. Approach 2 — Improved solution

A second hash map keyed by frequency maintains the same index sparsely. A primitive bucket array has simpler and deterministic lookups under the query-count bound.

## 9. Approach 3 — Optimal solution

### 9.1 Core insight

Updates affect exactly one value and at most two positive frequency buckets.

### 9.2 Algorithm

1. Return 1 or 0 from the requested bucket for a type-3 query, guarding values above q.
2. For insert or existing-value delete, remove the value from its old positive bucket.
3. Update the map and add it to its new positive bucket.

### 9.3 Data structure selection

HashMap keys are the sparse input values. The dense int array counts how many values have each reachable frequency.

### 9.4 Pseudocode


```text
for operation, x:
    if check: answer whether bucket[x] exists and is positive
    else:
        compute old and new frequency
        decrement old positive bucket
        store or remove value count
        increment new positive bucket
```

### 9.5 Algorithm visualization

The state transitions are shown in the dry-run table in section 12.

## 10. Optimal Java code solution

`freqQuery` and its helpers belong inside the supplied `Solution` class. Put any imports above the class. 


```java
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

static List<Integer> freqQuery(List<List<Integer>> queries) {
    Map<Integer, Integer> frequencies = new HashMap<>();
    int[] bucket = new int[queries.size() + 1];
    List<Integer> answers = new ArrayList<>();

    for (List<Integer> query : queries) {
        int operation = query.get(0);
        int value = query.get(1);
        if (operation == 3) {
            answers.add(value < bucket.length && bucket[value] > 0 ? 1 : 0);
            continue;
        }
        int old = frequencies.getOrDefault(value, 0);
        if (operation == 2 && old == 0) {
            continue;
        }
        int updated = old + (operation == 1 ? 1 : -1);
        if (old > 0) {
            bucket[old]--;
        }
        if (updated > 0) {
            frequencies.put(value, updated);
            bucket[updated]++;
        } else {
            frequencies.remove(value);
        }
    }
    return answers;
}
```

## 11. Code walkthrough

Continuing after a type-3 check keeps its parameter out of the value map. A failed deletion is skipped before updating buckets. A zero frequency removes the value from the map.

## 12. Detailed dry run

### Input


```text
7
1 8
1 8
1 9
3 2
2 8
3 2
3 1
```

### Initial state

Both the map and all positive-frequency buckets are empty.

### Step-by-step execution

| Query | Current counts | Positive bucket entries | Output |
|---|---|---|---|
| 1 8 | 8=1 | B[1]=1 | — |
| 1 8 | 8=2 | B[2]=1 | — |
| 1 9 | 8=2, 9=1 | B[1]=1, B[2]=1 | — |
| 3 2 | unchanged | unchanged | 1 |
| 2 8 | 8=1, 9=1 | B[1]=2 | — |
| 3 2 | unchanged | unchanged | 0 |
| 3 1 | unchanged | unchanged | 1 |

### Final output


```text
1
0
1
```

## 13. Proof of correctness

Initially no positive frequency occurs. On each modifying operation, the one changed value leaves its old positive bucket and enters its new positive bucket if one exists. This preserves equality between each bucket and the number of present values with that count. A type-3 query can therefore answer directly, and frequencies above q are impossible.

## 14. Time and space complexity analysis

Let q be the total query count and z the number of type-3 queries.

### Time complexity

The array initialization is O(q). Each query uses constant bucket work plus expected constant map work. Total expected time is O(q).

### Space complexity

There are q + 1 buckets and at most q map entries, exclusive of O(z) returned answers and the input list.

### Approach comparison

| Approach | Time complexity | Auxiliary space | Advantages | Limitations |
|---|---|---|---|---|
| Baseline | O(q²) expected | O(q) | One map | Large numbers of checks repeatedly scan the same state. |
| Recommended | O(q) expected | O(q) | Constant-time frequency checks | Bucket array needs the query bound |

## 15. Edge cases and boundary conditions

- Deleting an absent value leaves all state unchanged.
- Two distinct values can share a frequency bucket.
- Deleting the last copy removes the key.
- An oversized frequency query returns zero.

## 16. Test cases and expected results

A slash in the input or output column separates lines. Every listed case was executed locally through the HackerRank Java 8 starter driver. Additional examples were independently derived before execution.

| Test case | Input | Expected output | Purpose | Verification |
|---|---|---|---|---|
| TC01 | `8 / 1 5 / 1 6 / 3 2 / 1 10 / 1 10 / 1 6 / 2 5 / 3 2` | `0 / 1` | Official sample 1 | TESTED |
| TC02 | `4 / 3 4 / 2 1003 / 1 16 / 3 1` | `0 / 1` | Official sample 2 | TESTED |
| TC03 | `10 / 1 3 / 2 3 / 3 2 / 1 4 / 1 5 / 1 5 / 1 4 / 3 2 / 2 4 / 3 2` | `0 / 1 / 1` | Official sample 3 | TESTED |
| TC04 | `1 / 3 1` | `0` | Minimum case | TESTED |
| TC05 | `5 / 1 1000000000 / 2 1000000000 / 3 1 / 3 1000000000 / 3 2` | `0 / 0 / 0` | Delete last copy and query far beyond q | TESTED |

## 17. Common mistakes and interview pitfalls

- Metadata tracks how many values share a frequency, not how many total copies they hold.
- An old bucket must be updated for both types of successful modification.
- Bounds-check a type-3 operand before indexing.

## 18. Interview follow-up questions and answers

- What if query count is unknown? Use a sparse frequency map or expand the bucket array geometrically.
- Can you return a witness value? Keep a set of distinct values per bucket.
- What if the query asks for at least f? Maintain a Fenwick tree over bucket sizes.

## 19. Key takeaways and revision notes

Move one distinct value between frequency buckets for each successful update. Time O(q) expected, auxiliary space O(q).

## 20. References and validation status

- Specification **VERIFIED**. The canonical challenge page supplies the statement, constraints, samples, and Java 8 starter. [HackerRank challenge](https://www.hackerrank.com/challenges/frequency-queries/problem).
- Java **COMPILED**. JDK 17 built the assembled starter with both `--release 8` and `--release 17`. The Java 8 build ran on JDK 8. The Java 17 build ran on JDK 17 and JDK 21.
- Official samples **TESTED**. 3 official sample input/output sets passed.
- Additional cases **TESTED**. 2 table cases and the dry run passed. 1 stress cases passed.
- Differential testing **DIFFERENTIAL_TESTED**. 100 generated stdin cases matched an independent reference using seed 1729. Reference method — Counter replay and scanning all value counts for each check.
- HackerRank submission **UNVERIFIED**. No submission was made.
- Java reference. [Java 17 HashMap API and complexity assumptions](https://docs.oracle.com/en/java/javase/17/docs/api/java.base/java/util/HashMap.html).
