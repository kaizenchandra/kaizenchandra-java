# LeetCode 496 — Next Greater Element I

## 1. Problem Statement

For each value in nums1, locate its occurrence in nums2 and return the first value strictly larger to its right in nums2. If there is no such value, return −1 for that query. Keep query order and preserve both arrays.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 496 |
| Difficulty | Easy |
| Primary Pattern | Monotonic Stack |
| Supporting Patterns | Direct addressing; query lookup |
| Data Structures | Primitive stack and value lookup table |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/next-greater-element-i/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `nums1=[4,1,2], nums2=[1,3,4,2]` | `[-1,3,-1]` | Only 1 has a larger successor. |
| `nums1=[2,4], nums2=[1,2,3,4]` | `[3,-1]` | 3 is the first greater value after 2. |

### Constraints

- `1 <= nums1.length <= nums2.length <= 1000`.
- Within each array values are unique and lie in `[0,10^4]`. Each query value occurs in nums2.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

During a left-to-right scan, unresolved values form a decreasing stack. A new value resolves every smaller pending value at the top.

### 2.2 Pattern Recognition

“First greater to the right” suggests a monotonic stack, and distinct values allow results to be looked up by value.

### 2.3 Optimal Strategy

Scan nums2 and assign the incoming value to every popped smaller value. Push the new value. Direct-address the precomputed answers when scanning nums1.

### 2.4 Why This Approach?

Each reference value is pushed and popped at most once. The bounded value range avoids hash assumptions, and the lookup table naturally preserves nums1 order in the result.

## 3. Interview Explanation

I’ll preprocess the next greater values for nums2 instead of searching once per query. I scan left to right and keep a stack of values that haven’t found a greater successor yet. When a new value is greater than the stack top, that incoming value is the top’s answer, because nothing earlier in the scan resolved it. I pop it and keep trying the new value against the remaining tops. Then I push the new value for future resolution. Values are distinct and bounded, so I can store each answer at the queried value’s index in a table. I’ll use zero as the unassigned encoding, storing each real answer plus one so it decodes cleanly. The final pass reads the precomputed values in query order.

## 4. Step-by-Step Algorithm

1. Create a value-indexed zero-filled encoding table and an empty primitive stack.
2. For each value in nums2, pop smaller stack values and record the incoming value plus one for each.
3. Push the incoming value.
4. For each query, decode the corresponding slot by subtracting one. Return the decoded array.

## 5. Optimal Java Solution

```java
class Solution {
    public int[] nextGreaterElement(int[] nums1, int[] nums2) {
        int[] encoded = new int[10001];
        int[] stack = new int[nums2.length];
        int size = 0;
        for (int value : nums2) {
            while (size > 0 && stack[size - 1] < value) {
                encoded[stack[--size]] = value + 1;
            }
            stack[size++] = value;
        }

        int[] result = new int[nums1.length];
        for (int i = 0; i < nums1.length; i++) {
            result[i] = encoded[nums1[i]] - 1;
        }
        return result;
    }
}
```

### Code Explanation

A zero table entry means no greater value was found, and decoding it produces −1. Encoding actual answers with plus one makes a lookup safe without a separate initialization pass beyond array allocation.

## 6. Detailed Dry Run

### 6.1 Input

`nums1=[4,1,2], nums2=[1,3,4,2]`.

### 6.2 Initial State

Stack empty, lookup entries zero.

### 6.3 Execution Trace

| Reference value | Resolved values | Stack bottom to top after |
| --- | --- | --- |
| 1 | none | [1] |
| 3 | 1→3 | [3] |
| 4 | 3→4 | [4] |
| 2 | none | [4,2] |

### 6.4 Final State and Output

Decode queries 4, 1, 2 as `[-1,3,-1]`.

## 7. Correctness Reasoning

The stack stores unresolved values in decreasing order, in the order they appeared. A new value larger than the top is its earliest greater successor; otherwise the top would already have been removed. Repeating the comparison resolves exactly a suffix of smaller unresolved values. Values remaining below the stopping point are larger, so they stay unresolved. The invariant holds after pushing the incoming value. At the end unpopped values have no greater successor, and table lookups return exactly the requested outcomes.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| One query, singleton reference | `[0],[0]` | [−1] | Unset cell decodes correctly. |
| Increasing reference | `[1,2],[1,2,3]` | [2,3] | Each value resolves the preceding one. |
| Decreasing reference | `[4,2],[4,3,2,1]` | [−1,−1] | No pops. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

The task asks for first greater successors and values uniquely identify their positions.

### 9.2 Problem-Solving Mental Model

Keep unresolved items and ask which of them the current value can resolve immediately.

### 9.3 Key Insight to Remember

A pop on the first greater value permanently finalizes that query's answer.

### 9.4 Common Mistakes and Pitfalls

Popping larger stack values computes the opposite relation. Returning precomputed results in reference order ignores query ordering.

### 9.5 Interviewer Expectations

Explain the decreasing stack, lookup encoding, and dependence on the bounded domain.

### 9.6 Pattern Transfer

LeetCode 503 — Next Greater Element II uses the same pending stack but treats the reference array as circular.

### 9.7 Memory Hook

Resolve pending smaller values when their first larger successor arrives.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**O(m+n+U) worst case.** Initialize U=10,001 lookup slots, push and pop at most n reference values, and answer m queries. U is fixed by the value bound.

### 10.2 Space Complexity

**O(n+U) auxiliary.** Use a stack of reference values and one successor slot per possible value. **O(m) output.** Return one value per query in query order.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | O(m+n+U) worst case | Initialize U=10,001 lookup slots, push and pop at most n reference values, and answer m queries. U is fixed by the value bound. |
| Auxiliary Space | O(n+U) | Use a stack of reference values and one successor slot per possible value. |
| Output Space | O(m) | Return one value per query in query order. |

## 11. Quick Revision Notes

- Pattern and state — decreasing unresolved stack and direct lookup.
- Invariant — popped values already have their earliest greater successor.
- Boundary — unpopped entries decode to −1.
- Pitfall — preserve query order in the final lookup pass.
- Time O(m+n+U) worst case. Auxiliary space O(n+U).
- Resolve pending smaller values when their first larger successor arrives.

## 12. References

- [LeetCode 496 — Next Greater Element I](https://leetcode.com/problems/next-greater-element-i/description/)
