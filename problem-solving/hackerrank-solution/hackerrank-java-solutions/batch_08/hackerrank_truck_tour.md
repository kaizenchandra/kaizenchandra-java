# Problem 187: Truck Tour

## 1. Problem overview

| Attribute | Details |
|---|---|
| Problem number | 187 |
| Platform | HackerRank |
| Problem title | Truck Tour |
| Difficulty | Hard |
| Category | Greedy |
| Primary pattern | Earliest minimum cumulative surplus |
| Secondary patterns | Circular feasibility, segment elimination |
| Data structures | Two long sums and candidate index |
| Programming language | Java |
| Java compatibility | Java 17 target, tested on Java 8, 17 and 21 |
| Optimal time complexity | O(n) |
| Auxiliary space complexity | O(1) |
| Problem URL | [Official challenge](https://www.hackerrank.com/challenges/truck-tour/problem) |
| Verification status | Verified |

## 2. Problem statement

Start at a petrol pump with an empty unlimited-capacity tank. Pick up that pump's petrol before paying the distance to the next one. Return the smallest zero-based starting pump that permits a full lap.

## 3. Constraints

There are 1–100,000 pumps. Petrol and distance are each 1–10⁹. Surplus totals can exceed int. The statement asks for a feasible start without specifying an impossible-case output; the implementation returns −1 when total petrol is insufficient.

## 4. Input and output format

### Input format

Read n, then one petrol amount and outgoing distance per pump.

### Output format

Return the smallest feasible starting index.

### Function signature

```java
public static int truckTour(List<List<Integer>> petrolpumps)
```

### Sample input

Official sample.

```text
3
1 5
10 3
3 4
```

### Sample output

```text
1
```

### Sample explanation

Pump 0 would immediately be short of fuel. Starting at pump 1 accumulates seven extra units on its first leg and finishes the lap, so the answer is 1.

## 5. Interview explanation

I replace each pump by the petrol it gives minus the fuel needed for its outgoing leg. The tank is the sum of the surpluses since the current candidate. If that sum goes negative at pump i, none of the starts between the candidate and i can reach the next pump. They would omit a prefix whose sum was nonnegative, so they would be no better off. I discard all of them at once and continue from i plus one. This is equivalent to selecting the earliest lowest boundary of the global prefix sums. With nonnegative total surplus that boundary works even after wrapping around, and using a strict negative reset preserves the earliest feasible index when minima tie. The sums use long.

## 6. Algorithmic intuition and pattern recognition

A failed segment rules out every start inside it. Prefix sums explain both this elimination and the wraparound feasibility.

## 7. Approach 1 — Brute-force solution

### Intuition

Simulate a full circular tour from every possible start.

### Algorithm

1. Try pumps in increasing index order.
2. Drive the circular route until fuel goes negative or all pumps are visited.
3. Return the first successful start.

### Pseudocode

```text
for start in 0..n-1:
    if every prefix of the circular surplus sequence is nonnegative: return start
```

### Complexity

Time O(n²). Auxiliary space O(1).

### Limitations

Nearby starts repeat most of the same route checks.

## 8. Approach 2 — Improved solution

Store prefix sums through one lap and choose the earliest minimum, after checking the total.

Time O(n). Auxiliary space O(n). The prefix array is useful for inspecting the route; resetting a single running segment sum tracks the same minimum without storing the history.

## 9. Approach 3 — Optimal solution

### 9.1 Core insight

When the segment tank goes below zero, its next boundary is a new strict global prefix minimum.

### 9.2 Algorithm

1. Start total and current tank at zero, candidate at index zero.
2. Add each pump's net surplus to both sums.
3. When the tank is negative, move the candidate to the following index and reset tank.
4. Return the candidate if global total is nonnegative.

### 9.3 Data structure selection

Separate long sums track the candidate’s segment and full-circle balance.

### 9.4 Pseudocode

```text
candidate=0; tank=total=0
for each index i:
    add petrol[i]-distance[i] to tank and total
    if tank<0: candidate=i+1; tank=0
return candidate if total>=0 else -1
```

### 9.5 Algorithm visualization

Section 12 traces a failed segment followed by a successful suffix and wrap.

## 10. Optimal Java code solution

Replace the supplied `Result` class with the class below. Put its imports with the starter imports and retain the supplied driver.

```java
import java.util.*;

class Result {
    public static int truckTour(List<List<Integer>> petrolpumps) {
        long total = 0;
        long tank = 0;
        int candidate = 0;
        int index = 0;
        for (List<Integer> pump : petrolpumps) {
            long surplus = (long) pump.get(0) - pump.get(1);
            total += surplus;
            tank += surplus;
            if (tank < 0) {
                candidate = index + 1;
                tank = 0;
            }
            index++;
        }
        return total < 0 ? -1 : candidate;
    }
}
```

## 11. Code walkthrough

- Zero tank remains feasible and does not trigger a reset.
- Each reset rules out the entire segment just processed.
- The global sum is independent of starting point and detects impossible inputs.

## 12. Detailed dry run

### Input

```text
4
4 2
1 4
2 2
6 3
```

### Initial state

Surpluses are +2, −3, 0 and +3. Candidate is 0.

### Step-by-step execution

| Step | Current element/state | Operation | Updated state | Result |
|---:|---|---|---|---|
| 1 | Pump 0 | Add +2 | Tank 2, total 2 | Candidate 0 |
| 2 | Pump 1 | Add −3; tank falls below zero | Reset tank, total −1 | Candidate 2 |
| 3 | Pumps 2 and 3 | Add 0 and +3 | Tank 3, total 2 | Candidate 2 |
| 4 | Wrap verification | From 2 the cumulative tanks are 0,3,5,2 | Every leg affordable | 2 |

### Final output

```text
2
```

## 13. Proof of correctness

Let P[i] be the sum before pump i, with P[0]=0. The tank equals P[i+1]−P[candidate] after adding pump i. When it becomes negative, a new strict prefix minimum appears, so the candidate is the earliest global minimum after the scan. At nonnegative total, this minimum occurs before the final boundary or ties an earlier one. From it, all remaining suffix balances are nonnegative. For a wrap to boundary j, the fuel balance is total+P[j]−P[candidate], also nonnegative. Any earlier start has a strictly greater prefix and goes negative by the time it reaches the chosen boundary. Thus the returned index is feasible and smallest.

## 14. Time and space complexity analysis

### Time complexity

For n pumps, one sequential pass gives O(n) time.

### Space complexity

The sums, current index and candidate use O(1) auxiliary space.

### Approach comparison

| Approach | Time | Auxiliary space | Trade-off |
|---|---|---|---|
| Baseline | O(n²) | O(1) | Independent full-lap simulation |
| Prefix array minimum | O(n) | O(n) | Makes all boundaries available |
| Recommended | O(n) | O(1) | Single-pass elimination of every failed start |

## 15. Edge cases and boundary conditions

- A feasible single pump gives index zero.
- Zero surplus is legal at every leg.
- The total of many large surpluses needs long.

## 16. Test cases and expected results

The fixtures below ran locally on all three Java runtimes. Input and output cells preserve line order.

| Test case | Input | Expected output | Purpose | Verification |
|---|---|---|---|---|
| TC01 | 3<br>1 5<br>10 3<br>3 4 | 1 | Official sample | TESTED |
| TC02 | 1<br>5 5 | 0 | One exactly sufficient pump | TESTED |
| TC03 | 3<br>2 1<br>1 2<br>3 3 | 0 | Equal minima retain the first start | TESTED |
| TC04 | 3<br>1 2<br>1 2<br>4 2 | 2 | Only final pump works | TESTED |
| TC05 | 4<br>4 2<br>1 4<br>2 2<br>6 3 | 2 | Detailed dry run | TESTED |
| TC06 | Full tour has wide cumulative surplus (generated) | 0 | Full tour has wide cumulative surplus | TESTED |

## 17. Common mistakes and interview pitfalls

- Resetting when fuel equals zero discards legal starts and breaks smallest-index ties.
- Checking only total petrol proves some tour can exist, not which start works.
- Storing the sums in int can make a positive tank appear negative.

## 18. Interview follow-up questions and answers

- **What if the tank had limited capacity?** The addition is no longer an unconstrained prefix sum, so this proof does not carry over.
- **How can you return every feasible start?** Use a doubled surplus array with a sliding minimum over its prefix sums.
- **Why does skipping a whole failed segment work?** Any later start in the segment omits nonnegative fuel from earlier legs.

## 19. Key takeaways and revision notes

Track the earliest running-prefix minimum with strict negative resets, then verify total fuel covers the whole circle.

- Time O(n).
- Auxiliary space O(1).

## 20. References and validation status

- Official specification and Java starter. [HackerRank — Truck Tour](https://www.hackerrank.com/challenges/truck-tour/problem)
- **VERIFIED**. The public statement and Java submission contract agree for the implemented behavior.
- **COMPILED**. JDK 17 compiled the code in Java 8 and Java 17 release modes.
- **TESTED**. 1 official sample or worked-example fixture(s), 3 additional fixture(s), the dry run and 1 stress or numeric-width fixture(s) passed on each of Java 8, 17 and 21.
- **DIFFERENTIAL_TESTED**. 100 generated comparisons passed on each JVM with seed 1729. The reference used trying every starting pump and simulating each full circular tour.
- HackerRank acceptance **UNVERIFIED**. No platform submission was made.
