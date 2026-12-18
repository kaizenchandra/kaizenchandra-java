# Problem 111: Hackerland Radio Transmitters

## 1. Problem overview

| Attribute | Details |
|---|---|
| Problem number | 111 |
| Platform | HackerRank |
| Problem title | Hackerland Radio Transmitters |
| Difficulty | Medium |
| Category | Greedy |
| Primary pattern | Rightmost feasible transmitter |
| Secondary patterns | Bounded coordinate scan |
| Data structures | Boolean occupancy array |
| Programming language | Java |
| Java compatibility | Java 17 target, tested on Java 8, 17 and 21 |
| Optimal time complexity | O(n + R) |
| Auxiliary space complexity | O(R) |
| Problem URL | [Official challenge](https://www.hackerrank.com/challenges/hackerland-radio-transmitters/problem) |
| Verification status | Verified |

## 2. Problem statement

Cover every house on a line with as few transmitters as possible. Each transmitter must be installed at a house and covers houses within distance k in either direction. Several houses may occupy one coordinate.

## 3. Constraints

There are 1–100,000 houses. Both k and each coordinate are between 1 and 100,000. Since coordinates are bounded, scanning a Boolean occupancy array avoids comparison sorting.

## 4. Input and output format

### Input format

Read n and k, then the n house coordinates.

### Output format

Return the minimum number of transmitters as int.

### Function signature

```java
public static int hackerlandRadioTransmitters(List<Integer> x, int k)
```

### Sample input

Official sample.

```text
5 1
1 2 3 4 5
```

### Sample output

```text
2
```

### Sample explanation

For coordinates 1 through 5 and range 1, transmitters at 2 and 5 cover every house. One transmitter cannot cover both extremes.

## 5. Interview explanation

I start at the leftmost house that still needs coverage. Any valid plan has to cover that house, so I look at every legal transmitter position within its reach and choose the rightmost one. That choice still covers the same leftmost house and extends at least as far right as any other choice. Houses farther left are already covered, so I can make the exchange without losing anything. I skip through the chosen transmitter’s right boundary and repeat. Sorting supports this scan for general coordinates. Here the coordinates stop at 100,000, so I mark occupied positions and scan the bounded range directly, automatically coalescing houses at the same location. The scan is linear in the coordinate range plus the number of houses. I use an inclusive cutoff when looking for both eligible sites and covered houses.

## 6. Algorithmic intuition and pattern recognition

The leftmost uncovered demand sets a hard limit on where the next center can go. Maximizing the center within that limit maximizes future coverage.

## 7. Approach 1 — Brute-force solution

### Intuition

Try every subset of house coordinates as transmitter locations and check coverage.

### Algorithm

1. Deduplicate coordinates.
2. Enumerate candidate sets in increasing size order.
3. Check every house against the proposed transmitters.

### Pseudocode

```text
for size from 1 to number of unique houses:
    for each size-element group of houses:
        if group covers all houses: return size
```

### Complexity

Time O(nU·2ᵁ). Auxiliary space O(U).

### Limitations

The U distinct positions make exhaustive subset enumeration impractical at the published bound.

## 8. Approach 2 — Improved solution

Sort the house positions and use the same greedy selection with advancing indices.

Time O(n log n). Auxiliary space O(n) for a copy. This works on unbounded sparse coordinates. Direct occupancy avoids sorting on the stated coordinate range.

## 9. Approach 3 — Optimal solution

### 9.1 Core insight

Of the house positions that can cover the leftmost uncovered house, the rightmost can replace any such transmitter in an optimal solution.

### 9.2 Algorithm

1. Mark every occupied coordinate through R, the largest house coordinate.
2. Scan to the first uncovered house and search through its coordinate plus k for the rightmost occupied site.
3. Place there and skip through that site's right coverage boundary.
4. Repeat until the scan passes R.

### 9.3 Data structure selection

A Boolean array represents set membership and discards duplicate-coordinate work. The scan index advances monotonically through positions.

### 9.4 Pseudocode

```text
while occupied coordinates remain ahead:
    left = first uncovered house
    site = rightmost house with left <= site <= left+k
    count++
    resume at first coordinate greater than site+k
```

### 9.5 Algorithm visualization

Section 12 traces the two search limits and the skip past each chosen transmitter.

## 10. Optimal Java code solution

Replace the supplied `Result` class with the class below. Put its imports with the starter imports and retain the supplied driver.

```java
import java.util.*;

class Result {
    public static int hackerlandRadioTransmitters(List<Integer> x, int k) {
        int rightmostHouse = 0;
        for (int position : x) {
            rightmostHouse = Math.max(rightmostHouse, position);
        }
        boolean[] house = new boolean[rightmostHouse + 1];
        for (int position : x) {
            house[position] = true;
        }

        int transmitters = 0;
        int position = 1;
        while (position <= rightmostHouse) {
            if (!house[position]) {
                position++;
                continue;
            }

            int transmitter = position;
            int limit = Math.min(position + k, rightmostHouse);
            while (position <= limit) {
                if (house[position]) {
                    transmitter = position;
                }
                position++;
            }
            transmitters++;
            position = Math.max(position, transmitter + k + 1);
        }
        return transmitters;
    }
}
```

## 11. Code walkthrough

- The first pass finds the exact range to allocate and the second marks it.
- The inner loop saves the last encountered house from left to left+k inclusive.
- Jumping to transmitter+k+1 skips already-covered houses without revisiting positions.

## 12. Detailed dry run

### Input

```text
7 2
12 1 3 3 6 8 10
```

### Initial state

Occupied coordinates are 1, 3, 6, 8, 10 and 12. The scan begins at 1.

### Step-by-step execution

| Step | Current element/state | Operation | Updated state | Result |
|---:|---|---|---|---|
| 1 | First uncovered 1 | Pick rightmost occupied at or below 3 | Pick 3, resume at 6 | 1 |
| 2 | First uncovered 6 | Search through 8 | Pick 8, resume at 11 | 2 |
| 3 | First uncovered 12 | Search through 12 within range | Pick 12, resume at 15 | 3 |

### Final output

```text
3
```

## 13. Proof of correctness

Let x be the leftmost uncovered house. Any completion uses some transmitter t covering x. Our chosen g is the rightmost eligible occupied position, so g≥t and g−k≤x. Every uncovered house covered by t lies at or right of x and at or left of t+k≤g+k. Replacing t with g therefore preserves all remaining coverage. Repeating this exchange for each induced suffix proves that the repeated choice attains the optimum.

## 14. Time and space complexity analysis

### Time complexity

n counts listed houses, U counts unique positions and R is the largest coordinate. Marking costs O(n) and the monotone scan costs O(R). A sparse sort-based variant avoids the dependence on R.

### Space complexity

Occupancy uses O(R) auxiliary memory, and the result is scalar.

### Approach comparison

| Approach | Time | Auxiliary space | Trade-off |
|---|---|---|---|
| Baseline | O(nU·2ᵁ) | O(U) | Exact coverage check for tiny cities |
| Sort and scan | O(n log n) | O(n) for a copy | Avoids allocating by coordinate magnitude |
| Recommended | O(n + R) | O(R) | Linear in the bounded coordinate range |

## 15. Edge cases and boundary conditions

- Duplicate houses share the same coverage requirement.
- An exact distance of k counts as covered.
- Large gaps force a fresh transmitter on the far side.

## 16. Test cases and expected results

The fixtures below ran locally on all three Java runtimes. Input and output cells preserve line order.

| Test case | Input | Expected output | Purpose | Verification |
|---|---|---|---|---|
| TC01 | 5 1<br>1 2 3 4 5 | 2 | Official sample | TESTED |
| TC02 | 8 2<br>7 2 4 6 5 9 12 11 | 3 | Official sample | TESTED |
| TC03 | 1 100000<br>100000 | 1 | Single house | TESTED |
| TC04 | 4 1<br>2 2 2 2 | 1 | Several houses at the same address | TESTED |
| TC05 | 3 1<br>1 4 8 | 3 | Large gaps | TESTED |
| TC06 | 7 2<br>12 1 3 3 6 8 10 | 3 | Detailed dry run | TESTED |
| TC07 | Dense city over the full coordinate range (generated) | 33334 | Dense city over the full coordinate range | TESTED |

## 17. Common mistakes and interview pitfalls

- Putting the transmitter at x+k without checking occupancy can choose an illegal location.
- Placing at the leftmost uncovered house can waste coverage to its left.
- Stopping before the rightmost covered coordinate introduces an off-by-one transmitter.

## 18. Interview follow-up questions and answers

- **What if coordinates went up to a billion?** Sort them and run the same greedy scan.
- **What if transmitters could be installed anywhere?** With continuous locations, place each one at the leftmost uncovered coordinate plus k.
- **Can you return chosen positions?** Append each selected site when incrementing the count.

## 19. Key takeaways and revision notes

Cover the earliest remaining demand with the legal center that reaches farthest right.

- Time O(n + R).
- Auxiliary space O(R).

## 20. References and validation status

- Official specification and Java starter. [HackerRank — Hackerland Radio Transmitters](https://www.hackerrank.com/challenges/hackerland-radio-transmitters/problem)
- **VERIFIED**. The public statement and Java submission contract agree for the implemented behavior.
- **COMPILED**. JDK 17 compiled the code in Java 8 and Java 17 release modes.
- **TESTED**. 2 official sample fixture(s), 3 additional fixture(s), the dry run and 1 stress or numeric-width fixture(s) passed on each of Java 8, 17 and 21.
- **DIFFERENTIAL_TESTED**. 100 generated comparisons passed on each JVM with seed 1729. The reference used enumeration of transmitter subsets and explicit distance checks.
- HackerRank acceptance **UNVERIFIED**. No platform submission was made.
