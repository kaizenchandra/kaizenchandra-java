# LeetCode 40 — Combination Sum II

## 1. Problem Statement

Return all distinct combinations of the given positive candidates whose values sum to target. Each input occurrence can be used once at most, while repeated values may occur in a combination when enough copies exist. The order within a combination is irrelevant, as is result-list order. Preserve the input.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 40 |
| Difficulty | Medium |
| Primary Pattern | Backtracking |
| Supporting Patterns | Multiset enumeration, bounded target |
| Data Structures | Frequency array and path buffer |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/combination-sum-ii/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `candidates=[10,1,2,7,6,1,5], target=8` | `[[1,1,6],[1,2,5],[1,7],[2,6]]` | Equal candidate occurrences do not duplicate combinations. |
| `candidates=[2,5,2,1,2], target=5` | `[[1,2,2],[5]]` | Two copies of 2 may be selected. |

### Constraints

- `1 ≤ candidates.length ≤ 100`; values lie from 1 through 50, and target is from 1 through 30.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

A combination can be represented by its sorted sequence of values. If the next choice can never be smaller than the previous one, equal elements need only one branch per depth.

### 2.2 Pattern Recognition

The request is to enumerate multiset selections, not index choices. Small positive target and bounded values allow a direct count table.

### 2.3 Optimal Strategy

Count candidates at most target. Backtrack with remaining sum, minimum next allowed value, and available frequencies. Append one available value, recurse from its value, and restore the frequency afterward.

### 2.4 Why This Approach?

Frequency-based choices avoid sorting the input and prevent duplicate copies from creating repeated paths. Positive weights stop branches as soon as the remainder reaches zero or no allowed value fits.

## 3. Interview Explanation

I would enumerate combinations in nondecreasing order. That gives every unordered answer one canonical sequence. I count how many copies of each relevant value exist, since choosing one copy of a duplicate is indistinguishable from choosing another. At each state I know the remaining target and the smallest next value I am allowed to choose. I try each available value that fits, decrement its count, and recurse with that value as the lower bound. Keeping the same lower bound allows additional copies if they exist. I restore the count and remove the choice on return. When the remaining sum is zero I copy the path into the answer. The target limits depth because all values are positive, and the exploration depends on the number of partial combinations.

## 4. Step-by-Step Algorithm

1. Build counts for candidate values not exceeding target.
2. Start with an empty path, full remaining sum, and minimum choice one.
3. Try each available value from the minimum through the remaining sum, decrement its count, and append it.
4. Recurse with reduced sum and the same chosen value as the next minimum. Restore the count and path afterward.
5. When the remaining sum is zero, copy the completed path.

## 5. Optimal Java Solution

```java
import java.util.ArrayList;
import java.util.List;

class Solution {
    public List<List<Integer>> combinationSum2(int[] candidates, int target) {
        int[] remaining = new int[target + 1];
        for (int value : candidates) {
            if (value <= target) {
                remaining[value]++;
            }
        }
        List<List<Integer>> result = new ArrayList<>();
        build(1, target, remaining, new ArrayList<>(), result);
        return result;
    }

    private void build(int minimum, int sum, int[] remaining, List<Integer> path,
                       List<List<Integer>> result) {
        if (sum == 0) {
            result.add(new ArrayList<>(path));
            return;
        }
        for (int value = minimum; value <= sum; value++) {
            if (remaining[value] > 0) {
                remaining[value]--;
                path.add(value);
                build(value, sum - value, remaining, path, result);
                path.remove(path.size() - 1);
                remaining[value]++;
            }
        }
    }
}
```

### Code Explanation

A path may reuse a value only while its remaining occurrence count is positive. The ascending loop plus new minimum choice prevents permutations of a combination from being visited.

## 6. Detailed Dry Run

### 6.1 Input

`candidates=[2,5,2,1,2], target=5`.

### 6.2 Initial State

Counts through target are {1:1,2:3,5:1}. Path empty, remainder 5.

```mermaid
flowchart TD
    A["Remainder 5"] --> B["Choose 1, remainder 4"] --> C["Choose 2, remainder 2"] --> D["Choose 2: emit 1,2,2"]
    A --> E["Choose 2, remainder 3"] --> F["Choose 2; remainder 1 cannot fit another 2"]
    A --> G["Choose 5: emit 5"]
```

### 6.3 Execution Trace

| Path branch | Remaining | Next choices or action |
| --- | --- | --- |
| [1] | 4 | Choose 2 |
| [1,2] | 2 | Choose 2 |
| [1,2,2] | 0 | Emit and restore |
| [2] then [2,2] | 3 then 1 | No completion with values at least 2 |
| [5] | 0 | Emit |

### 6.4 Final State and Output

Return `[[1,2,2],[5]]`.

## 7. Correctness Reasoning

Every recursive path is nondecreasing and uses no more copies than the original counts. A leaf totaling target is therefore a valid combination. Any valid combination has one nondecreasing ordering whose next entry is available and at most the remainder at each depth, so the search reaches it. One branch per distinct value makes that path unique.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Repeated ones | `[1,1,1],2` | `[[1,1]]` | Use allowed multiple copies exactly once. |
| No match | `[3,4],2` | `[]` | All values too large. |
| Single match | `[30],30` | `[[30]]` | Maximum target. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Unique combinations of duplicate candidates call for value counts and canonical order.

### 9.2 Problem-Solving Mental Model

Use the remaining sum for pruning and track copies only by value.

### 9.3 Key Insight to Remember

A nondecreasing choice rule gives one traversal path for every multiset.

### 9.4 Common Mistakes and Pitfalls

Restore both the path and counts. Do not forbid the same next value when more copies are available.

### 9.5 Interviewer Expectations

Prove uniqueness by ordering and address output-sensitive backtracking cost.

### 9.6 Pattern Transfer

Combination Sum (39) permits unlimited reuse, unlike this bounded-copy search.

### 9.7 Memory Hook

Try available values in sorted order and restore counts on return.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**O(n+TB+Z).** For n candidates, target T, B visited partial combinations, and Z emitted elements, count the input once and scan at most T possible values per search state. B is bounded by the number of integer partitions of sums from 0 through T. No claim of polynomial enumeration is needed.

### 10.2 Space Complexity

**O(T) auxiliary.** Counts and path space are bounded by T and recursion depth by T+1. **O(Z) output.** Return all combinations, storing each emitted value.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | O(n+TB+Z) | For n candidates, target T, B visited partial combinations, and Z emitted elements, count the input once and scan at most T possible values per search state. B is bounded by the number of integer partitions of sums from 0 through T. No claim of polynomial enumeration is needed. |
| Auxiliary Space | O(T) | Counts and path space are bounded by T and recursion depth by T+1. |
| Output Space | O(Z) | Return all combinations, storing each emitted value. |

## 11. Quick Revision Notes

- Pattern is positive-target multiset backtracking.
- Each recursive call reduces the remaining sum.
- Time O(n+TB+Z). Auxiliary space O(T).
- Try available values in sorted order and restore counts on return.

## 12. References

- [LeetCode 40 — Combination Sum II](https://leetcode.com/problems/combination-sum-ii/description/)
