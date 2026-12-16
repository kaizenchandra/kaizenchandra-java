# LeetCode 131 — Palindrome Partitioning

## 1. Problem Statement

Return every way to partition `s` into contiguous nonempty substrings that are each palindromes. A partition lists pieces in their original order and covers every character once. The result list may give partitions in any order.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 131 |
| Difficulty | Medium |
| Primary Pattern | Backtracking |
| Supporting Patterns | Interval DP, palindrome edges |
| Data Structures | Endpoint arrays, current path list, recursion stack |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/palindrome-partitioning/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `"aab"` | `[["a","a","b"],["aa","b"]]` | Both decompositions cover all characters. |
| `"a"` | `[["a"]]` | The singleton itself is a palindrome. |

### Constraints

- `1 ≤ s.length ≤ 16`. The string consists only of lowercase English letters. The number of answers can reach `2^(n−1)`.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

Each valid first piece creates a smaller partition problem starting at its end. Palindrome checks repeat across different partitions, so precompute every valid piece.

### 2.2 Pattern Recognition

“All partitions” calls for backtracking; “palindrome substring” gives a reusable interval test with two matching ends and a palindromic interior.

### 2.3 Optimal Strategy

Fill an interval table with left index descending and right ascending. Record every palindromic end for each left position. DFS walks only those edges, carrying the accumulating partition, and copies it when the whole string is covered.

### 2.4 Why This Approach?

Precomputed candidate endpoints avoid repeating palindrome scans and avoid iterating over invalid edges during enumeration.

## 3. Interview Explanation

I would treat a partition as a path of cuts from the start to the end of the string. At each cut I can move to the end of any palindromic piece beginning there. I first compute which intervals are palindromes: matching endpoints are sufficient for length one or two, and otherwise the interior must also be palindromic. I store the valid endpoints for each start so that backtracking only tries valid pieces. At each step I append a piece, recurse from its end, and remove it on return. When I reach the end, I copy the current partition into the result. That explores all valid cut sequences uniquely and never needs to test an already known invalid interval. Preprocessing is quadratic and enumeration takes at most O(n) work per returned partition in aggregate.

## 4. Step-by-Step Algorithm

1. Allocate a palindrome table and one endpoint list per start index.
2. Fill intervals with start descending. If the endpoints match and the interval is short or its interior is palindromic, record the inclusive end.
3. Start DFS at position zero with an empty partition. For each recorded end, append the corresponding substring and recurse from end+1.
4. After each recursive branch, remove the appended piece. On reaching the string length, append a copy of the partition to the result.

## 5. Optimal Java Solution

```java
import java.util.ArrayList;
import java.util.List;

class Solution {
    public List<List<String>> partition(String s) {
        int n = s.length();
        boolean[][] palindrome = new boolean[n][n];
        int[][] ends = new int[n][];
        int[] count = new int[n];

        for (int left = n - 1; left >= 0; left--) {
            ends[left] = new int[n - left];
            for (int right = left; right < n; right++) {
                if (s.charAt(left) == s.charAt(right)
                        && (right - left < 2 || palindrome[left + 1][right - 1])) {
                    palindrome[left][right] = true;
                    ends[left][count[left]++] = right;
                }
            }
        }

        List<List<String>> result = new ArrayList<>();
        search(s, 0, ends, count, new ArrayList<>(), result);
        return result;
    }

    private void search(String s, int start, int[][] ends, int[] count,
                        List<String> path, List<List<String>> result) {
        if (start == s.length()) {
            result.add(new ArrayList<>(path));
            return;
        }
        for (int i = 0; i < count[start]; i++) {
            int next = ends[start][i] + 1;
            path.add(s.substring(start, next));
            search(s, next, ends, count, path, result);
            path.remove(path.size() - 1);
        }
    }
}
```

### Code Explanation

Short-circuit evaluation protects the empty interior for lengths one and two. `ends[start]` contains only initialized palindrome choices. The path is shared by recursive frames, so a result must be copied.

## 6. Detailed Dry Run

### 6.1 Input

`s="aab"`.

### 6.2 Initial State

Palindromic ends are `0→[0,1], 1→[1], 2→[2]`. The path is empty.

```mermaid
flowchart TD
    A["Start 0, empty"] -->|"a"| B["Start 1, a"]
    A -->|"aa"| C["Start 2, aa"]
    B -->|"a"| D["Start 2, a / a"]
    D -->|"b"| E["Record a / a / b"]
    C -->|"b"| F["Record aa / b"]
```

### 6.3 Execution Trace

| Start | Chosen end | Path after append | Action |
| --- | --- | --- | --- |
| 0 | 0 | [a] | Recurse at 1 |
| 1 | 1 | [a,a] | Recurse at 2 |
| 2 | 2 | [a,a,b] | Record and restore path through all three frames |
| 0 | 1 | [aa] | Recurse at 2 |
| 2 | 2 | [aa,b] | Record and restore path |

### 6.4 Final State and Output

Return `[["a","a","b"],["aa","b"]]`.

## 7. Correctness Reasoning

The interval recurrence is exact because a palindrome has equal endpoints and a palindromic interior, with empty or singleton interiors as base cases. Every DFS move appends a verified palindrome and advances so pieces never overlap. Every valid partition supplies exactly one next endpoint in each visited list, so the DFS reaches it once. Reaching the terminal position certifies full coverage.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Single letter | `"a"` | `[["a"]]` | Base palindrome. |
| All distinct | `"abc"` | `[["a","b","c"]]` | Only singletons are feasible. |
| All equal | `"aaa"` | `[["a","a","a"],["a","aa"],["aa","a"],["aaa"]]` | Every gap may be chosen independently. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Enumerate all contiguous cuts under a reusable interval-validity test.

### 9.2 Problem-Solving Mental Model

Ask which legal piece can start at the current position and how to avoid rechecking its characters at other visits.

### 9.3 Key Insight to Remember

Backtracking moves along precomputed palindrome edges, with one path for every partition.

### 9.4 Common Mistakes and Pitfalls

Use the exclusive substring endpoint correctly. Remove the last piece after recursion and copy the path at each leaf.

### 9.5 Interviewer Expectations

Justify the table order, the exhaustive unique enumeration, and the output-sensitive cost.

### 9.6 Pattern Transfer

Palindrome Partitioning II (132) uses the same valid cut condition to minimize cuts rather than returning every partition.

### 9.7 Memory Hook

Precompute valid cuts, then traverse every path to the end.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**O(n²+nP).** With n characters and P valid partitions, compute every interval once. Each DFS edge extends some final partition and each complete path has at most n edges and copies n total characters. Copying paths for output also costs at most O(nP).

### 10.2 Space Complexity

**O(n²) auxiliary.** The palindrome table and edge arrays take O(n²). The recursion stack and live path use O(n), excluding results. **O(nP) output.** Each returned list has at most n entries and covers n characters.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | O(n²+nP) | With n characters and P valid partitions, compute every interval once. Each DFS edge extends some final partition and each complete path has at most n edges and copies n total characters. Copying paths for output also costs at most O(nP). |
| Auxiliary Space | O(n²) | The palindrome table and edge arrays take O(n²). The recursion stack and live path use O(n), excluding results. |
| Output Space | O(nP) | Each returned list has at most n entries and covers n characters. |

## 11. Quick Revision Notes

- Pattern: endpoint DP plus backtracking.
- Each move consumes a verified palindrome slice.
- Copy successful paths and undo each choice.
- Bounds: O(n²+nP) time and O(n²) auxiliary space.
- Hook: follow palindrome edges to the end.
- Time O(n²+nP). Auxiliary space O(n²).
- Precompute valid cuts, then traverse every path to the end.

## 12. References

- [LeetCode 131 — Palindrome Partitioning](https://leetcode.com/problems/palindrome-partitioning/description/)
