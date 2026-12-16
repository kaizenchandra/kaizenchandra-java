# Problem 72: Time Complexity: Primality

## 1. Problem overview

| Attribute | Details |
|---|---|
| Problem number | 72 |
| Platform | HackerRank |
| Problem title | Time Complexity: Primality |
| Difficulty | Medium |
| Category | Mathematics |
| Primary pattern | Square-root trial division |
| Secondary patterns | 6k±1 candidate wheel |
| Data structures | Integer counters |
| Programming language | Java |
| Java compatibility | Java 17 target. Executed locally on Java 8, 17, and 21. |
| Optimal time complexity | O(√n) |
| Auxiliary space complexity | O(1) |
| Problem URL | [Official HackerRank challenge](https://www.hackerrank.com/challenges/ctci-big-o/problem) |
| Verification status | Verified |

## 2. Problem statement

Classify each supplied integer as prime or not prime. Primes are greater than one and have no proper positive divisors.

## 3. Constraints

- 1 ≤ p ≤ 30.
- 1 ≤ n ≤ 2,000,000,000.

If a composite has a factor above the square root, its paired factor lies below it. Cast before squaring to avoid relying on an int boundary.

## 4. Input and output format

### Input format

Read p, then p integers, one per line.

### Output format

Return Prime or Not prime with exactly that capitalization.

### Function signature

```java
public static String primality(int n)
```

### Sample input

The first official sample is shown below.

```text
3
12
5
7
```

### Sample output

```text
Not prime
Prime
Prime
```

### Sample explanation

12 is divisible by 2 and 3. Values 5 and 7 have no proper factor.

## 5. Interview explanation

I only need to test possible divisors up to the square root because any nontrivial factorization has a smaller factor at or below that boundary. I handle one and the primes two and three first, and reject remaining multiples of either. Every integer coprime to six is one or five modulo six. So I check the two candidates around each multiple of six until the smaller one passes the square-root bound. I use long in the loop condition to avoid overflow. That is deterministic, uses constant extra space, and fits this challenge because there are only thirty queries even at the largest input size. A perfect square lands exactly on the loop boundary, so I include that candidate in the divisor tests.

## 6. Algorithmic intuition and pattern recognition

Number-theoretic filters can skip candidates but must preserve all possible prime divisors. The 6k±1 wheel is a filter, not itself a primality test.

## 7. Approach 1 — Brute-force solution

### Intuition

Test all divisors from two through n−1.

### Algorithm

1. Reject inputs below two.
2. Scan all proper possible divisors.
3. Report prime if no divisor was found.

### Pseudocode

```text
for d from 2 to n−1: if n mod d == 0: return Not prime
```

### Complexity

- Time O(n).
- Auxiliary space O(1).

### Limitations

The test repeats candidates far above the smallest factor bound.

## 8. Approach 2 — Improved solution

Trial division through √n gives O(√n) time. Checking only odd divisors after testing 2 reduces effort further. Checking 6k±1 also skips multiples of 3.

## 9. Approach 3 — Optimal solution

### 9.1 Core insight

Every composite has a prime factor at most √n, and prime factors above 3 are 1 or 5 modulo 6.

### 9.2 Algorithm

1. Handle n≤3.
2. Reject divisibility by 2 or 3.
3. Test pairs 5 and 7, 11 and 13, and so on with a wide squared limit.
4. Return Prime after the loop.

### 9.3 Data structure selection

Only the input and a trial divisor need to be retained.

### 9.4 Pseudocode

```text
if n <= 3: handle directly
if divisible by 2 or 3: reject
for d=5,11,... while d*d <= n:
    reject if divisible by d or d+2
return Prime
```

### 9.5 Algorithm visualization

The problem-specific trace in section 12 shows the state transitions.

## 10. Optimal Java code solution

Replace the supplied Result class and keep the driver. Put any imports above the class. 

```java
class Result {
    public static String primality(int n) {
        if (n <= 3) {
            return n >= 2 ? "Prime" : "Not prime";
        }
        if (n % 2 == 0 || n % 3 == 0) {
            return "Not prime";
        }
        for (int divisor = 5; (long) divisor * divisor <= n; divisor += 6) {
            if (n % divisor == 0 || n % (divisor + 2) == 0) {
                return "Not prime";
            }
        }
        return "Prime";
    }
}
```

## 11. Code walkthrough

The loop condition uses a long product and includes exact squares. The paired larger candidate may be slightly beyond the root and cannot falsely reject a prime because it is still smaller than n whenever the loop runs.

## 12. Detailed dry run

### Input

```text
3
49
97
121
```

### Initial state

All three inputs pass the tests for divisibility by 2 and 3.

### Step-by-step execution

| Value | Candidates tested | Result |
|---|---|---|
| 49 | 5 and 7; 7 divides | Not prime |
| 97 | 5 and 7; next 11 exceeds sqrt | Prime |
| 121 | 5,7,11; 11 divides | Not prime |

### Final output

```text
Not prime
Prime
Not prime
```

## 13. Proof of correctness

If n is composite, one of its prime factors is ≤√n. The initial checks exhaust factors 2 and 3, and a larger prime factor must be 1 or 5 modulo 6, which the loop tests through the bound. Thus any composite is rejected. If a tested divisor divides n, it is a proper divisor and the input is correctly rejected. Remaining n greater than one are prime.

## 14. Time and space complexity analysis

n is the magnitude of a single candidate and p the number of queries.

### Time complexity

Prime or hard semiprime inputs can require Θ(√n) candidate checks. A small factor can terminate in constant time.

### Space complexity

The method allocates no divisor list.

### Approach comparison

| Approach | Time | Auxiliary space | Advantages | Limitations |
|---|---|---|---|---|
| Baseline | O(n) | O(1) | Direct correctness reference | The test repeats candidates far above the smallest factor bound. |
| Plain square-root division | O(√n) | O(1) | Straightforward factor bound | More divisor checks |
| Recommended | O(√n) | O(1) | Every composite has a prime factor at most √n, and prime factors above 3 are 1 or 5 modulo 6. | Uses the verified input contract |

## 15. Edge cases and boundary conditions

- 1 is not prime.
- Both 2 and 3 are prime despite divisibility by themselves.
- A perfect square needs an inclusive divisor bound.

## 16. Test cases and expected results

Slashes in test inputs and outputs separate lines. Additional expected results were independently derived and then compared through the Java driver.

| Test | Input | Expected output | Purpose | Verification |
|---|---|---|---|---|
| TC01 | `3 / 12 / 5 / 7` | `Not prime / Prime / Prime` | Official sample 1 | TESTED |
| TC02 | `1 / 1` | `Not prime` | One | TESTED |
| TC03 | `2 / 2 / 3` | `Prime / Prime` | Smallest primes | TESTED |
| TC04 | `1 / 2000000000` | `Not prime` | Near-bound reported composite | TESTED |
| TC05 | `1 / 49` | `Not prime` | Perfect square at loop boundary | TESTED |

## 17. Common mistakes and interview pitfalls

- Check the small primes before rejecting multiples.
- Do not stop before the square root.
- Avoid overflow in a generalized square comparison.

## 18. Interview follow-up questions and answers

- What if there were millions of small-range queries? Precompute a sieve up to the upper bound, or sieve the primes up to √max and reuse them.
- Is every 6k±1 integer prime? No, the rule only filters candidates.
- What if the range reached signed long? Use a suitable deterministic Miller–Rabin witness set and safe modular multiplication.

## 19. Key takeaways and revision notes

Handle 2 and 3, then test 6k±1 through the square root. Time O(√n), extra space O(1).

## 20. References and validation status

- Specification **VERIFIED**. The canonical challenge page supplies the problem statement, difficulty, constraints, examples, and Java starter. [Official HackerRank challenge](https://www.hackerrank.com/challenges/ctci-big-o/problem).
- Compilation **COMPILED**. JDK 17 compiled Java 8 and Java 17 builds, which ran locally on Java 8, 17, and 21.
- Samples and additional cases **TESTED**. 1 official sample sets, 4 additional cases, the dry run, and 0 separate stress cases passed.
- Differential testing **DIFFERENTIAL_TESTED**. 100 generated comparisons passed with seed 1729. Reference method — Test every integer divisor up to the integer square root.
- HackerRank submission **UNVERIFIED**. No submission was made.
