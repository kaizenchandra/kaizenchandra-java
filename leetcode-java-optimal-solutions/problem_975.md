# LeetCode 975 — Odd Even Jump

## 1. Problem Statement

Jumps always move to a larger index. On odd-numbered jumps choose the smallest target value at least the current value. On even-numbered jumps choose the largest target value at most the current value. In both cases, choose the smallest target index among equal candidates. A start is good when following these rules, beginning on an odd jump, reaches the last index. The last index is good without jumping. Return the number of good starts and leave arr unchanged.

### Problem Information

| Attribute | Details |
| --- | --- |
| LeetCode Number | 975 |
| Difficulty | Hard |
| Primary Pattern | Dynamic Programming |
| Supporting Patterns | Stable counting sort, monotonic stack |
| Data Structures | Ordered indices, jump arrays, parity states |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/odd-even-jump/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| [5,1,3,4,2] | 3 | Starts at indices 1, 2, and 4 reach the end. |
| [10,13,12,14,15] | 2 | Only the last two starts qualify. |

### Constraints

- 1 ≤ arr.length ≤ 20,000 and 0 ≤ arr[i] < 100,000.
- The bounded value domain allows stable counting sort instead of comparison sorting.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

To find a legal jump, prioritize candidate values first, then index. Sorting all indices by that priority lets a stack find the first later index in that order for each source. With targets fixed, reachability alternates between two parity states.

### 2.2 Pattern Recognition

Each choice is based on the next value by rank with an index tie rule. First solve the deterministic next-target computation, then solve the acyclic reachability problem.

### 2.3 Optimal Strategy

Build one order by ascending value and another by descending value, preserving ascending indices on equal values in both. For each order, scan indices and pop smaller indices from a stack, assigning their target to the current index. Then compute oddGood and evenGood from right to left using the opposite parity state at each available target.

### 2.4 Why This Approach?

Stable counting placements implement the exact value-and-index priority. The next-larger-index stack avoids searching the suffix separately for each start.

## 3. Interview Explanation

I would separate choosing each jump from deciding whether a start ultimately reaches the end. For the odd jump, I arrange indices in order of increasing value, with increasing indices on ties. An index's target is the first later index in that ordered list whose original position is larger. I find all those targets with a monotonic stack that pops smaller original indices when a larger one appears. I use descending values and the same ascending index tie rule for even jumps. The bounded values make both orders possible with counting sort. Once I have the targets, I work backward. An odd jump succeeds exactly when its target succeeds starting with an even jump, and vice versa. The last index succeeds for both states.

## 4. Step-by-Step Algorithm

1. Count values and compute their bucket offsets in ascending order.
2. Visit indices in increasing order and place each into both ascending-value and descending-value orders using its offset within its value bucket.
3. In each order, pop pending indices smaller than the current index and assign the current index to their next-target entries.
4. Mark the last index good for both parities and scan backward, consulting the opposite-parity state at each target.
5. Count and return indices whose odd state is true.

## 5. Optimal Java Solution

```java
import java.util.Arrays;

class Solution {
    public int oddEvenJumps(int[] arr) {
        final int values = 100_000;
        int n = arr.length;
        int[] prefix = new int[values + 1];
        for (int value : arr) {
            prefix[value + 1]++;
        }
        for (int i = 1; i < prefix.length; i++) {
            prefix[i] += prefix[i - 1];
        }

        int[] rising = new int[n];
        int[] falling = new int[n];
        int[] placed = new int[values];
        for (int i = 0; i < n; i++) {
            int value = arr[i];
            int offset = placed[value]++;
            rising[prefix[value] + offset] = i;
            falling[n - prefix[value + 1] + offset] = i;
        }
        int[] oddNext = targets(rising);
        int[] evenNext = targets(falling);
        boolean[] odd = new boolean[n];
        boolean[] even = new boolean[n];
        odd[n - 1] = even[n - 1] = true;
        int good = 1;
        for (int i = n - 2; i >= 0; i--) {
            odd[i] = oddNext[i] >= 0 && even[oddNext[i]];
            even[i] = evenNext[i] >= 0 && odd[evenNext[i]];
            if (odd[i]) {
                good++;
            }
        }
        return good;
    }

    private int[] targets(int[] order) {
        int[] next = new int[order.length];
        Arrays.fill(next, -1);
        int[] stack = new int[order.length];
        int size = 0;
        for (int index : order) {
            while (size > 0 && stack[size - 1] < index) {
                next[stack[--size]] = index;
            }
            stack[size++] = index;
        }
        return next;
    }
}
```

### Code Explanation

The descending order starts a value block at n−prefix[value+1]. Both orders write equal labels in increasing original index order. A target of −1 means no valid jump.

## 6. Detailed Dry Run

### 6.1 Input

arr = [5,1,3,4,2].

### 6.2 Initial State

Ascending order is [1,4,2,3,0]. Descending order is [0,3,2,4,1]. Both states at index 4 are true.

### 6.3 Execution Trace

| Index | Odd target | Even target | Odd good | Even good |
| --- | --- | --- | --- | --- |
| 4 | — | — | true | true |
| 3 | — | 4 | false | true |
| 2 | 3 | 4 | true | true |
| 1 | 4 | — | true | false |
| 0 | — | 3 | false | false |

### 6.4 Final State and Output

Return 3 for indices 1, 2, and 4.

## 7. Correctness Reasoning

In ascending order, all eligible odd targets appear after their source because greater values come later and equal values use ascending indices. The first encountered target with larger original index has the minimum legal value and minimum index at that value. A decreasing index stack pops each source on its first subsequent larger index, so it assigns just that target. Descending value order gives the corresponding even rule. Because each target has larger original index, both of its parity states are ready in the backward DP. Each state is true exactly when the prescribed target exists and its opposite-parity state is true, with the last index true for both. Induction establishes the result.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Singleton | [0] | 1 | Zero jumps suffice. |
| All ties | [2,2,2] | 3 | Both jump types use the next equal index. |
| Strictly decreasing | [3,2,1] | 1 | There is no initial odd jump from earlier starts. |
| Alternating targets | [5,1,3,4,2] | 3 | A start can reach the end after an even jump. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Look for value ranking, a positional tie rule, and transitions that always advance the index.

### 9.2 Problem-Solving Mental Model

Precompute exact legal jumps in the same order the statement ranks targets, then evaluate the two possible phases of the walk.

### 9.3 Key Insight to Remember

The stack looks for a larger original index in a value-priority ordering.

### 9.4 Common Mistakes and Pitfalls

Preserve ascending index ties for both sorts. Swap parity after each jump and mark the last index for both states.

### 9.5 Interviewer Expectations

Explain how stable placement and stack pop jointly implement both target comparisons.

### 9.6 Pattern Transfer

Stable priority ordering followed by a next-greater-index stack can precompute other ordered jump rules with deterministic ties.

### 9.7 Memory Hook

Sort target priority, find the next index, and flip parity.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**Θ(n+U).** Each of n entries participates in two order constructions, two stack scans, and one DP pass. Count-prefix preparation takes O(U) for U=100,000 possible values.

### 10.2 Space Complexity

**O(n+U) auxiliary.** Store the two index orders, jump and state arrays, and bounded-domain counting arrays. **O(1) output.** Return the number of good starting indices.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
| --- | --- | --- |
| Time Complexity | Θ(n+U) | Each of n entries participates in two order constructions, two stack scans, and one DP pass. Count-prefix preparation takes O(U) for U=100,000 possible values. |
| Auxiliary Space | O(n+U) | Store the two index orders, jump and state arrays, and bounded-domain counting arrays. |
| Output Space | O(1) | Return the number of good starting indices. |

## 11. Quick Revision Notes

- Pattern: target preprocessing plus parity DP.
- Equal values stay in ascending index order in both sorts.
- A legal jump reads the target's opposite-parity state.
- Θ(n+U) time, O(n+U) auxiliary space.
- Sort target priority, find the next index, and flip parity.

## 12. References

- [LeetCode 975 — Odd Even Jump](https://leetcode.com/problems/odd-even-jump/description/)
