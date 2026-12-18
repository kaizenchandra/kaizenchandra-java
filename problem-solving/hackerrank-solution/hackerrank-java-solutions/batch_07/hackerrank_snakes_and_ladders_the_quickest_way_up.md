# Problem 163: Snakes and Ladders: The Quickest Way Up

## 1. Problem overview

| Attribute | Details |
|---|---|
| Problem number | 163 |
| Platform | HackerRank |
| Problem title | Snakes and Ladders: The Quickest Way Up |
| Difficulty | Medium |
| Category | Graphs |
| Primary pattern | Breadth-first search over board squares |
| Secondary patterns | Implicit graph, mandatory transitions |
| Data structures | Jump table, distances and queue |
| Programming language | Java |
| Java compatibility | Java 17 target, tested on Java 8, 17 and 21 |
| Optimal time complexity | O(BD+J) |
| Auxiliary space complexity | O(B) |
| Problem URL | [Official challenge](https://www.hackerrank.com/challenges/the-quickest-way-up/problem) |
| Verification status | Verified |

## 2. Problem statement

Start on square 1. Choose any die result from 1 through 6 on each roll. Landing on a ladder or snake immediately moves you to its other end. Find the minimum rolls to reach 100 exactly, or return −1 if it is impossible.

## 3. Constraints

There are 1–10 boards. Each has 100 squares and 1–15 ladders and 1–15 snakes, with distinct endpoints. The first and last squares do not start jumps.

## 4. Input and output format

### Input format

Read t. For each case read the ladder count and endpoint pairs, then snake count and endpoint pairs.

### Output format

Return the least number of rolls or -1.

### Function signature

```java
public static int quickestWayUp(List<List<Integer>> ladders, List<List<Integer>> snakes)
```

### Sample input

Official sample.

```text
2
3
32 62
42 68
12 98
7
95 13
97 25
93 37
79 27
75 19
49 47
67 17
4
8 52
6 80
26 42
2 72
9
51 19
39 11
37 29
81 3
59 5
79 23
53 7
43 33
77 21
```

### Sample output

```text
3
5
```

### Sample explanation

In the first board, rolls 5 and 6 reach square 12. The ladder moves the player to 98, and a roll of 2 finishes in three rolls. The other sample needs five rolls.

## 5. Interview explanation

I treat a square where the player can start a new roll as a graph vertex. Trying any legal die value leads to a landing square, and an attached snake or ladder changes that landing to its destination as part of the same move. Each such edge therefore costs one roll, so breadth-first search gives the shortest sequence. I use a jump table for constant-time redirection and mark visited states after redirection, because those are the locations that determine future options. Overshoots can be ignored; they would leave the player on the same square and add a roll. If the queue empties without reaching one hundred, no sequence can reach it.

## 6. Algorithmic intuition and pattern recognition

A move is one die roll plus its mandatory redirect. Define graph edges at that granularity so shortest distance equals rolls.

## 7. Approach 1 — Brute-force solution

### Intuition

Enumerate sequences of die rolls with increasing lengths until reaching the target.

### Algorithm

1. Generate each possible sequence of rolls for a candidate depth.
2. Simulate all mandatory jumps.
3. Stop on the first successful depth, with a finite cutoff based on board states.

### Pseudocode

```text
for depth = 0..B-1:
    for rolls in all length-depth die strings:
        if simulation reaches target: return depth
```

### Complexity

Time O(B·Dᴮ) upper bound. Auxiliary space O(B).

### Limitations

Different roll sequences can arrive at the same state and duplicate all later work.

## 8. Approach 2 — Improved solution

Materialize the board graph first and run ordinary BFS over adjacency lists.

Time O(BD+J). Auxiliary space O(BD+J). This is equivalent but stores all outgoing transitions even when some squares are never reached.

## 9. Approach 3 — Optimal solution

### 9.1 Core insight

The graph of reachable post-jump squares has unit-weight transitions, so BFS finds the minimum rolls.

### 9.2 Algorithm

1. Store the destination for each snake or ladder start.
2. Initialize distance of square 1 to zero and all others to unseen.
3. Explore all legal dice at each dequeued square, applying the appropriate jump.
4. Return the target distance, or −1 after exhausting the queue.

### 9.3 Data structure selection

A direct jump array maps landing squares to their endpoints. The distance array also serves as the visited marker.

### 9.4 Pseudocode

```text
enqueue 1, distance[1]=0
while queue not empty:
    u = dequeue
    if u == target: return distance[u]
    for each roll within board:
        v = apply forced jump to u+roll
        if unseen(v): set distance[v]=distance[u]+1; enqueue v
return -1
```

### 9.5 Algorithm visualization

Section 12 traces the post-jump destinations on a three-roll winning path.

## 10. Optimal Java code solution

Replace the supplied `Result` class with the class below. Put its imports with the starter imports and retain the supplied driver.

```java
import java.util.*;

class Result {
    public static int quickestWayUp(List<List<Integer>> ladders, List<List<Integer>> snakes) {
        int[] destination = new int[101];
        for (List<Integer> ladder : ladders) {
            destination[ladder.get(0)] = ladder.get(1);
        }
        for (List<Integer> snake : snakes) {
            destination[snake.get(0)] = snake.get(1);
        }

        int[] distance = new int[101];
        Arrays.fill(distance, -1);
        ArrayDeque<Integer> queue = new ArrayDeque<>();
        queue.add(1);
        distance[1] = 0;
        while (!queue.isEmpty()) {
            int square = queue.remove();
            if (square == 100) {
                return distance[square];
            }
            for (int roll = 1; roll <= 6 && square + roll <= 100; roll++) {
                int landing = square + roll;
                int next = destination[landing] == 0 ? landing : destination[landing];
                if (distance[next] == -1) {
                    distance[next] = distance[square] + 1;
                    queue.add(next);
                }
            }
        }
        return -1;
    }
}
```

## 11. Code walkthrough

- Skipping overshoots removes only self-loops, which cannot shorten a route.
- Positions such as a ladder base are not stopped on if a jump is required.
- Marking at enqueue prevents snake-induced cycles from causing repeated exploration.

## 12. Detailed dry run

### Input

```text
1
2
2 83
85 99
1
87 10
```

### Initial state

The queue holds square 1 at distance zero.

### Step-by-step execution

| Step | Current element/state | Operation | Updated state | Result |
|---:|---|---|---|---|
| 1 | Depth 0, square 1 | Roll 1 and climb ladder | Reach 83 at depth 1 | 1 roll |
| 2 | Depth 1, square 83 | Roll 2 and climb ladder | Reach 99 at depth 2 | 2 rolls |
| 3 | Depth 2, square 99 | Roll 1 exactly | Reach 100 at depth 3 | 3 rolls |

### Final output

```text
3
```

## 13. Proof of correctness

Every graph edge represents exactly one permissible roll and its mandatory jump, and every useful game move is represented. Overshoots only waste a turn. BFS examines reachable square states by nondecreasing roll count, so the first reached target has minimum distance. If BFS does not reach 100, no represented path exists and no roll sequence can win.

## 14. Time and space complexity analysis

### Time complexity

For B board squares, D die faces and J jump records, preprocessing is O(B+J) and exploring all seen states costs O(BD). These board parameters are fixed or tightly bounded.

### Space complexity

The queue, jump map and distance array each use O(B) storage.

### Approach comparison

| Approach | Time | Auxiliary space | Trade-off |
|---|---|---|---|
| Baseline | O(B·Dᴮ) upper bound | O(B) | Direct roll-sequence simulation |
| Explicit board graph | O(BD+J) | O(BD+J) | Useful for inspecting all transitions |
| Recommended | O(BD+J) | O(B) | Searches each reachable square once |

## 15. Edge cases and boundary conditions

- Reaching square 100 requires an exact die result.
- A barrier of snake starts can make the target unreachable.
- A jump can reach the final square directly within one roll.

## 16. Test cases and expected results

The fixtures below ran locally on all three Java runtimes. Input and output cells preserve line order.

| Test case | Input | Expected output | Purpose | Verification |
|---|---|---|---|---|
| TC01 | 2<br>3<br>32 62<br>42 68<br>12 98<br>7<br>95 13<br>97 25<br>93 37<br>79 27<br>75 19<br>49 47<br>67 17<br>4<br>8 52<br>6 80<br>26 42<br>2 72<br>9<br>51 19<br>39 11<br>37 29<br>81 3<br>59 5<br>79 23<br>53 7<br>43 33<br>77 21 | 3<br>5 | Official sample | TESTED |
| TC02 | 1<br>1<br>2 100<br>1<br>99 3 | 1 | One roll with a shortcut | TESTED |
| TC03 | 1<br>1<br>8 20<br>6<br>94 2<br>95 3<br>96 4<br>97 5<br>98 6<br>99 7 | -1 | Snake barrier before the final square | TESTED |
| TC04 | 1<br>1<br>2 97<br>1<br>99 3 | 2 | Two rolls with a late guaranteed ladder | TESTED |
| TC05 | 1<br>2<br>2 83<br>85 99<br>1<br>87 10 | 3 | Detailed dry run | TESTED |
| TC06 | Near-final ladder and exact last roll (generated) | 2 | Near-final ladder and exact last roll | TESTED |

## 17. Common mistakes and interview pitfalls

- Charging an additional move for a snake or ladder overestimates distance.
- Treating ladders as optional admits illegal routes.
- Marking a landing square instead of the post-jump destination can corrupt search state.

## 18. Interview follow-up questions and answers

- **What changes if the die is random and the goal is expected time?** Set up a Markov-chain expectation, rather than shortest path.
- **Could you reconstruct the rolls?** Store each discovered state's predecessor and the roll used to reach it.
- **Can jumps form cycles across different squares?** The BFS visited table handles cycles arising across rolls.

## 19. Key takeaways and revision notes

Treat mandatory movement as part of the edge with the die roll, then run shortest-path search over those states.

- Time O(BD+J).
- Auxiliary space O(B).

## 20. References and validation status

- Official specification and Java starter. [HackerRank — Snakes and Ladders: The Quickest Way Up](https://www.hackerrank.com/challenges/the-quickest-way-up/problem)
- **VERIFIED**. The public statement and Java submission contract agree for the implemented behavior.
- **COMPILED**. JDK 17 compiled the code in Java 8 and Java 17 release modes.
- **TESTED**. 1 official sample or worked-example fixture(s), 3 additional fixture(s), the dry run and 1 stress or numeric-width fixture(s) passed on each of Java 8, 17 and 21.
- **DIFFERENTIAL_TESTED**. 100 generated comparisons passed on each JVM with seed 1729. The reference used repeated relaxation of every legal board transition.
- HackerRank acceptance **UNVERIFIED**. No platform submission was made.
