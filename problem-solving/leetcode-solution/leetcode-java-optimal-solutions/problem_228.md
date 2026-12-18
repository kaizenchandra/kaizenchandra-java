# LeetCode 228 — Summary Ranges

## 1. Problem Statement

Given a sorted array of unique integers, return the shortest sorted list of inclusive ranges that covers exactly its values. No range may include an absent value or overlap another range. Format singletons as "a" and multi-value ranges as "a->b". The input is unchanged.

### Problem Information

| Attribute | Details |
| --- | --- |
| LeetCode Number | 228 |
| Difficulty | Easy |
| Primary Pattern | Arrays and Strings |
| Supporting Patterns | Consecutive runs, two pointers |
| Data Structures | Result list |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/summary-ranges/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| [0,1,2,4,5,7] | ["0->2","4->5","7"] | The gaps at 3 and 6 separate three runs. |
| [] | [] | There are no values to cover. |

### Constraints

- 0 ≤ nums.length ≤ 20. The values span the entire signed 32-bit integer range.
- Entries are unique and sorted ascending. Consecutiveness arithmetic must allow differences larger than int.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

Each maximal consecutive run forms one range. A missing integer forces a boundary, while splitting a consecutive run would unnecessarily increase the number of output ranges.

### 2.2 Pattern Recognition

The data is already sorted, and an exact cover prohibits including holes. Check adjacent differences to locate every mandatory boundary.

### 2.3 Optimal Strategy

Begin at the first unused index and advance the end while successive values differ by exactly one. Append a singleton or endpoint pair, then resume at the next index. Widen arithmetic before calculating the difference.

### 2.4 Why This Approach?

Every examined adjacency either extends the current run or closes it. The pass constructs the minimum representation directly without sorting or intermediate range objects.

## 3. Interview Explanation

I would scan for maximal runs of consecutive values. Because the input is sorted and unique, I can extend a run whenever the next value differs from the current value by exactly one. A larger gap means I have to close the range, since including that gap would cover a number missing from the input. I format that range using only its first and last entries, with a separate format for a singleton. I widen the difference to long before subtracting so the two extreme int values cannot overflow. Then I move to the first unused entry and repeat. The resulting list is minimal because every gap forces a separate range and I use only one range within each run. This is one pass with constant auxiliary space.

## 4. Step-by-Step Algorithm

1. Initialize an empty result list and set the start index to zero.
2. For each unprocessed start, advance end from start across consecutive neighbors using a long difference.
3. Append the start value for a singleton, or format the start and end values with the arrow.
4. Move start to end+1 and return the result after all elements are represented.

## 5. Optimal Java Solution

```java
import java.util.ArrayList;
import java.util.List;

class Solution {
    public List<String> summaryRanges(int[] nums) {
        List<String> ranges = new ArrayList<>();
        int start = 0;
        while (start < nums.length) {
            int end = start;
            while (end + 1 < nums.length && (long) nums[end + 1] - nums[end] == 1L) {
                end++;
            }
            ranges.add(start == end ? Integer.toString(nums[start]) : nums[start] + "->" + nums[end]);
            start = end + 1;
        }
        return ranges;
    }
}
```

### Code Explanation

The end pointer stays within array bounds by checking end+1 first. The cast before subtraction protects the signed-extreme case. Equality of indices identifies a singleton without examining the formatted values.

## 6. Detailed Dry Run

### 6.1 Input

nums = [−3,−2,0,1,2,5].

### 6.2 Initial State

The result is empty and start is zero.

### 6.3 Execution Trace

| Start | Consecutive extensions | Stop | Emitted string |
| --- | --- | --- | --- |
| 0 at −3 | −2 | Gap from −2 to 0 | "-3->-2" |
| 2 at 0 | 1,2 | Gap from 2 to 5 | "0->2" |
| 5 at 5 | None | End of array | "5" |

### 6.4 Final State and Output

The ordered result is ["-3->-2","0->2","5"], with each input value included exactly once.

## 7. Correctness Reasoning

Extending only when the next value differs by one ensures that every integer between the run endpoints appears in the input. At termination of a run, the next value is absent or separated by a gap, so crossing the boundary would include at least one absent integer. Thus each maximal run needs a separate range. The algorithm represents each as one range, in increasing order, which achieves the lower bound on the number of ranges.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Empty | [] | [] | Nothing is emitted. |
| Singleton | [7] | ["7"] | No arrow. |
| Mixed runs | [0,1,2,4,5,7] | ["0->2","4->5","7"] | Final singleton. |
| Extreme gap | [−2147483648,2147483647] | ["-2147483648","2147483647"] | Difference arithmetic must be wide. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Look for a sorted array, exact coverage, and missing values that force output boundaries.

### 9.2 Problem-Solving Mental Model

Ask where a range must end. Every gap causes a mandatory split, so continue a run until the first gap or end.

### 9.3 Key Insight to Remember

Maximal consecutive runs are exactly the minimum-size range list.

### 9.4 Common Mistakes and Pitfalls

Widen before subtracting, include the final run, and use singleton formatting when start equals end.

### 9.5 Interviewer Expectations

Explain why the representation is minimal and cover signed-extreme adjacency.

### 9.6 Pattern Transfer

The same consecutive-run scan coalesces sorted identifiers or timestamps when gaps require distinct records.

### 9.7 Memory Hook

Grow through +1 and close at a gap.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**O(n+B).** Scan n entries and materialize B output characters. For fixed-width Java ints B is O(n).

### 10.2 Space Complexity

**O(1) auxiliary.** Keep range endpoints and constant-size decimal formatting state outside the output. **O(r+B) output.** Return r strings with B total characters.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
| --- | --- | --- |
| Time Complexity | O(n+B) | Scan n entries and materialize B output characters. For fixed-width Java ints B is O(n). |
| Auxiliary Space | O(1) | Keep range endpoints and constant-size decimal formatting state outside the output. |
| Output Space | O(r+B) | Return r strings with B total characters. |

## 11. Quick Revision Notes

- Pattern: scan maximal consecutive runs.
- The start and end indices delimit exactly one output entry.
- The neighbor difference is computed in long.
- O(n+B) time, O(1) auxiliary space.
- Grow through +1 and close at a gap.

## 12. References

- [LeetCode 228 — Summary Ranges](https://leetcode.com/problems/summary-ranges/description/)
