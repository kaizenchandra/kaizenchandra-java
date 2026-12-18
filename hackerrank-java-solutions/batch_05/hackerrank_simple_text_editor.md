# Problem 103: Simple Text Editor

## 1. Problem overview

| Attribute | Details |
|---|---|
| Problem number | 103 |
| Platform | HackerRank |
| Problem title | Simple Text Editor |
| Difficulty | Medium |
| Category | Stacks |
| Primary pattern | Undo stack of inverse edits |
| Secondary patterns | Mutable text, amortized buffer growth |
| Data structures | StringBuilder, ArrayDeque of edits |
| Programming language | Java |
| Java compatibility | Java 17 target, tested on Java 8, 17 and 21 |
| Optimal time complexity | O(Q + A + D) |
| Auxiliary space complexity | O(Q + A + D) |
| Problem URL | [Official challenge](https://www.hackerrank.com/challenges/simple-text-editor/problem) |
| Verification status | Verified |

## 2. Problem statement

Start with empty text. Operation 1 appends a word, 2 removes a suffix of length k, 3 prints the one-based character k, and 4 reverses the most recent append or deletion that has yet to be undone.

## 3. Constraints

At most 1,000,000 operations. Appended text totals at most 1,000,000 characters and requested deletions total at most 2,000,000. Input text is lowercase ASCII and commands are guaranteed to be executable. Character positions for print and delete are valid within the current text.

## 4. Input and output format

### Input format

Read Q, then Q command lines of the form 1 W, 2 k, 3 k or 4.

### Output format

Print one character on each type-3 line. The other commands produce no output.

### Function signature

```java
public static void main(String[] args) throws IOException
```

### Sample input

Official sample.

```text
8
1 abc
3 3
2 3
1 xy
3 2
4
4
3 1
```

### Sample output

```text
c
y
a
```

### Sample explanation

After appending abc, the first print sees c. Delete abc, append xy and print y. Undo both edits to recover abc, then print a.

## 5. Interview explanation

I keep the text in a StringBuilder and treat undo as a stack of inverse edits. Before appending I record the previous length, because undo only has to truncate to that length. Before deleting I copy the suffix being removed and retain the length left behind. Undo appends that saved suffix to recover the exact prior text. Print is a read, so it never enters the history. Undo itself consumes history without creating another record. This saves copying the full text each time. Each inserted or deleted character is written or copied a constant number of times, and printing a character only requires its converted zero-based index. The memory is proportional to the live buffer and the retained inverse records. Deleting an entire string is fine because its text lives in the undo record.

## 6. Algorithmic intuition and pattern recognition

Every write changes one suffix, and LIFO undo ensures later writes have already been unwound. The text outside that suffix is therefore still correct when the inverse runs.

## 7. Approach 1 — Brute-force solution

### Intuition

Store a complete snapshot before every edit.

### Algorithm

1. Push the old text before append or delete.
2. Create the new text by applying the operation.
3. On undo pop and restore the old snapshot.

### Pseudocode

```text
if edit:
    push copy(text)
    text = edited text
if print: emit text[k-1]
if undo: text = pop()
```

### Complexity

Time O(QM) worst case. Auxiliary space O(QM) worst case.

### Limitations

With maximum live length M, copies duplicate unchanged prefixes on every edit and can exhaust memory.

## 8. Approach 2 — Improved solution

Keep one mutable builder while retaining full snapshots only for history.

Time O(QM) worst case. Auxiliary space O(QM) worst case. Mutations get cheaper, but snapshot creation still reads the unchanged prefix. The useful reduction comes from storing inverse edits.

## 9. Approach 3 — Optimal solution

### 9.1 Core insight

An append is reversed by truncation, and a delete is reversed by restoring the exact removed suffix.

### 9.2 Algorithm

1. Start an empty text builder and undo stack.
2. On append record the old length and add the word.
3. On delete save its suffix and shorten the builder.
4. On print emit the indexed character. On undo pop and apply the inverse.

### 9.3 Data structure selection

StringBuilder gives indexed reads, suffix truncation and amortized appends. ArrayDeque gives LIFO history without a linked node per edit.

### 9.4 Pseudocode

```text
append W: push (length, none); append W
delete k: push (length-k, suffix(k)); truncate k
print k: write text[k-1]
undo: pop (length, suffix); set length; append suffix if saved
```

### 9.5 Algorithm visualization

Section 12 traces both forms of undo and the restored text after each edit.

## 10. Optimal Java code solution

Use the complete program as `Solution.java`. Read from standard input and write to standard output.

```java
import java.io.*;
import java.util.*;

public class Solution {
    public static void main(String[] args) throws IOException {
        BufferedReader input = new BufferedReader(new InputStreamReader(System.in));
        BufferedWriter output = new BufferedWriter(new OutputStreamWriter(System.out));
        int count = Integer.parseInt(input.readLine().trim());
        StringBuilder text = new StringBuilder();
        Deque<Edit> history = new ArrayDeque<>();

        for (int i = 0; i < count; i++) {
            StringTokenizer operation = new StringTokenizer(input.readLine());
            int type = Integer.parseInt(operation.nextToken());
            switch (type) {
                case 1:
                    String appended = operation.nextToken();
                    history.push(new Edit(text.length(), null));
                    text.append(appended);
                    break;
                case 2:
                    int newLength = text.length() - Integer.parseInt(operation.nextToken());
                    history.push(new Edit(newLength, text.substring(newLength)));
                    text.setLength(newLength);
                    break;
                case 3:
                    output.write(text.charAt(Integer.parseInt(operation.nextToken()) - 1));
                    output.newLine();
                    break;
                case 4:
                    Edit edit = history.pop();
                    text.setLength(edit.length);
                    if (edit.suffix != null) {
                        text.append(edit.suffix);
                    }
                    break;
                default:
                    throw new IllegalArgumentException("Unknown operation");
            }
        }
        output.flush();
    }

    private static class Edit {
        final int length;
        final String suffix;

        Edit(int length, String suffix) {
            this.length = length;
            this.suffix = suffix;
        }
    }
}
```

## 11. Code walkthrough

- Each edit record holds the length to which undo first restores the builder.
- For deletes that recorded length already equals the current length when undone, and the saved suffix reconstructs the previous value.
- Prints use buffered output and convert the one-based position exactly once.

## 12. Detailed dry run

### Input

```text
9
1 abc
1 xy
2 3
3 2
4
3 5
4
1 z
3 4
```

### Initial state

The builder, edit history and output are empty. History entries below are shown from oldest to newest.

### Step-by-step execution

| Step | Current element/state | Operation | Updated state | Result |
|---:|---|---|---|---|
| 1 | 1 abc | Save length and append | abc, history [(0, none)] | — |
| 2 | 1 xy | Save length and append | abcxy, history adds (3, none) | — |
| 3 | 2 3 | Save and remove cxy | ab, history adds (2, cxy) | — |
| 4 | 3 2 | Read index 1 | ab, history intact | b |
| 5 | 4 | Restore deleted suffix | abcxy, delete record removed | b |
| 6 | 3 5 | Read index 4 | abcxy, history intact | b, y |
| 7 | 4 | Undo append xy | abc, only first edit remains | b, y |
| 8 | 1 z then 3 4 | Append z and read it | abcz | b, y, z |

### Final output

```text
b
y
z
```

## 13. Proof of correctness

After processing a command, the builder holds the current text and the stack holds inverse records for active edits in their application order. The property is initially true. Appending or deleting preserves it by pushing a record that exactly reverses that edit. A print leaves both unchanged. On undo the top record corresponds to the latest active edit, so restoring its recorded length and suffix recovers the preceding state and removes exactly that edit from history. Therefore every print sees the correct text.

## 14. Time and space complexity analysis

### Time complexity

Q is the operation count, A is total characters appended by commands, D is total characters deleted by commands. Appending and copying suffixes cost O(A + D). Restoring deleted characters adds at most O(D), and each command incurs constant overhead apart from its word length. Total time is O(Q + A + D) amortized.

### Space complexity

The builder uses O(A), history has at most Q records and O(D) suffix characters, and output is buffered. Input is streamed, so O(Q + A + D) auxiliary space suffices.

### Approach comparison

| Approach | Time | Auxiliary space | Trade-off |
|---|---|---|---|
| Baseline | O(QM) worst case | O(QM) worst case | Direct restoration at the cost of copies |
| Mutable snapshots | O(QM) worst case | O(QM) worst case | Simple undo state, expensive snapshots |
| Recommended | O(Q + A + D) | O(Q + A + D) | Stores only information needed to undo |

## 15. Edge cases and boundary conditions

- Deleting the entire buffer leaves an empty builder and a complete saved suffix.
- The same text can be appended after a sequence of undos, creating a new edit history.
- Prints between edits do not consume any undo record.

## 16. Test cases and expected results

The fixtures below ran locally on all three Java runtimes. Input and output cells preserve line order.

| Test case | Input | Expected output | Purpose | Verification |
|---|---|---|---|---|
| TC01 | 8<br>1 abc<br>3 3<br>2 3<br>1 xy<br>3 2<br>4<br>4<br>3 1 | c<br>y<br>a | Official sample | TESTED |
| TC02 | 1<br>1 a | No output | Minimum operation count | TESTED |
| TC03 | 4<br>1 a<br>2 1<br>4<br>3 1 | a | Delete entire text and undo | TESTED |
| TC04 | 5<br>1 abc<br>1 d<br>3 4<br>4<br>3 3 | d<br>c | Undo latest append after prints | TESTED |
| TC05 | 5<br>1 x<br>1 y<br>4<br>1 z<br>3 2 | z | Replacing an undone branch | TESTED |
| TC06 | 9<br>1 abc<br>1 xy<br>2 3<br>3 2<br>4<br>3 5<br>4<br>1 z<br>3 4 | b<br>y<br>z | Detailed dry run | TESTED |
| TC07 | Million-character edit and undo (generated) | z | Million-character edit and undo | TESTED |

## 17. Common mistakes and interview pitfalls

- Recording print or undo as an edit changes which modification gets reversed.
- Deleting before saving the suffix loses the characters needed for undo.
- Using k as a direct builder index shifts every printed character by one.

## 18. Interview follow-up questions and answers

- **How could redo work?** Keep a second stack of redo operations and clear it on a new edit.
- **What changes for edits in the middle?** Keep positions and replaced text. A rope or gap buffer can reduce shifts.
- **Can you stream the commands?** Yes. Only the current text and active undo records are needed.

## 19. Key takeaways and revision notes

For append/delete undo, store the delta. Operations that only read the builder belong outside history.

- Time O(Q + A + D).
- Auxiliary space O(Q + A + D).

## 20. References and validation status

- Official specification and Java starter. [HackerRank — Simple Text Editor](https://www.hackerrank.com/challenges/simple-text-editor/problem)
- **VERIFIED**. The public statement and Java submission contract agree for the implemented behavior.
- **COMPILED**. JDK 17 compiled the code in Java 8 and Java 17 release modes.
- **TESTED**. 1 official sample fixture(s), 4 additional fixture(s), the dry run and 1 stress or numeric-width fixture(s) passed on each of Java 8, 17 and 21.
- **DIFFERENTIAL_TESTED**. 100 generated comparisons passed on each JVM with seed 1729. The reference used complete immutable-text snapshots after every edit.
- HackerRank acceptance **UNVERIFIED**. No platform submission was made.
