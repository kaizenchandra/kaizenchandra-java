# LeetCode 90 — Subsets II

## 1. Problem Statement

Return every distinct subset of an integer list that can contain duplicates. A subset may select up to the number of supplied copies of each value. Include the empty subset, return subsets in any order, and leave the input unchanged.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 90 |
| Difficulty | Medium |
| Primary Pattern | Backtracking |
| Supporting Patterns | Multiset enumeration, canonical ordering |
| Data Structures | Frequency table and current path |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/subsets-ii/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `[1,2,2]` | `[[],[1],[1,2],[1,2,2],[2],[2,2]]` | Vary how many copies of 2 are included. |
| `[0]` | `[[],[0]]` | Empty plus singleton. |

### Constraints

- `1 ≤ nums.length ≤ 10`. Values lie in `[−10,10]`.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

A subset is described by one multiplicity per distinct value. Enumerating chosen elements in nondecreasing order creates one path for each subset.

### 2.2 Pattern Recognition

With duplicate input values, different index selections can yield the same subset. Enumerate by available value counts rather than identities.

### 2.3 Optimal Strategy

Build a direct-address frequency table. Record the current path at every call, then append any available value at least as large as the last choice. Decrement and restore its count around recursion.

### 2.4 Why This Approach?

Every state is already a valid output. The canonical next-choice order prevents duplicates without a result set or changing input order.

## 3. Interview Explanation

I would represent a subset by its values in sorted order instead of by the original indices. I count the available copies of each value. In the search I record the current path as a subset, since the empty path and every intermediate path are valid outputs. For the next value I only try values at least as large as the last choice, and I branch once per available value. I temporarily decrement its count, append it, and recurse. I remove it and restore the count on return. That lets the search include multiple equal copies without generating permuted duplicates. It visits one node per distinct subset, with output copying proportional to the total elements returned.

## 4. Step-by-Step Algorithm

1. Count the values using an offset of 10.
2. Start with the empty path and minimum slot zero.
3. At every call append a copy of the current path to the result.
4. For each eligible nonempty slot, decrement its count and append its value.
5. Recurse with the chosen slot as the new lower bound, then restore path and count.

## 5. Optimal Java Solution

```java
import java.util.ArrayList;
import java.util.List;

class Solution {
    public List<List<Integer>> subsetsWithDup(int[] nums) {
        int[] frequency = new int[21];
        for (int value : nums) {
            frequency[value + 10]++;
        }
        List<List<Integer>> result = new ArrayList<>();
        build(0, frequency, new ArrayList<>(), result);
        return result;
    }

    private void build(int first, int[] frequency, List<Integer> path,
                       List<List<Integer>> result) {
        result.add(new ArrayList<>(path));
        for (int slot = first; slot < frequency.length; slot++) {
            if (frequency[slot] > 0) {
                frequency[slot]--;
                path.add(slot - 10);
                build(slot, frequency, path, result);
                path.remove(path.size() - 1);
                frequency[slot]++;
            }
        }
    }
}
```

### Code Explanation

Recording each call rather than only leaves includes subsets of every size. The lower bound permits selecting another copy of the same value if available.

## 6. Detailed Dry Run

### 6.1 Input

`nums=[1,2,2]`.

### 6.2 Initial State

Counts are one copy of 1 and two of 2. The path is empty.

```mermaid
flowchart TD
    A["Emit empty"] --> B["Emit 1"]
    A --> C["Emit 2"]
    B --> D["Emit 1,2"] --> E["Emit 1,2,2"]
    C --> F["Emit 2,2"]
```

### 6.3 Execution Trace

| Prefix path | Output emitted | Next continuation |
| --- | --- | --- |
| [] | [] | Start with 1 or 2 |
| [1] | [1] | Append 2 |
| [1,2] | [1,2] | Append last 2 |
| [1,2,2] | [1,2,2] | Backtrack |
| [2] | [2] | Append last 2 |
| [2,2] | [2,2] | Backtrack |

### 6.4 Final State and Output

Return all six emitted subsets in traversal order.

## 7. Correctness Reasoning

Every recursive state obeys the available multiplicities and nondecreasing order, so every emitted subset is valid. Any permitted multiset of selected values has exactly one nondecreasing sequence, and every step of that sequence is available under the frequency limit. The DFS reaches that sequence, and no other branch yields it. Thus enumeration is complete and unique.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Singleton | `[0]` | `[[],[0]]` | Include root and leaf. |
| All identical | `[2,2,2]` | `[[],[2],[2,2],[2,2,2]]` | One output per multiplicity. |
| Mixed signs | `[-1,1]` | `[[],[-1],[-1,1],[1]]` | Offset handles negatives. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

A power set with duplicate values needs multiplicities, not index-based identities.

### 9.2 Problem-Solving Mental Model

Generate an ordered canonical sequence for each output multiset.

### 9.3 Key Insight to Remember

Every path prefix is itself a subset, so record before exploring choices.

### 9.4 Common Mistakes and Pitfalls

Do not record only leaves, and copy rather than store the mutable path.

### 9.5 Interviewer Expectations

Prove canonical ordering and account for the space of all output lists.

### 9.6 Pattern Transfer

Combination Sum II (40) limits the same multiset search by a target sum.

### 9.7 Memory Hook

Emit every path and extend only with nondecreasing available values.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**O(n+UP+Z).** n is input size, U=21 possible values, P is number of unique subsets, and Z is the total number of elements copied. Each recursive node is one output and scans at most U value slots.

### 10.2 Space Complexity

**O(n+U) auxiliary.** The path and recursion use O(n) frame depth, and a 21-counter array stores available copies. **O(P+Z) output.** One list per subset and one element reference per returned occurrence.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | O(n+UP+Z) | n is input size, U=21 possible values, P is number of unique subsets, and Z is the total number of elements copied. Each recursive node is one output and scans at most U value slots. |
| Auxiliary Space | O(n+U) | The path and recursion use O(n) frame depth, and a 21-counter array stores available copies. |
| Output Space | O(P+Z) | One list per subset and one element reference per returned occurrence. |

## 11. Quick Revision Notes

- Pattern is multiset power-set enumeration.
- Copy the current path at every node.
- Time O(n+UP+Z). Auxiliary space O(n+U).
- Emit every path and extend only with nondecreasing available values.

## 12. References

- [LeetCode 90 — Subsets II](https://leetcode.com/problems/subsets-ii/description/)
