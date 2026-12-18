# Problem 168: The Power Sum

## 1. Problem overview

| Attribute | Details |
|---|---|
| Problem number | 168 |
| Platform | HackerRank |
| Problem title | The Power Sum |
| Difficulty | Medium |
| Category | Dynamic programming |
| Primary pattern | Zero-one subset-sum counting |
| Secondary patterns | Bounded integer powers, descending updates |
| Data structures | Ways array indexed by sum |
| Programming language | Java |
| Java compatibility | Java 17 target, tested on Java 8, 17 and 21 |
| Optimal time complexity | O(K(X+N)) |
| Auxiliary space complexity | O(X) |
| Problem URL | [Official challenge](https://www.hackerrank.com/challenges/the-power-sum/problem) |
| Verification status | Verified |

## 2. Problem statement

Count the ways to express X as a sum of Nth powers of distinct positive integers. Different orders of the same bases are one way.

## 3. Constraints

X is 1–1,000 and N is 2–10, so at most 31 positive powers can be candidates. Counts fit int: there are at most 2³¹−1 nonempty subsets.

## 4. Input and output format

### Input format

Read X on one line and N on the next.

### Output format

Return the exact number of valid representations as int.

### Function signature

```java
public static int powerSum(int X, int N)
```

### Sample input

Official sample.

```text
10
2
```

### Sample output

```text
1
```

### Sample explanation

10 can be represented as 1²+3². There is one valid set of distinct bases.

## 5. Interview explanation

Once I generate the powers at most X, this becomes a zero-one subset-sum count. I keep ways[s], the number of ways to form sum s using powers already processed. It starts with one empty choice for sum zero. For each new power p, I add ways[s minus p] into ways[s] while scanning sums in descending order. Descending order matters because it makes the source count come from before the current power was added, so the same base cannot be used twice. Each distinct subset appears once through the fixed power processing order. I use integer multiplication with a bound check rather than floating-point roots, so exact powers at the cutoff are handled reliably.

## 6. Algorithmic intuition and pattern recognition

The bases are distinct selectable items. A descending update makes the one-dimensional array behave like a separate previous row of a zero-one DP.

## 7. Approach 1 — Brute-force solution

### Intuition

Enumerate every subset of eligible powers.

### Algorithm

1. Generate each positive power at most X.
2. Enumerate take-or-skip decisions.
3. Count subsets whose sum equals X.

### Pseudocode

```text
for subset of eligible powers:
    if sum(subset)==X: answer++
```

### Complexity

Time O(K·2ᴷ). Auxiliary space O(K).

### Limitations

K can be 31, making exhaustive enumeration costly.

## 8. Approach 2 — Improved solution

Use a two-dimensional table indexed by number of considered powers and target sum.

Time O(K(X+N)). Auxiliary space O(KX). The full table is easy to explain, but a descending one-dimensional update preserves the needed previous-row cells.

## 9. Approach 3 — Optimal solution

### 9.1 Core insight

For each distinct power p, add all ways to form s−p from earlier powers into ways[s], processing s from X down to p.

### 9.2 Algorithm

1. Initialize ways[0]=1.
2. Generate successive positive powers with multiplication capped at X.
3. For each power traverse target sums in descending order and accumulate additions.
4. Return ways[X].

### 9.3 Data structure selection

A primitive int array stores one count for each reachable sum. Integer multiplication checks prevent overshooting the bound.

### 9.4 Pseudocode

```text
ways[0] = 1
for each feasible power p:
    for s from X down to p:
        ways[s] += ways[s-p]
return ways[X]
```

### 9.5 Algorithm visualization

Section 12 traces the reachable-sum counts after processing each square.

## 10. Optimal Java code solution

Replace the supplied `Result` class with the class below. Put its imports with the starter imports and retain the supplied driver.

```java
class Result {
    public static int powerSum(int X, int N) {
        int[] ways = new int[X + 1];
        ways[0] = 1;
        for (int base = 1; ; base++) {
            int power = boundedPower(base, N, X);
            if (power > X) {
                break;
            }
            for (int sum = X; sum >= power; sum--) {
                ways[sum] += ways[sum - power];
            }
        }
        return ways[X];
    }

    private static int boundedPower(int base, int exponent, int limit) {
        int product = 1;
        for (int i = 0; i < exponent; i++) {
            if (product > limit / base) {
                return limit + 1;
            }
            product *= base;
        }
        return product;
    }
}
```

## 11. Code walkthrough

- The cutoff prevents the multiplication from exceeding X before returning a sentinel.
- The positive bases produce strictly increasing powers, so the first oversized power ends generation.
- Descending order means an entry cannot depend on the current item twice.

## 12. Detailed dry run

### Input

```text
25
2
```

### Initial state

Feasible powers are 1, 4, 9, 16, 25. Only ways[0]=1 initially.

### Step-by-step execution

| Step | Current element/state | Operation | Updated state | Result |
|---:|---|---|---|---|
| 1 | Power 1 then 4 | Form sums 1,4,5 | ways[25] still zero | 0 |
| 2 | Power 9 | Add new sums such as 9 and 13 | ways[9]=1 | 0 |
| 3 | Power 16 | Extend old sum 9 | 9+16 reaches 25 | 1 |
| 4 | Power 25 | Extend empty subset | Add the single power 25 | 2 |

### Final output

```text
2
```

## 13. Proof of correctness

Before processing a power, ways[s] counts exactly the subsets of earlier powers with sum s. A new subset either omits p and was already counted, or includes p once and comes from an old subset of sum s−p. Since s−p<s and updates run downward, that source has not been changed for the current item. The two families are disjoint and exhaustive, preserving the invariant. At the end all eligible powers have been considered. Greater powers cannot be used in any sum of positive terms equaling X.

## 14. Time and space complexity analysis

### Time complexity

For K eligible powers, generation costs O((K+1)N). The descending loops cost O(KX) total, so O(K(X+N)).

### Space complexity

The sum table has X+1 entries and power generation uses only scalars, O(X).

### Approach comparison

| Approach | Time | Auxiliary space | Trade-off |
|---|---|---|---|
| Baseline | O(K·2ᴷ) | O(K) | Direct subset count |
| Two-dimensional subset DP | O(K(X+N)) | O(KX) | Explicitly shows both choices |
| Recommended | O(K(X+N)) | O(X) | Counts distinct-power selections without recursion |

## 15. Edge cases and boundary conditions

- X=1 has one representation for any valid N.
- A representation may consist of a single exact power.
- An impossible target returns zero.

## 16. Test cases and expected results

The fixtures below ran locally on all three Java runtimes. Input and output cells preserve line order.

| Test case | Input | Expected output | Purpose | Verification |
|---|---|---|---|---|
| TC01 | 10<br>2 | 1 | Official sample | TESTED |
| TC02 | 100<br>2 | 3 | Official sample | TESTED |
| TC03 | 100<br>3 | 1 | Official sample | TESTED |
| TC04 | 1<br>10 | 1 | Minimum target and high exponent | TESTED |
| TC05 | 2<br>2 | 0 | Impossible small sum | TESTED |
| TC06 | 16<br>2 | 1 | Distinct versus repeated square | TESTED |
| TC07 | 25<br>2 | 2 | Detailed dry run | TESTED |
| TC08 | Maximum target with the most candidate powers (generated) | 1269 | Maximum target with the most candidate powers | TESTED |

## 17. Common mistakes and interview pitfalls

- Updating from low to high inadvertently allows repeating the same base.
- Using a floating-point root can miss a boundary candidate.
- Counting different orderings overstates combinations.

## 18. Interview follow-up questions and answers

- **What if repetitions were allowed?** Update sums from low to high so the same power can be used again.
- **Can you reconstruct a representation?** Retain feasibility choices by item and sum, or run a separate backtracking pass with the DP.
- **Why is int safe for the largest count?** At most 31 candidate powers exist and a positive target has no contribution from the empty subset.

## 19. Key takeaways and revision notes

Treat each integer power as a distinct item. Descending sums enforce zero-one use.

- Time O(K(X+N)).
- Auxiliary space O(X).

## 20. References and validation status

- Official specification and Java starter. [HackerRank — The Power Sum](https://www.hackerrank.com/challenges/the-power-sum/problem)
- **VERIFIED**. The public statement and Java submission contract agree for the implemented behavior.
- **COMPILED**. JDK 17 compiled the code in Java 8 and Java 17 release modes.
- **TESTED**. 3 official sample or worked-example fixture(s), 3 additional fixture(s), the dry run and 1 stress or numeric-width fixture(s) passed on each of Java 8, 17 and 21.
- **DIFFERENTIAL_TESTED**. 100 generated comparisons passed on each JVM with seed 1729. The reference used independent include-or-skip recursion over feasible integer powers.
- HackerRank acceptance **UNVERIFIED**. No platform submission was made.
