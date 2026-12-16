# LeetCode 448 — Find All Numbers Disappeared in an Array

## 1. Problem Statement

An array of length n contains values in [1,n], possibly repeated. Return all values in that same range that do not appear. This implementation returns them in ascending order. It uses signs as temporary marks, then restores the original array before returning.

### Problem Information

| Attribute | Details |
| --- | --- |
| LeetCode Number | 448 |
| Difficulty | Easy |
| Primary Pattern | Arrays and Strings |
| Supporting Patterns | In-place marking, bounded value-to-index mapping |
| Data Structures | Input signs and result list |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/find-all-numbers-disappeared-in-an-array/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| [4,3,2,7,8,2,3,1] | [5,6] | Only 5 and 6 are absent. |
| [1,1] | [2] | Repeated 1s still mark just one distinct label. |

### Constraints

- 1 ≤ n = nums.length ≤ 100,000 and 1 ≤ nums[i] ≤ n.
- The follow-up asks for O(n) time and constant auxiliary space apart from the returned list.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

Every possible value already has an associated array slot at value−1. Its sign can encode presence while its magnitude continues to represent its original value.

### 2.2 Pattern Recognition

The value domain exactly matches one-based array positions. This allows direct in-place marking with a spare representation bit instead of a hash set.

### 2.3 Optimal Strategy

For each input position recover its original positive value using absolute value. Mark its associated slot negative, unless already negative. Then scan all slots. Positive slots identify missing labels, and negative slots are restored in the same pass.

### 2.4 Why This Approach?

Marking is idempotent and preserves the magnitudes, so repeated labels and overlapping source and marker roles are harmless. Restoration adds no extra pass.

## 3. Interview Explanation

I would use the fact that every value is between one and the array length. That gives each value a unique slot, at value minus one. I use the sign at that slot to record that the value has occurred. When I read an input entry, I take its absolute value because an earlier entry may already have marked that position. Then I make the destination slot negative without flipping an existing mark back. After the first pass, every unmarked slot corresponds to a missing value. I scan in slot order, collect the positive ones, and restore each negative sign to recover the original input. This gives linear time and constant working space outside the result.

## 4. Step-by-Step Algorithm

1. Scan input indices and recover each original value using Math.abs.
2. Map the value to index value−1 and make that entry negative when it is still positive.
3. After completing all marks, scan the slots in ascending order.
4. For a positive slot, append its one-based label. For a negative slot, restore its original sign.
5. Return the missing labels.

## 5. Optimal Java Solution

```java
import java.util.ArrayList;
import java.util.List;

class Solution {
    public List<Integer> findDisappearedNumbers(int[] nums) {
        for (int i = 0; i < nums.length; i++) {
            int marker = Math.abs(nums[i]) - 1;
            if (nums[marker] > 0) {
                nums[marker] = -nums[marker];
            }
        }

        List<Integer> missing = new ArrayList<>();
        for (int i = 0; i < nums.length; i++) {
            if (nums[i] > 0) {
                missing.add(i + 1);
            } else {
                nums[i] = -nums[i];
            }
        }
        return missing;
    }
}
```

### Code Explanation

The index conversion uses the magnitude before reading the marker slot. Every original magnitude is positive and at most n, so neither negation nor absolute value can overflow. Restoring a mark cannot change any later slot's classification.

## 6. Detailed Dry Run

### 6.1 Input

nums=[4,3,2,7,8,2,3,1].

### 6.2 Initial State

All slots are positive, and the result list is empty.

### 6.3 Execution Trace

| Source index | Original value | Marked zero-based slot | Effect |
| --- | --- | --- | --- |
| 0 | 4 | 3 | Negate 7 |
| 1 | 3 | 2 | Negate 2 |
| 2 | 2 | 1 | Negate 3 |
| 3 | 7 | 6 | Negate 3 |
| 4 | 8 | 7 | Negate 1 |
| 5 | 2 | 1 | Already negative |
| 6 | 3 | 2 | Already negative |
| 7 | 1 | 0 | Negate 4 |

### 6.4 Final State and Output

The marked array is [-4,-3,-2,-7,8,2,-3,-1]. The only positive slots are 4 and 5, so return [5,6] and restore the original array.

## 7. Correctness Reasoning

A marking operation preserves all entry magnitudes. Thus every first-pass read recovers the original input value even after unrelated marks. A slot becomes negative only when its label is read, and remains negative through every later first-pass iteration. After the pass, slot i is negative exactly when original value i+1 appears. The second pass reports exactly the complementary positive slots. Sign restoration modifies only the slot currently inspected after deciding its output, so it preserves later decisions and reconstructs the original array.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Singleton | [1] | [] | The only label is present. |
| Duplicate | [1,1] | [2] | Idempotent mark. |
| No missing labels | [3,1,2] | [] | All slots marked. |
| Large duplicate group | [4,4,4,4] | [1,2,3] | Only one label marked. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Look for n entries whose entire value domain is exactly 1 through n and a constant-space requirement.

### 9.2 Problem-Solving Mental Model

Map values to storage slots and find a mark that preserves the original data needed later.

### 9.3 Key Insight to Remember

The sign stores presence and the magnitude stores the original value.

### 9.4 Common Mistakes and Pitfalls

Take the absolute value before computing the index, never toggle an existing mark, and restore only after all marks are set.

### 9.5 Interviewer Expectations

Explain why previously changed slots still supply the correct original value and describe temporary mutation.

### 9.6 Pattern Transfer

Bounded-domain in-place marks can also encode duplicates or presence when input magnitudes must remain recoverable.

### 9.7 Memory Hook

Mark value−1 negative and report the slots that stay positive.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**Θ(n).** Make one pass to mark n input values and one pass to collect missing values and restore signs.

### 10.2 Space Complexity

**O(1) auxiliary.** Use the input signs as transient markers and retain only loop indices outside the result. **O(r) output.** The returned list contains r missing values.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
| --- | --- | --- |
| Time Complexity | Θ(n) | Make one pass to mark n input values and one pass to collect missing values and restore signs. |
| Auxiliary Space | O(1) | Use the input signs as transient markers and retain only loop indices outside the result. |
| Output Space | O(r) | The returned list contains r missing values. |

## 11. Quick Revision Notes

- Pattern: transient sign marking.
- Read magnitudes and mark idempotently.
- Collect missing labels and restore inputs together.
- Θ(n) time, O(1) auxiliary space.
- Mark value−1 negative and report the slots that stay positive.

## 12. References

- [LeetCode 448 — Find All Numbers Disappeared in an Array](https://leetcode.com/problems/find-all-numbers-disappeared-in-an-array/description/)
