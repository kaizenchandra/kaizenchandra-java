# LeetCode 398 — Random Pick Index

## 1. Problem Statement

Implement `Solution(int[] nums)` and `int pick(int target)`. A call receives a value known to exist in the constructor's input and returns one of its original indices. All matching indices must have equal probability. The constructor leaves the input unchanged.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 398 |
| Difficulty | Medium |
| Primary Pattern | Randomized Algorithms |
| Supporting Patterns | Hashing, preprocessing |
| Data Structures | Map from values to primitive position arrays |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/random-pick-index/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `nums=[1,2,3,3,3], pick(3)` | `2, 3, or 4` | Each valid position is returned with probability one third. |
| `nums=[1,2,3,3,3], pick(1)` | `0` | This target has just one index. |

### Constraints

- `1 ≤ nums.length ≤ 20,000`. Elements cover the signed 32-bit integer range.
- Every target exists and there are at most 10,000 pick calls.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

A target's matching indices form a compact set you can precompute. Uniformly select an array slot to uniformly select its corresponding position.

### 2.2 Pattern Recognition

The data stays fixed across many queries and values can repeat. Preprocessing spends linear memory to avoid rescanning the input on each query.

### 2.3 Optimal Strategy

Count each value, allocate one exact-sized int array per value, and fill it with all matching positions using the count as a descending write index. On pick, retrieve the bucket and draw a uniform bounded index.

### 2.4 Why This Approach?

Each original position is represented once and boxing of positions is avoided. Worst-case input and pick counts make preprocessing worthwhile for query latency.

## 3. Interview Explanation

I would preprocess the array because the same data can receive many pick calls. For each distinct value I keep a primitive array of its original positions. I make a pass to count occurrences, allocate exact-sized buckets, then use a second pass to fill them. That keeps every position once, including duplicates of the same value. A pick looks up the target's bucket and draws a uniformly distributed slot from zero up to its length, exclusive. Every matching index corresponds to exactly one slot, so each has the same probability. A one-element bucket always gives its only index. This trades linear storage and expected linear construction for expected constant time per query, while keeping the original array unmodified.

## 4. Step-by-Step Algorithm

1. Count occurrences of every distinct value in a hash map of buckets.
2. Allocate a primitive position array for each bucket of the counted size.
3. Visit the input by index, decrementing the bucket's remaining count and storing the index in that slot.
4. For a pick, retrieve the promised existing bucket and return the position from a uniformly random slot.

## 5. Optimal Java Solution

```java
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;

class Solution {
    private static class Bucket {
        int remaining;
        int[] positions;
    }

    private final Map<Integer, Bucket> buckets = new HashMap<>();

    public Solution(int[] nums) {
        for (int value : nums) {
            buckets.computeIfAbsent(value, key -> new Bucket()).remaining++;
        }
        for (Bucket bucket : buckets.values()) {
            bucket.positions = new int[bucket.remaining];
        }
        for (int index = 0; index < nums.length; index++) {
            Bucket bucket = buckets.get(nums[index]);
            bucket.positions[--bucket.remaining] = index;
        }
    }

    public int pick(int target) {
        int[] positions = buckets.get(target).positions;
        int slot = ThreadLocalRandom.current().nextInt(positions.length);
        return positions[slot];
    }
}
```

### Code Explanation

The same `remaining` counter becomes a write cursor after allocation, filling positions in reverse encounter order. The random API uses an exclusive bound, exactly matching the length of the nonempty position array.

## 6. Detailed Dry Run

### 6.1 Input

`nums=[1,2,3,3,3]`, query `pick(3)`.

### 6.2 Initial State

Occurrence counts are 1 for value 1, 1 for value 2, and 3 for value 3. Buckets of those lengths are allocated.

### 6.3 Execution Trace

| Input index | Value | Write slot | Initialized slots for that value |
| --- | --- | --- | --- |
| 0 | 1 | 0 | [0] |
| 1 | 2 | 0 | [1] |
| 2 | 3 | 2 | [_,_,2] |
| 3 | 3 | 1 | [_,3,2] |
| 4 | 3 | 0 | [4,3,2] |
| Pick draw example | 3 | 1 | Returns 3 |

### 6.4 Final State and Output

For target 3, slots 0, 1, and 2 yield indices 4, 3, and 2 respectively, each with probability 1/3.

## 7. Correctness Reasoning

The count equals the number of input positions for its bucket. Each subsequent write decrements the cursor once, so no matching occurrence is missed or overwritten and every stored index is valid. The uniform random slot maps bijectively to those indices. Thus the induced output distribution is uniform for each target.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Only index | `[-2147483648], pick(-2147483648)` | `0` | Signed extreme and deterministic singleton. |
| Every position equal | `[7,7,7], pick(7)` | `0,1,2 each with probability 1/3` | Uniformity over positions. |
| Unique among duplicates | `[5,1,5], pick(1)` | `1` | Lookup isolates only the requested value. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Static input, repeated lookups, and uniformity over occurrences suggest preprocessing per-value index buckets.

### 9.2 Problem-Solving Mental Model

Design a one-to-one mapping from a uniform integer range to the set of all valid outcomes.

### 9.3 Key Insight to Remember

Uniform choice over array slots is uniform choice over original indices when the bucket is exact.

### 9.4 Common Mistakes and Pitfalls

Keep indices rather than only values. Do not apply a remainder to an unbounded random integer or use an inclusive length bound.

### 9.5 Interviewer Expectations

Justify the probability distribution and compare constructor and query costs with a scan-based strategy at a conceptual level.

### 9.6 Pattern Transfer

Linked List Random Node (382) poses uniform selection when efficient index access is unavailable.

### 9.7 Memory Hook

Build one index bucket per value and sample its slots uniformly.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**Constructor expected O(n); pick expected O(1).** For n values, counting, allocating, and filling process O(n) total entries with expected amortized hash operations. Each pick does one lookup and one bounded random draw. Adverse hashing can raise costs, and rejection inside the bounded draw has no finite deterministic iteration bound.

### 10.2 Space Complexity

**O(n) auxiliary.** All buckets together hold n primitive positions, plus one bucket per distinct input value. **O(1) output.** Each pick returns a single index.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | Constructor expected O(n); pick expected O(1) | For n values, counting, allocating, and filling process O(n) total entries with expected amortized hash operations. Each pick does one lookup and one bounded random draw. Adverse hashing can raise costs, and rejection inside the bounded draw has no finite deterministic iteration bound. |
| Auxiliary Space | O(n) | All buckets together hold n primitive positions, plus one bucket per distinct input value. |
| Output Space | O(1) | Each pick returns a single index. |

## 11. Quick Revision Notes

- Pattern: indexed randomized lookup.
- State: exact primitive position buckets.
- Every valid index has one slot and one equal chance.
- Expected O(n) construction, expected O(1) pick, O(n) storage.
- Hook: map values to uniform slots.
- Time Constructor expected O(n); pick expected O(1). Auxiliary space O(n).
- Build one index bucket per value and sample its slots uniformly.

## 12. References

- [LeetCode 398 — Random Pick Index](https://leetcode.com/problems/random-pick-index/description/)
- [Oracle Java 21 HashMap documentation](https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/util/HashMap.html)
