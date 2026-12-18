# Problem 49: Jesse and Cookies

## 1. Problem overview

| Attribute | Details |
|---|---|
| Problem number | 49 |
| Platform | HackerRank |
| Problem title | Jesse and Cookies |
| Difficulty | Easy |
| Category | Greedy |
| Primary pattern | Two sorted streams of cookie minima |
| Secondary patterns | Bounded histogram and FIFO |
| Data structures | Histogram, generated-cookie queue |
| Programming language | Java |
| Java compatibility | Java 17 target. Execution checked on Java 8, 17 and 21. |
| Optimal time complexity | O(n + U) |
| Auxiliary space complexity | O(n + U) |
| Problem URL | [Official HackerRank challenge](https://www.hackerrank.com/challenges/jesse-and-cookies/problem) |
| Verification status | Verified |

## 2. Problem statement

While the minimum sweetness is below k, remove the two least sweet cookies and insert one cookie of sweetness x+2y, with x ≤ y. Return the number of mixes needed, or −1 if the target is impossible.

## 3. Constraints

- 1 ≤ n ≤ 1,000,000.
- 0 ≤ k ≤ 1,000,000,000.
- 0 ≤ A[i] ≤ 1,000,000.

Initial values have a bounded range, so a histogram can stream them in sorted order. Generated values can exceed int; compute them as long.

## 4. Input and output format

### Input format

Read n and k followed by the n sweetness values.

### Output format

Return the first mix count at which all cookies reach at least k, or −1 when just one too-small cookie remains.

### Function signature


```java
public static int cookies(int k, List<Integer> A)
```

The first official example is shown below.

### Sample input


```text
6 7
1 2 3 9 10 12
```

### Sample output


```text
2
```

### Sample explanation

Mix 1 and 2 into 5. Then mix 3 and 5 into 13. The remaining minimum is at least 7.

## 5. Interview explanation

The rules fix which two cookies to mix. A min-heap is the direct implementation, but the initial values are bounded and generated values arrive in nondecreasing order. After taking x and y, every remaining item, including x plus twice y, is at least y. Therefore the next two minima are at least the previous y, and their combination is at least the one just generated. I can keep the original values in a sorted histogram stream and generated values in a FIFO stream. Comparing their fronts gives the global minimum. This uses linear work in the number of cookies plus the initial value range, with long arithmetic for the mixed values. I check the minimum before each mix, so I stop as soon as every cookie qualifies rather than continuing until only one is left.

## 6. Algorithmic intuition and pattern recognition

If repeated delete-min operations generate already-sorted outputs, merging two monotone streams can replace a general-purpose heap.

## 7. Approach 1 — Brute-force solution

### Intuition

Search for the smallest two values before every mix.

### Algorithm

1. Scan all live cookies to find the smallest pair.
2. Remove them and add their mix result.
3. Stop at a qualifying minimum or an impossible singleton.

### Pseudocode


```text
while minimum below k:
    if fewer than two cookies: return -1
    scan and remove the two smallest
    append first + 2*second
```

### Complexity

- Time O(n²).
- Auxiliary space O(n).

### Limitations

Global minimum is rediscovered from scratch at each step.

## 8. Approach 2 — Improved solution

Heapify the starting sweetness values and use two removals and one insertion per mix. This costs O(n + t log(n + 1)) time for t mixes, with O(n) space.

## 9. Approach 3 — Optimal solution

### 9.1 Core insight

The generated sequence is nondecreasing, so each minimum is the smaller of the histogram frontier and the generated queue head.

### 9.2 Algorithm

1. Find the maximum initial value and build its histogram.
2. Keep a cursor at the current nonempty original bucket and a FIFO of generated sweets.
3. While the global minimum is below k, remove the two minima, append their mix, and decrement the live count.
4. Return the number of mixes or −1 for an impossible singleton.

### 9.3 Data structure selection

The frequency array covers only the initial values. A primitive long array keeps generated values in order with read and write pointers.

### 9.4 Pseudocode


```text
original = sorted histogram stream
generated = empty FIFO
while min(fronts) < k:
    if one live cookie remains: return -1
    x = remove smaller front; y = remove smaller front
    append x+2*y to generated
    decrement live count; increment mixes
return mixes
```

### 9.5 Algorithm visualization

The state transitions are shown in the dry-run table in section 12.

## 10. Optimal Java code solution

Replace the starter `Result` class with this class. Keep the supplied `Solution` driver. 


```java
import java.util.List;

class Result {
    public static int cookies(int k, List<Integer> A) {
        int minimum = Integer.MAX_VALUE;
        int maximum = 0;
        for (int sweetness : A) {
            minimum = Math.min(minimum, sweetness);
            maximum = Math.max(maximum, sweetness);
        }
        if (minimum >= k) {
            return 0;
        }

        int[] counts = new int[maximum + 1];
        for (int sweetness : A) {
            counts[sweetness]++;
        }
        SweetnessQueue queue = new SweetnessQueue(counts, A.size());
        int live = A.size();
        int mixes = 0;
        while (queue.peek() < k) {
            if (live == 1) {
                return -1;
            }
            long first = queue.removeMinimum();
            long second = queue.removeMinimum();
            queue.generated[queue.write++] = first + 2L * second;
            live--;
            mixes++;
        }
        return mixes;
    }

    private static final class SweetnessQueue {
        private final int[] counts;
        private final long[] generated;
        private int original;
        private int read;
        private int write;

        SweetnessQueue(int[] counts, int capacity) {
            this.counts = counts;
            generated = new long[capacity];
        }

        long peek() {
            return Math.min(originalMinimum(), generatedMinimum());
        }

        long removeMinimum() {
            long first = originalMinimum();
            if (generatedMinimum() < first) {
                return generated[read++];
            }
            counts[original]--;
            return first;
        }

        private long originalMinimum() {
            while (original < counts.length && counts[original] == 0) {
                original++;
            }
            return original < counts.length ? original : Long.MAX_VALUE;
        }

        private long generatedMinimum() {
            return read < write ? generated[read] : Long.MAX_VALUE;
        }
    }
}
```

## 11. Code walkthrough

Each empty original bucket is advanced over at most once. Long.MAX_VALUE represents an exhausted stream and is never removed from an empty queue due to the live-count test.

## 12. Detailed dry run

### Input


```text
6 7
1 2 3 9 10 12
```

### Initial state

Original stream is [1,2,3,9,10,12], generated is empty.

### Step-by-step execution

| Mix | Values removed | New value | Remaining original | Generated FIFO |
|---|---|---|---|---|
| 1 | 1 and 2 | 5 | [3,9,10,12] | [5] |
| 2 | 3 and 5 | 13 | [9,10,12] | [13] |
| Stop | min is 9 | none | [9,10,12] | [13] |

### Final output


```text
2
```

## 13. Proof of correctness

After removing x ≤ y, all other items have sweetness at least y and the new value x+2y is at least y. Therefore the next removed pair has both values at least y. Its generated value is at least 3y, while the current generated value is at most 3y. This establishes monotone generated order. The histogram also emits initial values in sorted order, so removing the smaller stream front chooses the true minimum each time. The method executes exactly the prescribed process until the stopping condition first holds or fewer than two live cookies make another mix impossible.

## 14. Time and space complexity analysis

Let n be input length and U be one plus the greatest initial value.

### Time complexity

The histogram costs O(n+U) to fill and traverse. There are at most n−1 mixes, with constant work apart from advancing the monotone original cursor. Generated values created in a nonfinal mix use two operands below k and are below 3k; if the second operand reaches k, that mix is final, and its second operand is bounded by the greater of the initial maximum and the prior generated bound. Long is sufficient.

### Space complexity

The histogram takes U ints and the generated queue O(n) longs. The input list is retained by the caller.

### Approach comparison

| Approach | Time complexity | Auxiliary space | Advantages | Limitations |
|---|---|---|---|---|
| Baseline | O(n²) | O(n) | Direct process simulation | Global minimum is rediscovered from scratch at each step. |
| Min-heap | O(n + t log(n + 1)) | O(n) | Works for large or sparse value domains | Each mix incurs logarithmic operations |
| Recommended | O(n + U) | O(n + U) | Linear work for the verified bounded domain | Histogram allocation can dominate sparse tiny input |

## 15. Edge cases and boundary conditions

- An already qualifying minimum needs zero mixes.
- A single insufficient cookie is impossible.
- Two zeros mix into zero.
- The threshold is inclusive.
- Large generated sweetness can exceed signed int.

## 16. Test cases and expected results

A slash in the input or output column separates lines. Every listed case was executed locally through the official HackerRank Java 8 starter driver. Additional examples were independently derived before execution.

| Test case | Input | Expected output | Purpose | Verification |
|---|---|---|---|---|
| TC01 | `6 7 / 1 2 3 9 10 12` | `2` | Official sample 1 | TESTED |
| TC02 | `1 7 / 7` | `0` | Singleton qualifies | TESTED |
| TC03 | `1 7 / 6` | `-1` | Singleton too small | TESTED |
| TC04 | `4 1 / 0 0 0 0` | `-1` | All zeros below positive threshold | TESTED |
| TC05 | `2 5 / 1 2` | `1` | Mix reaches threshold exactly | TESTED |

## 17. Common mistakes and interview pitfalls

- Do not keep mixing after the minimum reaches the threshold.
- Always remove the least and second-least current values.
- Use long for the weighted sum.

## 18. Interview follow-up questions and answers

- What if initial sweetness had a huge range? Use a min-heap, or sort initial values and still merge two streams.
- Would negative values preserve the FIFO proof? They can make x+2y smaller than y, so the proof no longer applies.
- Can generated values be capped at k? Yes, qualifying values cannot affect the future process until at most one insufficient cookie remains.

## 19. Key takeaways and revision notes

Use a heap for generic minima or merge two monotone streams when the generated order permits it. Time O(n + U), auxiliary space O(n + U).

## 20. References and validation status

- Specification **VERIFIED**. The canonical challenge page supplies the statement, constraints, samples, and Java 8 starter. [HackerRank challenge](https://www.hackerrank.com/challenges/jesse-and-cookies/problem).
- Java **COMPILED**. JDK 17 built the Java solution and its execution driver with both `--release 8` and `--release 17`. The Java 8 build ran on JDK 8. The Java 17 build ran on JDK 17 and JDK 21.
- Official samples **TESTED**. 1 official sample input/output sets passed.
- Additional cases **TESTED**. 4 table cases and the dry run passed. 1 stress cases passed.
- Differential testing **DIFFERENTIAL_TESTED**. 100 generated stdin cases matched an independent reference using seed 1729. Reference method — Run the process with a Python heap and arbitrary-precision arithmetic.
- HackerRank submission **UNVERIFIED**. No submission was made.
