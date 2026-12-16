# Problem 26: Poisonous Plants

## 1. Problem overview

| Attribute | Details |
|---|---|
| Problem number | 26 |
| Platform | HackerRank |
| Problem title | Poisonous Plants |
| Difficulty | Hard |
| Category | Stacks |
| Primary pattern | Monotone stack with death days |
| Secondary patterns | Simultaneous elimination |
| Data structures | Primitive stacks of levels and days |
| Programming language | Java |
| Java compatibility | Java 17 target. Execution checked on Java 8, 17 and 21. |
| Optimal time complexity | O(n) |
| Auxiliary space complexity | O(n) |
| Problem URL | [Official HackerRank challenge](https://www.hackerrank.com/challenges/poisonous-plants/problem) |
| Verification status | Verified |

## 2. Problem statement

On each day remove every live plant whose pesticide level exceeds that of its nearest live neighbor on the left at the start of that day. Return the last day on which any plant dies, or zero if none dies.

## 3. Constraints

- 1 ≤ n ≤ 100,000.
- 0 ≤ p[i] ≤ 1,000,000,000.

A single daily removal can force nearly n full scans. Death days are bounded by n − 1 and fit int.

## 4. Input and output format

### Input format

Read n, then n pesticide levels from left to right.

### Output format

Return the number of days with deaths as int.

### Function signature


```java
public static int poisonousPlants(List<Integer> p)
```

The first official example is shown below.

### Sample input


```text
7
6 5 8 4 7 10 9
```

### Sample output


```text
2
```

### Sample explanation

Plants with levels 8, 7 and 10 die on day one. Level 9 then has level 4 as its left neighbor and dies on day two.

## 5. Interview explanation

The day’s decisions must all use the same starting line, so removing plants one at a time while scanning would change the rules. Simulating whole days is accurate but can repeatedly scan a long stable prefix. I compute each plant’s death day as I go left to right. A plant must wait for plants of at least its own level to disappear before it can die to a smaller neighbor. I keep the useful candidates in an increasing stack and remember the greatest death day among the candidates I remove. If a smaller candidate remains, the new plant dies one day later. If none remains, this plant survives. Each entry is pushed and popped once, so the solution takes linear time. Equal levels are important because an equal left neighbor protects the current plant just as a higher one does.

## 6. Algorithmic intuition and pattern recognition

A blocking neighbor can delay elimination beyond the first day. Carry its lifetime as metadata when removing it from the monotone frontier.

## 7. Approach 1 — Brute-force solution

### Intuition

Simulate simultaneous deaths day by day.

### Algorithm

1. Scan the current live plants.
2. Copy only those that survive the current day.
3. Stop when the survivor count no longer changes.

### Pseudocode


```text
repeat:
    survivors = plants without same-day deaths, computed from old plants
    if size unchanged: return days
    plants = survivors; days++
```

### Complexity

- Time O(n²).
- Auxiliary space O(n).

### Limitations

A long descending tail after one small plant can lose only one plant per day.

## 8. Approach 2 — Improved solution

Track live left and right neighbors in index arrays. Batch all scheduled removals, splice them out, then reconsider only newly exposed right neighbors. An index can enter the death batch only once. With per-day deduplication this is O(n) time and space, but it needs more mutable state.

## 9. Approach 3 — Optimal solution

### 9.1 Core insight

The remaining smaller stack entry makes death possible. Popped entries of greater or equal level contribute the wait time.

### 9.2 Algorithm

1. Start with an empty frontier and result zero.
2. For each level pop entries with levels at least as large and keep the maximum of their stored days.
3. With a smaller entry left, assign one plus that maximum. With no entry left, assign zero.
4. Push the level and day and update the overall maximum.

### 9.3 Data structure selection

Two primitive arrays implement a stack of pairs. The live prefix of those arrays has strictly increasing levels.

### 9.4 Pseudocode


```text
for level in plants:
    wait = 0
    while stack top level >= level: wait = max(wait, pop.day)
    day = 0 if stack empty, else wait + 1
    push (level, day); best = max(best, day)
return best
```

### 9.5 Algorithm visualization

The state transitions are shown in the dry-run table in section 12.

## 10. Optimal Java code solution

Replace the starter `Result` class with this class. Keep the supplied `Solution` driver. 


```java
import java.util.List;

class Result {
    public static int poisonousPlants(List<Integer> p) {
        int[] levels = new int[p.size()];
        int[] deathDays = new int[p.size()];
        int size = 0;
        int lastDeath = 0;
        for (int level : p) {
            int wait = 0;
            while (size > 0 && levels[size - 1] >= level) {
                wait = Math.max(wait, deathDays[--size]);
            }
            int day = size == 0 ? 0 : wait + 1;
            levels[size] = level;
            deathDays[size++] = day;
            lastDeath = Math.max(lastDeath, day);
        }
        return lastDeath;
    }
}
```

## 11. Code walkthrough

The current stack size is both its logical length and the next insertion slot. The max is taken over all popped days because a slower barrier can outlive another barrier closer to the current plant.

## 12. Detailed dry run

### Input


```text
7
6 5 8 4 7 10 9
```

### Initial state

The frontier is empty. Each stack pair is shown as level:death day.

### Step-by-step execution

| Level | Popped entries | Day | Stack after push |
|---|---|---|---|
| 6 | none | 0 | [6:0] |
| 5 | 6:0 | 0 | [5:0] |
| 8 | none | 1 | [5:0,8:1] |
| 4 | 8:1, 5:0 | 0 | [4:0] |
| 7 | none | 1 | [4:0,7:1] |
| 10 | none | 1 | [4:0,7:1,10:1] |
| 9 | 10:1 | 2 | [4:0,7:1,9:2] |

### Final output


```text
2
```

## 13. Proof of correctness

For a level x, consider its nearest earlier plant j below x. Every plant between j and x has level at least x. If j dies, its current left neighbor has an even smaller level. If that neighbor also dies the same day, continue left through the chain of consecutive dying neighbors until a survivor is reached. The boundary remaining to the left of the intervening plants therefore stays below x. At least the first intervening survivor dies each day until all are gone, and x is protected by the last survivor among them. It dies one day after their maximum death day, with a zero wait when none intervene. If j does not exist, there is no smaller plant on the left and x survives. The stack stores this recurrence compactly. For each finite-day entry, entries removed when it was pushed lay between it and its nearest smaller predecessor and died strictly sooner. In a later query they are either left of a closer smaller barrier or their days are bounded by the retained entry’s day. A permanent entry is a prefix minimum, so popping it leaves no smaller predecessor. Thus taking the maximum of the popped days recovers the required wait whenever a smaller entry remains.

## 14. Time and space complexity analysis

Let n be the plant count.

### Time complexity

The scan makes n pushes and at most n pops, each of constant cost. This is Θ(n).

### Space complexity

Both primitive arrays have n entries. The given list is read without copying or modifying its elements.

### Approach comparison

| Approach | Time complexity | Auxiliary space | Advantages | Limitations |
|---|---|---|---|---|
| Baseline | O(n²) | O(n) | Direct model | A long descending tail after one small plant can lose only one plant per day. |
| Event-driven simulation | O(n) | O(n) | Can enumerate deaths by day | Careful batching and neighbor updates |
| Recommended | O(n) | O(n) | One pass with no per-day rescan | Stores a frontier entry for each unresolved plant |

## 15. Edge cases and boundary conditions

- A singleton lives indefinitely.
- Nonincreasing and all-equal rows return zero.
- Equal levels can delay a plant if both have a smaller predecessor.
- An increasing row loses all plants after the first on day one.

## 16. Test cases and expected results

A slash in the input or output column separates lines. Every listed case was executed locally through the official HackerRank Java 8 starter driver. Additional examples were independently derived before execution.

| Test case | Input | Expected output | Purpose | Verification |
|---|---|---|---|---|
| TC01 | `7 / 6 5 8 4 7 10 9` | `2` | Official sample 1 | TESTED |
| TC02 | `1 / 0` | `0` | Singleton | TESTED |
| TC03 | `4 / 9 9 8 1` | `0` | Nonincreasing | TESTED |
| TC04 | `4 / 1 2 3 4` | `1` | Increasing | TESTED |
| TC05 | `5 / 1 9 8 7 6` | `4` | Long delayed death | TESTED |

## 17. Common mistakes and interview pitfalls

- Use greater-than-or-equal when popping blockers, even though the death comparison is strictly greater.
- Take the greatest popped day rather than the most recent.
- If no smaller plant remains, the answer for that plant is zero even after popping a finite day.

## 18. Interview follow-up questions and answers

- Can you report every death day? Keep an output array indexed by original plant position.
- Does strict equality matter? Yes. A plant with an equal left neighbor survives that day.
- How would you list the survivors? Return plants assigned day zero.

## 19. Key takeaways and revision notes

An increasing frontier compresses a chain of greater or equal blockers into its largest delay. Time O(n), auxiliary space O(n).

## 20. References and validation status

- Specification **VERIFIED**. The canonical challenge page supplies the statement, constraints, samples, and Java 8 starter. [HackerRank challenge](https://www.hackerrank.com/challenges/poisonous-plants/problem).
- Java **COMPILED**. JDK 17 built the Java solution and its execution driver with both `--release 8` and `--release 17`. The Java 8 build ran on JDK 8. The Java 17 build ran on JDK 17 and JDK 21.
- Official samples **TESTED**. 1 official sample input/output sets passed.
- Additional cases **TESTED**. 4 table cases and the dry run passed. 1 stress cases passed.
- Differential testing **DIFFERENTIAL_TESTED**. 100 generated stdin cases matched an independent reference using seed 1729. Reference method — Simulate each day using a snapshot of live neighbors.
- HackerRank submission **UNVERIFIED**. No submission was made.
