# LeetCode 217 — Contains Duplicate

## 1. Problem Statement

Return true if a value appears at two or more different positions in the array. Return false if all positions have distinct values. The solution leaves the array unchanged.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 217 |
| Difficulty | Easy |
| Primary Pattern | Hashing |
| Supporting Patterns | Incremental membership |
| Data Structures | HashSet |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/contains-duplicate/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `[1,2,3,1]` | `true` | 1 appears at the beginning and end. |
| `[1,2,3,4]` | `false` | Every value appears once. |

### Constraints

- `1 <= nums.length <= 100,000`. Values lie between `-10^9` and `10^9`, making a direct table indexed by value too large for the general case.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

A duplicate is found when the scan encounters a value already present in the processed prefix.

### 2.2 Pattern Recognition

The input is unsorted, values have a large range, and the decision concerns membership. Hashing stores only encountered values and gives average constant-time lookup.

### 2.3 Optimal Strategy

Insert each value into a hash set. Return immediately when the insertion reports that the item already existed.

### 2.4 Why This Approach?

The set insertion both detects and records membership, so it takes only one map operation per scanned value and needs no ordering changes.

## 3. Interview Explanation

I'll scan from left to right and keep a set of the values I've already seen. For each value I'll call add on the set. A successful add means this is its first occurrence, so I keep scanning. If add returns false, the same value was present from an earlier position, so I can return true immediately. This detects duplicates regardless of how far apart they are. If I reach the end, every insertion succeeded and all values are distinct. The set uses at most linear space, and the running time is expected linear under normal hashing assumptions. I don't change the input or need to remember individual indices, because the problem only asks whether a repeated value exists.

## 4. Step-by-Step Algorithm

1. Initialize an empty set of integers.
2. For each value, attempt to add it to the set.
3. Return true on the first unsuccessful add. Return false after scanning all entries successfully.

## 5. Optimal Java Solution

```java
import java.util.HashSet;
import java.util.Set;

class Solution {
    public boolean containsDuplicate(int[] nums) {
        Set<Integer> seen = new HashSet<>();
        for (int value : nums) {
            if (!seen.add(value)) {
                return true;
            }
        }
        return false;
    }
}
```

### Code Explanation

`HashSet.add` returns false when the set already contains an equal integer. It records first occurrences, avoiding a separate membership call before each insertion.

## 6. Detailed Dry Run

### 6.1 Input

`nums = [5,-2,7,-2,8]`.

### 6.2 Initial State

The seen set is empty.

### 6.3 Execution Trace

| Index | Value | Add result | Seen set after |
| --- | --- | --- | --- |
| 0 | 5 | true | `{5}` |
| 1 | -2 | true | `{5,-2}` |
| 2 | 7 | true | `{5,-2,7}` |
| 3 | -2 | false | `{5,-2,7}` and return |

### 6.4 Final State and Output

Return true because −2 occurs at both indices 1 and 3.

## 7. Correctness Reasoning

Before each iteration, the seen set contains exactly the values in the processed prefix. Initially this is empty. Successful insertion extends the invariant by adding the current value. An unsuccessful insertion proves that some earlier position held the value and thus certifies a duplicate. If every insertion succeeds, no value has occurred more than once.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Singleton | `[0]` | `false` | No two positions exist. |
| Far-apart repeat | `[-1000000000,1000000000,-1000000000]` | `true` | No adjacency or small domain assumption. |
| All identical | `[4,4,4]` | `true` | Early exit at index 1. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

The desired output is an existence test over repeated identities in an unsorted collection.

### 9.2 Problem-Solving Mental Model

Ask which information from previous positions is needed to evaluate the current value.

### 9.3 Key Insight to Remember

The failed insertion is proof of an earlier occurrence.

### 9.4 Common Mistakes and Pitfalls

Checking only adjacent pairs fails on unsorted input. Using a frequency map counts more information than this decision requires.

### 9.5 Interviewer Expectations

Explain the prefix invariant and distinguish expected hashing performance from a worst-case guarantee.

### 9.6 Pattern Transfer

LeetCode 1 — Two Sum also queries a previously seen value, but stores an associated index to construct the answer.

### 9.7 Memory Hook

The first failed insertion answers true.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**Expected O(n).** Up to n insertions and membership checks in one scan, assuming good hash dispersion and amortized growth. A resize can make an individual insertion linear.

### 10.2 Space Complexity

**O(n) auxiliary.** The set can hold every element when they are all distinct. **O(1) output.** Return one boolean.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | Expected O(n) | Up to n insertions and membership checks in one scan, assuming good hash dispersion and amortized growth. A resize can make an individual insertion linear. |
| Auxiliary Space | O(n) | The set can hold every element when they are all distinct. |
| Output Space | O(1) | Return one boolean. |

## 11. Quick Revision Notes

- Pattern and state — previously seen values in a hash set.
- Invariant — the set covers exactly the consumed prefix.
- Boundary — one input element cannot have a duplicate.
- Pitfall — membership must include every previous position.
- Time Expected O(n). Auxiliary space O(n).
- The first failed insertion answers true.

## 12. References

- [LeetCode 217 — Contains Duplicate](https://leetcode.com/problems/contains-duplicate/description/)
- [Oracle Java 21 HashSet documentation](https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/util/HashSet.html)
