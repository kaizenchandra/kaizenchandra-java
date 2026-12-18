# LeetCode 1027 — Longest Arithmetic Subsequence

## 1. Problem Statement

Return the length of the longest subsequence of nums whose adjacent differences are constant. The subsequence preserves input order and need not be contiguous. Negative differences and zero differences are allowed. The array stays unchanged.

### Problem Information

| Attribute | Details |
| --- | --- |
| LeetCode Number | 1027 |
| Difficulty | Medium |
| Primary Pattern | Dynamic Programming |
| Supporting Patterns | Value-domain compression, common difference |
| Data Structures | Primitive DP rows with distinct-value tracking |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/longest-arithmetic-subsequence/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| [9,4,7,2,10] | 3 | The values 4,7,10 form a valid increasing subsequence. |
| [20,1,15,3,10,5,8] | 4 | The values 20,15,10,5 have difference −5. |

### Constraints

- 2 ≤ nums.length ≤ 1500 and 0 ≤ nums[i] ≤ 500.
- The possible differences range from −500 through 500. Every solution length fits a short.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

When a prefix has several subsequences ending at the same value with the same difference, only the longest matters to future entries. They all need the same next value.

### 2.2 Pattern Recognition

The state needs a common difference and a final value. The small value domain lets the algorithm group earlier occurrences instead of comparing every pair of indices.

### 2.3 Optimal Strategy

Scan in order. For each current value x, try every distinct previously seen value y. The required difference d=x−y determines the only compatible state ending at y. Extend its length, or start a pair if no such sequence exists. Maximize the stored state ending at x with difference d, then add x to the seen list if newly encountered.

### 2.4 Why This Approach?

Collapsing equal endpoint values retains exactly the extension information needed for later positions. Primitive rows remove hashing and the difference offset handles both signs.

## 3. Interview Explanation

I would scan the input in order and store the best arithmetic subsequence for each last value and common difference. Two subsequences with the same pair of state values have exactly the same options in the future, so I only keep the longer one. For each current number, I inspect each different value that has occurred earlier. Their difference determines which earlier state can extend to the current number. If that state is absent, the two numbers themselves form a sequence of length two. I update the maximum and then record the current value as seen. The value range is small enough to index the table directly. When the difference is zero, I read the existing state once before increasing it, which handles duplicates correctly.

## 4. Step-by-Step Algorithm

1. Allocate a nullable row for each possible endpoint value and an array of distinct previously seen values.
2. For each input value, create its length row if missing.
3. For every previously seen endpoint, compute the difference using the current value and read its best compatible length.
4. Extend that length, or create length two when it was absent. Maximize the current endpoint state and the final answer.
5. Add the current value to the seen list if its row was newly created.

## 5. Optimal Java Solution

```java
class Solution {
    public int longestArithSeqLength(int[] nums) {
        final int limit = 500;
        short[][] longest = new short[limit + 1][];
        int[] seen = new int[limit + 1];
        int distinct = 0;
        int best = 2;
        for (int value : nums) {
            boolean firstVisit = longest[value] == null;
            if (firstVisit) {
                longest[value] = new short[2 * limit + 1];
            }
            short[] current = longest[value];
            for (int i = 0; i < distinct; i++) {
                int previous = seen[i];
                int difference = value - previous + limit;
                int length = Math.max(2, longest[previous][difference] + 1);
                if (length > current[difference]) {
                    current[difference] = (short) length;
                    best = Math.max(best, length);
                }
            }
            if (firstVisit) {
                seen[distinct++] = value;
            }
        }
        return best;
    }
}
```

### Code Explanation

The offset 500 maps signed differences into [0,1000]. For any current endpoint and difference there is only one predecessor value, so an in-place write cannot contaminate a different transition within the same iteration. A zero-difference state is read once before it is updated.

## 6. Detailed Dry Run

### 6.1 Input

nums = [9,4,7,2,10].

### 6.2 Initial State

No endpoint rows exist. best = 2 because at least two entries are guaranteed.

### 6.3 Execution Trace

| Value | Predecessor values considered | Candidate differences in that order | Longest candidate | Best |
| --- | --- | --- | --- | --- |
| 9 | None | None | — | 2 |
| 4 | 9 | −5 | 2 | 2 |
| 7 | 9,4 | −2,3 | 2 | 2 |
| 2 | 9,4,7 | −7,−2,−5 | 2 | 2 |
| 10 | 9,4,7,2 | 1,6,3,8 | 3 via 7 and difference 3 | 3 |

### 6.4 Final State and Output

Return 3 for the subsequence 4,7,10.

## 7. Correctness Reasoning

For every processed prefix, store the maximum length at least two for each ending value and difference, and remember every seen value for starting pairs. When reading x, any arithmetic subsequence newly using it has an earlier predecessor y and difference x−y. If its earlier part has length at least two, the stored compatible state represents an equally long or longer valid prefix. Otherwise the pair y,x suffices. Conversely, every extension is legal because it appends x after its predecessor in input order. Updating the maxima preserves all earlier sequences and all new possibilities. The final best is therefore optimal.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Two numbers | [0,500] | 2 | Maximum positive difference. |
| Descending | [500,250,0] | 3 | Negative difference. |
| All equal | [4,4,4,4] | 4 | Zero-difference update once per index. |
| Repeated values | [9,4,7,2,10] | 3 | The best path skips entries. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Look for a fixed difference across a subsequence and a small value domain.

### 9.2 Problem-Solving Mental Model

Ask what evidence a future entry needs to extend a sequence. Only the previous value, difference, and best length matter.

### 9.3 Key Insight to Remember

For one current value and difference there is exactly one possible predecessor value.

### 9.4 Common Mistakes and Pitfalls

Do not add a new endpoint to the seen list before reading prior states. Offset negative differences and preserve the longest older state.

### 9.5 Interviewer Expectations

Explain state compression by endpoint value, treatment of pairs, and the zero-difference in-place transition.

### 9.6 Pattern Transfer

For similar subsequence problems, compress index-based states when future feasibility only depends on a bounded endpoint value and a small transition parameter.

### 9.7 Memory Hook

Last value and difference determine every extension.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**O(nD+UD).** Consider at most D distinct previous endpoint values per input index. Initializing the D lazily allocated endpoint rows uses O(UD) slots, where U=1001 is the number of possible differences.

### 10.2 Space Complexity

**O(UD) auxiliary.** Each of D seen values retains one short row of U lengths, plus small fixed-domain arrays. **O(1) output.** Return the maximum length.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
| --- | --- | --- |
| Time Complexity | O(nD+UD) | Consider at most D distinct previous endpoint values per input index. Initializing the D lazily allocated endpoint rows uses O(UD) slots, where U=1001 is the number of possible differences. |
| Auxiliary Space | O(UD) | Each of D seen values retains one short row of U lengths, plus small fixed-domain arrays. |
| Output Space | O(1) | Return the maximum length. |

## 11. Quick Revision Notes

- Pattern: arithmetic subsequence DP compressed by endpoint value.
- A missing prior pair starts a length-two subsequence.
- Read the existing zero-difference state before extending it.
- O(nD+UD) time, O(UD) auxiliary space.
- Last value and difference determine every extension.

## 12. References

- [LeetCode 1027 — Longest Arithmetic Subsequence](https://leetcode.com/problems/longest-arithmetic-subsequence/description/)
