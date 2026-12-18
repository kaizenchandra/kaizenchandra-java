# Problem 170: Prime XOR

## 1. Problem overview

| Attribute | Details |
|---|---|
| Problem number | 170 |
| Platform | HackerRank |
| Problem title | Prime XOR |
| Difficulty | Medium |
| Category | Dynamic programming |
| Primary pattern | XOR distribution by multiplicity parity |
| Secondary patterns | Grouped multiset DP, prime sieve |
| Data structures | Frequency table and two XOR count arrays |
| Programming language | Java |
| Java compatibility | Java 17 target, tested on Java 8, 17 and 21 |
| Optimal time complexity | O(n+U+DS+S log log S) |
| Auxiliary space complexity | O(U+S) |
| Problem URL | [Official challenge](https://www.hackerrank.com/challenges/prime-xor/problem) |
| Verification status | Verified |

## 2. Problem statement

Choose a multiset from the input by picking zero or more copies of each available value. Count distinct multiplicity selections whose total XOR is prime, modulo 1,000,000,007. Copies with the same value are indistinguishable.

## 3. Constraints

There are 1–10 queries with at most 100,000 entries each. Values are 3500–4500, so XOR has at most 13 bits. Multiplicity counts differ from counts of index subsets.

## 4. Input and output format

### Input format

Read q, then n and n values for each query.

### Output format

Return one modular count of prime-XOR multisets as int.

### Function signature

```java
public static int primeXor(List<Integer> a)
```

### Sample input

Official sample.

```text
1
3
3511 3671 4153
```

### Sample output

```text
4
```

### Sample explanation

For 3511, 3671 and 4153 there are four selections yielding prime XOR values.

## 5. Interview explanation

Equal elements only change XOR when chosen an odd number of times. For a value with frequency c, there are floor of c over two plus one possible even multiplicities, including zero, and floor of c plus one over two odd multiplicities. These are counts of multiplicity choices, not binomial coefficients, because equal copies are indistinguishable. I keep a distribution of XORs over the groups already processed. For each target XOR, even choices keep its predecessor at the same XOR and odd choices come from target xor value. I update into a fresh buffer and reduce modulo the required modulus. Since all values fit thirteen bits, the state space is only 8192, and a sieve tells me which final buckets to add.

## 6. Algorithmic intuition and pattern recognition

Group identical values before DP. All feasible multiplicities fall into just two equivalence classes for XOR, and each class has a simple counting weight.

## 7. Approach 1 — Brute-force solution

### Intuition

Enumerate every legal multiplicity vector and test its XOR for primality.

### Algorithm

1. Group identical values and obtain frequencies.
2. For each value choose a count between zero and its frequency.
3. Compute each XOR and count prime outcomes.

### Pseudocode

```text
for multiplicity vector drawn from 0..frequency[value]:
    xor all values whose chosen multiplicity is odd
    if prime: count++
```

### Complexity

Time O(D·product(cᵢ+1)) plus primality checks. Auxiliary space O(D).

### Limitations

The number of distinct selection vectors can be exponential in the distinct value count D.

## 8. Approach 2 — Improved solution

Use XOR DP by group but loop over every permitted multiplicity for each current state.

Time O(nS+U+S log log S). Auxiliary space O(U+S). State aggregation eliminates exponential combinations, but all even or odd multiplicities make the same transition. Weighting the transitions avoids repeated work.

## 9. Approach 3 — Optimal solution

### 9.1 Core insight

For each distinct value, update every target XOR using the weighted sum of the old same-XOR and toggled-XOR states.

### 9.2 Algorithm

1. Count input frequencies and initialize one way to obtain XOR zero.
2. For each populated value compute its even and odd multiplicity counts.
3. Fill a fresh XOR buffer with the weighted transition and swap buffers.
4. Sum final counts at prime XORs using the sieve.

### 9.3 Data structure selection

The value range supports direct frequency indexing. An XOR value indexes one of 8192 states. Two arrays keep the old stage separate from the current stage.

### 9.4 Pseudocode

```text
ways[0]=1
for value with count c>0:
    even=c div 2 + 1
    odd=(c+1) div 2
    for xor in all states:
        next[xor] = (even*ways[xor] + odd*ways[xor XOR value]) mod M
    swap buffers
return sum ways[p] for prime p, modulo M
```

### 9.5 Algorithm visualization

Section 12 traces how multiplicity parity changes the distributions in a small example.

## 10. Optimal Java code solution

Replace the supplied `Result` class with the class below. Put its imports with the starter imports and retain the supplied driver.

```java
import java.util.*;

class Result {
    private static final int LOW = 3500;
    private static final int HIGH = 4500;
    private static final int STATES = 1 << 13;
    private static final long MOD = 1_000_000_007L;
    private static final boolean[] PRIME = sieve();

    public static int primeXor(List<Integer> a) {
        int[] frequency = new int[HIGH - LOW + 1];
        for (int value : a) {
            frequency[value - LOW]++;
        }
        long[] ways = new long[STATES];
        long[] next = new long[STATES];
        ways[0] = 1;
        for (int value = LOW; value <= HIGH; value++) {
            int count = frequency[value - LOW];
            if (count == 0) {
                continue;
            }
            int even = count / 2 + 1;
            int odd = (count + 1) / 2;
            for (int xor = 0; xor < STATES; xor++) {
                next[xor] = (ways[xor] * even + ways[xor ^ value] * odd) % MOD;
            }
            long[] swap = ways;
            ways = next;
            next = swap;
        }

        long answer = 0;
        for (int xor = 2; xor < STATES; xor++) {
            if (PRIME[xor]) {
                answer += ways[xor];
            }
        }
        return (int) (answer % MOD);
    }

    private static boolean[] sieve() {
        boolean[] prime = new boolean[STATES];
        Arrays.fill(prime, 2, STATES, true);
        for (int p = 2; p * p < STATES; p++) {
            if (prime[p]) {
                for (int value = p * p; value < STATES; value += p) {
                    prime[value] = false;
                }
            }
        }
        return prime;
    }
}
```

## 11. Code walkthrough

- Every slot of the next buffer is overwritten before it is reused.
- Products use long; with counts up to n they fit safely before modulo reduction.
- The sieve excludes zero and one, so the empty selection never contributes.

## 12. Detailed dry run

### Input

```text
1
3
3511 3511 3671
```

### Initial state

The only preliminary selection is empty, giving XOR zero with count one.

### Step-by-step execution

| Step | Current element/state | Operation | Updated state | Result |
|---:|---|---|---|---|
| 1 | Process 3511×2 | Even multiplicities 0,2; odd 1 | XOR 0:2, 3511:1 | Keep distribution |
| 2 | Process 3671×1 | Even 0; odd 1 | XOR 0:2, 3511:1, 3671:2, 992:1 | Distribution complete |
| 3 | Prime total | 3511 and 3671 are prime | 1+2 | 3 |

### Final output

```text
3
```

## 13. Proof of correctness

A multiset selection is uniquely determined by one multiplicity per distinct value. For a group of c copies, choosing an even count leaves XOR unchanged and an odd count toggles the bits of that value. There are exactly the given numbers of allowable counts of each parity. For any final XOR z at this stage, every valid multiset extends either an old XOR z with an even choice or an old XOR z xor value with an odd choice, disjointly. Induction yields the exact distribution modulo M. Summing prime buckets returns precisely the desired count.

## 14. Time and space complexity analysis

### Time complexity

For n values, U=1001 possible input values, D populated values and S=8192 XOR states, counting and scanning cost O(n+U), DP O(DS), and the once-per-class sieve O(S log log S).

### Space complexity

Sieve and distributions take O(S), frequencies O(U), total O(U+S), separate from input.

### Approach comparison

| Approach | Time | Auxiliary space | Trade-off |
|---|---|---|---|
| Baseline | O(D·product(cᵢ+1)) plus primality checks | O(D) | Direct multiset oracle for tiny inputs |
| Uncompressed multiplicity DP | O(nS+U+S log log S) | O(U+S) | Useful when multiplicity has more behavior classes |
| Recommended | O(n+U+DS+S log log S) | O(U+S) | Two transitions per XOR state regardless of duplicates |

## 15. Edge cases and boundary conditions

- Repeated copies count by chosen quantity, not by which input position supplied them.
- The empty multiset yields XOR zero and is never counted.
- The XOR of two values may exceed either one, so it needs the full 13-bit state space.

## 16. Test cases and expected results

The fixtures below ran locally on all three Java runtimes. Input and output cells preserve line order.

| Test case | Input | Expected output | Purpose | Verification |
|---|---|---|---|---|
| TC01 | 1   <br>3   <br>3511 3671 4153 | 4 | Official sample | TESTED |
| TC02 | 1<br>1<br>3511 | 1 | One prime value | TESTED |
| TC03 | 1<br>2<br>3511 3511 | 1 | Two repeated prime values | TESTED |
| TC04 | 1<br>2<br>3500 3500 | 0 | Only composite XORs | TESTED |
| TC05 | 1<br>3<br>3511 3511 3671 | 3 | Detailed dry run | TESTED |
| TC06 | Maximum multiplicity, odd picks of prime 3511 (generated) | 50000 | Maximum multiplicity, odd picks of prime 3511 | TESTED |

## 17. Common mistakes and interview pitfalls

- Using binomial coefficients counts index subsets rather than unique multisets.
- Updating the same array in place can use the same value group twice.
- Sieve coverage must include possible XOR results above 4500.

## 18. Interview follow-up questions and answers

- **How would you count index subsets instead?** Replace multiplicity-choice weights by sums of binomial coefficients over even and odd sizes.
- **Could this support many independent queries efficiently?** Reuse the fixed prime sieve, and only process populated value groups for each query.
- **Why can exact arithmetic be replaced by residues?** Every recurrence uses integer additions and multiplications, which preserve congruence modulo M.

## 19. Key takeaways and revision notes

Group duplicate values, count even and odd multiplicity options, then update the XOR distribution once per group.

- Time O(n+U+DS+S log log S).
- Auxiliary space O(U+S).

## 20. References and validation status

- Official specification and Java starter. [HackerRank — Prime XOR](https://www.hackerrank.com/challenges/prime-xor/problem)
- **VERIFIED**. The public statement and Java submission contract agree for the implemented behavior.
- **COMPILED**. JDK 17 compiled the code in Java 8 and Java 17 release modes.
- **TESTED**. 1 official sample or worked-example fixture(s), 3 additional fixture(s), the dry run and 1 stress or numeric-width fixture(s) passed on each of Java 8, 17 and 21.
- **DIFFERENTIAL_TESTED**. 100 generated comparisons passed on each JVM with seed 1729. The reference used exhaustive multiplicity enumeration with trial-division primality checks.
- HackerRank acceptance **UNVERIFIED**. No platform submission was made.
