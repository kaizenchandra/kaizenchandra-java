# LeetCode 71 — Simplify Path

## 1. Problem Statement

Simplify an absolute Unix path. Repeated slashes separate segments just like one slash. A segment exactly equal to a dot means stay put, and exactly two dots mean move to the parent with root as a floor. Every other segment is a literal directory name. The canonical output starts with one slash, separates names with one slash, has no trailing slash except at root, and contains no dot-navigation segments.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 71 |
| Difficulty | Medium |
| Primary Pattern | Stack |
| Supporting Patterns | Tokenization; string construction |
| Data Structures | StringBuilder storing a stack of directory segments |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/simplify-path/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `"/home//foo/"` | `"/home/foo"` | Compress separators and omit the trailing slash. |
| `"/.../a/../b"` | `"/.../b"` | Three dots are a literal directory, and two dots remove a. |

### Constraints

- `1 <= path.length() <= 3000`, and path is a valid absolute Unix path.
- The alphabet is English letters, digits, period, slash, and underscore.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

Every retained directory is one level of the current path. A parent step removes the most recently retained level, so the output buffer itself can act as a stack.

### 2.2 Pattern Recognition

The tokens are slash-delimited and a parent operation undoes the most recent append. This is a LIFO operation on path segments.

### 2.3 Optimal Strategy

Scan segment boundaries in the source. Append `/name` for literal names, do nothing for dot, and truncate at the final slash for dot-dot. Represent root as an empty builder internally.

### 2.4 Why This Approach?

Parsing by index avoids arrays of split strings. Every removed character belongs to a segment that was appended once, which bounds the aggregate pop work.

## 3. Interview Explanation

I'll read the path one segment at a time and maintain its canonical interpretation so far. I can keep that in a StringBuilder with a slash before each literal name. Repeated slashes don't produce a name, and a single dot leaves the builder alone. Exactly two dots means go up one level, so I truncate at the last slash if there is a level to remove. Anything else is a literal name, including three dots. At the end I convert the builder to the result, using one slash for an empty builder. Although I search backward for a slash when popping, each search only touches the segment I'm about to remove, so total work is linear.

## 4. Step-by-Step Algorithm

1. Start an empty builder and skip any slash characters before the next segment.
2. Remember the segment start and scan until a slash or the end.
3. Ignore a one-dot segment. For a two-dot segment, truncate to the last slash when the builder is nonempty.
4. Append a slash and the original character span for every other segment.
5. Return a slash if the builder is empty, otherwise return its contents.

## 5. Optimal Java Solution

```java
class Solution {
    public String simplifyPath(String path) {
        StringBuilder canonical = new StringBuilder();
        int index = 0;
        while (index < path.length()) {
            if (path.charAt(index) == '/') {
                index++;
                continue;
            }

            int start = index;
            while (index < path.length() && path.charAt(index) != '/') {
                index++;
            }
            int length = index - start;
            if (length == 1 && path.charAt(start) == '.') {
                continue;
            }
            if (length == 2 && path.charAt(start) == '.' && path.charAt(start + 1) == '.') {
                if (canonical.length() > 0) {
                    canonical.setLength(canonical.lastIndexOf("/"));
                }
            } else {
                canonical.append('/').append(path, start, index);
            }
        }
        return canonical.length() == 0 ? "/" : canonical.toString();
    }
}
```

### Code Explanation

The token's length makes dot and dot-dot checks exact. Bulking an append with start and exclusive end copies the segment without allocating a substring object.

## 6. Detailed Dry Run

### 6.1 Input

`path = "/a//b/../..././c/"`.

### 6.2 Initial State

Empty builder represents root.

### 6.3 Execution Trace

| Token | Operation | Builder |
| --- | --- | --- |
| a | Append | `/a` |
| b | Append after skipping repeated slash | `/a/b` |
| .. | Truncate at the final slash | `/a` |
| ... | Append literal | `/a/...` |
| . | Ignore | `/a/...` |
| c | Append | `/a/.../c` |

### 6.4 Final State and Output

Return `"/a/.../c"`, with single separators and no trailing slash.

## 7. Correctness Reasoning

After each segment, the builder encodes the canonical path for the processed prefix, representing the root as empty. Slashes and dot do not change location. Truncating one component for dot-dot implements the parent relation, and the empty-builder check prevents crossing root. Appending one slash and the literal component implements descending to a child. By induction the final output renders the correct location with canonical separators.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Root | `"/"` | `"/"` | No components. |
| Above root | `"/../../"` | `"/"` | Root is stable under parent steps. |
| Literal dots | `"/.../.a/.."` | `"/..."` | Dot-prefix names are ordinary names. |
| Repeated separators | `"/a///b//"` | `"/a/b"` | Removes redundant and final separators. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

A tokenized stream with undo-last-component operations suggests a stack.

### 9.2 Problem-Solving Mental Model

Keep a canonical path invariant after every token and define how navigation applies at root.

### 9.3 Key Insight to Remember

A slash before each retained name is also its stack-frame boundary.

### 9.4 Common Mistakes and Pitfalls

Treating all dot-prefixed names as special changes valid directories. Leaving the builder empty at return produces an invalid absolute path.

### 9.5 Interviewer Expectations

Distinguish exact dot tokens, skip empty tokens, and bound the aggregate backward scans.

### 9.6 Pattern Transfer

Processing directory-change operations incrementally uses the same push, pop, and stay transitions.

### 9.7 Memory Hook

Append literal levels and pop exactly one level for dot-dot.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**O(n) worst case.** Parse n input characters once. Each appended segment can be scanned during a pop and removed at most once, and constructing the return string is linear in its length.

### 10.2 Space Complexity

**O(n) auxiliary.** The builder holds at most n characters and may retain its allocated capacity after pops. **O(n) worst case output.** The canonical path can retain all input characters.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | O(n) worst case | Parse n input characters once. Each appended segment can be scanned during a pop and removed at most once, and constructing the return string is linear in its length. |
| Auxiliary Space | O(n) | The builder holds at most n characters and may retain its allocated capacity after pops. |
| Output Space | O(n) worst case | The canonical path can retain all input characters. |

## 11. Quick Revision Notes

- Pattern and state — a character-buffer stack of canonical components.
- Invariant — the builder equals the path specified by processed segments.
- Boundary — a parent step at root leaves root.
- Pitfall — recognize only the exact tokens dot and dot-dot.
- Time O(n) worst case. Auxiliary space O(n).
- Append literal levels and pop exactly one level for dot-dot.

## 12. References

- [LeetCode 71 — Simplify Path](https://leetcode.com/problems/simplify-path/description/)
