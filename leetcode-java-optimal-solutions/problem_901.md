# LeetCode 901 — Online Stock Span

## 1. Problem Statement

Implement `StockSpanner()` and `int next(int price)`. For each new daily price, return the number of consecutive days ending today whose prices are at most today's price. Calls arrive in chronological order and each call includes the current day in its own span.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 901 |
| Difficulty | Medium |
| Primary Pattern | Monotonic Stack |
| Supporting Patterns | Online data structure, amortized analysis |
| Data Structures | Two primitive arrays |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/online-stock-span/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `next: 100,80,60,70,60,75,85` | `1,1,1,2,1,4,6` | A strictly greater previous price stops the span. |
| `next: 20,20,19` | `1,2,1` | Equal prices extend a span. |

### Constraints

- `1 ≤ price ≤ 100,000`; at most 10,000 calls to next.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

When a previously computed block ends at a price no greater than today, its entire span also qualifies today. Merge those blocks instead of scanning individual days.

### 2.2 Pattern Recognition

A nearest previous strictly greater value in an online sequence suggests a decreasing stack. The associated block size is reusable across queries.

### 2.3 Optimal Strategy

Store each surviving price with the size of its contiguous block. Pop while its price is at most the incoming price, adding its span to today's span. Push the merged block.

### 2.4 Why This Approach?

Every consumed block is absorbed permanently into a current representative. Each observation contributes at most one push and one pop over the entire call sequence.

## 3. Interview Explanation

I would keep a decreasing stack of prices with a span beside each price. Each entry summarizes a contiguous block ending at that price, and every price in the block is at most its representative. When a new price comes in, I start its span at one. If the top representative is at most today's price, the whole block qualifies, so I add the stored span and pop it. I continue until I see a strictly greater price or the stack is empty, then push the new combined block. That strictly greater representative is exactly where the current consecutive span must stop. A call can pop many entries, but each entry can be popped only once. The amortized update is constant time and worst-case storage is linear in observations.

## 4. Step-by-Step Algorithm

1. Start the span at one.
2. While the stack top price is at most the new price, pop its block and add its span.
3. Grow the two backing arrays together if the active prefix fills their capacity.
4. Push the new price and span and return the span.

## 5. Optimal Java Solution

```java
import java.util.Arrays;

class StockSpanner {
    private int[] prices = new int[8];
    private int[] spans = new int[8];
    private int size;

    public int next(int price) {
        int span = 1;
        while (size > 0 && prices[size - 1] <= price) {
            span += spans[--size];
        }
        if (size == prices.length) {
            prices = Arrays.copyOf(prices, size * 2);
            spans = Arrays.copyOf(spans, size * 2);
        }
        prices[size] = price;
        spans[size++] = span;
        return span;
    }
}
```

### Code Explanation

Parallel arrays avoid per-entry boxing and allocation. Strictly decreasing representatives follow from popping on equality as well as on lower prices.

## 6. Detailed Dry Run

### 6.1 Input

Calls for `[100,80,60,70,60,75,85]`.

### 6.2 Initial State

The active stack is empty. Its arrays initially hold eight entries.

```mermaid
flowchart LR
    A["Before 75: 100:1, 80:1, 70:2, 60:1"] --> B["Pop 60:1 and 70:2"]
    B --> C["80 blocks; push 75:4"]
```

### 6.3 Execution Trace

| Price | Popped price:span pairs | Pushed span | Active prices bottom first |
| --- | --- | --- | --- |
| 100 | None | 1 | 100 |
| 80 | None | 1 | 100,80 |
| 60 | None | 1 | 100,80,60 |
| 70 | 60:1 | 2 | 100,80,70 |
| 60 | None | 1 | 100,80,70,60 |
| 75 | 60:1,70:2 | 4 | 100,80,75 |
| 85 | 75:4,80:1 | 6 | 100,85 |

### 6.4 Final State and Output

Returned spans are `[1,1,1,2,1,4,6]`.

## 7. Correctness Reasoning

Before the call, the blocks partition all previous observations in chronological order and each block maximum is its representative. Popping a qualifying top block includes its complete consecutive suffix. The first strictly greater representative ends immediately before those popped blocks and cannot be included. The new merged block's maximum is today's price, so the partition and decreasing order are restored.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| First call | `[5]` | `[1]` | Initial span. |
| Equal prices | `[2,2,2]` | `[1,2,3]` | Pop equal entries. |
| Decreasing prices | `[4,3,2]` | `[1,1,1]` | Greater blockers remain. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

The previous strictly greater price is the only blocking boundary.

### 9.2 Problem-Solving Mental Model

Ask what earlier work can be reused when an entire summarized block satisfies today's price.

### 9.3 Key Insight to Remember

A popped entry represents its entire previous span, not just one day.

### 9.4 Common Mistakes and Pitfalls

Include today, pop on equality, and add the old span rather than incrementing by one.

### 9.5 Interviewer Expectations

Describe the block partition invariant and distinguish one-call worst case from amortized cost.

### 9.6 Pattern Transfer

Daily Temperatures (739) also uses a monotonic stack to locate strict price-like thresholds.

### 9.7 Memory Hook

Swallow every no-higher block and add its days.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**Constructor O(1), next amortized O(1).** Every group is pushed once and popped at most once. Array growth copies geometrically larger buffers. A single call can take O(t) after t observations.

### 10.2 Space Complexity

**O(t) auxiliary.** The stack can retain t groups in a strictly decreasing stream. **O(1) per call output.** Return a span length.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | Constructor O(1), next amortized O(1) | Every group is pushed once and popped at most once. Array growth copies geometrically larger buffers. A single call can take O(t) after t observations. |
| Auxiliary Space | O(t) | The stack can retain t groups in a strictly decreasing stream. |
| Output Space | O(1) per call | Return a span length. |

## 11. Quick Revision Notes

- Pattern is a decreasing stack of compressed blocks.
- Equality extends the span. The first greater representative blocks it.
- Time Constructor O(1), next amortized O(1). Auxiliary space O(t).
- Swallow every no-higher block and add its days.

## 12. References

- [LeetCode 901 — Online Stock Span](https://leetcode.com/problems/online-stock-span/description/)
