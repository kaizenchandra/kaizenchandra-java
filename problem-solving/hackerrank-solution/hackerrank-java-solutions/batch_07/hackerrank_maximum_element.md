# Problem 159: Maximum Element

## 1. Problem overview

| Attribute | Details |
|---|---|
| Problem number | 159 |
| Platform | HackerRank |
| Problem title | Maximum Element |
| Difficulty | Easy |
| Category | Stacks |
| Primary pattern | Per-depth maximum cache |
| Secondary patterns | Prefix aggregate, LIFO updates |
| Data structures | Primitive maximum stack, result list |
| Programming language | Java |
| Java compatibility | Java 17 target, tested on Java 8, 17 and 21 |
| Optimal time complexity | O(q) |
| Auxiliary space complexity | O(q) |
| Problem URL | [Official challenge](https://www.hackerrank.com/challenges/maximum-element/problem) |
| Verification status | Verified |

## 2. Problem statement

Process push, pop and maximum queries on a stack. A maximum query returns the greatest value currently present and does not remove anything.

## 3. Constraints

There are 1–100,000 operations. Pushed values lie in 1–10⁹, operation types are 1–3 and every operation is valid.

## 4. Input and output format

### Input format

Read the number of operations and then commands 1 x to push, 2 to pop or 3 to query.

### Output format

Return the maximum values in query order. The starter prints each result on its own line.

### Function signature

```java
public static List<Integer> getMax(List<String> operations)
```

### Sample input

Official sample.

```text
10
1 97
2
1 20
2
1 26
1 20
2
3
1 91
3
```

### Sample output

```text
26
91
```

### Sample explanation

The first type-3 command sees the active maximum 26. The next still has that item but has also pushed 91, so it returns 91.

## 5. Interview explanation

The stack only changes at one end. I store the maximum at every depth as I push, so each state can inherit the previous maximum or replace it with the pushed value. Popping just drops the most recent depth, which automatically restores the preceding maximum. The maximum query reads the cached value at the top. The problem never asks me to return the removed element or inspect the actual top value, so the cached maxima alone are sufficient. Duplicate maxima work naturally because each relevant depth has its own entry. Every operation performs constant-size work, and preallocating up to the number of commands avoids structural allocations during the scan.

## 6. Algorithmic intuition and pattern recognition

A pop restores exactly a previous prefix of pushes. Saving an aggregate for each depth recovers it without recomputing.

## 7. Approach 1 — Brute-force solution

### Intuition

Keep an ordinary stack and scan all current values whenever the maximum is requested.

### Algorithm

1. Push or pop values normally.
2. For a maximum query visit the stack entries.
3. Return the largest entry found.

### Pseudocode

```text
push and pop on ordinary stack
query: scan every live value for maximum
```

### Complexity

Time O(q²) worst case. Auxiliary space O(q).

### Limitations

Many queries at a large live depth can repeat the same expensive scan.

## 8. Approach 2 — Improved solution

Maintain a value stack plus a second stack containing only current record maxima.

Time O(q). Auxiliary space O(q). A sparse maximum stack can save space on some workloads but needs duplicate-aware removal and retains values that this contract never reports.

## 9. Approach 3 — Optimal solution

### 9.1 Core insight

The maximum at depth d is enough for all future aggregate queries about that depth.

### 9.2 Algorithm

1. Initialize a maximum array and size zero.
2. On push, store the greater of the new value and preceding depth maximum.
3. On pop, decrement size.
4. On query, return the maximum at size−1.

### 9.3 Data structure selection

The array contains one cached maximum for each live stack depth. Old entries beyond size are overwritten on later pushes.

### 9.4 Pseudocode

```text
push(x): maxAt[size] = max(x,maxAt[size-1]) if nonempty else x; size++
pop(): size--
query(): output maxAt[size-1]
```

### 9.5 Algorithm visualization

Section 12 traces how removing duplicate maxima reveals maxima at successive depths.

## 10. Optimal Java code solution

Replace the supplied `Result` class with the class below. Put its imports with the starter imports and retain the supplied driver.

```java
import java.util.*;

class Result {
    public static List<Integer> getMax(List<String> operations) {
        int[] maxima = new int[operations.size()];
        int size = 0;
        List<Integer> result = new ArrayList<>();
        for (String operation : operations) {
            StringTokenizer tokens = new StringTokenizer(operation);
            String type = tokens.nextToken();
            if (type.equals("1")) {
                int value = Integer.parseInt(tokens.nextToken());
                maxima[size] = size == 0 ? value : Math.max(maxima[size - 1], value);
                size++;
            } else if (type.equals("2")) {
                size--;
            } else {
                result.add(maxima[size - 1]);
            }
        }
        return result;
    }
}
```

## 11. Code walkthrough

- Tokenization treats the one- and two-token operation forms uniformly.
- The first push initializes its maximum with its own value.
- Type 3 appends an answer without updating the stack size.

## 12. Detailed dry run

### Input

```text
9
1 5
1 9
1 9
3
2
3
2
3
2
```

### Initial state

The stack is empty and there are no recorded answers.

### Step-by-step execution

| Step | Current element/state | Operation | Updated state | Result |
|---:|---|---|---|---|
| 1 | Push 5,9,9 | Store prefix maxima | [5,9,9] | — |
| 2 | Query then pop | Return top maximum and drop one depth | [5,9] | 9 |
| 3 | Query then pop | Return top maximum and drop next depth | [5] | 9 |
| 4 | Query then pop | Return last maximum then empty stack | [] | 5 |

### Final output

```text
9
9
5
```

## 13. Proof of correctness

After each command, every occupied maximum slot equals the maximum of the actual stack prefix of that depth. Push extends exactly one prefix and takes the maximum of the previous prefix and new value. Pop restores the previous prefix and leaves its cached maximum intact. A query reads the whole stack's prefix maximum without changing either representation. By induction each reported value is correct.

## 14. Time and space complexity analysis

### Time complexity

For q operations, initialization and one constant-work update per operation give O(q); numbers have bounded digit length.

### Space complexity

The preallocated array holds q slots in the worst case, O(q), plus returned answers.

### Approach comparison

| Approach | Time | Auxiliary space | Trade-off |
|---|---|---|---|
| Baseline | O(q²) worst case | O(q) | Straightforward reference implementation |
| Two-stack maxima | O(q) | O(q) | Also retrieves the actual stack top |
| Recommended | O(q) | O(q) | Constant-time push, pop and maximum |

## 15. Edge cases and boundary conditions

- After popping a maximum the next depth can still contain the same maximum.
- An empty stack can be pushed again without reusing stale state.
- Queries at one-element depth return that element.

## 16. Test cases and expected results

The fixtures below ran locally on all three Java runtimes. Input and output cells preserve line order.

| Test case | Input | Expected output | Purpose | Verification |
|---|---|---|---|---|
| TC01 | 10<br>1 97<br>2<br>1 20<br>2<br>1 26<br>1 20<br>2<br>3<br>1 91<br>3 | 26<br>91 | Official sample | TESTED |
| TC02 | 1<br>1 7 | No output | One valid command | TESTED |
| TC03 | 4<br>1 1000000000<br>1 2<br>3<br>2 | 1000000000 | Large value followed by smaller value | TESTED |
| TC04 | 5<br>1 8<br>2<br>1 3<br>3<br>2 | 3 | Empty then refill | TESTED |
| TC05 | 9<br>1 5<br>1 9<br>1 9<br>3<br>2<br>3<br>2<br>3<br>2 | 9<br>9<br>5 | Detailed dry run | TESTED |
| TC06 | Maximum operation count (generated) | 1000000000… (33333 lines) | Maximum operation count | TESTED |

## 17. Common mistakes and interview pitfalls

- Keeping only the current maximum loses the previous one after it is popped.
- Removing a max on a duplicate pop can discard another live copy.
- Treating operation 3 like removal changes later results.

## 18. Interview follow-up questions and answers

- **How would you also return the actual popped value?** Store value and prefix maximum together or maintain parallel stacks.
- **Could the maximum be read without O(q) preallocation?** Use a dynamically growing primitive array or a deque sized to live depth.
- **How could you return the minimum too?** Cache a second prefix aggregate per depth.

## 19. Key takeaways and revision notes

Cache an aggregate per stack depth when a pop restores an earlier prefix.

- Time O(q).
- Auxiliary space O(q).

## 20. References and validation status

- Official specification and Java starter. [HackerRank — Maximum Element](https://www.hackerrank.com/challenges/maximum-element/problem)
- **VERIFIED**. The public statement and Java submission contract agree for the implemented behavior.
- **COMPILED**. JDK 17 compiled the code in Java 8 and Java 17 release modes.
- **TESTED**. 1 official sample or worked-example fixture(s), 3 additional fixture(s), the dry run and 1 stress or numeric-width fixture(s) passed on each of Java 8, 17 and 21.
- **DIFFERENTIAL_TESTED**. 100 generated comparisons passed on each JVM with seed 1729. The reference used ordinary push and pop with a linear maximum scan on each query.
- HackerRank acceptance **UNVERIFIED**. No platform submission was made.
