# LeetCode 825 — Friends Of Appropriate Ages

## 1. Problem Statement

Each entry in ages represents a distinct person. Person x sends a request to a different person y unless y's age is at most half of x's age plus seven, y is older than x, or y is over 100 while x is under 100. Return the total number of directed requests. A request from x to y is separate from a request from y to x. The input remains unchanged.

### Problem Information

| Attribute | Details |
| --- | --- |
| LeetCode Number | 825 |
| Difficulty | Medium |
| Primary Pattern | Frequency Counting |
| Supporting Patterns | Prefix sums, inequality simplification |
| Data Structures | Primitive age arrays |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/friends-of-appropriate-ages/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| [16,16,17,18] | 5 | The two 16-year-olds send one each, the 17-year-old sends two, and the 18-year-old sends one. |
| [14,14] | 0 | Even a same-age recipient is too young at age 14. |

### Constraints

- 1 ≤ ages.length ≤ 20,000 and 1 ≤ ages[i] ≤ 120.
- The fixed age domain supports array counts. At most 399,980,000 directed requests are possible, which fits int.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

For a sender aged a, the allowed recipient ages form the integer interval from floor(a/2)+8 through a. The 100-year rule is implied by the condition that a recipient cannot be older. All people of age a have the same candidate count and each must exclude exactly their own index.

### 2.2 Pattern Recognition

The relation uses age values alone, ages lie in a tiny domain, and recipients occupy a contiguous age range. Aggregate people by age and use prefix sums for range counts.

### 2.3 Optimal Strategy

Populate age frequencies and their cumulative sums. For each possible sender age from 15 through 120 with positive frequency, subtract the prefix through floor(a/2)+7 from the prefix through a, then subtract one for the sender. Multiply by the sender frequency and add to the answer.

### 2.4 Why This Approach?

Grouping removes the need to inspect individual pairs. Each range calculation is constant time and the fixed-size arrays give predictable performance.

## 3. Interview Explanation

I would group people by age because everyone of the same age has the same age-based eligibility rules. A recipient must be older than half the sender's age plus seven and must be at most the sender's age. The condition involving age one hundred is already covered by the second bound. That leaves a contiguous age interval, so a prefix sum of the frequency array gives the candidate count with one subtraction. For sender ages below fifteen that interval is empty. At higher ages it includes the sender, so I subtract one before multiplying by the number of people of that age. The products count directed requests, so a mutual pair contributes twice. The running time is linear in the number of people plus the fixed age range.

## 4. Step-by-Step Algorithm

1. Count people by age in an array of length 121.
2. Build a prefix array of people at most each age.
3. For each populated age from 15 through 120, compute the largest forbidden lower age using integer division plus seven.
4. Subtract that prefix count from the prefix through the sender's age, then exclude the sender.
5. Multiply by the age frequency, add to the total, and return it.

## 5. Optimal Java Solution

```java
class Solution {
    public int numFriendRequests(int[] ages) {
        int[] counts = new int[121];
        for (int age : ages) {
            counts[age]++;
        }
        int[] prefix = new int[counts.length];
        for (int age = 1; age < counts.length; age++) {
            prefix[age] = prefix[age - 1] + counts[age];
        }

        int requests = 0;
        for (int age = 15; age < counts.length; age++) {
            if (counts[age] == 0) {
                continue;
            }
            int lastTooYoung = age / 2 + 7;
            int recipients = prefix[age] - prefix[lastTooYoung] - 1;
            requests += counts[age] * recipients;
        }
        return requests;
    }
}
```

### Code Explanation

Age zero in the prefix array is a sentinel. The strict lower constraint is applied by subtracting the prefix up to the last forbidden age. The loop starts at 15 because younger senders have no eligible interval.

## 6. Detailed Dry Run

### 6.1 Input

ages = [16,16,17,18].

### 6.2 Initial State

Nonzero frequencies are f[16]=2, f[17]=1, f[18]=1. Prefix values through ages 15, 16, 17, and 18 are 0, 2, 3, and 4.

### 6.3 Execution Trace

| Sender age | Frequency | Last forbidden age | Eligible including self | Request contribution | Running total |
| --- | --- | --- | --- | --- | --- |
| 16 | 2 | 15 | 2−0 = 2 | 2 × 1 = 2 | 2 |
| 17 | 1 | 15 | 3−0 = 3 | 1 × 2 = 2 | 4 |
| 18 | 1 | 16 | 4−2 = 2 | 1 × 1 = 1 | 5 |

### 6.4 Final State and Output

Return 5. Missing sender frequencies contribute zero.

## 7. Correctness Reasoning

Translate the strict age test for integral ages to y≥floor(a/2)+8. The other effective bound is y≤a; this already excludes recipients over 100 from senders under 100. For a≤14 the lower bound exceeds a. For a≥15, a is included and prefix subtraction counts every person in the valid interval exactly once, including the sender. Excluding that index gives the correct directed out-degree for each member of the age group. Summing these out-degrees counts every request exactly once.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Single person | [120] | 0 | Self request excluded. |
| Minimum eligible age | [15,15] | 2 | Two directed requests. |
| Too young | [14,14] | 0 | Empty age interval. |
| Age boundary | [99,100,101] | 3 | Requests flow from older to younger. |
| All same age | 20,000 people aged 120 | 399980000 | Maximum possible directed count. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Look for pair conditions that only depend on grouped values and form an interval of valid recipients.

### 9.2 Problem-Solving Mental Model

Solve the inequalities for the recipient age. After grouping equal senders, ask whether the interval contains their own index and whether the desired count is directed.

### 9.3 Key Insight to Remember

One prefix difference per age yields all age-compatible recipients, with exactly one exclusion for each sender.

### 9.4 Common Mistakes and Pitfalls

Keep the lower bound strict, avoid negative counts below age 15, and subtract self per sender rather than once per age group total.

### 9.5 Interviewer Expectations

Explain the redundant condition, the floor operation for odd ages, and why mutual requests count as two.

### 9.6 Pattern Transfer

An age or score range condition can often be counted by frequencies and prefix sums. The same transformation works for other bounded integer attributes when eligibility is contiguous.

### 9.7 Memory Hook

Count the age interval and remove the sender.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**Θ(n+A).** Count n people, then build and query prefix counts on the age range A=120.

### 10.2 Space Complexity

**O(A) auxiliary.** Frequencies and prefix counts are indexed by age. **O(1) output.** Return the total number of directed requests.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
| --- | --- | --- |
| Time Complexity | Θ(n+A) | Count n people, then build and query prefix counts on the age range A=120. |
| Auxiliary Space | O(A) | Frequencies and prefix counts are indexed by age. |
| Output Space | O(1) | Return the total number of directed requests. |

## 11. Quick Revision Notes

- Pattern: age frequencies and prefix-range counting.
- The inclusive allowed ages are floor(a/2)+8 through a.
- Each age group contributes its frequency times the eligible count minus one per sender.
- Θ(n+A) time, O(A) auxiliary space.
- Count the age interval and remove the sender.

## 12. References

- [LeetCode 825 — Friends Of Appropriate Ages](https://leetcode.com/problems/friends-of-appropriate-ages/description/)
