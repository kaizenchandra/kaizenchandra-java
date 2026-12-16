# LeetCode 658 — Find K Closest Elements

## 1. Problem Statement

Return the k elements of a nondecreasing array closest to x, ordered ascending. Closeness compares absolute distance first, then favors the smaller value when distances tie. Include duplicate occurrences as distinct available elements. Leave the input unchanged.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 658 |
| Difficulty | Medium |
| Primary Pattern | Binary Search |
| Supporting Patterns | Fixed-size windows, sorted order |
| Data Structures | Boundary indices, result list |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/find-k-closest-elements/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `arr=[1,2,3,4,5], k=4, x=3` | `[1,2,3,4]` | In a tie between 1 and 5, choose 1. |
| `arr=[1,1,2,3], k=2, x=-5` | `[1,1]` | Both copies of the nearest value count. |

### Constraints

- `1 ≤ k ≤ arr.length ≤ 10,000`; `−10,000 ≤ arr[i],x ≤ 10,000`; the array is sorted ascending.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

An optimal set of k entries can be represented as a contiguous window. Adjacent windows share k−1 elements, so to compare them, compare only the old left value and the incoming right value.

### 2.2 Pattern Recognition

A sorted result of fixed size near a target suggests locating a window. The comparison with its next window becomes monotone because both compared endpoints increase with the start index.

### 2.3 Optimal Strategy

Binary search window starts from zero through n−k. At mid compare the directed distances `x-arr[mid]` and `arr[mid+k]-x`. Shift right only when the first is greater. Copy the final k-value window.

### 2.4 Why This Approach?

The endpoint comparison uses signed differences, which correctly chooses the closer side even when x lies outside the array. On an exact tie, the left endpoint wins.

## 3. Interview Explanation

I would use the fact that the k closest values in a sorted array can be taken as one window. If I select values on both sides of a skipped value, the intermediate value is at least as close as one of those extremes and can replace it, respecting the smaller-value tie rule. To compare a window with the one starting a position later, only two values change: its old left endpoint and the new right endpoint. I compare their directed differences from x. When the left difference is larger I prefer moving right; otherwise I can stay left. Because the two endpoint values increase with the window start, that decision only changes in one direction. I binary search for the best start, then return k entries in order. The time is logarithmic search plus linear output.

## 4. Step-by-Step Algorithm

1. Initialize low to zero and high to the last feasible start, n−k.
2. While the interval has multiple starts, compare the old left and new right endpoint for the midpoint window.
3. If the left difference is greater, move low to mid+1. Otherwise move high to mid.
4. Append the k consecutive values beginning at low and return them.

## 5. Optimal Java Solution

```java
import java.util.ArrayList;
import java.util.List;

class Solution {
    public List<Integer> findClosestElements(int[] arr, int k, int x) {
        int low = 0;
        int high = arr.length - k;
        while (low < high) {
            int mid = low + (high - low) / 2;
            if (x - arr[mid] > arr[mid + k] - x) {
                low = mid + 1;
            } else {
                high = mid;
            }
        }
        List<Integer> result = new ArrayList<>(k);
        for (int i = low; i < low + k; i++) {
            result.add(arr[i]);
        }
        return result;
    }
}
```

### Code Explanation

`mid + k` is safe because mid is below high when the loop runs. The strict inequality keeps smaller values on a tie, and all differences fit int.

## 6. Detailed Dry Run

### 6.1 Input

`arr=[1,2,3,4,5,6,7], k=3, x=5`.

### 6.2 Initial State

Candidate starts are `[0,4]`.

### 6.3 Execution Trace

| Range | Mid | Outgoing left, incoming right | Directed differences | Next range |
| --- | --- | --- | --- | --- |
| [0,4] | 2 | 3,6 | 2,1 | [3,4] |
| [3,4] | 3 | 4,7 | 1,2 | [3,3] |

### 6.4 Final State and Output

Return `[4,5,6]`, the three closest elements in ascending order.

## 7. Correctness Reasoning

For an intermediate skipped element between two selected endpoints, its distance is no larger than the worse endpoint distance, and ties can be resolved toward the smaller value. Consequently an optimal contiguous window exists. Between adjacent windows, only outgoing a and incoming b differ, with a≤b. For distinct endpoints, the right window improves exactly when `2x > a+b`, while equality favors a. Equal endpoints yield identical values for either choice. The sum a+b is nondecreasing with the start. Thus shifts prescribed before the threshold are improving or neutral, and windows after it are worsening or neutral. The searched boundary gives an optimal window.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Exact endpoint tie | `[1,2,3,4,5], 4, 3` | `[1,2,3,4]` | Smaller value wins. |
| Target before data | `[1,1,2,3], 2, -5` | `[1,1]` | Directed distances select the earliest window. |
| Take all | `[1,2], 2, 50` | `[1,2]` | No search required. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

A sorted sequence and fixed-size nearest neighborhood give contiguous candidates and replace-one comparisons.

### 9.2 Problem-Solving Mental Model

Compare adjacent windows by their symmetric difference. Ask how that comparison changes when the midpoint increases.

### 9.3 Key Insight to Remember

The sign of the endpoint preference changes at most once because their sum is nondecreasing.

### 9.4 Common Mistakes and Pitfalls

Use `mid+k` for the entering endpoint and keep left on exact ties. Taking absolute values can disrupt the monotonic comparison when duplicates occur.

### 9.5 Interviewer Expectations

Explain contiguity, midpoint safety, and the tie rule. Include output generation in time.

### 9.6 Pattern Transfer

K Closest Points to Origin (973) also selects the closest k items, without a sorted 1D window property.

### 9.7 Memory Hook

Binary search the start by comparing the departing and entering values.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**O(log(n−k+1) + k).** For n inputs and k outputs, binary search at most n−k+1 window starts, then append k values.

### 10.2 Space Complexity

**O(1) auxiliary.** Apart from the result list, only scalar search state is kept. **O(k) output.** The result holds k integers in sorted order.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | O(log(n−k+1) + k) | For n inputs and k outputs, binary search at most n−k+1 window starts, then append k values. |
| Auxiliary Space | O(1) | Apart from the result list, only scalar search state is kept. |
| Output Space | O(k) | The result holds k integers in sorted order. |

## 11. Quick Revision Notes

- Pattern: lower-bound search on window starts.
- Compare x−left with enteringRight−x.
- Move right only on strict improvement.
- Bounds: O(log(n−k+1)+k) time and O(1) auxiliary space.
- Hook: choose the closer boundary.
- Time O(log(n−k+1) + k). Auxiliary space O(1).
- Binary search the start by comparing the departing and entering values.

## 12. References

- [LeetCode 658 — Find K Closest Elements](https://leetcode.com/problems/find-k-closest-elements/description/)
