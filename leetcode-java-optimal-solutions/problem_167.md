# LeetCode 167 — Two Sum II - Input Array Is Sorted

## 1. Problem Statement

Given a nondecreasing integer array and a target, return the one-based indices of two entries whose sum equals target, in increasing order. Exactly one valid pair exists and an index cannot be used twice. Use constant auxiliary space and preserve the input.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 167 |
| Difficulty | Medium |
| Primary Pattern | Two Pointers |
| Supporting Patterns | Sorted pair-sum elimination |
| Data Structures | Sorted array and scalar pointers |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/two-sum-ii-input-array-is-sorted/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `[2,7,11,15], target=9` | [1,2] | The values are 2 and 7. |
| `[-1,0], target=-1` | [1,2] | Negative values are valid. |

### Constraints

- `2 <= numbers.length <= 30,000`.
- Values and target lie between −1000 and 1000. The array is sorted in nondecreasing order and the pair is unique.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

The endpoint sum rules out an entire family of pairs. When it is too small, the left value fails even with its largest available partner. When it is too large, the right value fails even with its smallest.

### 2.2 Pattern Recognition

Two distinct positions and an exact sum over sorted data support monotone elimination with opposite pointers.

### 2.3 Optimal Strategy

Start at both ends. Compare the sum and move the left pointer for a deficit or the right pointer for an excess. Return on a match.

### 2.4 Why This Approach?

Each unsuccessful comparison discards an endpoint from all remaining candidate pairs. No extra lookup table is needed.

## 3. Interview Explanation

I’ll take one pointer at each end of the sorted array. If their sum is below the target, I know the current left value can’t work with any remaining partner, because I just added it to the largest one available. So I move left forward. If the sum is too high, the current right value can’t work even with the smallest available partner, so I move right backward. This removes only impossible pairs. Eventually I’ll find the guaranteed solution. I’ll convert both indices to one-based positions in the returned array and keep them in increasing order. At most one pointer moves per failed comparison, so the scan is linear and needs constant extra space.

## 4. Step-by-Step Algorithm

1. Initialize one cursor at the first index and one at the last.
2. While left is strictly before right, compute the current sum.
3. Return both indices plus one when equal to target. Otherwise move the pointer that can improve the sum.
4. The valid-pair guarantee makes the exhaustion branch unreachable for supported inputs.

## 5. Optimal Java Solution

```java
class Solution {
    public int[] twoSum(int[] numbers, int target) {
        int left = 0;
        int right = numbers.length - 1;
        while (left < right) {
            int sum = numbers[left] + numbers[right];
            if (sum == target) {
                return new int[] {left + 1, right + 1};
            }
            if (sum < target) {
                left++;
            } else {
                right--;
            }
        }
        throw new IllegalArgumentException("Expected a valid pair");
    }
}
```

### Code Explanation

The distinct-index condition is enforced before computing the pair. The sum fits int under the small signed value bounds.

## 6. Detailed Dry Run

### 6.1 Input

`numbers=[1,2,4,6,9], target=8`.

### 6.2 Initial State

Left 0 and right 4.

### 6.3 Execution Trace

| Positions | Sum | Decision |
| --- | --- | --- |
| 0,4 | 10 | Move right to 3. |
| 0,3 | 7 | Move left to 1. |
| 1,3 | 8 | Return one-based [2,4]. |

### 6.4 Final State and Output

Return `[2,4]`, the positions holding 2 and 6.

## 7. Correctness Reasoning

Initially the interval includes the valid pair. If the endpoint sum is too small, any other partner for the left endpoint has no larger value, so none can reach the target. If the sum is too large, any other partner for the right endpoint is at least as large as the current left value, so none can work either. Each pointer movement retains the valid pair. When endpoints match, they are distinct and their one-based indices satisfy the contract.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Equal values at different positions | `[3,3],6` | [1,2] | Value equality is allowed. |
| Negative target | `[-1,0],-1` | [1,2] | Signed arithmetic works directly. |
| Interior answer | `[1,2,4,6,9],8` | [2,4] | Both elimination directions are used. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

The array is sorted and each candidate sum is monotone in either index.

### 9.2 Problem-Solving Mental Model

For each endpoint, compare against its strongest remaining partner before discarding it.

### 9.3 Key Insight to Remember

If its best available pairing fails in the needed direction, retire that endpoint.

### 9.4 Common Mistakes and Pitfalls

Moving the wrong pointer discards solutions. Returning zero-based indices violates the required output.

### 9.5 Interviewer Expectations

State the elimination proof and account for constant auxiliary space.

### 9.6 Pattern Transfer

LeetCode 15 — 3Sum fixes a first value, then uses the same sorted two-pointer search for the other two.

### 9.7 Memory Hook

A sum too small moves left; a sum too large moves right.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**O(n) worst case.** Each failed sum moves one of two pointers inward, so at most n−1 pairs are examined.

### 10.2 Space Complexity

**O(1) auxiliary.** Track endpoints and their sum. **O(1) output.** Return two one-based indices.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | O(n) worst case | Each failed sum moves one of two pointers inward, so at most n−1 pairs are examined. |
| Auxiliary Space | O(1) | Track endpoints and their sum. |
| Output Space | O(1) | Return two one-based indices. |

## 11. Quick Revision Notes

- Pattern and state — opposing sorted endpoints.
- Invariant — the solution remains between the current bounds.
- Boundary — indices are distinct and one-based on return.
- Pitfall — compare strictly before moving an endpoint.
- Time O(n) worst case. Auxiliary space O(1).
- A sum too small moves left; a sum too large moves right.

## 12. References

- [LeetCode 167 — Two Sum II - Input Array Is Sorted](https://leetcode.com/problems/two-sum-ii-input-array-is-sorted/description/)
