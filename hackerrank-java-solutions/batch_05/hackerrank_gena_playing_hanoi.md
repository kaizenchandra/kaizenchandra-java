# Problem 124: Gena Playing Hanoi

## 1. Problem overview

| Attribute | Details |
|---|---|
| Problem number | 124 |
| Platform | HackerRank |
| Problem title | Gena Playing Hanoi |
| Difficulty | Medium |
| Category | Graphs |
| Primary pattern | Breadth-first search over packed configurations |
| Secondary patterns | Bit manipulation, implicit state graph |
| Data structures | Primitive queue, visited distances, top-disk array |
| Programming language | Java |
| Java compatibility | Java 17 target, tested on Java 8, 17 and 21 |
| Optimal time complexity | O(n·4ⁿ) |
| Auxiliary space complexity | O(4ⁿ) |
| Problem URL | [Official challenge](https://www.hackerrank.com/challenges/gena/problem) |
| Verification status | Verified |

## 2. Problem statement

Given the current configuration of n disks on four rods, find the minimum moves needed to put every disk on rod 1. A move takes the top disk from one rod and places it on an empty rod or on a larger disk.

## 3. Constraints

There are 1–10 disks, listed in increasing size order, and the rods are labeled 1–4. Legal order on each rod follows disk size, so a configuration needs only one rod ID per disk. At n=10 there are at most 1,048,576 states.

## 4. Input and output format

### Input format

Read n, then n rod labels. The first label locates the smallest disk.

### Output format

Return the shortest number of legal moves as int.

### Function signature

```java
public static int hanoi(List<Integer> posts)
```

### Sample input

Official sample.

```text
3
1 4 1
```

### Sample output

```text
3
```

### Sample explanation

For [1,4,1], move the smallest disk from rod 1 to a spare rod, move disk 2 from rod 4 to rod 1, then place the smallest disk back. That takes 3 moves.

## 5. Interview explanation

I model each legal placement as a graph state and each legal move as an edge of cost one. BFS is a natural choice because I want the fewest moves. Since every rod has its disks in size order, knowing which rod each disk occupies determines the complete state. I encode each rod in two bits and use the integer as an array index. To make neighbors, I find the smallest disk on each rod, then move a top disk to a rod whose top is larger or absent. After a move only one disk's two bits change. With ten disks I have about a million states at most, so fixed primitive arrays let me run BFS without storing millions of boxed objects. If the input code is already zero, I can return immediately. Otherwise visited marks keep every state from being enqueued more than once.

## 6. Algorithmic intuition and pattern recognition

Arbitrary initial configurations remove the simple fixed-start tower recurrence. The bounded search space and uniform legal move cost make shortest-path search direct.

## 7. Approach 1 — Brute-force solution

### Intuition

Run BFS using copied tuples or full lists to represent configurations.

### Algorithm

1. Represent the node as one rod number per disk.
2. Enumerate legal moves using top disks and copy the state for each legal neighbor.
3. Track visited configurations in a hash set and stop at the target.

### Pseudocode

```text
queue = [starting tuple]
while queue not empty:
    state = pop front
    for legal move:
        create edited tuple
        queue if not visited
```

### Complexity

Time O(n·4ⁿ) expected. Auxiliary space O(n·4ⁿ).

### Limitations

The same BFS logic works, but copying and hashing arrays raises allocation and memory costs.

## 8. Approach 2 — Improved solution

Use bidirectional BFS with layers grown from the initial and final configurations.

Time O(n·4ⁿ) worst case. Auxiliary space O(4ⁿ). Moves are reversible, so meeting in the middle can reduce explored states. The one-direction primitive BFS has a simpler distance argument and fits the ten-disk bound.

## 9. Approach 3 — Optimal solution

### 9.1 Core insight

Two bits per disk determine all legal moves and let the queue and visited table store only primitive state IDs.

### 9.2 Algorithm

1. Encode rod 1 as zero and each later rod by its zero-based index.
2. Return zero if the starting code is zero.
3. For each dequeued state find the smallest disk on each rod and enumerate legal top moves.
4. Queue unseen states at the next distance, or return the distance when a move produces code zero.

### 9.3 Data structure selection

A primitive queue stores packed states. The distance array uses zero for unseen and stores visited distances plus one. An array of four minimum disk indices gives all legal moves.

### 9.4 Pseudocode

```text
enqueue(start); distance[start] = 1
while queue not empty:
    state = dequeue()
    top = smallest disk index on each rod, n for empty
    for from,to where top[from] < top[to]:
        next = move top[from] by changing its two bits
        if next == 0: return distance[state]
        if unseen next: mark distance[state]+1 and enqueue
```

### 9.5 Algorithm visualization

```mermaid
flowchart TD
    A[Dequeue packed configuration] --> B[Find smallest disk on each rod]
    B --> C[Enumerate legal top disk moves]
    C --> D{Target code zero?}
    D -->|Yes| E[Return current distance plus one]
    D -->|No| F{Neighbor previously seen?}
    F -->|No| G[Mark and enqueue neighbor]
    F -->|Yes| C
    G --> C
    C -->|Moves exhausted| A
```

## 10. Optimal Java code solution

Replace the supplied `Result` class with the class below. Put its imports with the starter imports and retain the supplied driver.

```java
import java.util.*;

class Result {
    public static int hanoi(List<Integer> posts) {
        int start = 0;
        int disk = 0;
        for (int rod : posts) {
            start |= (rod - 1) << (2 * disk++);
        }
        if (start == 0) {
            return 0;
        }
        int n = posts.size();
        int states = 1 << (2 * n);
        int[] distance = new int[states];
        int[] queue = new int[states];
        int[] top = new int[4];
        int tail = 1;
        queue[0] = start;
        distance[start] = 1;

        for (int head = 0; head < tail; head++) {
            int state = queue[head];
            Arrays.fill(top, n);
            for (int i = 0; i < n; i++) {
                int rod = (state >>> (2 * i)) & 3;
                top[rod] = Math.min(top[rod], i);
            }
            for (int from = 0; from < 4; from++) {
                for (int to = 0; to < 4; to++) {
                    if (top[from] >= top[to]) {
                        continue;
                    }
                    int next = state ^ ((from ^ to) << (2 * top[from]));
                    if (next == 0) {
                        return distance[state];
                    }
                    if (distance[next] == 0) {
                        distance[next] = distance[state] + 1;
                        queue[tail++] = next;
                    }
                }
            }
        }
        throw new IllegalStateException("No path to the target configuration");
    }
}
```

## 11. Code walkthrough

- top uses n as the empty-rod sentinel so any real disk can move onto it.
- XOR with from XOR to changes only the selected disk's rod bits.
- Returning distance[state] when generating the goal is correct because the stored distance is already one greater than the number of moves to state.

## 12. Detailed dry run

### Input

```text
3
2 4 4
```

### Initial state

Start with [2,4,4] in the queue at actual distance zero. The trace follows one shortest branch through the BFS layers. Other configurations also enter the queue.

### Step-by-step execution

| Step | Current element/state | Operation | Updated state | Result |
|---:|---|---|---|---|
| 1 | Depth 0, [2,4,4] | Move disk 2 from rod 4 to rod 3 | Enqueue [2,3,4] at depth 1 | Target unseen |
| 2 | Depth 1, [2,3,4] | Move disk 3 from rod 4 to rod 1 | Enqueue [2,3,1] at depth 2 | Target unseen |
| 3 | Depth 2, [2,3,1] | Move disk 2 to rod 1 | Enqueue [2,1,1] at depth 3 | Target unseen |
| 4 | Depth 3, [2,1,1] | Move disk 1 to rod 1 | Target generated at depth 4 | 4 |

### Final output

```text
4
```

## 13. Proof of correctness

The state encoding is bijective with rod assignments, since size determines ordering within a rod. A rod's minimum disk index is its top. The top-index inequality generates precisely legal moves, so edges are unweighted legal actions. BFS discovers configurations in nondecreasing move distance, marking at enqueue so each is processed at most once. The first generated target is reached in the minimum possible moves. Starting at the target correctly gives zero.

## 14. Time and space complexity analysis

### Time complexity

For n disks there are 4ⁿ states. Finding all top disks costs O(n) per reached state, and checking four-by-four moves costs constant time. Allocating and clearing tables also costs O(4ⁿ).

### Space complexity

The queue and visitation table contain at most one int entry per possible state, O(4ⁿ). The top array has four entries.

### Approach comparison

| Approach | Time | Auxiliary space | Trade-off |
|---|---|---|---|
| Baseline | O(n·4ⁿ) expected | O(n·4ⁿ) | Simple independent state representation |
| Bidirectional BFS | O(n·4ⁿ) worst case | O(4ⁿ) | Fewer explored states in many cases |
| Recommended | O(n·4ⁿ) | O(4ⁿ) | Exact shortest path with compact array-indexed states |

## 15. Edge cases and boundary conditions

- If every disk is already on rod 1 the answer is zero.
- One disk on a different rod moves directly to rod 1.
- A larger disk on rod 1 may be ready even while smaller disks need temporary moves.

## 16. Test cases and expected results

The fixtures below ran locally on all three Java runtimes. Input and output cells preserve line order.

| Test case | Input | Expected output | Purpose | Verification |
|---|---|---|---|---|
| TC01 | 3<br>1 4 1 | 3 | Official sample | TESTED |
| TC02 | 1<br>1 | 0 | Already restored | TESTED |
| TC03 | 1<br>4 | 1 | One move | TESTED |
| TC04 | 2<br>4 4 | 3 | Two disks on rod four | TESTED |
| TC05 | 3<br>2 4 4 | 4 | Detailed dry run | TESTED |
| TC06 | Ten disks moved between complete stacks in the four-rod puzzle (generated) | 49 | Ten disks moved between complete stacks in the four-rod puzzle | TESTED |

## 17. Common mistakes and interview pitfalls

- Trying to move any disk beyond the top creates unreachable states.
- Sorting or renumbering the target rod with the others would change the goal.
- Waiting to mark visits until dequeue can enqueue the same state many times.

## 18. Interview follow-up questions and answers

- **Could spare rods be canonicalized?** Yes. Rods 2–4 can be permuted without changing goal or legal distance, so equivalent states can share a representative.
- **Why does BFS beat DFS for this objective?** BFS processes whole distance layers and proves minimality on first discovery.
- **How would weighted moves change the solution?** Use Dijkstra on the same packed state graph.

## 19. Key takeaways and revision notes

When the exact state space fits, encode configurations compactly and use BFS for minimum unit-cost moves.

- Time O(n·4ⁿ).
- Auxiliary space O(4ⁿ).

## 20. References and validation status

- Official specification and Java starter. [HackerRank — Gena Playing Hanoi](https://www.hackerrank.com/challenges/gena/problem)
- **VERIFIED**. The public statement and Java submission contract agree for the implemented behavior.
- **COMPILED**. JDK 17 compiled the code in Java 8 and Java 17 release modes.
- **TESTED**. 1 official sample fixture(s), 3 additional fixture(s), the dry run and 1 stress or numeric-width fixture(s) passed on each of Java 8, 17 and 21.
- **DIFFERENTIAL_TESTED**. 100 generated comparisons passed on each JVM with seed 1729. The reference used reverse BFS over tuple configurations with explicit rods.
- HackerRank acceptance **UNVERIFIED**. No platform submission was made.
