# LeetCode 2055 — Plates Between Candles

## 1. Problem Statement

A string encodes plates as asterisks and candles as vertical bars. For each inclusive query range, count only plates with at least one candle on each side inside that range. Return counts in query order and preserve the inputs.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 2055 |
| Difficulty | Medium |
| Primary Pattern | Prefix Sum |
| Supporting Patterns | Nearest-boundary preprocessing |
| Data Structures | Three integer arrays |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/plates-between-candles/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| A candle at 1 and 4 with plates at 0,2,3,5; query [0,5] | `[2]` | Only plates at 2 and 3 are enclosed. |
| All plates, query [0,2] | `[0]` | No enclosing boundary. |

### Constraints

- `3 ≤ s.length ≤ 100,000`; each character is either a plate or a candle.
- `1 ≤ queries.length ≤ 100,000`. Each query has two indices satisfying `0 ≤ left ≤ right < s.length`.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

Every qualifying plate lies strictly between the first and last candles of the requested range. Once those two candles are known, a prefix difference counts the plates.

### 2.2 Pattern Recognition

Many fixed-string queries combine a nearest occurrence lookup with an additive range statistic. Precompute both to avoid repeated searches.

### 2.3 Optimal Strategy

Scan left to right for the number of plates in each prefix and the nearest candle at or before each position. Scan right to left for the nearest candle at or after. For a query, look up its inward brackets and subtract plate totals if the brackets are ordered.

### 2.4 Why This Approach?

Nearest candle tables turn range clipping into two reads. The result needs no scan of any query substring.

## 3. Interview Explanation

For any query I only care about its first and last candle. A plate outside those boundaries cannot have a candle on both sides, and any plate strictly between them can use those two candles. I precompute the closest candle on or before every index, and the closest candle on or after every index. I also store a running plate count. For a query I look rightward from the left endpoint and leftward from the right endpoint using the two tables. If those indices define two distinct candles in the correct order, I subtract the prefix counts between them. Otherwise the answer is zero. The two preprocessing passes take linear time, each query takes constant time, and the tables take linear space.

## 4. Step-by-Step Algorithm

1. Compute inclusive leftward candle positions and the prefix plate count in a forward pass.
2. Compute inclusive rightward candle positions in reverse.
3. For each range, choose the nearest candle at or after its left and at or before its right.
4. When both candle candidates exist and the left candle precedes the right, store the plate prefix difference. Otherwise leave zero.

## 5. Optimal Java Solution

```java
class Solution {
    public int[] platesBetweenCandles(String s, int[][] queries) {
        int n = s.length();
        int[] plates = new int[n + 1];
        int[] before = new int[n];
        int[] after = new int[n];
        int candle = -1;
        for (int i = 0; i < n; i++) {
            boolean isCandle = s.charAt(i) == '|';
            if (isCandle) {
                candle = i;
            }
            before[i] = candle;
            plates[i + 1] = plates[i] + (isCandle ? 0 : 1);
        }
        candle = n;
        for (int i = n - 1; i >= 0; i--) {
            if (s.charAt(i) == '|') {
                candle = i;
            }
            after[i] = candle;
        }

        int[] result = new int[queries.length];
        for (int i = 0; i < queries.length; i++) {
            int left = after[queries[i][0]];
            int right = before[queries[i][1]];
            if (left < right) {
                result[i] = plates[right] - plates[left];
            }
        }
        return result;
    }
}
```

### Code Explanation

The default rightward sentinel is n and the default leftward sentinel is −1. If leftward and rightward candidates satisfy `left < right`, neither sentinel can be involved and both must be inside the query. A candle contributes zero plates, so `plates[right] - plates[left]` counts exactly the strict interior.

## 6. Detailed Dry Run

### 6.1 Input

Length six, candles at 1 and 4, plates at 0,2,3,5. Queries are `[[0,5],[2,5],[1,4],[2,3]]`.

### 6.2 Initial State

Prefix plates by length are `[0,1,1,2,3,3,4]`. At-or-before is `[-1,1,1,1,4,4]` and at-or-after is `[1,1,4,4,4,6]`.

### 6.3 Execution Trace

| Range | Left candle candidate | Right candle candidate | Count |
| --- | --- | --- | --- |
| [0,5] | 1 | 4 | 3−1 = 2 |
| [2,5] | 4 | 4 | 0 |
| [1,4] | 1 | 4 | 3−1 = 2 |
| [2,3] | 4 | 1 | 0 |

### 6.4 Final State and Output

Return `[2,0,2,0]`.

## 7. Correctness Reasoning

Each nearest-candle table holds the closest seen candle in its scan direction by induction. For a valid left candidate smaller than right candidate, each is in the range because left is at least the range start, right is at most the range end, and the candidates are ordered. These are the first and last candles, so only their strict interior qualifies. If the order fails there are fewer than two range candles. The plate prefix difference counts each qualifying position once.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| No candles | Three plates, [0,2] | `[0]` | Sentinels fail the ordering. |
| Adjacent candles | Candles at 0 and 1 and plate at 2, [0,2] | `[0]` | No interior plate. |
| One candle in query | Dry run with [2,5] | `[0]` | Same left and right candidate. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Look for frequent substring queries that snap to special symbols before counting.

### 9.2 Problem-Solving Mental Model

Find the exact enclosing boundaries first, then ask whether the interior statistic supports prefix subtraction.

### 9.3 Key Insight to Remember

The outermost candles inside a query enclose precisely the eligible plates.

### 9.4 Common Mistakes and Pitfalls

Search inward, require two distinct candles, and preserve query order.

### 9.5 Interviewer Expectations

Show how sentinel order detects every invalid pair and explain the prefix convention.

### 9.6 Pattern Transfer

Range Sum Query - Immutable (303) provides the same constant-time range-sum primitive.

### 9.7 Memory Hook

Snap inward to candles, then subtract plate totals.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**O(n+q).** For n characters and q queries, preprocess with two linear scans and make a constant number of reads per query.

### 10.2 Space Complexity

**O(n) auxiliary.** The plate prefix and nearest candle arrays use linear storage. **O(q) output.** Return one count per query.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | O(n+q) | For n characters and q queries, preprocess with two linear scans and make a constant number of reads per query. |
| Auxiliary Space | O(n) | The plate prefix and nearest candle arrays use linear storage. |
| Output Space | O(q) | Return one count per query. |

## 11. Quick Revision Notes

- Pattern is two directional scans plus a prefix sum.
- Only the first and last in-range candles determine the result.
- Time O(n+q). Auxiliary space O(n).
- Snap inward to candles, then subtract plate totals.

## 12. References

- [LeetCode 2055 — Plates Between Candles](https://leetcode.com/problems/plates-between-candles/description/)
