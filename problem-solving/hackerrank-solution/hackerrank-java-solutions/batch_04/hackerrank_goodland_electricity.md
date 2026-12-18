# Problem 99: Goodland Electricity

## 1. Problem overview

| Attribute | Details |
|---|---|
| Problem number | 99 |
| Platform | HackerRank |
| Problem title | Goodland Electricity |
| Difficulty | Medium |
| Category | Greedy |
| Primary pattern | Rightmost eligible site |
| Secondary patterns | Interval coverage and exchange |
| Data structures | Iterator and scalar frontier |
| Programming language | Java |
| Java compatibility | Java 17 target. Executed locally on Java 8, 17, and 21. |
| Optimal time complexity | O(n) |
| Auxiliary space complexity | O(1) |
| Problem URL | [Official HackerRank challenge](https://www.hackerrank.com/challenges/pylons/problem) |
| Verification status | Verified |

## 2. Problem statement

Cover all cities on a line by placing facilities only at eligible cities. One facility serves all cities strictly less than distance k away. Return the minimum number or −1 if coverage is impossible.

## 3. Constraints

- 1 ≤ k ≤ n ≤ 100,000.
- An eligibility value is 0 or 1.
- Coverage extends k−1 cities on either side.

The rightmost city that can serve the first uncovered city reaches farthest toward the remaining suffix.

## 4. Input and output format

### Input format

Read n and k, then the n eligibility bits.

### Output format

Return the minimum facility count or −1.

### Function signature

```java
public static int pylons(int k, List<Integer> arr)
```

### Sample input

The first official sample is shown below.

```text
6 2
0 1 1 1 1 0
```

### Sample output

```text
2
```

### Sample explanation

With k=2, choose cities 1 and 4 using zero-based indexing. Their covered intervals are 0..2 and 3..5.

## 5. Interview explanation

I repeatedly look at the first city that is still uncovered. Any solution needs an eligible facility within k minus one positions of it. I choose the rightmost such site. It still covers the current city and reaches at least as far right as any alternative. Moving an optimal facility to this selected site can only lose cities to the left of the current frontier, which were already covered. To implement the choice efficiently, I scan eligibility only up to the current right boundary and remember the last eligible site seen. Both the scan cursor and uncovered city advance monotonically. If that remembered site is too far left, no site can cover the frontier. I clip the allowed interval at the city boundaries, so sites outside the array never participate.

## 6. Algorithmic intuition and pattern recognition

For interval coverage, prioritize the leftmost unsatisfied point and maximize the farthest endpoint among intervals that cover it.

## 7. Approach 1 — Brute-force solution

### Intuition

Enumerate all subsets of eligible sites.

### Algorithm

1. Try each subset.
2. Determine whether every city is covered.
3. Keep the smallest covering subset.

### Pseudocode

```text
for subset: mark covered intervals; minimize number of sites if all cities covered
```

### Complexity

- Time O(n·2ⁿ) upper bound.
- Auxiliary space O(n).

### Limitations

Too many eligible-site combinations.

## 8. Approach 2 — Improved solution

Precompute each position’s nearest eligible predecessor and query the right boundary directly. A single monotone iterator gives the same linear time without an auxiliary array.

## 9. Approach 3 — Optimal solution

### 9.1 Core insight

The chosen site must lie in [first−k+1, first+k−1], and the farthest right eligible site dominates the other options.

### 9.2 Algorithm

1. Track the leftmost uncovered city.
2. Extend the eligibility scan through its rightmost legal site.
3. Fail if the last seen eligible site precedes the legal interval.
4. Count the chosen facility and jump to the following uncovered city.

### 9.3 Data structure selection

A sequential cursor scans the eligibility list once. Remember only the last eligible site and next uncovered city.

### 9.4 Pseudocode

```text
while uncovered<n:
    scan through min(n−1,uncovered+k−1) remembering last eligible
    if latest < max(0,uncovered−k+1): return -1
    count++; uncovered=latest+k
```

### 9.5 Algorithm visualization

```mermaid
flowchart TD
    A["Find the leftmost uncovered city"] --> B{"Any city remains?"}
    B -->|No| C["Return the facility count"]
    B -->|Yes| D["Scan through the right edge of the legal interval"]
    D --> E{"Latest eligible site is in range?"}
    E -->|No| F["Return minus one"]
    E -->|Yes| G["Choose that site and advance past its coverage"]
    G --> A
```

## 10. Optimal Java code solution

Replace the supplied Result class and keep the driver. Put any imports above the class. 

```java
import java.util.Iterator;
import java.util.List;

class Result {
    public static int pylons(int k, List<Integer> arr) {
        int n = arr.size();
        Iterator<Integer> sites = arr.iterator();
        int scanned = 0;
        int latest = -1;
        int count = 0;
        int uncovered = 0;
        while (uncovered < n) {
            int right = Math.min(n - 1, uncovered + k - 1);
            while (scanned <= right) {
                if (sites.next() == 1) {
                    latest = scanned;
                }
                scanned++;
            }
            int left = Math.max(0, uncovered - k + 1);
            if (latest < left) {
                return -1;
            }
            count++;
            uncovered = latest + k;
        }
        return count;
    }
}
```

## 11. Code walkthrough

The scan boundary never shrinks because each successful site extends coverage past the current uncovered city. No sequential-list random access is required.

## 12. Detailed dry run

### Input

```text
8 2
0 1 1 0 1 0 1 0
```

### Initial state

Uncovered city 0; scan has not consumed the eligibility list.

### Step-by-step execution

| Uncovered | Eligible interval | Selected site | Next uncovered |
|---|---|---|---|
| 0 | [0,1] | 1 | 3 |
| 3 | [2,4] | 4 | 6 |
| 6 | [5,7] | 6 | 8 |

### Final output

```text
3
```

## 13. Proof of correctness

At each step any feasible continuation must cover u, the leftmost uncovered city. If no eligible site lies in its range, no continuation exists. Otherwise let g be the rightmost eligible site in range. A feasible solution using any other site p≤g for u can replace p with g. Both cover u, and g’s right endpoint is at least p’s, so every city at or right of u that p covered is still covered. Cities left of u are already handled by earlier choices. Hence some optimum uses g, and applying the exchange at each step establishes the count.

## 14. Time and space complexity analysis

n is the number of cities, k is the distance parameter.

### Time complexity

The scan cursor moves through each input once. The uncovered frontier advances at least one city per successful placement. Combined time is O(n).

### Space complexity

The iterator and a fixed number of scalar counters and positions use O(1) auxiliary space.

### Approach comparison

| Approach | Time | Auxiliary space | Advantages | Limitations |
|---|---|---|---|---|
| Baseline | O(n·2ⁿ) upper bound | O(n) | Direct correctness reference | Too many eligible-site combinations. |
| Nearest-site predecessor array | O(n) | O(n) | Gives constant-time candidate lookup | Stores a predecessor for each position |
| Recommended | O(n) | O(1) | The chosen site must lie in [first−k+1, first+k−1], and the farthest right eligible site dominates the other options. | Uses the verified input contract |

## 15. Edge cases and boundary conditions

- For k=1 every city needs its own facility.
- For k=n any one eligible site is sufficient.
- A single unserved boundary city makes the result −1.
- An eligible site picked early may cover across several zero entries.

## 16. Test cases and expected results

Slashes in test inputs and outputs separate lines. Additional expected results were independently derived and then compared through the Java driver.

| Test | Input | Expected output | Purpose | Verification |
|---|---|---|---|---|
| TC01 | `6 2 / 0 1 1 1 1 0` | `2` | Official sample 1 | TESTED |
| TC02 | `3 2 / 0 0 0` | `-1` | Cannot cover any city | TESTED |
| TC03 | `3 1 / 1 1 1` | `3` | Radius zero | TESTED |
| TC04 | `4 4 / 0 1 0 0` | `1` | Full range | TESTED |
| TC05 | `8 2 / 0 1 1 0 1 0 1 0` | `3` | Rightmost greedy choice | TESTED |

## 17. Common mistakes and interview pitfalls

- Use k−1 as the inclusive radius.
- Advance to site+k, one beyond the right endpoint.
- Discard a remembered site that is already too far left.

## 18. Interview follow-up questions and answers

- Can you return the chosen sites? Append latest after each successful placement.
- What if facilities cost different amounts? The farthest-right exchange may increase cost.
- Can the algorithm consume a stream? Yes, it uses a monotonically advancing iterator.

## 19. Key takeaways and revision notes

Cover the leftmost untouched city with the farthest-right eligible site in range. Time O(n), extra space O(1).

## 20. References and validation status

- Specification **VERIFIED**. The canonical challenge page supplies the problem statement, difficulty, constraints, examples, and Java starter. [Official HackerRank challenge](https://www.hackerrank.com/challenges/pylons/problem).
- Compilation **COMPILED**. JDK 17 compiled Java 8 and Java 17 builds, which ran locally on Java 8, 17, and 21.
- Samples and additional cases **TESTED**. 1 official sample set, 4 additional cases, the dry run, and 1 separate stress case passed.
- Differential testing **DIFFERENTIAL_TESTED**. 100 generated comparisons passed with seed 1729. Reference method — Enumerate all eligible facility subsets and test complete coverage.
- HackerRank submission **UNVERIFIED**. No submission was made.
