# Problem 166: Minimum Average Waiting Time

## 1. Problem overview

| Attribute | Details |
|---|---|
| Problem number | 166 |
| Platform | HackerRank |
| Problem title | Minimum Average Waiting Time |
| Difficulty | Hard |
| Category | Heaps |
| Primary pattern | Shortest available job dispatch |
| Secondary patterns | Arrival sweep, nonpreemptive scheduling |
| Data structures | Sorted order array, priority queue, long clock |
| Programming language | Java |
| Java compatibility | Java 17 target, tested on Java 8, 17 and 21 |
| Optimal time complexity | O(n log n) |
| Auxiliary space complexity | O(n) |
| Problem URL | [Official challenge](https://www.hackerrank.com/challenges/minimum-average-waiting-time/problem) |
| Verification status | Partial |

## 2. Problem statement

Orders arrive at specified times and require known cooking durations when they arrive. One oven runs one order at a time and cannot preempt it. The wait is completion time minus arrival time. The public prompt asks for the integer part of a minimum and says the cook does not know future orders. This implementation returns the result of shortest-available-first dispatch, which matches both official samples.

## 3. Constraints

There are 1–100,000 customers. Arrival times are 0–10⁹ and cook times are 1–10⁹. Input can be unsorted. Elapsed time, total wait and even the floored average can exceed int. A conservative total bound is n·10⁹+n(n+1)·10⁹/2, within long.

## 4. Input and output format

### Input format

Read n, then one arrival and cooking duration per line.

### Output format

Print the floored average completion-minus-arrival time. The public Java method returns int; the full numeric range uses the documented long-output driver.

### Function signature

```java
public static int minimumAverage(List<List<Integer>> customers)
```

### Sample input

Official sample.

```text
3
0 3
1 9
2 6
```

### Sample output

```text
9
```

### Sample explanation

At time zero only the duration-three order is available. After it completes, choose duration six before duration nine. Their completion-minus-arrival waits are 3, 7 and 17, so the integer average is 9.

## 5. Interview explanation

I simulate the scheduling policy by sorting orders by release time and using a min-heap of jobs that have arrived. When the heap is empty I advance the clock to the next arrival. Otherwise, after adding all newly released jobs, I choose the shortest available order and account for its completion time. The heap makes each dispatch logarithmic and the clock and sum need long. I would clarify the scheduling claim in an interview. Shortest available gives the earliest next completion and is optimal when all orders are ready together, but it does not always minimize total wait when another batch can arrive during the chosen job. The prompt gives no future knowledge, so this is a locally tested online policy, not a global scheduling proof.

## 6. Algorithmic intuition and pattern recognition

Separate admission by time from dispatch by duration. Best immediate dispatch is a well-defined online policy even when a global optimum for arbitrary arrivals cannot be certified by that rule.

## 7. Approach 1 — Brute-force solution

### Intuition

Simulate shortest-available dispatch by scanning all unfinished orders at every decision.

### Algorithm

1. Inspect unfinished orders for ones that have arrived.
2. Pick a shortest available job, or move time to the earliest next arrival.
3. Accumulate completion time minus arrival time.

### Pseudocode

```text
while unfinished:
    if none available: now = earliest remaining arrival
    order = available order with shortest duration
    now += order.duration
    total += now-order.arrival
```

### Complexity

Time O(n²). Auxiliary space O(n).

### Limitations

Repeated searches for available jobs scan almost the same list at consecutive decisions.

## 8. Approach 2 — Improved solution

Sort by arrival and keep currently available orders in an unsorted list.

Time O(n²+n log n). Auxiliary space O(n). Admission is then linear after sorting, but removing the shortest available order can still scan a large ready list. For the offline optimum on small inputs, enumerate all job orders and start each selected job at max(clock, arrival). This produces the best completion times for that fixed order and allows idle time when the next chosen job has yet to arrive. The search is factorial and needs advance release information.

## 9. Approach 3 — Optimal solution

### 9.1 Core insight

A single pointer adds arriving orders to a min-heap; polling chooses the shortest order ready at the current clock.

### 9.2 Algorithm

1. Copy and sort orders by arrival.
2. When no order is ready, jump to the next arrival.
3. Insert every order with arrival at most now.
4. Remove the least-duration order, advance time by its duration, and accumulate its total time in the system.

### 9.3 Data structure selection

A min-heap orders admitted jobs by duration and then arrival. The sorted array and next index manage future admission without using future durations in dispatch.

### 9.4 Pseudocode

```text
while unfinished orders remain:
    if ready empty: advance clock to next arrival
    enqueue orders whose arrival <= clock
    job = remove shortest ready order
    clock += job.duration
    total += clock-job.arrival
return total div n
```

### 9.5 Algorithm visualization

Section 12 traces queue changes across a busy interval and an idle gap.

## 10. Optimal Java code solution

Replace the supplied `Result` class with the class below. Put its imports with the starter imports and retain the supplied driver.

This is the shortest-available-first policy, with a checked version of the published signature. To handle wide answers, change `int result = Result.minimumAverage(customers);` to `long result = Result.shortestAvailableAverage(customers);` in the starter. Both drivers were checked on their supported ranges.

```java
import java.util.*;

class Result {
    public static int minimumAverage(List<List<Integer>> customers) {
        return Math.toIntExact(shortestAvailableAverage(customers));
    }

    public static long shortestAvailableAverage(List<List<Integer>> customers) {
        int[][] orders = new int[customers.size()][2];
        int index = 0;
        for (List<Integer> customer : customers) {
            orders[index][0] = customer.get(0);
            orders[index][1] = customer.get(1);
            index++;
        }
        Arrays.sort(orders, Comparator.comparingInt(order -> order[0]));
        PriorityQueue<int[]> ready = new PriorityQueue<>(
                Comparator.comparingInt((int[] order) -> order[1]).thenComparingInt(order -> order[0]));
        long now = 0;
        long total = 0;
        int next = 0;
        while (next < orders.length || !ready.isEmpty()) {
            if (ready.isEmpty()) {
                now = Math.max(now, orders[next][0]);
            }
            while (next < orders.length && orders[next][0] <= now) {
                ready.add(orders[next++]);
            }
            int[] order = ready.remove();
            now += order[1];
            total += now - order[0];
        }
        return total / orders.length;
    }
}
```

## 11. Code walkthrough

- When the heap is empty at loop entry, an unadmitted order is guaranteed by the loop condition.
- Admission includes jobs arriving at the exact completion time.
- Computing the average after accumulating all waits avoids early rounding.

## 12. Detailed dry run

### Input

```text
4
9 2
0 3
1 1
1 2
```

### Initial state

After sorting, the arrivals are 0, 1, 1 and 9. Time and accumulated wait are zero.

### Step-by-step execution

| Step | Current element/state | Operation | Updated state | Result |
|---:|---|---|---|---|
| 1 | Clock 0 | Admit duration 3 and cook it | Finish 3, wait 3 | Total 3 |
| 2 | Clock 3 | Admit both jobs from time 1, cook duration 1 | Finish 4, wait 3 | Total 6 |
| 3 | Clock 4 | Cook duration 2 | Finish 6, wait 5 | Total 11 |
| 4 | Clock 6, no ready jobs | Jump to 9, cook duration 2 | Finish 11, wait 2 | Total 13 |
| 5 | Final division | Floor 13/4 | Integer average | 3 |

### Final output

```text
3
```

## 13. Proof of correctness

Before dispatch, the heap contains exactly the uncompleted orders with arrival at or before the clock. Advancing to the next arrival only when the heap is empty preserves this property; adding all newly available orders restores it after each nonpreemptive cook. The comparator selects a shortest ready order, and each completed wait is exactly clock minus arrival. Induction therefore proves the returned floor average for this policy. For a batch in which all jobs are ready together, exchanging adjacent jobs with durations a>b from a,b to b,a lowers total completion time by a−b, giving shortest-first optimality for that restricted case. Future release times invalidate that exchange as a global argument, as the counterexample shows.

## 14. Time and space complexity analysis

### Time complexity

The sort and n heap insertions and removals take O(n log n). Admission and wait calculation outside the heap take O(n).

### Space complexity

The sorted order copy and ready heap occupy O(n) auxiliary space.

### Approach comparison

| Approach | Time | Auxiliary space | Trade-off |
|---|---|---|---|
| Baseline | O(n²) | O(n) | Reference for the same dispatch policy |
| Sorted admissions and list dispatch | O(n²+n log n) | O(n) | Removes repeated release-time searches |
| Recommended | O(n log n) | O(n) | Exact simulation of the stated online dispatch rule |

## 15. Edge cases and boundary conditions

- A single order's wait is exactly its cooking duration.
- Idle intervals advance time without adding a waiting order.
- Simultaneous arrivals must all enter the heap before choosing a job.

## 16. Test cases and expected results

The fixtures below ran locally on all three Java runtimes. Input and output cells preserve line order.

| Test case | Input | Expected output | Purpose | Verification |
|---|---|---|---|---|
| TC01 | 3<br>0 3<br>1 9<br>2 6 | 9 | Official sample | TESTED |
| TC02 | 3<br>0 3<br>1 9<br>2 5 | 8 | Official sample | TESTED |
| TC03 | 1<br>100 17 | 17 | One job at a late arrival | TESTED |
| TC04 | 3<br>0 7<br>0 2<br>0 1 | 4 | Shortest ready job wins a simultaneous tie in arrival | TESTED |
| TC05 | 5<br>0 4<br>0 5<br>5 1<br>5 1<br>5 1 | 6 | Shortest-available policy counterexample, expected policy average | TESTED |
| TC06 | 4<br>9 2<br>0 3<br>1 1<br>1 2 | 3 | Detailed dry run | TESTED |
| TC07 | Maximum simultaneous orders via long-output driver (generated) | 50000500000000 | Maximum simultaneous orders via long-output driver with the long-output driver | TESTED |

## 17. Common mistakes and interview pitfalls

- Treating arrival time as the dispatch priority reduces to first-come, first-served.
- Comparing SJF against arbitrary offline schedules requires acknowledging the documented counterexample.
- Dividing each order's wait separately loses fractional parts that can affect the final floor.

## 18. Interview follow-up questions and answers

- **Why use long for the output adapter?** A valid average of simultaneous long jobs can exceed Integer.MAX_VALUE.
- **Is shortest-first optimal if every job arrives at zero?** Yes, the adjacent exchange argument gives it.
- **How would an exact small-case offline checker work?** Enumerate orderings; for each sequence start each job at its earliest feasible time, then compare totals.

## 19. Key takeaways and revision notes

Use an arrival sweep and ready min-heap to implement the dispatch rule. Distinguish that simulation from an offline scheduling optimum.

- Time O(n log n).
- Auxiliary space O(n).

## 20. References and validation status

- Official specification and Java starter. [HackerRank — Minimum Average Waiting Time](https://www.hackerrank.com/challenges/minimum-average-waiting-time/problem)
- **PARTIAL**. Partial verification has two causes. The Java int return conflicts with valid wide averages. In addition, the statement does not justify global optimality of shortest-available-first with future arrivals. For orders (0,4), (0,5) and three copies of (5,1), this policy cooks the 4 and 5 first and produces total wait 31, floor average 6. A non-idling schedule starting with the length-5 job, then all three short jobs and finally the length-4 job totals 23, floor average 4. Both schedules were independently checked. The Java tests validate the stated dispatch policy and official examples, not a global optimum for arbitrary arrivals.
- **COMPILED**. JDK 17 compiled the code in Java 8 and Java 17 release modes.
- **TESTED**. 2 official sample or worked-example fixture(s), 3 additional fixture(s), the dry run and 1 stress or numeric-width fixture(s) passed on each of Java 8, 17 and 21.
- **DIFFERENTIAL_TESTED**. 100 generated comparisons passed on each JVM with seed 1729. The reference used linear scans of waiting jobs to simulate the same shortest-available dispatch policy.
- HackerRank acceptance **UNVERIFIED**. No platform submission was made.
