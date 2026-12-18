# LeetCode 77 — Combinations

## 1. Problem Statement

Return every selection of k different integers from 1 through n. Order among combinations is arbitrary, and an ordering of one selection does not create a second answer.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 77 |
| Difficulty | Medium |
| Primary Pattern | Backtracking |
| Supporting Patterns | Output-sensitive enumeration, pruning |
| Data Structures | Current selection list |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/combinations/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `n=4,k=2` | `[[1,2],[1,3],[1,4],[2,3],[2,4],[3,4]]` | Each pair appears once. |
| `n=3,k=3` | `[[1,2,3]]` | All numbers must be selected. |

### Constraints

- `1 ≤ k ≤ n ≤ 20`.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

Every selection has one increasing ordering. Choose its next number while leaving enough larger numbers to fill the remaining places.

### 2.2 Pattern Recognition

Combination order does not matter and the domain is ordered. A monotone next-choice bound prevents permutation duplicates.

### 2.3 Optimal Strategy

At each depth carry a minimum available number and a remaining count. Try values at most n−remaining+1, recurse with a strictly larger minimum, then undo the choice.

### 2.4 Why This Approach?

The upper bound excludes every prefix that cannot be completed. The remaining work is proportional to the requested output size.

## 3. Interview Explanation

I would generate each selection in increasing order so that different orders of the same numbers never produce duplicate results. At a recursion level I know the smallest number I can use and how many slots still need filling. I try each possible next value, append it, and recurse using the following number as the new lower bound. I can stop the loop at n minus the number still needed plus one, because choosing anything larger would leave too few numbers. When no slots remain, I copy the path to the answer and backtrack. Every path we explore can reach a valid combination, and every combination has exactly one increasing path. Writing all answers dominates the runtime, and the live path uses O(k) space.

## 4. Step-by-Step Algorithm

1. Start with minimum 1, remaining k, and an empty selection.
2. Copy the selection when remaining reaches zero and return from that branch.
3. Otherwise try each value from minimum through n−remaining+1.
4. Append the value, recurse with value+1 and one fewer required item, and remove it on return.

## 5. Optimal Java Solution

```java
import java.util.ArrayList;
import java.util.List;

class Solution {
    public List<List<Integer>> combine(int n, int k) {
        List<List<Integer>> result = new ArrayList<>();
        choose(n, 1, k, new ArrayList<>(k), result);
        return result;
    }

    private void choose(int n, int minimum, int remaining,
                        List<Integer> path, List<List<Integer>> result) {
        if (remaining == 0) {
            result.add(new ArrayList<>(path));
            return;
        }
        for (int value = minimum; value <= n - remaining + 1; value++) {
            path.add(value);
            choose(n, value + 1, remaining - 1, path, result);
            path.remove(path.size() - 1);
        }
    }
}
```

### Code Explanation

The helper saves the same mutable path across calls. Copy at each leaf so backtracking cannot rewrite an emitted combination.

## 6. Detailed Dry Run

### 6.1 Input

`n=4,k=2`.

### 6.2 Initial State

The root can choose 1,2,3 because two slots remain.

```mermaid
flowchart TD
    A["Select two numbers"] --> B["Start with 1: append 2, 3, or 4"]
    A --> C["Start with 2: append 3 or 4"]
    A --> D["Start with 3: append 4"]
```

### 6.3 Execution Trace

| First value | Allowed second values | Emitted combinations |
| --- | --- | --- |
| 1 | 2,3,4 | [1,2], [1,3], [1,4] |
| 2 | 3,4 | [2,3], [2,4] |
| 3 | 4 | [3,4] |

### 6.4 Final State and Output

Return the six combinations in the table.

## 7. Correctness Reasoning

The bounds ensure each path is increasing and leaves enough unused values. Every emitted path has k values in range. In any valid increasing combination, its next value is at least the permitted minimum and leaves room for all its later entries, so it passes the upper bound. The search follows that unique path and emits it exactly once.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| One value | `1,1` | `[[1]]` | Base case after a single choice. |
| Whole range | `3,3` | `[[1,2,3]]` | Exactly one branch per depth. |
| Choose one | `3,1` | `[[1],[2],[3]]` | Every value is an answer. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Selections without order can use their increasing sequence as a canonical representation.

### 9.2 Problem-Solving Mental Model

Decide what values remain legal, then enforce that enough larger values are available for completion.

### 9.3 Key Insight to Remember

The largest legal next choice leaves exactly the required number of later positions.

### 9.4 Common Mistakes and Pitfalls

Advance the next minimum to value+1 and copy the path at the leaf.

### 9.5 Interviewer Expectations

Prove uniqueness and charge work to the number and size of returned lists.

### 9.6 Pattern Transfer

Combination Sum II (40) also enumerates canonical selections, with duplicates and a sum target.

### 9.7 Memory Hook

Choose increasing values and leave room for the remaining picks.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**O(1+kP).** P is binomial(n,k). Every explored prefix reaches a valid leaf, so at most kP+1 states are visited and copying the answers takes Θ(kP).

### 10.2 Space Complexity

**O(k) auxiliary.** The live selection and recursion stack have depth at most k. **O(kP) output.** Store P lists with k numbers each.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | O(1+kP) | P is binomial(n,k). Every explored prefix reaches a valid leaf, so at most kP+1 states are visited and copying the answers takes Θ(kP). |
| Auxiliary Space | O(k) | The live selection and recursion stack have depth at most k. |
| Output Space | O(kP) | Store P lists with k numbers each. |

## 11. Quick Revision Notes

- Pattern is pruned backtracking. A remaining count includes the next value about to be chosen.
- Time O(1+kP). Auxiliary space O(k).
- Choose increasing values and leave room for the remaining picks.

## 12. References

- [LeetCode 77 — Combinations](https://leetcode.com/problems/combinations/description/)
