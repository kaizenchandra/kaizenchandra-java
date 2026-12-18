# LeetCode 2149 — Rearrange Array Elements by Sign

## 1. Problem Statement

Rearrange an equally sized mixture of positive and negative integers so that signs alternate, starting with positive. Preserve the original relative order among positives and among negatives. Return the arranged array and leave the input unchanged.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 2149 |
| Difficulty | Medium |
| Primary Pattern | Two Pointers |
| Supporting Patterns | Stable partition into designated slots |
| Data Structures | Result array |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/rearrange-array-elements-by-sign/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `[3,1,-2,-5,2,-4]` | `[3,-2,1,-5,2,-4]` | Each sign group keeps its order. |
| `[-1,1]` | `[1,-1]` | Positive goes first. |

### Constraints

- The even length lies between 2 and 200,000. `1 ≤ |nums[i]| ≤ 100,000`.
- There are equally many positive and negative values, with no zeros.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

The positive values belong to even zero-based indices, and the negative values belong to odd indices. Each group can be written in encounter order.

### 2.2 Pattern Recognition

Alternating signs with stability defines two independent ordered streams and gives each stream known output slots.

### 2.3 Optimal Strategy

Use a new array. Start the positive write index at zero and the negative write index at one. Place each value into its assigned slot, then advance the corresponding write index by two.

### 2.4 Why This Approach?

Each value reaches its final location immediately. No temporary positive or negative lists are needed beyond the result.

## 3. Interview Explanation

I would identify where each sign has to go in the output. Since the first position is positive, all even zero-based indices are reserved for positives and all odd ones for negatives. I keep the next available index for each sign. As I scan the original array, I put each element into its next sign-specific slot and advance that write index by two. Because I process values in their original order and fill those slots in increasing order, stability holds within both groups. The equal counts guarantee neither pointer writes outside the array and that every slot is filled. This writes each element once, so the time is O(n). The result costs O(n) and the extra state is constant.

## 4. Step-by-Step Algorithm

1. Allocate the result and initialize write positions to zero and one.
2. For each value, choose the position for its sign and write the value there.
3. Advance that position by two. Return the result after the input scan.

## 5. Optimal Java Solution

```java
class Solution {
    public int[] rearrangeArray(int[] nums) {
        int[] result = new int[nums.length];
        int positive = 0;
        int negative = 1;
        for (int value : nums) {
            if (value > 0) {
                result[positive] = value;
                positive += 2;
            } else {
                result[negative] = value;
                negative += 2;
            }
        }
        return result;
    }
}
```

### Code Explanation

The two cursors designate different parities, so there are no collisions. Nonzero input guarantees each value belongs to exactly one branch.

## 6. Detailed Dry Run

### 6.1 Input

`[3,1,-2,-5,2,-4]`.

### 6.2 Initial State

Next positive is index 0 and next negative is index 1.

### 6.3 Execution Trace

| Read | Slot | Next positive | Next negative |
| --- | --- | --- | --- |
| 3 | 0 | 2 | 1 |
| 1 | 2 | 4 | 1 |
| −2 | 1 | 4 | 3 |
| −5 | 3 | 4 | 5 |
| 2 | 4 | 6 | 5 |
| −4 | 5 | 6 | 7 |

### 6.4 Final State and Output

Return `[3,-2,1,-5,2,-4]`.

## 7. Correctness Reasoning

After processing a prefix, each sign group occupies its first available designated slots in encounter order. Writing the next value to the next slot of its sign preserves this invariant and cannot overwrite the other group. Equal group sizes fill all even and odd positions, proving alternation and stability.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Negative first | `[-1,1]` | `[1,-1]` | Output sign independent of first input. |
| Already alternating | `[2,-2,1,-1]` | `[2,-2,1,-1]` | Preserve group order. |
| Grouped signs | `[-3,-4,6,7]` | `[6,-3,7,-4]` | No extra group buffers. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

When each output position's category is predetermined, one write cursor per category can maintain stability.

### 9.2 Problem-Solving Mental Model

Identify each value's rank within its own sign group and map that rank to an output position.

### 9.3 Key Insight to Remember

Parity defines the slots and encounter order defines the values within each parity.

### 9.4 Common Mistakes and Pitfalls

Use zero-based even slots for positives and advance only the matching cursor.

### 9.5 Interviewer Expectations

State how the equal-count guarantee prevents out-of-bounds writes and why order is preserved.

### 9.6 Pattern Transfer

Shuffle the Array (1470) also places two ordered sequences into even and odd output positions.

### 9.7 Memory Hook

Positive writes even, negative writes odd.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**O(n).** Inspect the n values once and write each to its final slot. Output requires linear work.

### 10.2 Space Complexity

**O(1) auxiliary.** Two write positions are the only auxiliary state. **O(n) output.** Return a newly arranged array.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | O(n) | Inspect the n values once and write each to its final slot. Output requires linear work. |
| Auxiliary Space | O(1) | Two write positions are the only auxiliary state. |
| Output Space | O(n) | Return a newly arranged array. |

## 11. Quick Revision Notes

- Pattern is stable placement with two write pointers.
- Output takes linear space and auxiliary state is constant.
- Time O(n). Auxiliary space O(1).
- Positive writes even, negative writes odd.

## 12. References

- [LeetCode 2149 — Rearrange Array Elements by Sign](https://leetcode.com/problems/rearrange-array-elements-by-sign/description/)
