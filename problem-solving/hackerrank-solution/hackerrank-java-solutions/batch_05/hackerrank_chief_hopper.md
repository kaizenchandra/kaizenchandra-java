# Problem 106: Chief Hopper

## 1. Problem overview

| Attribute | Details |
|---|---|
| Problem number | 106 |
| Platform | HackerRank |
| Problem title | Chief Hopper |
| Difficulty | Hard |
| Category | Greedy |
| Primary pattern | Backward minimum-energy recurrence |
| Secondary patterns | Monotone feasibility, integer ceiling |
| Data structures | Reverse ListIterator, running requirement |
| Programming language | Java |
| Java compatibility | Java 17 target, tested on Java 8, 17 and 21 |
| Optimal time complexity | O(n) |
| Auxiliary space complexity | O(1) |
| Problem URL | [Official challenge](https://www.hackerrank.com/challenges/chief-hopper/problem) |
| Verification status | Verified |

## 2. Problem statement

Starting with integer energy, cross buildings in order. Crossing height h changes energy E to 2E−h. The value must remain nonnegative after each crossing. Find the smallest feasible starting energy.

## 3. Constraints

There are 1–100,000 heights, each 1–100,000. Every suffix can be started with energy at most the maximum height. This keeps backward recurrence arithmetic within int even when forward simulation would grow exponentially.

## 4. Input and output format

### Input format

Read n, then n heights in crossing order.

### Output format

Return the minimum starting energy as int.

### Function signature

```java
public static int chiefHopper(List<Integer> arr)
```

### Sample input

Official sample.

```text
5
3 4 3 2 4
```

### Sample output

```text
4
```

### Sample explanation

With initial 4 the energies become 5, 6, 9, 16 and 28. With 3 they become 3, 2, 1, 0 and −4, so 4 is minimal.

## 5. Interview explanation

I work backward because the question is asking for a threshold. After all buildings, the least required energy is zero. If I need R after a building of height h, I need 2E minus h to reach R. Solving for the smallest integer E gives the ceiling of half of h plus R. That lets me replace each suffix with a single number, which stays bounded by the largest height. A forward binary search would also work, but it would simulate the route repeatedly and need a cap on energy growth. The backward pass gives the exact minimum directly, in one pass and constant extra space. An odd numerator is important because rounding down would admit an energy that fails the very suffix whose requirement I am propagating.

## 6. Algorithmic intuition and pattern recognition

The transition increases with its input and has a one-line algebraic inverse inequality. The set of feasible incoming energies is therefore an interval described by its smallest integer.

## 7. Approach 1 — Brute-force solution

### Intuition

Try each energy from zero through the maximum height, simulating the route.

### Algorithm

1. Find the maximum height as a known feasible upper bound.
2. Simulate every candidate upward from zero.
3. Return the first with no negative transition.

### Pseudocode

```text
for start = 0..maximumHeight:
    simulate E = 2E - h for each h
    if no negative energy: return start
```

### Complexity

Time O(nH). Auxiliary space O(1).

### Limitations

For maximum height H, there may be nearly H scans. A simulator can stop as soon as E reaches H because it then remains at least H.

## 8. Approach 2 — Improved solution

Binary-search the first feasible starting value in [0,H], using the same capped forward check.

Time O(n log(H+1)). Auxiliary space O(1). Feasibility is monotone, but this still revisits the same heights repeatedly.

## 9. Approach 3 — Optimal solution

### 9.1 Core insight

If a suffix needs R, the preceding building of height h changes the minimum requirement to ceil((R+h)/2).

### 9.2 Algorithm

1. Set required to zero after the final building.
2. Traverse the heights in reverse.
3. For each height update required with integer ceiling division by two.
4. Return the requirement before the first building.

### 9.3 Data structure selection

The reverse iterator supports sequential access. One int fully describes feasibility for the next suffix.

### 9.4 Pseudocode

```text
required = 0
for h in reverse heights:
    required = (required + h + 1) div 2
return required
```

### 9.5 Algorithm visualization

Section 12 traces ceilings applied to the minimum energy requirement at each reversed position.

## 10. Optimal Java code solution

Replace the supplied `Result` class with the class below. Put its imports with the starter imports and retain the supplied driver.

```java
import java.util.*;

class Result {
    public static int chiefHopper(List<Integer> arr) {
        int required = 0;
        ListIterator<Integer> buildings = arr.listIterator(arr.size());
        while (buildings.hasPrevious()) {
            required = (required + buildings.previous() + 1) / 2;
        }
        return required;
    }
}
```

## 11. Code walkthrough

- The iterator starts after the last height.
- Adding one before dividing by two implements ceiling for the nonnegative numerator.
- There is no forward energy growth in the implementation.

## 12. Detailed dry run

### Input

```text
4
2 9 1 8
```

### Initial state

The requirement after the last building is zero.

### Step-by-step execution

| Step | Current element/state | Operation | Updated state | Result |
|---:|---|---|---|---|
| 1 | Height 8 | ceil((0+8)/2) | Require 4 before building 4 | 4 |
| 2 | Height 1 | ceil((4+1)/2) | Require 3 before building 3 | 3 |
| 3 | Height 9 | ceil((3+9)/2) | Require 6 before building 2 | 6 |
| 4 | Height 2 | ceil((6+2)/2) | Require 4 before building 1 | 4 |

### Final output

```text
4
```

## 13. Proof of correctness

The empty suffix accepts exactly the nonnegative energies. Suppose the next suffix accepts exactly energies at least R. Crossing a building of height h is feasible precisely when 2E−h is at least R, which holds exactly for integers E at least ceil((R+h)/2). This also ensures the crossing leaves nonnegative energy. Induction backward gives the exact threshold for the full route.

## 14. Time and space complexity analysis

### Time complexity

The algorithm visits n heights once, O(n).

### Space complexity

The reverse iterator and requirement are O(1) auxiliary space apart from the input list.

### Approach comparison

| Approach | Time | Auxiliary space | Trade-off |
|---|---|---|---|
| Baseline | O(nH) | O(1) | Straightforward feasibility oracle |
| Binary search | O(n log(H+1)) | O(1) | Works with a monotone forward simulation |
| Recommended | O(n) | O(1) | Computes the feasibility threshold directly |

## 15. Edge cases and boundary conditions

- A single height of one requires one energy because of rounding.
- All heights equal to H eventually require H when the route is long enough.
- A late high building may require energy accumulated over several earlier buildings.

## 16. Test cases and expected results

The fixtures below ran locally on all three Java runtimes. Input and output cells preserve line order.

| Test case | Input | Expected output | Purpose | Verification |
|---|---|---|---|---|
| TC01 | 5<br>3 4 3 2 4 | 4 | Official sample | TESTED |
| TC02 | 3<br>4 4 4 | 4 | Official sample | TESTED |
| TC03 | 3<br>1 6 4 | 3 | Official sample | TESTED |
| TC04 | 1<br>7 | 4 | One odd height | TESTED |
| TC05 | 1<br>1 | 1 | Minimum height | TESTED |
| TC06 | 2<br>1 100000 | 25001 | Large height late in the route | TESTED |
| TC07 | 4<br>2 9 1 8 | 4 | Detailed dry run | TESTED |
| TC08 | Maximum heights and count (generated) | 100000 | Maximum heights and count | TESTED |

## 17. Common mistakes and interview pitfalls

- Floor division can yield a value one below the minimum.
- Processing heights forward applies the inverse transition in the wrong order.
- Multiplying energy repeatedly in int can overflow in a forward reference.

## 18. Interview follow-up questions and answers

- **What if the transition were cE−h for integer c>1?** Use ceil((R+h)/c) with suitably wide arithmetic.
- **Why is the maximum building height a valid upper bound?** If E is at least H, then 2E−h is at least E for every h≤H.
- **Can the route be processed in reverse streaming order?** Yes, the previous requirement is the only state.

## 19. Key takeaways and revision notes

Invert a monotone transition backward when a suffix can be summarized by its minimum feasible state.

- Time O(n).
- Auxiliary space O(1).

## 20. References and validation status

- Official specification and Java starter. [HackerRank — Chief Hopper](https://www.hackerrank.com/challenges/chief-hopper/problem)
- **VERIFIED**. The public statement and Java submission contract agree for the implemented behavior.
- **COMPILED**. JDK 17 compiled the code in Java 8 and Java 17 release modes.
- **TESTED**. 3 official sample fixture(s), 3 additional fixture(s), the dry run and 1 stress or numeric-width fixture(s) passed on each of Java 8, 17 and 21.
- **DIFFERENTIAL_TESTED**. 100 generated comparisons passed on each JVM with seed 1729. The reference used iterating initial energies and simulating the original transition.
- HackerRank acceptance **UNVERIFIED**. No platform submission was made.
