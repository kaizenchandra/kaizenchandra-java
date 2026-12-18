# Problem 92: The Full Counting Sort

## 1. Problem overview

| Attribute | Details |
|---|---|
| Problem number | 92 |
| Platform | HackerRank |
| Problem title | The Full Counting Sort |
| Difficulty | Medium |
| Category | Sorting |
| Primary pattern | Stable counting sort |
| Secondary patterns | Prefix offsets and ordered placement |
| Data structures | Bucket offsets and result reference array |
| Programming language | Java |
| Java compatibility | Java 17 target. Executed locally on Java 8, 17, and 21. |
| Optimal time complexity | O(n + U + P) |
| Auxiliary space complexity | O(n + U) |
| Problem URL | [Official HackerRank challenge](https://www.hackerrank.com/challenges/countingsort4/problem) |
| Verification status | Verified |

## 2. Problem statement

Sort key/string records by increasing integer key while preserving input order within equal keys. Replace the strings of records originally in the first half with a dash, then print the sorted strings.

## 3. Constraints

- 1 ≤ n ≤ 1,000,000 and n is even.
- Keys are 0..99.
- Original strings contain 1..10 lowercase English letters.

Track masking by original position and preserve tie order. Use buffered output to avoid building one massive joined string.

## 4. Input and output format

### Input format

Read n and then n lines of key and text.

### Output format

Print one line of space-separated payloads in stable key order.

### Function signature

```java
public static void countSort(List<List<String>> arr)
```

### Sample input

The first official sample is shown below.

```text
20
0 ab
6 cd
0 ef
6 gh
4 ij
0 ab
6 cd
0 ef
6 gh
0 ij
4 that
3 be
0 to
1 be
5 question
1 or
2 not
4 is
2 to
4 the
```

### Sample output

```text
- - - - - to be or not to be - that is the question - - - -
```

### Sample explanation

The official sample emits the key-zero payloads first, maintaining their original positions relative to each other, and substitutes dashes for first-half records.

## 5. Interview explanation

I count how many records use each key and turn those counts into starting positions by exclusive prefix sum. Each key then owns a consecutive block in the output. I scan the input in its original order, replace the first half’s payloads with a dash, and place each payload at its key’s next free position. Advancing a cursor ensures records with equal keys keep their relative order. I use an array of string references so placing the payload does not copy the text. Finally I write the array through a buffered writer with exactly one space between adjacent entries. The data passes are linear since the key domain is fixed. The halfway boundary refers to the input, so I apply the dash substitution before the record takes its sorted slot.

## 6. Algorithmic intuition and pattern recognition

Stable counting sort assigns each key a block and reserves positions within it in input order. Masking uses the original record index, independent of the sorted output position.

## 7. Approach 1 — Brute-force solution

### Intuition

Use a stable comparison sort after substituting dashes.

### Algorithm

1. Record each key and its transformed text.
2. Sort by key with a stable comparison sort.
3. Print the text of each record.

### Pseudocode

```text
mask payloads by input position; stable-sort records by key; print
```

### Complexity

- Time O(n log n + P).
- Auxiliary space O(n).

### Limitations

The bounded key range makes comparison sorting unnecessary.

## 8. Approach 2 — Improved solution

Appending payload strings to per-key buckets is also linear and stable. Prefix offsets instead store them in one contiguous array and avoid many separate lists.

## 9. Approach 3 — Optimal solution

### 9.1 Core insight

The exclusive cumulative count gives each key’s first slot; forward input placement preserves stability.

### 9.2 Algorithm

1. Count occurrences per key.
2. Convert the counts to exclusive prefix offsets.
3. Visit original records in order, mask their payload as needed, and place it at the advancing offset.
4. Stream the result with spaces.

### 9.3 Data structure selection

An int array holds per-key cursors. A String array stores output references and a buffered writer streams the payload text.

### 9.4 Pseudocode

```text
count each key; replace counts by exclusive offsets
for original index i:
    ordered[next[key]++] = dash if i<n/2 else text
print ordered with one separating space
```

### 9.5 Algorithm visualization

The problem-specific trace in section 12 shows the state transitions.

## 10. Optimal Java code solution

Replace the supplied Result class and keep the driver. Put any imports above the class. 

```java
import java.io.BufferedWriter;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.io.UncheckedIOException;
import java.util.List;

class Result {
    public static void countSort(List<List<String>> arr) {
        int[] next = new int[100];
        for (List<String> record : arr) {
            next[Integer.parseInt(record.get(0))]++;
        }
        int start = 0;
        for (int key = 0; key < next.length; key++) {
            int count = next[key];
            next[key] = start;
            start += count;
        }

        String[] ordered = new String[arr.size()];
        int half = arr.size() / 2;
        int index = 0;
        for (List<String> record : arr) {
            int key = Integer.parseInt(record.get(0));
            ordered[next[key]++] = index++ < half ? "-" : record.get(1);
        }

        try {
            BufferedWriter output = new BufferedWriter(new OutputStreamWriter(System.out));
            for (int i = 0; i < ordered.length; i++) {
                if (i > 0) {
                    output.write(' ');
                }
                output.write(ordered[i]);
            }
            output.newLine();
            output.flush();
        } catch (IOException error) {
            throw new UncheckedIOException(error);
        }
    }
}
```

## 11. Code walkthrough

After exclusive prefix construction the count array is reused as mutable cursors. The output routine flushes but does not close the supplied stdout stream.

## 12. Detailed dry run

### Input

```text
6
2 a
0 b
2 c
0 d
2 e
0 f
```

### Initial state

Counts are key 0→3 and key 2→3. Start offsets are 0 and 3. Mask original indices 0,1,2.

### Step-by-step execution

| Input index | Key | Payload | Output slot |
|---|---|---|---|
| 0 | 2 | dash | 3 |
| 1 | 0 | dash | 0 |
| 2 | 2 | dash | 4 |
| 3 | 0 | d | 1 |
| 4 | 2 | e | 5 |
| 5 | 0 | f | 2 |

### Final output

```text
- d f - - e
```

## 13. Proof of correctness

The block for key x begins after all records with keys less than x and has exactly its frequency as length. Every record uses the next free position in its own block, so increasing keys appear in order. Input-forward assignment means that among equal keys earlier records obtain smaller positions, which establishes stability. Payload replacement occurs before each placement using the original index and cannot affect the order.

## 14. Time and space complexity analysis

n is the record count, U=100 is the number of key bins, and P counts printed characters and separators.

### Time complexity

Counting and placing need O(n) time because keys have at most two digits. Offsets cost O(U), and output costs O(P).

### Space complexity

The reference array takes O(n), the bucket cursor array O(U), and the writer uses a bounded buffer. It reuses existing payload strings.

### Approach comparison

| Approach | Time | Auxiliary space | Advantages | Limitations |
|---|---|---|---|---|
| Baseline | O(n log n + P) | O(n) | Direct correctness reference | The bounded key range makes comparison sorting unnecessary. |
| Stable payload buckets | O(n+U+P) | O(n+U) | Appends directly to each key | Uses multiple bucket lists |
| Recommended | O(n + U + P) | O(n + U) | The exclusive cumulative count gives each key’s first slot; forward input placement preserves stability. | Uses the verified input contract |

## 15. Edge cases and boundary conditions

- All keys equal must leave the surviving strings in original order.
- Keys 0 and 99 are allowed.
- Exactly the first n/2 inputs are replaced.
- The smallest legal even input has two records.

## 16. Test cases and expected results

Slashes in test inputs and outputs separate lines. Additional expected results were independently derived and then compared through the Java driver.

| Test | Input | Expected output | Purpose | Verification |
|---|---|---|---|---|
| TC01 | `20 / 0 ab / 6 cd / 0 ef / 6 gh / 4 ij / 0 ab / 6 cd / 0 ef / 6 gh / 0 ij / 4 that / 3 be / 0 to / 1 be / 5 question / 1 or / 2 not / 4 is / 2 to / 4 the` | `- - - - - to be or not to be - that is the question - - - -` | Official sample 1 | TESTED |
| TC02 | `2 / 0 x / 0 y` | `- y` | Two identical keys | TESTED |
| TC03 | `2 / 99 x / 0 y` | `y -` | Original masking precedes sorting | TESTED |
| TC04 | `6 / 2 a / 2 b / 2 c / 2 d / 2 e / 2 f` | `- - - d e f` | All tied surviving words | TESTED |
| TC05 | `6 / 2 a / 0 b / 2 c / 0 d / 2 e / 0 f` | `- d f - - e` | Interleaved keys | TESTED |

## 17. Common mistakes and interview pitfalls

- Mask by original index, not sorted index.
- Use exclusive offsets, not inclusive ends, when placing forward.
- Avoid iterating a hash map to choose output order.

## 18. Interview follow-up questions and answers

- Could the sort write into per-key queues instead? Yes, appending preserves per-key arrival order.
- How can you avoid copying long payloads? Store references and write each token directly.
- What if keys had a wider signed range? Compress or sort distinct keys before assigning offsets.

## 19. Key takeaways and revision notes

Count keys, reserve each block, and place original records in forward order. Time O(n + U + P), extra space O(n + U).

## 20. References and validation status

- Specification **VERIFIED**. The canonical challenge page supplies the problem statement, difficulty, constraints, examples, and Java starter. [Official HackerRank challenge](https://www.hackerrank.com/challenges/countingsort4/problem).
- Compilation **COMPILED**. JDK 17 compiled Java 8 and Java 17 builds, which ran locally on Java 8, 17, and 21.
- Samples and additional cases **TESTED**. 1 official sample set, 4 additional cases, the dry run, and 1 separate stress case passed.
- Differential testing **DIFFERENTIAL_TESTED**. 100 generated comparisons passed with seed 1729. Reference method — Use a stable comparison ordering indexed by original position.
- HackerRank submission **UNVERIFIED**. No submission was made.
