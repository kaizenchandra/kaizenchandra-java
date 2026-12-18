# Problem 1: Balanced Brackets

## 1. Problem overview

| Attribute | Details |
|---|---|
| Problem number | 1 |
| Platform | HackerRank |
| Problem title | Balanced Brackets |
| Difficulty | Medium |
| Category | Stacks |
| Primary pattern | Stack matching |
| Secondary patterns | Prefix invariants |
| Data structures | Primitive character stack |
| Programming language | Java |
| Java compatibility | Java 17 target. Execution checked on Java 8, 17 and 21. |
| Optimal time complexity | O(n) |
| Auxiliary space complexity | O(n) |
| Problem URL | [Official HackerRank challenge](https://www.hackerrank.com/challenges/balanced-brackets/problem) |
| Verification status | Verified |

## 2. Problem statement

For each string of curly, square and round brackets, decide whether every opening bracket closes with the same type and pairs nest properly. Return `YES` for a balanced string and `NO` otherwise.

## 3. Constraints

- 1 to 1,000 strings.
- 1 to 1,000 characters per string.
- Only the six bracket characters are permitted.

Quadratic reduction can repeatedly copy strings. A primitive stack handles deeply nested expressions without recursion or boxing.

## 4. Input and output format

### Input format

Read the number of strings, then one string per line.

### Output format

Return an uppercase decision for each string. The driver writes one line per decision.

### Function signature


```java
public static String isBalanced(String s)
```

The first official example is shown below.

### Sample input


```text
3
{[()]}
{[(])}
{{[[(())]]}}
```

### Sample output


```text
YES
NO
YES
```

### Sample explanation

The first and third strings close in reverse opening order. The second attempts to close a square bracket while a parenthesis is still open.

## 5. Interview explanation

Each closer has to match the most recent opener that is still waiting. Counts alone miss crossings such as `([)]`. I could delete adjacent matched pairs until none remain, but repeatedly searching and rebuilding the string costs quadratic time. I scan once and push the expected closing character for each opener. Every actual closer must match the top, and once the scan finishes the stack must be empty. This works because any open bracket above the intended match has to close first. A primitive character array avoids boxing. The scan takes linear time with linear worst-case stack storage. I use crossed delimiters to show why order matters, and a string of only opening delimiters to show why the final empty-stack test is necessary.

## 6. Algorithmic intuition and pattern recognition

Nested obligations close last-in, first-out. Storing expected closers makes comparison independent of how many bracket types exist. Use the same pattern for nested markup or parser delimiters after tokenization.

## 7. Approach 1 — Brute-force solution

### Intuition

Repeatedly erase adjacent matching pairs.

### Algorithm

1. Find a matching adjacent pair and erase it.
2. Repeat until no such pair remains.
3. Accept exactly when the remaining string is empty.

### Pseudocode


```text
while an adjacent matching pair exists:
    erase that pair
return whether the string is empty
```

### Complexity

- Time O(n²).
- Auxiliary space O(n).

### Limitations

Every valid nonempty string has an innermost pair. Each erasure may require a new scan and string copy.

## 8. Approach 2 — Improved solution

Adjacent-pair reduction can be performed online using the recommended stack.

## 9. Approach 3 — Optimal solution

### 9.1 Core insight

For every viable prefix, only the latest unmatched opening bracket can be closed next.

### 9.2 Algorithm

1. Scan characters left to right.
2. Push the expected closer for each opener.
3. Reject a closer if the stack is empty or the top differs. Otherwise pop.
4. Accept exactly when no expected closers remain.

### 9.3 Data structure selection

A `char[]` holds at most one pending closer per character. The count of entries is also the next write position.

### 9.4 Pseudocode


```text
for character in s:
    if opening: push its closing partner
    else if empty or pop() differs: return NO
return YES if empty, else NO
```

### 9.5 Algorithm visualization

The state transitions are shown in the dry-run table in section 12.

## 10. Optimal Java code solution

Replace the starter `Result` class with this class. Keep the supplied `Solution` driver. 


```java
class Result {
    public static String isBalanced(String s) {
        char[] expected = new char[s.length()];
        int size = 0;
        for (int i = 0; i < s.length(); i++) {
            char bracket = s.charAt(i);
            switch (bracket) {
                case '(': expected[size++] = ')'; break;
                case '[': expected[size++] = ']'; break;
                case '{': expected[size++] = '}'; break;
                default:
                    if (size == 0 || expected[--size] != bracket) {
                        return "NO";
                    }
            }
        }
        return size == 0 ? "YES" : "NO";
    }
}
```

## 11. Code walkthrough

The switch translates each opener into one obligation. Short-circuit evaluation protects the array access when the stack is empty. The decrement exposes the top entry and removes it from the live region after a successful match.

## 12. Detailed dry run

### Input


```text
1
([]{})
```

### Initial state

No expected closing characters are pending.

### Step-by-step execution

| Index | Character | Operation | Pending closers from bottom to top |
|---:|---|---|---|
| 0 | `(` | Push `)` | `)` |
| 1 | `[` | Push `]` | `), ]` |
| 2 | `]` | Match and pop | `)` |
| 3 | `{` | Push `}` | `), }` |
| 4 | `}` | Match and pop | `)` |
| 5 | `)` | Match and pop | Empty |

### Final output


```text
YES
```

## 13. Proof of correctness

The empty prefix has no unmatched openers. Processing an opener adds exactly one required closer. A matching closer discharges the latest requirement and preserves nesting. On a mismatch, closing any earlier opener crosses the latest one, so no suffix can repair the prefix. At termination an empty stack means all obligations were discharged and every pair was properly nested.

## 14. Time and space complexity analysis

Let n be the length of one string.

### Time complexity

Each inspected character takes constant time. Worst-case inspection is linear and some invalid strings return early. A worst-case decision can depend on the last character.

### Space complexity

The array reserves n characters. Input and the constant-sized return value are separate. There is no recursion.

### Approach comparison

| Approach | Time complexity | Auxiliary space | Advantages | Limitations |
|---|---|---|---|---|
| Baseline | O(n²) | O(n) | Easy to model | Repeated searches and copies |
| Recommended | O(n) | O(n) | One pass over the brackets | Linear reserved capacity |

## 15. Edge cases and boundary conditions

- A lone closer fails immediately.
- A lone opener remains on the stack.
- Repeated bracket types are allowed.
- A prefix of 500 openers can be closed in reverse order at the maximum length.

## 16. Test cases and expected results

A slash in the input or output column separates lines. Every listed case was executed locally through the HackerRank Java 8 starter driver. Additional examples were independently derived before execution.

| Test case | Input | Expected output | Purpose | Verification |
|---|---|---|---|---|
| TC01 | `3 / {[()]} / {[(])} / {{[[(())]]}}` | `YES / NO / YES` | Official sample 1 | TESTED |
| TC02 | `1 / (` | `NO` | Single opener | TESTED |
| TC03 | `1 / ]` | `NO` | Starts with closer | TESTED |
| TC04 | `1 / []{}()` | `YES` | Adjacent pairs | TESTED |
| TC05 | `1 / ([)]` | `NO` | Crossing pairs | TESTED |

## 17. Common mistakes and interview pitfalls

- Checking only counts misses crossing pairs.
- Always check the pending count before accessing the top.
- A scan that matches every closer still needs the final empty-stack check.

## 18. Interview follow-up questions and answers

- Can you stream the input? Yes. Use a growable stack and retain the pending closers across chunks.
- Does one bracket type need a stack? A depth counter suffices since every obligation has the same type.
- How would you report the first violation? Return the mismatch offset and store opener offsets to diagnose unclosed brackets.

## 19. Key takeaways and revision notes

When delimiters nest, push what should close next. A valid prefix never closes out of order. Time O(n), auxiliary space O(n).

## 20. References and validation status

- Specification **VERIFIED**. The canonical challenge page supplies the statement, constraints, samples, and Java 8 starter. [HackerRank challenge](https://www.hackerrank.com/challenges/balanced-brackets/problem).
- Java **COMPILED**. JDK 17 built the assembled starter with both `--release 8` and `--release 17`. The Java 8 build ran on JDK 8. The Java 17 build ran on JDK 17 and JDK 21.
- Official samples **TESTED**. 1 official sample input/output sets passed.
- Additional cases **TESTED**. 4 table cases and the dry run passed. 1 stress cases passed.
- Differential testing **DIFFERENTIAL_TESTED**. 100 generated stdin cases matched an independent reference using seed 1729. Reference method — Repeated deletion of adjacent matching bracket pairs.
- HackerRank submission **UNVERIFIED**. No submission was made.
- Java reference. [Java 17 ArrayDeque API for the growable-stack variation](https://docs.oracle.com/en/java/javase/17/docs/api/java.base/java/util/ArrayDeque.html).
