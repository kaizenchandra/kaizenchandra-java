# Problem 192: Red John is Back

## 1. Problem overview

| Attribute | Details |
|---|---|
| Problem number | 192 |
| Platform | HackerRank |
| Problem title | Red John is Back |
| Difficulty | Medium |
| Category | Dynamic programming |
| Primary pattern | Tiling recurrence and prime-count preprocessing |
| Secondary patterns | Combinatorics, sieve of Eratosthenes |
| Data structures | Tiling counts, prime flags and per-width answers |
| Programming language | Java |
| Java compatibility | Java 17 target, tested on Java 8, 17 and 21 |
| Optimal time complexity | O(N+M log log M+Q) |
| Auxiliary space complexity | O(N+M) |
| Problem URL | [Official challenge](https://www.hackerrank.com/challenges/red-john-is-back/problem) |
| Verification status | Verified |

## 2. Problem statement

Count the ways to tile a 4-by-n wall with vertical 4-by-1 bricks and horizontal 1-by-4 bricks. Then return the number of primes no greater than that tiling count.

## 3. Constraints

There are 1–20 queries with 1≤n≤40. The largest tiling count is 217,286, so one static prime sieve can serve all queries.

## 4. Input and output format

### Input format

Read t and then one wall width n per line.

### Output format

Return the number of primes from zero through the tiling count, inclusive.

### Function signature

```java
public static int redJohn(int n)
```

### Sample input

Official sample.

```text
2
1
7
```

### Sample output

```text
0
3
```

### Sample explanation

Width one has one tiling and no primes at or below one. Width seven has five tilings, giving primes 2, 3 and 5.

## 5. Interview explanation

Look at the wall's leftmost cell. If it lies in a vertical brick, that brick fills the first column and leaves a width-one-smaller wall. If its brick is horizontal, the exposed cells under it in the first column must also start horizontal bricks. Each spans the same first four columns, so the entire block is forced and the remaining width drops by four. That gives a simple recurrence with one way to tile an empty wall. I compute all widths through forty, then sieve primes through the largest tiling count. Since the counts never decrease with width, I sweep a single prime-count pointer and record the inclusive result for each width. After setup, a query is just one array lookup.

## 6. Algorithmic intuition and pattern recognition

Inspect the leftmost column to find a unique tiling decomposition. Prime counting is a separate bounded preprocessing problem.

## 7. Approach 1 — Brute-force solution

### Intuition

Enumerate all valid tilings and test every integer through their count for primality.

### Algorithm

1. Search all legal placements from the first uncovered cell.
2. Count completed walls.
3. Trial-divide each candidate number to count primes.

### Pseudocode

```text
M = number of complete tiling placements
return count p in [2,M] that survive trial division
```

### Complexity

Time O(nM+M√M) upper bound. Auxiliary space O(n).

### Limitations

The wall arrangements and trial divisions can both be counted without enumerating placements repeatedly.

## 8. Approach 2 — Improved solution

Compute tilings by DP per query and run an independent sieve through that query's count.

Time O(Q(N+M log log M)) upper bound. Auxiliary space O(N+M). This is acceptable for a few small queries. Bounds are fixed and a single precomputed table avoids repeated work.

## 9. Approach 3 — Optimal solution

### 9.1 Core insight

The number of tilings is ways[n−1]+ways[n−4] when n≥4. Use those monotone counts as inclusive limits for a sieve.

### 9.2 Algorithm

1. Compute tiling counts from width zero through the largest width.
2. Mark primes through the maximum tiling count.
3. Sweep the prime table in increasing limit order and store an answer per width.
4. Return the saved answer for the requested width.

### 9.3 Data structure selection

The tiling array gives each query's prime limit. The sieve stores Boolean markers; the final answer array is indexed by wall width.

### 9.4 Pseudocode

```text
ways[0]=1
for n from 1 to N: ways[n] = ways[n-1] + (ways[n-4] if n>=4 else 0)
prime = sieve through ways[N]
for n from 1 to N: advance running prime count through ways[n]
```

### 9.5 Algorithm visualization

Section 12 traces two different wall widths with different tiling counts but the same prime total.

## 10. Optimal Java code solution

Replace the supplied `Result` class with the class below. Put its imports with the starter imports and retain the supplied driver.

```java
import java.util.*;

class Result {
    private static final int MAX_WIDTH = 40;
    private static final int[] ANSWER = precompute();

    public static int redJohn(int n) {
        return ANSWER[n];
    }

    private static int[] precompute() {
        int[] tilings = new int[MAX_WIDTH + 1];
        tilings[0] = 1;
        for (int width = 1; width <= MAX_WIDTH; width++) {
            tilings[width] = tilings[width - 1];
            if (width >= 4) {
                tilings[width] += tilings[width - 4];
            }
        }
        int limit = tilings[MAX_WIDTH];
        boolean[] prime = new boolean[limit + 1];
        Arrays.fill(prime, 2, prime.length, true);
        for (int p = 2; p <= limit / p; p++) {
            if (prime[p]) {
                for (int multiple = p * p; multiple <= limit; multiple += p) {
                    prime[multiple] = false;
                }
            }
        }

        int[] answers = new int[MAX_WIDTH + 1];
        int checked = 1;
        int count = 0;
        for (int width = 1; width <= MAX_WIDTH; width++) {
            while (checked < tilings[width]) {
                if (prime[++checked]) {
                    count++;
                }
            }
            answers[width] = count;
        }
        return answers;
    }
}
```

## 11. Code walkthrough

- The base of one empty tiling lets a width-four horizontal block contribute one.
- The sieve only needs to start crossing off at p².
- checked reaches each tiling count inclusively and never moves backward.

## 12. Detailed dry run

### Input

```text
2
8
9
```

### Initial state

One empty tiling. The early tiling sequence at widths 1–7 is 1,1,1,2,3,4,5.

### Step-by-step execution

| Step | Current element/state | Operation | Updated state | Result |
|---:|---|---|---|---|
| 1 | Width 8 | ways[7]+ways[4]=5+2 | Seven arrangements | Four primes through 7 |
| 2 | Width 9 | ways[8]+ways[5]=7+3 | Ten arrangements | 8,9,10 all composite |
| 3 | Look up results | Read widths 8 and 9 | Equal prime counts | 4,4 |

### Final output

```text
4
4
```

## 13. Proof of correctness

Every tiling has either a full vertical first column or four horizontal bricks covering the first four columns. In the horizontal case, a vertical brick cannot occupy any remaining cell in the first column because it would overlap the existing horizontal one. Thus all four horizontal bricks are forced. Removing that leading pattern uniquely leaves a smaller valid tiling, and attaching it reverses the process. The disjoint cases give the recurrence. The sieve marks exactly composite numbers above one, and the monotone sweep counts the surviving primes through each correct inclusive limit.

## 14. Time and space complexity analysis

### Time complexity

For maximum width N and tiling count M=ways[N], preprocessing costs O(N+M log log M), then Q queries take O(Q).

### Space complexity

The width arrays use O(N) and sieve flags O(M); both are auxiliary during preprocessing. Only the answer table is retained afterward.

### Approach comparison

| Approach | Time | Auxiliary space | Trade-off |
|---|---|---|---|
| Baseline | O(nM+M√M) upper bound | O(n) | Direct geometry and primality reference |
| Per-query recurrence and sieve | O(Q(N+M log log M)) upper bound | O(N+M) | Adapts to a smaller individual limit |
| Recommended | O(N+M log log M+Q) | O(N+M) | Resolves each wall width with one lookup |

## 15. Edge cases and boundary conditions

- Widths one through three admit only vertical tiling.
- Width four adds the first all-horizontal arrangement.
- A prime tiling count must itself be included in the answer.

## 16. Test cases and expected results

The fixtures below ran locally on all three Java runtimes. Input and output cells preserve line order.

| Test case | Input | Expected output | Purpose | Verification |
|---|---|---|---|---|
| TC01 | 2<br>1<br>7 | 0<br>3 | Official sample | TESTED |
| TC02 | 1<br>3 | 0 | Below the horizontal width | TESTED |
| TC03 | 1<br>4 | 1 | First horizontal block | TESTED |
| TC04 | 1<br>5 | 2 | Prime limit included | TESTED |
| TC05 | 2<br>8<br>9 | 4<br>4 | Detailed dry run | TESTED |
| TC06 | Maximal width and inclusive prime lookup (generated) | 19385 | Maximal width and inclusive prime lookup | TESTED |

## 17. Common mistakes and interview pitfalls

- Treating each horizontal brick as an independent first-column choice overcounts.
- Marking one as a prime incorrectly changes every answer.
- Using a strict prime limit excludes cases where the wall count is prime.

## 18. Interview follow-up questions and answers

- **How could you count tilings without the recurrence?** For each number j of horizontal blocks, count sequences of j four-column blocks and n−4j single columns using a binomial coefficient.
- **Why is ways[0]=1 rather than zero?** A completely covered wall has exactly one empty completion.
- **What if many larger widths were allowed?** The recurrence values can grow beyond fixed-width types, and sieving to the maximum count may become impractical.

## 19. Key takeaways and revision notes

Decompose tilings by their forced left edge, then sieve once for every attainable width.

- Time O(N+M log log M+Q).
- Auxiliary space O(N+M).

## 20. References and validation status

- Official specification and Java starter. [HackerRank — Red John is Back](https://www.hackerrank.com/challenges/red-john-is-back/problem)
- **VERIFIED**. The public statement and Java submission contract agree for the implemented behavior.
- **COMPILED**. JDK 17 compiled the code in Java 8 and Java 17 release modes.
- **TESTED**. 1 official sample or worked-example fixture(s), 3 additional fixture(s), the dry run and 1 stress or numeric-width fixture(s) passed on each of Java 8, 17 and 21.
- **DIFFERENTIAL_TESTED**. 100 generated comparisons passed on each JVM with seed 1729. The reference used combinatorial enumeration by horizontal-block count followed by trial-division prime counting.
- HackerRank acceptance **UNVERIFIED**. No platform submission was made.
