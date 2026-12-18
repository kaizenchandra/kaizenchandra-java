# Problem 134: Non-Divisible Subset

## 1. Problem overview

| Attribute | Details |
|---|---|
| Problem number | 134 |
| Platform | HackerRank |
| Problem title | Non-Divisible Subset |
| Difficulty | Medium |
| Category | Greedy |
| Primary pattern | Independent complementary remainder choices |
| Secondary patterns | Counting, modular arithmetic |
| Data structures | Remainder frequency array |
| Programming language | Java |
| Java compatibility | Java 17 target, tested on Java 8, 17 and 21 |
| Optimal time complexity | O(n+k) |
| Auxiliary space complexity | O(k) |
| Problem URL | [Official challenge](https://www.hackerrank.com/challenges/non-divisible-subset/problem) |
| Verification status | Verified |

## 2. Problem statement

Select as many of the distinct values as possible while ensuring that no sum of two different chosen elements is divisible by k.

## 3. Constraints

There are 1–100,000 positive values at most 10⁹, with 1≤k≤100. All input values are distinct, but many can share the same remainder.

## 4. Input and output format

### Input format

Read n and k followed by n integers.

### Output format

Return the maximum subset size as int.

### Function signature

```java
public static int nonDivisibleSubset(int k, List<Integer> s)
```

### Sample input

Official sample.

```text
4 3
1 7 2 4
```

### Sample output

```text
3
```

### Sample explanation

Modulo 3, the values 1, 7 and 4 have remainder one, and 2 has remainder two. The three remainder-one elements can all be kept.

## 5. Interview explanation

I group values by their remainder modulo k because a divisible pair can only come from complementary groups. For remainders r and k minus r that are different, choosing anything from both buckets creates a forbidden pair. Every value within either one bucket is compatible with the others in that same bucket, so I keep all of the larger group. The exceptions are remainder zero and, for an even divisor, remainder k divided by two, because those buckets conflict with themselves. I take at most one from each of those. Different complementary pairs have no interaction, which is why maximizing each group independently gives the global maximum. This needs one pass over the values and one over the divisor-sized table. I count only one representative from each unordered pair of complementary remainders so the contribution is never doubled.

## 6. Algorithmic intuition and pattern recognition

Remainder conflicts form isolated pairs of buckets, with at most two self-complementary buckets. The exclusion constraints therefore decompose into independent local decisions.

## 7. Approach 1 — Brute-force solution

### Intuition

Enumerate all subsets and check every pair for divisibility.

### Algorithm

1. Generate candidate subsets.
2. Reject any with a forbidden sum.
3. Retain the largest valid size.

### Pseudocode

```text
for each subset:
    if all distinct selected index pairs have nonzero sum modulo k:
        maximize size
```

### Complexity

Time O(n²·2ⁿ). Auxiliary space O(n).

### Limitations

The subset search grows exponentially.

## 8. Approach 2 — Improved solution

Group values by remainder in a hash map, visiting only populated keys.

Time O(n+U) expected. Auxiliary space O(U). U is the number of populated remainders. Hashing helps for a huge k, but the bounded range here makes an array cheaper and deterministic.

## 9. Approach 3 — Optimal solution

### 9.1 Core insight

For distinct complementary buckets choose the larger entire bucket, while each self-complementary bucket contributes at most one.

### 9.2 Algorithm

1. Count every value by its remainder modulo k.
2. Take one from remainder zero if present.
3. Visit each distinct complementary pair once and keep its larger count.
4. When k is even, take up to one from k/2.

### 9.3 Data structure selection

The frequency array represents the counts needed for all optimal group choices. The specific values are unnecessary when returning only the subset size.

### 9.4 Pseudocode

```text
answer = min(1,count[0])
for r where 1 <= r < k-r:
    answer += max(count[r],count[k-r])
if k even: answer += min(1,count[k/2])
```

### 9.5 Algorithm visualization

Section 12 traces which buckets conflict and how they contribute to the total.

## 10. Optimal Java code solution

Replace the supplied `Result` class with the class below. Put its imports with the starter imports and retain the supplied driver.

```java
import java.util.*;

class Result {
    public static int nonDivisibleSubset(int k, List<Integer> s) {
        int[] count = new int[k];
        for (int value : s) {
            count[value % k]++;
        }
        int best = Math.min(1, count[0]);
        for (int remainder = 1; remainder < k - remainder; remainder++) {
            best += Math.max(count[remainder], count[k - remainder]);
        }
        if (k % 2 == 0) {
            best += Math.min(1, count[k / 2]);
        }
        return best;
    }
}
```

## 11. Code walkthrough

- The loop stops before k−r reaches r, preventing double counting.
- The separate zero and half-divisor logic handles within-bucket conflicts.
- The sum of chosen bucket contributions cannot exceed the number of inputs.

## 12. Detailed dry run

### Input

```text
7 4
1 5 3 7 2 6 8
```

### Initial state

The counts by remainders 0–3 are [1,2,2,2].

### Step-by-step execution

| Step | Current element/state | Operation | Updated state | Result |
|---:|---|---|---|---|
| 1 | Remainder 0 | Self-complementary, take one | Choose 8 | 1 |
| 2 | Remainders 1 and 3 | Equal counts; choose one whole bucket | For example 1 and 5 | 3 |
| 3 | Remainder 2 | Self-complementary, take only one | For example 2 | 4 |

### Final output

```text
4
```

## 13. Proof of correctness

If two remainder classes sum to k, any cross-pair conflicts. A valid subset may take members of at most one of them. If they differ, neither class conflicts internally, so the size bound max of their counts is attainable. A self-complementary class contributes at most one and can contribute one whenever nonempty. Since only classes within these disjoint groups can conflict, summing their independent maxima is achievable and optimal.

## 14. Time and space complexity analysis

### Time complexity

Count n elements in O(n) and walk a table of k residues in O(k), total O(n+k).

### Space complexity

The k counters use O(k) auxiliary space.

### Approach comparison

| Approach | Time | Auxiliary space | Trade-off |
|---|---|---|---|
| Baseline | O(n²·2ⁿ) | O(n) | Small-case exhaustive validator |
| Sparse remainder map | O(n+U) expected | O(U) | Useful when k is much larger than n |
| Recommended | O(n+k) | O(k) | Direct optimal choices over independent groups |

## 15. Edge cases and boundary conditions

- When k=1 no valid subset can have two elements.
- Equal-sized complementary buckets can be resolved either way.
- Even k has the extra self-complementary remainder k/2.

## 16. Test cases and expected results

The fixtures below ran locally on all three Java runtimes. Input and output cells preserve line order.

| Test case | Input | Expected output | Purpose | Verification |
|---|---|---|---|---|
| TC01 | 4 3<br>1 7 2 4 | 3 | Official sample | TESTED |
| TC02 | 3 1<br>1 2 3 | 1 | Divisor one | TESTED |
| TC03 | 3 6<br>3 9 15 | 1 | All in half-divisor bucket | TESTED |
| TC04 | 5 4<br>1 5 9 3 4 | 4 | One side clearly larger | TESTED |
| TC05 | 7 4<br>1 5 3 7 2 6 8 | 4 | Detailed dry run | TESTED |
| TC06 | Every remainder appears 1000 times (generated) | 49002 | Every remainder appears 1000 times | TESTED |

## 17. Common mistakes and interview pitfalls

- Keeping all zeros permits pairs whose sum is a multiple of k.
- Choosing the larger group twice doubles the same contribution.
- A greedy scan of original values can prefer the smaller complementary bucket.

## 18. Interview follow-up questions and answers

- **How do you output a concrete subset?** Record which side of each group wins, then scan the input again selecting its values.
- **What if negatives were valid?** Use Math.floorMod before indexing the remainder table.
- **Would distinctness matter if selecting by index?** No. Multiplicity in a residue still has the same conflict rules.

## 19. Key takeaways and revision notes

Pair complementary residue classes and cap self-complementary classes at one.

- Time O(n+k).
- Auxiliary space O(k).

## 20. References and validation status

- Official specification and Java starter. [HackerRank — Non-Divisible Subset](https://www.hackerrank.com/challenges/non-divisible-subset/problem)
- **VERIFIED**. The public statement and Java submission contract agree for the implemented behavior.
- **COMPILED**. JDK 17 compiled the code in Java 8 and Java 17 release modes.
- **TESTED**. 1 official sample or worked-example fixture(s), 3 additional fixture(s), the dry run and 1 stress or numeric-width fixture(s) passed on each of Java 8, 17 and 21.
- **DIFFERENTIAL_TESTED**. 100 generated comparisons passed on each JVM with seed 1729. The reference used exhaustive subset checks over all pairs of selected indices.
- HackerRank acceptance **UNVERIFIED**. No platform submission was made.
