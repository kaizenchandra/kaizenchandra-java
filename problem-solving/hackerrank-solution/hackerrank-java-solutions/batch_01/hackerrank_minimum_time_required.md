# Problem 22: Minimum Time Required

## 1. Problem overview

| Attribute | Details |
|---|---|
| Problem number | 22 |
| Platform | HackerRank |
| Problem title | Minimum Time Required |
| Difficulty | Medium |
| Category | Binary search |
| Primary pattern | Binary search on the answer |
| Secondary patterns | Monotone feasibility |
| Data structures | Input array and scalar bounds |
| Programming language | Java |
| Java compatibility | Java 17 target. Execution checked on Java 8, 17 and 21. |
| Optimal time complexity | O(n log U) |
| Auxiliary space complexity | O(1) |
| Problem URL | [Official HackerRank challenge](https://www.hackerrank.com/challenges/minimum-time-required/problem) |
| Verification status | Verified |

## 2. Problem statement

Machines work in parallel. A machine with period p creates one item every p whole days. Find the first day when combined production reaches the goal.

## 3. Constraints

- 1 ≤ n ≤ 100,000.
- 1 ≤ goal ≤ 1,000,000,000.
- 1 ≤ machines[i] ≤ 1,000,000,000.

The upper bound U = fastest period × goal can reach 10¹⁸ and needs long. A day-by-day simulation is infeasible for such inputs.

## 4. Input and output format

### Input format

Read n and goal, then n machine periods on the second line.

### Output format

Return the earliest feasible day as long.

### Function signature


```java
static long minTime(long[] machines, long goal)
```

The first official example is shown below.

### Sample input


```text
2 5
2 3
```

### Sample output


```text
6
```

### Sample explanation

With periods 2 and 3, day 5 has produced 2 + 1 items, while day 6 has produced 3 + 2.

## 5. Interview explanation

I can test a candidate day d by summing floor(d divided by period) across the machines. That total never decreases, so every day after the first feasible day also works. I get a guaranteed upper bound from the fastest machine working alone for the whole goal. Instead of simulating up to that bound, I binary-search days and use production as the predicate. When a midpoint works I keep it in the search interval because it might be the first feasible day. Otherwise I exclude it and earlier days. Long handles the time bound, and the check exits once the goal is reached. The solution uses constant extra space. The production function can jump by several items on a day. The predicate must therefore test at least the goal, because a total equal to the goal may never appear.

## 6. Algorithmic intuition and pattern recognition

When feasibility changes at most once across ordered candidate answers, binary search for the first true value. Convert the process to a cheap count at a candidate time.

## 7. Approach 1 — Brute-force solution

### Intuition

Test every day in increasing order.

### Algorithm

1. For each day compute total production.
2. Return the first day whose count reaches goal.

### Pseudocode


```text
for day = 1, 2, ...:
    if sum(day / period for every machine) >= goal: return day
```

### Complexity

- Time O(nU).
- Auxiliary space O(1).

### Limitations

U can be as large as 10¹⁸.

## 8. Approach 2 — Improved solution

Keep each machine’s next completion in a minimum heap. Repeatedly remove the earliest event and reinsert that machine with its next completion day. The goal-th extraction gives the answer in O(n + goal log(n + 1)) time with a heap built in linear time and O(n) space.

## 9. Approach 3 — Optimal solution

### 9.1 Core insight

Production by a day is monotone, and the fastest machine alone defines a feasible upper bound.

### 9.2 Algorithm

1. Find the fastest period and take [1, fastest × goal] as the inclusive search interval.
2. At each midpoint compute production, returning true as soon as the sum reaches goal.
3. On feasibility keep the lower half including mid. Otherwise start the interval at mid + 1.
4. Return the only remaining day.

### 9.3 Data structure selection

The predicate uses division directly on the provided periods. Two long endpoints encode the interval.

### 9.4 Pseudocode


```text
lo = 1; hi = min(periods) * goal
while lo < hi:
    mid = lo + (hi - lo) / 2
    if production(mid) >= goal: hi = mid
    else: lo = mid + 1
return lo
```

### 9.5 Algorithm visualization


```mermaid
flowchart TD
    A["Range from day 1 to fastest × goal"] --> B{"Low < high?"}
    B -->|Yes| C["Count items finished by midpoint"]
    C --> D{"Goal reached?"}
    D -->|Yes| E["Keep midpoint as high"]
    D -->|No| F["Set low to midpoint + 1"]
    E --> B
    F --> B
    B -->|No| G["Return low"]
```


## 10. Optimal Java code solution

`minTime` and its helpers belong inside the supplied `Solution` class. Put any imports above the class. 


```java
static long minTime(long[] machines, long goal) {
    long fastest = machines[0];
    for (long period : machines) {
        fastest = Math.min(fastest, period);
    }
    long low = 1;
    long high = fastest * goal;
    while (low < high) {
        long mid = low + (high - low) / 2;
        if (reachesGoal(machines, goal, mid)) {
            high = mid;
        } else {
            low = mid + 1;
        }
    }
    return low;
}

private static boolean reachesGoal(long[] machines, long goal, long day) {
    long produced = 0;
    for (long period : machines) {
        produced += day / period;
        if (produced >= goal) {
            return true;
        }
    }
    return false;
}
```

## 11. Code walkthrough

Integer division floors each completed item count. The predicate returns as soon as enough items are available. Prior to the final add, produced is less than goal, so its sum with one long quotient is safe under the verified bounds.

## 12. Detailed dry run

### Input


```text
3 10
1 3 4
```

### Initial state

The fastest period is 1, so the initial interval is [1,10]. The production column gives exact totals unless the predicate stops early.

### Step-by-step execution

| Low | High | Mid | Production or predicate evidence | New interval |
|---|---|---|---|---|
| 1 | 10 | 5 | 5+1+1=7 | [6,10] |
| 6 | 10 | 8 | 8+2=10, stops early | [6,8] |
| 6 | 8 | 7 | 7+2+1=10 | [6,7] |
| 6 | 7 | 6 | 6+2+1=9 | [7,7] |

### Final output


```text
7
```

## 13. Proof of correctness

For any period p, floor(d/p) is nondecreasing in d. Their sum is thus monotone and the first feasible day lies between 1 and U. If mid is feasible, that first day cannot exceed mid, so retaining mid is necessary. Otherwise no earlier day is feasible. The shrinking interval preserves the first feasible day and terminates with that single value.

## 14. Time and space complexity analysis

Let n be machine count and U the fastest period times the goal.

### Time complexity

Finding the bound costs Θ(n). Each of O(log U) checks uses up to n divisions. The overall expression is O(n(1 + log U)), commonly written O(n log U) for U > 1.

### Space complexity

The method reads the supplied array and holds only scalar state.

### Approach comparison

| Approach | Time complexity | Auxiliary space | Advantages | Limitations |
|---|---|---|---|---|
| Baseline | O(nU) | O(1) | Straightforward time model | U can be as large as 10¹⁸. |
| Heap of completion events | O(n + goal log(n + 1)) | O(n) | Useful for small goals and event traces | One extraction per item |
| Recommended | O(n log U) | O(1) | Handles enormous time bounds | Recalculates the count at each midpoint |

## 15. Edge cases and boundary conditions

- One machine gives period × goal.
- A goal of one gives the minimum period.
- Equal periods can batch completions.
- The maximum time bound is 10¹⁸.

## 16. Test cases and expected results

A slash in the input or output column separates lines. Every listed case was executed locally through the HackerRank Java 8 starter driver. Additional examples were independently derived before execution.

| Test case | Input | Expected output | Purpose | Verification |
|---|---|---|---|---|
| TC01 | `2 5 / 2 3` | `6` | Official sample 1 | TESTED |
| TC02 | `3 10 / 1 3 4` | `7` | Official sample 2 | TESTED |
| TC03 | `3 12 / 4 5 6` | `20` | Official sample 3 | TESTED |
| TC04 | `1 1 / 9` | `9` | Minimum goal | TESTED |
| TC05 | `3 2 / 5 5 5` | `5` | Simultaneous completion | TESTED |
| TC06 | `1 1000000000 / 1000000000` | `1000000000000000000` | Maximum time bound | TESTED |

## 17. Common mistakes and interview pitfalls

- Use long for the product as well as the search bounds.
- Test production ≥ goal since a day may overshoot.
- A feasible midpoint must remain a candidate.

## 18. Interview follow-up questions and answers

- What if machines start on different days? Sum each machine’s completed count after its start offset and retain monotonicity.
- Can equal periods be compressed? Yes. Multiply each period’s quotient by its multiplicity, using saturation at the goal.
- Why is day zero excluded? A positive goal and every positive period guarantee zero production then.

## 19. Key takeaways and revision notes

Turn elapsed time into a monotone count and locate the first feasible day. Time O(n log U), auxiliary space O(1).

## 20. References and validation status

- Specification **VERIFIED**. The canonical challenge page supplies the statement, constraints, samples, and Java 8 starter. [HackerRank challenge](https://www.hackerrank.com/challenges/minimum-time-required/problem).
- Java **COMPILED**. JDK 17 built the assembled starter with both `--release 8` and `--release 17`. The Java 8 build ran on JDK 8. The Java 17 build ran on JDK 17 and JDK 21.
- Official samples **TESTED**. 3 official sample input/output sets passed.
- Additional cases **TESTED**. 3 table cases and the dry run passed. 1 stress cases passed.
- Differential testing **DIFFERENTIAL_TESTED**. 100 generated stdin cases matched an independent reference using seed 1729. Reference method — Checking every candidate day in ascending order.
- HackerRank submission **UNVERIFIED**. No submission was made.
