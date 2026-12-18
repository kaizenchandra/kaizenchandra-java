# Problem 34: Min Max Riddle

## 1. Problem overview

| Attribute | Details |
|---|---|
| Problem number | 34 |
| Platform | HackerRank |
| Problem title | Min Max Riddle |
| Difficulty | Medium |
| Category | Stacks |
| Primary pattern | Monotone spans by minimum |
| Secondary patterns | Offline window answers |
| Data structures | Primitive index stack and long result |
| Programming language | Java |
| Java compatibility | Java 17 target. Execution checked on Java 8, 17 and 21. |
| Optimal time complexity | O(n) |
| Auxiliary space complexity | O(n) |
| Problem URL | [Official HackerRank challenge](https://www.hackerrank.com/challenges/min-max-riddle/problem) |
| Verification status | Verified |

## 2. Problem statement

For each window length k from 1 through n, take the minimum in every contiguous window of length k. Return the largest of these minima for each length, ordered by length.

## 3. Constraints

- 1 ≤ n ≤ 1,000,000.
- 0 ≤ arr[i] ≤ 1,000,000,000.

The output contains n results. Processing each length separately is quadratic, so find a span for each possible minimum in one pass.

## 4. Input and output format

### Input format

Read n followed by n integers on one line.

### Output format

Return a long array whose index k−1 holds the answer for length k.

### Function signature


```java
static long[] riddle(long[] arr)
```

The first official example is shown below.

### Sample input


```text
4
2 6 1 12
```

### Sample output


```text
12 2 1 1
```

### Sample explanation

For [2,6,1,12], the maxima of window minima are 12 for length 1, 2 for length 2, and 1 for both larger lengths.

## 5. Interview explanation

A sliding minimum deque solves one fixed window size efficiently, but repeating it for every size still takes quadratic time. I switch the direction of the question: for each array value, how far can it be the minimum? A monotone stack exposes a boundary when a new value is no greater than the top. On each pop I know the largest span associated with that occurrence under a consistent tie rule, and I record its value at that span length. A minimum certified for a longer window also fits some shorter window, so I propagate results backward after scanning. Every index is pushed and popped once, and the output pass is linear. The backward pass is necessary because a value certified for a four-cell span may also be the best minimum for a three-cell window.

## 6. Algorithmic intuition and pattern recognition

When answering every window size, derive each element’s maximal valid span once. Use a final monotone pass to fill answers for shorter sizes.

## 7. Approach 1 — Brute-force solution

### Intuition

Enumerate every window and maintain its minimum during extension.

### Algorithm

1. Choose each left index.
2. Extend the right endpoint one step at a time and track the minimum.
3. Update the answer for the resulting length.

### Pseudocode


```text
for left in indices:
    minimum = infinity
    for right from left:
        minimum = min(minimum, a[right])
        best[right-left+1] = max(best[right-left+1], minimum)
```

### Complexity

- Time O(n²).
- Auxiliary space O(1) excluding output.

### Limitations

Enumerates every interval.

## 8. Approach 2 — Improved solution

A deque reduces the cost of one fixed window size to O(n), but repeating over all sizes still takes O(n²). The span formulation removes that outer loop.

## 9. Approach 3 — Optimal solution

### 9.1 Core insight

A strictly increasing stack assigns equal minimum values to the rightmost representative of their maximal span.

### 9.2 Algorithm

1. Scan indices plus a virtual value below all valid inputs.
2. Pop while the top is at least the current value. The new top and current index are excluded boundaries.
3. Record each popped value at its feasible span length.
4. Walk the result right to left, propagating larger values from longer spans.

### 9.3 Data structure selection

A primitive index stack references input values directly. The output array also acts as the maximum-by-length accumulator.

### 9.4 Pseudocode


```text
for right in 0..n including sentinel:
    while top is at least current:
        index = pop
        left = current top or -1
        best[right-left-2] = max(best[right-left-2], a[index])
    push each real index
for i descending from n-2: best[i] = max(best[i], best[i+1])
```

### 9.5 Algorithm visualization

The state transitions are shown in the dry-run table in section 12.

## 10. Optimal Java code solution

`riddle` and its helpers belong inside the supplied `Solution` class. Put any imports above the class. 


```java
static long[] riddle(long[] arr) {
    int n = arr.length;
    long[] best = new long[n];
    int[] stack = new int[n];
    int size = 0;
    for (int right = 0; right <= n; right++) {
        long current = right == n ? -1 : arr[right];
        while (size > 0 && arr[stack[size - 1]] >= current) {
            int index = stack[--size];
            int left = size == 0 ? -1 : stack[size - 1];
            int length = right - left - 1;
            best[length - 1] = Math.max(best[length - 1], arr[index]);
        }
        if (right < n) {
            stack[size++] = right;
        }
    }
    for (int i = n - 2; i >= 0; i--) {
        best[i] = Math.max(best[i], best[i + 1]);
    }
    return best;
}
```

## 11. Code walkthrough

The code computes the span in units of elements, then subtracts one for the output index. Use a sentinel of −1 to flush all entries including zeros.

## 12. Detailed dry run

### Input


```text
4
2 6 1 12
```

### Initial state

The stack is empty and best contains zeros.

### Step-by-step execution

| Right index/value | Popped values with lengths | Stack after push | Best by length |
|---|---|---|---|
| 0/2 | none | [0] | [0,0,0,0] |
| 1/6 | none | [0,1] | [0,0,0,0] |
| 2/1 | 6 at 1, 2 at 2 | [2] | [6,2,0,0] |
| 3/12 | none | [2,3] | [6,2,0,0] |
| 4/sentinel | 12 at 1, 1 at 4 | empty | [12,2,0,1] |
| Backward fill | length 4 contributes to length 3 | empty | [12,2,1,1] |

### Final output


```text
12 2 1 1
```

## 13. Proof of correctness

At a pop, the new stack top is the nearest strictly smaller value to the left. The current index is the first value no larger on the right. The open interval between them has minimum equal to the popped value. To cover any actual length-k window, take its minimum value x and the rightmost occurrence of x in the maximal connected span of values at least x surrounding it. For that representative the right boundary is strictly smaller, so its recorded span covers the window and contributes x to length k after propagation. Conversely, a recorded span of length L with minimum x contains, for every k ≤ L, a length-k subwindow containing its minimum occurrence. Propagated values are therefore feasible and all optimal minima are covered.

## 14. Time and space complexity analysis

Let n be array length.

### Time complexity

Each index is pushed and popped once. The final backward pass is linear, so total time is Θ(n).

### Space complexity

The primitive stack has n slots. The required output has n longs and is separate from auxiliary space.

### Approach comparison

| Approach | Time complexity | Auxiliary space | Advantages | Limitations |
|---|---|---|---|---|
| Baseline | O(n²) | O(1) excluding output | Easy to use as a reference | Enumerates every interval. |
| Recommended | O(n) | O(n) | Computes every size in one pair of linear passes | Stores pending indices |

## 15. Edge cases and boundary conditions

- An all-zero array is valid and requires the final flush.
- Equal values must still obtain their full combined span.
- The whole-array answer is the global minimum.
- Answers are nonincreasing as window sizes grow.

## 16. Test cases and expected results

A slash in the input or output column separates lines. Every listed case was executed locally through the official HackerRank Java 8 starter driver. Additional examples were independently derived before execution.

| Test case | Input | Expected output | Purpose | Verification |
|---|---|---|---|---|
| TC01 | `4 / 2 6 1 12` | `12 2 1 1` | Official sample 1 | TESTED |
| TC02 | `7 / 1 2 3 5 1 13 3` | `13 3 2 1 1 1 1` | Official sample 2 | TESTED |
| TC03 | `6 / 3 5 4 7 6 2` | `7 6 4 4 3 2` | Official sample 3 | TESTED |
| TC04 | `1 / 0` | `0` | Singleton zero | TESTED |
| TC05 | `4 / 4 4 4 4` | `4 4 4 4` | Equal plateau | TESTED |
| TC06 | `5 / 1 2 3 4 5` | `5 4 3 2 1` | Increasing values | TESTED |

## 17. Common mistakes and interview pitfalls

- Do not forget to propagate from longer lengths.
- Use a sentinel smaller than all valid values.
- Store in index length − 1, not index length.

## 18. Interview follow-up questions and answers

- Why can an equal value pop the previous equal? The later equal takes over its left extent and eventually represents the whole span.
- What if inputs could be negative? Initialize best to a proper lower bound and flush explicitly.
- What if only one length is requested? Use a monotone deque for that fixed window.

## 19. Key takeaways and revision notes

Convert every minimum into a span, then propagate feasible values to shorter lengths. Time O(n), auxiliary space O(n).

## 20. References and validation status

- Specification **VERIFIED**. The canonical challenge page supplies the statement, constraints, samples, and Java 8 starter. [HackerRank challenge](https://www.hackerrank.com/challenges/min-max-riddle/problem).
- Java **COMPILED**. JDK 17 built the Java solution and its execution driver with both `--release 8` and `--release 17`. The Java 8 build ran on JDK 8. The Java 17 build ran on JDK 17 and JDK 21.
- Official samples **TESTED**. 3 official sample input/output sets passed.
- Additional cases **TESTED**. 3 table cases and the dry run passed. 1 stress cases passed.
- Differential testing **DIFFERENTIAL_TESTED**. 100 generated stdin cases matched an independent reference using seed 1729. Reference method — Compute every window minimum for each requested length.
- HackerRank submission **UNVERIFIED**. No submission was made.
