# LeetCode 75 — Sort Colors

## 1. Problem Statement

Rearrange the array in place so that all 0 values precede all 1 values and all 1 values precede all 2 values. The integers represent red, white, and blue in that order. Do not use the library sort. The follow-up asks for a one-pass, constant-space method.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 75 |
| Difficulty | Medium |
| Primary Pattern | Two Pointers |
| Supporting Patterns | Dutch National Flag partition |
| Data Structures | Integer array and scalar boundaries |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/sort-colors/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `[2,0,2,1,1,0]` | `[0,0,1,1,2,2]` | All values retain their counts and form three adjacent groups. |
| `[2,0,1]` | `[0,1,2]` | One of each color. |

### Constraints

- `1 <= n == nums.length <= 300`, and every value is 0, 1, or 2.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

The scan can finalize zeros at the left, twos at the right, and ones in between. A zero moved to the left only swaps with a known one or itself. A two swapped right may bring back an unknown value.

### 2.2 Pattern Recognition

The domain has exactly three ordered categories, and sorting must be in place in one pass. Three-way partitioning gives each category its region.

### 2.3 Optimal Strategy

Maintain an exclusive end of zeros, the first unknown index, and the last unknown index. Swap zeros left and twos right, advancing the scan only when the examined position is then known.

### 2.4 Why This Approach?

Each inspection finalizes a slot and moves a boundary, even when the middle pointer does not advance. No counting pass or temporary array is needed.

## 3. Interview Explanation

I’ll keep four regions in the array: finalized zeros, finalized ones, unexamined values, and finalized twos. My current pointer is at the start of the unexamined region. If I see a zero, I swap it to the end of the zero region. The value that comes back is either a one or the same slot, so I can move on. If I see a one, I just expand the middle region. If I see a two, I swap it to the far end of the unexamined range and shrink that range on the right. I need to inspect what came back before advancing. Every step shrinks the unexamined portion, giving linear time and constant extra memory.

## 4. Step-by-Step Algorithm

1. Start `zeroEnd = scan = 0` and `twoStart = n−1` as the last unknown index.
2. While scan is at most twoStart, inspect its value.
3. On 0, swap it with `zeroEnd`, then advance both left indices. On 1, advance scan.
4. On 2, swap with `twoStart` and decrement that right boundary. Keep scan in place for reinspection.
5. Stop when the unknown range is empty.

## 5. Optimal Java Solution

```java
class Solution {
    public void sortColors(int[] nums) {
        int zeroEnd = 0;
        int scan = 0;
        int twoStart = nums.length - 1;
        while (scan <= twoStart) {
            if (nums[scan] == 0) {
                swap(nums, zeroEnd++, scan++);
            } else if (nums[scan] == 2) {
                swap(nums, scan, twoStart--);
            } else {
                scan++;
            }
        }
    }

    private void swap(int[] nums, int left, int right) {
        int value = nums[left];
        nums[left] = nums[right];
        nums[right] = value;
    }
}
```

### Code Explanation

`twoStart` is the rightmost unknown slot. The region of twos begins strictly after it. Swapping 0 into the zero boundary does not leave an unclassified value behind.

## 6. Detailed Dry Run

### 6.1 Input

`nums = [2,0,2,1,1,0]`.

### 6.2 Initial State

`zeroEnd = 0, scan = 0, twoStart = 5`.

### 6.3 Execution Trace

| Value at scan | Action | Array after | Boundaries after |
| --- | --- | --- | --- |
| 2 | Swap 0 and 5 | `[0,0,2,1,1,2]` | 0,0,4 |
| 0 | Swap 0 with itself | `[0,0,2,1,1,2]` | 1,1,4 |
| 0 | Swap 1 with itself | `[0,0,2,1,1,2]` | 2,2,4 |
| 2 | Swap 2 and 4 | `[0,0,1,1,2,2]` | 2,2,3 |
| 1 | Accept | `[0,0,1,1,2,2]` | 2,3,3 |
| 1 | Accept | `[0,0,1,1,2,2]` | 2,4,3 |

### 6.4 Final State and Output

The unknown range is empty and the array is `[0,0,1,1,2,2]`.

## 7. Correctness Reasoning

Initially the finalized regions are empty. A zero swap extends the left region and leaves a one behind if the swapped positions differ. Seeing a one directly extends the middle finalized region. A two swap extends the right region and leaves the returned element in the unknown region until inspected. Each case preserves the four-region invariant and shrinks the unknown range. At termination the invariant says the whole array is ordered by color.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| All twos | `[2,2]` | `[2,2]` | Right boundary alone moves. |
| Descending | `[2,1,0]` | `[0,1,2]` | A zero returns from the right and must be processed. |
| Single one | `[1]` | `[1]` | One middle-region update. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Exactly three categories are already ranked and the desired output groups them in place.

### 9.2 Problem-Solving Mental Model

Define what each boundary certifies and ask whether each swap returns a known value.

### 9.3 Key Insight to Remember

A right swap can return an unknown value, so only the right boundary advances.

### 9.4 Common Mistakes and Pitfalls

Always advancing scan skips values swapped in from the right. A strict scan-before-right condition leaves one unknown slot unprocessed.

### 9.5 Interviewer Expectations

Describe all four intervals and prove that every transition shrinks the unknown range.

### 9.6 Pattern Transfer

The same partition structure can group values smaller than, equal to, or greater than a pivot when sorting arrays with duplicates.

### 9.7 Memory Hook

Zero goes left, two goes right, one moves the scan.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**Θ(n) worst case.** Every iteration reduces the unknown range by one position.

### 10.2 Space Complexity

**O(1) auxiliary.** Use three indices and a swap temporary. **O(1) additional output.** The input array is rearranged in place.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | Θ(n) worst case | Every iteration reduces the unknown range by one position. |
| Auxiliary Space | O(1) | Use three indices and a swap temporary. |
| Output Space | O(1) additional | The input array is rearranged in place. |

## 11. Quick Revision Notes

- Pattern and state — Dutch National Flag partition.
- Invariant — only the segment from scan through twoStart is unknown.
- Boundary — the final unknown slot still needs inspection.
- Pitfall — recheck the result of a right-side swap.
- Time Θ(n) worst case. Auxiliary space O(1).
- Zero goes left, two goes right, one moves the scan.

## 12. References

- [LeetCode 75 — Sort Colors](https://leetcode.com/problems/sort-colors/description/)
