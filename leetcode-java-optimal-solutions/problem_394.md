# LeetCode 394 — Decode String

## 1. Problem Statement

Decode a valid string containing literal lowercase letters and sections of the form k[section]. A section is decoded first and then repeated k times, and sections may nest. Preserve the order of adjacent literals and decoded sections. Digits only occur in positive repeat counts.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 394 |
| Difficulty | Medium |
| Primary Pattern | Stack |
| Supporting Patterns | Nested parsing; output-sensitive expansion |
| Data Structures | Primitive frame arrays and character buffer |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/decode-string/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `"3[a2[c]]"` | `"accaccacc"` | Decode the inner repetitions before repeating the outer segment. |
| `"2[abc]3[cd]ef"` | `"abcabccdcdcdef"` | The two repeated chunks and suffix concatenate in order. |

### Constraints

- Encoded length is 1 through 30. Input is valid and consists of lowercase letters, digits, and square brackets.
- Repeat counts are 1 through 300. Decoded length is at most 100,000.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

At a closing bracket, one complete copy of its section is already at the end of the decoded prefix. Appending extra copies from that fixed range avoids repeatedly rebuilding nested prefixes.

### 2.2 Pattern Recognition

Nested delimiters require the most recently opened section's metadata, which is a stack. An output-length bound allows exact buffer allocation once its size is computed.

### 2.3 Optimal Strategy

Run the same frame parser twice. First track only decoded positions to obtain the final length. Then write into an exact-size buffer. At each closing bracket, use its saved start and repeat count to copy only the additional copies of the section.

### 2.4 Why This Approach?

The second pass writes output positions once: existing characters are never moved, only used as sources for appending. That is linear in the encoded and decoded sizes.

## 3. Interview Explanation

I’ll use a stack frame for each opening bracket with two pieces of information: where its output starts and how many times it repeats. Literals extend the output position, and when I reach a closing bracket I know exactly how many characters one decoded copy occupies. I can advance the position for the extra repeats to compute the final length in a first pass. In the second pass I allocate that many characters and perform the same traversal, copying each extra repetition from the first copy's range. Inner sections are already complete by the time an outer bracket closes. Because I only append and never move existing output, total work is linear in the encoded length plus the decoded length.

## 4. Step-by-Step Algorithm

1. Initialize frame arrays, decoded length zero, and the current repeat number zero.
2. Scan digits into the repeat number. On an opening bracket, save the current output position and repeat number, then reset the number.
3. Append a literal by increasing length and optionally writing it to the buffer.
4. At a closing bracket, pop the start and repeat count. The current length minus that start is one decoded block. Add the remaining repetitions to the length and copy them when a buffer is present.
5. Run once without a buffer, run again with the exact buffer, and return its string.

## 5. Optimal Java Solution

```java
class Solution {
    public String decodeString(String s) {
        int[] starts = new int[s.length()];
        int[] repeats = new int[s.length()];
        int length = decode(s, null, starts, repeats);
        char[] output = new char[length];
        decode(s, output, starts, repeats);
        return new String(output);
    }

    private int decode(String s, char[] output, int[] starts, int[] repeats) {
        int depth = 0;
        int length = 0;
        int number = 0;
        for (int i = 0; i < s.length(); i++) {
            char token = s.charAt(i);
            if (token >= '0' && token <= '9') {
                number = number * 10 + token - '0';
            } else if (token == '[') {
                starts[depth] = length;
                repeats[depth++] = number;
                number = 0;
            } else if (token == ']') {
                depth--;
                int start = starts[depth];
                int block = length - start;
                int extra = repeats[depth] - 1;
                if (output != null && block > 0) {
                    for (int copy = 0; copy < extra; copy++) {
                        System.arraycopy(output, start, output, length + copy * block, block);
                    }
                }
                length += extra * block;
            } else {
                if (output != null) {
                    output[length] = token;
                }
                length++;
            }
        }
        return length;
    }
}
```

### Code Explanation

The source range ends exactly where new copies initially begin, so copying from it each time preserves the first decoded section. Zero-length sections need no copying.

## 6. Detailed Dry Run

### 6.1 Input

`s="3[a2[c]]"`.

### 6.2 Initial State

Both passes start with no frames and length zero.

```mermaid
flowchart TD
    A["3[ ... ]"] --> B["Literal a"]
    A --> C["2[c]"]
    C --> D["cc"]
    B --> E["One outer copy: acc"]
    D --> E
    E --> F["accaccacc"]
```

### 6.3 Execution Trace

| Token or section | Frame action | Decoded length | Buffer after emission pass |
| --- | --- | --- | --- |
| 3[ | Push (0,3). | 0 | empty |
| a | Append literal. | 1 | a |
| 2[ | Push (1,2). | 1 | a |
| c | Append literal. | 2 | ac |
| ] | Pop (1,2), copy one c. | 3 | acc |
| ] | Pop (0,3), copy two acc blocks. | 9 | accaccacc |

### 6.4 Final State and Output

Return `"accaccacc"`. The length-only pass determined the nine-character buffer size.

## 7. Correctness Reasoning

A frame marks the decoded position immediately before its first copy. Until its closing bracket, appending literals and completing inner frames produces one fully decoded copy of its body at the recorded range. At the close, appending exactly count−1 copies yields the repeated section in order. Induction over completed sections therefore gives the correct string. The count-only pass performs the same length transitions, so the allocated buffer is exact.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Multiple digits | `"12[a]"` | Twelve a characters | Parses the full count. |
| Repeat one | `"1[1[ab]]c"` | `"abc"` | No extra copy needed. |
| Adjacent sections | `"2[a]3[bc]"` | `"aabcbcbc"` | Preserves order. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

The text has balanced nested blocks, each closed in reverse order of opening.

### 9.2 Problem-Solving Mental Model

For each frame, identify the exact output span of its first copy.

### 9.3 Key Insight to Remember

Append from the completed range rather than moving or rebuilding its prefix.

### 9.4 Common Mistakes and Pitfalls

Clearing an outer frame's repeat count when finishing an inner section loses the nesting structure. Repeated string concatenation copies prior output.

### 9.5 Interviewer Expectations

Account for nested length, integer bounds, and the output-sensitive running time.

### 9.6 Pattern Transfer

Tree and expression parsers likewise save the active enclosing context on a stack when entering a nested section.

### 9.7 Memory Hook

Save the start, finish one copy, append the extras.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**Θ(n+L) worst case.** Two scans of n encoded characters plus exactly L emitted characters and their final conversion to a string.

### 10.2 Space Complexity

**O(n+L) auxiliary.** Two frame arrays sized by encoded length and an exact-length staging character buffer. Live frames are bounded by nesting depth. **Θ(L) output.** Return the fully decoded string.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | Θ(n+L) worst case | Two scans of n encoded characters plus exactly L emitted characters and their final conversion to a string. |
| Auxiliary Space | O(n+L) | Two frame arrays sized by encoded length and an exact-length staging character buffer. Live frames are bounded by nesting depth. |
| Output Space | Θ(L) | Return the fully decoded string. |

## 11. Quick Revision Notes

- Pattern and state — repeat count and start offset per open bracket.
- Invariant — a closing frame covers one complete decoded body.
- Boundary — repetition count one performs no copies.
- Pitfall — keep repeat counts in their respective frames.
- Time Θ(n+L) worst case. Auxiliary space O(n+L).
- Save the start, finish one copy, append the extras.

## 12. References

- [LeetCode 394 — Decode String](https://leetcode.com/problems/decode-string/description/)
