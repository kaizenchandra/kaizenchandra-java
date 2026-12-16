# LeetCode 722 — Remove Comments

## 1. Problem Statement

Given printable source code split into lines, remove line comments beginning with // and block comments starting with /* and ending at the first nonoverlapping */. A line comment discards the remainder of its physical line. A block comment can erase line breaks and join surrounding code. Only the first effective delimiter matters in any position, and block comments do not nest. Return the surviving nonempty logical lines in order, preserving their whitespace and other characters.

### Problem Information

| Attribute | Details |
| --- | --- |
| LeetCode Number | 722 |
| Difficulty | Medium |
| Primary Pattern | Arrays and Strings |
| Supporting Patterns | Finite state machine, delimiter parsing |
| Data Structures | StringBuilder and output list |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/remove-comments/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| ["a/*comment","line","more*/b"] | ["ab"] | The open block suppresses the embedded line breaks. |
| ["  // note","x/* skip */y"] | ["  ","xy"] | Spaces before a line comment are retained. |

### Constraints

- 1 ≤ source.length ≤ 100, each line has 0 to 80 printable ASCII characters, and there are no single or double quotes.
- Every opened block has a closing delimiter. Macros and other special parsing rules do not interfere.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

The effect of a delimiter depends on whether a block is already active. Inside a block only the ending token matters. Outside a block the scanner either copies characters, enters a block, or skips the rest of a line.

### 2.2 Pattern Recognition

A small number of parsing modes and two-character tokens suggest a state machine with bounded lookahead. Only the block state and the kept part of the current logical line persist across physical lines.

### 2.3 Optimal Strategy

Scan each line with an index and an in-block flag. When inside a block, skip characters or consume an entire closing delimiter. Otherwise emulate line comment skipping, block opening, or ordinary copying. Flush the builder after a physical line only when outside a block and its length is positive.

### 2.4 Why This Approach?

Consuming whole delimiters avoids false overlapping matches. Holding the buffer across a block preserves exactly the code before and after suppressed newlines.

## 3. Interview Explanation

I would scan the source with one state flag that says whether I am inside a block comment. Outside a block I look ahead one character. A double slash ends processing for that line, slash-star enters block mode, and any other character is copied to the current output buffer. In block mode the only token I recognize is star-slash, which exits the block. I consume delimiter pairs together so they cannot overlap. At the end of each physical line, I only emit the buffer if I am outside a block and it is nonempty. While a block is open I keep the builder unchanged across lines, so code on its two sides joins correctly. The algorithm reads each character once.

## 4. Step-by-Step Algorithm

1. Initialize outside-block mode and an empty logical-line builder.
2. Scan each physical line from left to right with one-character lookahead.
3. In block mode, consume a closing pair or skip the current character.
4. Outside a block, stop at a line comment, consume an opening block token, or append the current character.
5. At line end, if outside a block and the builder is nonempty, save its text and reset it.

## 5. Optimal Java Solution

```java
import java.util.ArrayList;
import java.util.List;

class Solution {
    public List<String> removeComments(String[] source) {
        List<String> result = new ArrayList<>();
        StringBuilder kept = new StringBuilder();
        boolean inBlock = false;

        for (String line : source) {
            int i = 0;
            while (i < line.length()) {
                char current = line.charAt(i);
                char next = i + 1 < line.length() ? line.charAt(i + 1) : (char) 0;
                if (inBlock) {
                    if (current == '*' && next == '/') {
                        inBlock = false;
                        i += 2;
                    } else {
                        i++;
                    }
                } else if (current == '/' && next == '/') {
                    break;
                } else if (current == '/' && next == '*') {
                    inBlock = true;
                    i += 2;
                } else {
                    kept.append(current);
                    i++;
                }
            }
            if (!inBlock && kept.length() > 0) {
                result.add(kept.toString());
                kept.setLength(0);
            }
        }
        return result;
    }
}
```

### Code Explanation

The lookahead is local to one physical line and uses a nonprintable sentinel at the line end. Opening and closing tokens advance by two indices, preventing one character from taking part in both tokens.

## 6. Detailed Dry Run

### 6.1 Input

source=["a/*one","mid // ignored","end*/b//tail","  // rest","c/*x*/d"].

### 6.2 Initial State

block=false, builder empty, and the output list is empty.

```mermaid
flowchart LR
    A["Outside block"] -->|slash star| B["Inside block"]
    B -->|star slash| A
    B -->|anything else| B
    A --> C["At line end: emit nonempty kept text"]
```

### 6.3 Execution Trace

| Physical line | Main mode actions | Buffer at line end | Emitted |
| --- | --- | --- | --- |
| a/*one | Keep a, enter block | "a" | None |
| mid // ignored | Ignore all characters in block | "a" | None |
| end*/b//tail | Exit block, retain b, stop at // | "ab" | "ab" |
|   // rest | Retain two spaces, stop at // | "  " | "  " |
| c/*x*/d | Retain c, enter and exit block, retain d | "cd" | "cd" |

### 6.4 Final State and Output

Return ["ab","  ","cd"]. The blank-looking second entry contains two characters and remains in the output.

## 7. Correctness Reasoning

Before each scan step, the mode records whether the first effective opening delimiter has not yet been closed. Outside a block, ordinary characters survive, a line comment suppresses the remaining physical line, and a block opener changes the mode without copying those two characters. Inside a block no input is retained and the first valid closing pair ends that state. Pairwise consumption ensures no delimiter character is reused. The builder therefore holds exactly the retained characters of the current logical line. Flushing outside a block realizes surviving line boundaries, while continuing inside a block suppresses those boundaries. Returning only positive-length buffers yields exactly the required lines.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Only comments | ["//x","/*y*/"] | [] | No empty entries returned. |
| Leading whitespace | ["  //x"] | ["  "] | Do not trim surviving characters. |
| Nonoverlap | ["x/*/","*/y"] | ["xy"] | Opener cannot overlap a closer. |
| Cross-line concatenation | ["a/*one","mid","end*/b"] | ["ab"] | Preserve the prefix buffer during the block. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Look for competing delimiters and a parsing mode that persists across lines.

### 9.2 Problem-Solving Mental Model

Decide which tokens are meaningful in each state and when a physical line boundary survives.

### 9.3 Key Insight to Remember

Flush only outside a block, and consume each recognized delimiter atomically.

### 9.4 Common Mistakes and Pitfalls

Do not parse nested comments, do not trim whitespace, and do not reset the buffer while a block spans lines.

### 9.5 Interviewer Expectations

Explain lexing state, token precedence, newline suppression, and the exact empty-line criterion.

### 9.6 Pattern Transfer

Finite-state scanning also handles delimiters in simplified lexers when each token's meaning depends on a small lexical context.

### 9.7 Memory Hook

Only recognize the closer while in a block.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**Θ(N+L).** Visit at most N input characters across L lines, skipping delimiter pairs as units. Copy each surviving character at most once into a returned string.

### 10.2 Space Complexity

**O(B) auxiliary.** The buffer holds at most the length B of one reconstructed logical line. **O(R) output.** Returned nonempty strings contain R retained characters and at most R entries.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
| --- | --- | --- |
| Time Complexity | Θ(N+L) | Visit at most N input characters across L lines, skipping delimiter pairs as units. Copy each surviving character at most once into a returned string. |
| Auxiliary Space | O(B) | The buffer holds at most the length B of one reconstructed logical line. |
| Output Space | O(R) | Returned nonempty strings contain R retained characters and at most R entries. |

## 11. Quick Revision Notes

- Pattern: stateful character scan with one-character lookahead.
- Block mode persists across physical lines.
- Emit nonempty preserved text only at surviving boundaries.
- Θ(N+L) time, O(B) auxiliary space.
- Only recognize the closer while in a block.

## 12. References

- [LeetCode 722 — Remove Comments](https://leetcode.com/problems/remove-comments/description/)
