# Problem 30: Mark and Toys

## 1. Problem overview

| Attribute | Details |
|---|---|
| Problem number | 30 |
| Platform | HackerRank |
| Problem title | Mark and Toys |
| Difficulty | Easy |
| Category | Greedy |
| Primary pattern | Cheapest-first purchasing |
| Secondary patterns | Sorting and prefix budget |
| Data structures | Primitive sorted price copy |
| Programming language | Java |
| Java compatibility | Java 17 target. Execution checked on Java 8, 17 and 21. |
| Optimal time complexity | O(n log n) |
| Auxiliary space complexity | O(n) |
| Problem URL | [Official HackerRank challenge](https://www.hackerrank.com/challenges/mark-and-toys/problem) |
| Verification status | Verified |

## 2. Problem statement

Choose as many toys as possible without exceeding the given budget. Each listed toy can be bought once, even if two toys have the same price.

## 3. Constraints

- 1 ≤ n ≤ 100,000.
- 1 ≤ k ≤ 1,000,000,000.
- 1 ≤ prices[i] ≤ 1,000,000,000.

Every toy contributes one unit to the objective. Avoid summing all prices in int because their unconstrained total can exceed it.

## 4. Input and output format

### Input format

Read n and k, followed by n prices.

### Output format

Return the maximum count as int.

### Function signature


```java
public static int maximumToys(List<Integer> prices, int k)
```

The first official example is shown below.

### Sample input


```text
7 50
1 12 5 111 200 1000 10
```

### Sample output


```text
4
```

### Sample explanation

The four cheapest prices are 1, 5, 10 and 12, for a total of 28. Adding the next cheapest price of 111 exceeds 50.

## 5. Interview explanation

Every toy is worth the same one unit of objective, so I want the cheapest possible subset of each size. Enumerating subsets would ignore that structure. After sorting, the first t prices are the cheapest size-t subset. If their sum is affordable I can buy that many, and if the next price is unaffordable then no size-(t+1) set can fit either. I subtract from the remaining budget only after the price passes the check. That keeps the arithmetic within the budget’s int range. I copy the input before sorting to preserve the supplied prices. Sorting dominates at O(n log n), with a linear purchase scan. If the next cheapest toy costs more than the remaining budget, buying a different next toy cannot help because all later prices are at least as high.

## 6. Algorithmic intuition and pattern recognition

If every choice has the same benefit and independent positive costs, minimize cost for each cardinality by selecting the cheapest items.

## 7. Approach 1 — Brute-force solution

### Intuition

Enumerate possible purchase subsets.

### Algorithm

1. Build all subsets of available toys.
2. Sum the prices of each subset.
3. Among affordable subsets retain the largest size.

### Pseudocode


```text
for each subset:
    if its total cost <= budget: best = max(best, size)
```

### Complexity

- Time O(n2ⁿ).
- Auxiliary space O(n).

### Limitations

Exponential enumeration.

## 8. Approach 2 — Improved solution

Build a min-heap and extract while the smallest remaining price fits. A linear-time heap construction gives O(n + t log(n + 1)) time for t purchases, and uses O(n) memory. It can save work when relatively few toys fit.

## 9. Approach 3 — Optimal solution

### 9.1 Core insight

For any target count t, buying the t cheapest toys gives the lowest achievable cost.

### 9.2 Algorithm

1. Copy and sort prices ascending.
2. Iterate prices and stop at the first that exceeds the remaining budget.
3. Subtract each affordable price and increment the count.
4. Return the resulting count.

### 9.3 Data structure selection

A primitive sorted copy avoids input mutation and comparator overhead. Budget and count are scalars.

### 9.4 Pseudocode


```text
sort a copy of prices
remaining = budget
for price in sorted prices:
    if price > remaining: stop
    remaining -= price; count++
return count
```

### 9.5 Algorithm visualization

The state transitions are shown in the dry-run table in section 12.

## 10. Optimal Java code solution

Replace the starter `Result` class with this class. Keep the supplied `Solution` driver. 


```java
import java.util.Arrays;
import java.util.List;

class Result {
    public static int maximumToys(List<Integer> prices, int k) {
        int[] sorted = new int[prices.size()];
        int index = 0;
        for (int price : prices) {
            sorted[index++] = price;
        }
        Arrays.sort(sorted);
        int remaining = k;
        int bought = 0;
        for (int price : sorted) {
            if (price > remaining) {
                break;
            }
            remaining -= price;
            bought++;
        }
        return bought;
    }
}
```

## 11. Code walkthrough

The affordability check comes before subtracting, so remaining is always nonnegative. Values equal to the remaining budget can be purchased, and identical prices can both be purchased when they refer to different entries.

## 12. Detailed dry run

### Input


```text
5 10
3 5 2 4 3
```

### Initial state

The sorted prices are [2,3,3,4,5], the budget is 10 and bought = 0.

### Step-by-step execution

| Price | Budget before | Decision | Budget after | Bought |
|---|---|---|---|---|
| 2 | 10 | Buy | 8 | 1 |
| 3 | 8 | Buy | 5 | 2 |
| 3 | 5 | Buy | 2 | 3 |
| 4 | 2 | Stop | 2 | 3 |

### Final output


```text
3
```

## 13. Proof of correctness

Among all t toys, replacing a selected toy with an unselected cheaper toy never increases cost and preserves cardinality. Repeating gives the first t of the sorted order, so its prefix cost is a lower bound for any size-t purchase. The returned prefix is feasible. If the next toy cannot fit, the cheapest prefix of the next size is already unaffordable, and positive prices make every larger prefix more expensive. The returned count is therefore maximum.

## 14. Time and space complexity analysis

Let n be the number of prices and t the returned purchase count.

### Time complexity

Copying takes Θ(n); primitive sorting dominates at O(n log n). The final pass performs at most t+1 checks.

### Space complexity

The copied array and any sorting workspace take O(n) auxiliary space. No accepted-price output list is needed.

### Approach comparison

| Approach | Time complexity | Auxiliary space | Advantages | Limitations |
|---|---|---|---|---|
| Baseline | O(n2ⁿ) | O(n) | Direct optimization search | Exponential enumeration. |
| Heap of prices | O(n + t log(n + 1)) | O(n) | Can avoid ordering unaffordable items | Heap operations for each purchased toy |
| Recommended | O(n log n) | O(n) | Straightforward cheapest-prefix proof | Orders prices even if few fit |

## 15. Edge cases and boundary conditions

- No toy may be affordable.
- Exact budget equality permits a purchase.
- All prices can fit.
- Equal prices represent separate toys.

## 16. Test cases and expected results

A slash in the input or output column separates lines. Every listed case was executed locally through the official HackerRank Java 8 starter driver. Additional examples were independently derived before execution.

| Test case | Input | Expected output | Purpose | Verification |
|---|---|---|---|---|
| TC01 | `7 50 / 1 12 5 111 200 1000 10` | `4` | Official sample 1 | TESTED |
| TC02 | `1 1 / 2` | `0` | None affordable | TESTED |
| TC03 | `1 1000000000 / 1000000000` | `1` | One exact purchase | TESTED |
| TC04 | `4 6 / 2 2 2 2` | `3` | Duplicate prices remain distinct | TESTED |
| TC05 | `3 9 / 4 2 3` | `3` | All affordable | TESTED |

## 17. Common mistakes and interview pitfalls

- Do not deduplicate equal prices.
- The original order does not govern purchases.
- Using a running total of all prices risks int overflow.

## 18. Interview follow-up questions and answers

- Can you return the toys instead of the count? Sort price-and-original-index pairs, then return IDs from the prefix.
- What if products have unequal values? It becomes a knapsack-style problem; cheapest-first can fail.
- Can we avoid a full sort? A heap helps for small t, and partition-based budget selection is another option.

## 19. Key takeaways and revision notes

Unit rewards plus positive costs favor the cheapest prefix. Time O(n log n), auxiliary space O(n).

## 20. References and validation status

- Specification **VERIFIED**. The canonical challenge page supplies the statement, constraints, samples, and Java 8 starter. [HackerRank challenge](https://www.hackerrank.com/challenges/mark-and-toys/problem).
- Java **COMPILED**. JDK 17 built the Java solution and its execution driver with both `--release 8` and `--release 17`. The Java 8 build ran on JDK 8. The Java 17 build ran on JDK 17 and JDK 21.
- Official samples **TESTED**. 1 official sample input/output sets passed.
- Additional cases **TESTED**. 4 table cases and the dry run passed. 1 stress cases passed.
- Differential testing **DIFFERENTIAL_TESTED**. 100 generated stdin cases matched an independent reference using seed 1729. Reference method — Enumerate all purchase subsets.
- HackerRank submission **UNVERIFIED**. No submission was made.
- Java API reference. [Java 17 Arrays.sort(int[])](https://docs.oracle.com/en/java/javase/17/docs/api/java.base/java/util/Arrays.html#sort(int%5B%5D)).
