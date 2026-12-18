# LeetCode 1539 — Kth Missing Positive Number

## 1. Problem Statement

Given a strictly increasing array of positive integers, return the kth positive integer absent from it, with k counted from one. Missing values before the first entry, between entries, and after the last entry all count.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 1539 |
| Difficulty | Easy |
| Primary Pattern | Binary Search |
| Supporting Patterns | Prefix missing-count formula |
| Data Structures | Scalar interval bounds |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/kth-missing-positive-number/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `arr=[2,3,4,7,11], k=5` | `9` | Missing values begin 1,5,6,8,9. |
| `arr=[1,2,3,4], k=2` | `6` | Both missing values are beyond the array. |

### Constraints

- `1 ≤ arr.length ≤ 1000`, `1 ≤ arr[i] ≤ 1000`, and `1 ≤ k ≤ 1000`. Input is strictly increasing.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

Through value arr[i], there are arr[i] positive integers but only i+1 observed ones. The difference is the number already missing.

### 2.2 Pattern Recognition

The missing prefix count is monotone, so locating the first prefix where it reaches k is a lower-bound search.

### 2.3 Optimal Strategy

Search the first index i for which `arr[i]-(i+1) >= k`, using n as the sentinel if the threshold is never reached. The missing value lies after i present entries, so it equals k+i.

### 2.4 Why This Approach?

The search skips complete gaps without enumerating missing integers. The same answer formula covers the case after the final array element.

## 3. Interview Explanation

At position i, I know how many positive integers are missing up through that array value. There are arr of i possible positive integers and i plus one actually present, so subtraction gives the missing count. That count is nondecreasing as i advances. I binary search the first position whose missing count is at least k, using the array length as a boundary when there is no such position. At that point the kth missing integer lies after exactly that many present values. Together with the k missing values through the answer, that gives k plus the boundary index. This also covers an answer before the first entry or after the last one. The search takes logarithmic time and constant space.

## 4. Step-by-Step Algorithm

1. Set low to zero and high to arr.length.
2. For mid below high, compute `arr[mid]-mid-1`.
3. If the count reaches k, set high to mid; otherwise set low to mid+1.
4. Return k+low when the bounds meet.

## 5. Optimal Java Solution

```java
class Solution {
    public int findKthPositive(int[] arr, int k) {
        int low = 0;
        int high = arr.length;
        while (low < high) {
            int mid = low + (high - low) / 2;
            int missing = arr[mid] - mid - 1;
            if (missing >= k) {
                high = mid;
            } else {
                low = mid + 1;
            }
        }
        return k + low;
    }
}
```

### Code Explanation

The high endpoint can equal array length but is never read, since the midpoint is below high while the range is nonempty.

## 6. Detailed Dry Run

### 6.1 Input

`arr=[2,3,4,7,11], k=5`.

### 6.2 Initial State

The candidate boundary is in [0,5].

### 6.3 Execution Trace

| Low, high | Mid | Missing through arr[mid] | Next range |
| --- | --- | --- | --- |
| 0,5 | 2 | 4−3=1 | [3,5] |
| 3,5 | 4 | 11−5=6 | [3,4] |
| 3,4 | 3 | 7−4=3 | [4,4] |

### 6.4 Final State and Output

The boundary is 4. Return 5+4=9.

## 7. Correctness Reasoning

Increasing adjacent array entries differ by at least one, so the derived missing counts are nondecreasing. Let i be the first index reaching k or n if absent. Every present value before index i lies before the kth missing value and every present value at or beyond i lies after it. Therefore the first k missing positives and i present positives total k+i numbers through the answer. Binary search returns precisely i.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Before first | `[5,6], 2` | `2` | Boundary zero. |
| After last | `[1,2,3,4], 2` | `6` | Sentinel boundary n. |
| Interior gap | `[1,4], 2` | `3` | Missing count jumps. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Rank among omissions can be recovered from a monotone count at present values.

### 9.2 Problem-Solving Mental Model

Compare the size of a positive integer prefix with how many elements of it are present.

### 9.3 Key Insight to Remember

The answer's numeric value equals missing count plus present count through it.

### 9.4 Common Mistakes and Pitfalls

Use i+1 in the count and consider n as a valid boundary.

### 9.5 Interviewer Expectations

Derive the missing-count formula and justify why k+boundary is the answer even beyond the array.

### 9.6 Pattern Transfer

Missing Number (268) also contrasts expected and observed values, with one omitted item and different ordering guarantees.

### 9.7 Memory Hook

Search the missing count, then add the number of preceding present values.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**O(log(n+1)).** The n+1 candidate prefix positions are halved by each comparison.

### 10.2 Space Complexity

**O(1) auxiliary.** Use two index bounds. **O(1) output.** Return one missing integer.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | O(log(n+1)) | The n+1 candidate prefix positions are halved by each comparison. |
| Auxiliary Space | O(1) | Use two index bounds. |
| Output Space | O(1) | Return one missing integer. |

## 11. Quick Revision Notes

- Pattern is lower-bound binary search on missing prefixes.
- Boundary at n means the required omission lies after every array entry.
- Time O(log(n+1)). Auxiliary space O(1).
- Search the missing count, then add the number of preceding present values.

## 12. References

- [LeetCode 1539 — Kth Missing Positive Number](https://leetcode.com/problems/kth-missing-positive-number/description/)
