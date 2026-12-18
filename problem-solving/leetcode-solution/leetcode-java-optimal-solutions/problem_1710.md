# LeetCode 1710 — Maximum Units on a Truck

## 1. Problem Statement

Each box type gives the number of available boxes and the units inside one box of that type. You can load any boxes up to a single truck's capacity measured in boxes. Return the largest total number of units of any permitted load. The input stays unchanged.

### Problem Information

| Attribute | Details |
| --- | --- |
| LeetCode Number | 1710 |
| Difficulty | Easy |
| Primary Pattern | Greedy Algorithms |
| Supporting Patterns | Frequency bucketing, exchange argument |
| Data Structures | Primitive unit-count buckets |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/maximum-units-on-a-truck/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| boxTypes = [[1,3],[2,2],[3,1]], truckSize = 4 | 8 | Load the three-unit box, two two-unit boxes, and one one-unit box. |
| boxTypes = [[2,10]], truckSize = 3 | 20 | Load both available boxes and leave an empty slot. |

### Constraints

- 1 ≤ boxTypes.length ≤ 1000. Each type consists of a box count and a unit count in [1,1000].
- 1 ≤ truckSize ≤ 1,000,000. The total is at most 1,000,000,000 and fits int.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

Every box costs exactly one slot. Replacing a loaded box with an unused box holding more units improves the load. Thus the highest-unit boxes should be used first.

### 2.2 Pattern Recognition

A uniform per-item cost and additive benefit signal greedy selection by benefit. The small integer benefit domain allows frequency buckets.

### 2.3 Optimal Strategy

Sum box counts by units per box. Scan buckets downward, taking as many as fit at each unit level. Accumulate units and stop when the truck fills or all boxes are considered.

### 2.4 Why This Approach?

Bucket order implements the greedy ranking without sorting or creating an entry per physical box.

## 3. Interview Explanation

I would compare boxes by units per box because each one takes one truck slot. If a load contains a lower-value box while a higher-value box is unused, replacing it increases the total. So I want the highest units per box first. Units per box is at most one thousand, which lets me aggregate the available box counts in an array indexed by unit value. I then walk the array downward and take the smaller of the available count and the remaining truck capacity for each value. I multiply that count by the unit value and add it to the result. If the truck has more room than there are boxes, all boxes fit. The work is linear in the number of types plus the bounded unit range.

## 4. Step-by-Step Algorithm

1. Allocate an array indexed by units per box.
2. For each type, add its available count to the corresponding unit bucket.
3. Process unit levels from 1000 down to 1 while capacity remains.
4. Take the smaller of the bucket count and open truck slots, add its total units, and reduce the remaining capacity.
5. Return the accumulated units.

## 5. Optimal Java Solution

```java
class Solution {
    public int maximumUnits(int[][] boxTypes, int truckSize) {
        int[] boxesByUnits = new int[1001];
        for (int[] type : boxTypes) {
            boxesByUnits[type[1]] += type[0];
        }
        int units = 0;
        for (int value = 1000; value > 0 && truckSize > 0; value--) {
            int loaded = Math.min(truckSize, boxesByUnits[value]);
            units += loaded * value;
            truckSize -= loaded;
        }
        return units;
    }
}
```

### Code Explanation

Each bucket can aggregate multiple types with equivalent per-slot value. The local truckSize parameter tracks remaining slots and has no effect on the caller.

## 6. Detailed Dry Run

### 6.1 Input

boxTypes = [[1,3],[2,2],[3,1]], truckSize = 4.

### 6.2 Initial State

Buckets at 3, 2, and 1 hold 1, 2, and 3 boxes. Capacity is 4 and total units are zero.

### 6.3 Execution Trace

| Units per box | Available | Boxes loaded | Capacity left | Total units |
| --- | --- | --- | --- | --- |
| 1000 through 4 | 0 | 0 | 4 | 0 |
| 3 | 1 | 1 | 3 | 3 |
| 2 | 2 | 2 | 1 | 7 |
| 1 | 3 | 1 | 0 | 8 |

### 6.4 Final State and Output

Return 8. The four highest-value boxes fit the four slots.

## 7. Correctness Reasoning

Take any maximum load with an available slot. If any box is unused, adding it improves the total because units are positive. Thus optimal loads use as many boxes as allowed by capacity and supply. If a chosen box has fewer units than an unused box, swapping them preserves capacity and strictly improves the total, contradicting optimality. The descending bucket scan fills the allowed number of slots with the largest available values and therefore reaches the optimum.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Minimum | [[1,1]], capacity 1 | 1 | A single usable box. |
| Equal values | [[2,4],[3,4]], capacity 4 | 16 | Both types share one bucket. |
| Extra capacity | [[2,10]], capacity 3 | 20 | Supply is exhausted first. |
| Maximum total | 1000 types of [1000,1000], capacity 1000000 | 1000000000 | Type count and result bounds. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Look for a common resource cost per item with independent additive benefits.

### 9.2 Problem-Solving Mental Model

Try swapping a chosen low-value item for a better unused one. If every swap is feasible, order items by benefit.

### 9.3 Key Insight to Remember

One slot costs the same for a box of any type.

### 9.4 Common Mistakes and Pitfalls

Rank by units per box, avoid loading more boxes than fit, and aggregate rather than overwrite equal-value buckets.

### 9.5 Interviewer Expectations

Explain the exchange rule and use the bounded unit domain to avoid sorting.

### 9.6 Pattern Transfer

The same priority rule works for loading equal-size items with different values. Unequal slot costs change the optimization.

### 9.7 Memory Hook

Spend each slot on the richest remaining box.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**Θ(n+U).** Aggregate n box types and scan at most U=1000 possible unit values.

### 10.2 Space Complexity

**O(U) auxiliary.** The bucket array stores available box counts per unit value. **O(1) output.** Return the maximum total units.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
| --- | --- | --- |
| Time Complexity | Θ(n+U) | Aggregate n box types and scan at most U=1000 possible unit values. |
| Auxiliary Space | O(U) | The bucket array stores available box counts per unit value. |
| Output Space | O(1) | Return the maximum total units. |

## 11. Quick Revision Notes

- Pattern: greedy by benefit using integer buckets.
- Available counts aggregate over equal unit values.
- Take at most the remaining slots per bucket.
- Θ(n+U) time, O(U) auxiliary space.
- Spend each slot on the richest remaining box.

## 12. References

- [LeetCode 1710 — Maximum Units on a Truck](https://leetcode.com/problems/maximum-units-on-a-truck/description/)
