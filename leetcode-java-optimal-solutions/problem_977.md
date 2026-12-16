# LeetCode 977 — Squares of a Sorted Array

## 1. Problem Statement

Given an integer array sorted in nondecreasing order, return a new array of its squares in nondecreasing order. Maintain all occurrences. The implementation preserves the input.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 977 |
| Difficulty | Easy |
| Primary Pattern | Two Pointers |
| Supporting Patterns | Array traversal, monotone extremes |
| Data Structures | Output array |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/squares-of-a-sorted-array/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `[-4,-1,0,3,10]` | `[0,1,9,16,100]` | The negative side changes order after squaring. |
| `[-3,-2]` | `[4,9]` | Larger negative magnitude produces the larger square. |

### Constraints

- `1 ≤ nums.length ≤ 10,000`, each value lies in `[−10,000,10,000]`, and the input is nondecreasing. The largest square is 100,000,000.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

In any sorted interval, the greatest absolute value is at one of its endpoints. Compare the two endpoint squares and place the larger one at the greatest remaining output index.

### 2.2 Pattern Recognition

Sorted inputs and a transformation that depends on distance to zero suggest working inward from both extremes.

### 2.3 Optimal Strategy

Place pointers at the ends. Fill the result from right to left, advancing the left pointer or retreating the right pointer according to which magnitude wins.

### 2.4 Why This Approach?

Each step extracts the maximum remaining square in constant time. This achieves the output-size lower bound.

## 3. Interview Explanation

The values are sorted, but turning negatives into squares can reverse their order. I would look for the largest remaining square instead of the smallest. In a sorted interval the largest absolute value is at one of the endpoints, since every other value lies between them. I compare the two endpoint squares, write the greater square into the last available output slot, and move that endpoint inward. If the squares tie, I can take either one because both copies will be written. Each iteration removes one value and fills one slot. That leaves the output filled from largest to smallest position, so the final array is ordered. The square fits an int under the given bounds. Time is linear in the number of values and the only growing allocation is the required output.

## 4. Step-by-Step Algorithm

1. Allocate the result and initialize endpoints at the first and last input positions.
2. For each output slot in descending order, square both endpoints.
3. Store the larger square. Move the corresponding endpoint toward the other.
4. Return the result after writing every slot.

## 5. Optimal Java Solution

```java
class Solution {
    public int[] sortedSquares(int[] nums) {
        int[] result = new int[nums.length];
        int left = 0;
        int right = nums.length - 1;
        for (int write = right; write >= 0; write--) {
            int leftSquare = nums[left] * nums[left];
            int rightSquare = nums[right] * nums[right];
            if (leftSquare > rightSquare) {
                result[write] = leftSquare;
                left++;
            } else {
                result[write] = rightSquare;
                right--;
            }
        }
        return result;
    }
}
```

### Code Explanation

The endpoints enclose the remaining input. On a tie the right pointer moves, so duplicate squares survive and the final single endpoint is written once.

## 6. Detailed Dry Run

### 6.1 Input

`[-4,-1,0,3,10]`.

### 6.2 Initial State

Left is 0, right is 4, and the next output position is 4.

### 6.3 Execution Trace

| Write index | Left square | Right square | Stored | Next left, right |
| --- | --- | --- | --- | --- |
| 4 | 16 | 100 | 100 | 0,3 |
| 3 | 16 | 9 | 16 | 1,3 |
| 2 | 1 | 9 | 9 | 1,2 |
| 1 | 1 | 0 | 1 | 2,2 |
| 0 | 0 | 0 | 0 | 2,1 |

### 6.4 Final State and Output

Return `[0,1,9,16,100]`.

## 7. Correctness Reasoning

A value between sorted endpoints has magnitude no larger than the larger endpoint magnitude. Thus each chosen square is the maximum among all unprocessed values. Writing it into the largest remaining position maintains the final sorted suffix, and moving only its endpoint preserves the remaining multiset. After n choices all output slots are finalized.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| All negative | `[-3,-2]` | `[4,9]` | Reversed magnitude order. |
| Duplicate squares | `[-2,0,2]` | `[0,4,4]` | Tie retains both values. |
| Extreme singleton | `[-10000]` | `[100000000]` | Largest square fits. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Squared value grows with absolute magnitude on either side of zero.

### 9.2 Problem-Solving Mental Model

Ask where the maximum must occur among values bounded by two endpoints.

### 9.3 Key Insight to Remember

The largest unprocessed square always lives at one of the two remaining endpoints.

### 9.4 Common Mistakes and Pitfalls

Compare squares rather than signed values. Fill backward and remove only one item on a tie.

### 9.5 Interviewer Expectations

Show the extrema invariant and account for output array separately.

### 9.6 Pattern Transfer

Two Sum II - Input Array Is Sorted (167) also uses established input order to justify moving one endpoint per step.

### 9.7 Memory Hook

Square the ends and write the bigger one from the back.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**O(n).** For n input values, one endpoint is consumed per output slot. Writing n values requires Ω(n) time.

### 10.2 Space Complexity

**O(1) auxiliary.** The two endpoints, write position, and current squares are scalar. **O(n) output.** Return n squares in a new array.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | O(n) | For n input values, one endpoint is consumed per output slot. Writing n values requires Ω(n) time. |
| Auxiliary Space | O(1) | The two endpoints, write position, and current squares are scalar. |
| Output Space | O(n) | Return n squares in a new array. |

## 11. Quick Revision Notes

- Pattern: two endpoints on a sorted array.
- Write backward and move only the chosen endpoint.
- Equal squares remain separate occurrences.
- Bounds: O(n) time and O(1) auxiliary space.
- Hook: largest square comes from an end.
- Time O(n). Auxiliary space O(1).
- Square the ends and write the bigger one from the back.

## 12. References

- [LeetCode 977 — Squares of a Sorted Array](https://leetcode.com/problems/squares-of-a-sorted-array/description/)
