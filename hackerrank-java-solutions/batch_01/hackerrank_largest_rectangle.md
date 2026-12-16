# Problem 25: Largest Rectangle

## 1. Problem overview

| Attribute | Details |
|---|---|
| Problem number | 25 |
| Platform | HackerRank |
| Problem title | Largest Rectangle |
| Difficulty | Medium |
| Category | Stacks |
| Primary pattern | Monotone stack |
| Secondary patterns | Nearest shorter boundaries |
| Data structures | Primitive height and index arrays |
| Programming language | Java |
| Java compatibility | Java 17 target. Execution checked on Java 8, 17 and 21. |
| Optimal time complexity | O(n) |
| Auxiliary space complexity | O(n) |
| Problem URL | [Official HackerRank challenge](https://www.hackerrank.com/challenges/largest-rectangle/problem) |
| Verification status | Verified |

## 2. Problem statement

Given consecutive buildings of unit width, find the area of the largest solid rectangle under the skyline. Over any chosen building interval, the rectangle height is limited by the shortest building.

## 3. Constraints

- 1 ≤ n ≤ 100,000.
- 1 ≤ h[i] ≤ 1,000,000.

Quadratic interval scanning is too expensive. The maximum possible area is 100,000,000,000, which requires long.

## 4. Input and output format

### Input format

Read n and then n positive heights on the next line.

### Output format

Return the largest area as long.

### Function signature


```java
public static long largestRectangle(List<Integer> h)
```

The first official example is shown below.

### Sample input


```text
5
1 2 3 4 5
```

### Sample output


```text
9
```

### Sample explanation

For [1,2,3,4,5], the last three buildings support height 3 across width 3, giving 9.

## 5. Interview explanation

Any optimal rectangle is limited by the shortest bar in its interval. For each height I want its maximum span before a shorter neighbor stops it. Expanding outwards from every bar can rescan almost the same intervals. I keep a stack of increasing bar heights and finalize a popped bar when the scan reaches a shorter or equal bar. The new top marks the left exclusion, while the current index marks the right exclusion. If heights tie, the later equal bar takes over and can use the same left extent. I flush the stack with a virtual zero at the end. Each index is pushed and popped at most once, giving linear time and linear space with long area arithmetic. For a plateau, popping an earlier equal-height bar still allows the last bar to recover the plateau’s full width.

## 6. Algorithmic intuition and pattern recognition

When a new element supplies the right boundary for several unresolved earlier indices, maintain a monotone stack. Compute each interval’s width at the moment its right boundary is settled.

## 7. Approach 1 — Brute-force solution

### Intuition

Enumerate every building interval.

### Algorithm

1. Choose a start index.
2. Extend the right edge, keeping the minimum height of the current interval.
3. Compare width × minimum with the answer.

### Pseudocode


```text
for each left:
    shortest = infinity
    for each right >= left:
        shortest = min(shortest, h[right])
        best = max(best, shortest * (right - left + 1))
```

### Complexity

- Time O(n²).
- Auxiliary space O(1).

### Limitations

Still quadratic when tracking the minimum incrementally.

## 8. Approach 2 — Improved solution

Use range minimum queries to find the lowest bar in an interval. Compare the full-width area at its height with subinterval answers on either side. With a segment tree and an explicit task stack, the O(n) splits each cost O(log n).

## 9. Approach 3 — Optimal solution

### 9.1 Core insight

On a pop, all bars between the new stack top and the current index meet the popped height. Equal bars can transfer their left extent to the next equal candidate.

### 9.2 Algorithm

1. Copy heights to a primitive array.
2. Scan each bar plus a virtual zero sentinel.
3. Pop while the top height is at least the current height. For each pop the width is current index minus left boundary minus one.
4. Push real indices only, and return the best area.

### 9.3 Data structure selection

A primitive stack stores unresolved bar indices. The height copy gives constant-time lookup independent of the supplied List implementation.

### 9.4 Pseudocode


```text
for i from 0 through n:
    current = h[i] if i < n, else 0
    while stack nonempty and h[top] >= current:
        height = h[pop()]
        left = top if present, else -1
        best = max(best, height * (i - left - 1))
    if i < n: push i
return best
```

### 9.5 Algorithm visualization


```mermaid
flowchart TD
    A["Read next height or final zero"] --> B{"Top height at least current?"}
    B -->|Yes| C["Pop and measure between new top and current index"]
    C --> B
    B -->|No| D{"At final zero?"}
    D -->|No| E["Push current index"]
    E --> A
    D -->|Yes| F["Return greatest measured area"]
```


## 10. Optimal Java code solution

Replace the starter `Result` class with this class. Keep the supplied `Solution` driver. 


```java
import java.util.List;

class Result {
    public static long largestRectangle(List<Integer> h) {
        int n = h.size();
        int[] heights = new int[n];
        int position = 0;
        for (int height : h) {
            heights[position++] = height;
        }

        int[] stack = new int[n];
        int size = 0;
        long best = 0;
        for (int right = 0; right <= n; right++) {
            int current = right == n ? 0 : heights[right];
            while (size > 0 && heights[stack[size - 1]] >= current) {
                int height = heights[stack[--size]];
                int left = size == 0 ? -1 : stack[size - 1];
                long width = right - left - 1L;
                best = Math.max(best, width * height);
            }
            if (right < n) {
                stack[size++] = right;
            }
        }
        return best;
    }
}
```

## 11. Code walkthrough

The stack keeps strictly increasing heights. Popping an equal height defers any wider candidate to the later bar. At the sentinel all remaining heights are positive and are closed without adding a real building.

## 12. Detailed dry run

### Input


```text
6
2 1 5 6 2 3
```

### Initial state

The stack of indices starts empty. Best area is zero.

### Step-by-step execution

| Right index | Height | Popped height × width | Stack after push | Best |
|---|---|---|---|---|
| 0 | 2 | — | [0] | 0 |
| 1 | 1 | 2 × 1 | [1] | 2 |
| 2 | 5 | — | [1,2] | 2 |
| 3 | 6 | — | [1,2,3] | 2 |
| 4 | 2 | 6 × 1, 5 × 2 | [1,4] | 10 |
| 5 | 3 | — | [1,4,5] | 10 |
| 6 | 0 | 3 × 1, 2 × 4, 1 × 6 | empty | 10 |

### Final output


```text
10
```

## 13. Proof of correctness

Each stack entry has only bars at least as tall between its closest earlier strictly shorter bar and the current scan position. A pop finds the first right bar no taller than that entry, with the new top as the earlier strictly shorter boundary. The measured interval therefore fits the popped height. To see that an optimum is measured, choose the rightmost occurrence of its minimum height within the maximal span of bars at least that high. Earlier equal entries can be popped, but this representative retains the same earlier strictly shorter boundary. Its next pop is at the first strictly shorter bar to its right or the sentinel, so it measures the whole span. Thus all measured areas are feasible and at least one attains the optimum.

## 14. Time and space complexity analysis

Let n be the number of heights.

### Time complexity

Copying and scanning take Θ(n). The nested loop is linear in aggregate because at most n indices are pushed and popped once.

### Space complexity

The height copy and stack use n ints each. No recursion or per-height object allocation is used.

### Approach comparison

| Approach | Time complexity | Auxiliary space | Advantages | Limitations |
|---|---|---|---|---|
| Baseline | O(n²) | O(1) | Simple reference solver | Still quadratic when tracking the minimum incrementally. |
| Divide and conquer | O(n log n) | O(n) | Suitable when a range-minimum structure already exists | More machinery than a stack |
| Recommended | O(n) | O(n) | Linear amortized stack processing | Stores unresolved indices |

## 15. Edge cases and boundary conditions

- A single bar uses width one.
- Increasing heights all need final processing.
- Decreasing heights resolve as new bars arrive.
- Equal-height plateaus use their full width.
- Large height × width exceeds int.

## 16. Test cases and expected results

A slash in the input or output column separates lines. Every listed case was executed locally through the HackerRank Java 8 starter driver. Additional examples were independently derived before execution.

| Test case | Input | Expected output | Purpose | Verification |
|---|---|---|---|---|
| TC01 | `5 / 1 2 3 4 5` | `9` | Official sample 1 | TESTED |
| TC02 | `1 / 6` | `6` | Singleton | TESTED |
| TC03 | `4 / 3 3 3 3` | `12` | Equal-height plateau | TESTED |
| TC04 | `3 / 3 1 3` | `3` | Valley between highs | TESTED |
| TC05 | `5 / 5 4 3 2 1` | `9` | Strictly decreasing | TESTED |

## 17. Common mistakes and interview pitfalls

- Width excludes both boundary positions.
- Finalize remaining bars even when no shorter real bar appears.
- Widen before multiplying.

## 18. Interview follow-up questions and answers

- Can you return rectangle bounds? Record left + 1, right − 1, and height on improvement.
- Can you read heights in a stream? Yes. Store height with its earliest usable index in the stack.
- How does this extend to a binary matrix? Treat consecutive vertical ones in each column as histogram heights per row.

## 19. Key takeaways and revision notes

A shorter bar closes earlier rectangles, and a sentinel closes the remaining ones. Time O(n), auxiliary space O(n).

## 20. References and validation status

- Specification **VERIFIED**. The canonical challenge page supplies the statement, constraints, samples, and Java 8 starter. [HackerRank challenge](https://www.hackerrank.com/challenges/largest-rectangle/problem).
- Java **COMPILED**. JDK 17 built the assembled starter with both `--release 8` and `--release 17`. The Java 8 build ran on JDK 8. The Java 17 build ran on JDK 17 and JDK 21.
- Official samples **TESTED**. 1 official sample input/output sets passed.
- Additional cases **TESTED**. 4 table cases and the dry run passed. 1 stress cases passed.
- Differential testing **DIFFERENTIAL_TESTED**. 100 generated stdin cases matched an independent reference using seed 1729. Reference method — Checking every interval with a running minimum height.
- HackerRank submission **UNVERIFIED**. No submission was made.
