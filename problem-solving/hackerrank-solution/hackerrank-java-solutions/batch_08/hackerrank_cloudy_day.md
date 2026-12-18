# Problem 199: Cloudy Day

## 1. Problem overview

| Attribute | Details |
|---|---|
| Problem number | 199 |
| Platform | HackerRank |
| Problem title | Cloudy Day |
| Difficulty | Medium |
| Category | Sorting and scanning |
| Primary pattern | Event sweep with exclusive cloud attribution |
| Secondary patterns | Inclusive intervals, active count and XOR |
| Data structures | Packed events and per-cloud population sums |
| Programming language | Java |
| Java compatibility | Java 17 target, tested on Java 8, 17 and 21 |
| Optimal time complexity | O((n+m) log(n+m+1)) |
| Auxiliary space complexity | O(n+m) |
| Problem URL | [Official challenge](https://www.hackerrank.com/challenges/cloudy-day/problem) |
| Verification status | Verified |

## 2. Problem statement

Each town has a location and population. A cloud centered at y with radius r covers the inclusive interval [y−r,y+r]. Remove exactly one cloud and maximize the population of towns covered by no remaining cloud.

## 3. Constraints

There are 1–200,000 towns and 1–100,000 clouds. Positions, radii and town populations are 1–10⁹. Multiple towns may share a coordinate. Population totals need long.

## 4. Input and output format

### Input format

Read n, town populations and positions, then m, cloud centers and radii, using one line for each array.

### Output format

Return the maximum sunny population as long.

### Function signature

```java
public static long maximumPeople(List<Long> p, List<Long> x, List<Long> y, List<Long> r)
```

### Sample input

Official sample.

```text
2
10 100
5 100
1
4
1
```

### Sample output

```text
110
```

### Sample explanation

The town at position 100 is already sunny with population 100. Removing the only cloud uncovers position 5 and adds 10, so return 110.

## 5. Interview explanation

I classify each town by the number of clouds covering it. A town with zero clouds is always sunny. A town with exactly one adds its population to the benefit of removing that cloud. A town with multiple clouds cannot become sunny by removing just one. I sort cloud starts, town visits and cloud ends on the coordinate line. At the same coordinate I process starts first and ends last because cloud boundaries are inclusive. I keep the number of active clouds and the XOR of their IDs. Insertions and deletions both toggle an ID. The count tells me when the XOR is a real single-cloud ID, so I do not need a balanced tree of active clouds. The answer is the always-sunny population plus the largest removal benefit.

## 6. Algorithmic intuition and pattern recognition

The only town populations a cloud removal can change are those attributed exclusively to that cloud. An event sweep determines that attribution once.

## 7. Approach 1 — Brute-force solution

### Intuition

Try removing each cloud and recompute coverage at every town by direct interval checks.

### Algorithm

1. Select one cloud to omit.
2. Check each town against every remaining cloud.
3. Add people in uncovered towns and maximize across choices.

### Pseudocode

```text
for cloud to omit:
    sunny = sum population of towns outside all other cloud ranges
    maximize sunny
```

### Complexity

Time O(nm²). Auxiliary space O(1).

### Limitations

This repeatedly recomputes nearly identical cloud coverage.

## 8. Approach 2 — Improved solution

Sweep sorted endpoints and towns while maintaining a set of all current cloud IDs.

Time O((n+m) log(n+m+1)). Auxiliary space O(n+m). An active set supports enumeration of all identities but is unnecessary when only the lone owner of singly covered towns matters.

## 9. Approach 3 — Optimal solution

### 9.1 Core insight

Use active cardinality to classify a town, and active XOR to recover the sole covering cloud only when cardinality is one.

### 9.2 Algorithm

1. Create start and end events for every cloud and a town event for every town.
2. Sort events by coordinate and type order start, town, end.
3. Maintain active count and XOR of IDs, accumulating always sunny and exclusive populations.
4. Return always sunny plus the largest exclusive cloud total.

### 9.3 Data structure selection

A packed long orders a signed coordinate before event type and an 18-bit identifier. Long arrays hold population sums. Active count and ID XOR are scalar.

### 9.4 Pseudocode

```text
sort all events by coordinate, then START < TOWN < END
on START: active++; signature XOR=cloudId
on END: active--; signature XOR=cloudId
on TOWN: add to baseline when active==0, or to exclusive[signature] when active==1
return baseline + max exclusive total
```

### 9.5 Algorithm visualization

```mermaid
flowchart LR
    A[Sort starts, towns and ends by position] --> B[At ties: starts before towns before ends]
    B --> C{How many active clouds?}
    C -->|Zero| D[Add to always-sunny population]
    C -->|One| E[Add to the sole cloud's benefit]
    C -->|Two or more| F[No single removal helps]
    D --> G[Add largest benefit to always-sunny total]
    E --> G
```

## 10. Optimal Java code solution

Replace the supplied `Result` class with the class below. Put its imports with the starter imports and retain the supplied driver.

```java
import java.util.*;

class Result {
    private static final int ID_BITS = 18;
    private static final int ID_MASK = (1 << ID_BITS) - 1;
    private static final int START = 0;
    private static final int TOWN = 1;
    private static final int END = 2;

    public static long maximumPeople(List<Long> p, List<Long> x, List<Long> y, List<Long> r) {
        int towns = p.size();
        int clouds = y.size();
        long[] population = new long[towns];
        long[] events = new long[towns + 2 * clouds];
        Iterator<Long> townCoordinates = x.iterator();
        int index = 0;
        for (long people : p) {
            population[index] = people;
            events[index] = event(townCoordinates.next(), TOWN, index);
            index++;
        }
        Iterator<Long> radius = r.iterator();
        int cloud = 0;
        for (long center : y) {
            long extent = radius.next();
            events[index++] = event(center - extent, START, cloud);
            events[index++] = event(center + extent, END, cloud);
            cloud++;
        }
        Arrays.sort(events);

        long alwaysSunny = 0;
        long[] exclusive = new long[clouds];
        int active = 0;
        int activeIds = 0;
        for (long entry : events) {
            int type = (int) (entry >>> ID_BITS) & 3;
            int id = (int) entry & ID_MASK;
            if (type == START) {
                active++;
                activeIds ^= id;
            } else if (type == END) {
                active--;
                activeIds ^= id;
            } else if (active == 0) {
                alwaysSunny += population[id];
            } else if (active == 1) {
                exclusive[activeIds] += population[id];
            }
        }

        long best = 0;
        for (long gain : exclusive) {
            best = Math.max(best, gain);
        }
        return alwaysSunny + best;
    }

    private static long event(long coordinate, int type, int id) {
        return (coordinate << (ID_BITS + 2)) | ((long) type << ID_BITS) | id;
    }
}
```

## 11. Code walkthrough

- Signed long key ordering still puts negative left endpoints first because the packed coordinate stays in range.
- The equal-coordinate event order includes both endpoints of every cloud interval.
- The XOR value is only interpreted as an ID when the active count is one.

## 12. Detailed dry run

### Input

```text
6
5 10 20 30 40 50
1 3 4 5 7 8
3
3 5 7
1 1 1
```

### Initial state

Cloud IDs 0, 1 and 2 cover [2,4], [4,6] and [6,8]. Baseline and all exclusive totals start zero.

### Step-by-step execution

| Step | Current element/state | Operation | Updated state | Result |
|---:|---|---|---|---|
| 1 | Town 1 | No cloud active | Baseline 5 | — |
| 2 | Town 3 | Only cloud 0 covers it | Exclusive[0]=10 | — |
| 3 | Town 4 | Cloud 1 begins before town and cloud 0 ends afterward | Active count 2 | Its 20 cannot be rescued |
| 4 | Town 5 | Only cloud 1 covers it | Exclusive[1]=30 | — |
| 5 | Towns 7 and 8 | Only cloud 2 covers both, including endpoint 8 | Exclusive[2]=90 | Best gain 90 |
| 6 | Remove cloud 2 | Add baseline 5 to gain 90 | Sunny population | 95 |

### Final output

```text
95
```

## 13. Proof of correctness

The sweep processes a cloud's start before towns at its left endpoint and its end after towns at its right endpoint. Thus at each town the active set is exactly the covering clouds. Count records its cardinality, and toggling IDs at both boundaries maintains the XOR of that set. If the count is one, that XOR is its sole member. Removing cloud c leaves always-sunny towns uncovered, newly uncovers exactly towns counted in exclusive[c], and cannot uncover multiply covered towns. Therefore taking the largest exclusive sum yields the maximum for one removal.

## 14. Time and space complexity analysis

### Time complexity

There are n+2m events. Building and scanning them take O(n+m). Sorting takes O((n+m) log(n+m+1)).

### Space complexity

The events, copied town populations and exclusive cloud gains use O(n+m) auxiliary storage.

### Approach comparison

| Approach | Time | Auxiliary space | Trade-off |
|---|---|---|---|
| Baseline | O(nm²) | O(1) | Direct scenario oracle for small cases |
| Event sweep with active set | O((n+m) log(n+m+1)) | O(n+m) | Can expose every covering cloud |
| Recommended | O((n+m) log(n+m+1)) | O(n+m) | Attributes all towns in one ordered coordinate sweep |

## 15. Edge cases and boundary conditions

- Towns exactly at endpoints are covered.
- Duplicate centers or identical coverage intervals can give no single-cloud benefit.
- If every town is already sunny, any removal preserves the full population.

## 16. Test cases and expected results

The fixtures below ran locally on all three Java runtimes. Input and output cells preserve line order.

| Test case | Input | Expected output | Purpose | Verification |
|---|---|---|---|---|
| TC01 | 2<br>10 100<br>5 100<br>1<br>4<br>1 | 110 | Official sample | TESTED |
| TC02 | 3<br>4 5 6<br>1 2 3<br>1<br>2<br>1 | 15 | One cloud removes every shadow | TESTED |
| TC03 | 2<br>9 20<br>2 100<br>2<br>2 2<br>1 1 | 20 | Two identical clouds remain overlapping | TESTED |
| TC04 | 3<br>3 5 7<br>4 4 12<br>2<br>5 12<br>1 1 | 8 | Coincident towns at inclusive left edge | TESTED |
| TC05 | 6<br>5 10 20 30 40 50<br>1 3 4 5 7 8<br>3<br>3 5 7<br>1 1 1 | 95 | Detailed dry run | TESTED |
| TC06 | Maximum event and population totals (generated) | 200000000000000 | Maximum event and population totals | TESTED |

## 17. Common mistakes and interview pitfalls

- Removing end events before towns excludes an inclusive right endpoint.
- Using only the XOR without active cardinality misidentifies overlaps as single coverage.
- Summing populations in int overflows with many large towns.

## 18. Interview follow-up questions and answers

- **How can you return which cloud to remove?** Track the cloud index with the largest exclusive population and choose any index on ties.
- **What if exactly two clouds may be removed?** Towns covered by exactly two clouds become pair-specific gains, so sole coverage alone is insufficient.
- **Could you avoid packed event fields?** Sort small event objects by coordinate and type, trading allocations for more explicit representation.

## 19. Key takeaways and revision notes

Separate always-sunny towns from exclusive coverage, and use inclusive event order to attribute each rescue to one cloud.

- Time O((n+m) log(n+m+1)).
- Auxiliary space O(n+m).

## 20. References and validation status

- Official specification and Java starter. [HackerRank — Cloudy Day](https://www.hackerrank.com/challenges/cloudy-day/problem)
- **VERIFIED**. The public statement and Java submission contract agree for the implemented behavior.
- **COMPILED**. JDK 17 compiled the code in Java 8 and Java 17 release modes.
- **TESTED**. 1 official sample or worked-example fixture(s), 3 additional fixture(s), the dry run and 1 stress or numeric-width fixture(s) passed on each of Java 8, 17 and 21.
- **DIFFERENTIAL_TESTED**. 100 generated comparisons passed on each JVM with seed 1729. The reference used trying each cloud removal and directly testing town coverage against all other clouds.
- HackerRank acceptance **UNVERIFIED**. No platform submission was made.
