# LeetCode 3356 — Zero Array Transformation II

## 1. Problem Statement

Each query [l,r,val] permits an independent integer decrease between 0 and val at each index from l to r inclusive. Find the smallest number k of first queries in their given order that can turn every entry of nums to zero. Return −1 when applying all queries cannot do so. The method does not mutate either input.

### Problem Information

| Attribute | Details |
| --- | --- |
| LeetCode Number | 3356 |
| Difficulty | Medium |
| Primary Pattern | Difference Array |
| Supporting Patterns | Greedy prefix consumption, two pointers |
| Data Structures | Primitive deferred-capacity array |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/zero-array-transformation-ii/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| nums = [2,0,2], queries = [[0,2,1],[0,2,1],[1,1,3]] | 2 | The first two queries provide two units to both nonzero indices. |
| nums = [4,3,2,1], queries = [[1,3,2],[0,2,1]] | −1 | Index zero can decrease by at most one. |

### Constraints

- 1 ≤ nums.length, queries.length ≤ 100,000 and 0 ≤ nums[i] ≤ 500,000.
- Every query has three entries, 0 ≤ l ≤ r < nums.length, and 1 ≤ val ≤ 5.
- Per-index capacity is at most 500,000. Independent decrements make maximum capacity the only quantity needed at each index.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

A prefix is feasible exactly when each index has cumulative decrement capacity at least its value. While scanning the indices, consume the next query only when the current index fails that test. Earlier indices stay feasible as the prefix grows.

### 2.2 Pattern Recognition

This is a minimum ordered-prefix question whose per-index condition is monotone. The queries add capacity on ranges, so a difference array tracks the running total while updates are introduced.

### 2.3 Optimal Strategy

At each index fold in its deferred capacity change. While capacity is insufficient, consume queries in order. Skip a query that ends before the current index. Otherwise trim its left endpoint to the current or a future index, add its start and end effects, and recheck. Return the consumed count after the last index.

### 2.4 Why This Approach?

Each extra query is forced by a witnessed deficit. Recording range changes once avoids checking all indices again whenever the query prefix grows.

## 3. Interview Explanation

I would translate the operation into a capacity check. A query contributes up to its value at every covered index independently, so a prefix works exactly when each index has enough cumulative capacity. I scan the array from left to right and keep the smallest prefix that has satisfied all positions seen so far. If capacity is too low at the current position, I must consume more queries in their original order. I apply each new query only to the unprocessed part of its range, using a difference array to add and expire its contribution. Earlier positions stay feasible as the prefix grows. If I exhaust the queries while still short, I return minus one. Otherwise the number consumed is minimal, and the scan is linear.

## 4. Step-by-Step Algorithm

1. Allocate a zeroed difference array with one end sentinel. Set running capacity and consumed query count to zero.
2. For each index, apply its already scheduled difference to the running capacity.
3. While capacity is below nums[index], return −1 if no query remains, otherwise consume the next one.
4. If the query ends before the current index, continue without updating capacity.
5. If it starts at or before the current index, add its value to the running capacity. Otherwise schedule its value at the future left endpoint. Schedule subtraction at right+1.
6. When capacity suffices, advance to the next index. Return the consumed count.

## 5. Optimal Java Solution

```java
class Solution {
    public int minZeroArray(int[] nums, int[][] queries) {
        int[] difference = new int[nums.length + 1];
        int capacity = 0;
        int used = 0;
        for (int index = 0; index < nums.length; index++) {
            capacity += difference[index];
            while (capacity < nums[index]) {
                if (used == queries.length) {
                    return -1;
                }
                int[] query = queries[used++];
                int end = query[1];
                int amount = query[2];
                if (end < index) {
                    continue;
                }
                if (query[0] <= index) {
                    capacity += amount;
                } else {
                    difference[query[0]] += amount;
                }
                difference[end + 1] -= amount;
            }
        }
        return used;
    }
}
```

### Code Explanation

The scan applies difference[index] before entering the loop, so newly consumed ranges that start at the current index change running capacity directly. Earlier starts are implicitly clipped to the current index. A query that misses the index may still contribute later.

## 6. Detailed Dry Run

### 6.1 Input

nums = [0,2,2], queries = [[0,0,1],[2,2,1],[0,2,2],[1,1,2]].

### 6.2 Initial State

All difference entries and running capacity are zero. No query has been consumed.

### 6.3 Execution Trace

| Index | Starting capacity | Query consumed | Applied effect | Capacity after action | Prefix length |
| --- | --- | --- | --- | --- | --- |
| 0 | 0 | None | Demand is zero | 0 | 0 |
| 1 | 0 | [0,0,1] | Expired range, skip | 0 | 1 |
| 1 | 0 | [2,2,1] | Schedule +1 at 2 and −1 at 3 | 0 | 2 |
| 1 | 0 | [0,2,2] | Add 2 now and −2 at 3 | 2 | 3 |
| 2 | 3 | None | Apply scheduled +1, meet demand 2 | 3 | 3 |

### 6.4 Final State and Output

Return 3. The first two queries supply no capacity at index 1, forcing the third.

## 7. Correctness Reasoning

At any index, the running value is exactly the capacity delivered there by the consumed prefix because each applicable query contributes one start and one past-end change. Previously checked positions remain feasible when more queries are appended. Initially the empty prefix is the smallest feasible prefix for no positions. At a deficit, the current prefix fails at the witnessed index, so any feasible prefix must be strictly longer. Consuming in order until the index is feasible therefore finds the smallest prefix satisfying all checked indices. By induction this is the smallest prefix for the whole array. Exhausting the queries with a deficit proves impossibility. Independent integer decreases allow choosing an exact sum up to available capacity, which makes the capacity criterion sufficient.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Already zero | [0] and [[0,0,1]] | 0 | No query needed. |
| Single sufficient query | [5] and [[0,0,5]] | 1 | Inclusive singleton range. |
| Impossible | [4,3,2,1] and [[1,3,2],[0,2,1]] | −1 | Capacity deficit outlives queries. |
| Deferred coverage | [0,2,2] and [[0,0,1],[2,2,1],[0,2,2],[1,1,2]] | 3 | Carry queries that miss the current index into later positions. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Look for independent decrements, ordered prefix selection, and monotone additive coverage.

### 9.2 Problem-Solving Mental Model

Identify a certificate that a prefix is too short. Keep scanning that index while extending the prefix and record only changes to future capacities.

### 9.3 Key Insight to Remember

A single insufficient index forces more queries, and adding them never invalidates earlier positions.

### 9.4 Common Mistakes and Pitfalls

Consume queries even if they miss the current index. Keep future contributions and use right+1 as the expiration.

### 9.5 Interviewer Expectations

Prove both directions of the capacity criterion and explain why each prefix extension is necessary.

### 9.6 Pattern Transfer

The same approach applies to minimum event prefixes satisfying independent demands over a line when each event adds a nonnegative range contribution.

### 9.7 Memory Hook

Only a deficit opens the next query.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**O(n+q) worst case.** Visit n indices and consume each of the q queries at most once. Each query requires at most two difference updates.

### 10.2 Space Complexity

**O(n) auxiliary.** One difference array carries scheduled capacities through the scan. **O(1) output.** Return a prefix length or −1.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
| --- | --- | --- |
| Time Complexity | O(n+q) worst case | Visit n indices and consume each of the q queries at most once. Each query requires at most two difference updates. |
| Auxiliary Space | O(n) | One difference array carries scheduled capacities through the scan. |
| Output Space | O(1) | Return a prefix length or −1. |

## 11. Quick Revision Notes

- Pattern: greedy ordered prefix with range differences.
- Each index witnesses a necessary extension when its capacity is too low.
- Preserve future range effects and allow prefix length zero.
- O(n+q) worst case time, O(n) auxiliary space.
- Only a deficit opens the next query.

## 12. References

- [LeetCode 3356 — Zero Array Transformation II](https://leetcode.com/problems/zero-array-transformation-ii/description/)
