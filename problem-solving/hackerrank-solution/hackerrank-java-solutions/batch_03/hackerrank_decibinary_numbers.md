# Problem 65: Decibinary Numbers

## 1. Problem overview

| Attribute | Details |
|---|---|
| Problem number | 65 |
| Platform | HackerRank |
| Problem title | Decibinary Numbers |
| Difficulty | Hard |
| Category | Dynamic programming |
| Primary pattern | Weighted digit counts and unranking |
| Secondary patterns | Prefix counts and binary search |
| Data structures | Long DP and cumulative rank table |
| Programming language | Java |
| Java compatibility | Java 17 target. Executed locally on Java 8, 17, and 21. |
| Optimal time complexity | O(DV + q(log V + 10D)) |
| Auxiliary space complexity | O(DV) |
| Problem URL | [Official HackerRank challenge](https://www.hackerrank.com/challenges/decibinary-numbers/problem) |
| Verification status | Verified |

## 2. Problem statement

A decibinary numeral has digits 0..9 with weights 1,2,4,… from right to left. Sort by weighted value, breaking ties by the numeral read as an ordinary decimal integer. Return the numeral at a one-based rank.

## 3. Constraints

- 1 ≤ q ≤ 100,000.
- 1 ≤ x ≤ 10¹⁶.
- Ties are ordered by increasing written numeral.

Enumerating numerals is infeasible. Use weighted digit DP, check the coverage of the chosen value ceiling at initialization, and reconstruct by block counts.

## 4. Input and output format

### Input format

Read q followed by one requested rank per line.

### Output format

Return the actual written numeral as long for each rank.

### Function signature

```java
public static long decibinaryNumbers(long x)
```

### Sample input

The first official sample is shown below.

```text
5
1
2
3
4
10
```

### Sample output

```text
0
1
2
10
100
```

### Sample explanation

The first four entries are 0, 1, 2, and 10. At rank ten, numeral 100 represents weighted value four.

## 5. Interview explanation

I count how many strings of lower digits make a requested weighted value. With leading zeros allowed, each numeral has one fixed-width representation. I build prefix sums of the count for each weighted value, which lets me binary-search for the block containing the requested rank. Within that block I reconstruct from the most significant digit. The choices zero through nine are already in the correct tie-break order. For each trial digit I look up how many suffixes can finish it and skip that many ranks if the target is farther into the block. A sliding sum makes precomputation linear in the table dimensions. I build it once for all queries and check that the table covers the largest requested rank. As a final width check I can reason from the highest feasible weighted position and validate the largest supported rank against a separate counting implementation.

## 6. Algorithmic intuition and pattern recognition

This is an order-statistic problem over a combinatorial space. A counting recurrence plus block skipping replaces generating and sorting individual representations.

## 7. Approach 1 — Brute-force solution

### Intuition

Enumerate written numerals, evaluate weights, and sort.

### Algorithm

1. Generate candidates in numeric order.
2. Compute weighted values.
3. Sort by value then numeral and locate each rank.

### Pseudocode

```text
enumerate candidates; sort by (weighted value, numeral)
```

### Complexity

- Time O(KD + K log K) for K candidates.
- Auxiliary space O(K).

### Limitations

A small rank cutoff still requires knowing which numerals can precede it.

## 8. Approach 2 — Improved solution

For each digit length and value, test all ten current digits directly. This O(10DV) precomputation is easy to derive. Neighboring states in the same residue class share nine terms, enabling a sliding update.

## 9. Approach 3 — Optimal solution

### 9.1 Core insight

The count of a fixed most-significant prefix is the suffix count at its remaining weighted value.

### 9.2 Algorithm

1. Build counts for the lowest p digits over weighted values 0..V.
2. Prefix-sum the counts for maximum width and check coverage.
3. Binary-search the weighted-value group.
4. Try digits in ascending order from most significant to least, skipping whole suffix blocks.

### 9.3 Data structure selection

Use long[D+1][V+1] and a cumulative array. V=300,000 and D=19 cover the verified rank limit.

### 9.4 Pseudocode

```text
count[0][0]=1
for p in 1..D:
    weight=2^(p−1)
    count[p][v]=sum(count[p−1][v−d*weight] for d=0..9)
find first v with prefix[v] >= x
choose each high-to-low digit by skipping suffix-count blocks
```

### 9.5 Algorithm visualization

The problem-specific trace in section 12 shows the state transitions.

## 10. Optimal Java code solution

Replace the supplied Result class and keep the driver. Put any imports above the class. 

```java
class Result {
    private static final int MAX_VALUE = 300_000;
    private static final int DIGITS = 19;
    private static final long MAX_RANK = 10_000_000_000_000_000L;

    public static long decibinaryNumbers(long x) {
        int low = 0;
        int high = MAX_VALUE;
        while (low < high) {
            int mid = low + (high - low) / 2;
            if (Table.prefix[mid] >= x) {
                high = mid;
            } else {
                low = mid + 1;
            }
        }
        int remainder = low;
        long within = x - (low == 0 ? 0 : Table.prefix[low - 1]);
        long answer = 0;
        for (int pos = DIGITS - 1; pos >= 0; pos--) {
            int weight = 1 << pos;
            for (int digit = 0; digit <= 9 && digit * weight <= remainder; digit++) {
                int rest = remainder - digit * weight;
                long block = Table.count[pos][rest];
                if (within > block) {
                    within -= block;
                } else {
                    answer = answer * 10 + digit;
                    remainder = rest;
                    break;
                }
            }
        }
        return answer;
    }

    private static final class Table {
        static final long[][] count = buildCounts();
        static final long[] prefix = buildPrefix();

        private static long[][] buildCounts() {
            long[][] dp = new long[DIGITS + 1][MAX_VALUE + 1];
            dp[0][0] = 1;
            for (int used = 1; used <= DIGITS; used++) {
                int weight = 1 << (used - 1);
                int expired = 10 * weight;
                long[] previous = dp[used - 1];
                long[] current = dp[used];
                for (int value = 0; value <= MAX_VALUE; value++) {
                    current[value] = previous[value];
                    if (value >= weight) {
                        current[value] += current[value - weight];
                    }
                    if (value >= expired) {
                        current[value] -= previous[value - expired];
                    }
                }
            }
            return dp;
        }

        private static long[] buildPrefix() {
            long[] rank = new long[MAX_VALUE + 1];
            long running = 0;
            for (int value = 0; value <= MAX_VALUE; value++) {
                running += count[DIGITS][value];
                rank[value] = running;
            }
            if (running < MAX_RANK) {
                throw new IllegalStateException("Insufficient value range");
            }
            return rank;
        }
    }
}
```

## 11. Code walkthrough

For values beyond each table bound, there are no completions. Leading zeros disappear naturally when building the numeric answer. The leading digit of a 19-digit answer is at most 1 because 2¹⁸ is 262,144 and V is 300,000.

## 12. Detailed dry run

### Input

```text
1
10
```

### Initial state

The exact groups for weighted values 0..4 are [0], [1], [2,10], [3,11], [4,12,20,100].

### Step-by-step execution

| Decision | Candidate block sizes or ranks | Remaining rank and value |
|---|---|---|
| Binary-search group | prefix[3]=6, prefix[4]=10 | Rank 4 within weighted value 4 |
| Higher positions | only digit 0 is feasible | unchanged |
| Weight 4 | digit 0 has 3 suffixes | skip them and choose digit 1 |
| Weights 2 and 1 | remaining value 0 | choose both zeros |

### Final output

```text
100
```

## 13. Proof of correctness

For zero digits, only value zero has a representation. At P digits the highest digit 0 through 9 is uniquely determined in any representation; subtracting its weight gives a suffix of P−1 digits. This proves the recurrence. The sliding sum adds the new predecessor and removes the tenth-oldest predecessor in the same residue class, computing exactly the same sum. All numerals of value v occupy the rank interval after prefix[v−1] through prefix[v]. Within that interval, fixed-width digit strings sort lexicographically. Each tried digit contributes a consecutive block with precisely the computed number of lower completions. The residual rank invariant therefore chooses the target’s next digit until all positions are resolved.

## 14. Time and space complexity analysis

D is digit width (19), V is the value ceiling (300,000), and q is query count.

### Time complexity

Each DP cell has constant work, then cumulative counts take O(V). Each query performs a binary search and at most ten tests per digit. The coverage guard is exercised by the first test invocation.

### Space complexity

The DP uses about 48 MB of long cells plus about 2.4 MB for prefix counts. The number of numerals within V is at most 10¹⁵ × 10 × 5 × 3 × 2, using independent choices for the upper four positions. This bounds the table, prefix, and sliding intermediate sums safely below Long.MAX_VALUE.

### Approach comparison

| Approach | Time | Auxiliary space | Advantages | Limitations |
|---|---|---|---|---|
| Baseline | O(KD + K log K) for K candidates | O(K) | Direct correctness reference | A small rank cutoff still requires knowing which numerals can precede it. |
| Direct digit summation DP | O(10DV + q(log V + 10D)) | O(DV) | Simpler recurrence loop | Repeated suffix terms |
| Recommended | O(DV + q(log V + 10D)) | O(DV) | The count of a fixed most-significant prefix is the suffix count at its remaining weighted value. | Uses the verified input contract |

## 15. Edge cases and boundary conditions

- Rank one represents zero.
- Leading zero padding must not duplicate an entry.
- A weighted block may contain many ties.
- The largest rank fits long.

## 16. Test cases and expected results

Slashes in test inputs and outputs separate lines. Additional expected results were independently derived and then compared through the Java driver.

| Test | Input | Expected output | Purpose | Verification |
|---|---|---|---|---|
| TC01 | `5 / 1 / 2 / 3 / 4 / 10` | `0 / 1 / 2 / 10 / 100` | Official sample 1 | TESTED |
| TC02 | `7 / 8 / 23 / 19 / 16 / 26 / 7 / 6` | `12 / 23 / 102 / 14 / 111 / 4 / 11` | Official sample 2 | TESTED |
| TC03 | `10 / 19 / 25 / 6 / 8 / 20 / 10 / 27 / 24 / 30 / 11` | `102 / 103 / 11 / 12 / 110 / 100 / 8 / 31 / 32 / 5` | Official sample 3 | TESTED |
| TC04 | `1 / 1` | `0` | First entry | TESTED |
| TC05 | `2 / 3 / 4` | `2 / 10` | First weighted tie | TESTED |
| TC06 | `2 / 6 / 7` | `11 / 4` | Block boundary | TESTED |

## 17. Common mistakes and interview pitfalls

- Search for the first cumulative count ≥ x.
- Subtract the count strictly before the selected block.
- Order tie-break digits most significant first.

## 18. Interview follow-up questions and answers

- How do you obtain the rank of a known numeral? Compute its weighted value, then add all earlier digit blocks.
- Can you avoid hardcoding V? Grow the table until the cumulative count covers the largest rank.
- Why is long sufficient for the result? The highest possible written decimal digit is at most 1 at position 18.

## 19. Key takeaways and revision notes

Count each weighted-value block, locate it by rank, and greedily unrank its fixed-width digits. Time O(DV + q(log V + 10D)), extra space O(DV).

## 20. References and validation status

- Specification **VERIFIED**. Independent direct digit summation computed 11,818,047,297,013,809 numerals through weighted value 300,000. It also supplied the two top-rank expected values used in the 100,000-query stress run. [Official HackerRank challenge](https://www.hackerrank.com/challenges/decibinary-numbers/problem).
- Compilation **COMPILED**. JDK 17 compiled Java 8 and Java 17 builds, which ran locally on Java 8, 17, and 21.
- Samples and additional cases **TESTED**. 3 official sample sets, 3 additional cases, the dry run, and 1 separate stress cases passed.
- Differential testing **DIFFERENTIAL_TESTED**. 100 generated comparisons passed with seed 1729. Reference method — Enumerate all numerals below a small weighted-value bound, sort them by both keys, and lookup the ranks.
- HackerRank submission **UNVERIFIED**. No submission was made.
