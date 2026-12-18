# LeetCode 368 — Largest Divisible Subset

## 1. Problem Statement

Return a largest subset of distinct positive integers such that for every pair one value divides the other. Return any maximum-cardinality subset in any order. The implementation sorts the input array in place.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 368 |
| Difficulty | Medium |
| Primary Pattern | Dynamic Programming |
| Supporting Patterns | Sorting, longest divisible chain |
| Data Structures | Length and predecessor arrays |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/largest-divisible-subset/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `[1,2,3]` | `[2,1]` | Either {1,2} or {1,3} is maximum. |
| `[1,2,4,8]` | `[8,4,2,1]` | All four values form a divisible chain. |

### Constraints

- `1 ≤ nums.length ≤ 1000`. Values are distinct integers from 1 through `2 × 10⁹`.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

Once values are sorted, every valid subset is a chain of consecutive divisibility relationships. Transitivity makes it sufficient to extend a chain whose last value divides the next value.

### 2.2 Pattern Recognition

A largest compatible ordered subset is a longest path in a DAG whose edges go from a smaller divisor to a larger multiple.

### 2.3 Optimal Strategy

Sort ascending. For every position i, compute the longest valid chain ending there by testing all earlier divisors. Record the predecessor for each improvement and reconstruct from the best ending index.

### 2.4 Why This Approach?

A quadratic scan covers all predecessor choices under the n≤1000 bound and does not attempt to enumerate subsets. One parent per state is enough because any optimum is allowed.

## 3. Interview Explanation

I would sort the numbers, because in a positive pair the larger number cannot divide the smaller one. A valid subset then forms a chain in increasing order where every element divides the next. Divisibility is transitive, so if I append a multiple of the chain's last value, that new value is compatible with every earlier member as well. I let the state at index i be the longest chain ending at nums of i. I initialize it to one, and check each earlier index as a possible predecessor. When one improves the state, I save that predecessor. At the end I follow those saved links from the longest ending state to reconstruct an answer. The pair scan takes quadratic time and the state uses linear space.

## 4. Step-by-Step Algorithm

1. Sort nums in increasing order and initialize the best ending index.
2. At each i initialize its length to one and predecessor to −1.
3. For each earlier j with nums[i] divisible by nums[j], use length[j]+1 if it improves the state at i and record j.
4. Track the greatest length seen and follow its predecessor chain to form the result.

## 5. Optimal Java Solution

```java
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

class Solution {
    public List<Integer> largestDivisibleSubset(int[] nums) {
        Arrays.sort(nums);
        int[] length = new int[nums.length];
        int[] predecessor = new int[nums.length];
        int best = 0;
        for (int i = 0; i < nums.length; i++) {
            length[i] = 1;
            predecessor[i] = -1;
            for (int j = 0; j < i; j++) {
                if (nums[i] % nums[j] == 0 && length[j] + 1 > length[i]) {
                    length[i] = length[j] + 1;
                    predecessor[i] = j;
                }
            }
            if (length[i] > length[best]) {
                best = i;
            }
        }

        List<Integer> result = new ArrayList<>(length[best]);
        for (int index = best; index >= 0; index = predecessor[index]) {
            result.add(nums[index]);
        }
        return result;
    }
}
```

### Code Explanation

The predecessor is an index into the sorted values. Reconstruction naturally produces descending order, which is allowed.

## 6. Detailed Dry Run

### 6.1 Input

`nums=[8,3,1,4,2]`.

### 6.2 Initial State

Sorted array [1,2,3,4,8] and no completed states.

### 6.3 Execution Trace

| Value | Best predecessor value | Chain length | Current best ending value |
| --- | --- | --- | --- |
| 1 | None | 1 | 1 |
| 2 | 1 | 2 | 2 |
| 3 | 1 | 2 | 2 |
| 4 | 2 | 3 | 4 |
| 8 | 4 | 4 | 8 |

### 6.4 Final State and Output

Return `[8,4,2,1]`.

## 7. Correctness Reasoning

In a sorted valid positive subset, each consecutive pair is a divisor followed by its multiple. Conversely every such chain forms a valid subset because divisibility is transitive. For a chain ending at i, its previous member has some earlier index j that divides nums[i]. The best possible preceding chain is exactly the state computed at j, so maximizing over all such j gives the correct recurrence. The parent chain attains the recorded optimum.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Singleton | `[9]` | `[9]` | No predecessor. |
| No divisibility | `[5,7,11]` | Any singleton | Every state remains one. |
| All chain | `[8,4,2,1]` | `[8,4,2,1]` | Every value used. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Ascending positive values orient divisibility in one direction and make it transitive along chains.

### 9.2 Problem-Solving Mental Model

Define the best chain ending at a specific value, then check only compatibility with its final predecessor.

### 9.3 Key Insight to Remember

Appending a multiple of the last value automatically fits the entire chain.

### 9.4 Common Mistakes and Pitfalls

Test larger modulo smaller, initialize singleton lengths, and keep predecessor links for reconstruction.

### 9.5 Interviewer Expectations

Prove the reduction to a chain rather than treating pairwise divisibility as a generic subset search.

### 9.6 Pattern Transfer

Longest Increasing Subsequence (300) similarly extends earlier endpoint states under a different compatibility rule.

### 9.7 Memory Hook

Sort, extend from earlier divisors, and follow parent links.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**O(n²).** Sort n values, then test each ordered predecessor pair once. Reconstruction follows at most n links.

### 10.2 Space Complexity

**O(n) auxiliary.** Store a length and predecessor per index, plus the primitive sort's working state. **O(r) output.** Return the r selected values.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | O(n²) | Sort n values, then test each ordered predecessor pair once. Reconstruction follows at most n links. |
| Auxiliary Space | O(n) | Store a length and predecessor per index, plus the primitive sort's working state. |
| Output Space | O(r) | Return the r selected values. |

## 11. Quick Revision Notes

- Pattern is longest chain DP over sorted divisibility.
- A descending recovered list is a valid subset output.
- Time O(n²). Auxiliary space O(n).
- Sort, extend from earlier divisors, and follow parent links.

## 12. References

- [LeetCode 368 — Largest Divisible Subset](https://leetcode.com/problems/largest-divisible-subset/description/)
