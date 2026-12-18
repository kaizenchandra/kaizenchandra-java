# LeetCode 1431 — Kids With the Greatest Number of Candies

## 1. Problem Statement

For each child independently, consider giving that child all extraCandies. Return a Java list in input order indicating whether the child would then have a greatest candy count, allowing ties. The original counts remain unchanged.

### Problem Information

| Attribute | Details |
| --- | --- |
| LeetCode Number | 1431 |
| Difficulty | Easy |
| Primary Pattern | Arrays and Strings |
| Supporting Patterns | Maximum threshold, two passes |
| Data Structures | Result list |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/kids-with-the-greatest-number-of-candies/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| candies = [2,3,5,1,3], extraCandies = 3 | [true,true,true,false,true] | The first child ties the original leader. |
| candies = [12,1,12], extraCandies = 10 | [true,false,true] | The middle child only reaches 11. |

### Constraints

- 2 ≤ n = candies.length ≤ 100, 1 ≤ candies[i] ≤ 100, and 1 ≤ extraCandies ≤ 50.
- Every hypothetical total fits int.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

The candy count of every competitor remains fixed during each hypothetical award. The original maximum is a common target for each child to reach.

### 2.2 Pattern Recognition

The same maximum comparison is repeated for every item, and only the item under test changes. Compute the reference threshold once.

### 2.3 Optimal Strategy

Scan all counts to find the original maximum. Then for each child append whether that count plus the extra candy is at least the maximum.

### 2.4 Why This Approach?

The one precomputed threshold replaces repeated scans of competitors. Nonnegative extra candy means including the child's own original total in the threshold is harmless.

## 3. Interview Explanation

I would first find the largest original candy count. Each position represents a separate hypothetical award, so I never change the input. When testing a particular child, everyone else keeps their original amount. That child qualifies if the new total reaches or exceeds the original maximum. If the original maximum belongs only to the child under test, the new total automatically reaches it, so I can use the same threshold for all children. A tie counts as having a greatest number, which makes the comparison greater than or equal. I make one pass to compute the maximum and another to produce the booleans in order. The method takes linear time and only constant workspace beyond the result.

## 4. Step-by-Step Algorithm

1. Initialize the maximum to zero and scan the candy counts to find the largest.
2. Allocate an output list with capacity n.
3. For each child add the extra candy to the current count and compare it to the original maximum.
4. Append the comparison result and return the resulting list.

## 5. Optimal Java Solution

```java
import java.util.ArrayList;
import java.util.List;

class Solution {
    public List<Boolean> kidsWithCandies(int[] candies, int extraCandies) {
        int maximum = 0;
        for (int count : candies) {
            maximum = Math.max(maximum, count);
        }
        List<Boolean> result = new ArrayList<>(candies.length);
        for (int count : candies) {
            result.add(count + extraCandies >= maximum);
        }
        return result;
    }
}
```

### Code Explanation

The maximum is fixed in the second pass, and no simulated award is persisted. Java boxes the comparison to Boolean values in the required list result.

## 6. Detailed Dry Run

### 6.1 Input

candies = [2,3,5,1,3], extraCandies = 3.

### 6.2 Initial State

The first pass finds a maximum of 5 and the result list is empty.

### 6.3 Execution Trace

| Index | Original count | Hypothetical total | At least 5 |
| --- | --- | --- | --- |
| 0 | 2 | 5 | true |
| 1 | 3 | 6 | true |
| 2 | 5 | 8 | true |
| 3 | 1 | 4 | false |
| 4 | 3 | 6 | true |

### 6.4 Final State and Output

Return [true,true,true,false,true] in original child order.

## 7. Correctness Reasoning

Let M be the original maximum. If the tested child's new total is at least M, it is at least every unchanged competitor's total. If the new total is less than M, the tested child's original count was also below M, so another child still has M and the tested child fails. Thus the predicate is necessary and sufficient for every result entry.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Tie by extra | [2,5], extra 3 | [true,true] | Equality qualifies. |
| Too far behind | [1,100], extra 50 | [false,true] | Only the leader qualifies. |
| Equal initial counts | [5,5], extra 1 | [true,true] | Test each award independently. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Look for independent hypothetical updates tested against a global extremum.

### 9.2 Problem-Solving Mental Model

Ask which values remain unchanged across every hypothetical scenario and precompute the shared comparison.

### 9.3 Key Insight to Remember

Each child can be tested against the same original maximum.

### 9.4 Common Mistakes and Pitfalls

Accept ties, preserve input order, and do not modify counts across scenarios.

### 9.5 Interviewer Expectations

Explain why even the original leader may be compared with its old total safely.

### 9.6 Pattern Transfer

Similar evaluation works for independent improvements tested against a fixed global threshold or leaderboard maximum.

### 9.7 Memory Hook

Find the leader once and test every boost.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**Θ(n).** Find a maximum over n counts, then produce one result per count.

### 10.2 Space Complexity

**O(1) auxiliary.** Outside the result list only the maximum and loop state are needed. **Θ(n) output.** Return n boolean entries in input order.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
| --- | --- | --- |
| Time Complexity | Θ(n) | Find a maximum over n counts, then produce one result per count. |
| Auxiliary Space | O(1) | Outside the result list only the maximum and loop state are needed. |
| Output Space | Θ(n) | Return n boolean entries in input order. |

## 11. Quick Revision Notes

- Pattern: two scans with a shared maximum.
- Hypothetical awards are independent.
- Greater than or equal gives the correct tie behavior.
- Θ(n) time, O(1) auxiliary space.
- Find the leader once and test every boost.

## 12. References

- [LeetCode 1431 — Kids With the Greatest Number of Candies](https://leetcode.com/problems/kids-with-the-greatest-number-of-candies/description/)
