# Problem 90: Dynamic Array

## 1. Problem overview

| Attribute | Details |
|---|---|
| Problem number | 90 |
| Platform | HackerRank |
| Problem title | Dynamic Array |
| Difficulty | Easy |
| Category | Simulation |
| Primary pattern | Sequential query state |
| Secondary patterns | XOR indexing and dynamic arrays |
| Data structures | Outer list and growable inner lists |
| Programming language | Java |
| Java compatibility | Java 17 target. Executed locally on Java 8, 17, and 21. |
| Optimal time complexity | O(n + q) amortized |
| Auxiliary space complexity | O(n + q) excluding output |
| Problem URL | [Official HackerRank challenge](https://www.hackerrank.com/challenges/dynamic-array/problem) |
| Verification status | Verified |

## 2. Problem statement

Process append and lookup queries on n initially empty sequences. Each query uses x XOR the current lastAnswer to select a sequence. A lookup updates lastAnswer and yields an output.

## 3. Constraints

- 1 ≤ n,q ≤ 100,000.
- 0 ≤ x,y ≤ 10⁹.
- Type 2 never addresses an empty sequence.

The prior lookup result is part of each next query’s index. Process in order and use random-access inner lists.

## 4. Input and output format

### Input format

Read n and q, then q rows with type, x, and y.

### Output format

Return the values produced by type 2 in query order.

### Function signature

```java
public static List<Integer> dynamicArray(int n, List<List<Integer>> queries)
```

### Sample input

The first official sample is shown below.

```text
2 5
1 0 5
1 1 7
1 0 3
2 1 0
2 1 1
```

### Sample output

```text
7
3
```

### Sample explanation

The first lookup reads 7 from sequence 1. That answer changes the sequence chosen for the next lookup, which reads 3.

## 5. Interview explanation

I treat the queries as a state machine. The state comprises the n sequences and lastAnswer, initially zero. For every query I compute its sequence index using the old lastAnswer. An append changes only that selected sequence. A lookup takes y modulo the selected sequence’s current length, reads that element, updates lastAnswer, and records the result. I cannot reorder or prepartition the queries by x because the earlier lookups affect where later operations go. ArrayLists provide amortized constant append and constant indexed reads, so the work after initializing the outer table is linear in the number of queries. A very large y stays safe at lookup time because the offset is reduced using the chosen sequence’s actual length.

## 6. Algorithmic intuition and pattern recognition

When a query’s target depends on the previous result, state updates must be sequenced. The intended simulation is already efficient with the right backing storage.

## 7. Approach 1 — Brute-force solution

### Intuition

Use linked lists as the sequences and walk to each requested offset.

### Algorithm

1. Compute the same state transition per query.
2. Append at the tail or traverse to the lookup index.
3. Write the resulting answers.

### Pseudocode

```text
for query: select sequence; append or walk to y mod length
```

### Complexity

- Time O(n + q²) worst case.
- Auxiliary space O(n + q).

### Limitations

A lookup can linearly traverse an already long list.

## 8. Approach 2 — Improved solution

A lazy outer table can allocate each inner list only on first append. Eager allocation remains within the bound and makes every append target available immediately.

## 9. Approach 3 — Optimal solution

### 9.1 Core insight

Compute the sequence with the previous lastAnswer, then apply exactly one operation.

### 9.2 Algorithm

1. Initialize n empty ArrayLists and lastAnswer=0.
2. Compute (x XOR lastAnswer) mod n per query.
3. Append y for type 1.
4. For type 2 read at y mod selected size, update lastAnswer, and append the output.

### 9.3 Data structure selection

The outer table gives direct access and each inner dynamic array gives amortized append plus indexed lookup.

### 9.4 Pseudocode

```text
for (type,x,y):
    selected = sequences[(x XOR lastAnswer) mod n]
    if append: push y
    else: lastAnswer=selected[y mod size]; emit lastAnswer
```

### 9.5 Algorithm visualization

```mermaid
flowchart TD
    A["Read the next query and lastAnswer"] --> B["Select sequence using XOR then modulo"]
    B --> C{"Append query?"}
    C -->|Yes| D["Append y to the selected sequence"]
    C -->|No| E["Read element at y modulo sequence size"]
    E --> F["Update lastAnswer and record it"]
    D --> G["Continue in input order"]
    F --> G
```

## 10. Optimal Java code solution

Replace the supplied Result class and keep the driver. Put any imports above the class. 

```java
import java.util.ArrayList;
import java.util.List;

class Result {
    public static List<Integer> dynamicArray(int n, List<List<Integer>> queries) {
        List<List<Integer>> sequences = new ArrayList<>(n);
        for (int i = 0; i < n; i++) {
            sequences.add(new ArrayList<>());
        }

        List<Integer> answers = new ArrayList<>();
        int lastAnswer = 0;
        for (List<Integer> query : queries) {
            int type = query.get(0);
            int index = (query.get(1) ^ lastAnswer) % n;
            int y = query.get(2);
            List<Integer> selected = sequences.get(index);
            if (type == 1) {
                selected.add(y);
            } else {
                lastAnswer = selected.get(y % selected.size());
                answers.add(lastAnswer);
            }
        }
        return answers;
    }
}
```

## 11. Code walkthrough

The parentheses put XOR before modulo. A lookup reads a guaranteed nonempty sequence, so its offset is valid.

## 12. Detailed dry run

### Input

```text
2 5
1 0 5
1 1 7
1 0 3
2 1 0
2 1 1
```

### Initial state

Sequences [[],[]], lastAnswer=0.

### Step-by-step execution

| Query | Index | State change | Outputs |
|---|---|---|---|
| 1 0 5 | 0 | seq0=[5] | — |
| 1 1 7 | 1 | seq1=[7] | — |
| 1 0 3 | 0 | seq0=[5,3] | — |
| 2 1 0 | 1 | lastAnswer=7 | 7 |
| 2 1 1 | 0 | lastAnswer=3 | 7,3 |

### Final output

```text
7
3
```

## 13. Proof of correctness

Initially the lists and lastAnswer match the specification. Suppose they match immediately before a query. The code derives the same selected index using the prior answer. An append puts the value at the prescribed end and preserves the answer state. A lookup retrieves the prescribed position and records exactly the new lastAnswer. By induction every intermediate state and returned output is correct.

## 14. Time and space complexity analysis

n is the sequence count and q the number of queries.

### Time complexity

Initialization costs Θ(n). Each append is amortized constant; each lookup uses constant indexed operations. Total amortized time is O(n+q).

### Space complexity

The table has n lists and at most q stored values. The returned lookup values are separate output.

### Approach comparison

| Approach | Time | Auxiliary space | Advantages | Limitations |
|---|---|---|---|---|
| Baseline | O(n + q²) worst case | O(n + q) | Direct correctness reference | A lookup can linearly traverse an already long list. |
| Lazy inner lists | O(n+q) amortized | O(n+q) | Allocates lists only for used sequences | Checks whether a list exists before first append |
| Recommended | O(n + q) amortized | O(n + q) excluding output | Compute the sequence with the previous lastAnswer, then apply exactly one operation. | Uses the verified input contract |

## 15. Edge cases and boundary conditions

- With n=1 all queries choose sequence zero.
- Large y wraps modulo the sequence length.
- No type-2 query gives an empty result list.
- A zero read leaves the XOR operand zero.

## 16. Test cases and expected results

Slashes in test inputs and outputs separate lines. Additional expected results were independently derived and then compared through the Java driver.

| Test | Input | Expected output | Purpose | Verification |
|---|---|---|---|---|
| TC01 | `2 5 / 1 0 5 / 1 1 7 / 1 0 3 / 2 1 0 / 2 1 1` | `7 / 3` | Official sample 1 | TESTED |
| TC02 | `1 4 / 1 0 5 / 1 0 8 / 2 0 7 / 2 0 8` | `8 / 5` | One sequence and modulo offsets | TESTED |
| TC03 | `3 2 / 1 1000000000 1000000000 / 2 1000000000 1000000000` | `1000000000` | Large x and y | TESTED |
| TC04 | `2 2 / 1 0 3 / 1 1 2` | Empty | No lookup | TESTED |
| TC05 | `2 4 / 1 1 7 / 2 1 0 / 1 0 4 / 2 0 1` | `7 / 4` | Answer redirects later append | TESTED |

## 17. Common mistakes and interview pitfalls

- Use XOR rather than addition or exponentiation.
- Use the old lastAnswer for indexing and update only on type 2.
- Modulo by the selected sequence length, not n, for the lookup.

## 18. Interview follow-up questions and answers

- Could operations run in parallel? Their indices depend on preceding lookup results, so ordinary reordering changes semantics.
- Can memory for empty lists be reduced? Allocate lists on demand in an indexed sparse structure.
- Why ArrayList? This workload needs cheap append and indexed reads.

## 19. Key takeaways and revision notes

Preserve the query order and use the latest recorded answer as the next index operand. Time O(n + q) amortized, extra space O(n + q) excluding output.

## 20. References and validation status

- Specification **VERIFIED**. The canonical challenge page supplies the problem statement, difficulty, constraints, examples, and Java starter. [Official HackerRank challenge](https://www.hackerrank.com/challenges/dynamic-array/problem).
- Compilation **COMPILED**. JDK 17 compiled Java 8 and Java 17 builds, which ran locally on Java 8, 17, and 21.
- Samples and additional cases **TESTED**. 1 official sample set, 4 additional cases, the dry run, and 0 separate stress cases passed.
- Differential testing **DIFFERENTIAL_TESTED**. 100 generated comparisons passed with seed 1729. Reference method — Choose legal sequences first, encode their query indices, and compare direct answers.
- HackerRank submission **UNVERIFIED**. No submission was made.
