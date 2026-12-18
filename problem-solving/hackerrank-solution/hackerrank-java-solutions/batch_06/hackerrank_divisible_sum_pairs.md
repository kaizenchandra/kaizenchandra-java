# Problem 129: Divisible Sum Pairs

## 1. Problem overview

| Attribute | Details |
|---|---|
| Problem number | 129 |
| Platform | HackerRank |
| Problem title | Divisible Sum Pairs |
| Difficulty | Easy |
| Category | Hashing |
| Primary pattern | Complement remainder frequencies |
| Secondary patterns | Modular arithmetic, streaming pair count |
| Data structures | Primitive array indexed by remainder |
| Programming language | Java |
| Java compatibility | Java 17 target, tested on Java 8, 17 and 21 |
| Optimal time complexity | O(n+k) |
| Auxiliary space complexity | O(k) |
| Problem URL | [Official challenge](https://www.hackerrank.com/challenges/divisible-sum-pairs/problem) |
| Verification status | Verified |

## 2. Problem statement

Count index pairs i<j whose values have a sum divisible by k. Equal values at separate indices still give distinct candidate pairs.

## 3. Constraints

There are 2–100 values from 1 through 100 and 1≤k≤100. At most C(100,2)=4,950 pairs fit comfortably in int.

## 4. Input and output format

### Input format

Read n and k, followed by n positive integers.

### Output format

Return the qualifying pair count as int.

### Function signature

```java
public static int divisibleSumPairs(int n, int k, List<Integer> ar)
```

### Sample input

Official sample.

```text
6 3
1 3 2 6 1 2
```

### Sample output

```text
5
```

### Sample explanation

For [1,3,2,6,1,2] and k=3, four pairs match a remainder-one index with a remainder-two index. The two multiples of three give one more pair.

## 5. Interview explanation

A pair qualifies based only on its remainders modulo k. While scanning, I keep a small frequency table for the remainders I have already seen. When a value has remainder r, the only compatible remainder is (k minus r) modulo k. I add the number of earlier elements with that remainder, then record the current value. The order guarantees that the current index cannot pair with itself and each pair is counted only when its second index arrives. This handles remainder zero and k divided by two without separate branches. At the published limits the table has at most one hundred entries, and total work is linear in the number of values plus the table initialization. A divisor of one is a good boundary check: every earlier index belongs to the single residue bucket and therefore qualifies.

## 6. Algorithmic intuition and pattern recognition

Replacing integers by their remainders reduces divisibility of a sum to a one-bucket lookup.

## 7. Approach 1 — Brute-force solution

### Intuition

Test every pair by computing its sum modulo k.

### Algorithm

1. Choose each first index.
2. Visit all later indices.
3. Count the pair if the sum has remainder zero.

### Pseudocode

```text
for i < j:
    if (ar[i]+ar[j]) mod k == 0: count++
```

### Complexity

Time O(n²). Auxiliary space O(1).

### Limitations

Quadratic work is acceptable at the stated small n, but the remainder approach generalizes better.

## 8. Approach 2 — Improved solution

Count every remainder first, multiply complementary bucket sizes and use combinations within self-complementary buckets.

Time O(n+k). Auxiliary space O(k). The frequency-first form needs a separate step to avoid processing complementary groups twice. The streaming form counts pairs by arrival order.

## 9. Approach 3 — Optimal solution

### 9.1 Core insight

For a new remainder r, only prior occurrences of (k−r)%k can form qualifying pairs.

### 9.2 Algorithm

1. Allocate k counters initialized to zero.
2. Reduce the current value modulo k.
3. Add the number of prior matches before storing the current remainder.
4. Return the accumulated pair count.

### 9.3 Data structure selection

The direct-address table covers all possible remainders without hashing overhead.

### 9.4 Pseudocode

```text
for value in array:
    r = value mod k
    pairs += frequency[(k-r) mod k]
    frequency[r]++
```

### 9.5 Algorithm visualization

Section 12 traces the count added by each new element, including a self-complementary remainder.

## 10. Optimal Java code solution

Replace the supplied `Result` class with the class below. Put its imports with the starter imports and retain the supplied driver.

```java
import java.util.*;

class Result {
    public static int divisibleSumPairs(int n, int k, List<Integer> ar) {
        int[] frequency = new int[k];
        int pairs = 0;
        for (int value : ar) {
            int remainder = value % k;
            pairs += frequency[(k - remainder) % k];
            frequency[remainder]++;
        }
        return pairs;
    }
}
```

## 11. Code walkthrough

- The outer loop processes the supplied list sequentially.
- The final remainder operation maps complement k back to bucket zero.
- Updating after the lookup handles equal-remainder pairs naturally.

## 12. Detailed dry run

### Input

```text
5 4
1 3 2 6 4
```

### Initial state

All four remainder frequencies are zero.

### Step-by-step execution

| Step | Current element/state | Operation | Updated state | Result |
|---:|---|---|---|---|
| 1 | 1, r=1 | Look up 3 | Seen 1 | 0 |
| 2 | 3, r=3 | Look up 1 | Seen 1,3 | 1 |
| 3 | 2, r=2 | Look up 2 | First 2 stored | 1 |
| 4 | 6, r=2 | Look up 2 | Second 2 stored | 2 |
| 5 | 4, r=0 | Look up 0 | First 0 stored | 2 |

### Final output

```text
2
```

## 13. Proof of correctness

The frequency table before index j counts exactly the previous indices by remainder. A previous value qualifies if and only if its remainder is the computed complement. The added count therefore covers exactly all qualifying pairs ending at j. Induction over j gives the complete count without duplicates.

## 14. Time and space complexity analysis

### Time complexity

Initializing k buckets is O(k). One processing step per element is O(1), so total time is O(n+k).

### Space complexity

The frequency table uses O(k) auxiliary integers.

### Approach comparison

| Approach | Time | Auxiliary space | Trade-off |
|---|---|---|---|
| Baseline | O(n²) | O(1) | Simple at the published n limit |
| Offline bucket products | O(n+k) | O(k) | Useful when only the histogram is available |
| Recommended | O(n+k) | O(k) | Single-pass exact pair counting |

## 15. Edge cases and boundary conditions

- For k=1 all index pairs qualify.
- Repeated values can contribute many distinct pairs.
- Remainder zero pairs only with earlier zeroes.

## 16. Test cases and expected results

The fixtures below ran locally on all three Java runtimes. Input and output cells preserve line order.

| Test case | Input | Expected output | Purpose | Verification |
|---|---|---|---|---|
| TC01 | 6 3<br>1 3 2 6 1 2 | 5 | Official sample | TESTED |
| TC02 | 2 4<br>1 2 | 0 | Minimum length, no match | TESTED |
| TC03 | 4 1<br>1 2 3 4 | 6 | All pairs qualify | TESTED |
| TC04 | 4 4<br>4 8 2 6 | 2 | Two self-complementary buckets | TESTED |
| TC05 | 5 4<br>1 3 2 6 4 | 2 | Detailed dry run | TESTED |
| TC06 | Maximum count with divisor one (generated) | 4950 | Maximum count with divisor one | TESTED |

## 17. Common mistakes and interview pitfalls

- Inserting before looking up the complement can count a value against itself.
- Omitting the final modulo can index k when r=0.
- Adding each residue product twice counts ordered rather than unordered pairs.

## 18. Interview follow-up questions and answers

- **What if values could be negative?** Normalize remainders with Math.floorMod.
- **How would you support very large k?** Store only seen remainders in a hash map.
- **What if n were much larger?** Use long for the answer because the pair count grows quadratically.

## 19. Key takeaways and revision notes

Count compatible earlier remainders while scanning, then add the current index to the frequency table.

- Time O(n+k).
- Auxiliary space O(k).

## 20. References and validation status

- Official specification and Java starter. [HackerRank — Divisible Sum Pairs](https://www.hackerrank.com/challenges/divisible-sum-pairs/problem)
- **VERIFIED**. The public statement and Java submission contract agree for the implemented behavior.
- **COMPILED**. JDK 17 compiled the code in Java 8 and Java 17 release modes.
- **TESTED**. 1 official sample or worked-example fixture(s), 3 additional fixture(s), the dry run and 1 stress or numeric-width fixture(s) passed on each of Java 8, 17 and 21.
- **DIFFERENTIAL_TESTED**. 100 generated comparisons passed on each JVM with seed 1729. The reference used enumeration and modulus evaluation of every pair.
- HackerRank acceptance **UNVERIFIED**. No platform submission was made.
