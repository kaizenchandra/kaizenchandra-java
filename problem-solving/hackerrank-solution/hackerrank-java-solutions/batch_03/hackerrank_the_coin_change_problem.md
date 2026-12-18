# Problem 53: The Coin Change Problem

## 1. Problem overview

| Attribute | Details |
|---|---|
| Problem number | 53 |
| Platform | HackerRank |
| Problem title | The Coin Change Problem |
| Difficulty | Medium |
| Category | Dynamic programming |
| Primary pattern | Unbounded knapsack counting |
| Secondary patterns | Combinations and prefix denominations |
| Data structures | Long sum-count array |
| Programming language | Java |
| Java compatibility | Java 17 target. Executed locally on Java 8, 17, and 21. |
| Optimal time complexity | O(mn) |
| Auxiliary space complexity | O(n) |
| Problem URL | [Official HackerRank challenge](https://www.hackerrank.com/challenges/coin-change/problem) |
| Verification status | Verified |

## 2. Problem statement

Count ways to make amount n with unlimited coins of each distinct denomination. Permuting the same multiset does not yield another way.

## 3. Constraints

- 1 ≤ n ≤ 250.
- 1 ≤ m ≤ 50.
- Denominations are distinct and between 1 and 50.

The total can exceed int. The recurrence needs one cell per amount and naturally has a zero-amount base case.

## 4. Input and output format

### Input format

Read n and m followed by m denomination values on the next line.

### Output format

Return the count as long.

### Function signature

```java
public static long getWays(int n, List<Long> c)
```

### Sample input

The first official sample is shown below.

```text
4 3
1 2 3
```

### Sample output

```text
4
```

### Sample explanation

For amount 4 using 1, 2 and 3, the multisets are four ones, two ones and a two, two twos, and one one with one three.

## 5. Interview explanation

I count combinations by deciding which coin types are available, not by selecting the next coin in a sequence. Before processing a denomination, the array counts amounts using earlier denominations only. For the new denomination I scan sums from its value upward. A combination either uses none of this new coin, which is already counted, or uses at least one. Removing one copy from that second group maps it to the updated count at the smaller sum. The ascending order lets that smaller state already include more copies of the current coin. Starting with one empty way to make zero gives the correct base. This is linear in the amount times the number of coin types. For example, considering a coin of value two lets the updated count for amount two contribute again to amount four.

## 6. Algorithmic intuition and pattern recognition

The outer loop determines which objects count as distinct. Denomination order removes permutations from the search, while ascending amount supports repeated use.

## 7. Approach 1 — Brute-force solution

### Intuition

Enumerate all nonnegative multiplicities of each denomination.

### Algorithm

1. Process denominations in a fixed order.
2. Try every feasible multiplicity.
3. Count completed selections with total n.

### Pseudocode

```text
count(i,s) = sum count(i+1,s-k*c[i]) over feasible k
```

### Complexity

- Time Exponential across denominations in general.
- Auxiliary space O(m).

### Limitations

Different multiplicity choices repeatedly lead to the same remaining amount.

## 8. Approach 2 — Improved solution

A 2D include/exclude table with one row per denomination has O(mn) time and space. In-place compression retains the previous-row sum and the current-row smaller amount.

## 9. Approach 3 — Optimal solution

### 9.1 Core insight

Count the zero-use and positive-use cases separately.

### 9.2 Algorithm

1. Initialize ways[0] to 1.
2. For each coin value, scan sums starting at that value in ascending order.
3. Add ways[sum−coin] into ways[sum] and return ways[n].

### 9.3 Data structure selection

Use one long array indexed by amount.

### 9.4 Pseudocode

```text
ways[0] = 1
for coin in denominations:
    for sum from coin to n: ways[sum] += ways[sum-coin]
```

### 9.5 Algorithm visualization

The problem-specific trace in section 12 shows the state transitions.

## 10. Optimal Java code solution

Replace the supplied Result class and keep the driver. Put any imports above the class. 

```java
import java.util.List;

class Result {
    public static long getWays(int n, List<Long> c) {
        long[] ways = new long[n + 1];
        ways[0] = 1;
        for (long denomination : c) {
            int coin = (int) denomination;
            for (int sum = coin; sum <= n; sum++) {
                ways[sum] += ways[sum - coin];
            }
        }
        return ways[n];
    }
}
```

## 11. Code walkthrough

Values above n cause no update. The Java contract supplies Long denominations; conversion is safe under the verified range.

## 12. Detailed dry run

### Input

```text
5 3
1 2 5
```

### Initial state

ways[0..5] starts [1,0,0,0,0,0].

### Step-by-step execution

| Coin | Updated amounts | ways |
|---|---|---|
| 1 | 1 through 5 | [1,1,1,1,1,1] |
| 2 | 2 through 5 | [1,1,2,2,3,3] |
| 5 | 5 | [1,1,2,2,3,4] |

### Final output

```text
4
```

## 13. Proof of correctness

After processing the first i coin types, ways[s] equals their combination count for sum s. As the next coin with value v is processed, the old ways[s] counts combinations without it. Removing one v is a bijection from combinations containing v to combinations for s−v using the new set. That value has already been computed in ascending order. The two categories are disjoint and exhaustive. The base counts the empty combination once and the final amount follows by induction.

## 14. Time and space complexity analysis

m denotes denomination count and n the target amount.

### Time complexity

The updates are at most m(n+1). Denominations greater than n do constant work.

### Space complexity

The array stores n+1 long entries. Each count is bounded by the number of unrestricted partitions of an amount ≤250, which fits long.

### Approach comparison

| Approach | Time | Auxiliary space | Advantages | Limitations |
|---|---|---|---|---|
| Baseline | Exponential across denominations in general | O(m) | Direct correctness reference | Different multiplicity choices repeatedly lead to the same remaining amount. |
| Two-dimensional DP | O(mn) | O(mn) | Explicit denomination states | Retains all rows |
| Recommended | O(mn) | O(n) | Count the zero-use and positive-use cases separately. | Uses the verified input contract |

## 15. Edge cases and boundary conditions

- A target smaller than every coin has zero combinations.
- Unlimited copies may be essential.
- A denomination equal to the target adds one combination.

## 16. Test cases and expected results

Slashes in test inputs and outputs separate lines. Additional expected results were independently derived and then compared through the Java driver.

| Test | Input | Expected output | Purpose | Verification |
|---|---|---|---|---|
| TC01 | `4 3 / 1 2 3` | `4` | Official sample 1 | TESTED |
| TC02 | `10 4 / 2 5 3 6` | `5` | Official sample 2 | TESTED |
| TC03 | `3 1 / 2` | `0` | Unreachable amount | TESTED |
| TC04 | `3 2 / 3 4` | `1` | Exact denomination | TESTED |
| TC05 | `5 3 / 1 2 5` | `4` | Order-independent combinations | TESTED |

## 17. Common mistakes and interview pitfalls

- Iterating amounts first counts sequences.
- Descending amount limits each coin to one use.
- Initialize the empty amount to one.

## 18. Interview follow-up questions and answers

- How would you count ordered sequences? Put the sum loop outside.
- How would each coin be usable only once? Iterate sums backward for each coin.
- How could you recover one combination? Record a predecessor when a previously unreachable amount first becomes reachable.

## 19. Key takeaways and revision notes

Coin types outside, amounts ascending, and one way to make zero. Time O(mn), extra space O(n).

## 20. References and validation status

- Specification **VERIFIED**. The canonical challenge page supplies the problem statement, difficulty, constraints, examples, and Java starter. [Official HackerRank challenge](https://www.hackerrank.com/challenges/coin-change/problem).
- Compilation **COMPILED**. JDK 17 compiled Java 8 and Java 17 builds, which ran locally on Java 8, 17, and 21.
- Samples and additional cases **TESTED**. 2 official sample sets, 3 additional cases, the dry run, and 0 separate stress cases passed.
- Differential testing **DIFFERENTIAL_TESTED**. 100 generated comparisons passed with seed 1729. Reference method — Enumerate multiplicities denomination by denomination.
- HackerRank submission **UNVERIFIED**. No submission was made.
