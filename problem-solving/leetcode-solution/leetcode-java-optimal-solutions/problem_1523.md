# LeetCode 1523 — Count Odd Numbers in an Interval Range

## 1. Problem Statement

Return the number of odd integers in the inclusive interval from low through high. Both endpoints are nonnegative.

### Problem Information

| Attribute | Details |
| --- | --- |
| LeetCode Number | 1523 |
| Difficulty | Easy |
| Primary Pattern | Mathematics and Number Theory |
| Supporting Patterns | Parity, prefix counting |
| Data Structures | Integer endpoints |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/count-odd-numbers-in-an-interval-range/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| low = 3, high = 7 | 3 | The odds are 3, 5, and 7. |
| low = 8, high = 10 | 1 | The only odd integer is 9. |

### Constraints

- 0 ≤ low ≤ high ≤ 1,000,000,000.
- The interval can contain more than a billion integers. The expression high+1 remains within int.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

Successive nonnegative integers alternate in parity. Among the first t nonnegative integers 0 through t−1, exactly floor(t/2) are odd.

### 2.2 Pattern Recognition

The property repeats every two positions, and the input is an interval. A prefix count handles both endpoints without iterating through the interval.

### 2.3 Optimal Strategy

Count odd integers below high+1, then subtract the number below low. The expression is (high+1)/2−low/2 with integer division on nonnegative values.

### 2.4 Why This Approach?

Prefix subtraction handles all endpoint parity combinations uniformly and takes constant work even for the largest allowed span.

## 3. Interview Explanation

I would count using a prefix function. Starting at zero, every consecutive pair zero and one, two and three, and so on contains exactly one odd number. So the number of odds below a nonnegative boundary t is t divided by two with the fractional part removed. The desired interval is inclusive. I take the prefix ending just after high and subtract the prefix ending just before low. Written with exclusive boundaries, that is the count below high plus one minus the count below low. This handles low equal to zero and singleton intervals directly. The maximum high plus one fits in a Java int under the constraints. The calculation uses constant time and space.

## 4. Step-by-Step Algorithm

1. Compute the count of odds in [0,high+1) by integer division of high+1 by two.
2. Compute the count of odds in [0,low) by integer division of low by two.
3. Return the difference.

## 5. Optimal Java Solution

```java
class Solution {
    public int countOdds(int low, int high) {
        return (high + 1) / 2 - low / 2;
    }
}
```

### Code Explanation

Java integer division truncates toward zero, which equals floor for the nonnegative operands used here. The first prefix includes high by using its exclusive successor.

## 6. Detailed Dry Run

### 6.1 Input

low = 3, high = 7.

### 6.2 Initial State

Use the exclusive boundaries 8 and 3.

### 6.3 Execution Trace

| Prefix | Exclusive boundary | Count |
| --- | --- | --- |
| Upper | 8 | 8/2 = 4 |
| Lower | 3 | 3/2 = 1 |
| Difference | 4−1 | 3 |

### 6.4 Final State and Output

Return 3. Subtracting the lower prefix removes 1 while retaining 3, 5, and 7.

## 7. Correctness Reasoning

Partition [0,t) into floor(t/2) full even-odd pairs. If there is one leftover integer it is even and adds no odd number. Therefore the prefix formula is exact. The interval [low,high] is [0,high+1) with [0,low) removed, so subtracting their odd counts gives precisely the requested value.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Zero | low = 0, high = 0 | 0 | Even singleton. |
| Odd singleton | low = 5, high = 5 | 1 | Both endpoints refer to one included number. |
| Mixed endpoints | low = 4, high = 9 | 3 | Odds are 5,7,9. |
| Full domain | low = 0, high = 1000000000 | 500000000 | No linear scan. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Look for an inclusive range and a property that repeats periodically.

### 9.2 Problem-Solving Mental Model

Count occurrences in a prefix with an exclusive upper endpoint and subtract prefixes.

### 9.3 Key Insight to Remember

Below t there are exactly floor(t/2) odd nonnegative integers.

### 9.4 Common Mistakes and Pitfalls

Use high+1 to include high and subtract the prefix below low, not the one including low.

### 9.5 Interviewer Expectations

Explain the pairing proof, the endpoint convention, and why no overflow occurs.

### 9.6 Pattern Transfer

Prefix differences can count other periodic properties, such as integers congruent to a fixed residue modulo k.

### 9.7 Memory Hook

Use pairs in two prefixes and subtract.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**Θ(1).** Evaluate two integer quotients and their difference.

### 10.2 Space Complexity

**O(1) auxiliary.** No data structure depends on the interval length. **O(1) output.** Return the count.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
| --- | --- | --- |
| Time Complexity | Θ(1) | Evaluate two integer quotients and their difference. |
| Auxiliary Space | O(1) | No data structure depends on the interval length. |
| Output Space | O(1) | Return the count. |

## 11. Quick Revision Notes

- Pattern: count odds in an exclusive prefix.
- Every [2k,2k+2) contributes one odd value.
- Use exclusive high+1 and low.
- Θ(1) time, O(1) auxiliary space.
- Use pairs in two prefixes and subtract.

## 12. References

- [LeetCode 1523 — Count Odd Numbers in an Interval Range](https://leetcode.com/problems/count-odd-numbers-in-an-interval-range/description/)
