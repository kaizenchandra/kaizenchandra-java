# LeetCode 1207 — Unique Number of Occurrences

## 1. Problem Statement

Return true if every distinct integer in the input array has a different number of occurrences. Absent integers do not contribute a frequency. Keep the array unchanged.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 1207 |
| Difficulty | Easy |
| Primary Pattern | Frequency Counting |
| Supporting Patterns | Direct addressing, collision detection |
| Data Structures | Integer and boolean arrays |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/unique-number-of-occurrences/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `[1,2,2,1,1,3]` | true | Counts are 3,2,1. |
| `[1,2]` | false | Both have count 1. |

### Constraints

- `1 ≤ arr.length ≤ 1000`; values are from −1000 through 1000.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

Count how often each value appears, then detect a repeated positive count among those frequencies.

### 2.2 Pattern Recognition

Bounded keys and bounded frequencies enable two direct-address tables, one for values and one for counts.

### 2.3 Optimal Strategy

Offset input keys by 1000 in the count array. For each positive count, check whether its flag was set and then set it if new.

### 2.4 Why This Approach?

Both phases use predictable indexed operations, and scanning zero counts never creates false duplicates when zeros are ignored.

## 3. Interview Explanation

I would split this into counting and uniqueness checking. The allowed values are between minus one thousand and one thousand, so I can use an offset array to record their frequencies. Then I scan that table. For every positive frequency I check whether another value already had that same count. I use a boolean array indexed by the count because no count can exceed the input length. If a flag is already set, I return false immediately. I skip zero counts because values that never occur do not participate. If the whole frequency table passes, all the observed counts are distinct. This uses linear time in the input plus the bounded value range, with one small table for each of the two domains.

## 4. Step-by-Step Algorithm

1. Count every arr value at index value+1000.
2. Ignore zero count slots. For each positive count, return false if marked and otherwise mark it.
3. Return true if no positive count repeats.

## 5. Optimal Java Solution

```java
class Solution {
    public boolean uniqueOccurrences(int[] arr) {
        int[] frequency = new int[2001];
        for (int value : arr) {
            frequency[value + 1000]++;
        }
        boolean[] used = new boolean[arr.length + 1];
        for (int count : frequency) {
            if (count > 0) {
                if (used[count]) {
                    return false;
                }
                used[count] = true;
            }
        }
        return true;
    }
}
```

### Code Explanation

The frequency flag index can equal the array length when all items match, so allocate n+1 slots.

## 6. Detailed Dry Run

### 6.1 Input

`arr=[-2,-2,0,1,1,1]`.

### 6.2 Initial State

Counts of −2,0,1 are 2,1,3 after counting.

### 6.3 Execution Trace

| Observed value | Count | Decision |
| --- | --- | --- |
| −2 | 2 | Mark count 2 |
| 0 | 1 | Mark count 1 |
| 1 | 3 | Mark count 3 |

### 6.4 Final State and Output

Return true.

## 7. Correctness Reasoning

Direct addressing records the exact occurrence count at one unique index per input value. The second phase flags each positive count once and rejects exactly when a second observed value yields that count. Therefore successful completion is equivalent to uniqueness.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| One distinct value | `[-2,-2]` | true | Only count 2 matters. |
| Repeated frequency | `[1,2]` | false | Two count-one labels. |
| Extreme labels | `[-1000,1000,1000]` | true | Both domain boundaries. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

The problem asks whether frequencies themselves are unique.

### 9.2 Problem-Solving Mental Model

Use one pass to change domains from values to counts, then test collisions in the count domain.

### 9.3 Key Insight to Remember

Zero counts belong to absent labels and must be ignored.

### 9.4 Common Mistakes and Pitfalls

Offset signed labels and include the maximum count n.

### 9.5 Interviewer Expectations

Distinguish repeated values from repeated frequencies.

### 9.6 Pattern Transfer

Sort Characters By Frequency (451) uses similar counts with an ordering objective.

### 9.7 Memory Hook

Count the values, then check the counts.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**O(n+U).** Count n items and scan U=2001 possible input labels. Initialize a frequency flag table of n+1 entries.

### 10.2 Space Complexity

**O(U+n) auxiliary.** One count per label and one flag per possible observed frequency. **O(1) output.** Return whether all observed counts are different.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | O(n+U) | Count n items and scan U=2001 possible input labels. Initialize a frequency flag table of n+1 entries. |
| Auxiliary Space | O(U+n) | One count per label and one flag per possible observed frequency. |
| Output Space | O(1) | Return whether all observed counts are different. |

## 11. Quick Revision Notes

- Pattern is two-stage direct addressing. Only positive counts can collide.
- Time O(n+U). Auxiliary space O(U+n).
- Count the values, then check the counts.

## 12. References

- [LeetCode 1207 — Unique Number of Occurrences](https://leetcode.com/problems/unique-number-of-occurrences/description/)
