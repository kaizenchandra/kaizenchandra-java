# Problem 101: Waiter

## 1. Problem overview

| Attribute | Details |
|---|---|
| Problem number | 101 |
| Platform | HackerRank |
| Problem title | Waiter |
| Difficulty | Medium |
| Category | Mathematics |
| Primary pattern | Smallest-prime-factor sieve and parity |
| Secondary patterns | Stable bucketing, stack simulation |
| Data structures | Primitive factor and rank arrays, plate buckets |
| Programming language | Java |
| Java compatibility | Java 17 target, tested on Java 8, 17 and 21 |
| Optimal time complexity | O(n + V log log V) |
| Auxiliary space complexity | O(n + V) |
| Problem URL | [Official challenge](https://www.hackerrank.com/challenges/waiter/problem) |
| Verification status | Verified |

## 2. Problem statement

The input lists numbered plates from bottom to top. In round i, pop the remaining pile into two new piles according to divisibility by the i-th prime. Read the divisible pile from its top into the answer, then carry the other pile into the next round. After q rounds read the last pile from its top.

## 3. Constraints

There are 1–50,000 plates, each labeled from 2 through 10,000, and 1–1,200 rounds. The label bound makes a table indexed by value inexpensive. The direct simulation can test tens of millions of plate–prime combinations.

## 4. Input and output format

### Input format

The first line contains n and q. The second supplies n labels in bottom-to-top order.

### Output format

Return the n labels in the required result order. The supplied driver writes one value per line.

### Function signature

```java
public static List<Integer> waiter(List<Integer> number, int q)
```

### Sample input

Official sample.

```text
5 1
3 4 7 6 5
```

### Sample output

```text
4
6
3
7
5
```

### Sample explanation

The first round uses 2. Reading the divisible pile from its top produces 4, 6. The remaining pile produces 3, 7, 5.

## 5. Interview explanation

I would first simulate the two stacks to pin down the ordering. A plate leaves on its smallest prime factor, provided that prime is among the requested rounds. So I can sieve the factors once, then send each plate directly to the bucket for its departure round. I keep each bucket in input order. The first round pops the remaining pile in reverse input order and pushes its selected plates onto another stack, so the selected plates come back out in input order. Both orders flip on the next round and alternate from there. The last pile uses the parity of the actual round count. That gives me a single plate scan, a small sieve, and an output pass. If a requested prime exceeds the largest plate label, its bucket is empty, but its round still matters when I decide how to read the leftovers.

## 6. Algorithmic intuition and pattern recognition

Divisibility decides membership independently for each label. The stack operations affect relative order uniformly across the survivors, so two facts suffice for each plate: its first matching prime and the parity at departure.

## 7. Approach 1 — Brute-force solution

### Intuition

Execute each round literally with two temporary stacks.

### Algorithm

1. Generate the q primes.
2. Pop every current plate and push it to the appropriate pile.
3. Drain the divisible pile and repeat with the survivors.

### Pseudocode

```text
current = input stack
for p in first q primes:
    while current has plates: pop x and push into selected or survivors
    append pops from selected
    current = survivors
append pops from current
```

### Complexity

Time O(nq) after prime generation. Auxiliary space O(n).

### Limitations

Labels with no requested factor are tested in every round.

## 8. Approach 2 — Improved solution

Memoize a departure round for each distinct label after trial division by the generated primes.

Time O(n + Dq) after prime generation. Auxiliary space O(n + D + q). With D distinct labels this avoids repeated tests on duplicates, but each unseen label can still require many divisions.

## 9. Approach 3 — Optimal solution

### 9.1 Core insight

Each plate leaves at the round of its smallest prime factor. Within any round, the order of the output group is determined entirely by round parity.

### 9.2 Algorithm

1. Sieve the smallest factor and increasing prime ranks up to the largest label.
2. Append each input value to its factor's round bucket or the leftover bucket.
3. Read odd round buckets forward and even buckets backward.
4. Read leftovers forward for odd q and backward for even q.

### 9.3 Data structure selection

Factor and rank arrays provide direct access. A list per relevant round preserves stable input ordering and retains duplicates naturally.

### 9.4 Pseudocode

```text
for value in input:
    r = rank[smallestFactor[value]]
    append value to bucket[r if r <= q else 0]
emit nonzero buckets in round order, reversing even rounds
emit bucket[0], reversed if q is even
```

### 9.5 Algorithm visualization

Section 12 traces the three emission orders for two prime rounds and the survivors.

## 10. Optimal Java code solution

Replace the supplied `Result` class with the class below. Put its imports with the starter imports and retain the supplied driver.

```java
import java.util.*;

class Result {
    public static List<Integer> waiter(List<Integer> number, int q) {
        int maximum = 0;
        for (int value : number) {
            maximum = Math.max(maximum, value);
        }

        int[] factor = new int[maximum + 1];
        int[] primeRound = new int[maximum + 1];
        int primes = 0;
        for (int candidate = 2; candidate <= maximum; candidate++) {
            if (factor[candidate] != 0) {
                continue;
            }
            factor[candidate] = candidate;
            primeRound[candidate] = ++primes;
            if (candidate <= maximum / candidate) {
                for (int multiple = candidate * candidate; multiple <= maximum;
                        multiple += candidate) {
                    if (factor[multiple] == 0) {
                        factor[multiple] = candidate;
                    }
                }
            }
        }

        int roundsWithCandidates = Math.min(q, primes);
        List<List<Integer>> groups = new ArrayList<>(roundsWithCandidates + 1);
        for (int i = 0; i <= roundsWithCandidates; i++) {
            groups.add(new ArrayList<>());
        }
        for (int value : number) {
            int round = primeRound[factor[value]];
            groups.get(round <= roundsWithCandidates ? round : 0).add(value);
        }

        List<Integer> answer = new ArrayList<>(number.size());
        for (int round = 1; round <= roundsWithCandidates; round++) {
            append(answer, groups.get(round), (round & 1) == 1);
        }
        append(answer, groups.get(0), (q & 1) == 1);
        return answer;
    }

    private static void append(List<Integer> answer, List<Integer> group, boolean forward) {
        if (!forward) {
            Collections.reverse(group);
        }
        answer.addAll(group);
    }
}
```

## 11. Code walkthrough

- The sieve only marks a multiple if a smaller factor has yet to mark it.
- Prime ranks beyond q cannot select a plate and all such labels land in bucket zero.
- The first loop emits selected buckets, while the separate leftover step uses the original q even when the sieve stops earlier.

## 12. Detailed dry run

### Input

```text
6 2
9 2 15 4 25 21
```

### Initial state

The initial bottom-to-top order is 9, 2, 15, 4, 25, 21. The relevant primes are 2 and 3.

### Step-by-step execution

| Step | Current element/state | Operation | Updated state | Result |
|---:|---|---|---|---|
| 1 | Input classification | Assign values by factor 2, 3 or 5 | B1=[2,4], B2=[9,15,21], rest=[25] | Empty answer |
| 2 | Round 1 | Emit forward | B1 drained | 2,4 |
| 3 | Round 2 | Emit backward | B2 drained | 2,4,21,15,9 |
| 4 | Leftovers | Emit backward for even q | Rest drained | 2,4,21,15,9,25 |

### Final output

```text
2
4
21
15
9
25
```

## 13. Proof of correctness

Every composite is assigned by its least prime divisor, since that divisor marks it before larger candidates. A prime assigns itself. No earlier round can remove a plate assigned this way.

At round 1 the pop sequence is reverse input order. Pushing the selected and surviving subsequences reverses each pop subsequence. Output and next-round pops are therefore forward relative to input. Inductively that reversal happens at every round, proving the bucket directions and the final survivor direction. Prime ranks above the maximum label cannot select any valid plate, though those rounds still reverse survivors.

## 14. Time and space complexity analysis

### Time complexity

Let n be the plate count and V the largest label. The sieve costs O(V log log V) using prime-multiple marking. Classification and emissions cost O(n + V) in total, including initializing buckets. Rounds beyond the largest sieve prime contribute only their parity.

### Space complexity

The two arrays and bucket headers take O(V). Buckets hold n references separately from the returned n labels, so auxiliary space is O(n + V).

### Approach comparison

| Approach | Time | Auxiliary space | Trade-off |
|---|---|---|---|
| Baseline | O(nq) after prime generation | O(n) | Directly models physical piles |
| Memoized simulation | O(n + Dq) after prime generation | O(n + D + q) | Benefits repeated labels |
| Recommended | O(n + V log log V) | O(n + V) | Skips repeated divisibility tests |

## 15. Edge cases and boundary conditions

- A single plate appears once whether its factor is selected or remains after q.
- Equal labels contribute distinct plate occurrences to the same bucket.
- Prime ranks above the maximum label can leave empty rounds whose parity still matters.

## 16. Test cases and expected results

The fixtures below ran locally on all three Java runtimes. Input and output cells preserve line order.

| Test case | Input | Expected output | Purpose | Verification |
|---|---|---|---|---|
| TC01 | 5 1<br>3 4 7 6 5 | 4<br>6<br>3<br>7<br>5 | Official sample | TESTED |
| TC02 | 5 2<br>3 3 4 4 9 | 4<br>4<br>9<br>3<br>3 | Official sample | TESTED |
| TC03 | 1 1<br>6 | 6 | Single composite | TESTED |
| TC04 | 3 2<br>5 7 11 | 11<br>7<br>5 | Survivors reverse after an empty even round | TESTED |
| TC05 | 4 1<br>9 10 25 7 | 10<br>9<br>25<br>7 | Factor rank beyond the requested rounds | TESTED |
| TC06 | 6 2<br>9 2 15 4 25 21 | 2<br>4<br>21<br>15<br>9<br>25 | Detailed dry run | TESTED |
| TC07 | 50,000 plates and 1,200 rounds (generated) | 2… (50000 lines) | 50,000 plates and 1,200 rounds | TESTED |

## 17. Common mistakes and interview pitfalls

- Sending a composite to every matching prime duplicates it. Use its smallest prime factor only.
- Reading every bucket forward loses the stack reversal on even rounds.
- Using the number of nonempty rounds to orient leftovers ignores the reversals of empty rounds.

## 18. Interview follow-up questions and answers

- **How would you handle arbitrary 32-bit labels?** Precompute the requested primes and cache the first dividing round per distinct label.
- **Can you stop processing once every plate is selected?** Yes, when the survivor bucket is empty its orientation is irrelevant.
- **What if the input were listed top to bottom?** Reverse the source-order convention and flip the emission direction of every group.

## 19. Key takeaways and revision notes

Use factors to determine when a plate leaves and parity to determine how its group is read.

- Time O(n + V log log V).
- Auxiliary space O(n + V).

## 20. References and validation status

- Official specification and Java starter. [HackerRank — Waiter](https://www.hackerrank.com/challenges/waiter/problem)
- **VERIFIED**. The public statement and Java submission contract agree for the implemented behavior.
- **COMPILED**. JDK 17 compiled the code in Java 8 and Java 17 release modes.
- **TESTED**. 2 official sample fixture(s), 3 additional fixture(s), the dry run and 1 stress or numeric-width fixture(s) passed on each of Java 8, 17 and 21.
- **DIFFERENTIAL_TESTED**. 100 generated comparisons passed on each JVM with seed 1729. The reference used literal two-stack simulation.
- HackerRank acceptance **UNVERIFIED**. No platform submission was made.
