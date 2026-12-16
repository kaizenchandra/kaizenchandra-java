# LeetCode 1456 — Maximum Number of Vowels in a Substring of Given Length

## 1. Problem Statement

Among all contiguous substrings of length exactly k, return the maximum number of lowercase English vowels. The vowels are a, e, i, o, and u.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 1456 |
| Difficulty | Medium |
| Primary Pattern | Sliding Window |
| Supporting Patterns | Fixed-length running count |
| Data Structures | Scalar counters |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/maximum-number-of-vowels-in-a-substring-of-given-length/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `s="abciiidef", k=3` | 3 | The substring iii has three vowels. |
| `s="leetcode", k=3` | 2 | A best window is lee. |

### Constraints

- `1 ≤ s.length ≤ 100,000`, `1 ≤ k ≤ s.length`. All characters are lowercase English letters.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

Shifting a fixed window removes only its left character and adds only its new right character.

### 2.2 Pattern Recognition

A fixed-length substring objective with additive per-character contributions admits a constant-time window update.

### 2.3 Optimal Strategy

Count vowels in the first k characters. Slide the window, subtracting the outgoing contribution and adding the incoming contribution. Stop if the best reaches k.

### 2.4 Why This Approach?

The running count avoids rescanning the window, and k is a hard upper bound.

## 3. Interview Explanation

I would use a fixed-size sliding window. I count vowels in the first k characters and make that the initial best. When the window moves one step, it loses the old leftmost character and gains the next character on the right. I subtract one if the outgoing character was a vowel and add one if the incoming character is a vowel. That keeps the count accurate for the current window without rescanning its interior. I compare that count to the best after each move. If I ever find k vowels I can stop, because a length-k window cannot contain more than k of them. The vowel test has five fixed cases, so the whole calculation is linear and uses constant memory.

## 4. Step-by-Step Algorithm

1. Count contributions for the first k positions and initialize best.
2. For each following incoming index, add its contribution and subtract the character k positions earlier.
3. Record the greatest count and stop early at k.
4. Return the best.

## 5. Optimal Java Solution

```java
class Solution {
    public int maxVowels(String s, int k) {
        int count = 0;
        for (int i = 0; i < k; i++) {
            count += vowel(s.charAt(i));
        }
        int best = count;
        for (int right = k; right < s.length() && best < k; right++) {
            count += vowel(s.charAt(right)) - vowel(s.charAt(right - k));
            best = Math.max(best, count);
        }
        return best;
    }

    private int vowel(char c) {
        return switch (c) {
            case 'a', 'e', 'i', 'o', 'u' -> 1;
            default -> 0;
        };
    }
}
```

### Code Explanation

The helper returns zero or one, so the update is one integer addition and subtraction. The loop guard handles an all-vowel initial window immediately.

## 6. Detailed Dry Run

### 6.1 Input

`s="abciiidef",k=3`.

### 6.2 Initial State

The first window abc has count 1 and best 1.

### 6.3 Execution Trace

| Window | Outgoing | Incoming | New count |
| --- | --- | --- | --- |
| bci | a | i | 1 |
| cii | b | i | 2 |
| iii | c | i | 3, stop |

### 6.4 Final State and Output

Return 3.

## 7. Correctness Reasoning

The initial count is exact. Every shift compensates for precisely the two membership changes, so the invariant remains true. Inspecting all windows returns their maximum, and stopping at k is safe because no later count could improve it.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| No vowels | `"rhythm",2` | 0 | Every contribution is zero. |
| Whole string | `"aei",3` | 3 | Only initial window. |
| Size one | `"za",1` | 1 | Best takes the last character. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Exactly k adjacent characters with add/remove scoring points to a fixed window.

### 9.2 Problem-Solving Mental Model

Track the aggregate instead of each substring and identify the two positions that change.

### 9.3 Key Insight to Remember

Adjacent windows differ at exactly two boundary positions.

### 9.4 Common Mistakes and Pitfalls

Use incoming−k as the outgoing index and treat y as a consonant under this contract.

### 9.5 Interviewer Expectations

Explain initialization, the sliding invariant, and the early upper-bound exit.

### 9.6 Pattern Transfer

Maximum Average Subarray I (643) maintains a numeric sum over the same kind of window.

### 9.7 Memory Hook

Subtract the old left and add the new right.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**O(n).** Scan the first k characters and update with two constant-time tests per slide. Can stop at the upper bound k.

### 10.2 Space Complexity

**O(1) auxiliary.** Store the current and maximum vowel counts. **O(1) output.** Return one count.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | O(n) | Scan the first k characters and update with two constant-time tests per slide. Can stop at the upper bound k. |
| Auxiliary Space | O(1) | Store the current and maximum vowel counts. |
| Output Space | O(1) | Return one count. |

## 11. Quick Revision Notes

- Pattern is a fixed window. Every vowel contributes one and k is the maximum possible answer.
- Time O(n). Auxiliary space O(1).
- Subtract the old left and add the new right.

## 12. References

- [LeetCode 1456 — Maximum Number of Vowels in a Substring of Given Length](https://leetcode.com/problems/maximum-number-of-vowels-in-a-substring-of-given-length/description/)
