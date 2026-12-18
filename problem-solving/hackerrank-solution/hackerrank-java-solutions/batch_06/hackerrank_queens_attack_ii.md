# Problem 135: Queen's Attack II

## 1. Problem overview

| Attribute | Details |
|---|---|
| Problem number | 135 |
| Platform | HackerRank |
| Problem title | Queen's Attack II |
| Difficulty | Medium |
| Category | Greedy |
| Primary pattern | Nearest blocker on each queen ray |
| Secondary patterns | Coordinate geometry, direction normalization |
| Data structures | Eight ray lengths in a fixed table |
| Programming language | Java |
| Java compatibility | Java 17 target, tested on Java 8, 17 and 21 |
| Optimal time complexity | O(k+1) |
| Auxiliary space complexity | O(1) |
| Problem URL | [Official challenge](https://www.hackerrank.com/challenges/queens-attack-2/problem) |
| Verification status | Verified |

## 2. Problem statement

Given a queen and obstacles on a square board, count reachable squares along its row, column and diagonals. The queen cannot land on or pass through an obstacle.

## 3. Constraints

The board side is 1–100,000, with 0–100,000 obstacle records. Coordinates are one-based. Duplicate obstacles can occur, and none occupies the queen’s square.

## 4. Input and output format

### Input format

Read n and k, then the queen row and column, then k obstacle coordinates.

### Output format

Return the total number of reachable squares as int.

### Function signature

```java
public static int queensAttack(int n, int k, int r_q, int c_q, List<List<Integer>> obstacles)
```

### Sample input

Official sample.

```text
4 0
4 4
```

### Sample output

```text
9
```

### Sample explanation

The first sample puts the queen at a corner of a 4×4 board. The three inward rays have three squares each, giving 9.

## 5. Interview explanation

A queen can move along eight independent straight rays. Before looking at obstacles, I know each ray’s reach from the board edges. For a diagonal I use the smaller of the available row and column distances. Then I scan obstacles once. A blocker is relevant only if it shares the queen's row, column or a diagonal, which is easy to test using coordinate differences. Its two signs identify a ray and its distance caps the reachable length at distance minus one. Taking the minimum cap per ray handles duplicate blockers and input order automatically. The eight rays are disjoint beyond the origin, so I sum them. That makes the result independent of the board area. For example, on the same column, a blocker three rows away contributes a cap of two despite the full board dimension.

## 6. Algorithmic intuition and pattern recognition

A blocker affects at most one movement direction. Anything beyond the closest blocker in that direction is irrelevant.

## 7. Approach 1 — Brute-force solution

### Intuition

Walk cell by cell along all eight rays, checking each square against a set of obstacles.

### Algorithm

1. Store obstacle coordinates in a lookup structure.
2. For each direction step until reaching an obstacle or the board boundary.
3. Count each valid step.

### Pseudocode

```text
for direction in eight rays:
    pos = queen + direction
    while inside(pos) and pos not blocked:
        count++; pos += direction
```

### Complexity

Time O(n+k) expected. Auxiliary space O(k).

### Limitations

This visits reachable board cells even when there are no blockers and stores irrelevant obstacles.

## 8. Approach 2 — Improved solution

Group aligned blockers per direction and sort them by distance.

Time O(k log(k+1)+1). Auxiliary space O(k+1). The nearest element in each sorted group is enough, so keeping a running minimum avoids sorting and group storage.

## 9. Approach 3 — Optimal solution

### 9.1 Core insight

Each reachable ray length is the smaller of its boundary cap and one less than its nearest blocker distance.

### 9.2 Algorithm

1. Compute board-boundary distances for each row and column direction.
2. Initialize the eight ray caps using the corresponding minima.
3. For each aligned obstacle compute its ray and tighten that cap.
4. Add the eight final lengths.

### 9.3 Data structure selection

The signs −1, 0 and 1 map to indices 0, 1 and 2 of a tiny fixed table. Its center slot stays zero.

### 9.4 Pseudocode

```text
reach[direction] = distance to board boundary
for obstacle:
    dr,dc = coordinate difference from queen
    if aligned:
        reach[sign(dr),sign(dc)] = min(old, max(abs(dr),abs(dc))-1)
return sum reach
```

### 9.5 Algorithm visualization

Section 12 traces the independent caps of a few affected rays.

## 10. Optimal Java code solution

Replace the supplied `Result` class with the class below. Put its imports with the starter imports and retain the supplied driver.

```java
import java.util.*;

class Result {
    public static int queensAttack(int n, int k, int r_q, int c_q, List<List<Integer>> obstacles) {
        int[] rowReach = {r_q - 1, n - 1, n - r_q};
        int[] columnReach = {c_q - 1, n - 1, n - c_q};
        int[][] reach = new int[3][3];
        for (int row = 0; row < 3; row++) {
            for (int column = 0; column < 3; column++) {
                if (row != 1 || column != 1) {
                    reach[row][column] = Math.min(rowReach[row], columnReach[column]);
                }
            }
        }
        for (List<Integer> obstacle : obstacles) {
            int dr = obstacle.get(0) - r_q;
            int dc = obstacle.get(1) - c_q;
            if (dr == 0 || dc == 0 || Math.abs(dr) == Math.abs(dc)) {
                int row = Integer.signum(dr) + 1;
                int column = Integer.signum(dc) + 1;
                int distance = Math.max(Math.abs(dr), Math.abs(dc)) - 1;
                reach[row][column] = Math.min(reach[row][column], distance);
            }
        }
        int answer = 0;
        for (int[] directions : reach) {
            for (int distance : directions) {
                answer += distance;
            }
        }
        return answer;
    }
}
```

## 11. Code walkthrough

- Neutral-axis reach is n−1 so it does not cap an orthogonal move.
- An aligned diagonal's row and column offsets have equal magnitude.
- A nearest obstacle occupies a square, so that endpoint is excluded from the count.

## 12. Detailed dry run

### Input

```text
5 4
3 3
3 4
5 5
3 5
4 5
```

### Initial state

On a 5×5 board from (3,3), each of eight rays can reach two cells, totaling 16.

### Step-by-step execution

| Step | Current element/state | Operation | Updated state | Result |
|---:|---|---|---|---|
| 1 | Obstacle (3,4) | Aligned directly right, distance 1 | Right cap 0 | 14 |
| 2 | Obstacle (5,5) | Aligned diagonal, distance 2 | Diagonal cap 1 | 13 |
| 3 | Obstacle (3,5) | Same right ray, farther than previous | Right cap stays 0 | 13 |
| 4 | Obstacle (4,5) | Offset (1,2), not aligned | No change | 13 |

### Final output

```text
13
```

## 13. Proof of correctness

The initial caps give exactly the number of in-board steps per direction before considering blockers. Every aligned blocker at distance d makes steps d and beyond impossible on its ray, hence its cap d−1. Nonaligned blockers affect no queen move. Taking all caps keeps exactly the reachable prefix of each ray. Every reachable square belongs to one ray, so summing counts it once.

## 14. Time and space complexity analysis

### Time complexity

n is board side and k is number of obstacle records. Eight initial computations plus one constant-work check per obstacle cost O(k+1).

### Space complexity

The reach table, boundary arrays and counters have fixed size, O(1) auxiliary space. Input obstacle records are external.

### Approach comparison

| Approach | Time | Auxiliary space | Trade-off |
|---|---|---|---|
| Baseline | O(n+k) expected | O(k) | Useful movement simulator |
| Grouped blocker sort | O(k log(k+1)+1) | O(k+1) | Useful if all blocker distances are needed |
| Recommended | O(k+1) | O(1) | Never allocates or traverses the board |

## 15. Edge cases and boundary conditions

- A 1×1 board has no reachable squares.
- An adjacent blocker zeros that ray.
- Repeated blockers leave the same minimum cap.

## 16. Test cases and expected results

The fixtures below ran locally on all three Java runtimes. Input and output cells preserve line order.

| Test case | Input | Expected output | Purpose | Verification |
|---|---|---|---|---|
| TC01 | 4 0<br>4 4 | 9 | Official sample | TESTED |
| TC02 | 5 3<br>4 3<br>5 5<br>4 2<br>2 3 | 10 | Official sample | TESTED |
| TC03 | 1 0<br>1 1 | 0 | Official sample | TESTED |
| TC04 | 3 4<br>2 2<br>1 2<br>2 1<br>2 3<br>3 2 | 4 | Adjacent cardinal blockers | TESTED |
| TC05 | 3 8<br>2 2<br>1 1<br>1 2<br>1 3<br>2 1<br>2 3<br>3 1<br>3 2<br>3 3 | 0 | All directions blocked | TESTED |
| TC06 | 3 2<br>1 1<br>2 2<br>2 2 | 4 | Duplicate obstacle | TESTED |
| TC07 | 5 4<br>3 3<br>3 4<br>5 5<br>3 5<br>4 5 | 13 | Detailed dry run | TESTED |
| TC08 | Largest board from a corner (generated) | 299997 | Largest board from a corner | TESTED |

## 17. Common mistakes and interview pitfalls

- Using a diagonal test with signed equality misses the opposite-slope diagonals.
- Counting the blocker square overstates reach by one.
- Changing a ray's cap for an off-axis obstacle incorrectly removes legal squares.

## 18. Interview follow-up questions and answers

- **How would several queen queries on one board change the approach?** Index blockers by row, column and both diagonal keys, then binary-search neighboring blockers.
- **What if the board were rectangular?** Use its two dimensions separately when initializing direction caps.
- **Can you return reachable squares?** Emit each ray’s capped prefix at output-proportional cost.

## 19. Key takeaways and revision notes

Treat each ray as a distinct interval. Only the board edge and nearest blocker set its length.

- Time O(k+1).
- Auxiliary space O(1).

## 20. References and validation status

- Official specification and Java starter. [HackerRank — Queen's Attack II](https://www.hackerrank.com/challenges/queens-attack-2/problem)
- **VERIFIED**. The public statement and Java submission contract agree for the implemented behavior.
- **COMPILED**. JDK 17 compiled the code in Java 8 and Java 17 release modes.
- **TESTED**. 3 official sample or worked-example fixture(s), 3 additional fixture(s), the dry run and 1 stress or numeric-width fixture(s) passed on each of Java 8, 17 and 21.
- **DIFFERENTIAL_TESTED**. 100 generated comparisons passed on each JVM with seed 1729. The reference used square-by-square ray walking with an obstacle set.
- HackerRank acceptance **UNVERIFIED**. No platform submission was made.
