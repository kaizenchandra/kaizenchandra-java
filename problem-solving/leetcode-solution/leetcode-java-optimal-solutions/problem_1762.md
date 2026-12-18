# LeetCode 1762 — Buildings With an Ocean View

## 1. Problem Statement

Buildings are listed from left to right, with the ocean to their right. A building has an ocean view exactly when every building after it is strictly shorter. Return the zero-based indices with a view in increasing order. Leave the input unchanged.

### Problem Information

| Attribute | Details |
| --- | --- |
| LeetCode Number | 1762 |
| Difficulty | Medium |
| Primary Pattern | Arrays and Strings |
| Supporting Patterns | Suffix maximum, reverse scan |
| Data Structures | Input array and output index array |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/buildings-with-an-ocean-view/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| [4,2,3,3,1] | [0,3,4] | Index 2 is blocked by an equal height at index 3. |
| [1,2,3] | [2] | Only the rightmost building has a view. |

### Constraints

The official contract is premium-restricted. The bounds below are reported by the public technical reference and could not be checked directly on LeetCode. [LeetCode Wiki #1762](https://leetcode.doocs.org/en/lc/1762/)

- The public reference reports 1 to 100,000 heights, each an integer in [1,1,000,000,000].
- The positive domain permits a zero initial suffix maximum.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

A building only needs to exceed the largest height to its right. Scanning from the ocean side makes that maximum available in one variable.

### 2.2 Pattern Recognition

A condition over all later positions collapses into a suffix statistic. Reading from right to left updates it in constant time.

### 2.3 Optimal Strategy

Scan backward once to count strict suffix records. Allocate an array of that exact length. Repeat the scan and write qualifying indices from the end of the answer toward the beginning.

### 2.4 Why This Approach?

Both passes are linear and the double scan avoids reserving a temporary array of all possible index positions or modifying heights.

## 3. Interview Explanation

I would scan the heights from right to left because the ocean is on that side. The only thing I need to know about the buildings already seen is their maximum height. If the current height is strictly greater than this maximum, it sees the ocean and becomes the new maximum. If it is equal, the earlier building is blocked. The qualifying indices appear in decreasing order during the scan, while the result needs increasing order. I use the first pass to count them so I can allocate the exact output size. Then I repeat the scan and fill the result from the last slot backward. This uses linear time and constant auxiliary space beyond the required result.

## 4. Step-by-Step Algorithm

1. Start with a suffix maximum of zero and scan backward to count strict records.
2. Allocate the result with the exact count of records.
3. Reset the maximum and scan backward again.
4. For every new strict maximum, write its index into the next available result position from right to left.
5. Return the increasing list of indices.

## 5. Optimal Java Solution

```java
class Solution {
    public int[] findBuildings(int[] heights) {
        int count = 0;
        int tallest = 0;
        for (int i = heights.length - 1; i >= 0; i--) {
            if (heights[i] > tallest) {
                count++;
                tallest = heights[i];
            }
        }

        int[] result = new int[count];
        tallest = 0;
        for (int i = heights.length - 1; i >= 0; i--) {
            if (heights[i] > tallest) {
                result[--count] = i;
                tallest = heights[i];
            }
        }
        return result;
    }
}
```

### Code Explanation

The maximum changes only for a new strict suffix record. The writing index starts at the result length and decrements before each assignment.

## 6. Detailed Dry Run

### 6.1 Input

heights=[4,2,3,3,1].

### 6.2 Initial State

The maximum is zero at the beginning of each pass. The second pass begins with three output slots.

### 6.3 Execution Trace

| Index and height | Old maximum | Qualifies? | Slot on second pass |
| --- | --- | --- | --- |
| 4 and 1 | 0 | Yes | 2 |
| 3 and 3 | 1 | Yes | 1 |
| 2 and 3 | 3 | No | — |
| 1 and 2 | 3 | No | — |
| 0 and 4 | 3 | Yes | 0 |

### 6.4 Final State and Output

Return [0,3,4].

## 7. Correctness Reasoning

Before each iteration the maximum equals the greatest height strictly to the right. This is true for the empty suffix under the positive-height bounds. A current building qualifies precisely when its height strictly exceeds the maximum, and the update preserves the suffix invariant. Thus each pass identifies the same exact set. The first sizes the output correctly and the second writes descending indices in descending slots, producing increasing order.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| One building | [1] | [0] | Empty suffix means visible. |
| Equal heights | [3,3,3] | [2] | Equal heights block earlier views. |
| Descending | [4,3,2,1] | [0,1,2,3] | Every building is a suffix record. |
| Mixed heights | [4,2,3,3,1] | [0,3,4] | Both strict and tied maxima occur. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Look for every element to the right satisfying a simple upper-bound condition.

### 9.2 Problem-Solving Mental Model

Ask whether the largest value on the relevant side fully answers the current query.

### 9.3 Key Insight to Remember

An ocean-view building is exactly a strict suffix maximum.

### 9.4 Common Mistakes and Pitfalls

Require greater rather than greater-or-equal, and restore ascending indices after reverse discovery.

### 9.5 Interviewer Expectations

State the suffix invariant and distinguish result storage from auxiliary indexing.

### 9.6 Pattern Transfer

Suffix records identify right-facing leaders, visibility from an edge, and positions that dominate all later values.

### 9.7 Memory Hook

See the ocean only when taller than everything to the right.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**Θ(n).** Perform two right-to-left passes of n building heights each.

### 10.2 Space Complexity

**O(1) auxiliary.** Retain only the suffix maximum, output count and indices. **O(r) output.** Allocate exactly r returned index slots.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
| --- | --- | --- |
| Time Complexity | Θ(n) | Perform two right-to-left passes of n building heights each. |
| Auxiliary Space | O(1) | Retain only the suffix maximum, output count and indices. |
| Output Space | O(r) | Allocate exactly r returned index slots. |

## 11. Quick Revision Notes

- Pattern: reverse scan with one suffix maximum.
- Ties are blocked.
- Count first and fill the output backward.
- Θ(n) time, O(1) auxiliary space.
- See the ocean only when taller than everything to the right.

## 12. References

- [LeetCode 1762 — Buildings With an Ocean View (premium)](https://leetcode.com/problems/buildings-with-an-ocean-view/description/)
- [LeetCode Wiki #1762 — public contract and Java signature](https://leetcode.doocs.org/en/lc/1762/)
- [AlgoMonster #1762 — strict visibility and index ordering](https://algo.monster/liteproblems/1762)
