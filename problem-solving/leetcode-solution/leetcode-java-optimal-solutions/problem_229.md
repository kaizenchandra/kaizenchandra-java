# LeetCode 229 — Majority Element II

## 1. Problem Statement

Return all values occurring strictly more than floor(n/3) times in an integer array of length n. The answer may be in any order. Keep the input unchanged.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 229 |
| Difficulty | Medium |
| Primary Pattern | Greedy Algorithms |
| Supporting Patterns | Boyer-Moore majority vote, cancellation |
| Data Structures | Two candidates and counters |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/majority-element-ii/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `[3,2,3]` | `[3]` | 3 appears twice, exceeding one. |
| `[1,2]` | `[1,2]` | Both counts exceed floor(2/3)=0. |

### Constraints

- `1 ≤ nums.length ≤ 50,000`. Values range from −10⁹ through 10⁹.
- The follow-up requests linear time and constant auxiliary space.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

There can be at most two qualifying values. Removing triples of distinct values cannot erase one that originally occurred more than n/3 times.

### 2.2 Pattern Recognition

A frequency threshold of n/3 points to the two-candidate extension of majority-vote cancellation.

### 2.3 Optimal Strategy

Maintain up to two active candidates with residual counts. Match active labels first, claim any empty slot next, or cancel a triple by decrementing both counts. Then measure the real frequencies of both final candidates.

### 2.4 Why This Approach?

At most two candidates survive and the second pass filters out residual labels that never met the true threshold.

## 3. Interview Explanation

I would use a two-candidate version of majority voting. More than two values cannot each occur more than a third of the time. I scan the array and keep two candidate labels with residual counts. A matching active label increments its count. A different label fills an empty slot if there is one. Otherwise I have three distinct values, so I cancel one copy of each by decrementing both counts and dropping the current value. No true majority can disappear through those triples because each canceled triple contains at most one copy of it. The remaining labels are only candidates, so I count them again and return whichever strictly exceed n divided by three. Both scans are linear and the candidate state is constant.

## 4. Step-by-Step Algorithm

1. Initialize both candidate counts to zero.
2. For each value increment its matching active count, or fill a zero-count slot if available.
3. If both slots are active and neither matches, decrement both counts.
4. Count the two final labels from scratch, using an exclusive second match to avoid duplicate output.
5. Return labels that strictly exceed n/3.

## 5. Optimal Java Solution

```java
import java.util.ArrayList;
import java.util.List;

class Solution {
    public List<Integer> majorityElement(int[] nums) {
        int first = 0, second = 0;
        int firstCount = 0, secondCount = 0;
        for (int value : nums) {
            if (firstCount > 0 && value == first) {
                firstCount++;
            } else if (secondCount > 0 && value == second) {
                secondCount++;
            } else if (firstCount == 0) {
                first = value;
                firstCount = 1;
            } else if (secondCount == 0) {
                second = value;
                secondCount = 1;
            } else {
                firstCount--;
                secondCount--;
            }
        }

        firstCount = 0;
        secondCount = 0;
        for (int value : nums) {
            if (value == first) {
                firstCount++;
            } else if (value == second) {
                secondCount++;
            }
        }
        List<Integer> result = new ArrayList<>(2);
        if (firstCount > nums.length / 3) {
            result.add(first);
        }
        if (secondCount > nums.length / 3) {
            result.add(second);
        }
        return result;
    }
}
```

### Code Explanation

Matching a currently active label must take priority over filling the empty slot. The verification pass deliberately does not trust residual counts.

## 6. Detailed Dry Run

### 6.1 Input

`nums=[1,2,3,1,2,1,2]`.

### 6.2 Initial State

Both candidate slots have zero residual count.

### 6.3 Execution Trace

| Read | Active first | Active second | Action |
| --- | --- | --- | --- |
| 1 | 1:1 | Empty | Fill first |
| 2 | 1:1 | 2:1 | Fill second |
| 3 | Empty | Empty | Cancel one of each |
| 1 | 1:1 | Empty | Fill first |
| 2 | 1:1 | 2:1 | Fill second |
| 1 | 1:2 | 2:1 | Increment first |
| 2 | 1:2 | 2:2 | Increment second |
| Verify | 1 occurs 3 | 2 occurs 3 | Both exceed floor(7/3)=2 |

### 6.4 Final State and Output

Return `[1,2]`.

## 7. Correctness Reasoning

A cancel operation removes one occurrence each of three distinct labels. After c cancellations, any label lost at most c copies while 3c total items were removed. A label originally above n/3 cannot have lost all its copies, because its count was greater than the maximum possible c. The active residues represent the uncanceled items and have at most two labels, so both true majorities survive as candidates. Verification accepts precisely those with actual count beyond the threshold.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Singleton | `[8]` | `[8]` | Threshold zero. |
| No majority | `[1,2,3,4]` | `[]` | Residual candidate fails verification. |
| Exactly threshold | `[1,1,2,2,3,3]` | `[]` | Must strictly exceed 2. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Above a fraction of total size implies a bounded number of qualifying classes.

### 9.2 Problem-Solving Mental Model

Cancel groups with one item from each distinct candidate and one challenger, then verify survivors.

### 9.3 Key Insight to Remember

Triplet cancellation retains all genuine n/3 majorities, but can leave false positives.

### 9.4 Common Mistakes and Pitfalls

Verify both candidates, match before assigning an empty slot, and use a strict cutoff.

### 9.5 Interviewer Expectations

Prove why a qualifying value cannot be canceled completely.

### 9.6 Pattern Transfer

Majority Element (169) is the n/2 special case with one active candidate.

### 9.7 Memory Hook

Cancel three distinct values, then verify the two survivors.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**O(n).** One candidate scan and one verification scan of n items.

### 10.2 Space Complexity

**O(1) auxiliary.** At most two candidates and their counters. **O(1) output.** Return at most two actual majorities.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | O(n) | One candidate scan and one verification scan of n items. |
| Auxiliary Space | O(1) | At most two candidates and their counters. |
| Output Space | O(1) | Return at most two actual majorities. |

## 11. Quick Revision Notes

- Pattern is generalized majority vote.
- Residual counters identify candidates rather than true counts.
- Time O(n). Auxiliary space O(1).
- Cancel three distinct values, then verify the two survivors.

## 12. References

- [LeetCode 229 — Majority Element II](https://leetcode.com/problems/majority-element-ii/description/)
