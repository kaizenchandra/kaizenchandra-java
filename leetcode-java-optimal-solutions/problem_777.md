# LeetCode 777 — Swap Adjacent in LR String

## 1. Problem Statement

Both strings consist of L, R, and X. A move swaps XL to LX or RX to XR. Determine whether a sequence of zero or more moves transforms start into result.

### Problem Information

| Attribute | Details |
| --- | --- |
| LeetCode Number | 777 |
| Difficulty | Medium |
| Primary Pattern | Two Pointers |
| Supporting Patterns | Order preservation, directional invariants |
| Data Structures | Input strings |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/swap-adjacent-in-lr-string/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| start = "RXXL", result = "XRLX" | true | R can move right one step and L can move left one step. |
| start = "LX", result = "XL" | false | This change would move an L rightward. |

### Constraints

- 1 ≤ start.length = result.length ≤ 10,000.
- The alphabet contains only L, R, and X. The length supports matching pieces in a single scan.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

X is an empty position. Each move sends an L to the left or an R to the right and can never exchange two non-X pieces. Therefore the two strings must have the same piece sequence and all matched pieces must satisfy their displacement rules.

### 2.2 Pattern Recognition

The moves are adjacent and directional. When a move swaps only with an empty cell, the order of the remaining tokens is invariant even when their indices change.

### 2.3 Optimal Strategy

Use one pointer per string. Skip X independently, then compare the next pieces. Require matching types, a target index no greater than the source for L, and a target index no less than the source for R. Finish when both strings have no remaining pieces.

### 2.4 Why This Approach?

Order and direction tests capture all constraints, so enumerating intermediate strings is unnecessary. The matched occurrences are identified without building filtered copies.

## 3. Interview Explanation

I would treat each X as an empty slot. The legal moves let L slide left and R slide right, and two pieces can never swap past one another. This means both strings must contain the same sequence after ignoring X. I can check that with two pointers, and at the same time compare the original and target indices for each matched piece. I reject an L that would move right or an R that would move left. These checks are sufficient because I can move the L pieces into place from left to right, then move the R pieces from right to left. That order clears the pieces that could otherwise block each move. The implementation only checks these conditions in a single pass using constant space.

## 4. Step-by-Step Algorithm

1. Set a source and target pointer to zero.
2. Advance each independently until it reaches a non-X character or its string ends.
3. If either scan is exhausted, return whether both are exhausted.
4. Reject unequal characters, an L with target index greater than source, or an R with target index less than source.
5. Advance both pointers and repeat.

## 5. Optimal Java Solution

```java
class Solution {
    public boolean canTransform(String start, String result) {
        int n = start.length();
        int source = 0;
        int target = 0;
        while (true) {
            while (source < n && start.charAt(source) == 'X') {
                source++;
            }
            while (target < n && result.charAt(target) == 'X') {
                target++;
            }
            if (source == n || target == n) {
                return source == n && target == n;
            }
            char piece = start.charAt(source);
            if (piece != result.charAt(target)
                    || (piece == 'L' && target > source)
                    || (piece == 'R' && target < source)) {
                return false;
            }
            source++;
            target++;
        }
    }
}
```

### Code Explanation

The source and target indices remain coordinates in the original strings. A joint exhaustion test detects a leftover piece even if all previous matches were legal.

## 6. Detailed Dry Run

### 6.1 Input

start = "RXXL", result = "XRLX".

### 6.2 Initial State

The two pointers start at source 0 and target 0.

### 6.3 Execution Trace

| Matched piece | Source index after skipping X | Target index after skipping X | Check |
| --- | --- | --- | --- |
| R | 0 | 1 | 1 ≥ 0 passes |
| L | 3 | 2 | 2 ≤ 3 passes |
| End | 4 | 4 | Both exhausted |

### 6.4 Final State and Output

Return true. A legal sequence is RXXL → XRXL → XRLX.

## 7. Correctness Reasoning

Each move preserves the non-X order and obeys the matching piece's allowed direction, so every rejected pair is impossible. For sufficiency, take L pieces from left to right. On the path from its original index to its target, every earlier L is already placed strictly to its left, and every earlier R starts no farther right than its own target, which is strictly left of the current target. Later pieces are still to the right of the current L. Hence each L can move into place. Then take R pieces from right to left. Every later piece is already at a target strictly to the right of the current R's target, and every earlier piece stays to its left. The current R can therefore reach its target. The final piece indices determine the entire string.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| All empty | "XXX" to "XXX" | true | Both scans exhaust their strings. |
| Wrong direction | "LX" to "XL" | false | L cannot go right. |
| Different order | "LR" to "RL" | false | Pieces cannot cross. |
| Leftover piece | "X" to "R" | false | One pointer exhausts first. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Directional moves into blanks preserve the relative order of the movable pieces.

### 9.2 Problem-Solving Mental Model

Separate what remains invariant from what can change monotonically. Then prove a conflict-free schedule exists whenever the final constraints hold.

### 9.3 Key Insight to Remember

Match by non-X order and compare actual indices to enforce direction.

### 9.4 Common Mistakes and Pitfalls

Skip blanks independently and use the original coordinates for direction. Exhaust both strings before returning true.

### 9.5 Interviewer Expectations

Explain sufficiency with an ordering of legal moves, in addition to identifying necessary invariants.

### 9.6 Pattern Transfer

Directional piece transformations often reduce to equality of filtered token order plus a bound on each token's final position.

### 9.7 Memory Hook

Pieces never cross, L goes left, and R goes right.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**O(n) worst case.** Both pointers advance monotonically through their n positions.

### 10.2 Space Complexity

**O(1) auxiliary.** Keep only indices and the matched character. **O(1) output.** Return whether the transformation exists.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
| --- | --- | --- |
| Time Complexity | O(n) worst case | Both pointers advance monotonically through their n positions. |
| Auxiliary Space | O(1) | Keep only indices and the matched character. |
| Output Space | O(1) | Return whether the transformation exists. |

## 11. Quick Revision Notes

- Pattern: compare corresponding non-X tokens with two pointers.
- Reject a direction violation or an unmatched token.
- L moves can be scheduled left to right, followed by R moves right to left.
- O(n) worst case time, O(1) auxiliary space.
- Pieces never cross, L goes left, and R goes right.

## 12. References

- [LeetCode 777 — Swap Adjacent in LR String](https://leetcode.com/problems/swap-adjacent-in-lr-string/description/)
