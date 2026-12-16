# LeetCode 680 — Valid Palindrome II

## 1. Problem Statement

Return whether a lowercase string can become a palindrome after deleting zero or one character. Characters that remain keep their order. The original string is unchanged.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 680 |
| Difficulty | Easy |
| Primary Pattern | Two Pointers |
| Supporting Patterns | One-deletion branching |
| Data Structures | String and scalar indices |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/valid-palindrome-ii/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `"abca"` | `true` | Deleting b leaves aca. |
| `"abc"` | `false` | No one deletion leaves two matching characters. |

### Constraints

- `1 <= s.length() <= 100,000`.
- All characters are lowercase English letters.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

When the first unequal pair appears, a palindrome must repair that mismatch using the sole deletion. There is always a successful repair by dropping one of those two positions whenever any repair exists.

### 2.2 Pattern Recognition

A palindrome check supplies inward pointers. The one-deletion allowance introduces a branch only at the first mismatch, followed by ordinary verification.

### 2.3 Optimal Strategy

Skip all already-matching outer pairs. For the first mismatch, test the interval obtained by excluding its left character or excluding its right character.

### 2.4 Why This Approach?

The deletion budget creates exactly two candidate intervals at one point. It never requires trying every index or making any string copy.

## 3. Interview Explanation

I'll compare characters from both ends, as I would for a normal palindrome. As long as they match I can move inward without using my deletion. The first time they differ, I have one decision to make: drop the left character or drop the right character. A successful repair has to eliminate that conflict. Matching outer pairs can be kept, so I just run a standard palindrome check on each of the two remaining intervals. Those checks have no deletions available. If either one succeeds the answer is true, and if my original scan never sees a mismatch it is also true. The scans spend linear time overall and only use a handful of indices.

## 4. Step-by-Step Algorithm

1. Set the pointers to the first and last characters.
2. Compare the ends while left is below right. On a match move both inward.
3. At the first mismatch, test `[left+1,right]` and, if needed, `[left,right-1]` using an ordinary palindrome check.
4. Return whether either test passes, or true if the original pointers meet or cross without a mismatch.

## 5. Optimal Java Solution

```java
class Solution {
    public boolean validPalindrome(String s) {
        int left = 0;
        int right = s.length() - 1;
        while (left < right) {
            if (s.charAt(left) != s.charAt(right)) {
                return palindrome(s, left + 1, right) || palindrome(s, left, right - 1);
            }
            left++;
            right--;
        }
        return true;
    }

    private boolean palindrome(String s, int left, int right) {
        while (left < right) {
            if (s.charAt(left++) != s.charAt(right--)) {
                return false;
            }
        }
        return true;
    }
}
```

### Code Explanation

The helper's bounds are inclusive. Both calls use the same original string and pass no remaining deletion allowance.

## 6. Detailed Dry Run

### 6.1 Input

`s = "abcbba"`.

### 6.2 Initial State

Left 0 and right 5, deletion unused.

### 6.3 Execution Trace

| Phase | Bounds | Characters or string | Decision |
| --- | --- | --- | --- |
| Outer | 0, 5 | a, a | Move inward. |
| Outer | 1, 4 | b, b | Move inward. |
| Outer | 2, 3 | c, b | Mismatch. Try dropping index 2. |
| Helper | 3, 3 | b | Single character succeeds. |

### 6.4 Final State and Output

Return true because deleting the c at index 2 gives `"abbba"`.

## 7. Correctness Reasoning

When outer characters match, if a successful deletion is internal it can be applied to the interior while preserving those characters. If deleting one of the equal outer characters works, the remaining endpoint on the opposite side must be matched by its neighbor on the deleted side. Deleting that neighbor instead restores the original equal outer pair and leaves the same inner palindrome. Thus stripping equal outer pairs preserves feasibility. At the first unequal pair, an interior-only deletion leaves unequal endpoints, so either endpoint must be deleted. The two plain checks exactly cover those choices.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Already valid | `"aba"` | `true` | No deletion required. |
| Remove right | `"eeeed"` | `true` | First attempted removal may fail. |
| Impossible | `"abc"` | `false` | Neither endpoint removal works. |
| Two different letters | `"ab"` | `true` | Either deletion leaves one character. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

The deletion budget is one, and mirrored matching can isolate the only branching point.

### 9.2 Problem-Solving Mental Model

Keep already matching ends. At the first mismatch, spend the only deletion and verify each surviving interval.

### 9.3 Key Insight to Remember

A mismatch forces one of two endpoint removals in the unresolved segment.

### 9.4 Common Mistakes and Pitfalls

A greedy single deletion direction may lose the valid answer. Giving the helper another deletion wrongly accepts strings needing two.

### 9.5 Interviewer Expectations

Justify the matching-end simplification and bound the two complete checks.

### 9.6 Pattern Transfer

LeetCode 125 — Valid Palindrome uses the underlying paired comparison with a different character-skipping rule.

### 9.7 Memory Hook

Match inward, then try either side of the first conflict.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**O(n) worst case.** A single outer scan finds the first mismatch and at most two linear palindrome checks scan its remaining interior.

### 10.2 Space Complexity

**O(1) auxiliary.** All scans use scalar bounds and share the input. **O(1) output.** Return a boolean.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | O(n) worst case | A single outer scan finds the first mismatch and at most two linear palindrome checks scan its remaining interior. |
| Auxiliary Space | O(1) | All scans use scalar bounds and share the input. |
| Output Space | O(1) | Return a boolean. |

## 11. Quick Revision Notes

- Pattern and state — two pointers and at most two plain palindrome checks.
- Invariant — matching outer pairs can survive some valid repair whenever one exists.
- Boundary — a length-one remainder always passes.
- Pitfall — the helper must allow no further deletions.
- Time O(n) worst case. Auxiliary space O(1).
- Match inward, then try either side of the first conflict.

## 12. References

- [LeetCode 680 — Valid Palindrome II](https://leetcode.com/problems/valid-palindrome-ii/description/)
