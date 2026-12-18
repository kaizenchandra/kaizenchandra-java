# LeetCode 791 — Custom Sort String

## 1. Problem Statement

Return a permutation of s in which letters appearing in order have the relative ranking defined by order. Characters not listed in order may appear anywhere. Preserve all character counts and leave inputs unchanged.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 791 |
| Difficulty | Medium |
| Primary Pattern | Frequency Counting |
| Supporting Patterns | Ordered bucket emission |
| Data Structures | Primitive count array and output buffer |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/custom-sort-string/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `order="cba", s="abcd"` | `"cbad"` | c precedes b and a, while d is unrestricted. |
| `order="bcafg", s="abcd"` | `"bcad"` | Ranked letters f and g add nothing. |

### Constraints

- `1 <= order.length() <= 26`, `1 <= s.length() <= 200`.
- Both inputs use lowercase English letters, and order's letters are unique.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

A ranking applies to a whole bucket of equal letters. For each ranked letter, output all of its copies before moving to the next one.

### 2.2 Pattern Recognition

A small fixed alphabet and an explicit rank order give counting sort with a custom bucket traversal order.

### 2.3 Optimal Strategy

Count the source. Emit and clear each ranked bucket in order, then append the unranked buckets alphabetically.

### 2.4 Why This Approach?

Counting avoids comparing pairs of characters or allocating boxed values. A fixed-size output buffer holds the exact required length.

## 3. Interview Explanation

I’ll count occurrences of each lowercase letter in the source. Then I’ll read the ranking string from left to right. For each ranked letter I write its entire bucket, since every copy has the same rank and needs to precede the following ranked letters. I clear that count once I’m done. After the ranking pass, the remaining counts represent only letters with no position restriction, so I can append them in alphabet order. The output has the same length as the source, which lets me allocate its buffer once. This takes linear time in the source plus the rank traversal and a fixed-size scan of twenty-six letters.

## 4. Step-by-Step Algorithm

1. Populate a 26-slot frequency array and allocate a result buffer of the source length.
2. For each ranked letter, fill its entire output range, clear the count, and advance write.
3. Visit leftover buckets in alphabet order and fill the corresponding ranges.
4. Construct a string from the buffer and return it.

## 5. Optimal Java Solution

```java
import java.util.Arrays;

class Solution {
    public String customSortString(String order, String s) {
        int[] count = new int[26];
        for (int i = 0; i < s.length(); i++) {
            count[s.charAt(i) - 'a']++;
        }

        char[] result = new char[s.length()];
        int write = 0;
        for (int i = 0; i < order.length(); i++) {
            char letter = order.charAt(i);
            int index = letter - 'a';
            int end = write + count[index];
            Arrays.fill(result, write, end, letter);
            write = end;
            count[index] = 0;
        }
        for (int i = 0; i < count.length; i++) {
            int end = write + count[i];
            Arrays.fill(result, write, end, (char) ('a' + i));
            write = end;
        }
        return new String(result);
    }
}
```

### Code Explanation

The fill end is exclusive. When a bucket has zero copies, the write position stays unchanged.

## 6. Detailed Dry Run

### 6.1 Input

`order="cba", s="daabbccz"`.

### 6.2 Initial State

Counts a=2, b=2, c=2, d=1, z=1 and write=0.

### 6.3 Execution Trace

| Bucket | Copies | Output prefix | Next write |
| --- | --- | --- | --- |
| c | 2 | cc | 2 |
| b | 2 | ccbb | 4 |
| a | 2 | ccbbaa | 6 |
| d | 1 | ccbbaad | 7 |
| z | 1 | ccbbaadz | 8 |

### 6.4 Final State and Output

Return `"ccbbaadz"`. The ranked groups precede each other as requested.

## 7. Correctness Reasoning

The table initially holds exactly the frequencies of s. In the first pass, each ranked letter is emitted exactly once as a block of its original multiplicity, with blocks ordered by order. Clearing those counts prevents reuse. The remaining counts are precisely the unranked letters, and their emitted order is unrestricted. Thus the result has exactly the original characters and meets every ranking constraint.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| No ranked match | `"x","cba"` | `"abc"` in this implementation | All letters are free. |
| Duplicates | `"ba","aabb"` | `"bbaa"` | Every copy survives. |
| Singleton | `"a","a"` | `"a"` | One output slot. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Alphabet indices provide a compact bucket space even though their rank order changes.

### 9.2 Problem-Solving Mental Model

Derive the order of buckets first, then emit the known multiplicities.

### 9.3 Key Insight to Remember

All copies of any ranked letter can be emitted together.

### 9.4 Common Mistakes and Pitfalls

Writing one copy per rank loses duplicates. Forgetting to clear processed buckets duplicates them.

### 9.5 Interviewer Expectations

Account for unrestricted letters and separate staging space from returned space.

### 9.6 Pattern Transfer

LeetCode 347 — Top K Frequent Elements also counts first before applying an ordering criterion.

### 9.7 Memory Hook

Count the source, emit ranked buckets, then add leftovers.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**Θ(n+r+A) worst case.** Count and write n source characters, scan r ranking letters, and walk alphabet size A=26.

### 10.2 Space Complexity

**O(n+A) auxiliary.** One n-character staging array and A counts. **Θ(n) output.** The immutable result contains n characters.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | Θ(n+r+A) worst case | Count and write n source characters, scan r ranking letters, and walk alphabet size A=26. |
| Auxiliary Space | O(n+A) | One n-character staging array and A counts. |
| Output Space | Θ(n) | The immutable result contains n characters. |

## 11. Quick Revision Notes

- Pattern and state — custom counting sort.
- Invariant — each cleared bucket was fully written.
- Boundary — a ranking may include absent letters.
- Pitfall — clear emitted counts before processing leftovers.
- Time Θ(n+r+A) worst case. Auxiliary space O(n+A).
- Count the source, emit ranked buckets, then add leftovers.

## 12. References

- [LeetCode 791 — Custom Sort String](https://leetcode.com/problems/custom-sort-string/description/)
- [Oracle Java 21 Arrays documentation](https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/util/Arrays.html)
