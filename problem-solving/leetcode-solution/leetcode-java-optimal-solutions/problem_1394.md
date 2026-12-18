# LeetCode 1394 — Find Lucky Integer in an Array

## 1. Problem Statement

A lucky value is a positive integer appearing exactly as many times as its value in the array. Return the largest lucky value, or −1 if none exists. The array remains unchanged.

### Problem Information

| Attribute | Details |
| --- | --- |
| LeetCode Number | 1394 |
| Difficulty | Easy |
| Primary Pattern | Frequency Counting |
| Supporting Patterns | Bounded direct addressing, descending search |
| Data Structures | Primitive count array |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/find-lucky-integer-in-an-array/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| [1,2,2,3,3,3] | 3 | Values 1, 2, and 3 all qualify, and 3 is largest. |
| [2,2,2,3,3] | −1 | Neither count equals its value. |

### Constraints

- 1 ≤ arr.length ≤ 500 and 1 ≤ arr[i] ≤ 500.
- A lucky value cannot be larger than arr.length because that many occurrences would be required.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

The condition is a direct comparison between a label and its frequency. Count how often each possible lucky value appears, then look from high to low.

### 2.2 Pattern Recognition

The words "frequency equals its value" point directly to counting. The positive bounded labels, and the tighter bound from array length, allow an integer array instead of hashing.

### 2.3 Optimal Strategy

Count only labels at most n in a length n+1 array. Scan candidates from n down to one and return the first candidate whose count equals the label, or −1 after exhausting the range.

### 2.4 Why This Approach?

Each relevant count is accumulated in constant time per occurrence, and the descending scan encodes the maximum requirement.

## 3. Interview Explanation

I would start with the fact that a value greater than the array length cannot occur often enough to qualify. That lets me make a count array with entries from zero through n and ignore values above n. I then walk the input once to count each feasible label. To find the largest lucky integer, I scan the possible values from n down to one and compare each label with its count. The first equality gives the maximum because every larger candidate has already failed or lies outside the feasible range. If there is no equality I return minus one. Counting takes linear time, the descending scan also takes at most linear time, and the count array uses linear extra space.

## 4. Step-by-Step Algorithm

1. Allocate a count array of length n+1.
2. For each input value at most n, increment the count at that value.
3. Try labels from n down to one and return the first whose count equals its label.
4. Return −1 if the search finishes with no match.

## 5. Optimal Java Solution

```java
class Solution {
    public int findLucky(int[] arr) {
        int[] counts = new int[arr.length + 1];
        for (int value : arr) {
            if (value < counts.length) {
                counts[value]++;
            }
        }
        for (int value = arr.length; value >= 1; value--) {
            if (counts[value] == value) {
                return value;
            }
        }
        return -1;
    }
}
```

### Code Explanation

Index zero is reserved and never treated as a candidate. The value filter prevents invalid indexing and does not change any feasible label's count.

## 6. Detailed Dry Run

### 6.1 Input

arr = [1,2,2,3,3,3].

### 6.2 Initial State

Counts after the scan are 1→1, 2→2, 3→3, and 4 through 6→0.

### 6.3 Execution Trace

| Candidate | Frequency | Decision |
| --- | --- | --- |
| 6 | 0 | Continue |
| 5 | 0 | Continue |
| 4 | 0 | Continue |
| 3 | 3 | Return 3 |

### 6.4 Final State and Output

Return 3. Smaller qualifying labels need no further inspection.

## 7. Correctness Reasoning

A lucky label is in [1,n]. The first loop records the exact frequency of every label in this range. The later comparison passes precisely for lucky values, and examining labels in descending order returns the largest such value. Exhaustion means none satisfies the definition.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Lucky singleton | [1] | 1 | Frequency and label agree. |
| Oversized label | [500] | −1 | Value cannot qualify and is skipped. |
| Several lucky labels | [1,2,2,3,3,3] | 3 | Largest wins. |
| No lucky label | [2,2,2,3,3] | −1 | Exact equality is required. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Look for bounded-value frequency tests with a largest-valid selection.

### 9.2 Problem-Solving Mental Model

Get a feasible label bound from the maximum possible frequency, then compare each count with its label.

### 9.3 Key Insight to Remember

No label above n can match its own frequency.

### 9.4 Common Mistakes and Pitfalls

Check for equality rather than at least the label, and scan high to low.

### 9.5 Interviewer Expectations

Explain why ignoring values above n is valid and how the scan resolves multiple candidates.

### 9.6 Pattern Transfer

Bounded counting arrays can check other self-referential frequency rules after deriving a feasible label range.

### 9.7 Memory Hook

Count the labels that could equal their counts.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**Θ(n).** Count n entries, then scan at most n feasible candidate labels.

### 10.2 Space Complexity

**O(n) auxiliary.** Count array uses one slot per feasible positive label plus index zero. **O(1) output.** Return one selected label or −1.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
| --- | --- | --- |
| Time Complexity | Θ(n) | Count n entries, then scan at most n feasible candidate labels. |
| Auxiliary Space | O(n) | Count array uses one slot per feasible positive label plus index zero. |
| Output Space | O(1) | Return one selected label or −1. |

## 11. Quick Revision Notes

- Pattern: direct-address frequencies.
- Check labels at most n and return the first equality from above.
- A missing equality yields −1.
- Θ(n) time, O(n) auxiliary space.
- Count the labels that could equal their counts.

## 12. References

- [LeetCode 1394 — Find Lucky Integer in an Array](https://leetcode.com/problems/find-lucky-integer-in-an-array/description/)
