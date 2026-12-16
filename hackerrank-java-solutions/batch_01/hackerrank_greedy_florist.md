# Problem 23: Greedy Florist

## 1. Problem overview

| Attribute | Details |
|---|---|
| Problem number | 23 |
| Platform | HackerRank |
| Problem title | Greedy Florist |
| Difficulty | Medium |
| Category | Greedy |
| Primary pattern | Rearrangement by price and multiplier |
| Secondary patterns | Sorting and exchange argument |
| Data structures | Primitive price copy |
| Programming language | Java |
| Java compatibility | Java 17 target. Execution checked on Java 8, 17 and 21. |
| Optimal time complexity | O(n log n) |
| Auxiliary space complexity | O(n) |
| Problem URL | [Official HackerRank challenge](https://www.hackerrank.com/challenges/greedy-florist/problem) |
| Verification status | Verified |

## 2. Problem statement

Buy all the flowers using k friends. A friend’s first purchase costs base price, their second costs twice base price, and so on. Return the minimum total group cost.

## 3. Constraints

- 1 ≤ n,k ≤ 100.
- 1 ≤ c[i] ≤ 1,000,000.
- The challenge guarantees answer < 2³¹.

Compare assignments by multiplier order. A long running total keeps arithmetic explicit, and the verified final bound allows the int return.

## 4. Input and output format

### Input format

Read n and k on the first line and n original prices on the second.

### Output format

Return the minimum total as int.

### Function signature


```java
static int getMinimumCost(int k, int[] c)
```

The first official example is shown below.

### Sample input


```text
3 3
2 5 6
```

### Sample output


```text
13
```

### Sample explanation

There are three friends and three flowers, so each friend buys once, for 2 + 5 + 6 = 13.

## 5. Interview explanation

I think of buyers as purchase slots. There are k first-purchase slots with multiplier one, k second-purchase slots with multiplier two, and so on. Since prices are positive, the group can always use the n cheapest slots by cycling through the friends. For a fixed set of slots, pairing a higher price with a lower multiplier is never worse: exchanging a costly flower and a cheap flower assigned in the opposite order saves the price difference times the multiplier difference. Therefore I sort prices and walk from the most expensive, using multiplier 1 plus the purchase index divided by k. Sorting dominates at O(n log n). If there are more friends than flowers, all purchases use the first tier. If there is one friend, the multiplier rises after every purchase.

## 6. Algorithmic intuition and pattern recognition

When a cost is a product of a chosen assignment and an increasing multiplier, first minimize the multiplier sequence, then apply a pairwise exchange argument.

## 7. Approach 1 — Brute-force solution

### Intuition

Enumerate purchase orders and buyer assignments.

### Algorithm

1. Choose an unpurchased flower and a buyer at each step.
2. Update that buyer’s purchase count and accumulated cost.
3. Keep the best complete assignment.

### Pseudocode


```text
search each remaining flower and each buyer:
    pay price * (prior purchases + 1)
    recurse until all flowers are bought
```

### Complexity

- Time O(n! × kⁿ).
- Auxiliary space O(n + k).

### Limitations

Far too many assignments.

## 8. Approach 2 — Improved solution

A max-heap of prices and a min-heap of buyer purchase counts can realize the same greedy order, but sorting and the slot formula avoid buyer bookkeeping.

## 9. Approach 3 — Optimal solution

### 9.1 Core insight

The n cheapest purchase slots have multipliers indexed by 1 + floor(i/k), and the largest prices should fill the smallest multipliers.

### 9.2 Algorithm

1. Clone and sort prices in ascending order.
2. Traverse the sorted prices backwards, using a zero-based purchase counter.
3. Multiply each price by 1 + purchase/k and accumulate.
4. Convert the final bounded total to int.

### 9.3 Data structure selection

The primitive sorted copy preserves the input. The multiplier formula replaces a queue or heap of buyers.

### 9.4 Pseudocode


```text
sort a copy of prices
for i from 0 through n-1:
    multiplier = 1 + i / k
    total += descendingPrice[i] * multiplier
return total
```

### 9.5 Algorithm visualization

The state transitions are shown in the dry-run table in section 12.

## 10. Optimal Java code solution

`getMinimumCost` and its helpers belong inside the supplied `Solution` class. Put any imports above the class. 


```java
import java.util.Arrays;

static int getMinimumCost(int k, int[] c) {
    int[] prices = c.clone();
    Arrays.sort(prices);
    long total = 0;
    for (int purchase = 0; purchase < prices.length; purchase++) {
        long multiplier = 1L + purchase / k;
        total += multiplier * prices[prices.length - 1 - purchase];
    }
    return Math.toIntExact(total);
}
```

## 11. Code walkthrough

Price lookup indexes from the end of the ascending array. The long literal in the multiplier ensures widening before multiplication. The conversion checks the official range.

## 12. Detailed dry run

### Input


```text
5 3
1 3 5 7 9
```

### Initial state

The sorted copy is [1,3,5,7,9] and total is zero.

### Step-by-step execution

| Purchase | Original price | Multiplier | Added | Total |
|---|---|---|---|---|
| 0 | 9 | 1 | 9 | 9 |
| 1 | 7 | 1 | 7 | 16 |
| 2 | 5 | 1 | 5 | 21 |
| 3 | 3 | 2 | 6 | 27 |
| 4 | 1 | 2 | 2 | 29 |

### Final output


```text
29
```

## 13. Proof of correctness

Among any n purchase slots, the i-th smallest multiplier is at least 1 + floor(i/k) for zero-based i: each multiplier can occur at most k times. Using those smallest slots is feasible by round-robin purchasing, and smaller multipliers never increase cost. For a fixed feasible sequence, any assignment with price x ≥ y on multiplier u ≥ v can swap them and save (x−y)(u−v) ≥ 0. Repeating exchanges yields descending prices on ascending multipliers without increasing any optimum and proves the construction is optimal.

## 14. Time and space complexity analysis

Let n be the number of flowers.

### Time complexity

Cloning and computing total cost take Θ(n). Sorting dominates at O(n log n) for the primitive sorting routine.

### Space complexity

The copied array stores n ints and absorbs the mutating sort. Sort temporaries remain within O(n) for the Java runtime used.

### Approach comparison

| Approach | Time complexity | Auxiliary space | Advantages | Limitations |
|---|---|---|---|---|
| Baseline | O(n! × kⁿ) | O(n + k) | Explores all valid assignments | Far too many assignments. |
| Recommended | O(n log n) | O(n) | Uses no per-buyer state | Sorts a copy first |

## 15. Edge cases and boundary conditions

- When k ≥ n, every purchase uses multiplier one.
- One friend takes all multipliers 1 through n.
- Equal prices allow multiple optimal assignments.
- Large valid costs may approach the signed-int limit.

## 16. Test cases and expected results

A slash in the input or output column separates lines. Every listed case was executed locally through the HackerRank Java 8 starter driver. Additional examples were independently derived before execution.

| Test case | Input | Expected output | Purpose | Verification |
|---|---|---|---|---|
| TC01 | `3 3 / 2 5 6` | `13` | Official sample 1 | TESTED |
| TC02 | `3 2 / 2 5 6` | `15` | Official sample 2 | TESTED |
| TC03 | `5 3 / 1 3 5 7 9` | `29` | Official sample 3 | TESTED |
| TC04 | `1 1 / 5` | `5` | Singleton | TESTED |
| TC05 | `3 1 / 1 10 2` | `17` | One friend | TESTED |
| TC06 | `2 4 / 7 9` | `16` | Extra friends | TESTED |

## 17. Common mistakes and interview pitfalls

- Buying cheap flowers first places expensive flowers in costly slots.
- Using one-based purchase numbers in the formula raises a multiplier too early.
- Do not assume every friend must buy a flower.

## 18. Interview follow-up questions and answers

- What if you need the schedule? Assign sorted purchase i to friend i modulo k.
- Can equal prices accelerate sorting? Use a histogram if the effective price range is small.
- What if buyers have different multiplier schedules? Generate the n smallest feasible slot multipliers with a heap when each schedule is nondecreasing.

## 19. Key takeaways and revision notes

Spend cheap multipliers on expensive flowers. Time O(n log n), auxiliary space O(n).

## 20. References and validation status

- Specification **VERIFIED**. The canonical challenge page supplies the statement, constraints, samples, and Java 8 starter. [HackerRank challenge](https://www.hackerrank.com/challenges/greedy-florist/problem).
- Java **COMPILED**. JDK 17 built the assembled starter with both `--release 8` and `--release 17`. The Java 8 build ran on JDK 8. The Java 17 build ran on JDK 17 and JDK 21.
- Official samples **TESTED**. 3 official sample input/output sets passed.
- Additional cases **TESTED**. 3 table cases and the dry run passed. 1 stress cases passed.
- Differential testing **DIFFERENTIAL_TESTED**. 100 generated stdin cases matched an independent reference using seed 1729. Reference method — Memoized exhaustive assignments of costs to normalized buyer counters.
- HackerRank submission **UNVERIFIED**. No submission was made.
- Java reference. [Java 17 primitive array sorting](https://docs.oracle.com/en/java/javase/17/docs/api/java.base/java/util/Arrays.html#sort(int%5B%5D)).
