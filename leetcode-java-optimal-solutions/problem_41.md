# LeetCode 41 — First Missing Positive

## 1. Problem Statement

Return the smallest strictly positive integer missing from an unsorted array. Duplicates, zeros and negative values may occur. The solution must run in linear time with constant auxiliary space. This implementation rearranges the array.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 41 |
| Difficulty | Hard |
| Primary Pattern | Arrays and Strings |
| Supporting Patterns | In-place indexing; cycle placement |
| Data Structures | Integer input array |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/first-missing-positive/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `[3,4,-1,1]` | 2 | 1 exists and 2 does not. |
| `[1,2,0]` | 3 | The first two positives are present. |
| `[7,8,9,11,12]` | 1 | No relevant early positive is present. |

### Constraints

- `1 <= nums.length <= 100,000`, and all values fit signed int.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

The answer is in 1 through n+1. Give each possibly relevant value x in 1 through n the slot x−1, transforming the input into an implicit membership table.

### 2.2 Pattern Recognition

The smallest missing positive creates a narrow answer range despite unrestricted input values. The constant-memory requirement makes direct addressing inside the array useful.

### 2.3 Optimal Strategy

Visit each position and repeatedly move any in-range value to its home if that home lacks a copy. After placement, scan for the first slot that does not contain its expected value.

### 2.4 Why This Approach?

Out-of-range values can be ignored, and each swap permanently fills a home slot, keeping total swaps linear even with a nested loop.

## 3. Interview Explanation

For an array with n slots, the first missing positive has to be between one and n plus one. If all of one through n are present, n plus one is missing. So I only need to locate the values in one through n. I’ll use the input as a table by trying to put each value x at index x minus one. A swap can bring another useful value into the current position, so I keep going until it’s out of range or its home already holds the correct value. Each swap fixes a new home permanently. Finally I read from the start and return the first position whose expected value isn’t there. This gives linear total time and constant extra space.

## 4. Step-by-Step Algorithm

1. For each index, read its current value and verify it is in 1 through n before deriving its target slot.
2. If the target currently holds a different value, swap the current value into its home and check the displaced value. Otherwise stop moving this index.
3. After placement, scan all indices. Return the first i+1 with `nums[i] != i+1`.
4. Return n+1 when all home slots hold the correct values.

## 5. Optimal Java Solution

```java
class Solution {
    public int firstMissingPositive(int[] nums) {
        int n = nums.length;
        for (int i = 0; i < n; i++) {
            int value = nums[i];
            while (value > 0 && value <= n && nums[value - 1] != value) {
                int home = value - 1;
                nums[i] = nums[home];
                nums[home] = value;
                value = nums[i];
            }
        }

        for (int i = 0; i < n; i++) {
            if (nums[i] != i + 1) {
                return i + 1;
            }
        }
        return n + 1;
    }
}
```

### Code Explanation

The duplicate check prevents swapping two equal values forever. Range validation comes before subtracting one or using it as an index.

## 6. Detailed Dry Run

### 6.1 Input

`nums=[3,4,-1,1]`.

### 6.2 Initial State

n=4. Homes for 1,2,3,4 are slots 0,1,2,3.

### 6.3 Execution Trace

| Scan slot | Value and destination | Result |
| --- | --- | --- |
| 0 | 3 → slot 2 | [-1,4,3,1] |
| 1 | 4 → slot 3 | [-1,1,3,4] |
| 1 | 1 → slot 0 | [1,-1,3,4] |
| 1,2,3 | −1 is out of range, then 3 and 4 are already placed | [1,-1,3,4] |

### 6.4 Final State and Output

Slot 1 does not contain 2, so return 2.

## 7. Correctness Reasoning

A swap places x in its home, and no later successful swap can remove x from there, because any value that targets that slot is also x and the duplicate guard stops it. At the end of processing a slot, its value is out of range or already represented in its home. If a later iteration changes this slot, it can only be by putting its home value there. Hence every present in-range value ends in its home, and swaps never invent values. The first mismatched home is therefore the first missing positive, or n+1 if none are missing.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| All present | `[2,1,3]` | 4 | Every home is filled. |
| Duplicates | `[1,1]` | 2 | Equal values stop swapping. |
| Integer extremes | `[-2147483648,2147483647]` | 1 | Neither value is a valid index. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

An answer upper bound equal to input length plus one makes in-place direct addressing possible.

### 9.2 Problem-Solving Mental Model

Make each relevant value prove its own presence in exactly one slot.

### 9.3 Key Insight to Remember

Each successful swap fixes a home permanently.

### 9.4 Common Mistakes and Pitfalls

Taking absolute values can overflow on the minimum int. Missing the duplicate guard makes the placement loop fail to terminate.

### 9.5 Interviewer Expectations

Prove the n+1 bound, safe mutation, and the global swap count.

### 9.6 Pattern Transfer

Other smallest-missing-value problems can use in-place direct addressing when the candidate range maps to array slots.

### 9.7 Memory Hook

Put x at x−1, then find the first empty home.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**Θ(n) worst case.** Scan the n positions twice. Every successful swap permanently fixes a different destination, so there are at most n swaps.

### 10.2 Space Complexity

**O(1) auxiliary.** Reuse the input as its own presence table and keep only scalar indices and values. **O(1) output.** Return one positive integer.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | Θ(n) worst case | Scan the n positions twice. Every successful swap permanently fixes a different destination, so there are at most n swaps. |
| Auxiliary Space | O(1) | Reuse the input as its own presence table and keep only scalar indices and values. |
| Output Space | O(1) | Return one positive integer. |

## 11. Quick Revision Notes

- Pattern and state — index positions as a presence table.
- Invariant — correct home slots are never disturbed.
- Boundary — ignore all values outside 1 through n.
- Pitfall — check for a duplicate before swapping.
- Time Θ(n) worst case. Auxiliary space O(1).
- Put x at x−1, then find the first empty home.

## 12. References

- [LeetCode 41 — First Missing Positive](https://leetcode.com/problems/first-missing-positive/description/)
