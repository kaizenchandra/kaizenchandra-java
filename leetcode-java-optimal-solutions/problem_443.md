# LeetCode 443 — String Compression

## 1. Problem Statement

Compress each maximal run of identical characters in place. Output the character alone for a run of length one, or the character followed by the decimal digits of the run length otherwise. Return the number of characters in the compressed prefix. Values beyond that prefix are irrelevant. Extra memory must be constant.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 443 |
| Difficulty | Medium |
| Primary Pattern | Two Pointers |
| Supporting Patterns | Run-length encoding; in-place compaction |
| Data Structures | Character array and scalar state |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/string-compression/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `["a","a","b","b","c","c","c"]` | 6, prefix `["a","2","b","2","c","3"]` | Each run has more than one element. |
| One b after twelve a characters | 4, prefix `["a","1","2","b"]` | Write both decimal digits separately. |

### Constraints

- `1 <= chars.length <= 2000`. Input items can be lowercase letters, uppercase letters, digits, or symbols.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

A run's encoding is no longer than its source cells. Count the whole run before writing, then use the space just freed by those consumed characters.

### 2.2 Pattern Recognition

The format describes consecutive groups and output in the original buffer. Separate read and write positions allow stable compaction without a second array.

### 2.3 Optimal Strategy

Scan each run completely and append its letter at write. For a count greater than one, find its highest decimal divisor and extract its digits from most significant to least.

### 2.4 Why This Approach?

Each output write lands inside the already consumed prefix. Direct decimal emission avoids creating a count string, and even digits inside the original array are treated as ordinary run symbols.

## 3. Interview Explanation

I’ll use separate read and write positions. For each run, I first save its character and move read past all equal copies. That gives me the run length before I overwrite anything. At the write position I emit the character and, for a count bigger than one, its decimal digits. I can find the highest power of ten within the count and divide by successive powers to write those digits in order. An encoded run never takes more positions than its original length, so write stays at or before read after each run. That makes it safe to keep the output in the same array. I return the write index as the length, with linear time and constant extra space.

## 4. Step-by-Step Algorithm

1. Initialize read and write to zero.
2. Starting at read, store the current symbol and advance past its consecutive copies.
3. Write that symbol. If the count exceeds one, compute the highest decimal divisor, then emit one digit for each successive divisor.
4. Repeat until read reaches the end and return write.

## 5. Optimal Java Solution

```java
class Solution {
    public int compress(char[] chars) {
        int read = 0;
        int write = 0;
        while (read < chars.length) {
            int start = read;
            char symbol = chars[read++];
            while (read < chars.length && chars[read] == symbol) {
                read++;
            }
            int count = read - start;

            chars[write++] = symbol;
            if (count > 1) {
                int divisor = 1;
                while (divisor * 10 <= count) {
                    divisor *= 10;
                }
                while (divisor > 0) {
                    chars[write++] = (char) ('0' + (count / divisor) % 10);
                    divisor /= 10;
                }
            }
        }
        return write;
    }
}
```

### Code Explanation

The divisor loop uses the small verified run length, so multiplying the divisor by ten is safe. Extracting each digit with division and remainder emits embedded zeros correctly.

## 6. Detailed Dry Run

### 6.1 Input

`chars=[a,a,a,b,c,c]`.

### 6.2 Initial State

Read and write are both zero. No prefix has been emitted.

### 6.3 Execution Trace

| Run | Read after scan | Characters written | Compressed prefix |
| --- | --- | --- | --- |
| a repeated 3 | 3 | a,3 | [a,3] |
| b repeated 1 | 4 | b | [a,3,b] |
| c repeated 2 | 6 | c,2 | [a,3,b,c,2] |

### 6.4 Final State and Output

Return 5 and leave that encoded prefix in the input.

## 7. Correctness Reasoning

Every scan consumes exactly one maximal run before writing. Length-one runs produce one symbol. For lengths r≥2, one symbol plus the decimal digit count is at most r. Thus after every run, the total number written is no greater than the number read. Since a current run is fully consumed before emitting, no write reaches unread data. Each run is encoded as specified, so the prefix is exact and write equals its length.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Single symbol | `[a]` | length 1, prefix [a] | Omit count one. |
| Digit as data | `[1,1,a]` | length 3, prefix [1,2,a] | Original digits remain symbols. |
| Count with zero | Ten copies of a | length 3, prefix [a,1,0] | Encode decimal digits in order. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Group compression refers to maximal consecutive runs and the output can only shrink.

### 9.2 Problem-Solving Mental Model

Consume each run first, then check whether its encoding ever crosses the consumed boundary.

### 9.3 Key Insight to Remember

Encoded run length never exceeds the run's original width.

### 9.4 Common Mistakes and Pitfalls

Writing a count as one character fails for ten or more. Counting an already-overwritten source cell can corrupt the next run.

### 9.5 Interviewer Expectations

Prove the write safety bound and show a multi-digit example.

### 9.6 Pattern Transfer

Run-based array compaction often uses the same rule: read the whole group before writing its shorter representation.

### 9.7 Memory Hook

Read one complete run, emit its symbol and only the necessary digits.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**Θ(n) worst case.** Every input character is scanned once and at most n compressed characters are written. Decimal digit extraction is bounded by the consumed run length.

### 10.2 Space Complexity

**O(1) auxiliary.** Store the read and write positions, run bounds, and a digit divisor. **O(1) additional output.** The caller's array prefix holds the encoded characters and the method returns its length.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | Θ(n) worst case | Every input character is scanned once and at most n compressed characters are written. Decimal digit extraction is bounded by the consumed run length. |
| Auxiliary Space | O(1) | Store the read and write positions, run bounds, and a digit divisor. |
| Output Space | O(1) additional | The caller's array prefix holds the encoded characters and the method returns its length. |

## 11. Quick Revision Notes

- Pattern and state — read/write cursors over runs.
- Invariant — the output prefix encodes exactly the read runs.
- Boundary — a singleton never emits its count.
- Pitfall — write multi-digit counts most significant first.
- Time Θ(n) worst case. Auxiliary space O(1).
- Read one complete run, emit its symbol and only the necessary digits.

## 12. References

- [LeetCode 443 — String Compression](https://leetcode.com/problems/string-compression/description/)
