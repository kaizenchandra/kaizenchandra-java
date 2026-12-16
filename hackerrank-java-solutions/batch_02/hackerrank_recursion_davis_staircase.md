# Problem 45: Recursion: Davis' Staircase

## 1. Problem overview

| Attribute | Details |
|---|---|
| Problem number | 45 |
| Platform | HackerRank |
| Problem title | Recursion: Davis' Staircase |
| Difficulty | Medium |
| Category | Dynamic programming |
| Primary pattern | Memoized composition counting |
| Secondary patterns | Tribonacci recurrence |
| Data structures | Integer memo array and bounded recursion |
| Programming language | Java |
| Java compatibility | Java 17 target. Execution checked on Java 8, 17 and 21. |
| Optimal time complexity | O(n) |
| Auxiliary space complexity | O(n) |
| Problem URL | [Official HackerRank challenge](https://www.hackerrank.com/challenges/ctci-recursive-staircase/problem) |
| Verification status | Verified |

## 2. Problem statement

Count the ordered ways to climb n stairs with moves of 1, 2, or 3. Apply the challenge’s modulus 10¹⁰+7.

## 3. Constraints

- 1 ≤ s ≤ 5 staircases.
- 1 ≤ n ≤ 36. The half-score subtask limits n to 20.
- Step sizes are 1, 2, and 3.

The largest exact count in this domain is 2,082,876,103 at n=36. That is below both the modulus and Integer.MAX_VALUE. A long addition keeps the modular arithmetic explicit.

## 4. Input and output format

### Input format

Read s, then one staircase height per line.

### Output format

Return an int for each staircase. The driver writes one per line.

### Function signature


```java
public static int stepPerms(int n)
```

The first official example is shown below.

### Sample input


```text
3
1
3
7
```

### Sample output


```text
1
4
44
```

### Sample explanation

There is one route for 1 step, four for 3 steps, and 44 for 7 steps.

## 5. Interview explanation

I group ways by their final jump. Taking a last jump of one, two, or three leaves a smaller staircase, so the total is the sum of the three smaller counts. The zero-height case counts one empty continuation and a negative height contributes zero. Direct recursion repeats the same states, so I memoize the result for each remaining height. That preserves the challenge’s recursive approach while reducing the work to linear time. The modulus in the statement is ten to the tenth plus seven, which I store as long. The maximum exact count at height 36 still fits the required int return. Recursion depth is safe under that bound. For example, height three has the three sequences made using ones and twos plus a single length-three jump, giving four ways.

## 6. Algorithmic intuition and pattern recognition

Count ordered sequences by their final move. Memoization collapses recursive calls with the same remaining height into one state.

## 7. Approach 1 — Brute-force solution

### Intuition

Recursively enumerate every legal step sequence.

### Algorithm

1. Try a last step of 1, 2 or 3.
2. Recurse on the remaining height.
3. Sum successful branches.

### Pseudocode


```text
count(0) = 1; count(n < 0) = 0
count(n) = count(n-1) + count(n-2) + count(n-3)
```

### Complexity

- Time O(3ⁿ) upper bound.
- Auxiliary space O(n).

### Limitations

Repeats results for each remaining height.

## 8. Approach 2 — Improved solution

The same recurrence can be tabulated in ascending order with three states in O(n) time and O(1) space. Memoized recursion is the recommended submission here because the problem explicitly requests recursion.

## 9. Approach 3 — Optimal solution

### 9.1 Core insight

The last jump partitions every legal sequence into a disjoint 1-, 2-, or 3-step class.

### 9.2 Algorithm

1. Create a memo array for nonnegative remaining heights.
2. Return one at zero and zero at negative heights.
3. For each uncached height, compute and store the sum of the three predecessor counts modulo the specified constant.

### 9.3 Data structure selection

The memo array uses zero to indicate an uncomputed positive state. Every positive height in the verified domain has a positive answer.

### 9.4 Pseudocode


```text
ways(n):
    if n == 0: return 1
    if n < 0: return 0
    if memo[n] unset: store (ways(n-1)+ways(n-2)+ways(n-3)) mod M
    return memo[n]
```

### 9.5 Algorithm visualization

The state transitions are shown in the dry-run table in section 12.

## 10. Optimal Java code solution

Replace the starter `Result` class with this class. Keep the supplied `Solution` driver. 


```java
class Result {
    private static final long MOD = 10_000_000_007L;

    public static int stepPerms(int n) {
        return count(n, new int[n + 1]);
    }

    private static int count(int height, int[] memo) {
        if (height == 0) {
            return 1;
        }
        if (height < 0) {
            return 0;
        }
        if (memo[height] == 0) {
            long ways = (long) count(height - 1, memo)
                    + count(height - 2, memo)
                    + count(height - 3, memo);
            memo[height] = (int) (ways % MOD);
        }
        return memo[height];
    }
}
```

## 11. Code walkthrough

A per-call memo array avoids cross-case state. The first operand is long so adding the other predecessor counts is safe. Casting is justified by the verified maximum.

## 12. Detailed dry run

### Input


```text
1
6
```

### Initial state

The memo starts at zero. Base values are ways(0)=1 and ways(h)=0 for negative h.

### Step-by-step execution

| Height cached | Predecessor counts | Ways |
|---|---|---|
| 1 | 1,0,0 | 1 |
| 2 | 1,1,0 | 2 |
| 3 | 2,1,1 | 4 |
| 4 | 4,2,1 | 7 |
| 5 | 7,4,2 | 13 |
| 6 | 13,7,4 | 24 |

### Final output


```text
24
```

## 13. Proof of correctness

The empty staircase has one legal sequence, and negative height has none. Every legal sequence for positive n ends in exactly one permitted step size j. Removing that last jump gives a distinct valid sequence for n−j, and appending j reverses the operation. Thus the recurrence counts every sequence exactly once. Memoization replaces repeated evaluations by the already computed result without changing the recurrence. Reducing the sum modulo M preserves the requested residue.

## 14. Time and space complexity analysis

Let n be the requested staircase height.

### Time complexity

Every positive height through n is computed once with constant work plus memoized calls. Total time is Θ(n).

### Space complexity

The memo array and the deepest chain of decreasing recursive calls both use O(n) space, with depth at most 36 plus a base call.

### Approach comparison

| Approach | Time complexity | Auxiliary space | Advantages | Limitations |
|---|---|---|---|---|
| Baseline | O(3ⁿ) upper bound | O(n) | Mirrors the step choices | Repeats results for each remaining height. |
| Iterative rolling DP | O(n) | O(1) | Eliminates recursion and table | Changes the requested recursive technique |
| Recommended | O(n) | O(n) | Fulfills the recursive requirement | Iterative rolling DP uses less space for other contracts |

## 15. Edge cases and boundary conditions

- One step has one route.
- Two steps have two routes.
- Order matters: 1 then 2 differs from 2 then 1.
- Height 36 still fits int but leaves little headroom.

## 16. Test cases and expected results

A slash in the input or output column separates lines. Every listed case was executed locally through the official HackerRank Java 8 starter driver. Additional examples were independently derived before execution.

| Test case | Input | Expected output | Purpose | Verification |
|---|---|---|---|---|
| TC01 | `3 / 1 / 3 / 7` | `1 / 4 / 44` | Official sample 1 | TESTED |
| TC02 | `1 / 1` | `1` | Smallest staircase | TESTED |
| TC03 | `1 / 2` | `2` | Two-step alternatives | TESTED |
| TC04 | `1 / 5` | `13` | Five steps | TESTED |
| TC05 | `1 / 36` | `2082876103` | Maximum height | TESTED |

## 17. Common mistakes and interview pitfalls

- Setting ways(0) to zero discards all exact completions.
- Use the stated 10¹⁰+7 rather than a familiar different prime.
- Without memoization the recursive call count grows exponentially.

## 18. Interview follow-up questions and answers

- How could much larger n be supported? Use matrix exponentiation or rolling modular DP and a wide return type.
- How would allowed steps change the recurrence? Sum over exactly the allowed final step sizes.
- Can you output the actual sequences? Backtrack over allowed choices, with output proportional to the number of sequences.

## 19. Key takeaways and revision notes

Partition ordered routes by their final jump and memoize each remaining height. Time O(n), auxiliary space O(n).

## 20. References and validation status

- Specification **VERIFIED**. The canonical challenge page supplies the statement, constraints, samples, and Java 8 starter. [HackerRank challenge](https://www.hackerrank.com/challenges/ctci-recursive-staircase/problem).
- Java **COMPILED**. JDK 17 built the Java solution and its execution driver with both `--release 8` and `--release 17`. The Java 8 build ran on JDK 8. The Java 17 build ran on JDK 17 and JDK 21.
- Official samples **TESTED**. 1 official sample input/output sets passed.
- Additional cases **TESTED**. 4 table cases and the dry run passed. 1 stress cases passed.
- Differential testing **DIFFERENTIAL_TESTED**. 100 generated stdin cases matched an independent reference using seed 1729. Reference method — Enumerate step-size multiplicities and sum multinomial counts.
- HackerRank submission **UNVERIFIED**. No submission was made.
