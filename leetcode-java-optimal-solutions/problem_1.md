# LeetCode 1 — Two Sum

## 1. Problem Statement

Given an integer array `nums` and a target sum, return the zero-based indices of two distinct elements that add to the target. There is exactly one valid pair. The two indices may be returned in either order. The solution leaves the input unchanged.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 1 |
| Difficulty | Easy |
| Primary Pattern | Hashing |
| Supporting Patterns | Complement lookup |
| Data Structures | HashMap |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/two-sum/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `nums = [2,7,11,15], target = 9` | `[0,1]` | Values at indices 0 and 1 add to 9. |
| `nums = [3,3], target = 6` | `[0,1]` | The same value appears at two different indices. |

### Constraints

- `2 <= nums.length <= 10,000`.
- `-1,000,000,000 <= nums[i], target <= 1,000,000,000`.
- Exactly one pair exists. The bounds keep the complement in the range of Java `int`.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

Fix one element and the required partner is determined. If a pair exists, the second index encountered can find the first index among the values already seen.

### 2.2 Pattern Recognition

An unsorted input, an exact arithmetic relationship, and an original-index output suggest a hash lookup. The size bound makes pairwise enumeration expensive. Look for this pattern when a current value uniquely determines the value of a potential partner.

### 2.3 Optimal Strategy

Scan once with a value-to-index map containing the processed prefix. For each current value, query its complement before recording the current index. Return the recorded and current indices on a hit.

### 2.4 Why This Approach?

The complement lookup replaces a scan for every candidate. Storing original indices also avoids bookkeeping for a sort and uses linear additional storage.

## 3. Interview Explanation

I need two positions whose values add to the target. Once I know one of the values, I can subtract it from the target to get the other. I'll walk left to right and keep a map from each value I've already passed to an index where it occurred. For the current position, I look for the missing value before adding the current value. That ordering matters when the two numbers are equal, because any hit must come from an earlier position. When I get a hit, I have the two indices and can return right away. The guaranteed pair will be found when I reach its later index. The scan takes expected linear time and the map can hold a linear number of entries.

## 4. Step-by-Step Algorithm

1. Create an empty map from values to indices.
2. For each index, compute the target minus the current value and look for it in the map.
3. Return the matching earlier index and the current index when the lookup succeeds.
4. Otherwise record the current value and index and continue. The guaranteed pair makes the defensive exception unreachable on valid input.

## 5. Optimal Java Solution

```java
import java.util.HashMap;
import java.util.Map;

class Solution {
    public int[] twoSum(int[] nums, int target) {
        Map<Integer, Integer> indexByValue = new HashMap<>();

        for (int i = 0; i < nums.length; i++) {
            Integer partnerIndex = indexByValue.get(target - nums[i]);
            if (partnerIndex != null) {
                return new int[] {partnerIndex, i};
            }
            indexByValue.put(nums[i], i);
        }
        throw new IllegalArgumentException("Input must contain a valid pair");
    }
}
```

### Code Explanation

`indexByValue` stores only the processed prefix. A non-null `partnerIndex` is a witness for the sum and, by construction, precedes `i`. Index zero is boxed as a real value, so it is handled correctly by the null check.

## 6. Detailed Dry Run

### 6.1 Input

`nums = [4,-2,7,1], target = 5`.

### 6.2 Initial State

`indexByValue = {}` before index 0.

### 6.3 Execution Trace

| Index | Value | Complement | Lookup and state after |
| --- | --- | --- | --- |
| 0 | 4 | 1 | Miss, store `{4:0}`. |
| 1 | -2 | 7 | Miss, store `{4:0,-2:1}`. |
| 2 | 7 | -2 | Hit at 1, return `[1,2]`. |

### 6.4 Final State and Output

The map still represents the first two elements. The two distinct indices `[1,2]` refer to `-2 + 7 = 5`.

## 7. Correctness Reasoning

Before processing index `i`, the map contains an earlier index for each value in `nums[0..i-1]`. The empty map establishes this at 0. On a miss, inserting the current value preserves it for the next index. A hit identifies distinct positions with the required sum. If the valid pair has indices `p < q`, the value at `p` is represented by the time `q` is processed, so the algorithm returns by that point.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Equal values | `[3,3], 6` | `[0,1]` | Requires distinct indices for one value. |
| Negatives | `[-4,-1,5], -5` | `[0,1]` | Supports negative targets. |
| Magnitude | `[-1000000000,1000000000], 0` | `[0,1]` | Covers the domain extrema. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

The target specifies an exact sum and the requested result uses input indices.

### 9.2 Problem-Solving Mental Model

Ask which information about the past will let the current element finish the answer. The map needs a representative index for each seen value.

### 9.3 Key Insight to Remember

A pair becomes discoverable exactly when its later element arrives.

### 9.4 Common Mistakes and Pitfalls

Inserting first can allow an index to match itself when the value is half the target. Returning the numbers loses the required positions.

### 9.5 Interviewer Expectations

Show why the lookup witnesses two distinct indices and qualify the time bound by the hash table's average behavior.

### 9.6 Pattern Transfer

LeetCode 560 — Subarray Sum Equals K also looks for a complement in the past. Its map must store frequencies because each earlier occurrence contributes a separate answer.

### 9.7 Memory Hook

Look up the complement before saving yourself.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**Expected O(n).** One lookup and at most one insertion per entry. Well-distributed hashing gives constant expected lookup cost, and growth is amortized. An insertion that triggers a resize can take linear time.

### 10.2 Space Complexity

**O(n) auxiliary.** Up to n distinct keys and their indices are stored. **O(1) output.** The return array always holds two indices.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | Expected O(n) | One lookup and at most one insertion per entry. Well-distributed hashing gives constant expected lookup cost, and growth is amortized. An insertion that triggers a resize can take linear time. |
| Auxiliary Space | O(n) | Up to n distinct keys and their indices are stored. |
| Output Space | O(1) | The return array always holds two indices. |

## 11. Quick Revision Notes

- Pattern and state — complement hashing with a value-to-index map.
- Invariant — every processed value has an earlier index in the map.
- Boundary — two equal values can form the unique pair.
- Pitfall — querying after insertion permits self-pairing.
- Time Expected O(n). Auxiliary space O(n).
- Look up the complement before saving yourself.

## 12. References

- [LeetCode 1 — Two Sum](https://leetcode.com/problems/two-sum/description/)
- [Oracle Java 21 HashMap documentation](https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/util/HashMap.html)
