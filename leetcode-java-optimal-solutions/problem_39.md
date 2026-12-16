# LeetCode 39 — Combination Sum

## 1. Problem Statement

Return all different combinations of distinct candidate values whose selected occurrences sum to target. A candidate may be selected any number of times. Combinations differ by multiplicity, so different permutations of the same values are one result. Any outer order is allowed. This implementation sorts the input array.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 39 |
| Difficulty | Medium |
| Primary Pattern | Backtracking |
| Supporting Patterns | Ordered enumeration; positive-sum pruning |
| Data Structures | Sorted candidates, recursive path, and result lists |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/combination-sum/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `[2,3,6,7], target=7` | `[[2,2,3],[7]]` | 2 may be used twice. |
| `[2], target=1` | `[]` | The smallest available value exceeds the target. |

### Constraints

- There are 1 through 30 distinct candidates, all between 2 and 40.
- `1 <= target <= 40`, and the case generator returns fewer than 150 combinations.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

Every multiset has exactly one sorted ordering. Enumerating choices in nondecreasing index order avoids duplicates while keeping a chosen value eligible for reuse.

### 2.2 Pattern Recognition

“All combinations,” reuse, and bounded target suggest backtracking with decreasing remaining amount and canonical branching order.

### 2.3 Optimal Strategy

Sort the candidates and recursively choose only from the current start onward. When a value fits, append it and recurse with the same candidate index available. Stop the choice loop as soon as a value exceeds the remaining sum.

### 2.4 Why This Approach?

The search prunes immediately on an impossible suffix of larger candidates and never constructs several permutations of one combination.

## 3. Interview Explanation

I’ll generate each combination in nondecreasing order. First I sort the candidates. In the search state I keep the remaining sum and the first candidate index I’m allowed to use. If I take a candidate, I append it and subtract it from the remainder. I recurse starting at the same index because reuse is allowed, and then remove it from the path before trying the next candidate. If a candidate is already larger than what’s left, every later one is also too big, so I break. If the remainder is zero I copy the current path as a result. Enforcing this order means each multiset has exactly one search path, and positive candidates ensure the recursion terminates.

## 4. Step-by-Step Algorithm

1. Sort the candidates and create an empty result list and path.
2. Start search with the full target and start index zero.
3. On remainder zero, append a copy of the path.
4. Otherwise scan candidates at or after start. Break once a value exceeds the remainder.
5. Append each feasible value, recurse with that index still available, and remove it on return.

## 5. Optimal Java Solution

```java
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

class Solution {
    public List<List<Integer>> combinationSum(int[] candidates, int target) {
        Arrays.sort(candidates);
        List<List<Integer>> result = new ArrayList<>();
        search(candidates, 0, target, new ArrayList<>(), result);
        return result;
    }

    private void search(int[] candidates, int start, int remaining, List<Integer> path,
                        List<List<Integer>> result) {
        if (remaining == 0) {
            result.add(new ArrayList<>(path));
            return;
        }

        for (int i = start; i < candidates.length; i++) {
            int value = candidates[i];
            if (value > remaining) {
                break;
            }
            path.add(value);
            search(candidates, i, remaining - value, path, result);
            path.remove(path.size() - 1);
        }
    }
}
```

### Code Explanation

Passing i rather than i+1 allows repetitions. A result is a copy of the mutable path, so later backtracking cannot change it.

## 6. Detailed Dry Run

### 6.1 Input

`candidates=[2,3,6,7], target=7`.

### 6.2 Initial State

Empty path, start 0, remaining 7.

```mermaid
flowchart TD
    R["Remaining 7"] --> A["Choose 2, remainder 5"]
    R --> B["Choose 7, remainder 0"]
    A --> C["Choose 2, remainder 3"]
    C --> D["Choose 3, remainder 0"]
```

### 6.3 Execution Trace

| First choice | Explored search branches | Result |
| --- | --- | --- |
| 2 | Continue with 2, then 2 or 3. The branch [2,2,3] reaches zero; [2,2,2] has remainder 1. [2,3] has remainder 2 but cannot go back to 2. | [2,2,3] |
| 3 | [3,3] leaves 1 and larger choices do not fit. | None |
| 6 | Remainder 1, no permitted value. | None |
| 7 | Remainder 0. | [7] |

### 6.4 Final State and Output

Return `[[2,2,3],[7]]`.

## 7. Correctness Reasoning

A call's path contains nondecreasing choices and its remainder equals target minus their sum. Each branch preserves that invariant by subtracting a chosen fitting value, and reaching zero gives an exact combination. For any valid combination, its sorted ordering follows one allowed branch per element: each chosen value is at least the prior value and fits the remaining sum because all eventual contributions are positive. Sorting-based pruning therefore cannot exclude it. Distinct candidates give exactly one branch sequence for that sorted ordering, so no combination is repeated.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| No solution | `[2],1` | `[]` | Prunes immediately. |
| Repeated choice | `[2],6` | `[[2,2,2]]` | Same index remains available. |
| Exact single value | `[3,6],6` | `[[3,3],[6]]` | Different multiplicities both qualify. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Combinations ignore permutations, and every positive choice strictly reduces a bounded remainder.

### 9.2 Problem-Solving Mental Model

Choose a canonical order for the multiset before writing the search.

### 9.3 Key Insight to Remember

A nondecreasing selection order represents each combination once.

### 9.4 Common Mistakes and Pitfalls

Advancing to i+1 loses allowed reuse. Restarting at zero produces permutations of the same combination.

### 9.5 Interviewer Expectations

Prove termination, pruning, completeness, and uniqueness, then describe search and output costs separately.

### 9.6 Pattern Transfer

LeetCode 46 — Permutations deliberately enumerates different orders, while this task canonically fixes one order per multiset.

### 9.7 Memory Hook

Keep the same index for reuse and never move backward.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**O(n log n + P + L) output-sensitive.** For n candidates, visit P feasible search prefixes and copy L total result elements. Each candidate-loop step either creates a recursive prefix or ends the loop through pruning.

### 10.2 Space Complexity

**O(D+n) worst case auxiliary.** Maximum recursion and path length D is at most target/minCandidate. OpenJDK primitive sorting may use O(n) scratch. **O(L+q) output.** Return q combinations containing L total values.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | O(n log n + P + L) output-sensitive | For n candidates, visit P feasible search prefixes and copy L total result elements. Each candidate-loop step either creates a recursive prefix or ends the loop through pruning. |
| Auxiliary Space | O(D+n) worst case | Maximum recursion and path length D is at most target/minCandidate. OpenJDK primitive sorting may use O(n) scratch. |
| Output Space | O(L+q) | Return q combinations containing L total values. |

## 11. Quick Revision Notes

- Pattern and state — remaining sum and nondecreasing choice index.
- Invariant — path plus remaining equals target.
- Boundary — zero remainder emits one combination.
- Pitfall — copy the path before backtracking.
- Time O(n log n + P + L) output-sensitive. Auxiliary space O(D+n) worst case.
- Keep the same index for reuse and never move backward.

## 12. References

- [LeetCode 39 — Combination Sum](https://leetcode.com/problems/combination-sum/description/)
- [Oracle Java 21 Arrays documentation](https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/util/Arrays.html)
