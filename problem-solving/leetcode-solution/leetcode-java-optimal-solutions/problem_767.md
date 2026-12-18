# LeetCode 767 — Reorganize String

## 1. Problem Statement

Rearrange all characters of the input string so that adjacent positions contain different letters. Return any such permutation, or the empty string if none exists. The input string is preserved.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 767 |
| Difficulty | Medium |
| Primary Pattern | Greedy Algorithms |
| Supporting Patterns | Frequency counting; alternating positions |
| Data Structures | Primitive frequency array and character output buffer |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/reorganize-string/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `"aab"` | `"aba"` | One b separates the two copies of a. |
| `"aaab"` | `""` | One non-a letter cannot separate three copies of a. |

### Constraints

- `1 <= s.length() <= 500`, and all characters are lowercase English letters.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

The most common letter determines feasibility. At most the ceiling of half the positions can hold copies of one letter without adjacency. Fill even positions with that letter first, then finish all even slots and continue at odd positions.

### 2.2 Pattern Recognition

The constraint is adjacency, and feasibility depends on a frequency maximum. A bounded alphabet makes the strongest constraint cheap to find.

### 2.3 Optimal Strategy

Count frequencies and pick the lowest letter among maxima by scanning in alphabetical order. Reject if its count exceeds the even slot count. Place the maximum in consecutive even slots, then fill the remaining positions in the index order 0,2,4,…,1,3,5,…, placing each other letter as one block in that order.

### 2.4 Why This Approach?

A frequency table and two parity runs produce a valid arrangement in linear time. The count guard identifies exactly the impossible cases.

## 3. Interview Explanation

The toughest letter to place is the one with the largest frequency. If it appears f times, I need at least f minus one other characters between its copies, so f cannot exceed the number of even positions. When the condition holds, I'll put the most frequent letter into even indices first. Then I'll continue placing the other letters one character group at a time, finishing the even positions before wrapping to the odd ones. Within either parity, identical letters are separated by a slot. The only subtle case is a letter that straddles the wrap. It has fewer copies than the number of even positions, which keeps its odd block away from its even block. This takes linear work and a buffer for the result.

## 4. Step-by-Step Algorithm

1. Count each of the 26 letters, then scan the counts for their maximum.
2. Compute the number of even slots and return the empty string if the maximum is larger.
3. Write the most frequent letter at successive even indices, then clear its remaining count.
4. Walk the alphabet and write every remaining copy at the current index. If the index is outside the buffer, wrap it to 1 before the next write.
5. Return the string made from the populated array.

## 5. Optimal Java Solution

```java
class Solution {
    public String reorganizeString(String s) {
        int n = s.length();
        int[] frequency = new int[26];
        for (int i = 0; i < n; i++) {
            frequency[s.charAt(i) - 'a']++;
        }

        int largest = 0;
        for (int letter = 1; letter < frequency.length; letter++) {
            if (frequency[letter] > frequency[largest]) {
                largest = letter;
            }
        }
        if (frequency[largest] > (n + 1) / 2) {
            return "";
        }

        char[] result = new char[n];
        int index = 0;
        for (int copies = 0; copies < frequency[largest]; copies++) {
            result[index] = (char) ('a' + largest);
            index += 2;
        }
        frequency[largest] = 0;

        for (int letter = 0; letter < frequency.length; letter++) {
            for (int copies = 0; copies < frequency[letter]; copies++) {
                if (index >= n) {
                    index = 1;
                }
                result[index] = (char) ('a' + letter);
                index += 2;
            }
        }
        return new String(result);
    }
}
```

### Code Explanation

`index` advances by 2 on every write and wraps only after all even slots are consumed. Ties for the maximum are deterministic because the maximum scan updates only on strict increase.

## 6. Detailed Dry Run

### 6.1 Input

`s = "aaabbcc"`.

### 6.2 Initial State

Counts a=3, b=2, c=2. Choose a. The board has four even slots and the output buffer starts empty.

### 6.3 Execution Trace

| Letter | Slots assigned | Index afterward | Partial buffer |
| --- | --- | --- | --- |
| a | 0, 2, 4 | 6 | `a?a?a??` |
| b | 6, then 1 after wrap | 3 | `aba?a?b` |
| c | 3, 5 | 7 | `abacacb` |

### 6.4 Final State and Output

Return `"abacacb"`. It has the same counts and no neighboring letters agree.

## 7. Correctness Reasoning

If the largest frequency f exceeds ceil(n/2), there are fewer than f−1 separators, making any arrangement impossible. Otherwise the first letter fits exclusively in even slots. Every other letter occupies a single block in parity order. Two positions of that letter within one parity cannot be adjacent. If its block crosses the wrap, let e be its first even index. It uses ceil(n/2)−e/2 even slots. To reach an odd index adjacent to its first even position, it needs at least e/2 odd slots, giving at least ceil(n/2) copies. Such a frequency would force the first letter to occupy all even slots. Then no other letter can cross from even to odd. Therefore the construction has no equal neighbors.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| One letter | `"z"` | `"z"` | Always feasible. |
| Impossible | `"aaab"` | `""` | Largest count is above the separation limit. |
| Even tie | `"aaabbb"` | `"ababab"` with this traversal | Both maxima occupy distinct parities. |
| Parity wrap | `"aaabbcc"` | Any valid rearrangement, such as `"abacacb"` | A letter can occupy both parities safely. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

The hardest character is the most repeated one, and every copy except one requires a separator.

### 9.2 Problem-Solving Mental Model

First obtain a necessary frequency bound, then design a placement that attains it.

### 9.3 Key Insight to Remember

Use every other index for the largest group before placing any other group.

### 9.4 Common Mistakes and Pitfalls

Placing an arbitrary letter first can break the wrap proof. Failing to reset the used frequency adds duplicate characters.

### 9.5 Interviewer Expectations

Show both necessity and sufficiency of the frequency limit, including the parity-wrap case.

### 9.6 Pattern Transfer

When scheduling identical jobs with a separation constraint, the largest multiplicity similarly limits feasibility.

### 9.7 Memory Hook

Seat the most frequent letter in every other slot first.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**Θ(n + A) worst case.** Count n characters, find a maximum over alphabet size A, and place all n characters once. A is fixed at 26.

### 10.2 Space Complexity

**O(n + A) auxiliary.** The builder is a char array of length n, separate from the immutable returned string, plus A counts. **O(n) when feasible output.** The result contains n characters. Failure returns the empty string.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | Θ(n + A) worst case | Count n characters, find a maximum over alphabet size A, and place all n characters once. A is fixed at 26. |
| Auxiliary Space | O(n + A) | The builder is a char array of length n, separate from the immutable returned string, plus A counts. |
| Output Space | O(n) when feasible | The result contains n characters. Failure returns the empty string. |

## 11. Quick Revision Notes

- Pattern and state — largest frequency first, followed by even-then-odd writes.
- Invariant — each letter occupies a contiguous block in parity order.
- Boundary — largest frequency may equal ceil(n/2).
- Pitfall — justify any block that crosses the parity wrap.
- Time Θ(n + A) worst case. Auxiliary space O(n + A).
- Seat the most frequent letter in every other slot first.

## 12. References

- [LeetCode 767 — Reorganize String](https://leetcode.com/problems/reorganize-string/description/)
