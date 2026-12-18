# LeetCode 904 — Fruit Into Baskets

## 1. Problem Statement

Start at any tree and move to the right, collecting one fruit from every visited tree. Two baskets each hold an unlimited quantity of a single fruit type. Stop when the next tree has a third type. Return the largest number of fruits that can be collected. The array is preserved.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 904 |
| Difficulty | Medium |
| Primary Pattern | Sliding Window |
| Supporting Patterns | Trailing-run tracking; two distinct types |
| Data Structures | Integer array and scalar state |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/fruit-into-baskets/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `[1,2,1]` | 3 | The two baskets hold types 1 and 2. |
| `[0,1,2,2]` | 3 | Starting at index 1 takes types 1 and 2. |

### Constraints

- `1 <= fruits.length <= 100,000` and `0 <= fruits[i] < fruits.length`.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

When a third type appears, the only suffix of the old window that can join it consists of the trailing run of the most recent type.

### 2.2 Pattern Recognition

The collection rule is a longest contiguous segment with at most two distinct types. The fixed limit of two lets the state track the last group instead of a general-purpose map.

### 2.3 Optimal Strategy

Maintain the best valid suffix length and the two types in that suffix, ordered by most recent appearance. Track the length of the trailing run. Extend for a known type, or reset the suffix length to trailing run plus one for a new type.

### 2.4 Why This Approach?

The run length tells exactly where the shortened window begins, without revisiting the intervening entries or allocating frequency storage.

## 3. Interview Explanation

I’ll map the basket rule to finding a longest substring of trees with at most two types. I’ll maintain the longest valid suffix as I add each tree. If its fruit is one of the suffix’s current types, I can extend the suffix. If it’s a third type, I have to drop everything before the final run of the previous fruit. Any earlier start would still contain both old types and now the new one as well. I track that trailing run length, so I can compute the new suffix length without searching backward. I update the two stored types by recency and remember the largest suffix. That yields linear time and constant extra space.

## 4. Step-by-Step Algorithm

1. Initialize the two type IDs to sentinel −1 and lengths to zero.
2. For each fruit, extend the suffix if it matches a stored type. Otherwise reset its length to trailing run plus one.
3. Extend the run if the fruit repeats the latest type. Otherwise move the latest type into the other slot, set the latest type to the incoming fruit, and reset run to one.
4. Update and return the largest suffix length.

## 5. Optimal Java Solution

```java
class Solution {
    public int totalFruit(int[] fruits) {
        int latest = -1;
        int other = -1;
        int run = 0;
        int suffix = 0;
        int best = 0;
        for (int fruit : fruits) {
            suffix = fruit == latest || fruit == other ? suffix + 1 : run + 1;
            if (fruit == latest) {
                run++;
            } else {
                other = latest;
                latest = fruit;
                run = 1;
            }
            best = Math.max(best, suffix);
        }
        return best;
    }
}
```

### Code Explanation

The latest type always describes the final run. On a change, the old latest type is the correct other type, even when the incoming type was already in the window.

## 6. Detailed Dry Run

### 6.1 Input

`fruits=[1,2,1,1,3,3,3]`.

### 6.2 Initial State

Both types −1, suffix length and run length 0.

### 6.3 Execution Trace

| Fruit | Latest, other | Ending run | Valid suffix length | Best |
| --- | --- | --- | --- | --- |
| 1 | 1,−1 | 1 | 1 | 1 |
| 2 | 2,1 | 1 | 2 | 2 |
| 1 | 1,2 | 1 | 3 | 3 |
| 1 | 1,2 | 2 | 4 | 4 |
| 3 | 3,1 | 1 | 3 | 4 |
| 3 | 3,1 | 2 | 4 | 4 |
| 3 | 3,1 | 3 | 5 | 5 |

### 6.4 Final State and Output

Return 5 for the final suffix `[1,1,3,3,3]`.

## 7. Correctness Reasoning

Before each new fruit, the state describes the longest valid suffix and its final run. A known fruit extends that suffix, and no longer suffix can appear because its prior part would already have been invalid. For an unknown fruit, the final run plus the new fruit fits. Starting before that run inside the old suffix would include the other old type and yield three. Starting even earlier is also invalid. Updating recency and the run preserves the state, so taking the maximum of all suffix lengths gives the answer.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| One type | `[0,0,0]` | 3 | One basket suffices. |
| Alternating two | `[1,2,1,2]` | 4 | Never discard part of the suffix. |
| Every type changes | `[0,1,2,3]` | 2 | Third types repeatedly force reset. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

The desired segment is contiguous and the two-type limit is fixed.

### 9.2 Problem-Solving Mental Model

When a new type arrives, identify the longest suffix that retains only one old type.

### 9.3 Key Insight to Remember

A third type keeps exactly the trailing run of the previous type.

### 9.4 Common Mistakes and Pitfalls

Keeping the entire old suffix on a third type violates the basket limit. Updating the run before using its old length loses the needed boundary.

### 9.5 Interviewer Expectations

Explain why the two-type special case can replace a frequency map.

### 9.6 Pattern Transfer

The generalized longest window with at most k distinct types uses a map when k is no longer fixed at two.

### 9.7 Memory Hook

A new third type keeps the last run and starts a new one.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**Θ(n) worst case.** Process n trees once, with constant work per tree.

### 10.2 Space Complexity

**O(1) auxiliary.** Track two types, a trailing run, and two window lengths. **O(1) output.** Return one maximum count.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | Θ(n) worst case | Process n trees once, with constant work per tree. |
| Auxiliary Space | O(1) | Track two types, a trailing run, and two window lengths. |
| Output Space | O(1) | Return one maximum count. |

## 11. Quick Revision Notes

- Pattern and state — longest valid suffix plus last run.
- Invariant — the two stored types describe the suffix.
- Boundary — a suffix may use one basket only.
- Pitfall — reset using the previous run length.
- Time Θ(n) worst case. Auxiliary space O(1).
- A new third type keeps the last run and starts a new one.

## 12. References

- [LeetCode 904 — Fruit Into Baskets](https://leetcode.com/problems/fruit-into-baskets/description/)
