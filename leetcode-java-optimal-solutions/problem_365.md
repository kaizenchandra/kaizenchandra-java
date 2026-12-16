# LeetCode 365 — Water and Jug Problem

## 1. Problem Statement

Two initially empty jugs have capacities x and y, with unlimited water available. You may completely fill or empty either jug, or pour from one into the other until the source is empty or the receiver is full. Return whether their combined contents can equal target.

### Problem Information

| Attribute | Details |
| --- | --- |
| LeetCode Number | 365 |
| Difficulty | Medium |
| Primary Pattern | Mathematics and Number Theory |
| Supporting Patterns | Euclidean Algorithm, reachability invariant |
| Data Structures | Integer capacities and remainders |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/water-and-jug-problem/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| x=3, y=5, target=4 | true | Legal pours can leave four liters in the five-liter jug. |
| x=2, y=6, target=5 | false | Every reachable amount is a multiple of two. |

### Constraints

- 1 ≤ x,y,target ≤ 1000.
- The target cannot exceed x+y, and positive capacities permit an ordinary gcd test.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

All obtainable jug amounts are multiples of gcd(x,y). Conversely the fill-and-pour cycle can produce every multiple of that gcd below either jug's capacity.

### 2.2 Pattern Recognition

Full fills, empties, and pours are governed by the two capacity units. A divisibility invariant can characterize reachability without traversing every pair of volumes.

### 2.3 Optimal Strategy

Reject targets above total capacity. Compute the gcd with repeated remainder updates and return whether target is divisible by it.

### 2.4 Why This Approach?

Capacity and the gcd capture both physical limits and attainable volumes. Euclid's algorithm needs only constant integer state and a logarithmic number of divisions.

## 3. Interview Explanation

I would look for a volume invariant. Starting from two empty jugs, every full capacity is a multiple of the greatest common divisor of the capacities. A pour transfers either the source's whole amount or the receiving jug's remaining space, so it preserves that divisibility in both jugs. Thus any reachable total must be divisible by the gcd and fit within the combined capacity. To see sufficiency, repeatedly fill one jug and pour it into the other, emptying the receiver whenever it fills. The amount left in the receiver cycles through multiples of the source capacity modulo the receiver capacity, covering every gcd multiple. If the target exceeds the larger jug, measure the remainder in the smaller one and fill the larger. I compute the gcd with Euclid's algorithm.

## 4. Step-by-Step Algorithm

1. Check whether target exceeds x+y and return false if it does.
2. While the second capacity variable is nonzero, replace the pair with the second variable and the first variable modulo the second.
3. After the loop, the first variable is the gcd. Return whether target has zero remainder modulo that gcd.

## 5. Optimal Java Solution

```java
class Solution {
    public boolean canMeasureWater(int x, int y, int target) {
        if (target > x + y) {
            return false;
        }
        while (y != 0) {
            int remainder = x % y;
            x = y;
            y = remainder;
        }
        return target % x == 0;
    }
}
```

### Code Explanation

The capacity check uses the original values before the Euclidean variables are overwritten. Both capacities begin positive, so the final divisor cannot be zero.

## 6. Detailed Dry Run

### 6.1 Input

x=3, y=5, target=4.

### 6.2 Initial State

The capacity sum is 8, so target passes the physical bound.

### 6.3 Execution Trace

| x before | y before | Remainder | Next pair |
| --- | --- | --- | --- |
| 3 | 5 | 3 | (5,3) |
| 5 | 3 | 2 | (3,2) |
| 3 | 2 | 1 | (2,1) |
| 2 | 1 | 0 | (1,0) |

### 6.4 Final State and Output

The gcd is one and 4 modulo 1 is zero. Return true.

## 7. Correctness Reasoning

Let g=gcd(x,y). Both initial amounts are multiples of g. Filling and emptying preserve that property, and a legal pour transfers the minimum of a source amount and the receiving space, each a multiple of g. Thus total capacity and divisibility are necessary. For sufficiency, take a source capacity a and receiving capacity b. Starting with the source empty, fill it and pour continuously into the receiver, emptying the receiver on every fill, including an exact final fill. At the end the source is empty and the receiver amount is the old amount plus a modulo b. Repetition visits exactly every residue that is a multiple of g because a/g and b/g are coprime. Filling the receiver directly additionally obtains b. Therefore every feasible multiple up to the larger capacity can be held while the other jug is empty. For a larger target, measure target minus the larger capacity in the smaller jug by the same argument, then fill the larger one. Euclid computes g because replacing (a,b) with (b,a mod b) preserves common divisors.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Coprime capacities | 3,5,4 | true | Every total through the combined capacity is attainable. |
| Divisibility fails | 2,6,5 | false | Parity cannot change. |
| Capacity fails | 1,2,4 | false | The total space is only three. |
| Both full | 1,2,3 | true | Both jug amounts may contribute. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Look for continuous-looking operations constrained by integer capacities and a reachability decision.

### 9.2 Problem-Solving Mental Model

Find a divisor preserved by each legal transfer, then show a constructive modular cycle achieves all allowed residues.

### 9.3 Key Insight to Remember

The gcd describes attainable volume granularity, and the total capacity caps the target.

### 9.4 Common Mistakes and Pitfalls

Check combined capacity, not just the larger jug, and prove sufficiency beyond the divisibility invariant.

### 9.5 Interviewer Expectations

Explain both the invariant and the modular pour process, and analyze Euclid rather than the number of hypothetical pours.

### 9.6 Pattern Transfer

Gcd invariants recur in fixed-step reachability and integer resource-transfer problems, with feasibility bounds specific to the allowed operations.

### 9.7 Memory Hook

Fit the target in both jugs and require gcd divisibility.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**O(log(min(x,y)+1)).** Euclid's algorithm takes logarithmically many remainder iterations after ordering the capacities.

### 10.2 Space Complexity

**O(1) auxiliary.** Retain two remainders and the target. **O(1) output.** Return whether the requested total is measurable.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
| --- | --- | --- |
| Time Complexity | O(log(min(x,y)+1)) | Euclid's algorithm takes logarithmically many remainder iterations after ordering the capacities. |
| Auxiliary Space | O(1) | Retain two remainders and the target. |
| Output Space | O(1) | Return whether the requested total is measurable. |

## 11. Quick Revision Notes

- Pattern: gcd-based reachability.
- Fills and pours preserve volume multiples.
- Constructive residues show every feasible multiple can be reached.
- O(log(min(x,y)+1)) time, O(1) auxiliary space.
- Fit the target in both jugs and require gcd divisibility.

## 12. References

- [LeetCode 365 — Water and Jug Problem](https://leetcode.com/problems/water-and-jug-problem/description/)
