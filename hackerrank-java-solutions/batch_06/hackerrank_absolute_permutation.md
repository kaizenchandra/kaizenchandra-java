# Problem 138: Absolute Permutation

## 1. Problem overview

| Attribute | Details |
|---|---|
| Problem number | 138 |
| Platform | HackerRank |
| Problem title | Absolute Permutation |
| Difficulty | Medium |
| Category | Greedy |
| Primary pattern | Forced adjacent block swaps |
| Secondary patterns | Permutation feasibility, path matching |
| Data structures | Output list, block index |
| Programming language | Java |
| Java compatibility | Java 17 target, tested on Java 8, 17 and 21 |
| Optimal time complexity | O(n) |
| Auxiliary space complexity | O(1) |
| Problem URL | [Official challenge](https://www.hackerrank.com/challenges/absolute-permutation/problem) |
| Verification status | Verified |

## 2. Problem statement

Construct the lexicographically smallest permutation p of 1 through n satisfying |p[i]−i|=k at every one-based position i. Return a single value −1 when none exists.

## 3. Constraints

There are 1–10 test cases, 1–100,000 positions and 0≤k<n. The output itself can have n entries.

## 4. Input and output format

### Input format

Read t and then one pair n k per case.

### Output format

Return the permutation or the one-element list [-1]. The driver writes one space-separated line for each case.

### Function signature

```java
public static List<Integer> absolutePermutation(int n, int k)
```

### Sample input

Official sample.

```text
3
2 1
3 0
3 2
```

### Sample output

```text
2 1
1 2 3
-1
```

### Sample explanation

The case n=2,k=1 swaps the only two positions. For k=0 the identity is required. For n=3,k=2, position 2 has no possible value.

## 5. Interview explanation

For k zero the identity is the only choice. For a positive k, I view the positions of each residue modulo k as a chain where a position can only receive the number from one of its two neighbors. The first element in every chain has only one neighbor, and its own number can only be placed at that neighbor. That forces the first pair to swap. Removing that pair leaves another chain with the same rule, so each chain has to have even length. Across 1 through n, the chain lengths differ by at most one. They can all be even only when they are equal and n is divisible by twice k. Then I alternate adding and subtracting k in blocks of k elements. The constraints force the result, so it is also lexicographically smallest.

## 6. Algorithmic intuition and pattern recognition

Positions and values stay in the same residue class. On each chain, endpoints force a matching, and the parity of the chain decides feasibility.

## 7. Approach 1 — Brute-force solution

### Intuition

Enumerate permutations and test their absolute differences.

### Algorithm

1. Generate permutations of 1 through n in lexicographic order.
2. Check every index.
3. Return the first valid permutation or −1.

### Pseudocode

```text
for p in lexicographic permutations:
    if every |p[i]-i| equals k: return p
return [-1]
```

### Complexity

Time O(n·n!). Auxiliary space O(n).

### Limitations

Even low double-digit n makes enumeration unrealistic.

## 8. Approach 2 — Improved solution

Build each residue chain explicitly, match neighboring entries and reject any odd-length chain.

Time O(n). Auxiliary space O(n) if storing chains. This directly models the proof, but the equal-chain condition lets the code generate the sequence without storing the chains.

## 9. Approach 3 — Optimal solution

### 9.1 Core insight

When positive k is feasible, each consecutive pair of k-sized blocks swaps corresponding positions.

### 9.2 Algorithm

1. If k=0 output the identity.
2. Otherwise reject unless n is divisible by 2k.
3. For zero-based index i, add k to i+1 inside even blocks and subtract k inside odd blocks.

### 9.3 Data structure selection

The output ArrayList is sized up front. The block number uses integer division by k.

### 9.4 Pseudocode

```text
if k > 0 and n mod (2*k) != 0: return [-1]
for i from 0 to n-1:
    emit (i+1)+k for k==0 or even i div k, otherwise (i+1)-k
```

### 9.5 Algorithm visualization

Section 12 traces the two neighboring block swaps.

## 10. Optimal Java code solution

Replace the supplied `Result` class with the class below. Put its imports with the starter imports and retain the supplied driver.

```java
import java.util.*;

class Result {
    public static List<Integer> absolutePermutation(int n, int k) {
        if (k != 0 && n % (2 * k) != 0) {
            return Collections.singletonList(-1);
        }
        List<Integer> answer = new ArrayList<>(n);
        for (int index = 0; index < n; index++) {
            int position = index + 1;
            if (k == 0 || (index / k) % 2 == 0) {
                answer.add(position + k);
            } else {
                answer.add(position - k);
            }
        }
        return answer;
    }
}
```

## 11. Code walkthrough

- The modulo check guards the final block from being truncated.
- The k==0 short-circuit avoids dividing by zero and emits i+1.
- The zero-based loop gets the exact block transitions at multiples of k.

## 12. Detailed dry run

### Input

```text
1
8 2
```

### Initial state

Eight is divisible by 4. There are four blocks of length two.

### Step-by-step execution

| Step | Current element/state | Operation | Updated state | Result |
|---:|---|---|---|---|
| 1 | Positions 1,2 | Add 2 | Emit 3,4 | 3 4 |
| 2 | Positions 3,4 | Subtract 2 | Emit 1,2 | 3 4 1 2 |
| 3 | Positions 5,6 | Add 2 | Emit 7,8 | 3 4 1 2 7 8 |
| 4 | Positions 7,8 | Subtract 2 | Emit 5,6 | Complete |

### Final output

```text
3 4 1 2 7 8 5 6
```

## 13. Proof of correctness

For each residue chain with k>0, its first position can only receive the second value, and the first value can only occupy the second position. Thus the first pair is forced. Inductively all neighbors are paired, and odd-length chains are impossible. The k chain lengths are floor(n/k) and possibly ceil(n/k). If there are two distinct lengths, one is odd. When all equal, they are even exactly if n is divisible by 2k. The block construction realizes those forced pairs, so it is valid and unique. At k=0 each position is forced to itself.

## 14. Time and space complexity analysis

### Time complexity

Feasibility costs O(1) and successful output takes O(n), which is required to write n values.

### Space complexity

The output list needs O(n) space. The algorithm uses only constant additional state.

### Approach comparison

| Approach | Time | Auxiliary space | Trade-off |
|---|---|---|---|
| Baseline | O(n·n!) | O(n) | Useful for exact lexicographic testing |
| Explicit chain pairing | O(n) | O(n) if storing chains | Represents residue paths directly |
| Recommended | O(n) | O(1) | Constructs the unique valid result directly |

## 15. Edge cases and boundary conditions

- k=0 always yields identity.
- If n=2k, exactly one adjacent block swap is made.
- When some chain is odd, return only −1.

## 16. Test cases and expected results

The fixtures below ran locally on all three Java runtimes. Input and output cells preserve line order.

| Test case | Input | Expected output | Purpose | Verification |
|---|---|---|---|---|
| TC01 | 3<br>2 1<br>3 0<br>3 2 | 2 1<br>1 2 3<br>-1 | Official sample | TESTED |
| TC02 | 1<br>1 0 | 1 | Single identity | TESTED |
| TC03 | 1<br>6 2 | -1 | Divisible by k but not 2k | TESTED |
| TC04 | 1<br>6 3 | 4 5 6 1 2 3 | One block pair | TESTED |
| TC05 | 1<br>8 2 | 3 4 1 2 7 8 5 6 | Detailed dry run | TESTED |
| TC06 | Maximum feasible block swap (generated) | 50001 50002 50003 50004 … (588894 characters) | Maximum feasible block swap | TESTED |

## 17. Common mistakes and interview pitfalls

- Checking n%k alone misses the requirement for two blocks at a time.
- Alternating signs after every position fails for k>1.
- Mixing zero-based block indices with one-based output values shifts the result.

## 18. Interview follow-up questions and answers

- **Can there be multiple solutions?** Under this contract no, because every residue-chain endpoint forces its pair.
- **Can the permutation be streamed?** Yes after the divisibility check. The Java contract still requires a list.
- **How would allowing a displacement from a set of k values change the problem?** Positions may have more than two candidates and the forced-chain argument no longer applies.

## 19. Key takeaways and revision notes

Translate allowed offsets to chain neighbors, then use forced endpoint pairing and parity.

- Time O(n).
- Auxiliary space O(1).

## 20. References and validation status

- Official specification and Java starter. [HackerRank — Absolute Permutation](https://www.hackerrank.com/challenges/absolute-permutation/problem)
- **VERIFIED**. The public statement and Java submission contract agree for the implemented behavior.
- **COMPILED**. JDK 17 compiled the code in Java 8 and Java 17 release modes.
- **TESTED**. 1 official sample or worked-example fixture(s), 3 additional fixture(s), the dry run and 1 stress or numeric-width fixture(s) passed on each of Java 8, 17 and 21.
- **DIFFERENTIAL_TESTED**. 100 generated comparisons passed on each JVM with seed 1729. The reference used lexicographic enumeration of every permutation for small n.
- HackerRank acceptance **UNVERIFIED**. No platform submission was made.
