# LeetCode 438 — Find All Anagrams in a String

## 1. Problem Statement

Return every start index in string s where a contiguous length-p.length substring is an anagram of p. Matching depends on letter frequencies, with indices allowed in any order. The implementation returns indices from left to right.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 438 |
| Difficulty | Medium |
| Primary Pattern | Sliding Window |
| Supporting Patterns | Frequency Counting |
| Data Structures | 26-element deficit array |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/find-all-anagrams-in-a-string/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `s="cbaebabacd", p="abc"` | `[0,6]` | The matching slices are cba and bac. |
| `s="abab", p="ab"` | `[0,1,2]` | Overlapping matches are allowed. |

### Constraints

- `1 ≤ s.length,p.length ≤ 30,000`. Both contain lowercase English letters.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

A window matches when it has no missing required occurrences. A signed deficit table distinguishes required copies from extra copies.

### 2.2 Pattern Recognition

Anagrams depend on counts and have a fixed length. Adjacent windows differ by only the entering and exiting letters.

### 2.3 Optimal Strategy

Initialize deficits from p and a missing count equal to p's length. When a character leaves, increment its deficit and increase missing if the new value is positive. When a character enters, decrement its deficit and reduce missing if the old value was positive.

### 2.4 Why This Approach?

The missing counter avoids rechecking all 26 counts at each position. At a full window, zero missing implies equal frequency vectors because the totals agree.

## 3. Interview Explanation

I would use a fixed-length sliding window with frequency deficits. Initially each counter holds how many copies of a letter the pattern wants, and missing is the total number of required copies. As I read a new text character, it satisfies one requirement only if its previous deficit was positive. I decrement its count either way so that extra copies are tracked. When a character leaves, I undo its contribution and increase missing only if the new deficit is positive. Once missing reaches zero, the window contains all required copies. With the window capped at the pattern length, it must be exactly an anagram. I record its start and keep sliding so overlapping results are included. This uses linear time and a fixed 26-counter table.

## 4. Step-by-Step Algorithm

1. Return an empty result immediately if p is longer than s.
2. Count the pattern letters in a deficit table and set missing to its length.
3. For each text index, evict the character m positions earlier if the window is full. Increase missing when its new deficit is positive.
4. Add the current character, reducing missing when its previous deficit was positive.
5. If no copies are missing, append the current length-m window start.

## 5. Optimal Java Solution

```java
import java.util.ArrayList;
import java.util.List;

class Solution {
    public List<Integer> findAnagrams(String s, String p) {
        List<Integer> result = new ArrayList<>();
        int length = p.length();
        if (length > s.length()) {
            return result;
        }
        int[] deficit = new int[26];
        for (int i = 0; i < length; i++) {
            deficit[p.charAt(i) - 'a']++;
        }
        int missing = length;
        for (int right = 0; right < s.length(); right++) {
            if (right >= length && ++deficit[s.charAt(right - length) - 'a'] > 0) {
                missing++;
            }
            if (deficit[s.charAt(right) - 'a']-- > 0) {
                missing--;
            }
            if (missing == 0) {
                result.add(right - length + 1);
            }
        }
        return result;
    }
}
```

### Code Explanation

The time of the positivity test differs for increment and decrement. The current deficit is pattern frequency minus window frequency. Before the window is full, it is impossible to supply every required occurrence.

## 6. Detailed Dry Run

### 6.1 Input

`s="cbaebabacd", p="abc"`.

### 6.2 Initial State

Deficits for a,b,c are one and missing is 3.

### 6.3 Execution Trace

| Right index | Evicted | Added | Missing after | Match start |
| --- | --- | --- | --- | --- |
| 0 | None | c | 2 | — |
| 1 | None | b | 1 | — |
| 2 | None | a | 0 | 0 |
| 3 | c | e | 1 | — |
| 4 | b | b | 1 | — |
| 5 | a | a | 1 | — |
| 6 | e | b | 1 | — |
| 7 | b | a | 1 | — |
| 8 | a | c | 0 | 6 |
| 9 | b | d | 1 | — |

### 6.4 Final State and Output

Return `[0,6]`.

## 7. Correctness Reasoning

The deficit update is exactly the change to pattern-minus-window frequency. The sum of positive deficits equals missing because adding a letter reduces positive deficit by one only when it was positive, and removing increases it only when it becomes positive. A zero sum of positive deficits means the window includes all required occurrences. Since window length is at most the pattern length, it then has exactly the same multiset. Every candidate window is checked once.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Pattern longer | `"ab","abc"` | `[]` | No length-m window. |
| Repeated letter | `"abaa","aa"` | `[2]` | Multiplicity matters. |
| Overlapping | `"abab","ab"` | `[0,1,2]` | Do not advance past a match. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Permutation of a contiguous length-m substring implies a fixed count window.

### 9.2 Problem-Solving Mental Model

Track how many required occurrences have not been supplied, including the effect of overrepresented letters.

### 9.3 Key Insight to Remember

Same length plus zero deficits means exact equality of multisets.

### 9.4 Common Mistakes and Pitfalls

Evict exactly m positions back. Use the old deficit on entry and the new deficit on removal.

### 9.5 Interviewer Expectations

State a deficit invariant and show updates for surplus as well as missing letters.

### 9.6 Pattern Transfer

Permutation in String (567) checks the same window property but returns on the first match.

### 9.7 Memory Hook

Slide deficits and record every zero-missing window.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**O(n+m).** For text length n and pattern length m, initialize m deficits and slide once across n positions. Emitting each match adds constant amortized work.

### 10.2 Space Complexity

**O(1) auxiliary.** Keep 26 counters and scalar window state. **O(r) output.** Store the r matching start indices.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | O(n+m) | For text length n and pattern length m, initialize m deficits and slide once across n positions. Emitting each match adds constant amortized work. |
| Auxiliary Space | O(1) | Keep 26 counters and scalar window state. |
| Output Space | O(r) | Store the r matching start indices. |

## 11. Quick Revision Notes

- Pattern: fixed-size frequency window.
- Positive deficit contributes to missing.
- Keep going after a match.
- Bounds: O(n+m) time and O(1) auxiliary space.
- Hook: zero missing means an anagram.
- Time O(n+m). Auxiliary space O(1).
- Slide deficits and record every zero-missing window.

## 12. References

- [LeetCode 438 — Find All Anagrams in a String](https://leetcode.com/problems/find-all-anagrams-in-a-string/description/)
