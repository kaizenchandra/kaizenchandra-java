# Problem 9: Array Manipulation

## 1. Problem overview

| Attribute | Details |
|---|---|
| Problem number | 9 |
| Platform | HackerRank |
| Problem title | Array Manipulation |
| Difficulty | Hard |
| Category | Prefix sums |
| Primary pattern | Difference array |
| Secondary patterns | Offline range updates |
| Data structures | Primitive long array |
| Programming language | Java |
| Java compatibility | Java 17 target. Execution checked on Java 8, 17 and 21. |
| Optimal time complexity | O(n + m) |
| Auxiliary space complexity | O(n) |
| Problem URL | [Official HackerRank challenge](https://www.hackerrank.com/challenges/crush/problem) |
| Verification status | Verified |

## 2. Problem statement

Start with n zeroes. Each update adds k to all entries from a through b inclusive, with one-based indices. Return the largest value after processing all updates.

## 3. Constraints

- 3 ≤ n ≤ 10,000,000.
- 1 ≤ m ≤ 200,000.
- 1 ≤ a ≤ b ≤ n.
- 0 ≤ k ≤ 1,000,000,000.

Direct updates can touch up to 2 × 10¹² cells. The total can reach 2 × 10¹⁴ and requires long. The dense event array uses about 80 MB at the limit.

## 4. Input and output format

### Input format

Read n and m, then one line of a b k per update.

### Output format

Return the maximum as long, as required by the Java starter.

### Function signature


```java
public static long arrayManipulation(int n, List<List<Integer>> queries)
```

The first official example is shown below.

### Sample input


```text
5 3
1 2 100
2 5 100
3 4 100
```

### Sample output


```text
200
```

### Sample explanation

The reconstructed array is [100,200,200,200,100], giving 200.

## 5. Interview explanation

Since I only need the final maximum, I can defer reconstruction until all updates are known. Adding k from a to b means entering the contribution at a and leaving it just after b. I record those changes in a difference array and combine contributions from all updates at each boundary. A prefix sum then recovers each final value. The invariant is that a range contributes exactly between its start event and its stop event. I update the maximum as I scan the running values. This is O(n plus m) time and O(n) auxiliary space, using long for overlapping additions. For an update ending at n I write the stop event at n plus one and leave it outside the scan. That preserves the inclusive upper endpoint without a special branch.

## 6. Algorithmic intuition and pattern recognition

Inclusive range updates become two endpoint events. Dense prefix scanning is natural for a bounded index space. Sorting the endpoints instead is useful when the coordinate range is very sparse.

## 7. Approach 1 — Brute-force solution

### Intuition

Apply updates directly.

### Algorithm

1. Allocate a zero-initialized long array.
2. Add k to each covered position for every query.
3. Scan for the maximum.

### Pseudocode


```text
for [a,b,k] in queries:
    for i in a..b: values[i] += k
return max(values)
```

### Complexity

- Time O(nm).
- Auxiliary space O(n).

### Limitations

Worst-case updates all cover the entire array.

## 8. Approach 2 — Improved solution

Sort the 2m signed events by position and combine all events at the same coordinate before comparing maxima. This costs O(m log m) time and O(m) space and can win when n is much larger than m.

## 9. Approach 3 — Optimal solution

### 9.1 Core insight

A prefix of the difference array sums the weights of all ranges active at that position.

### 9.2 Algorithm

1. Allocate n + 2 long entries with sentinel room.
2. Add k at a and subtract k at b + 1 for each query.
3. Prefix-scan indices 1 through n and return the greatest running value.

### 9.3 Data structure selection

The dense long array gives direct access to signed events. The sentinel allows an update ending at n to use the same code as every other update.

### 9.4 Pseudocode


```text
for [a,b,k] in queries:
    delta[a] += k
    delta[b+1] -= k
running = 0; best = 0
for i = 1..n:
    running += delta[i]
    best = max(best, running)
return best
```

### 9.5 Algorithm visualization

The state transitions are shown in the dry-run table in section 12.

## 10. Optimal Java code solution

Replace the starter `Result` class with this class. Keep the supplied `Solution` driver. 


```java
import java.util.List;

class Result {
    public static long arrayManipulation(int n, List<List<Integer>> queries) {
        long[] delta = new long[n + 2];
        for (List<Integer> query : queries) {
            int first = query.get(0);
            int last = query.get(1);
            long amount = query.get(2);
            delta[first] += amount;
            delta[last + 1] -= amount;
        }
        long running = 0;
        long best = 0;
        for (int i = 1; i <= n; i++) {
            running += delta[i];
            best = Math.max(best, running);
        }
        return best;
    }
}
```

## 11. Code walkthrough

The update loop touches two cells per query. The scan ignores index zero and the final stop sentinel. Initializing best to zero is safe since updates are nonnegative.

## 12. Detailed dry run

### Input


```text
5 3
1 2 100
2 5 100
3 4 100
```

### Initial state

After all events, positions 1 through 6 contain [100,100,0,0,−100,−100].

### Step-by-step execution

| Index | Event sum | Running value | Best |
|---|---|---|---|
| 1 | +100 | 100 | 100 |
| 2 | +100 | 200 | 200 |
| 3 | 0 | 200 | 200 |
| 4 | 0 | 200 | 200 |
| 5 | −100 | 100 | 200 |

### Final output


```text
200
```

## 13. Proof of correctness

A single update enters the prefix at a and cancels at b + 1, so it contributes exactly k to reconstructed values in its interval. Addition distributes across all event arrays. Therefore each scanned running sum equals the actual final value at that index. Comparing all n reconstructed values returns the requested maximum.

## 14. Time and space complexity analysis

Let n be array length and m update count.

### Time complexity

Allocating and scanning n entries takes O(n). Recording m pairs of events costs O(m).

### Space complexity

The n + 2 longs dominate auxiliary storage. The input query lists already exist. No output array is created.

### Approach comparison

| Approach | Time complexity | Auxiliary space | Advantages | Limitations |
|---|---|---|---|---|
| Baseline | O(nm) | O(n) | Straightforward semantics | Worst-case updates all cover the entire array. |
| Sparse endpoint sweep | O(m log m) | O(m) | Avoids scanning untouched spans | Requires ordered event processing |
| Recommended | O(n + m) | O(n) | Constant work per query | Dense array allocation |

## 15. Edge cases and boundary conditions

- A single-point update has adjacent start and stop events.
- Updates ending at n use the sentinel.
- Adding zero can leave the maximum zero.
- Overlapping large additions need long.

## 16. Test cases and expected results

A slash in the input or output column separates lines. Every listed case was executed locally through the HackerRank Java 8 starter driver. Additional examples were independently derived before execution.

| Test case | Input | Expected output | Purpose | Verification |
|---|---|---|---|---|
| TC01 | `5 3 / 1 2 100 / 2 5 100 / 3 4 100` | `200` | Official sample 1 | TESTED |
| TC02 | `3 1 / 3 3 5` | `5` | Minimum size and point update | TESTED |
| TC03 | `3 1 / 1 3 0` | `0` | Zero addition | TESTED |
| TC04 | `4 2 / 1 2 4 / 2 4 7` | `11` | Shared endpoint | TESTED |
| TC05 | `3 3 / 1 3 1000000000 / 1 3 1000000000 / 1 3 1000000000` | `3000000000` | Overlapping values above int | TESTED |

## 17. Common mistakes and interview pitfalls

- Using b as the stop excludes the final covered index.
- int can overflow both for stored differences and for the running sum.
- Comparing event sums directly misses accumulated contributions.

## 18. Interview follow-up questions and answers

- What if the input coordinate space is huge? Sort and sweep sparse signed events.
- Can queries be interleaved with max requests? Use a lazy segment tree for range-add and range-max.
- What changes with negative updates? Scan all actual values and initialize best from the first actual value.

## 19. Key takeaways and revision notes

Add at the start, subtract after the end, and recover values by prefix sums. Time O(n + m), auxiliary space O(n).

## 20. References and validation status

- Specification **VERIFIED**. The narrative return bullet says int, while the official Java starter requires long. The Java starter agrees with the numeric bounds. [HackerRank challenge](https://www.hackerrank.com/challenges/crush/problem).
- Java **COMPILED**. JDK 17 built the assembled starter with both `--release 8` and `--release 17`. The Java 8 build ran on JDK 8. The Java 17 build ran on JDK 17 and JDK 21.
- Official samples **TESTED**. 1 official sample input/output sets passed.
- Additional cases **TESTED**. 4 table cases and the dry run passed. 1 stress cases passed.
- Differential testing **DIFFERENTIAL_TESTED**. 100 generated stdin cases matched an independent reference using seed 1729. Reference method — Direct addition to every covered index.
- HackerRank submission **UNVERIFIED**. No submission was made.
