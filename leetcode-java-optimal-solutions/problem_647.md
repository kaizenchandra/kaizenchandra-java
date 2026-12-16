# LeetCode 647 — Palindromic Substrings

## 1. Problem Statement

Count all palindromic substrings in a nonempty string. Count occurrences by index range, so the same palindrome spelling at different positions counts separately.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 647 |
| Difficulty | Medium |
| Primary Pattern | Manacher's Algorithm |
| Supporting Patterns | Palindrome centers, mirrored reuse |
| Data Structures | Reusable radius array |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/palindromic-substrings/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `"abc"` | `3` | Only the three single characters. |
| `"aaa"` | `6` | Three singles, two pairs, and one length-three occurrence. |

### Constraints

- `1 ≤ s.length ≤ 1000`. Input contains lowercase English letters. At most n(n+1)/2 substrings exist.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

Every palindrome has one center and radius. Inside a known palindrome, symmetry gives a reusable minimum radius at a new center from the reflected earlier center.

### 2.2 Pattern Recognition

Counting palindromes around all centers repeats comparisons on symmetric runs. Manacher's algorithm eliminates the repeated inner expansions.

### 2.3 Optimal Strategy

Run one Manacher pass for odd centers and one for even gaps. Keep the palindrome interval with the largest right endpoint so far. Start a new radius from its clipped mirror value when inside that interval, expand as needed, and add the final radius.

### 2.4 Why This Approach?

Each radius contributes one palindrome for each valid smaller radius at that center. Mirroring avoids quadratic work on repeated characters and both parities reuse one buffer.

## 3. Interview Explanation

I would count palindromes by their centers. An odd palindrome is centered on a character, and an even one is centered between characters. If I expand every center independently, long repeated runs may do the same comparisons many times. Instead, for one parity at a time, I keep the palindrome that extends farthest right. At a new center inside that interval, the reflected center gives me a radius I already know, clipped to the current boundary. I only compare characters from there onward. The final radius tells me how many palindromes this center contributes. I add both odd and even passes. Each successful comparison beyond a known boundary extends it, which bounds the total work by linear time. The radius array takes linear space.

## 4. Step-by-Step Algorithm

1. Allocate one radius array and run the helper with gap zero for odd centers and gap one for even gaps.
2. For each center inside the current rightmost interval, initialize from its mirror clipped at the right boundary. Otherwise start from the parity's base radius.
3. Expand while endpoint indices are in bounds and match.
4. Store the radius and add it to the total. Update the rightmost interval if necessary.
5. Reuse the array for the second parity and return both totals added together.

## 5. Optimal Java Solution

```java
class Solution {
    public int countSubstrings(String s) {
        int[] radius = new int[s.length()];
        return count(s, radius, 0) + count(s, radius, 1);
    }

    private int count(String s, int[] radius, int gap) {
        int left = 0;
        int right = -1;
        int total = 0;
        for (int center = 0; center < s.length(); center++) {
            int size = 1 - gap;
            if (center <= right) {
                int mirror = left + right - center + gap;
                size = Math.min(radius[mirror], right - center + 1);
            }
            while (center - size - gap >= 0 && center + size < s.length()
                    && s.charAt(center - size - gap) == s.charAt(center + size)) {
                size++;
            }
            radius[center] = size;
            total += size;
            if (center + size - 1 > right) {
                left = center - size + 1 - gap;
                right = center + size - 1;
            }
        }
        return total;
    }
}
```

### Code Explanation

Gap one places a center immediately before index i, so left expansion uses `i-k-1`. The mirror read always refers to an earlier center in the current pass, so prior-pass entries do not affect even expansion.

## 6. Detailed Dry Run

### 6.1 Input

`s="abba"`.

### 6.2 Initial State

Each pass starts with an empty palindrome interval and count zero.

```mermaid
flowchart LR
    A["Known even palindrome abba"] --> B["Center gap before index 2"]
    B --> C["Radius 1 contributes bb"]
    B --> D["Radius 2 contributes abba"]
```

### 6.3 Execution Trace

| Parity | Center indices | Radii in order | Contribution |
| --- | --- | --- | --- |
| Odd | 0,1,2,3 | [1,1,1,1] | 4 single letters |
| Even | 0,1 | [0,0] | 0 |
| Even | 2 | 2 | bb and abba |
| Even | 3 | 0, mirror radius from center 1 | 0 |

### 6.4 Final State and Output

Return 6.

## 7. Correctness Reasoning

Within a known palindromic interval, reflecting matching character pairs from the mirror center certifies the clipped starting radius. If a mirror's next mismatch lies inside the interval, it also reflects, so the new center cannot expand before the right boundary. Otherwise expansion starts at the boundary. Direct tests extend to the exact maximum radius or stop at the first mismatch. Every occurrence has exactly one center and one radius, and a maximal radius contributes all shorter radii of that parity. Therefore summing radii counts every occurrence once.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Singleton | `"a"` | `1` | Odd only. |
| All equal | `"aaa"` | `6` | Both parities contribute. |
| Even palindrome | `"abba"` | `6` | The even gap reaches radius two. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Repeated center expansion can reuse mirrored radii within the farthest-reaching palindrome.

### 9.2 Problem-Solving Mental Model

Separate parity and determine which part of the current expansion is known by symmetry.

### 9.3 Key Insight to Remember

Mirrored radius is guaranteed only while inside the current right boundary.

### 9.4 Common Mistakes and Pitfalls

Adjust the mirror formula for even centers and count every radius, not just the longest substring.

### 9.5 Interviewer Expectations

Prove what the reflection guarantees and why comparisons beyond the maintained boundary are amortized linear.

### 9.6 Pattern Transfer

Longest Palindromic Substring (5) can use the same radii to select the single longest occurrence.

### 9.7 Memory Hook

Mirror what you know, then expand only at the boundary.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**O(n).** Two center scans perform at most O(n) successful outward comparisons beyond the maintained right boundary, plus O(n) failed tests.

### 10.2 Space Complexity

**O(n) auxiliary.** Reuse one radius array for odd and even passes. **O(1) output.** Return a single count.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | O(n) | Two center scans perform at most O(n) successful outward comparisons beyond the maintained right boundary, plus O(n) failed tests. |
| Auxiliary Space | O(n) | Reuse one radius array for odd and even passes. |
| Output Space | O(1) | Return a single count. |

## 11. Quick Revision Notes

- Pattern is Manacher for odd and even centers.
- Each radius contributes its count of nested palindromes.
- Time O(n). Auxiliary space O(n).
- Mirror what you know, then expand only at the boundary.

## 12. References

- [LeetCode 647 — Palindromic Substrings](https://leetcode.com/problems/palindromic-substrings/description/)
