# LeetCode 752 — Open the Lock

## 1. Problem Statement

A four-wheel lock starts at `0000`. In one move, rotate one digit up or down, wrapping between 0 and 9. Dead-end combinations may never be entered, including the starting state if it is listed. Return the fewest moves needed to reach the target, or −1 if it cannot be reached.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 752 |
| Difficulty | Medium |
| Primary Pattern | Breadth-First Search |
| Supporting Patterns | Bidirectional shortest path, integer state encoding |
| Data Structures | Three primitive frontier buffers and owner table |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/open-the-lock/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `deadends=["8888"], target="0009"` | `1` | Rotate the last wheel from 0 down to 9. |
| `deadends=["0000"], target="8888"` | `-1` | Start is blocked. |

### Constraints

- There are 1 through 500 dead-end strings, and each dead-end string and the target consists of four digits.
- The target is not in the dead-end list.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

Combinations form a finite undirected graph with uniform move costs. Searching from both ends can meet before either search explores the entire radius of the solution.

### 2.2 Pattern Recognition

A shortest path in unweighted reversible moves admits BFS, and a known target enables bidirectional layers.

### 2.3 Optimal Strategy

Encode combinations as integers 0 through 9999. Mark states as blocked, visited from the start, or visited from the target. Expand the smaller current frontier completely and stop on an edge touching opposite ownership.

### 2.4 Why This Approach?

Integer arithmetic avoids allocating four-character strings for neighbors. Expanding the smaller frontier tends to reduce work while preserving shortest-path guarantees.

## 3. Interview Explanation

I would view each lock combination as a graph vertex with up to eight unit-cost edges. Turning a wheel is reversible, so I can use bidirectional BFS. I maintain two frontiers, one from the start and one from the target, and expand the smaller one by one whole layer. I mark blocked and visited combinations in a compact table by encoding each combination as an integer. A turn changes the corresponding decimal place, with a wrap adjustment for zero or nine. If I generate a state reached by the other search, the two paths connect and the sum of the processed layer depths plus one gives the shortest turn count. If either frontier becomes empty first, no path exists. The finite state space bounds both time and storage.

## 4. Step-by-Step Algorithm

1. Parse dead ends into an owner table, reject a blocked start, and return zero if the target equals the start.
2. Initialize one frontier with each endpoint and set their owner labels.
3. Expand the smaller frontier by checking both rotations on each of four wheels.
4. Return moves+1 at the first opposite-side state. Otherwise mark unseen neighbors and place them in the next frontier.
5. Rotate the buffers, increase the layer count, and return −1 if either side runs out.

## 5. Optimal Java Solution

```java
class Solution {
    public int openLock(String[] deadends, String target) {
        int states = 10_000;
        byte[] owner = new byte[states];
        for (String blocked : deadends) {
            owner[Integer.parseInt(blocked)] = 3;
        }
        if (owner[0] == 3) {
            return -1;
        }
        int finish = Integer.parseInt(target);
        if (finish == 0) {
            return 0;
        }

        int[] front = new int[states];
        int[] other = new int[states];
        int[] next = new int[states];
        other[0] = finish;
        owner[0] = 1;
        owner[finish] = 2;
        int frontSize = 1;
        int otherSize = 1;
        byte side = 1;
        int moves = 0;

        while (frontSize != 0 && otherSize != 0) {
            if (frontSize > otherSize) {
                int[] buffer = front;
                front = other;
                other = buffer;
                int size = frontSize;
                frontSize = otherSize;
                otherSize = size;
                side = (byte) (3 - side);
            }

            int count = 0;
            for (int i = 0; i < frontSize; i++) {
                int state = front[i];
                for (int place = 1; place < states; place *= 10) {
                    int digit = state / place % 10;
                    int up = state + (digit == 9 ? -9 : 1) * place;
                    int down = state + (digit == 0 ? 9 : -1) * place;
                    if (owner[up] == 3 - side || owner[down] == 3 - side) {
                        return moves + 1;
                    }
                    if (owner[up] == 0) {
                        owner[up] = side;
                        next[count++] = up;
                    }
                    if (owner[down] == 0) {
                        owner[down] = side;
                        next[count++] = down;
                    }
                }
            }
            int[] buffer = front;
            front = next;
            next = buffer;
            frontSize = count;
            moves++;
        }
        return -1;
    }
}
```

### Code Explanation

The owner value 3 represents blocked states. The two side labels sum to 3, so switching frontiers changes the active owner. Operations on decimal place values preserve leading zeros implicitly.

## 6. Detailed Dry Run

### 6.1 Input

`target="0002"`, dead ends `["0009","0010","0090","0100","0900","1000","9000"]`.

### 6.2 Initial State

Frontiers are [0000] and [0002]. The seven blocked neighbors of 0000 are marked.

### 6.3 Execution Trace

| Expanded layers total | Selected frontier | New claims or contact | Result |
| --- | --- | --- | --- |
| 0 | [0000] | Claim 0001; other seven moves blocked | Advance layer count to 1 |
| 1 | [0001] | Upward one on last wheel reaches target 0002 | Return 2 |

### 6.4 Final State and Output

Return 2 for `0000→0001→0002`.

## 7. Correctness Reasoning

Each frontier contains one complete distance layer, and the marked sets contain all states reachable within their current radii. If the two sets were disjoint before an expansion, no path could have length at most the sum of the radii, since such a path would contain a vertex inside both balls. The first contact crosses one edge and has length at most that sum plus one, so it is shortest. A depleted frontier has explored its entire reachable component without reaching the opposite side, proving impossibility.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Already there | `["8888"], "0000"` | `0` | No moves. |
| Wrapped neighbor | `["8888"], "0009"` | `1` | Wrap down. |
| Blocked start | `["0000"], "8888"` | `-1` | Check before seed. |
| Start isolated | Dead ends are all eight neighbors of 0000, target "1111" | `-1` | Frontier empties. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

An unweighted graph with reversible moves and known endpoints allows two-sided search.

### 9.2 Problem-Solving Mental Model

Encode each wheel position arithmetically and keep separate ownership for the two BFS balls.

### 9.3 Key Insight to Remember

The first edge joining disjoint complete BFS balls certifies the shortest path length.

### 9.4 Common Mistakes and Pitfalls

Handle a blocked start, decimal wraparound, and whole layers before switching side.

### 9.5 Interviewer Expectations

Explain the two radii and why smaller-frontier selection does not change correctness.

### 9.6 Pattern Transfer

Word Ladder (127) uses the same two-end search idea on a graph of one-letter changes.

### 9.7 Memory Hook

Turn one digit at a time until the BFS frontiers meet.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**O(D+Vd).** D is total dead-end input characters, V=10,000 combinations and d=4 wheels. Each state is owned and expanded at most once and each expansion checks two rotations per wheel. The bound includes initialization of V slots.

### 10.2 Space Complexity

**O(V) auxiliary.** Dense ownership and reusable frontier buffers are indexed by the fixed combination space. **O(1) output.** Return a turn count or −1.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | O(D+Vd) | D is total dead-end input characters, V=10,000 combinations and d=4 wheels. Each state is owned and expanded at most once and each expansion checks two rotations per wheel. The bound includes initialization of V slots. |
| Auxiliary Space | O(V) | Dense ownership and reusable frontier buffers are indexed by the fixed combination space. |
| Output Space | O(1) | Return a turn count or −1. |

## 11. Quick Revision Notes

- Pattern is bidirectional BFS.
- Owner table distinguishes blocked, unseen, and both directions.
- Time O(D+Vd). Auxiliary space O(V).
- Turn one digit at a time until the BFS frontiers meet.

## 12. References

- [LeetCode 752 — Open the Lock](https://leetcode.com/problems/open-the-lock/description/)
