# LeetCode 875 — Koko Eating Bananas

## 1. Problem Statement

Each hour, Koko selects one nonempty pile and eats at most k bananas from that pile. If the pile has fewer than k, she finishes it and cannot spend the remaining part of that hour on another pile. Return the smallest positive integer rate k at which she can finish all piles within h hours. The pile array is unchanged.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 875 |
| Difficulty | Medium |
| Primary Pattern | Binary Search on Answer |
| Supporting Patterns | Monotone feasibility; integer ceiling |
| Data Structures | Integer array and scalar search state |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/koko-eating-bananas/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `piles = [3,6,7,11], h = 8` | `4` | At 4, the hour requirements add up to 8. |
| `piles = [30,11,23,4,20], h = 5` | `30` | Hitting the deadline requires one hour per pile. |

### Constraints

- There are 1 through 10,000 piles, and each pile has 1 through 10⁹ bananas.
- `piles.length <= h <= 10^9`. A speed equal to the largest pile is feasible.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

A pile of size p takes ceiling(p/k) hours. The total is nonincreasing as k grows, so feasible integer speeds form an upper interval.

### 2.2 Pattern Recognition

The task asks for the minimum parameter satisfying a feasibility check and the numeric domain can be huge. A monotone predicate supports binary search on rate rather than simulation by hour.

### 2.3 Optimal Strategy

Binary search the inclusive interval from 1 to the maximum pile. At each midpoint sum integer ceiling-hours and discard that speed together with slower ones only when the total exceeds h.

### 2.4 Why This Approach?

The search halves the candidate rates at each step. A long accumulator prevents overflow across many large piles, and early exit on exceeding h avoids unnecessary traversal.

## 3. Interview Explanation

I'll first fix a candidate eating speed. Every pile then takes its size divided by the speed, rounded up, because she has to spend a separate hour on any leftover bananas from that pile. If the total fits h, all faster speeds also work. So I can binary search for the first feasible speed. My lower bound is one and my upper bound is the largest pile, because that rate takes one hour per pile and the constraints guarantee enough hours for that. On a feasible midpoint I keep it as a possible answer; on a failure I discard it and everything smaller. Each check is linear in the piles, and the number of checks is logarithmic in the maximum size.

## 4. Step-by-Step Algorithm

1. Set low to 1 and high to the largest pile.
2. While low is less than high, compute their midpoint and test how many hours that rate needs.
3. For each pile add `1 + (pile - 1) / speed` to a long total. Stop the check early if the total exceeds h.
4. For a feasible rate set high to the rate. Otherwise set low one above the rate.
5. Return the surviving lower bound.

## 5. Optimal Java Solution

```java
class Solution {
    public int minEatingSpeed(int[] piles, int h) {
        int low = 1;
        int high = 1;
        for (int pile : piles) {
            high = Math.max(high, pile);
        }
        while (low < high) {
            int speed = low + (high - low) / 2;
            if (canFinish(piles, speed, h)) {
                high = speed;
            } else {
                low = speed + 1;
            }
        }
        return low;
    }

    private boolean canFinish(int[] piles, int speed, int deadline) {
        long hours = 0;
        for (int pile : piles) {
            hours += 1 + (pile - 1) / speed;
            if (hours > deadline) {
                return false;
            }
        }
        return true;
    }
}
```

### Code Explanation

The ceiling expression uses positive inputs and avoids adding the rate to the pile. The helper only needs to distinguish whether the accumulated hours cross the deadline.

## 6. Detailed Dry Run

### 6.1 Input

`piles = [3,6,7,11]`, `h = 8`.

### 6.2 Initial State

Speed interval `[1,11]`.

### 6.3 Execution Trace

| Bounds | Speed | Pile hours | Total | New bounds |
| --- | --- | --- | --- | --- |
| `[1,11]` | 6 | 1,1,2,2 | 6 | `[1,6]` |
| `[1,6]` | 3 | 1,2,3,4 | 10 | `[4,6]` |
| `[4,6]` | 5 | 1,2,2,3 | 8 | `[4,5]` |
| `[4,5]` | 4 | 1,2,2,3 | 8 | `[4,4]` |

### 6.4 Final State and Output

Return 4. It meets the deadline and the last excluded lower rate 3 fails.

## 7. Correctness Reasoning

At a fixed speed, a pile takes exactly its integer ceiling number of hours. Since unused capacity cannot transfer across piles, summing those amounts is the minimum total for that speed. It never increases when speed grows. Initially the first feasible integer lies in the search interval because all rates are positive and the largest pile rate is feasible. An infeasible midpoint rules out all slower speeds. A feasible midpoint can become the upper bound without losing the smallest feasible speed. The interval shrinks until that speed is the only candidate.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| One small pile | `[1],1` | `1` | Minimal bounds already coincide. |
| Time equals pile count | `[30,11,23,4,20],5` | `30` | Must finish each pile within one hour. |
| Long accumulator | 10,000 piles of 10⁹, h=10⁹ | `10000` | Low speeds can require more hours than int holds. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Feasibility improves monotonically as a positive integer rate grows.

### 9.2 Problem-Solving Mental Model

Derive a fixed-rate time formula, then find the first true value by a boundary search.

### 9.3 Key Insight to Remember

Round up each pile separately before adding.

### 9.4 Common Mistakes and Pitfalls

Using floor division underestimates unfinished piles. Keeping high at midpoint minus one after success may discard the optimum.

### 9.5 Interviewer Expectations

Justify the search bounds, the ceiling formula, and the accumulator's type.

### 9.6 Pattern Transfer

Binary search on answer also applies to time limits where each independent job's required time decreases with an allocated rate.

### 9.7 Memory Hook

Find the first speed whose rounded-up hours fit.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**O(n log(M + 1)) worst case.** Find maximum pile M in O(n), and test O(log(M + 1)) candidate speeds, each visiting at most n piles.

### 10.2 Space Complexity

**O(1) auxiliary.** Track speed bounds and an accumulated hour count. **O(1) output.** Return one speed.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | O(n log(M + 1)) worst case | Find maximum pile M in O(n), and test O(log(M + 1)) candidate speeds, each visiting at most n piles. |
| Auxiliary Space | O(1) | Track speed bounds and an accumulated hour count. |
| Output Space | O(1) | Return one speed. |

## 11. Quick Revision Notes

- Pattern and state — monotone rate search.
- Invariant — the minimum feasible speed stays between low and high.
- Boundary — maximum pile is always feasible.
- Pitfall — round each pile up using integer arithmetic.
- Time O(n log(M + 1)) worst case. Auxiliary space O(1).
- Find the first speed whose rounded-up hours fit.

## 12. References

- [LeetCode 875 — Koko Eating Bananas](https://leetcode.com/problems/koko-eating-bananas/description/)
