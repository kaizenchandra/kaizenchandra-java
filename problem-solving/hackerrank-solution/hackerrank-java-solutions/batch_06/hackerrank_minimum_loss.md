# Problem 127: Minimum Loss

## 1. Problem overview

| Attribute | Details |
|---|---|
| Problem number | 127 |
| Platform | HackerRank |
| Problem title | Minimum Loss |
| Difficulty | Medium |
| Category | Sorting |
| Primary pattern | Online ordered successor |
| Secondary patterns | Chronological scan, binary search tree |
| Data structures | TreeSet of earlier prices |
| Programming language | Java |
| Java compatibility | Java 17 target, tested on Java 8, 17 and 21 |
| Optimal time complexity | O(n log n) |
| Auxiliary space complexity | O(n) |
| Problem URL | [Official challenge](https://www.hackerrank.com/challenges/minimum-loss/problem) |
| Verification status | Partial |

## 2. Problem statement

Buy a house in one year and sell it strictly later at a lower price. Given distinct prices in chronological order, return the smallest positive loss possible.

## 3. Constraints

There are 2–200,000 distinct prices between 1 and 10¹⁶. A valid loss exists. The upper price bound admits losses above Integer.MAX_VALUE, so prices and differences need long.

## 4. Input and output format

### Input format

Read n followed by n prices in year order.

### Output format

Print the minimum loss. The published Java method returns int, so a long driver is needed for the full stated domain.

### Function signature

```java
public static int minimumLoss(List<Long> price)
```

### Sample input

Official sample.

```text
3
5 10 3
```

### Sample output

```text
2
```

### Sample explanation

For prices 5, 10, 3, selling in the last year after buying at 5 loses 2, which beats buying at 10.

## 5. Interview explanation

I scan years from earliest to latest. At each sale year, my candidates are the years I have already seen, and I need a purchase price strictly above the current sale price. Among eligible prices the smallest such price gives the smallest loss for that sale. A TreeSet gives me this successor through higher, so I find it before inserting the current price. Taking the minimum over all sale years covers every valid transaction. Using long throughout is important because even the difference between two valid prices may exceed a signed int. The approach uses one logarithmic search and insertion per year and never loses the time order. If there is no higher purchase in the set, that particular year cannot be a valid sale. I still insert its price for later years.

## 6. Algorithmic intuition and pattern recognition

Chronology defines which elements are eligible. An ordered set stores exactly that historical subset and lets the current sale query its closest legal purchase.

## 7. Approach 1 — Brute-force solution

### Intuition

Examine each ordered pair of years and retain the least positive price difference.

### Algorithm

1. Choose a purchase year.
2. Check every strictly later sale year.
3. Minimize positive losses only.

### Pseudocode

```text
for i < j:
    if price[i] > price[j]: best = min(best, price[i]-price[j])
```

### Complexity

Time O(n²). Auxiliary space O(1).

### Limitations

The number of year pairs is quadratic.

## 8. Approach 2 — Improved solution

Sort records by price and inspect adjacent prices whose higher member occurs earlier.

Time O(n log n). Auxiliary space O(n). An optimal pair must be price-adjacent: an intermediate price occurs either after the high year or before the low year, and gives a smaller valid loss in either case. This is an equally efficient offline approach.

## 9. Approach 3 — Optimal solution

### 9.1 Core insight

TreeSet.higher gives the least strictly higher past price. That minimizes the loss for the current sale.

### 9.2 Algorithm

1. Start with an empty ordered set and no candidate loss.
2. For each price, query the immediate higher price in the set.
3. If it exists, minimize the recorded long loss with their difference.
4. Insert the current price and continue.

### 9.3 Data structure selection

TreeSet maintains chronological eligibility in its membership and price order in its search structure. A long accumulator holds the best difference.

### 9.4 Pseudocode

```text
for sale in year order:
    buy = earlier.higher(sale)
    if buy exists: best = min(best, buy-sale)
    earlier.add(sale)
return best
```

### 9.5 Algorithm visualization

Section 12 traces the higher-price lookup before insertion at each year.

## 10. Optimal Java code solution

Replace the supplied `Result` class with the class below. Put its imports with the starter imports and retain the supplied driver.

The exact `minimumLoss` method is a checked int adapter. To cover the full price range, change `int result = Result.minimumLoss(price);` in the starter driver to `long result = Result.minimumLossLong(price);`. The existing string conversion prints the long result. Both driver forms were tested locally.

```java
import java.util.*;

class Result {
    public static int minimumLoss(List<Long> price) {
        return Math.toIntExact(minimumLossLong(price));
    }

    public static long minimumLossLong(List<Long> price) {
        TreeSet<Long> earlierPrices = new TreeSet<>();
        long best = Long.MAX_VALUE;
        for (long sale : price) {
            Long purchase = earlierPrices.higher(sale);
            if (purchase != null) {
                best = Math.min(best, purchase - sale);
            }
            earlierPrices.add(sale);
        }
        return best;
    }
}
```

## 11. Code walkthrough

- higher excludes zero-profit transactions and can return null.
- The current price is inserted after its lookup, preserving the earlier-year invariant.
- Math.toIntExact makes an unsupported narrowing explicit.

## 12. Detailed dry run

### Input

```text
5
11 18 8 15 12
```

### Initial state

The ordered set is empty and the best loss is unbounded.

### Step-by-step execution

| Step | Current element/state | Operation | Updated state | Result |
|---:|---|---|---|---|
| 1 | 11, then 18 | No earlier price is higher | {11,18} | No candidate |
| 2 | 8 | Higher is 11, loss 3 | {8,11,18} | 3 |
| 3 | 15 | Higher is 18, loss 3 | {8,11,15,18} | 3 |
| 4 | 12 | Higher is 15, loss 3 | {8,11,12,15,18} | 3 |

### Final output

```text
3
```

## 13. Proof of correctness

Before each sale, the set contains exactly the prices from earlier years. This holds initially and is maintained by inserting after the lookup. The least earlier price strictly above the sale price minimizes the positive difference for that sale. Every valid transaction ends at one of the processed years, so minimizing those per-year losses gives the global minimum.

## 14. Time and space complexity analysis

### Time complexity

For n years, each of n successor queries and insertions takes O(log n), for O(n log n) total.

### Space complexity

The ordered set stores at most n prices, O(n). Other state and the scalar answer take constant space.

### Approach comparison

| Approach | Time | Auxiliary space | Trade-off |
|---|---|---|---|
| Baseline | O(n²) | O(1) | Direct small-case comparison |
| Sorted records | O(n log n) | O(n) | Useful when historical prices need no online querying |
| Recommended | O(n log n) | O(n) | Keeps the chronology explicit |

## 15. Edge cases and boundary conditions

- With two decreasing prices there is one eligible transaction.
- An early record-high price may have no earlier higher value.
- A small loss can come from two very large prices.

## 16. Test cases and expected results

The fixtures below ran locally on all three Java runtimes. Input and output cells preserve line order.

| Test case | Input | Expected output | Purpose | Verification |
|---|---|---|---|---|
| TC01 | 3<br>5 10 3 | 2 | Official sample | TESTED |
| TC02 | 5<br>20 7 8 2 5 | 2 | Official sample | TESTED |
| TC03 | 2<br>5 2 | 3 | Only one valid pair | TESTED |
| TC04 | 3<br>10000000000000000 9999999999999998 9999999999999999 | 1 | Largest prices with tiny losses | TESTED |
| TC05 | 4<br>4 10 1 11 | 3 | Consecutive sorted prices may have wrong year order | TESTED |
| TC06 | 5<br>11 18 8 15 12 | 3 | Detailed dry run | TESTED |
| TC07 | Maximum price gap via long driver (generated) | 9999999999999999 | Maximum price gap via long driver with the long-output driver | TESTED |

## 17. Common mistakes and interview pitfalls

- Ignoring the year of a sorted price pair can accept buying after the sale.
- Using ceiling permits equality if prices are ever generalized to repeats.
- Using int for an intermediate amount corrupts high-value results.

## 18. Interview follow-up questions and answers

- **Can you report the buy and sale years?** Use a TreeMap from past prices to year indices and retain the best pair of indices.
- **What changes if a sale must be exactly one year later?** Only adjacent years need to be compared.
- **Can the input be streamed?** Yes, the set contains the needed history and each new sale can be processed immediately.

## 19. Key takeaways and revision notes

Insert historical candidates as they become eligible. Query their strict ordered successor to minimize a positive difference.

- Time O(n log n).
- Auxiliary space O(n).

## 20. References and validation status

- Official specification and Java starter. [HackerRank — Minimum Loss](https://www.hackerrank.com/challenges/minimum-loss/problem)
- [Oracle Java 17 TreeSet](https://docs.oracle.com/en/java/javase/17/docs/api/java.base/java/util/TreeSet.html)
- **PARTIAL**. The prose labels the price input int while the Java starter correctly uses List<Long>. The published int return conflicts with the 10¹⁶ price domain. The Java starter accepts List<Long> and the corrected driver handles the full possible loss. HackerRank acceptance of that adaptation is unverified.
- **COMPILED**. JDK 17 compiled the code in Java 8 and Java 17 release modes.
- **TESTED**. 2 official sample or worked-example fixture(s), 3 additional fixture(s), the dry run and 1 stress or numeric-width fixture(s) passed on each of Java 8, 17 and 21.
- **DIFFERENTIAL_TESTED**. 100 generated comparisons passed on each JVM with seed 1729. The reference used enumeration of all chronological buy–sell pairs.
- HackerRank acceptance **UNVERIFIED**. No platform submission was made.
