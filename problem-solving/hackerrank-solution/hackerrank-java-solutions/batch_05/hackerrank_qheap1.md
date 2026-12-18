# Problem 110: QHEAP1

## 1. Problem overview

| Attribute | Details |
|---|---|
| Problem number | 110 |
| Platform | HackerRank |
| Problem title | QHEAP1 |
| Difficulty | Easy |
| Category | Heaps |
| Primary pattern | Ordered-set minimum and arbitrary deletion |
| Secondary patterns | Balanced search tree |
| Data structures | TreeSet, buffered I/O |
| Programming language | Java |
| Java compatibility | Java 17 target, tested on Java 8, 17 and 21 |
| Optimal time complexity | O(Q log(M+1)) |
| Auxiliary space complexity | O(M) |
| Problem URL | [Official challenge](https://www.hackerrank.com/challenges/qheap1/problem) |
| Verification status | Verified |

## 2. Problem statement

Process a sequence of insert-value, delete-value and print-minimum commands. The collection contains distinct values at every instant. A deletion names a value that is currently stored.

## 3. Constraints

There are 1–100,000 operations and inserted or deleted values are between −10⁹ and 10⁹. A minimum query requires a current element to have a meaningful answer. The implementation follows that operation contract.

## 4. Input and output format

### Input format

Read Q, then Q operations in one of the forms 1 v, 2 v or 3.

### Output format

Print the smallest active value for every type-3 command.

### Function signature

```java
public static void main(String[] args) throws IOException
```

### Sample input

Official sample.

```text
5
1 4
1 9
3
2 4
3
```

### Sample output

```text
4
9
```

### Sample explanation

After inserting 4 and 9 the minimum is 4. Deleting 4 leaves 9.

## 5. Interview explanation

A min-heap handles insertion and minimum access well, but the hard operation is removing a value by identity. Java’s PriorityQueue searches linearly for that value unless I also track heap positions. The statement guarantees that active values are distinct, so a TreeSet is enough. It adds and removes values in logarithmic time and finds the least key without scanning all active elements. It also supports deleting an item and reinserting it later without stale state. I would use an indexed heap instead if the interviewer explicitly wanted constant-time minimum access and was willing to maintain the index mapping. Here the ordered set is the simplest fit for all three commands. The tree stores only currently active elements. For a stream of Q operations and peak size M, total work is at most proportional to Q log(M+1).

## 6. Algorithmic intuition and pattern recognition

Whenever a priority queue needs arbitrary-value removal, look for either an index to each item or an ordered structure with direct lookup by key.

## 7. Approach 1 — Brute-force solution

### Intuition

Keep a list of active values and scan for deletion or minimum.

### Algorithm

1. Append on insertion.
2. Search and remove the named element for deletion.
3. Scan for a minimum for each print query.

### Pseudocode

```text
add v: list.append(v)
delete v: find v in list and remove it
print: scan list for minimum
```

### Complexity

Time O(QM). Auxiliary space O(M).

### Limitations

A long sequence of min queries against a large list repeats the same scan.

## 8. Approach 2 — Improved solution

Use a binary heap plus a hash map from active value to heap index.

Time O(Q log(M+1)) expected. Auxiliary space O(M). An indexed heap provides O(1) minimum access. Each heap swap must update both indices, and map operations have expected constant cost.

## 9. Approach 3 — Optimal solution

### 9.1 Core insight

The published uniqueness guarantee allows the active set and the sorted search structure to be the same object.

### 9.2 Algorithm

1. Start with an empty TreeSet.
2. Insert v for a type-1 query and remove v for a type-2 query.
3. For type 3, write the first key to the output.

### 9.3 Data structure selection

TreeSet maintains keys in ascending order and supports direct key searches. Buffered output writes results incrementally.

### 9.4 Pseudocode

```text
for operation:
    if add: active.add(value)
    if delete: active.remove(value)
    if print: write active.first()
```

### 9.5 Algorithm visualization

Section 12 traces how the active minimum changes after deletion and reinsertion.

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
        TreeSet<Integer> active = new TreeSet<>();
        for (int i = 0; i < count; i++) {
            StringTokenizer query = new StringTokenizer(input.readLine());
            int type = Integer.parseInt(query.nextToken());
            if (type == 1) {
                active.add(Integer.parseInt(query.nextToken()));
            } else if (type == 2) {
                active.remove(Integer.parseInt(query.nextToken()));
            } else {
                output.write(Integer.toString(active.first()));
                output.newLine();
            }
        }
        output.flush();
    }
}
```

## 11. Code walkthrough

- The tokenizer reads the command type before deciding whether a value token exists.
- Unique active values mean add and remove change exactly one element.
- The first sorted value is written as a string to avoid the character overload of BufferedWriter.write.

## 12. Detailed dry run

### Input

```text
8
1 5
1 -2
1 8
3
2 -2
3
1 -2
3
```

### Initial state

The active set is empty.

### Step-by-step execution

| Step | Current element/state | Operation | Updated state | Result |
|---:|---|---|---|---|
| 1 | Insert 5, −2 and 8 | Place keys in ordered set | [−2,5,8] | — |
| 2 | Print | Read first key | [−2,5,8] | −2 |
| 3 | Delete −2, print | Remove the old minimum | [5,8] | 5 |
| 4 | Reinsert −2, print | Restore previous minimum | [−2,5,8] | −2 |

### Final output

```text
-2
5
-2
```

## 13. Proof of correctness

The set starts empty. Every insertion adds exactly the newly active key, and every deletion removes exactly the named active key. Its content therefore equals the active collection after each command. Since the collection is sorted and a print leaves it unchanged, first always produces the required minimum.

## 14. Time and space complexity analysis

### Time complexity

Q is the command count and M the maximum number of simultaneously active values. Search-tree insertions, removals and walking to the first key are O(log(M+1)) per command, yielding O(Q log(M+1)) worst case.

### Space complexity

Only live keys are stored in the TreeSet, O(M), with a bounded-size buffer and one input line at a time.

### Approach comparison

| Approach | Time | Auxiliary space | Trade-off |
|---|---|---|---|
| Baseline | O(QM) | O(M) | Minimal implementation for small inputs |
| Indexed heap | O(Q log(M+1)) expected | O(M) | Constant-time minimum with bookkeeping |
| Recommended | O(Q log(M+1)) | O(M) | Predictable delete-by-value without stale items |

## 15. Edge cases and boundary conditions

- Delete the current minimum and the next key becomes first.
- Negative keys sort before nonnegative keys.
- A key may be reinserted after deletion.

## 16. Test cases and expected results

The fixtures below ran locally on all three Java runtimes. Input and output cells preserve line order.

| Test case | Input | Expected output | Purpose | Verification |
|---|---|---|---|---|
| TC01 | 5<br>1 4<br>1 9<br>3<br>2 4<br>3 | 4  <br>9 | Official sample | TESTED |
| TC02 | 1<br>1 9 | No output | Minimum operation count | TESTED |
| TC03 | 3<br>1 -1000000000<br>1 1000000000<br>3 | -1000000000 | Negative boundary | TESTED |
| TC04 | 5<br>1 1<br>1 2<br>2 2<br>3<br>2 1 | 1 | Delete a nonminimum key | TESTED |
| TC05 | 8<br>1 5<br>1 -2<br>1 8<br>3<br>2 -2<br>3<br>1 -2<br>3 | -2<br>5<br>-2 | Detailed dry run | TESTED |

## 17. Common mistakes and interview pitfalls

- PriorityQueue.remove(value) performs a search and can produce quadratic total work.
- Treating type 3 as having a second token fails on valid input.
- BufferedWriter.write(int) writes a character code. Convert numeric answers to strings.

## 18. Interview follow-up questions and answers

- **How would duplicates change the data structure?** Use a TreeMap from key to multiplicity, decrementing or removing entries on deletion.
- **How can heap deletion by value be made logarithmic?** Keep value-to-index mappings and sift the swapped replacement up or down.
- **Could lazy deletion be used?** Yes, but stale heap entries can outlive deleted values and may require extra memory and careful reinsertion handling.

## 19. Key takeaways and revision notes

Choose an ordered set when minimum and delete-by-value are both required and active values are unique.

- Time O(Q log(M+1)).
- Auxiliary space O(M).

## 20. References and validation status

- Official specification and Java starter. [HackerRank — QHEAP1](https://www.hackerrank.com/challenges/qheap1/problem)
- [Oracle Java 17 TreeSet](https://docs.oracle.com/en/java/javase/17/docs/api/java.base/java/util/TreeSet.html)
- **VERIFIED**. The public statement and Java submission contract agree for the implemented behavior.
- **COMPILED**. JDK 17 compiled the code in Java 8 and Java 17 release modes.
- **TESTED**. 1 official sample fixture(s), 3 additional fixture(s), the dry run and 0 stress or numeric-width fixture(s) passed on each of Java 8, 17 and 21.
- **DIFFERENTIAL_TESTED**. 100 generated comparisons passed on each JVM with seed 1729. The reference used explicit set updates with linear minimum selection.
- HackerRank acceptance **UNVERIFIED**. No platform submission was made.
