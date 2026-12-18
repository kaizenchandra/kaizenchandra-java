# Problem 51: Climbing the Leaderboard

## 1. Problem overview

| Attribute | Details |
|---|---|
| Problem number | 51 |
| Platform | HackerRank |
| Problem title | Climbing the Leaderboard |
| Difficulty | Medium |
| Category | Arrays |
| Primary pattern | Monotone sweep |
| Secondary patterns | Dense ranking and deduplication |
| Data structures | Primitive score array and output list |
| Programming language | Java |
| Java compatibility | Java 17 target. Executed locally on Java 8, 17, and 21. |
| Optimal time complexity | O(n + m) |
| Auxiliary space complexity | O(n) |
| Problem URL | [Official HackerRank challenge](https://www.hackerrank.com/challenges/climbing-the-leaderboard/problem) |
| Verification status | Verified |

## 2. Problem statement

Return the dense rank of each new score against the descending leaderboard. Equal scores share a rank and each distinct larger score adds one.

## 3. Constraints

- 1 ≤ n,m ≤ 200,000.
- All scores are in [0,10⁹].
- Ranked scores are nonincreasing. Player scores are nondecreasing.

Both lists are already ordered. Use that order to avoid repeated sorting and searching.

## 4. Input and output format

### Input format

Read n, n scores, m, and m player scores, in that order on four lines.

### Output format

Return m ranks. The driver prints one rank per line.

### Function signature

```java
public static List<Integer> climbingLeaderboard(List<Integer> ranked, List<Integer> player)
```

### Sample input

The first official sample is shown below.

```text
7
100 100 50 40 40 20 10
4
5 25 50 120
```

### Sample output

```text
6
4
2
1
```

### Sample explanation

After deduplication the scores are 100, 50, 40, 20 and 10. Scores 5, 25, 50 and 120 have respectively five, three, one and zero strictly greater groups.

## 5. Interview explanation

The score only needs to know how many distinct scores strictly beat it. Since the leaderboard is already descending, duplicates are adjacent and I can compact them in one pass. The player’s scores arrive in ascending order. I start a pointer at the weakest distinct leaderboard score and move it left while the player ties or beats that score. None of the groups I skip can beat a later score, so I reuse the pointer for every game. The number of entries still to the left, including the pointer itself, is the number that beat the current score. Adding one gives the rank. Each pointer advances at most once per entry, and equal scores naturally share the same rank. The stable leader order matters here: if the queries arrived in arbitrary order, I would use a binary search for each query instead of reusing the pointer.

## 6. Algorithmic intuition and pattern recognition

The two inputs move in compatible directions. A binary search for every query is useful when queries are unordered, but monotonicity lets us reuse the previous boundary.

## 7. Approach 1 — Brute-force solution

### Intuition

For each score rescan the original leaderboard.

### Algorithm

1. Scan groups in descending order.
2. Count distinct groups that strictly beat the score.
3. Add one.

### Pseudocode

```text
for score in player:
    rank = 1 + count distinct higher groups
```

### Complexity

- Time O(nm).
- Auxiliary space O(1) excluding output.

### Limitations

The same groups are counted repeatedly.

## 8. Approach 2 — Improved solution

Binary-search the first score at most the query in a compact descending array. This takes O(n + m log(u + 1)) for u distinct scores and works for unordered queries.

## 9. Approach 3 — Optimal solution

### 9.1 Core insight

After advancing past ties and lower values, the pointer is the last strictly greater score.

### 9.2 Algorithm

1. Compact adjacent duplicate ranked entries.
2. Scan player scores in input order.
3. Move the pointer left past all scores ≤ the current score and append pointer + 2.

### 9.3 Data structure selection

A primitive array holds the descending unique scores. The output is pre-sized for m ranks.

### 9.4 Pseudocode

```text
compact ranked into distinct[0..u)
j = u - 1
for score in player:
    while j >= 0 and distinct[j] <= score: j--
    append j + 2
```

### 9.5 Algorithm visualization

The problem-specific trace in section 12 shows the state transitions.

## 10. Optimal Java code solution

Replace the supplied Result class and keep the driver. Put any imports above the class. 

```java
import java.util.ArrayList;
import java.util.List;

class Result {
    public static List<Integer> climbingLeaderboard(List<Integer> ranked, List<Integer> player) {
        int[] distinct = new int[ranked.size()];
        int size = 0;
        for (int score : ranked) {
            if (size == 0 || score != distinct[size - 1]) {
                distinct[size++] = score;
            }
        }

        int lastGreater = size - 1;
        List<Integer> ranks = new ArrayList<>(player.size());
        for (int score : player) {
            while (lastGreater >= 0 && distinct[lastGreater] <= score) {
                lastGreater--;
            }
            ranks.add(lastGreater + 2);
        }
        return ranks;
    }
}
```

## 11. Code walkthrough

The compaction guard protects the first insertion. A pointer at −1 corresponds to rank 1. Both input lists are traversed sequentially.

## 12. Detailed dry run

### Input

```text
6
90 90 70 50 50 10
4
10 20 70 100
```

### Initial state

Distinct groups are [90,70,50,10]. Start j=3.

### Step-by-step execution

| Score | Groups crossed | j | Rank |
|---|---|---|---|
| 10 | 10 | 2 | 4 |
| 20 | none | 2 | 4 |
| 70 | 50 and 70 | 0 | 2 |
| 100 | 90 | −1 | 1 |

### Final output

```text
4
4
2
1
```

## 13. Proof of correctness

Adjacent compaction preserves every distinct score once. Before processing each player score, any group already crossed is no larger than the previous player score and therefore no larger than the current one. After moving left through all newly non-greater groups, indices 0 through j are exactly the strictly greater groups. The dense rank is their count plus one, j+2. This applies to every query in order.

## 14. Time and space complexity analysis

n is leaderboard length, m is the number of games, and u ≤ n is the distinct-score count.

### Time complexity

Compaction costs Θ(n). Player iteration costs Θ(m) and the pointer moves at most u times.

### Space complexity

The reserved distinct-score buffer uses n ints and the returned list holds m ranks outside auxiliary space.

### Approach comparison

| Approach | Time | Auxiliary space | Advantages | Limitations |
|---|---|---|---|---|
| Baseline | O(nm) | O(1) excluding output | Direct correctness reference | The same groups are counted repeatedly. |
| Binary search | O(n + m log(u + 1)) | O(n) | Handles unordered queries | Repeats boundary lookup |
| Recommended | O(n + m) | O(n) | After advancing past ties and lower values, the pointer is the last strictly greater score. | Uses the verified input contract |

## 15. Edge cases and boundary conditions

- A repeated player score keeps the same rank.
- A score below everyone ranks u+1.
- A tie with the maximum ranks first.

## 16. Test cases and expected results

Slashes in test inputs and outputs separate lines. Additional expected results were independently derived and then compared through the Java driver.

| Test | Input | Expected output | Purpose | Verification |
|---|---|---|---|---|
| TC01 | `7 / 100 100 50 40 40 20 10 / 4 / 5 25 50 120` | `6 / 4 / 2 / 1` | Official sample 1 | TESTED |
| TC02 | `6 / 100 90 90 80 75 60 / 5 / 50 65 77 90 102` | `6 / 5 / 4 / 2 / 1` | Official sample 2 | TESTED |
| TC03 | `1 / 0 / 1 / 0` | `1` | Single exact tie | TESTED |
| TC04 | `4 / 2 2 2 2 / 3 / 0 2 3` | `2 / 1 / 1` | All leaderboard scores equal | TESTED |
| TC05 | `3 / 10 5 0 / 2 / 4 4` | `3 / 3` | Repeated query score | TESTED |

## 17. Common mistakes and interview pitfalls

- Count distinct scores, not input positions.
- Cross ties with ≤.
- Restart or binary-search when scores can decrease.

## 18. Interview follow-up questions and answers

- How would you handle online leaderboard insertions? Use an ordered structure with distinct-score subtree counts.
- Can you save the compact array? Walk the ranked list backward through a list iterator, skipping equal neighbors.
- Do previous games need insertion? Earlier player scores cannot be strictly above a later score.

## 19. Key takeaways and revision notes

Dense rank is one plus the number of strictly greater distinct scores. Time O(n + m), extra space O(n).

## 20. References and validation status

- Specification **VERIFIED**. The canonical challenge page supplies the problem statement, difficulty, constraints, examples, and Java starter. [Official HackerRank challenge](https://www.hackerrank.com/challenges/climbing-the-leaderboard/problem).
- Compilation **COMPILED**. JDK 17 compiled Java 8 and Java 17 builds, which ran locally on Java 8, 17, and 21.
- Samples and additional cases **TESTED**. 2 official sample sets, 3 additional cases, the dry run, and 1 separate stress cases passed.
- Differential testing **DIFFERENTIAL_TESTED**. 100 generated comparisons passed with seed 1729. Reference method — Count distinct strictly greater scores with a set comprehension.
- HackerRank submission **UNVERIFIED**. No submission was made.
