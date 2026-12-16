# LeetCode 442 — Find All Duplicates in an Array

## 1. Problem Statement

Given a length-n array whose values are from 1 through n and appear once or twice, return every value that appears twice. Return them in any order. The implementation temporarily changes signs and restores the input before returning.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 442 |
| Difficulty | Medium |
| Primary Pattern | Arrays and Strings |
| Supporting Patterns | In-place marking, direct addressing |
| Data Structures | Input signs and result list |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/find-all-duplicates-in-an-array/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `[4,3,2,7,8,2,3,1]` | `[2,3]` | Those two values appear twice. |
| `[1]` | `[]` | No duplicate. |

### Constraints

- `1 ≤ n ≤ 100,000`; every value lies in [1,n] and every present value occurs once or twice.
- The solution is expected to use linear time and constant auxiliary space excluding output.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

Value x has a dedicated index x−1. Its sign can act as a seen marker while the magnitude preserves the original value stored at that index.

### 2.2 Pattern Recognition

A constrained value range that exactly fits the array index range permits in-place marking.

### 2.3 Optimal Strategy

Read each element by absolute value, then look at its dedicated slot. If negative, emit the value. Otherwise negate that slot. At the end, make all entries positive again.

### 2.4 Why This Approach?

This avoids an independent seen table and preserves all original values after restoration.

## 3. Interview Explanation

I would use the input array as its own marker table. Because every value is between one and n, each x maps to index x minus one. I mark that value as seen by making the element in that slot negative. If I encounter x and its slot is already negative, this is the second occurrence and I add x to the answer. When I read the next original value, I take its magnitude because a prior marker may have changed its sign. I leave a seen marker negative even after reporting a duplicate, and because no value occurs more than twice, it is reported only once. I restore all signs at the end. Both passes are linear and the extra working state is constant.

## 4. Step-by-Step Algorithm

1. For each input cell, take its absolute value and map it to slot value−1.
2. If the slot is negative append the value to the result; otherwise negate the slot.
3. Restore positive signs throughout the array and return the duplicate values.

## 5. Optimal Java Solution

```java
import java.util.ArrayList;
import java.util.List;

class Solution {
    public List<Integer> findDuplicates(int[] nums) {
        List<Integer> duplicates = new ArrayList<>();
        for (int i = 0; i < nums.length; i++) {
            int value = Math.abs(nums[i]);
            int slot = value - 1;
            if (nums[slot] < 0) {
                duplicates.add(value);
            } else {
                nums[slot] = -nums[slot];
            }
        }
        for (int i = 0; i < nums.length; i++) {
            nums[i] = Math.abs(nums[i]);
        }
        return duplicates;
    }
}
```

### Code Explanation

The slot may coincide with the current read index. Reading its value into a local first means changing the sign cannot lose the current original magnitude.

## 6. Detailed Dry Run

### 6.1 Input

`nums=[2,1,2,4]`.

### 6.2 Initial State

All signs are positive and the result is empty.

### 6.3 Execution Trace

| Read index | Original value | Marker slot | Action |
| --- | --- | --- | --- |
| 0 | 2 | 1 | Set slot 1 negative |
| 1 | 1 | 0 | Read absolute value and set slot 0 negative |
| 2 | 2 | 1 | Negative marker, append 2 |
| 3 | 4 | 3 | Set slot 3 negative |

### 6.4 Final State and Output

Return `[2]` and restore the original array `[2,1,2,4]`.

## 7. Correctness Reasoning

The absolute magnitude at every index is invariant. A marker slot is negative precisely when its indexed value has occurred in the processed prefix. The scan emits exactly second sightings because each value occurs at most twice. Final absolute-value writes recover all original values.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Self-marker | `[1]` | `[]` | The first index can mark itself. |
| One duplicate | `[1,1]` | `[1]` | Repeated marker. |
| No duplicates | `[3,1,2]` | `[]` | Each dedicated slot marked once. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Labels encode valid indices and their positive magnitudes survive sign flips.

### 9.2 Problem-Solving Mental Model

Separate each entry's data from the temporary sign bit used as a marker.

### 9.3 Key Insight to Remember

A number's own magnitude is still readable even after some other number marked its slot.

### 9.4 Common Mistakes and Pitfalls

Apply absolute value before indexing, and avoid flipping an already negative marker back.

### 9.5 Interviewer Expectations

Explain the flag invariant, why restoration works, and why at most two occurrences matter.

### 9.6 Pattern Transfer

First Missing Positive (41) also exploits index-aligned value tracking under in-place storage constraints.

### 9.7 Memory Hook

Index by magnitude, mark with sign, restore afterward.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**O(n).** Scan n elements to detect duplicates and scan again to restore signs.

### 10.2 Space Complexity

**O(1) auxiliary.** The array's signs hold the visitation flags. **O(r) output.** Return one entry per duplicated label among r duplicates.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | O(n) | Scan n elements to detect duplicates and scan again to restore signs. |
| Auxiliary Space | O(1) | The array's signs hold the visitation flags. |
| Output Space | O(r) | Return one entry per duplicated label among r duplicates. |

## 11. Quick Revision Notes

- Pattern is in-place direct-address marking.
- Each negative slot records a seen label without losing its own magnitude.
- Time O(n). Auxiliary space O(1).
- Index by magnitude, mark with sign, restore afterward.

## 12. References

- [LeetCode 442 — Find All Duplicates in an Array](https://leetcode.com/problems/find-all-duplicates-in-an-array/description/)
