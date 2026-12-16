# LeetCode 456 — 132 Pattern

## 1. Problem Statement

Determine whether nums contains indices i<j<k with nums[i]<nums[k]<nums[j]. The indices need not be consecutive. The inequalities are strict, and the input stays unchanged.

### Problem Information

| Attribute | Details |
| --- | --- |
| LeetCode Number | 456 |
| Difficulty | Medium |
| Primary Pattern | Monotonic Stack |
| Supporting Patterns | Reverse traversal, strict inequalities |
| Data Structures | Primitive value stack |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/132-pattern/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| [3,1,4,2] | true | The subsequence 1,4,2 has the required order. |
| [1,2,3,4] | false | No peak is followed by a smaller value. |

### Constraints

- 1 ≤ nums.length ≤ 200,000 and −1,000,000,000 ≤ nums[i] ≤ 1,000,000,000.
- Integer.MIN_VALUE is below every possible input value and can initialize the certified middle value.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

Scan from the right. Once a value has a larger predecessor to its left within the scanned suffix, it is certified as the middle magnitude in a future 132 pattern. A new smaller value to the left completes the pattern.

### 2.2 Pattern Recognition

The last two required positions form a descent, and the earlier first value is bounded by the smaller value of that descent. Reverse order lets a stack recognize those descents before checking the first position.

### 2.3 Optimal Strategy

Keep a stack nonincreasing from bottom to top and a certified middle value initially below the domain. At each current value, return true if it is less than the certified middle. Otherwise pop every strictly smaller stack top and set the certified value to the last popped one. Push the current value.

### 2.4 Why This Approach?

The largest certified value gives the weakest constraint on the remaining first value. Stack pops detect certifications once rather than searching the scanned suffix repeatedly.

## 3. Interview Explanation

I would scan from right to left. I want to know whether the current number can play the smallest role. For that I keep a value to its right that has already been seen after a larger number, so the two rightmost roles are fixed in the correct order. If the current number is smaller than that certified value, I have a pattern. Otherwise I use the current number as a possible peak. I pop every smaller value from a decreasing stack of pending suffix values, and the last one popped is the largest new certified middle value. The stack then keeps candidates for future peaks to the left. Each value is pushed once and can be popped at most once, so the total work is linear.

## 4. Step-by-Step Algorithm

1. Create an empty stack and set middle to Integer.MIN_VALUE.
2. Read values from right to left.
3. Return true when the current value is strictly less than middle.
4. Pop all strictly smaller stack values, updating middle to each popped value.
5. Push the current value and continue. Return false if the scan ends.

## 5. Optimal Java Solution

```java
class Solution {
    public boolean find132pattern(int[] nums) {
        int[] pending = new int[nums.length];
        int size = 0;
        int middle = Integer.MIN_VALUE;
        for (int i = nums.length - 1; i >= 0; i--) {
            int value = nums[i];
            if (value < middle) {
                return true;
            }
            while (size > 0 && pending[size - 1] < value) {
                middle = pending[--size];
            }
            pending[size++] = value;
        }
        return false;
    }
}
```

### Code Explanation

Every retained stack value is at least the previously certified middle, so a pop does not decrease that state. The newly popped value comes from an index to the right of its certifying peak.

## 6. Detailed Dry Run

### 6.1 Input

nums = [3,1,4,2].

### 6.2 Initial State

The stack is empty and middle = Integer.MIN_VALUE.

### 6.3 Execution Trace

| Index and value | Test against middle | Stack action | Stack bottom to top | middle |
| --- | --- | --- | --- | --- |
| 3 and 2 | No match | Push 2 | [2] | MIN_VALUE |
| 2 and 4 | No match | Pop 2, push 4 | [4] | 2 |
| 1 and 1 | 1<2 | Return true | [4] | 2 |

### 6.4 Final State and Output

Return true for the indices 1,2,3 with values 1,4,2.

## 7. Correctness Reasoning

A pop at index j certifies its value as nums[k] with k>j and nums[k]<nums[j]. Pending values on the stack are at least the largest certified value, so any later pop preserves or improves that maximum, and the last pop at a step is the largest newly certified value. For any 132 triple i<j<k, when j is processed, k's value either was already popped and certified or is still on the stack. In the latter case all values above it are no larger, so processing the larger nums[j] pops through it. The certified maximum is therefore at least nums[k] by the time i is processed, and nums[i]<nums[k] forces success unless a pattern was found earlier. Any reported success uses an actual certified pair to its right.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Singleton | [7] | false | No three indices. |
| Strictly increasing | [1,2,3,4] | false | No right-side descent. |
| Equality trap | [1,3,3] | false | A tied peak and middle are invalid. |
| Negative pattern | [-1,3,2,0] | true | Signed values are supported. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Look for an ordered triple where two roles form a decreasing pair and the other must be smaller still.

### 9.2 Problem-Solving Mental Model

Certify the two rightmost roles first and keep the largest threshold that can accept a first value.

### 9.3 Key Insight to Remember

A smaller value popped by a larger current value is a valid last index for a 132 pair.

### 9.4 Common Mistakes and Pitfalls

Use strict comparisons for both the pop and the final test. Do not process left to right with this invariant.

### 9.5 Interviewer Expectations

Prove the middle candidate is valid and monotone and that every possible triple will be discovered.

### 9.6 Pattern Transfer

Reverse monotone stacks can similarly recognize constraints where a later value requires a dominating predecessor.

### 9.7 Memory Hook

Certify a descent, then look left for a smaller value.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**Θ(n).** Visit n values and push or pop each value at most once.

### 10.2 Space Complexity

**O(n) auxiliary.** The pending stack can hold every value. **O(1) output.** Return whether a pattern exists.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
| --- | --- | --- |
| Time Complexity | Θ(n) | Visit n values and push or pop each value at most once. |
| Auxiliary Space | O(n) | The pending stack can hold every value. |
| Output Space | O(1) | Return whether a pattern exists. |

## 11. Quick Revision Notes

- Pattern: reverse monotone stack.
- The best middle is backed by a greater value before it.
- Strict inequalities exclude duplicates at either boundary.
- Θ(n) time, O(n) auxiliary space.
- Certify a descent, then look left for a smaller value.

## 12. References

- [LeetCode 456 — 132 Pattern](https://leetcode.com/problems/132-pattern/description/)
