# Problem 50: Find the Running Median

## 1. Problem overview

| Attribute | Details |
|---|---|
| Problem number | 50 |
| Platform | HackerRank |
| Problem title | Find the Running Median |
| Difficulty | Hard |
| Category | Heaps |
| Primary pattern | Two-heap running median |
| Secondary patterns | Streaming order statistics |
| Data structures | Max-heap, min-heap and result list |
| Programming language | Java |
| Java compatibility | Java 17 target. Execution checked on Java 8, 17 and 21. |
| Optimal time complexity | O(n log(n + 1)) |
| Auxiliary space complexity | O(n) |
| Problem URL | [Official HackerRank challenge](https://www.hackerrank.com/challenges/find-the-running-median/problem) |
| Verification status | Verified |

## 2. Problem statement

After inserting each integer into the stream, report the median of all values seen so far. An even prefix uses the mean of its two middle values.

## 3. Constraints

- 1 ≤ n ≤ 100,000.
- 0 ≤ a[i] ≤ 100,000.

Sorting every prefix is too expensive. A heap pair tracks the two halves without repeatedly ordering the whole stream.

## 4. Input and output format

### Input format

Read n followed by n integers, one per line.

### Output format

Return a list of Double medians in insertion order. The driver prints one per line, which has one decimal place for all valid integer and half-integer medians.

### Function signature


```java
public static List<Double> runningMedian(List<Integer> a)
```

The first official example is shown below.

### Sample input


```text
6
12
4
5
3
8
7
```

### Sample output


```text
12.0
8.0
5.0
4.5
5.0
6.0
```

### Sample explanation

The prefix medians are 12.0, 8.0, 5.0, 4.5, 5.0 and 6.0.

## 5. Interview explanation

A median only depends on the two elements near the middle, so sorting every prefix does more work than needed. I keep the smaller half in a max-heap and the larger half in a min-heap. I insert into the appropriate half using the current lower maximum, then move one root if the sizes get out of balance. The lower half either has the same size as the upper half or one extra element. The partition and sizes then make the lower root the odd median, or both roots the even median pair. Each arrival needs only logarithmic heap operations, and I can emit the median right away. Duplicate values can land on either side of the partition. The ordering and size invariants are sufficient to keep the median exact.

## 6. Algorithmic intuition and pattern recognition

When a stream requires a central order statistic repeatedly, maintain two half partitions with direct access to both boundary values.

## 7. Approach 1 — Brute-force solution

### Intuition

Sort a copy of the current prefix after each insertion.

### Algorithm

1. Append the new number to retained values.
2. Sort a copy of all values seen.
3. Read the middle value or average of the two middle values.

### Pseudocode


```text
for every prefix:
    sorted = copy and sort prefix
    emit its middle value or mean of middle pair
```

### Complexity

- Time O(n² log(n + 1)).
- Auxiliary space O(n).

### Limitations

Repeatedly sorts overlapping prefixes.

## 8. Approach 2 — Improved solution

Insert the new number into a sorted ArrayList using binary search, then read the middle directly. Insertion shifts up to n later entries, so total time is O(n²).

## 9. Approach 3 — Optimal solution

### 9.1 Core insight

Median computation needs ordered halves and size balance, not total ordering within a half.

### 9.2 Algorithm

1. Insert each value into lower if no larger than its maximum, else into upper.
2. Move the lower maximum up if lower has more than one extra element, or upper minimum down if upper is larger.
3. Append the lower root for odd length or the average of both roots for even length.

### 9.3 Data structure selection

A descending comparator makes lower a max-heap. The natural-order heap stores upper. The result list is pre-sized from the input count.

### 9.4 Pseudocode


```text
for value in stream:
    add to lower or upper according to lower maximum
    move a heap root if sizes violate the balance rule
    append lower maximum or the mean of both roots
```

### 9.5 Algorithm visualization

The state transitions are shown in the dry-run table in section 12.

## 10. Optimal Java code solution

Replace the starter `Result` class with this class. Keep the supplied `Solution` driver. 


```java
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.PriorityQueue;

class Result {
    public static List<Double> runningMedian(List<Integer> a) {
        PriorityQueue<Integer> lower = new PriorityQueue<>(Comparator.reverseOrder());
        PriorityQueue<Integer> upper = new PriorityQueue<>();
        List<Double> medians = new ArrayList<>(a.size());

        for (int value : a) {
            if (lower.isEmpty() || value <= lower.peek()) {
                lower.add(value);
            } else {
                upper.add(value);
            }
            if (lower.size() > upper.size() + 1) {
                upper.add(lower.remove());
            } else if (upper.size() > lower.size()) {
                lower.add(upper.remove());
            }
            if (lower.size() == upper.size()) {
                medians.add(((long) lower.peek() + upper.peek()) / 2.0);
            } else {
                medians.add((double) lower.peek());
            }
        }
        return medians;
    }
}
```

## 11. Code walkthrough

Rebalancing needs at most one transfer per insertion. Widen before adding for the mean. Doubles exactly represent integers and halves in the supported range.

## 12. Detailed dry run

### Input


```text
6
12
4
5
3
8
7
```

### Initial state

Both heaps start empty. Lower and upper columns show members in sorted order for readability.

### Step-by-step execution

| Arrival | Lower values | Upper values | Median |
|---|---|---|---|
| 12 | [12] | [] | 12.0 |
| 4 | [4] | [12] | 8.0 |
| 5 | [4,5] | [12] | 5.0 |
| 3 | [3,4] | [5,12] | 4.5 |
| 8 | [3,4,5] | [8,12] | 5.0 |
| 7 | [3,4,5] | [7,8,12] | 6.0 |

### Final output


```text
12.0
8.0
5.0
4.5
5.0
6.0
```

## 13. Proof of correctness

Before an insertion every lower key is at most every upper key, and lower has either equal size or one more. Classifying the new key by lower’s maximum preserves the ordering. Moving the boundary root to the other heap preserves the same ordering and reestablishes the size rule after a one-element change. Under these invariants the lower maximum is the middle value of an odd prefix, and the two roots are the middle pair of an even prefix. Every returned median is therefore exact.

## 14. Time and space complexity analysis

Let n be the number of arriving values.

### Time complexity

Each step performs one insertion, at most one root transfer and constant-time peeks, for O(n log(n + 1)) time.

### Space complexity

The heaps together store the n seen values. The returned result contains n Double entries in addition to that auxiliary storage.

### Approach comparison

| Approach | Time complexity | Auxiliary space | Advantages | Limitations |
|---|---|---|---|---|
| Baseline | O(n² log(n + 1)) | O(n) | Direct reference computation | Repeatedly sorts overlapping prefixes. |
| Sorted list | O(n²) | O(n) | Simple median indexing | Linear shifts per insertion |
| Recommended | O(n log(n + 1)) | O(n) | Straightforward streaming median without domain dependence | Retains one heap entry per observation |

## 15. Edge cases and boundary conditions

- One arrival gives its own value with .0.
- Even prefixes can have .5 medians.
- Equal values can be present in both heaps.
- Zero and 100,000 are representable exactly.

## 16. Test cases and expected results

A slash in the input or output column separates lines. Every listed case was executed locally through the official HackerRank Java 8 starter driver. Additional examples were independently derived before execution.

| Test case | Input | Expected output | Purpose | Verification |
|---|---|---|---|---|
| TC01 | `6 / 12 / 4 / 5 / 3 / 8 / 7` | `12.0 / 8.0 / 5.0 / 4.5 / 5.0 / 6.0` | Official sample 1 | TESTED |
| TC02 | `1 / 0` | `0.0` | Singleton zero | TESTED |
| TC03 | `2 / 0 / 1` | `0.0 / 0.5` | Half-integer | TESTED |
| TC04 | `4 / 3 / 3 / 3 / 3` | `3.0 / 3.0 / 3.0 / 3.0` | Duplicates | TESTED |
| TC05 | `4 / 100000 / 0 / 100000 / 0` | `100000.0 / 50000.0 / 100000.0 / 50000.0` | Upper-bound alternating input | TESTED |

## 17. Common mistakes and interview pitfalls

- Keep the lower heap reversed and the upper heap natural.
- Avoid integer division in even cases.
- Maintain size balance even when values are monotone.

## 18. Interview follow-up questions and answers

- Can the answers stream directly? Yes. Print or consume a median on each insertion instead of collecting output, if the contract permits.
- Can bounded input improve the approach? A Fenwick tree of frequencies answers each median rank in O(log U) for domain size U.
- How does a sliding window change it? Deletions require counted multisets, indexed heaps or lazy deletion.

## 19. Key takeaways and revision notes

Keep the lower maximum and upper minimum available and keep their half sizes balanced. Time O(n log(n + 1)), auxiliary space O(n).

## 20. References and validation status

- Specification **VERIFIED**. The canonical challenge page supplies the statement, constraints, samples, and Java 8 starter. [HackerRank challenge](https://www.hackerrank.com/challenges/find-the-running-median/problem).
- Java **COMPILED**. JDK 17 built the Java solution and its execution driver with both `--release 8` and `--release 17`. The Java 8 build ran on JDK 8. The Java 17 build ran on JDK 17 and JDK 21.
- Official samples **TESTED**. 1 official sample input/output sets passed.
- Additional cases **TESTED**. 4 table cases and the dry run passed. 1 stress cases passed.
- Differential testing **DIFFERENTIAL_TESTED**. 100 generated stdin cases matched an independent reference using seed 1729. Reference method — Sort every prefix and evaluate its median.
- HackerRank submission **UNVERIFIED**. No submission was made.
