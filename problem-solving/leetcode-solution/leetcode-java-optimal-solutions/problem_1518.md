# LeetCode 1518 — Water Bottles

## 1. Problem Statement

You start with numBottles full bottles. Drinking a bottle leaves one empty. You can trade exactly numExchange empties for one new full bottle, which can also be drunk. Return the maximum number of bottles you can drink.

### Problem Information

| Attribute | Details |
| --- | --- |
| LeetCode Number | 1518 |
| Difficulty | Easy |
| Primary Pattern | Mathematics and Number Theory |
| Supporting Patterns | Net resource accounting |
| Data Structures | Integer parameters |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/water-bottles/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| numBottles = 9, numExchange = 3 | 13 | Drink nine initially, then four from exchanges. |
| numBottles = 15, numExchange = 4 | 19 | Four exchanges consume three empties each after drinking. |

### Constraints

- 1 ≤ numBottles ≤ 100 and 2 ≤ numExchange ≤ 100.
- The exchange rate greater than one guarantees every exchange reduces the empty inventory after drinking.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

After drinking the initial bottles, each exchange and drink costs numExchange−1 empties net. A legal exchange must leave at least one empty afterward.

### 2.2 Pattern Recognition

A repeated operation has a constant net resource cost but needs its gross cost available to start. This yields a quotient with one unit reserved.

### 2.3 Optimal Strategy

Drink all initial bottles. Compute the number of additional drinks as floor((numBottles−1)/(numExchange−1)), and add this to the initial total.

### 2.4 Why This Approach?

The formula counts every feasible exchange without enumerating them and respects the upfront exchange requirement through the one-empty reserve.

## 3. Interview Explanation

I would drink the initial bottles first, which gives me the same number of empties and never limits an exchange. Each time I trade empties for a new bottle and immediately drink it, I spend the exchange rate and get one empty back. So the net cost per extra drink is the exchange rate minus one. I need to be careful that an exchange requires the full rate at the start. Equivalently, after the extra drink I must still have at least one empty. That leaves the initial number of bottles minus one available for net spending. Dividing that amount by the net cost gives the maximum number of extra drinks, which I add to the initial count. This takes constant time.

## 4. Step-by-Step Algorithm

1. Compute the net empty-bottle cost per extra drink as numExchange−1.
2. Reserve one empty by computing numBottles−1.
3. Divide the usable empties by the net cost with integer division.
4. Add the quotient to the initial full-bottle count and return it.

## 5. Optimal Java Solution

```java
class Solution {
    public int numWaterBottles(int numBottles, int numExchange) {
        return numBottles + (numBottles - 1) / (numExchange - 1);
    }
}
```

### Code Explanation

Both operands of the division are nonnegative and its denominator is positive. Integer division gives the maximum whole number of exchanges that meet the reserve condition.

## 6. Detailed Dry Run

### 6.1 Input

numBottles = 9, numExchange = 3.

### 6.2 Initial State

Drink the nine full bottles, so there are nine empties.

### 6.3 Execution Trace

| Calculation | Value | Meaning |
| --- | --- | --- |
| Net cost | 3−1=2 | Each trade followed by drinking consumes two empties |
| Spendable empties | 9−1=8 | One empty must remain after the final trade |
| Extra drinks | 8/2=4 | Four sequential exchanges are affordable |
| Total | 9+4=13 | Include the original drinks |

### 6.4 Final State and Output

Return 13. The four exchanges leave one empty bottle.

## 7. Correctness Reasoning

Any exchanged full bottle can be drunk immediately to make its empty available. After t exchanges and drinks the empty inventory is B−t(E−1). For any t≥1, exchange t is legal exactly when the inventory before it is at least E, equivalently when the inventory immediately afterward is at least one. Since inventories decrease by the same positive net cost each time, the final reserve condition guarantees all previous exchanges were legal. Therefore floor((B−1)/(E−1)) is the greatest feasible count of extra drinks, including zero.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Minimum bottles | B=1, E=2 | 1 | No exchange. |
| Not enough empties | B=2, E=3 | 2 | One less than the exchange rate. |
| Exactly one trade | B=3, E=3 | 4 | One legal exchange returns one empty. |
| Maximal recycling | B=100, E=2 | 199 | Each additional drink spends one empty net. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Look for a repeated exchange that gives back part of what it consumes.

### 9.2 Problem-Solving Mental Model

Compute net resource change but express the gross eligibility condition before using division.

### 9.3 Key Insight to Remember

The last legal exchange leaves at least one empty after its bottle is drunk.

### 9.4 Common Mistakes and Pitfalls

Do not divide all initial empties by the net cost, because that can imply a final exchange starting below the gross requirement.

### 9.5 Interviewer Expectations

Explain why the reserve and denominator model legal exchanges exactly.

### 9.6 Pattern Transfer

Constant net-cost recycling processes can often be counted by solving for the largest feasible number of operations.

### 9.7 Memory Hook

Spend empties at rate E−1 and leave one.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**Θ(1).** Compute one subtraction in each quotient operand, one division, and one addition.

### 10.2 Space Complexity

**O(1) auxiliary.** No simulation state or temporary collections. **O(1) output.** Return the number of bottles drunk.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
| --- | --- | --- |
| Time Complexity | Θ(1) | Compute one subtraction in each quotient operand, one division, and one addition. |
| Auxiliary Space | O(1) | No simulation state or temporary collections. |
| Output Space | O(1) | Return the number of bottles drunk. |

## 11. Quick Revision Notes

- Pattern: closed-form resource accounting.
- Every traded bottle is drunk immediately in an optimal schedule.
- Extra drinks equal floor((B−1)/(E−1)).
- Θ(1) time, O(1) auxiliary space.
- Spend empties at rate E−1 and leave one.

## 12. References

- [LeetCode 1518 — Water Bottles](https://leetcode.com/problems/water-bottles/description/)
