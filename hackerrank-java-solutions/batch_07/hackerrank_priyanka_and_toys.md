# Problem 155: Priyanka and Toys

## 1. Problem overview

| Attribute | Details |
|---|---|
| Problem number | 155 |
| Platform | HackerRank |
| Problem title | Priyanka and Toys |
| Difficulty | Easy |
| Category | Greedy |
| Primary pattern | Cover from the lightest uncovered weight |
| Secondary patterns | Bounded-coordinate scan |
| Data structures | Boolean weight occupancy array |
| Programming language | Java |
| Java compatibility | Java 17 target, tested on Java 8, 17 and 21 |
| Optimal time complexity | O(n+W) |
| Auxiliary space complexity | O(W) |
| Problem URL | [Official challenge](https://www.hackerrank.com/challenges/priyanka-and-toys/problem) |
| Verification status | Verified |

## 2. Problem statement

Group all toys into as few containers as possible. Every container may hold toys whose weights differ from its minimum weight by at most four. There is no limit on the number of toys at an allowed weight.

## 3. Constraints

There are 1–100,000 toys and weights 0–10,000. Repeated weights do not affect the number of containers required.

## 4. Input and output format

### Input format

Read n followed by n toy weights.

### Output format

Return the minimum container count as int.

### Function signature

```java
public static int toys(List<Integer> w)
```

### Sample input

Official sample.

```text
8
1 2 3 21 7 12 14 21
```

### Sample output

```text
4
```

### Sample explanation

One optimum covers weights [1,2,3], [7], [12,14] and both toys weighing 21, using four containers.

## 5. Interview explanation

I start each container at the lightest weight I have not covered. Any valid solution needs a container for that toy, and because it is the lightest remaining toy, its container can cover at most weights up to four above it. I can include every remaining toy within that range without making the container invalid or creating a capacity issue. This cannot hurt an optimum because I can move those toys into this container from any other ones and retain the remaining groups. Then I repeat at the next uncovered weight. Sorting is a general way to find that order; here weights stop at ten thousand, so a Boolean occupancy table lets me scan them directly and combine duplicates.

## 6. Algorithmic intuition and pattern recognition

The lightest uncovered toy forces an interval of known right limit. Taking the entire feasible interval leaves the smallest possible suffix of work.

## 7. Approach 1 — Brute-force solution

### Intuition

Search all ways of partitioning toys into valid groups.

### Algorithm

1. For a remaining toy, enumerate groups containing it whose weight span is at most four.
2. Recursively solve the remaining toys.
3. Choose the group leading to the smallest total.

### Pseudocode

```text
solve(remaining) = min(1 + solve(remaining minus group))
over valid groups containing one fixed remaining toy
```

### Complexity

Time Exponential number of partitions. Auxiliary space O(n²).

### Limitations

This enumerates many groupings that differ only in redundant placement choices.

## 8. Approach 2 — Improved solution

Sort weights and greedily skip all weights within four of each new minimum.

Time O(n log n). Auxiliary space O(n) for a copy. Sorting works for large or sparse unbounded weights. Direct occupancy avoids it on the published range.

## 9. Approach 3 — Optimal solution

### 9.1 Core insight

All toys in [minimum,minimum+4] can be loaded together in the container required for the current lightest toy.

### 9.2 Algorithm

1. Find the largest weight and mark all occupied weights.
2. Scan weights from zero upward.
3. When a weight is occupied and uncovered, count one container and jump past its inclusive weight interval.

### 9.3 Data structure selection

A Boolean array marks only whether a weight occurs. Multiple copies always fit in the same container.

### 9.4 Pseudocode

```text
for weight from 0 to W:
    if occupied[weight]:
        containers++
        skip through weight+4 inclusive
```

### 9.5 Algorithm visualization

Section 12 traces how each new lightest weight sets one container's inclusive interval.

## 10. Optimal Java code solution

Replace the supplied `Result` class with the class below. Put its imports with the starter imports and retain the supplied driver.

```java
import java.util.*;

class Result {
    public static int toys(List<Integer> w) {
        int largestWeight = 0;
        for (int weight : w) {
            largestWeight = Math.max(largestWeight, weight);
        }
        boolean[] present = new boolean[largestWeight + 1];
        for (int weight : w) {
            present[weight] = true;
        }

        int containers = 0;
        for (int weight = 0; weight <= largestWeight; weight++) {
            if (present[weight]) {
                containers++;
                weight += 4;
            }
        }
        return containers;
    }
}
```

## 11. Code walkthrough

- The maximum weight limits the direct-address array.
- The jump of four combines with the loop increment to resume at weight+5.
- Absent weights do not open containers.

## 12. Detailed dry run

### Input

```text
7
0 4 4 5 9 10 14
```

### Initial state

Occupied weights are 0,4,5,9,10,14.

### Step-by-step execution

| Step | Current element/state | Operation | Updated state | Result |
|---:|---|---|---|---|
| 1 | First weight 0 | Open [0,4] | Covers three toys | 1 |
| 2 | Next weight 5 | Open [5,9] | Covers 5 and 9 | 2 |
| 3 | Next weight 10 | Open [10,14] | Covers 10 and 14 | 3 |

### Final output

```text
3
```

## 13. Proof of correctness

Let w be the minimum uncovered weight. In any optimal grouping of the remaining toys, the container containing w can include only weights at most w+4. Moving all other remaining toys in that interval into this group preserves validity. Their original groups can only shrink, which never increases their weight spans or the number of containers. So an optimal grouping exists that starts with the greedy group. Removing it and applying the same argument to the remaining suffix proves the minimum count.

## 14. Time and space complexity analysis

### Time complexity

n counts toys and W is the largest weight. The scans and occupancy initialization cost O(n+W), with every coordinate visited or skipped at most once.

### Space complexity

The weight table uses O(W+1) Boolean entries.

### Approach comparison

| Approach | Time | Auxiliary space | Trade-off |
|---|---|---|---|
| Baseline | Exponential number of partitions | O(n²) | Exact small-case group search |
| Sorted greedy scan | O(n log n) | O(n) for a copy | Independent of maximum weight |
| Recommended | O(n+W) | O(W) | Uses bounded weights without comparison sorting |

## 15. Edge cases and boundary conditions

- One toy or a collection of identical toys needs one container.
- A difference of exactly four is allowed.
- Zero is a legal weight and can be a container's minimum.

## 16. Test cases and expected results

The fixtures below ran locally on all three Java runtimes. Input and output cells preserve line order.

| Test case | Input | Expected output | Purpose | Verification |
|---|---|---|---|---|
| TC01 | 8<br>1 2 3 21 7 12 14 21 | 4 | Official sample | TESTED |
| TC02 | 1<br>0 | 1 | Single zero-weight toy | TESTED |
| TC03 | 2<br>2 6 | 1 | Exactly four apart | TESTED |
| TC04 | 3<br>1 6 11 | 3 | Separated weights | TESTED |
| TC05 | 7<br>0 4 4 5 9 10 14 | 3 | Detailed dry run | TESTED |
| TC06 | Maximum orders and weight range (generated) | 2 | Maximum orders and weight range | TESTED |

## 17. Common mistakes and interview pitfalls

- Using a strict gap less than four excludes legal boundary toys.
- Computing the limit from the most recently loaded toy can produce invalid chains of larger spans.
- Opening a container for an unoccupied weight overstates the result.

## 18. Interview follow-up questions and answers

- **What if a container also had a weight capacity?** Then the exchange argument may fail because moving all eligible toys could exceed capacity.
- **Could sorted input be processed directly?** Yes, scan once and retain the current container's maximum allowed weight.
- **Why can multiplicity be ignored?** There is no quantity limit, so all toys of an included weight fit together.

## 19. Key takeaways and revision notes

Anchor each new group at the lightest remaining weight and cover its entire legal interval.

- Time O(n+W).
- Auxiliary space O(W).

## 20. References and validation status

- Official specification and Java starter. [HackerRank — Priyanka and Toys](https://www.hackerrank.com/challenges/priyanka-and-toys/problem)
- **VERIFIED**. The public statement and Java submission contract agree for the implemented behavior.
- **COMPILED**. JDK 17 compiled the code in Java 8 and Java 17 release modes.
- **TESTED**. 1 official sample or worked-example fixture(s), 3 additional fixture(s), the dry run and 1 stress or numeric-width fixture(s) passed on each of Java 8, 17 and 21.
- **DIFFERENTIAL_TESTED**. 100 generated comparisons passed on each JVM with seed 1729. The reference used exhaustive grouping of small toy sets by valid weight span.
- HackerRank acceptance **UNVERIFIED**. No platform submission was made.
