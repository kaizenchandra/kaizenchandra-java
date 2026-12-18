# Problem 191: The Indian Job

## 1. Problem overview

| Attribute | Details |
|---|---|
| Problem number | 191 |
| Platform | HackerRank |
| Problem title | The Indian Job |
| Difficulty | Medium |
| Category | Dynamic programming |
| Primary pattern | Two-lane subset partition |
| Secondary patterns | Interval scheduling equivalence, zero-one sums |
| Data structures | Boolean reachable-duration table |
| Programming language | Java |
| Java compatibility | Java 17 target, tested on Java 8, 17 and 21 |
| Optimal time complexity | O(n·min(G,T)+n) |
| Auxiliary space complexity | O(min(G,T)) |
| Problem URL | [Official challenge](https://www.hackerrank.com/challenges/the-indian-job/problem) |
| Verification status | Verified |

## 2. Problem statement

Schedule a set of uninterrupted tasks in a shared time window of length G, with at most two tasks active at once. Tasks can touch at a shared endpoint and finish exactly at G. Decide whether all tasks fit.

## 3. Constraints

There are 1–20 cases, 1–100 tasks, 0≤G≤10⁶ and 0≤duration≤100. The sum T of durations is at most 10,000. The code allocates a DP array only if G<T≤2G.

## 4. Input and output format

### Input format

Read the case count, then n G and one row of n durations for each case.

### Output format

Return YES if all tasks fit or NO otherwise.

### Function signature

```java
static String indianJob(int g, int[] arr)
```

### Sample input

Official sample.

```text
2
3 4
2 4 2
3 2
2 4 2
```

### Sample output

```text
YES
NO
```

### Sample explanation

For durations [2,4,2] and G=4, place the duration-four task in one lane and both duration-two tasks in the other. With G=2, the duration-four task cannot fit at all.

## 5. Interview explanation

The timing condition is equivalent to using two work lanes. Any schedule with at most two concurrent tasks can be colored with two lanes by processing start times in order and assigning each positive-duration task to an available lane. Conversely, once I partition the tasks into two groups, I can schedule each group back to back in its own lane. If the total duration is T and one group has duration s, both finish on time exactly when T minus G is at most s and s is at most G. I use zero-one subset-sum DP to see which group totals are possible. Iterating the sum downward ensures each task enters at most once. Simple capacity checks handle enormous deadlines without allocating a huge table.

## 6. Algorithmic intuition and pattern recognition

A feasible two-concurrent schedule exists exactly when there is a partition into two loads each at most the deadline.

## 7. Approach 1 — Brute-force solution

### Intuition

Enumerate all ways of assigning tasks to two lanes and test their loads.

### Algorithm

1. Choose a subset for lane one.
2. Assign every omitted task to lane two.
3. Accept any pair of loads at most G.

### Pseudocode

```text
for every subset of tasks:
    s = sum durations in subset
    if s <= G and T-s <= G: return YES
return NO
```

### Complexity

Time O(n·2ⁿ). Auxiliary space O(n).

### Limitations

Exhaustive assignment is unworkable at 100 tasks.

## 8. Approach 2 — Improved solution

Use a table indexed by the number of processed tasks and current lane-one load.

Time O(n·G) when G<T. Auxiliary space O(n·G). The explicit table can reconstruct an assignment. Descending one-row updates suffice for a yes/no decision.

## 9. Approach 3 — Optimal solution

### 9.1 Core insight

Find any subset load in the inclusive interval [T−G,G]. Its complement is the other lane's load.

### 9.2 Algorithm

1. Reject a task longer than G.
2. Return YES if T≤G, or NO if T>2G.
3. For remaining cases, track reachable subset durations through G with descending updates.
4. Accept if any reachable duration is at least T−G.

### 9.3 Data structure selection

A Boolean table uses one slot per candidate first-lane duration. Zero-duration tasks do not change reachability.

### 9.4 Pseudocode

```text
possible[0]=true
for duration d:
    for s=G down to d: possible[s] |= possible[s-d]
return YES if any possible[s] for s in [T-G,G]
```

### 9.5 Algorithm visualization

Section 12 traces a reachable balanced partition for a tight deadline.

## 10. Optimal Java code solution

Paste the method into the supplied `Solution` class, retaining the input and output driver.

Paste the method into the supplied `Solution` class. The published Java driver contains `String indianJob = g(arr);` followed by a reference to undeclared `result`. Replace the assignment with `String result = indianJob(g, arr);` and keep the following write. The original method signature is retained.

```java
static String indianJob(int g, int[] arr) {
    int total = 0;
    for (int duration : arr) {
        if (duration > g) {
            return "NO";
        }
        total += duration;
    }
    if (total <= g) {
        return "YES";
    }
    if (total > 2L * g) {
        return "NO";
    }

    boolean[] possible = new boolean[g + 1];
    possible[0] = true;
    for (int duration : arr) {
        if (duration == 0) {
            continue;
        }
        for (int time = g; time >= duration; time--) {
            possible[time] |= possible[time - duration];
        }
    }
    for (int time = total - g; time <= g; time++) {
        if (possible[time]) {
            return "YES";
        }
    }
    return "NO";
}
```

## 11. Code walkthrough

- All small failures and one-lane successes are handled before allocating.
- Descending iteration prevents consuming a duration more than once.
- The last scan uses inclusive endpoints because finishing exactly at G is allowed.

## 12. Detailed dry run

### Input

```text
1
4 9
6 5 4 3
```

### Initial state

Total is 18 and target interval is [9,9]. Only duration 0 is reachable initially.

### Step-by-step execution

| Step | Current element/state | Operation | Updated state | Result |
|---:|---|---|---|---|
| 1 | Process duration 6 | Add sum 6 | Reachable {0,6} | — |
| 2 | Process duration 5 | Add 5; 6+5 exceeds capacity | {0,5,6} | — |
| 3 | Process duration 4 | Add 4 and 5+4 | {0,4,5,6,9} | 9 reachable |
| 4 | Process duration 3 | Add paths including 6+3 | A 9 load is still reachable | Complement 9, YES |

### Final output

```text
YES
```

## 13. Proof of correctness

Sort tasks by start time in any feasible schedule. At each positive-duration start, at most one previously started task overlaps it; otherwise there would immediately be three active tasks. Assign it to a free lane. This proves feasibility implies a partition into two lanes of capacity G; zero-duration tasks take no capacity. Conversely scheduling each lane sequentially realizes any such partition. After processing each duration, descending DP records exactly the sums formed by using each processed task once or skipping it. Thus a reachable sum in [T−G,G] is necessary and sufficient.

## 14. Time and space complexity analysis

### Time complexity

Computing T costs O(n). The DP runs only with G<T and costs O(nG), giving the stated O(n·min(G,T)+n) bound.

### Space complexity

An executed DP uses G+1 flags only when G<T; otherwise working state is constant.

### Approach comparison

| Approach | Time | Auxiliary space | Trade-off |
|---|---|---|---|
| Baseline | O(n·2ⁿ) | O(n) | Exact small-case oracle |
| Full subset-sum table | O(n·G) when G<T | O(n·G) | Keeps all historical decisions |
| Recommended | O(n·min(G,T)+n) | O(min(G,T)) | Decides a scheduling problem through subset reachability |

## 15. Edge cases and boundary conditions

- Zero durations can all finish at time zero.
- Meeting G exactly is allowed.
- Total duration at most 2G can still be infeasible because tasks are indivisible.

## 16. Test cases and expected results

The fixtures below ran locally on all three Java runtimes. Input and output cells preserve line order.

| Test case | Input | Expected output | Purpose | Verification |
|---|---|---|---|---|
| TC01 | 2<br>3 4<br>2 4 2<br>3 2<br>2 4 2 | YES<br>NO | Official sample | TESTED |
| TC02 | 1<br>3 0<br>0 0 0 | YES | Zero deadline with zero durations | TESTED |
| TC03 | 1<br>3 6<br>4 4 4 | NO | Total fits but no equal partition | TESTED |
| TC04 | 1<br>3 1000000<br>100 50 0 | YES | One large deadline needs no DP | TESTED |
| TC05 | 1<br>4 9<br>6 5 4 3 | YES | Detailed dry run | TESTED |
| TC06 | Maximum total time split between two lanes (generated) | YES | Maximum total time split between two lanes | TESTED |

## 17. Common mistakes and interview pitfalls

- Checking total capacity alone ignores indivisible jobs.
- Ascending updates allow one job to be used repeatedly.
- Allocating to the full deadline before checking T can waste memory.

## 18. Interview follow-up questions and answers

- **How can you output the two lane assignments?** Save the item and predecessor responsible for a reachable subset, then put all other items in lane two.
- **Would three lanes still reduce to one subset sum?** No, the remaining work must itself be split across two lanes and needs more information.
- **What if tasks could be preempted and moved between lanes?** The feasibility condition changes because an individual task need not consume one contiguous lane segment.

## 19. Key takeaways and revision notes

Convert concurrency into two sequential lanes, then look for a subset load that leaves a feasible complement.

- Time O(n·min(G,T)+n).
- Auxiliary space O(min(G,T)).

## 20. References and validation status

- Official specification and Java starter. [HackerRank — The Indian Job](https://www.hackerrank.com/challenges/the-indian-job/problem)
- **VERIFIED**. The public statement and Java submission contract agree for the implemented behavior.
- **COMPILED**. JDK 17 compiled the code in Java 8 and Java 17 release modes.
- **TESTED**. 1 official sample or worked-example fixture(s), 3 additional fixture(s), the dry run and 1 stress or numeric-width fixture(s) passed on each of Java 8, 17 and 21.
- **DIFFERENTIAL_TESTED**. 100 generated comparisons passed on each JVM with seed 1729. The reference used enumeration of every partition into two workload sums.
- HackerRank acceptance **UNVERIFIED**. No platform submission was made.
