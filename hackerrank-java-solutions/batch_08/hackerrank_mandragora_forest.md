# Problem 193: Mandragora Forest

## 1. Problem overview

| Attribute | Details |
|---|---|
| Problem number | 193 |
| Platform | HackerRank |
| Problem title | Mandragora Forest |
| Difficulty | Medium |
| Category | Greedy |
| Primary pattern | Sort by health and try each eaten prefix |
| Secondary patterns | Exchange argument, rolling suffix sum |
| Data structures | Primitive sorted copy and long score |
| Programming language | Java |
| Java compatibility | Java 17 target, tested on Java 8, 17 and 21 |
| Optimal time complexity | O(n log(n+1)) |
| Auxiliary space complexity | O(n) |
| Problem URL | [Official challenge](https://www.hackerrank.com/challenges/mandragora/problem) |
| Verification status | Verified |

## 2. Problem statement

Start with strength one. For every creature, either eat it to increase strength by one or fight it to earn strength multiplied by its health. Choose the processing order and actions to maximize experience.

## 3. Constraints

There are up to 100,000 cases and up to 100,000 creatures per case, with health 1–10⁷. Total input length is at most 10⁶ across cases as stated. The score and health sum need long.

## 4. Input and output format

### Input format

Read t, then n and a row of n health values per case.

### Output format

Return the maximum experience as long. The Java signature handles scores beyond the prose's generic integer wording.

### Function signature

```java
public static long mandragora(List<Integer> H)
```

### Sample input

Official sample.

```text
1
3
3 2 2
```

### Sample output

```text
10
```

### Sample explanation

Eating one of the two creatures of health 2 raises strength to two. Fighting the remaining health values 2 and 3 gives 10.

## 5. Interview explanation

I separate the decision of how many creatures to eat from which ones to eat. For a fixed chosen group, moving every eat action before all fights can only increase the strength used in the fights. Once those actions are ordered that way, eating e creatures gives a fixed strength of e plus one. To maximize the score at that strength, I should sacrifice the smallest health values, leaving the greatest health sum to fight. I sort the healths and walk a growing prefix of eaten creatures. Each time I subtract one health from the remaining sum and compare the new score with the best. The initial score checks eating none. Both the remaining sum and the product are evaluated in long.

## 6. Algorithmic intuition and pattern recognition

With a fixed eat count, strength is fixed, so maximizing experience is just maximizing the sum of remaining health.

## 7. Approach 1 — Brute-force solution

### Intuition

Choose every possible set of creatures to eat and evaluate the resulting fight score.

### Algorithm

1. Enumerate eat-or-fight assignments.
2. For each assignment, perform the eats before the fights.
3. Multiply final strength by the sum of fought health and maximize.

### Pseudocode

```text
for every subset eaten:
    score = (1+size(eaten)) * sum health of complement
    maximize score
```

### Complexity

Time O(n·2ⁿ). Auxiliary space O(n).

### Limitations

The number of possible subsets is exponential even with fixed execution order.

## 8. Approach 2 — Improved solution

Sort once and build a suffix-sum array to evaluate each prefix eating choice.

Time O(n log(n+1)). Auxiliary space O(n). This provides random access to every suffix. The requested maximum only needs the active suffix sum.

## 9. Approach 3 — Optimal solution

### 9.1 Core insight

For each number e of meals, eat the e least healthy creatures first and fight everything else afterward.

### 9.2 Algorithm

1. Copy the healths and compute their total in long.
2. Sort the primitive copy.
3. Check eating none, then consume the sorted minimums one at a time.
4. After each meal update the remaining health sum and score with the new strength.

### 9.3 Data structure selection

The sorted copy defines every candidate eaten prefix. One running sum avoids a second array of suffix values.

### 9.4 Pseudocode

```text
sort health
remaining = sum health
best = remaining
for each smallest remaining health in order:
    eat it; subtract its health
    best = max(best, strength * remaining)
```

### 9.5 Algorithm visualization

Section 12 traces how increased strength eventually stops compensating for sacrificed health.

## 10. Optimal Java code solution

Replace the supplied `Result` class with the class below. Put its imports with the starter imports and retain the supplied driver.

```java
import java.util.*;

class Result {
    public static long mandragora(List<Integer> H) {
        int[] health = new int[H.size()];
        long remaining = 0;
        int index = 0;
        for (int value : H) {
            health[index++] = value;
            remaining += value;
        }
        Arrays.sort(health);

        long best = remaining;
        for (int eaten = 0; eaten < health.length; eaten++) {
            remaining -= health[eaten];
            best = Math.max(best, (eaten + 2L) * remaining);
        }
        return best;
    }
}
```

## 11. Code walkthrough

- The score before any eat action uses strength one.
- After eating index e, the total number eaten is e+1, so strength is e+2.
- The long literal promotes multiplication before calculating results.

## 12. Detailed dry run

### Input

```text
1
4
8 2 9 1
```

### Initial state

Sorted healths are [1,2,8,9], with total 20.

### Step-by-step execution

| Step | Current element/state | Operation | Updated state | Result |
|---:|---|---|---|---|
| 1 | Eat none | Strength 1 and sum 20 | Score 20 | Best 20 |
| 2 | Eat 1 | Strength 2 and sum 19 | Score 38 | Best 38 |
| 3 | Eat 2 | Strength 3 and sum 17 | Score 51 | Best 51 |
| 4 | Eat 8, then 9 | Scores 4×9 and 5×0 | 36 then 0 | Best 51 |

### Final output

```text
51
```

## 13. Proof of correctness

If a fight precedes an eat, swapping those two actions when adjacent leaves the final strength unchanged and increases that fight's multiplier by one. Repeating this puts all eats first without reducing score. For e eaten creatures, the resulting score is (e+1)·(total−eatenSum). To maximize it, minimize the eaten sum by selecting the e smallest values. Every e from zero through n is represented by one sorted prefix, so the maximum checked score is globally optimal.

## 14. Time and space complexity analysis

### Time complexity

Copying, summing and evaluating cost O(n). The primitive sort dominates with O(n log(n+1)) under the target JDK sort implementation.

### Space complexity

The primitive copy and its sorting workspace fit O(n) auxiliary space. Remaining sums are scalar.

### Approach comparison

| Approach | Time | Auxiliary space | Trade-off |
|---|---|---|---|
| Baseline | O(n·2ⁿ) | O(n) | Independent exact scoring oracle |
| Sorted suffix sums | O(n log(n+1)) | O(n) | Keeps a separate sum for each split |
| Recommended | O(n log(n+1)) | O(n) | Checks all meaningful action splits after one sort |

## 15. Edge cases and boundary conditions

- With a single creature, fighting it is best.
- Equal health values may favor eating some repetitions before fighting.
- Large inputs can exceed int in both the health sum and final score.

## 16. Test cases and expected results

The fixtures below ran locally on all three Java runtimes. Input and output cells preserve line order.

| Test case | Input | Expected output | Purpose | Verification |
|---|---|---|---|---|
| TC01 | 1<br>3<br>3 2 2 | 10 | Official sample | TESTED |
| TC02 | 1<br>1<br>10 | 10 | Single creature | TESTED |
| TC03 | 1<br>3<br>2 2 2 | 8 | Equal health | TESTED |
| TC04 | 1<br>3<br>1 1 100 | 300 | Two cheap meals before one large battle | TESTED |
| TC05 | 1<br>4<br>8 2 9 1 | 51 | Detailed dry run | TESTED |
| TC06 | Maximum health and count with wide score (generated) | 25000500000000000 | Maximum health and count with wide score | TESTED |

## 17. Common mistakes and interview pitfalls

- Trying only one eat count misses the balance between strength and remaining health.
- Fighting before possible strength gains reduces the resulting score.
- Multiplying two int operands before casting can overflow.

## 18. Interview follow-up questions and answers

- **What changes if each meal gives a different strength gain?** The smallest-health greedy choice may fail because gains vary; a new optimization is required.
- **Can you return an optimal action schedule?** Save the best prefix length, then eat its sorted members and fight the rest.
- **Would a bounded health histogram help?** It can replace sorting if the observed weight range is suitably small.

## 19. Key takeaways and revision notes

Move all strength gains before scoring, then sacrifice the smallest healths for every possible eat count.

- Time O(n log(n+1)).
- Auxiliary space O(n).

## 20. References and validation status

- Official specification and Java starter. [HackerRank — Mandragora Forest](https://www.hackerrank.com/challenges/mandragora/problem)
- **VERIFIED**. The public statement and Java submission contract agree for the implemented behavior.
- **COMPILED**. JDK 17 compiled the code in Java 8 and Java 17 release modes.
- **TESTED**. 1 official sample or worked-example fixture(s), 3 additional fixture(s), the dry run and 1 stress or numeric-width fixture(s) passed on each of Java 8, 17 and 21.
- **DIFFERENTIAL_TESTED**. 100 generated comparisons passed on each JVM with seed 1729. The reference used explicit subset enumeration for each possible set of meals.
- HackerRank acceptance **UNVERIFIED**. No platform submission was made.
