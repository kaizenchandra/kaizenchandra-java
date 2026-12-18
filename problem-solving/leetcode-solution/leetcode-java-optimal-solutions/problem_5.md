# LeetCode 5 — Longest Palindromic Substring

## 1. Problem Statement

Return a longest contiguous substring of `s` that reads identically forward and backward. Any longest substring is valid in a tie. The original string is unchanged.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 5 |
| Difficulty | Medium |
| Primary Pattern | Manacher's Algorithm |
| Supporting Patterns | Mirror symmetry; center expansion |
| Data Structures | Primitive radius array |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/longest-palindromic-substring/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `"babad"` | `"bab"` | `"aba"` is another valid length-three answer. |
| `"cbbd"` | `"bb"` | An even-length palindrome is centered between its two b characters. |

### Constraints

- `1 <= s.length() <= 1000`.
- Every character is an English letter or a digit. Case and digit values are compared exactly.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

Inside a previously found palindrome, matching characters at mirrored positions imply that two mirror centers share some radius. Reuse that guarantee up to the right boundary, where new comparisons first become necessary.

### 2.2 Pattern Recognition

Longest palindromic substring suggests expansion around centers, with repeated work on highly symmetric inputs such as all-identical characters. Manacher's algorithm removes that repeated work by reusing a rightmost known palindrome.

### 2.3 Optimal Strategy

Use an implicit axis with gaps at even indices and characters at odd indices. Maintain the center of the palindrome reaching farthest right and its inclusive boundary. For each center, initialize from the clipped mirror radius if inside that boundary, then expand and update the right boundary and best result.

### 2.4 Why This Approach?

A shared axis handles odd and even palindromes in one pass. Reusing mirror radii makes the worst-case running time linear without allocating a second string for separators.

## 3. Interview Explanation

A palindrome has a center and radius, and I want to avoid rechecking the same symmetric characters for neighboring centers. I'll index the gaps between letters as centers too, so even and odd answers use the same loop. I keep the center and right edge of the palindrome that reaches farthest right so far. When I reach a center inside it, I can reflect that center to the left. Its previously computed radius is valid on my side up to the known right edge, so I start there and only expand if the next pair matches. I track the longest radius and translate its left boundary back to a substring index. That gives linear time, because successful new comparisons extend the right edge, and linear storage for the radii.

## 4. Step-by-Step Algorithm

1. Create a radius array of length `2 * s.length() + 1`; start with center, inclusive right boundary, and best center at zero.
2. Visit every transformed index in order. When it is inside the known right boundary, initialize its radius from its mirror, clipped to the distance from that boundary.
3. Try the next outward pair while both positions are in bounds. Even pairs represent matching gaps, and odd pairs compare source characters.
4. If the new right endpoint exceeds the recorded right boundary, save this center and endpoint.
5. Update the winning center when the radius is strictly larger. Convert the winning left endpoint by dividing by two and return the substring of length equal to the radius.

## 5. Optimal Java Solution

```java
class Solution {
    public String longestPalindrome(String s) {
        int length = 2 * s.length() + 1;
        int[] radius = new int[length];
        int center = 0;
        int right = 0;
        int bestCenter = 0;

        for (int i = 0; i < length; i++) {
            if (i < right) {
                int mirror = 2 * center - i;
                radius[i] = Math.min(radius[mirror], right - i);
            }

            int leftProbe = i - radius[i] - 1;
            int rightProbe = i + radius[i] + 1;
            // Even transformed positions are gaps between source characters.
            while (leftProbe >= 0 && rightProbe < length
                    && ((leftProbe % 2 == 0)
                        || s.charAt(leftProbe / 2) == s.charAt(rightProbe / 2))) {
                radius[i]++;
                leftProbe--;
                rightProbe++;
            }
            if (i + radius[i] > right) {
                center = i;
                right = i + radius[i];
            }
            if (radius[i] > radius[bestCenter]) {
                bestCenter = i;
            }
        }

        int start = (bestCenter - radius[bestCenter]) / 2;
        return s.substring(start, start + radius[bestCenter]);
    }
}
```

### Code Explanation

Opposite endpoints around a center have the same parity. The even endpoints are implicit gaps. Each maximal palindrome reaches gaps on both ends, so its radius on the doubled axis equals the original character count.

## 6. Detailed Dry Run

### 6.1 Input

`s = "aabaa"`, implicit positions `· a · a · b · a · a ·`.

### 6.2 Initial State

All radii 0, current center and right boundary 0, winning center 0.

### 6.3 Execution Trace

| Index | Mirror seed | Final radius | Center and right after | Best center and length |
| --- | --- | --- | --- | --- |
| 0 | 0 | 0 | 0, 0 | 0, 0 |
| 1 | 0 | 1 | 1, 2 | 1, 1 |
| 2 | 0 | 2 | 2, 4 | 2, 2 |
| 3 | 1 from 1 | 1 | 2, 4 | 2, 2 |
| 4 | 0 | 0 | 2, 4 | 2, 2 |
| 5 | 0 | 5 | 5, 10 | 5, 5 |
| 6 | 0 from 4 | 0 | 5, 10 | 5, 5 |
| 7 | 1 from 3 | 1 | 5, 10 | 5, 5 |
| 8 | 2 from 2 | 2 | 5, 10 | 5, 5 |
| 9 | 1 from 1 | 1 | 5, 10 | 5, 5 |
| 10 | 0 | 0 | 5, 10 | 5, 5 |

### 6.4 Final State and Output

The winning transformed bounds are 0 and 10, giving start 0 and length 5. The result is `"aabaa"`.

## 7. Correctness Reasoning

For a center inside the rightmost known palindrome, reflection makes both centers' neighborhoods identical up to the enclosing boundaries. The clipped mirror radius is therefore safe. If the mirror radius ends strictly before the clip, its following mismatch is also reflected and stops expansion. Otherwise the next pair reaches beyond the known right edge and must be checked directly. Centers outside the edge start with radius zero, which always holds. Expansion in each case reaches the exact maximum and the boundary update preserves its rightmost property. Taking the largest radius over all center and gap indices considers every palindrome.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Single letter | `"z"` | `"z"` | Odd center and boundary. |
| Even winner | `"cbbd"` | `"bb"` | Gap center. |
| All repeated | `"aaaa"` | `"aaaa"` | Tests clipping in densely overlapping palindromes. |
| Tie and case | `"aA"` | `"a"` | The implementation keeps the earliest winner, and case mismatch blocks length two. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Both character centers and gap centers are essential. Many overlapping palindromes motivate reusing known radii.

### 9.2 Problem-Solving Mental Model

At each center, decide how far you can guarantee symmetry before touching any unknown character pair.

### 9.3 Key Insight to Remember

The known right boundary clips the guarantee inherited from the mirror center.

### 9.4 Common Mistakes and Pitfalls

Using the mirror radius without clipping can claim unchecked pairs outside the enclosing palindrome. Mixing transformed positions with source indices shifts the extracted substring.

### 9.5 Interviewer Expectations

Explain the mirror reuse, both center parities, and why the successful expansion work is amortized linear.

### 9.6 Pattern Transfer

LeetCode 9 — Palindrome Number also compares mirrored halves. Manacher's radius representation is useful when downstream queries need the longest odd or even palindrome at many centers.

### 9.7 Memory Hook

Mirror inside the known palindrome and expand past its edge.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**O(n) worst case.** Visit 2n+1 transformed positions. Each successful match beyond the known right edge advances that edge, and each center costs at most one final failed comparison.

### 10.2 Space Complexity

**O(n) auxiliary.** One radius per transformed position. The transformed characters are represented by index parity. **O(p) worst case output.** The returned substring may copy p characters, where p is the winning palindrome length.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | O(n) worst case | Visit 2n+1 transformed positions. Each successful match beyond the known right edge advances that edge, and each center costs at most one final failed comparison. |
| Auxiliary Space | O(n) | One radius per transformed position. The transformed characters are represented by index parity. |
| Output Space | O(p) worst case | The returned substring may copy p characters, where p is the winning palindrome length. |

## 11. Quick Revision Notes

- Pattern and state — Manacher radii with the rightmost known palindrome.
- Invariant — each finished radius is exact, and the saved edge is farthest right.
- Boundary — gap centers cover even palindromes.
- Pitfall — clip the mirrored guarantee to the known edge.
- Time O(n) worst case. Auxiliary space O(n).
- Mirror inside the known palindrome and expand past its edge.

## 12. References

- [LeetCode 5 — Longest Palindromic Substring](https://leetcode.com/problems/longest-palindromic-substring/description/)
- [Manacher's algorithm and palindrome radii](https://cp-algorithms.com/string/manacher.html)
