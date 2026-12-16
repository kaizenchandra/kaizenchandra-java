# LeetCode 1944 — Number of Visible People in a Queue

## 1. Problem Statement

People in a queue have pairwise distinct heights. Person i can see someone at position j>i if every person strictly between them is shorter than both endpoints. Return an array giving the number visible to the right of each person, preserving original order. The heights array remains unchanged.

### Problem Information

| Attribute | Details |
| --- | --- |
| LeetCode Number | 1944 |
| Difficulty | Hard |
| Primary Pattern | Monotonic Stack |
| Supporting Patterns | Right-to-left suffix processing |
| Data Structures | Primitive stack and result arrays |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/number-of-visible-people-in-a-queue/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| [10,6,8,5,11,9] | [3,1,2,1,1,0] | Height 10 sees 6, 8, and 11, and 11 blocks height 9. |
| [5,4,3] | [1,1,0] | Every farther shorter person is hidden by the immediate neighbor. |

### Constraints

- 1 ≤ heights.length ≤ 100,000 and 1 ≤ heights[i] ≤ 100,000.
- All heights are distinct. This lets the stack use strict shorter comparisons with no equal-height case.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

When looking right, visible candidates must be record highs within that suffix. The observer sees each such record below their own height, plus the first higher record. After a new observer is inserted at the front of the suffix, their height makes previous shorter records disappear from the view of anyone farther left.

### 2.2 Pattern Recognition

The condition is about blockers between two endpoints, so weaker suffix candidates may be discarded permanently. Monotonicity of the records and nearest-first access suggest a stack.

### 2.3 Optimal Strategy

Sweep right to left. Pop all shorter records and count them as visible. Count one more if any record remains, because the top is a taller blocker. Push the current height as the nearest suffix record for the next iteration.

### 2.4 Why This Approach?

The stack keeps only suffix record highs, exactly the candidates that could be visible from a new position. Every popped height has found a closer taller blocker for all future positions.

## 3. Interview Explanation

I would work from right to left and keep the record highs of the suffix, with the nearest record on top. A person behind another taller person in that suffix cannot be seen by the current observer because the intervening height already exceeds that endpoint. So I only examine the records. I pop and count every record shorter than the current person. The first taller record is also visible, and it blocks every record beyond it, so I count it once and leave it on the stack. Finally I push the current height. This restores the record list for the next observer because the current person hides all the shorter popped records. Each height is pushed once and popped at most once, giving linear time and linear stack space.

## 4. Step-by-Step Algorithm

1. Allocate a result array and a primitive stack with capacity n.
2. Visit positions in descending order.
3. While the stack is nonempty and its top is shorter, pop it and increment the current count.
4. If the stack is still nonempty, increment the count once for the first taller person.
5. Push the current height and continue. Return the counts.

## 5. Optimal Java Solution

```java
class Solution {
    public int[] canSeePersonsCount(int[] heights) {
        int[] visible = new int[heights.length];
        int[] stack = new int[heights.length];
        int size = 0;
        for (int i = heights.length - 1; i >= 0; i--) {
            int height = heights[i];
            while (size > 0 && stack[size - 1] < height) {
                size--;
                visible[i]++;
            }
            if (size > 0) {
                visible[i]++;
            }
            stack[size++] = height;
        }
        return visible;
    }
}
```

### Code Explanation

Height alone is sufficient because the result is written at the current array index and stack elements are only compared or counted. The size variable identifies the live entries and the top at size−1.

## 6. Detailed Dry Run

### 6.1 Input

heights = [10,6,8,5,11,9].

### 6.2 Initial State

The stack is empty and results are zero. Stack displays are nearest first.

### 6.3 Execution Trace

| Index and height | Stack before | Shorter records popped | Taller record counted | Stack after | Answer |
| --- | --- | --- | --- | --- | --- |
| 5 and 9 | [] | None | None | [9] | 0 |
| 4 and 11 | [9] | 9 | None | [11] | 1 |
| 3 and 5 | [11] | None | 11 | [5,11] | 1 |
| 2 and 8 | [5,11] | 5 | 11 | [8,11] | 2 |
| 1 and 6 | [8,11] | None | 8 | [6,8,11] | 1 |
| 0 and 10 | [6,8,11] | 6,8 | 11 | [10,11] | 3 |

### 6.4 Final State and Output

The result is [3,1,2,1,1,0]. At index zero, 11 is visible as the first taller record and blocks everyone beyond it.

## 7. Correctness Reasoning

Maintain that the stack from top outward lists strict prefix maxima of the already processed suffix in their original order. The empty suffix satisfies this. Any non-record has a taller intervening person, so it is invisible. For a record shorter than the observer, every intervening height is shorter than that record, so it is visible. The first taller record also satisfies the rule because all earlier records are shorter than the observer. That record blocks every later candidate. Popping the shorter records and inserting the observer therefore counts exactly the visible people and leaves precisely the records of the extended suffix. Induction proves all counts.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Single person | [5] | [0] | Empty suffix. |
| Increasing | [1,2,3,4] | [1,1,1,0] | The nearest taller person always blocks. |
| Decreasing | [4,3,2,1] | [1,1,1,0] | The nearest shorter person hides farther shorter people. |
| Mixed heights | [10,6,8,5,11,9] | [3,1,2,1,1,0] | Counts several pops followed by one blocker. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Look for line-of-sight inequalities involving intervening elements and a one-sided output for every position.

### 9.2 Problem-Solving Mental Model

Ask which suffix heights have already been defeated by a closer, larger height. Keep only the record highs and stop counting at the first one above the observer.

### 9.3 Key Insight to Remember

Every visible person is a suffix record, and sight stops immediately after the first taller record.

### 9.4 Common Mistakes and Pitfalls

After popping shorter heights, count a surviving taller height only once and keep it on the stack. Use the original index for the answer.

### 9.5 Interviewer Expectations

Prove why the popped heights become irrelevant to future observers and why the first taller blocker still counts.

### 9.6 Pattern Transfer

One-sided visibility, next-greater-element queries, and span problems use similar stacks of undominated candidates. Adapt the comparison and counting rule to the exact endpoint condition.

### 9.7 Memory Hook

Pop the shorter records and count one taller blocker.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**Θ(n) amortized across stack operations.** Each of the n heights is pushed once and popped at most once. At most one surviving blocker is counted per iteration.

### 10.2 Space Complexity

**O(n) auxiliary.** The stack can retain a linear number of suffix records. **O(n) output.** Return one visibility count per person.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
| --- | --- | --- |
| Time Complexity | Θ(n) amortized across stack operations | Each of the n heights is pushed once and popped at most once. At most one surviving blocker is counted per iteration. |
| Auxiliary Space | O(n) | The stack can retain a linear number of suffix records. |
| Output Space | O(n) | Return one visibility count per person. |

## 11. Quick Revision Notes

- Pattern: monotonic suffix-record stack.
- Nearest record is at the top and records grow outward.
- Each popped record is visible now and blocked for all earlier observers.
- Θ(n) amortized across stack operations time, O(n) auxiliary space.
- Pop the shorter records and count one taller blocker.

## 12. References

- [LeetCode 1944 — Number of Visible People in a Queue](https://leetcode.com/problems/number-of-visible-people-in-a-queue/description/)
