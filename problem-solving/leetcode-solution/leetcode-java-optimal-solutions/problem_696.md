# LeetCode 696 — Count Binary Substrings

## 1. Problem Statement

Count the contiguous substrings of a binary string whose zeros and ones occur in exactly two consecutive equal-length groups. Count repeated spellings separately when they occur at different index ranges.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 696 |
| Difficulty | Easy |
| Primary Pattern | Arrays and Strings |
| Supporting Patterns | Run-length counting |
| Data Structures | Three counters |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/count-binary-substrings/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `"00110011"` | `6` | Each of three adjacent length-two run pairs contributes two substrings. |
| `"10101"` | `4` | Each transition contributes one pair. |

### Constraints

- `1 ≤ s.length ≤ 100,000`. Every character is 0 or 1.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

A valid substring straddles exactly one boundary between maximal runs. Two adjacent run lengths a and b yield min(a,b) possible equal-length selections.

### 2.2 Pattern Recognition

The condition concerns adjacent uniform groups, not the balance of arbitrary mixed substrings. Run boundaries isolate the independent contributions.

### 2.3 Optimal Strategy

Scan characters and maintain the length of the previous run and the current run. At each change, add the smaller length and shift the run lengths. Add the last pair after the loop.

### 2.4 Why This Approach?

The scan counts every boundary once without materializing the runs or individual substrings.

## 3. Interview Explanation

I would break the string into maximal runs of equal digits. A valid substring has exactly one transition, so it belongs to exactly one boundary between two of those runs. At a boundary with left length a and right length b, I can take one of each, two of each, and so on up to the smaller length. Each choice uniquely determines the substring around that boundary. I do not need to store the full run list. While scanning, I keep the previous completed run length and the current run length. When the digit changes, I add the smaller of those two lengths and shift the counters. I add the final pair after the scan. It takes linear time and constant space.

## 4. Step-by-Step Algorithm

1. Initialize previous length zero and current length one.
2. Scan from the second character, incrementing the current length when the digit repeats.
3. On a change, add min(previous,current), move current into previous, and begin a run of length one.
4. After the loop add the last min and return the total.

## 5. Optimal Java Solution

```java
class Solution {
    public int countBinarySubstrings(String s) {
        int previous = 0;
        int current = 1;
        int total = 0;
        for (int i = 1; i < s.length(); i++) {
            if (s.charAt(i) == s.charAt(i - 1)) {
                current++;
            } else {
                total += Math.min(previous, current);
                previous = current;
                current = 1;
            }
        }
        return total + Math.min(previous, current);
    }
}
```

### Code Explanation

A zero previous length contributes nothing at the first transition. The final accumulation is necessary because there may be no later change to trigger it.

## 6. Detailed Dry Run

### 6.1 Input

`s="0011100"` with maximal run lengths [2,3,2].

### 6.2 Initial State

Previous=0 and current=1 for the first zero.

### 6.3 Execution Trace

| Event | Pair contributed | Added | Total |
| --- | --- | --- | --- |
| Change at index 2 | [0,2] | 0 | 0 |
| Change at index 5 | [2,3] | 2 | 2 |
| End | [3,2] | 2 | 4 |

### 6.4 Final State and Output

Return 4.

## 7. Correctness Reasoning

Every valid substring crosses exactly one maximal-run boundary. For a fixed boundary, a length-k suffix of the previous run and length-k prefix of the next are the unique substring of that shape, feasible for each k through the smaller run length. Summing those counts over all boundaries counts disjoint sets of substrings. The scan emits each such term exactly once, including its final pair.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Singleton | `"0"` | `0` | No transition. |
| All same | `"1111"` | `0` | One run only. |
| Alternating | `"10101"` | `4` | Every boundary contributes one. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Exactly two uniform groups means a unique transition boundary identifies each answer.

### 9.2 Problem-Solving Mental Model

Count how many equal-length suffix/prefix pairs one boundary can support.

### 9.3 Key Insight to Remember

Each adjacent run pair contributes its smaller length.

### 9.4 Common Mistakes and Pitfalls

Do not count strings with several transitions, and remember the final run pair.

### 9.5 Interviewer Expectations

Prove the one-boundary decomposition and why keeping only two run sizes suffices.

### 9.6 Pattern Transfer

Count and Say (38) also processes maximal equal-character runs.

### 9.7 Memory Hook

Find neighboring runs and take the smaller length.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**O(n).** Scan the n characters once and combine each adjacent run pair in constant time.

### 10.2 Space Complexity

**O(1) auxiliary.** Only previous run length, current run length, and total are kept. **O(1) output.** Return a count.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | O(n) | Scan the n characters once and combine each adjacent run pair in constant time. |
| Auxiliary Space | O(1) | Only previous run length, current run length, and total are kept. |
| Output Space | O(1) | Return a count. |

## 11. Quick Revision Notes

- Pattern is a run-length aggregation scan.
- Add the last pair after the loop.
- Time O(n). Auxiliary space O(1).
- Find neighboring runs and take the smaller length.

## 12. References

- [LeetCode 696 — Count Binary Substrings](https://leetcode.com/problems/count-binary-substrings/description/)
