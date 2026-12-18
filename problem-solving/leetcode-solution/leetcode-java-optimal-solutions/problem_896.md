# LeetCode 896 — Monotonic Array

## 1. Problem Statement

Return true if nums is nondecreasing throughout or nonincreasing throughout. Equal neighbors are allowed in both directions. Leave the array unchanged.

### Problem Information

| Attribute | Details |
| --- | --- |
| LeetCode Number | 896 |
| Difficulty | Easy |
| Primary Pattern | Arrays and Strings |
| Supporting Patterns | Adjacent comparison, direction flags |
| Data Structures | Two boolean flags |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/monotonic-array/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| [6,5,4,4] | true | All unequal neighboring pairs decrease. |
| [1,3,2] | false | A rise and a fall occur. |

### Constraints

- 1 ≤ nums.length ≤ 100,000 and −100,000 ≤ nums[i] ≤ 100,000.
- Only the comparison of adjacent values is needed.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

Monotonicity requires all strict changes to agree in direction. Equality imposes no direction.

### 2.2 Pattern Recognition

The condition quantifies over all pairs in array order, and transitivity allows it to be verified through neighboring comparisons.

### 2.3 Optimal Strategy

Scan from the second element, remembering whether a strict rise and a strict fall have appeared. Return false as soon as both flags are true and true otherwise.

### 2.4 Why This Approach?

Adjacent comparisons certify global order with a single scan. Tracking strict changes handles runs of equal values without special cases.

## 3. Interview Explanation

I would reduce the all-pairs ordering requirement to adjacent comparisons. If every adjacent pair is nondecreasing, transitivity makes the whole array nondecreasing. The same idea holds in the opposite direction. I scan the array once and record whether I have seen a strict increase and whether I have seen a strict decrease. Equal neighbors leave both flags alone. The moment both flags are true, neither monotonic direction remains possible, so I return false. If I reach the end with at most one direction, every adjacent pair supports that direction and the array is monotonic. An array with one entry or all equal entries passes automatically. The scan takes linear time and needs only two booleans.

## 4. Step-by-Step Algorithm

1. Initialize both direction flags to false.
2. Compare each element with its predecessor.
3. Set the rise flag on a strict increase or the fall flag on a strict decrease.
4. Return false when both flags are true, or true after the scan completes.

## 5. Optimal Java Solution

```java
class Solution {
    public boolean isMonotonic(int[] nums) {
        boolean rises = false;
        boolean falls = false;
        for (int i = 1; i < nums.length; i++) {
            rises |= nums[i] > nums[i - 1];
            falls |= nums[i] < nums[i - 1];
            if (rises && falls) {
                return false;
            }
        }
        return true;
    }
}
```

### Code Explanation

Using comparisons instead of subtraction keeps the ordering test independent of arithmetic range. The loop never compares an element with a nonexistent predecessor.

## 6. Detailed Dry Run

### 6.1 Input

nums = [2,2,5,5,1].

### 6.2 Initial State

No increase or decrease has been seen.

### 6.3 Execution Trace

| Pair | Relation | Rise seen | Fall seen | Decision |
| --- | --- | --- | --- | --- |
| 2,2 | Equal | false | false | Continue |
| 2,5 | Increase | true | false | Continue |
| 5,5 | Equal | true | false | Continue |
| 5,1 | Decrease | true | true | Return false |

### 6.4 Final State and Output

Return false because both strict directions occur.

## 7. Correctness Reasoning

A nondecreasing sequence has no adjacent fall, and a nonincreasing sequence has no adjacent rise. If both directions occur, both alternatives fail. If at most one occurs, every adjacent pair obeys one of those two nonstrict relations, and their transitivity implies that relation across every ordered pair of indices. Thus the test is necessary and sufficient.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Single element | [1] | true | No comparison needed. |
| Flat | [-2,-2,-2] | true | Equality is never a contradiction. |
| Nonincreasing | [6,5,4,4] | true | Only falls occur. |
| Late reversal | [2,2,5,5,1] | false | Plateaus do not erase an earlier rise. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Look for one consistent direction with equality allowed.

### 9.2 Problem-Solving Mental Model

Replace global comparisons by neighbor relations and identify the first evidence that defeats each direction.

### 9.3 Key Insight to Remember

One strict rise and one strict fall are enough to disprove monotonicity.

### 9.4 Common Mistakes and Pitfalls

Do not infer direction from equal first elements or treat equality as a violation.

### 9.5 Interviewer Expectations

Explain transitivity and the early exit.

### 9.6 Pattern Transfer

Adjacent local checks also validate other sequence predicates when their underlying relation is transitive.

### 9.7 Memory Hook

A rise and a fall cannot both survive.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**O(n) worst case.** Compare successive elements at most once and stop on conflicting directions.

### 10.2 Space Complexity

**O(1) auxiliary.** Retain only direction flags and an index. **O(1) output.** Return a boolean.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
| --- | --- | --- |
| Time Complexity | O(n) worst case | Compare successive elements at most once and stop on conflicting directions. |
| Auxiliary Space | O(1) | Retain only direction flags and an index. |
| Output Space | O(1) | Return a boolean. |

## 11. Quick Revision Notes

- Pattern: adjacent order checks.
- Equal pairs are neutral.
- Reject when both strict directions have appeared.
- O(n) worst case time, O(1) auxiliary space.
- A rise and a fall cannot both survive.

## 12. References

- [LeetCode 896 — Monotonic Array](https://leetcode.com/problems/monotonic-array/description/)
