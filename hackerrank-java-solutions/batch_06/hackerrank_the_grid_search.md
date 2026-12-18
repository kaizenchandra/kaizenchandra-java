# Problem 145: The Grid Search

## 1. Problem overview

| Attribute | Details |
|---|---|
| Problem number | 145 |
| Platform | HackerRank |
| Problem title | The Grid Search |
| Difficulty | Medium |
| Category | Strings |
| Primary pattern | Aho–Corasick row matching and vertical KMP |
| Secondary patterns | Two-dimensional pattern matching |
| Data structures | Digit automaton, row IDs and per-column KMP state |
| Programming language | Java |
| Java compatibility | Java 17 target, tested on Java 8, 17 and 21 |
| Optimal time complexity | O(RC + rc) |
| Auxiliary space complexity | O(rc + C) |
| Problem URL | [Official challenge](https://www.hackerrank.com/challenges/the-grid-search/problem) |
| Verification status | Verified |

## 2. Problem statement

Given a large rectangular grid of digit strings and a smaller digit grid, decide whether the small grid occurs as a contiguous rectangle with identical row and column order.

## 3. Constraints

There are 1–5 cases. Each dimension is 1–1,000, with r≤R and c≤C. A digit alphabet of size ten permits a dense transition table. Confirming every repeated near-match is too costly in the worst case.

## 4. Input and output format

### Input format

Read t. For each case read R C, then R digit rows, then r c and r pattern rows.

### Output format

Return YES if the pattern occurs at any placement and NO otherwise.

### Function signature

```java
public static String gridSearch(List<String> G, List<String> P)
```

### Sample input

Official sample.

```text
2
10 10
7283455864
6731158619
8988242643
3830589324
2229505813
5633845374
6473530293
7053106601
0834282956
4607924137
3 4
9505
3845
3530
15 15
400453592126560
114213133098692
474386082879648
522356951189169
887109450487496
252802633388782
502771484966748
075975207693780
511799789562806
404007454272504
549043809916080
962410809534811
445893523733475
768705303214174
650629270887160
2 2
99
99
```

### Sample output

```text
YES
NO
```

### Sample explanation

The first grid contains pattern rows 9505, 3845 and 3530 at a single aligned column. The second grid has no 2×2 square of nines.

## 5. Interview explanation

I separate horizontal and vertical matching without relying on hash collisions. First I give each distinct pattern row a numeric ID, sharing the ID for identical rows. A digit Aho–Corasick automaton tells me which pattern row, if any, ends at each grid column. All pattern rows have one common width, so each row-end position has at most one ID. Then, for each possible starting column, I feed the row IDs from top to bottom into a KMP matcher for the pattern's ID sequence. A complete vertical match means every required row appeared in consecutive grid rows at that same column. I retain one vertical state per column and avoid allocating a matrix of IDs. This handles repetitive near-matches in time proportional to total grid and pattern size.

## 6. Algorithmic intuition and pattern recognition

A two-dimensional match becomes a one-dimensional sequence match after replacing each horizontal window by its exact row ID or zero. All vertical states are independent across columns.

## 7. Approach 1 — Brute-force solution

### Intuition

Test every valid top-left placement by comparing all pattern cells.

### Algorithm

1. Enumerate the R−r+1 candidate top rows.
2. Enumerate the C−c+1 candidate left columns.
3. For each placement compare the r×c rectangle to the pattern.

### Pseudocode

```text
for top,left with room for pattern:
    if every G[top+i][left+j] == P[i][j]: return YES
return NO
```

### Complexity

Time O((R−r+1)(C−c+1)rc). Auxiliary space O(1).

### Limitations

Repeated digits can force near-full rectangular comparisons for many different placements.

## 8. Approach 2 — Improved solution

Find pattern row zero in each grid row using substring search, then verify the remaining rows at every occurrence.

Time O(RC + (R−r+1)(C−c+1)rc) worst case. Auxiliary space O(c). With KMP horizontally this eliminates wasted first-row scans, but still rechecks many subsequent rows when the first row is common.

## 9. Approach 3 — Optimal solution

### 9.1 Core insight

Map fixed-width horizontal windows to exact row IDs with an automaton, then match the vertical ID stream at each column with KMP.

### 9.2 Algorithm

1. Insert pattern rows into the digit trie and assign IDs to terminal nodes.
2. Build Aho–Corasick failure links and complete its transitions by BFS.
3. Construct the KMP fallback array for the pattern's row IDs.
4. Read each grid row through the automaton, then update the corresponding column's vertical state with the ID or zero.

### 9.3 Data structure selection

A flat ten-way trie table enables constant-time horizontal transitions. The prefix fallback array handles overlapping vertical candidates, and vertical stores one state per possible start column.

### 9.4 Pseudocode

```text
patternIDs = give IDs to distinct pattern rows
build row automaton and KMP fallback for patternIDs
for grid row:
    state = root
    for column and digit:
        state = transition(state,digit)
        if full-width window exists:
            j = column-c+1
            vertical[j] = KMP step(vertical[j], rowID[state] or 0)
            if vertical[j] == r: return YES
return NO
```

### 9.5 Algorithm visualization

```mermaid
flowchart TD
    A[Enter next digit in the current grid row] --> B[Advance row automaton]
    B --> C{A full-width window ends here?}
    C -->|No| A
    C -->|Yes| D[Read exact pattern row ID or zero]
    D --> E[Advance KMP state at this start column]
    E --> F{All pattern rows matched?}
    F -->|Yes| G[Return YES]
    F -->|No| A
```

## 10. Optimal Java code solution

Replace the supplied `Result` class with the class below. Put its imports with the starter imports and retain the supplied driver.

```java
import java.util.*;

class Result {
    private static final int DIGITS = 10;

    public static String gridSearch(List<String> G, List<String> P) {
        int rows = P.size();
        int width = P.get(0).length();
        int[] pattern = new int[rows];
        RowMatcher matcher = new RowMatcher(rows * width + 1);
        int index = 0;
        for (String row : P) {
            pattern[index++] = matcher.add(row);
        }
        matcher.build();

        int[] fallback = new int[rows];
        for (int i = 1, matched = 0; i < rows; i++) {
            matched = advance(pattern, fallback, matched, pattern[i]);
            fallback[i] = matched;
        }

        int[] vertical = new int[G.get(0).length() - width + 1];
        for (String row : G) {
            int node = 0;
            for (int column = 0; column < row.length(); column++) {
                node = matcher.transition(node, row.charAt(column) - '0');
                if (column >= width - 1) {
                    int start = column - width + 1;
                    int matched = advance(pattern, fallback, vertical[start], matcher.rowId[node]);
                    if (matched == rows) {
                        return "YES";
                    }
                    vertical[start] = matched;
                }
            }
        }
        return "NO";
    }

    private static int advance(int[] pattern, int[] fallback, int matched, int symbol) {
        while (matched > 0 && pattern[matched] != symbol) {
            matched = fallback[matched - 1];
        }
        return pattern[matched] == symbol ? matched + 1 : matched;
    }

    private static class RowMatcher {
        private final int[] edges;
        private final int[] rowId;
        private int nodes = 1;
        private int distinctRows;

        RowMatcher(int capacity) {
            edges = new int[capacity * DIGITS];
            rowId = new int[capacity];
        }

        int add(String row) {
            int node = 0;
            for (int i = 0; i < row.length(); i++) {
                int edge = node * DIGITS + row.charAt(i) - '0';
                if (edges[edge] == 0) {
                    edges[edge] = nodes++;
                }
                node = edges[edge];
            }
            if (rowId[node] == 0) {
                rowId[node] = ++distinctRows;
            }
            return rowId[node];
        }

        int transition(int node, int digit) {
            return edges[node * DIGITS + digit];
        }

        void build() {
            int[] failure = new int[nodes];
            int[] queue = new int[nodes];
            int tail = 0;
            for (int digit = 0; digit < DIGITS; digit++) {
                if (edges[digit] != 0) {
                    queue[tail++] = edges[digit];
                }
            }
            for (int head = 0; head < tail; head++) {
                int node = queue[head];
                for (int digit = 0; digit < DIGITS; digit++) {
                    int edge = node * DIGITS + digit;
                    int fallback = transition(failure[node], digit);
                    if (edges[edge] == 0) {
                        edges[edge] = fallback;
                    } else {
                        int child = edges[edge];
                        failure[child] = fallback;
                        queue[tail++] = child;
                    }
                }
            }
        }
    }
}
```

## 11. Code walkthrough

- The BFS completes a node's transitions using the shallower failure node, whose transitions are already ready.
- With equal-width pattern rows no shorter output has to be propagated along a failure link.
- Each column carries a KMP prefix length across rows. Reset only the horizontal automaton at the start of a new row.

## 12. Detailed dry run

### Input

```text
1
4 5
01212
03434
01212
03434
3 2
12
34
12
```

### Initial state

Row 12 gets ID 1 and row 34 gets ID 2. The pattern ID sequence is [1,2,1]. All four possible start-column states are zero.

### Step-by-step execution

| Step | Current element/state | Operation | Updated state | Result |
|---:|---|---|---|---|
| 1 | Grid row 0 | Automaton emits 1 at start columns 1 and 3 | Vertical states [0,1,0,1] | No complete match |
| 2 | Grid row 1 | Emit 2 at columns 1 and 3 | Vertical states [0,2,0,2] | No complete match |
| 3 | Grid row 2 | Emit 1 at column 1 | Prefix reaches length 3 | YES |

### Final output

```text
YES
```

## 13. Proof of correctness

The horizontal automaton state represents the longest suffix of the processed row that is a trie prefix. An exact row match of width c is a terminal of that length. No trie path is longer, and all terminals are of width c, so reporting the state's terminal ID gives exactly the required ID for each full window. For a fixed start column, its vertical KMP state stores the length of the longest pattern-ID prefix that is a suffix of the IDs seen at that column. The failure links preserve this invariant on mismatch, and the new ID extends it when compatible. Reaching r proves each desired row matched consecutive rows at the same column. Every possible placement corresponds to one such completed state.

## 14. Time and space complexity analysis

### Time complexity

Let R,C be grid dimensions and r,c pattern dimensions. Building the digit automaton costs O(rc) at fixed alphabet size. Horizontal scanning costs O(RC), and KMP is amortized O(R) for each column stream since fallback decreases the state. Total O(RC+rc).

### Space complexity

The trie transitions, IDs and BFS arrays take O(rc) for fixed alphabet size. KMP uses O(r+C) more space. No grid of row IDs is stored.

### Approach comparison

| Approach | Time | Auxiliary space | Trade-off |
|---|---|---|---|
| Baseline | O((R−r+1)(C−c+1)rc) | O(1) | Simple exact checker |
| First-row candidates | O(RC + (R−r+1)(C−c+1)rc) worst case | O(c) | Practical on low-repetition data |
| Recommended | O(RC + rc) | O(rc + C) | Deterministic matching even on repetitive input |

## 15. Edge cases and boundary conditions

- A one-row pattern reduces to exact horizontal row occurrence.
- Identical pattern rows share one ID and remain distinct sequence positions.
- The same row matches at different columns must not be combined vertically.

## 16. Test cases and expected results

The fixtures below ran locally on all three Java runtimes. Input and output cells preserve line order.

| Test case | Input | Expected output | Purpose | Verification |
|---|---|---|---|---|
| TC01 | 2<br>10 10<br>7283455864<br>6731158619<br>8988242643<br>3830589324<br>2229505813<br>5633845374<br>6473530293<br>7053106601<br>0834282956<br>4607924137<br>3 4<br>9505<br>3845<br>3530<br>15 15<br>400453592126560<br>114213133098692<br>474386082879648<br>522356951189169<br>887109450487496<br>252802633388782<br>502771484966748<br>075975207693780<br>511799789562806<br>404007454272504<br>549043809916080<br>962410809534811<br>445893523733475<br>768705303214174<br>650629270887160<br>2 2<br>99<br>99 | YES<br>NO | Official sample | TESTED |
| TC02 | 1<br>1 1<br>7<br>1 1<br>7 | YES | Single-cell match | TESTED |
| TC03 | 1<br>2 3<br>123<br>934<br>2 2<br>12<br>34 | NO | Rows occur but are misaligned | TESTED |
| TC04 | 1<br>2 2<br>12<br>35<br>2 2<br>12<br>34 | NO | Whole-grid mismatch | TESTED |
| TC05 | 1<br>3 3<br>000<br>000<br>000<br>2 2<br>00<br>00 | YES | Overlapping repeated rows | TESTED |
| TC06 | 1<br>4 5<br>01212<br>03434<br>01212<br>03434<br>3 2<br>12<br>34<br>12 | YES | Detailed dry run | TESTED |
| TC07 | Large repetitive grid with late near matches (generated) | NO | Large repetitive grid with late near matches | TESTED |

## 17. Common mistakes and interview pitfalls

- Sharing one KMP state across columns can join misaligned rows.
- Using different IDs for repeated pattern rows makes equal text appear unequal.
- Forgetting horizontal reset at each row creates windows spanning two rows.

## 18. Interview follow-up questions and answers

- **Could you use two-dimensional rolling hashes?** Yes, with candidate verification or an explicitly probabilistic collision model. The automaton solution is deterministic.
- **What if each pattern row had a different width?** The rectangular contract breaks; failure-linked outputs of different lengths would need distinct handling.
- **Why does vertical fallback have linear total cost?** Each advance raises its prefix length by one, and every fallback strictly lowers it.

## 19. Key takeaways and revision notes

Identify horizontal row equality once, then match the row ID sequence independently in each start column.

- Time O(RC + rc).
- Auxiliary space O(rc + C).

## 20. References and validation status

- Official specification and Java starter. [HackerRank — The Grid Search](https://www.hackerrank.com/challenges/the-grid-search/problem)
- **VERIFIED**. The public statement and Java submission contract agree for the implemented behavior.
- **COMPILED**. JDK 17 compiled the code in Java 8 and Java 17 release modes.
- **TESTED**. 1 official sample or worked-example fixture(s), 4 additional fixture(s), the dry run and 1 stress or numeric-width fixture(s) passed on each of Java 8, 17 and 21.
- **DIFFERENTIAL_TESTED**. 100 generated comparisons passed on each JVM with seed 1729. The reference used direct comparison of each candidate subrectangle.
- HackerRank acceptance **UNVERIFIED**. No platform submission was made.
