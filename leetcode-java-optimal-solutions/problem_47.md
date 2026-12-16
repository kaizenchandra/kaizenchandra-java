# LeetCode 47 — Permutations II

## 1. Problem Statement

Given a nonempty integer array that can contain duplicates, return every distinct permutation of its values. Preserve all multiplicities and return permutations in any order. The input array remains unchanged.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 47 |
| Difficulty | Medium |
| Primary Pattern | Backtracking |
| Supporting Patterns | Frequency counting, combinatorics |
| Data Structures | Compact key/count arrays and path buffer |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/permutations-ii/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `[1,1,2]` | `[[1,1,2],[1,2,1],[2,1,1]]` | Exchanging equal input occurrences does not produce a new permutation. |
| `[0,-1]` | `[[-1,0],[0,-1]]` | Distinct values can occupy either position. |

### Constraints

- `1 ≤ nums.length ≤ 8`; each value is between −10 and 10.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

A permutation chooses a value for each position, not a specific copy of that value. Remaining counts are all the state necessary to decide the next choice.

### 2.2 Pattern Recognition

Generating all distinct arrangements with repeated symbols calls for backtracking over a multiset instead of input indices.

### 2.3 Optimal Strategy

Count each value, compact nonzero counts into distinct keys, and recursively choose any key with a remaining copy. Decrement before recursion and restore afterward. Copy the path only when it is full.

### 2.4 Why This Approach?

Duplicate branches never arise because a frame has only one option per distinct value. The algorithm does output-sensitive work and avoids hashing finished permutations.

## 3. Interview Explanation

I would build the permutations one position at a time. The important point is that picking the first copy of a repeated value is indistinguishable from picking the second. So I count the values and make one branch per distinct value that still has copies available. When I pick a value, I write it into the next path slot and decrement its count. I restore that count when I return so the next branch sees the same remaining multiset. A full path is one output and I copy it before reusing the buffer. This generates each resulting sequence exactly once. There are P distinct permutations and writing them takes Θ(nP). With the fixed value domain, the search is within that bound plus setup.

## 4. Step-by-Step Algorithm

1. Count original values using the bounded −10 through 10 range.
2. Build arrays of distinct values and their multiplicities.
3. Recursively fill the next path slot with each value that has a remaining count.
4. Restore its count after recursion. At depth n, copy the path into the output.

## 5. Optimal Java Solution

```java
import java.util.ArrayList;
import java.util.List;

class Solution {
    public List<List<Integer>> permuteUnique(int[] nums) {
        int[] frequency = new int[21];
        int distinct = 0;
        for (int value : nums) {
            if (frequency[value + 10]++ == 0) {
                distinct++;
            }
        }
        int[] keys = new int[distinct];
        int[] remaining = new int[distinct];
        int write = 0;
        for (int slot = 0; slot < frequency.length; slot++) {
            if (frequency[slot] > 0) {
                keys[write] = slot - 10;
                remaining[write++] = frequency[slot];
            }
        }

        List<List<Integer>> result = new ArrayList<>();
        generate(keys, remaining, new int[nums.length], 0, result);
        return result;
    }

    private void generate(int[] keys, int[] remaining, int[] path, int depth,
                          List<List<Integer>> result) {
        if (depth == path.length) {
            List<Integer> permutation = new ArrayList<>(path.length);
            for (int value : path) {
                permutation.add(value);
            }
            result.add(permutation);
            return;
        }

        for (int i = 0; i < keys.length; i++) {
            if (remaining[i] > 0) {
                remaining[i]--;
                path[depth] = keys[i];
                generate(keys, remaining, path, depth + 1, result);
                remaining[i]++;
            }
        }
    }
}
```

### Code Explanation

The primitive path is reused across branches. Only the leaf copies and boxes its values into the required list representation.

## 6. Detailed Dry Run

### 6.1 Input

`nums=[1,1,2]`.

### 6.2 Initial State

Keys are [1,2], remaining counts [2,1], and the path length is zero.

```mermaid
flowchart TD
    A["Empty: counts 1×2, 2×1"] --> B["Prefix 1"]
    A --> C["Prefix 2"]
    B --> D["1,1,2"]
    B --> E["1,2,1"]
    C --> F["2,1,1"]
```

### 6.3 Execution Trace

| Branch | Path | Remaining counts | Action |
| --- | --- | --- | --- |
| Take 1 twice | [1,1] | [0,1] | Add 2 and emit [1,1,2] |
| Backtrack to [1] and take 2 | [1,2] | [1,0] | Add 1 and emit [1,2,1] |
| Backtrack to root and take 2 | [2] | [2,0] | Add 1 twice and emit [2,1,1] |

### 6.4 Final State and Output

Return `[[1,1,2],[1,2,1],[2,1,1]]`.

## 7. Correctness Reasoning

At each depth, the remaining counts equal the original multiset minus the path prefix. Each child consumes one available value, so every leaf is a valid permutation. Every valid permutation determines one available value at each depth, hence it has a path. Two different paths diverge at a value choice and therefore have different outputs.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| All equal | `[2,2,2]` | `[[2,2,2]]` | One branch per position. |
| Singleton | `[-10]` | `[[-10]]` | One leaf. |
| Two distinct | `[10,-10]` | `[[-10,10],[10,-10]]` | Both orders. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Repeated values make index-based identity irrelevant in the output.

### 9.2 Problem-Solving Mental Model

Define the next decision by which symbol remains, not which occurrence index is used.

### 9.3 Key Insight to Remember

One branch per available value makes uniqueness structural.

### 9.4 Common Mistakes and Pitfalls

Restore counts after recursion and copy the path at leaves.

### 9.5 Interviewer Expectations

Prove both that no permutation is missed and that equal copies cannot make duplicate branches.

### 9.6 Pattern Transfer

Permutations (46) is the special case where every initial count is one.

### 9.7 Memory Hook

Branch by remaining values, not remaining copies.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**O(nP+U) for the fixed domain.** P=n! divided by the product of multiplicity factorials and U=21. Each prefix extends to at least one result, giving at most O(nP) visited prefixes, each scanning at most the fixed domain. Copying full paths costs Θ(nP).

### 10.2 Space Complexity

**O(n+U) auxiliary.** Frequency storage, the current path, and at most n+1 recursive frames. **O(nP) output.** Each of P results stores n entries.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | O(nP+U) for the fixed domain | P=n! divided by the product of multiplicity factorials and U=21. Each prefix extends to at least one result, giving at most O(nP) visited prefixes, each scanning at most the fixed domain. Copying full paths costs Θ(nP). |
| Auxiliary Space | O(n+U) | Frequency storage, the current path, and at most n+1 recursive frames. |
| Output Space | O(nP) | Each of P results stores n entries. |

## 11. Quick Revision Notes

- Pattern is multiset backtracking.
- Decrement, recurse, and restore one count per choice.
- Time O(nP+U) for the fixed domain. Auxiliary space O(n+U).
- Branch by remaining values, not remaining copies.

## 12. References

- [LeetCode 47 — Permutations II](https://leetcode.com/problems/permutations-ii/description/)
