# Problem 52: Making Candies

## 1. Problem overview

| Attribute | Details |
|---|---|
| Problem number | 52 |
| Platform | HackerRank |
| Problem title | Making Candies |
| Difficulty | Hard |
| Category | Greedy |
| Primary pattern | Event-driven investment and production |
| Secondary patterns | Balanced products and upper-bound pruning |
| Data structures | Scalar long state |
| Programming language | Java |
| Java compatibility | Java 17 target. Executed locally on Java 8, 17, and 21. |
| Optimal time complexity | O(√n) upper bound |
| Auxiliary space complexity | O(1) |
| Problem URL | [Official HackerRank challenge](https://www.hackerrank.com/challenges/making-candies/problem) |
| Verification status | Verified |

## 2. Problem statement

A pass earns machines times workers in candies. After a pass candies can buy either resource at the same price. Find the minimum passes to finish with at least n unspent candies.

## 3. Constraints

- 1 ≤ m,w,p,n ≤ 10¹².
- Purchases occur between passes.

The raw product may exceed long. Rates at or above the target are equivalent for the stopping test, so cap before multiplication.

## 4. Input and output format

### Input format

Read initial m, initial w, unit price p, and target n on one line.

### Output format

Return the minimum number of passes as long.

### Function signature

```java
public static long minimumPasses(long m, long w, long p, long n)
```

### Sample input

The first official sample is shown below.

```text
3 1 2 12
```

### Sample output

```text
3
```

### Sample explanation

One pass earns three candies. Buying one worker leaves one candy. Two further passes at rate six reach thirteen, and two passes cannot reach twelve.

## 5. Interview explanation

I keep a candidate answer for stopping all investment and saving at the current rate. When I am still considering investing and cannot afford a unit, I jump to the first affordable pass rather than simulating empty decisions. When I buy, I balance the two resources because for a fixed total their product is maximized when they are close. I explore buying every affordable unit, but at each purchase point I also compare with stopping immediately. For a proposed finish time, partial investment with no more future purchases cannot outperform both extremes. If some purchases are still planned later, moving an affordable prefix of them earlier preserves or improves production. That gives a single investment path with a stopping candidate at every state. This matters when a cheap purchase is available near the finish, because spending the balance can actually make the answer worse.

## 6. Algorithmic intuition and pattern recognition

Waiting matters only when it unlocks a purchase or completes the target. The difference between the two resource counts determines where the first investments go.

## 7. Approach 1 — Brute-force solution

### Intuition

Enumerate buy/no-buy and every affordable allocation at each pass.

### Algorithm

1. Produce one pass.
2. Branch over purchase counts and their split by resource.
3. Return the earliest successful depth.

### Pseudocode

```text
for each state at this pass:
    produce
    enumerate all affordable purchase pairs
```

### Complexity

- Time Exponential in passes in general.
- Auxiliary space Exponential frontier in general.

### Limitations

The numeric bounds make pass-by-pass exploration impractical.

## 8. Approach 2 — Improved solution

Simulating only the balanced buy-all path while testing the stop alternative after each pass eliminates purchase branching. Jumping over passes with no possible purchase removes the remaining long idle spans.

## 9. Approach 3 — Optimal solution

### 9.1 Core insight

Use the first affordable time and compare buy-all with saving to the finish.

### 9.2 Algorithm

1. Compute the no-more-purchases bound.
2. Jump to an affordable pass only if it improves the current bound.
3. Spend all units, first closing the resource gap, then splitting the remainder.
4. Repeat until the bound cannot improve.

### 9.3 Data structure selection

The production rate, balances and counters are constant-size long values.

### 9.4 Pseudocode

```text
best = no-purchase finish
repeat:
    tighten best from present rate
    wait = passes until affordable
    if wait reaches best: return best
    jump and buy all units, balancing the resources
```

### 9.5 Algorithm visualization

```mermaid
flowchart TD
    A["Update the savings deadline"] --> B["Compute passes to afford a unit"]
    B --> C{"Can buy before the deadline?"}
    C -->|No| D["Return the best deadline"]
    C -->|Yes| E["Jump to the purchase pass"]
    E --> F["Buy affordable units and balance resources"]
    F --> A
```

## 10. Optimal Java code solution

Replace the supplied Result class and keep the driver. Put any imports above the class. 

```java
class Result {
    public static long minimumPasses(long m, long w, long p, long n) {
        long candy = 0;
        long passes = 0;
        long best = ceil(n, product(m, w, n));
        while (passes < best) {
            long rate = product(m, w, n);
            best = Math.min(best, passes + ceil(n - candy, rate));
            long wait = ceil(p - candy, rate);
            if (wait >= best - passes) {
                break;
            }
            candy += wait * rate;
            passes += wait;
            long units = candy / p;
            candy %= p;

            if (m > w) {
                long temp = m;
                m = w;
                w = temp;
            }
            long balance = Math.min(w - m, units);
            m += balance;
            units -= balance;
            m += units / 2;
            w += units - units / 2;
        }
        return best;
    }

    private static long product(long a, long b, long cap) {
        return a > cap / b ? cap : a * b;
    }

    private static long ceil(long value, long rate) {
        return value <= 0 ? 0 : 1 + (value - 1) / rate;
    }
}
```

## 11. Code walkthrough

The ceil helper avoids addition overflow and returns zero for a nonpositive amount. A capped rate preserves all comparisons against the target while avoiding overflowing m×w.

## 12. Detailed dry run

### Input

```text
1 2 1 60
```

### Initial state

Passes and candy start at zero. The no-buy bound is 30.

### Step-by-step execution

| Passes before jump | Rate | Savings bound | Purchase or decision |
|---|---|---|---|
| 0 | 2 | 30 | Wait 1, buy two, reach (2,3) |
| 1 | 6 | 11 | Wait 1, buy six, reach (5,6) |
| 2 | 30 | 4 | Wait 1, buy thirty, reach (20,21) |
| 3 | 60 capped | 4 | Stop since another purchase cannot improve 4 |

### Final output

```text
4
```

## 13. Proof of correctness

For fixed total resources, replacing a larger/smaller pair by a closer pair increases their product, and the balanced marginal production gains are nondecreasing as units are added. Fix a candidate finish time and consider the first affordable event. Any planned purchase can be advanced to an earlier affordable pass without lowering production or changing its cost. If the plan uses at least all currently affordable units, advance that many now and balance them. Given any later total number of units, balanced allocation maximizes the rate at each purchase prefix. If the plan uses fewer units in total, advance them all now. At a fixed finish time, net candy after buying y units is a convex discrete function of y: the production gains are nondecreasing and cost is linear. Its maximum on the affordable interval is at zero or all units. Thus for every optimal completion the buy-all branch or the recorded savings branch is sufficient. The deadline check discards only purchases at or after a known feasible finish.

## 14. Time and space complexity analysis

n is the target, and an event is a purchase opportunity after a jump.

### Time complexity

Each event costs O(1) and consumes at least one pass from the previous event. After t purchases, resource sum is at least t+2, so the rate is at least t+1 before capping. The savings branch bounds the number of further events by ceil(n/(t+1)). Splitting at t≈√n gives an O(√n) upper bound.

### Space complexity

Only counters and the two resource totals are retained.

### Approach comparison

| Approach | Time | Auxiliary space | Advantages | Limitations |
|---|---|---|---|---|
| Baseline | Exponential in passes in general | Exponential frontier in general | Direct correctness reference | The numeric bounds make pass-by-pass exploration impractical. |
| Pass-by-pass investment | O(n) passes | O(1) | Fewer branches | Can simulate very long waits |
| Recommended | O(√n) upper bound | O(1) | Use the first affordable time and compare buy-all with saving to the finish. | Uses the verified input contract |

## 15. Edge cases and boundary conditions

- A huge starting rate completes in one pass.
- If p exceeds n, saving can win before the first purchase.
- An imbalanced starting pair should receive additions on its smaller side first.

## 16. Test cases and expected results

Slashes in test inputs and outputs separate lines. Additional expected results were independently derived and then compared through the Java driver.

| Test | Input | Expected output | Purpose | Verification |
|---|---|---|---|---|
| TC01 | `3 1 2 12` | `3` | Official sample 1 | TESTED |
| TC02 | `1 1 100 4` | `4` | Savings wins | TESTED |
| TC03 | `1000000000000 1000000000000 1 1000000000000` | `1` | One-pass overflow-sensitive product | TESTED |
| TC04 | `1 2 1 60` | `4` | Initial imbalance | TESTED |
| TC05 | `1 1 10 10` | `10` | Purchase equals finish boundary | TESTED |

## 17. Common mistakes and interview pitfalls

- Guard before multiplying rather than checking after overflow.
- Track unspent candies, not lifetime production.
- Compare saving even when a purchase is affordable.

## 18. Interview follow-up questions and answers

- What if machine and worker prices differ? Balanced counts may stop maximizing production per cost, so the purchase argument changes.
- Why use ceiling division? A partial production pass is unavailable.
- Can the exact purchase plan be recovered? Record the choices up to the state giving the winning savings bound.

## 19. Key takeaways and revision notes

Leap to purchases, balance investments, and keep the best savings deadline. Time O(√n) upper bound, extra space O(1).

## 20. References and validation status

- Specification **VERIFIED**. The canonical challenge page supplies the problem statement, difficulty, constraints, examples, and Java starter. [Official HackerRank challenge](https://www.hackerrank.com/challenges/making-candies/problem).
- Compilation **COMPILED**. JDK 17 compiled Java 8 and Java 17 builds, which ran locally on Java 8, 17, and 21.
- Samples and additional cases **TESTED**. 1 official sample sets, 4 additional cases, the dry run, and 1 separate stress cases passed.
- Differential testing **DIFFERENTIAL_TESTED**. 100 generated comparisons passed with seed 1729. Reference method — Enumerate all affordable purchase splits per pass, retaining maximum candy for identical resource counts.
- HackerRank submission **UNVERIFIED**. No submission was made.
