# LeetCode 344 — Reverse String

## 1. Problem Statement

Reverse the characters in the supplied character array in place. The method returns no value and must use constant extra memory.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 344 |
| Difficulty | Easy |
| Primary Pattern | Two Pointers |
| Supporting Patterns | In-place symmetric swaps |
| Data Structures | Character array and scalar indices |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/reverse-string/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `['h','e','l','l','o']` | `['o','l','l','e','h']` | The central l stays in place. |
| `['a','b']` | `['b','a']` | One swap suffices. |

### Constraints

- The array contains between 1 and 100,000 printable ASCII characters.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

Reversal sends index i to n−1−i, and those index pairs are disjoint.

### 2.2 Pattern Recognition

The task asks for a symmetric in-place permutation. Opposite endpoints of the remaining unfixed range give the next pair.

### 2.3 Optimal Strategy

Start at both ends, swap their values, and move both pointers inward until they meet or cross.

### 2.4 Why This Approach?

Each position moves directly to its final destination. No new array, builder, or recursion is needed.

## 3. Interview Explanation

The character at position i has to move to position n minus one minus i. Those moves are paired: the character at the destination also needs to move back to i. I can achieve both with one swap. I’ll start one pointer at each end, exchange those characters using a temporary, and move both pointers inward. After each swap the two outside positions are final, so I won’t touch them again. If the pointers meet, the middle character is already at its own destination. If they cross, every pair has been processed. This takes linear time and constant extra memory, and it modifies the given array directly as required.

## 4. Step-by-Step Algorithm

1. Set left to zero and right to the final index.
2. While left is below right, save the left value, copy right to left, and place the saved value on the right.
3. Increment left and decrement right after each swap. Stop when there is no pair left.

## 5. Optimal Java Solution

```java
class Solution {
    public void reverseString(char[] s) {
        int left = 0;
        int right = s.length - 1;
        while (left < right) {
            char saved = s[left];
            s[left++] = s[right];
            s[right--] = saved;
        }
    }
}
```

### Code Explanation

The temporary saves a value that would otherwise be overwritten. The strict loop condition leaves an odd-length middle untouched.

## 6. Detailed Dry Run

### 6.1 Input

`s=['h','e','l','l','o']`.

### 6.2 Initial State

Left 0 and right 4.

### 6.3 Execution Trace

| Pair swapped | Array after | Next pointers |
| --- | --- | --- |
| 0,4 | [o,e,l,l,h] | 1,3 |
| 1,3 | [o,l,l,e,h] | 2,2 |

### 6.4 Final State and Output

The same array becomes `['o','l','l','e','h']`.

## 7. Correctness Reasoning

Before each step, positions outside the current interval already contain their original mirrored counterparts. The endpoints still contain their original values because neither has been touched yet. Swapping them places both correctly and shrinking preserves the invariant. At termination no unfixed pair remains; a possible middle maps to itself. Therefore the entire array is reversed.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| One character | `['A']` | `['A']` | Loop does not run. |
| Even length | `['a','b','c','d']` | `['d','c','b','a']` | Pointers cross after both swaps. |
| Printable symbols | `['!', ' ']` | `[' ', '!']` | No letter assumptions. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Every element has a symmetric destination and storage must remain in place.

### 9.2 Problem-Solving Mental Model

Finalize two mirror positions simultaneously and maintain a shrinking unfixed interval.

### 9.3 Key Insight to Remember

Reversal is a set of independent two-position exchanges.

### 9.4 Common Mistakes and Pitfalls

Moving only one pointer can swap a finalized element again. Returning a new array does not satisfy the in-place method contract.

### 9.5 Interviewer Expectations

Explain the odd middle case and show constant scratch storage.

### 9.6 Pattern Transfer

LeetCode 189 — Rotate Array uses the same interval reversal primitive to accomplish a rotation.

### 9.7 Memory Hook

Swap the ends, then close in on the middle.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**Θ(n) worst case.** Swap each of floor(n/2) mirrored pairs once.

### 10.2 Space Complexity

**O(1) auxiliary.** Use two indices and one temporary character. **O(1) additional output.** The caller's array holds the reversed result.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | Θ(n) worst case | Swap each of floor(n/2) mirrored pairs once. |
| Auxiliary Space | O(1) | Use two indices and one temporary character. |
| Output Space | O(1) additional | The caller's array holds the reversed result. |

## 11. Quick Revision Notes

- Pattern — symmetric two-pointer swaps.
- Invariant — everything outside the active interval is final.
- Boundary — the middle of an odd-length input is unchanged.
- Pitfall — save one character before overwriting it.
- Time Θ(n) worst case. Auxiliary space O(1).
- Swap the ends, then close in on the middle.

## 12. References

- [LeetCode 344 — Reverse String](https://leetcode.com/problems/reverse-string/description/)
