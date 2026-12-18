# Problem 190: Count Luck

## 1. Problem overview

| Attribute | Details |
|---|---|
| Problem number | 190 |
| Platform | HackerRank |
| Problem title | Count Luck |
| Difficulty | Medium |
| Category | Graphs |
| Primary pattern | Recover the unique route and count branch points |
| Secondary patterns | Grid BFS, predecessor reconstruction |
| Data structures | Parent, degree and queue arrays |
| Programming language | Java |
| Java compatibility | Java 17 target, tested on Java 8, 17 and 21 |
| Optimal time complexity | O(RC) |
| Auxiliary space complexity | O(RC) |
| Problem URL | [Official challenge](https://www.hackerrank.com/challenges/count-luck/problem) |
| Verification status | Verified |

## 2. Problem statement

Move orthogonally through a grid from M to the portkey *. X cells are blocked. On the unique successful route, a wand wave is needed whenever there is more than one available forward direction. Compare the number of waves with the supplied guess.

## 3. Constraints

There are 1–10 cases, grid dimensions are 1–100, and 0≤k≤10,000. Each forest has one start and one goal, with exactly one route between them. Do not count the goal as a decision point.

## 4. Input and output format

### Input format

Read t; for each case read R C, then R grid rows and the integer k.

### Output format

Return Impressed if the wave count equals k, or exactly Oops! otherwise.

### Function signature

```java
public static String countLuck(List<String> matrix, int k)
```

### Sample input

Official sample.

```text
3
2 3
*.M
.X.
1
4 11
.X.X......X
.X*.X.XXX.X
.XX.X.XM...
......XXXX.
3
4 11
.X.X......X
.X*.X.XXX.X
.XX.X.XM...
......XXXX.
4
```

### Sample output

```text
Impressed
Impressed
Oops!
```

### Sample explanation

The first forest requires one wave. The larger forest requires three, so its guesses three and four yield Impressed and Oops! respectively.

## 5. Interview explanation

I separate finding the route from judging the decisions along it. I run BFS through open cells, keeping a parent for each discovered cell. The input guarantees a unique route, so the parent chain from the goal gives exactly that route. At a visited route cell I need to count the directions the travelers could take before knowing which one is correct. That includes dead-end branches. At the start I use all open neighbors, and at later route cells I exclude the previous cell. There cannot be another already visited route neighbor, because an edge to an earlier nonconsecutive route cell would create a second path to the goal. I exclude the goal itself and compare the number of branching cells to the guess.

## 6. Algorithmic intuition and pattern recognition

The search reveals the route, but the game counts choices visible at route cells, including directions that ultimately fail.

## 7. Approach 1 — Brute-force solution

### Intuition

Enumerate simple paths and trace possible decisions until a route reaches the goal.

### Algorithm

1. Start at M with an empty path history.
2. Try open neighbors that are not already on the current path.
3. Accumulate a wave whenever multiple forward moves exist and record the successful trace.

### Pseudocode

```text
DFS(cell,path,waves):
    if target: return waves
    choices = open neighbors not in path
    try each choice with waves + (choices.size > 1)
```

### Complexity

Time Exponential in reachable cells worst case. Auxiliary space O(RC).

### Limitations

Exploring simple paths can repeatedly revisit cycles in dead-end subgraphs. A recursive traversal can also exceed the call stack.

## 8. Approach 2 — Improved solution

Use DFS with a global visited array to recover the route, then count open neighbors on it.

Time O(RC). Auxiliary space O(RC). This is equally efficient. Iterative BFS makes parent recording and depth safety straightforward.

## 9. Approach 3 — Optimal solution

### 9.1 Core insight

On the unique route, open degree minus the immediate predecessor is exactly the number of available forward choices.

### 9.2 Algorithm

1. Identify start and goal while reading the grid.
2. Run BFS, recording the parent of discovered cells and each expanded cell's open degree.
3. Walk the goal’s parent chain back to the start.
4. Count cells with more than one forward choice, excluding the goal, and compare to k.

### 9.3 Data structure selection

Flat cell indices make the parent, degree and queue arrays compact.

### 9.4 Pseudocode

```text
BFS from start, recording parent and count of open neighbors
for cell on parents from parent[goal] back to start:
    choices = degree[cell] - (0 at start, else 1)
    if choices > 1: waves++
return Impressed if waves == k else Oops!
```

### 9.5 Algorithm visualization

```mermaid
flowchart TD
    A[Find start and portkey] --> B[Explore open cells and save parents]
    B --> C[Walk the parent chain back from the goal]
    C --> D[Count open choices at each route cell]
    D --> E[Exclude the entry direction except at start]
    E --> F[Compare branch count with the guess]
```

## 10. Optimal Java code solution

Replace the supplied `Result` class with the class below. Put its imports with the starter imports and retain the supplied driver.

```java
import java.util.*;

class Result {
    private static final int[] DR = {-1, 1, 0, 0};
    private static final int[] DC = {0, 0, -1, 1};

    public static String countLuck(List<String> matrix, int k) {
        int rows = matrix.size();
        int columns = matrix.get(0).length();
        char[][] maze = new char[rows][];
        int start = -1;
        int end = -1;
        int row = 0;
        for (String line : matrix) {
            maze[row] = line.toCharArray();
            int entrance = line.indexOf('M');
            int portkey = line.indexOf('*');
            if (entrance >= 0) {
                start = row * columns + entrance;
            }
            if (portkey >= 0) {
                end = row * columns + portkey;
            }
            row++;
        }

        int[] parent = new int[rows * columns];
        Arrays.fill(parent, -1);
        int[] degree = new int[parent.length];
        int[] queue = new int[parent.length];
        int size = 1;
        queue[0] = start;
        parent[start] = start;
        for (int head = 0; head < size; head++) {
            int cell = queue[head];
            if (cell == end) {
                break;
            }
            for (int d = 0; d < DR.length; d++) {
                int r = cell / columns + DR[d];
                int c = cell % columns + DC[d];
                if (r >= 0 && r < rows && c >= 0 && c < columns && maze[r][c] != 'X') {
                    degree[cell]++;
                    int next = r * columns + c;
                    if (parent[next] == -1) {
                        parent[next] = cell;
                        queue[size++] = next;
                    }
                }
            }
        }

        int waves = 0;
        for (int cell = parent[end]; ; cell = parent[cell]) {
            int choices = degree[cell] - (cell == start ? 0 : 1);
            if (choices > 1) {
                waves++;
            }
            if (cell == start) {
                break;
            }
        }
        return waves == k ? "Impressed" : "Oops!";
    }
}
```

## 11. Code walkthrough

- The visit table stores parent indices to support route reconstruction.
- The portkey is never counted, so BFS can stop when it is dequeued.
- Degree is counted independently of what BFS already discovered.

## 12. Detailed dry run

### Input

```text
1
3 5
XX.XX
M...*
X.XXX
2
```

### Initial state

M is at (1,0). The portkey is at (1,4). The unique route runs along the middle row.

### Step-by-step execution

| Step | Current element/state | Operation | Updated state | Result |
|---:|---|---|---|---|
| 1 | At M | One open direction toward (1,1) | Choices 1 | 0 waves |
| 2 | At (1,1) | Exclude the left predecessor, keep right and down | Choices 2 | 1 wave |
| 3 | At (1,2) | Exclude the left predecessor, keep right and up | Choices 2 | 2 waves |
| 4 | At (1,3) then goal | One forward choice, skip the goal | Total 2 | Impressed |

### Final output

```text
Impressed
```

## 13. Proof of correctness

BFS produces a simple parent path from the start to the portkey. Since the route is unique, that path is the one being evaluated. A nonconsecutive edge between vertices on this path would create an alternative route by bypassing the intervening segment. Therefore at any internal route cell only its immediate predecessor is an earlier visited route neighbor. All other open neighbors are available choices, whether or not they reach the goal. Removing the predecessor from degree, excluding the goal and counting choices greater than one exactly matches the rule.

## 14. Time and space complexity analysis

### Time complexity

For R rows and C columns, there are RC cells and at most four neighbors each. Traversal and reconstruction cost O(RC).

### Space complexity

Grid storage, parent and degree tables and the queue take O(RC) auxiliary space.

### Approach comparison

| Approach | Time | Auxiliary space | Trade-off |
|---|---|---|---|
| Baseline | Exponential in reachable cells worst case | O(RC) | Exact small-maze search |
| Visited DFS and route recovery | O(RC) | O(RC) | Any traversal works under path uniqueness |
| Recommended | O(RC) | O(RC) | Counts decisions only along the actual route |

## 15. Edge cases and boundary conditions

- A straight single corridor can have zero waves.
- The start may itself have multiple choices.
- A dead end can create a wave at its junction even though it is absent from the successful route.

## 16. Test cases and expected results

The fixtures below ran locally on all three Java runtimes. Input and output cells preserve line order.

| Test case | Input | Expected output | Purpose | Verification |
|---|---|---|---|---|
| TC01 | 3<br>2 3<br>*.M<br>.X.<br>1<br>4 11<br>.X.X......X<br>.X*.X.XXX.X<br>.XX.X.XM...<br>......XXXX.<br>3<br>4 11<br>.X.X......X<br>.X*.X.XXX.X<br>.XX.X.XM...<br>......XXXX.<br>4 | Impressed<br>Impressed<br>Oops! | Official sample | TESTED |
| TC02 | 1<br>1 4<br>M..*<br>0 | Impressed | No branching in a corridor | TESTED |
| TC03 | 1<br>2 3<br>M.*<br>.XX<br>1 | Impressed | Start itself branches | TESTED |
| TC04 | 1<br>2 2<br>M.<br>X*<br>1 | Oops! | One turn is not a decision by itself | TESTED |
| TC05 | 1<br>3 5<br>XX.XX<br>M...*<br>X.XXX<br>2 | Impressed | Detailed dry run | TESTED |
| TC06 | Maximum grid with one corridor (generated) | Impressed | Maximum grid with one corridor | TESTED |

## 17. Common mistakes and interview pitfalls

- Counting branches in the whole explored maze overstates the route's decisions.
- Treating previously discovered BFS neighbors as unavailable confuses search state with the travelers’ history.
- Subtracting a predecessor from the start loses a possible initial wave.

## 18. Interview follow-up questions and answers

- **What if multiple valid routes existed?** The problem would need a specified path or an objective across routes instead of using one arbitrary parent path.
- **Can you return the wave locations?** Save the route cells whose forward choice count exceeds one.
- **Why can degrees include dead ends?** The travelers need guidance at a junction before knowing which offered direction reaches the goal.

## 19. Key takeaways and revision notes

Find the unique route first, then count its forward choices using geometry rather than BFS discovery order.

- Time O(RC).
- Auxiliary space O(RC).

## 20. References and validation status

- Official specification and Java starter. [HackerRank — Count Luck](https://www.hackerrank.com/challenges/count-luck/problem)
- **VERIFIED**. The public statement and Java submission contract agree for the implemented behavior.
- **COMPILED**. JDK 17 compiled the code in Java 8 and Java 17 release modes.
- **TESTED**. 1 official sample or worked-example fixture(s), 3 additional fixture(s), the dry run and 1 stress or numeric-width fixture(s) passed on each of Java 8, 17 and 21.
- **DIFFERENTIAL_TESTED**. 100 generated comparisons passed on each JVM with seed 1729. The reference used simple-path enumeration on small generated forests with independent branching counts.
- HackerRank acceptance **UNVERIFIED**. No platform submission was made.
