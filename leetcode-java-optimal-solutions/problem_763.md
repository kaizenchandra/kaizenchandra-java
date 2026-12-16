# LeetCode 763 — Partition Labels

## 1. Problem Statement

Split a lowercase string into as many nonempty contiguous pieces as possible such that each distinct letter appears in at most one piece. Return the piece lengths in order.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 763 |
| Difficulty | Medium |
| Primary Pattern | Greedy Algorithms |
| Supporting Patterns | Intervals, last occurrence |
| Data Structures | 26-element index table |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/partition-labels/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `"ababcbacadefegdehijhklij"` | `[9,7,8]` | Each character is confined to one of the three pieces. |
| `"eccbbbbdec"` | `[10]` | All legal cuts are blocked by repeated characters. |

### Constraints

- `1 ≤ s.length ≤ 500`. All characters are lowercase English letters.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

Once a character appears in a piece, that piece must extend through its last occurrence. A scan can propagate this obligation to any new letters encountered before the boundary.

### 2.2 Pattern Recognition

Maximizing the number of segments favors an earliest feasible cut. Last-occurrence constraints define an expanding right boundary.

### 2.3 Optimal Strategy

Precompute each letter's last index. Starting at the first remaining position, extend the required end as each character arrives. When the current position reaches that end, emit the segment length and start a new segment.

### 2.4 Why This Approach?

The earliest feasible cut leaves the most remaining positions for additional pieces. No future letter repeats a character from the completed segment.

## 3. Interview Explanation

I would first record the last position of every letter. Then I scan the string and maintain the earliest possible end for the segment I am building. When I see a letter, I have to include all of its occurrences in the same segment, so I extend the boundary to at least that letter's last position. New letters encountered before the boundary may extend it further. Once my scan reaches the boundary, every letter seen in this segment has finished, so I can cut there. Cutting at the earliest possible position cannot hurt the number of later pieces because none of those segment letters recurs. The method uses two linear scans and only twenty-six last-position slots.

## 4. Step-by-Step Algorithm

1. Compute the last index of each lowercase character.
2. Start a partition at zero and set its required end to zero.
3. For each position extend the end to the maximum of itself and the current letter's last index.
4. On reaching end, emit its length and advance the next start.
5. Return the recorded lengths.

## 5. Optimal Java Solution

```java
import java.util.ArrayList;
import java.util.List;

class Solution {
    public List<Integer> partitionLabels(String s) {
        int[] last = new int[26];
        for (int i = 0; i < s.length(); i++) {
            last[s.charAt(i) - 'a'] = i;
        }

        List<Integer> lengths = new ArrayList<>();
        int start = 0;
        int end = 0;
        for (int i = 0; i < s.length(); i++) {
            end = Math.max(end, last[s.charAt(i) - 'a']);
            if (i == end) {
                lengths.add(end - start + 1);
                start = i + 1;
            }
        }
        return lengths;
    }
}
```

### Code Explanation

Last indices are global. After a cut, the next character has last index at least its own index, so the next scan naturally establishes its new end.

## 6. Detailed Dry Run

### 6.1 Input

`s="abacdd"`.

### 6.2 Initial State

Last indices: a→2, b→1, c→3, d→5. Start=0.

### 6.3 Execution Trace

| Index | Letter | Required end | Action |
| --- | --- | --- | --- |
| 0 | a | 2 | Continue |
| 1 | b | 2 | Continue |
| 2 | a | 2 | Cut length 3 |
| 3 | c | 3 | Cut length 1 |
| 4 | d | 5 | Continue |
| 5 | d | 5 | Cut length 2 |

### 6.4 Final State and Output

Return `[3,1,2]`.

## 7. Correctness Reasoning

A cut before the growing end would separate some letter from a later occurrence. At the first index equaling end, all letters within the segment finish there or earlier, so a cut is feasible. If an optimal partition first cuts later, adding this earlier cut inside its first piece yields an additional valid piece, since no letters cross the earlier cut. Therefore taking the earliest feasible cut is optimal, and repeating proves the entire result.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| One letter | `"a"` | `[1]` | Entire string is one piece. |
| All distinct | `"abc"` | `[1,1,1]` | Every position is feasible. |
| One enclosing letter | `"abcba"` | `[5]` | a forces whole span. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

A segment must include all occurrences of every letter it touches.

### 9.2 Problem-Solving Mental Model

Treat each newly encountered letter as a boundary extension and cut at the first fixed point.

### 9.3 Key Insight to Remember

The segment boundary is the farthest last occurrence of any letter in it.

### 9.4 Common Mistakes and Pitfalls

Update required end before testing for a cut and use inclusive length end−start+1.

### 9.5 Interviewer Expectations

Explain why both earlier cuts are invalid and later cuts cannot improve cardinality.

### 9.6 Pattern Transfer

Merge Intervals (56) combines overlapping coverage intervals using a related boundary expansion.

### 9.7 Memory Hook

Extend through each letter's last occurrence, then cut at the first safe end.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**O(n).** Two linear scans of n characters, with O(1) last-position lookup.

### 10.2 Space Complexity

**O(1) auxiliary.** The fixed lowercase alphabet uses 26 entries. **O(p) output.** Return lengths for p partitions.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | O(n) | Two linear scans of n characters, with O(1) last-position lookup. |
| Auxiliary Space | O(1) | The fixed lowercase alphabet uses 26 entries. |
| Output Space | O(p) | Return lengths for p partitions. |

## 11. Quick Revision Notes

- Pattern is earliest-cut greedy.
- The last-position table establishes all letter obligations.
- Time O(n). Auxiliary space O(1).
- Extend through each letter's last occurrence, then cut at the first safe end.

## 12. References

- [LeetCode 763 — Partition Labels](https://leetcode.com/problems/partition-labels/description/)
