# Problem 149: Construct the Array

## 1. Problem overview

| Attribute | Details |
|---|---|
| Problem number | 149 |
| Platform | HackerRank |
| Problem title | Construct the Array |
| Difficulty | Medium |
| Category | Dynamic programming |
| Primary pattern | Two-state matrix exponentiation |
| Secondary patterns | Symmetry, modular arithmetic |
| Data structures | Constant-size vector and transition matrix |
| Programming language | Java |
| Java compatibility | Java 17 target, tested on Java 8, 17 and 21 |
| Optimal time complexity | O(log n) |
| Auxiliary space complexity | O(1) |
| Problem URL | [Official challenge](https://www.hackerrank.com/challenges/construct-the-array/problem) |
| Verification status | Verified |

## 2. Problem statement

Count length-n arrays over values 1 through k, starting with 1 and ending with x, with no two consecutive values equal. Return the count modulo 1,000,000,007.

## 3. Constraints

There are 3–100,000 positions, 2–100,000 possible values, and 1≤x≤k. The Java function returns long. The worked example has n=4, k=3 and x=2.

## 4. Input and output format

### Input format

Read three integers n k x on one line.

### Output format

Return the residue as long. The driver prints one decimal integer.

### Function signature

```java
public static long countArray(int n, int k, int x)
```

### Sample input

Official worked example reconstructed as stdin.

```text
4 3 2
```

### Sample output

```text
3
```

### Sample explanation

With n=4, k=3 and x=2, the valid arrays are [1,2,1,2], [1,2,3,2] and [1,3,1,2], giving 3.

## 5. Interview explanation

I track the count of prefixes ending in 1 and the count ending at any one fixed label other than 1. Non-one labels are symmetric because the starting label is 1 and the transition only forbids equality. To end in 1, I can come from any of the k minus one other labels, each with the same count. To end in my fixed other label, I can come from 1 or from one of the k minus two remaining non-one labels. That gives a constant two-by-two transition matrix and a starting vector of one and zero. I can apply it n minus one times in a rolling loop, or raise it to that power by repeated squaring. The requested component depends only on whether x is 1.

## 6. Algorithmic intuition and pattern recognition

The full state of k ending labels has two symmetry classes. Storing the count per label in the non-one class keeps transition multiplicities simple.

## 7. Approach 1 — Brute-force solution

### Intuition

Enumerate all interior sequences and check adjacent values.

### Algorithm

1. Fix first element to 1 and last to x.
2. Generate the n−2 interior choices.
3. Reject every array with equal neighbors.

### Pseudocode

```text
for inner in all k^(n-2) sequences:
    a = [1] + inner + [x]
    if every neighbor differs: count++
```

### Complexity

Time O(n·k^(n−2)). Auxiliary space O(n).

### Limitations

Enumeration is only practical for tiny n and k.

## 8. Approach 2 — Improved solution

Iterate the two endpoint-class recurrences for n−1 transitions.

Time O(n). Auxiliary space O(1). This is well within the posted limits. Matrix exponentiation improves asymptotic time and uses the same recurrence.

## 9. Approach 3 — Optimal solution

### 9.1 Core insight

The transition is linear and identical at every step, so its power can be computed in logarithmically many squarings.

### 9.2 Algorithm

1. Set the length-one vector to [1,0].
2. Build the transition with rows [0,k−1] and [1,k−2].
3. Process the bits of n−1, applying powers for set bits.
4. Return the count for 1 or the representative non-one label according to x.

### 9.3 Data structure selection

A vector of two residues stores counts per label class. The constant 2×2 matrix and its squares store step multipliers modulo M.

### 9.4 Pseudocode

```text
v = [1,0]; T = [[0,k-1],[1,k-2]]
steps = n-1
while steps > 0:
    if low bit is set: v = T*v mod M
    T = T*T mod M
    steps = steps div 2
return v[0 if x==1 else 1]
```

### 9.5 Algorithm visualization

```mermaid
flowchart LR
    A[Counts for length one: 1 and 0] --> B[Read next bit of n minus one]
    B --> C{Bit set?}
    C -->|Yes| D[Apply current matrix power to counts]
    C -->|No| E[Square the current matrix power]
    D --> E
    E --> F{More bits?}
    F -->|Yes| B
    F -->|No| G[Read the count for the requested label class]
```

## 10. Optimal Java code solution

Replace the supplied `Result` class with the class below. Put its imports with the starter imports and retain the supplied driver.

```java
class Result {
    private static final long MOD = 1_000_000_007L;

    public static long countArray(int n, int k, int x) {
        long[] endings = {1, 0};
        long[][] transition = {{0, k - 1}, {1, k - 2}};
        int steps = n - 1;
        while (steps > 0) {
            if ((steps & 1) == 1) {
                endings = new long[] {
                    (transition[0][0] * endings[0] + transition[0][1] * endings[1]) % MOD,
                    (transition[1][0] * endings[0] + transition[1][1] * endings[1]) % MOD
                };
            }
            long[][] squared = new long[2][2];
            for (int row = 0; row < 2; row++) {
                for (int column = 0; column < 2; column++) {
                    squared[row][column] = (transition[row][0] * transition[0][column]
                            + transition[row][1] * transition[1][column]) % MOD;
                }
            }
            transition = squared;
            steps >>= 1;
        }
        return endings[x == 1 ? 0 : 1];
    }
}
```

## 11. Code walkthrough

- endings[1] counts arrays ending in one particular non-one value.
- Each square doubles the represented number of transitions.
- At most two products of residues are added before reduction. They fit in signed long.

## 12. Detailed dry run

### Input

```text
5 3 1
```

### Initial state

The vector is [1,0], T rows are [0,2] and [1,1], and four steps are needed.

### Step-by-step execution

| Step | Current element/state | Operation | Updated state | Result |
|---:|---|---|---|---|
| 1 | Bit 0 of 4 | Bit clear, do not apply T | Square to T² with rows [2,2] and [1,3] | [1,0] |
| 2 | Bit 1 of 4 | Bit clear, no application | Square to T⁴ with rows [6,10] and [5,11] | [1,0] |
| 3 | Bit 2 of 4 | Apply T⁴ | Vector becomes [6,5] | x=1 gives 6 |

### Final output

```text
6
```

## 13. Proof of correctness

Permuting the k−1 labels other than 1 gives a bijection between arrays ending at any two of them. Let a and b be the counts ending in 1 and in a fixed other label. Appending 1 extends exactly the k−1 other-label endings, giving (k−1)b. Appending the fixed other label extends all a endings and the k−2 compatible other labels, giving a+(k−2)b. The base vector is correct for length one, so the recurrence covers all valid arrays without duplication. Binary exponentiation applies exactly n−1 copies of the transition because each selected power corresponds to one set bit.

## 14. Time and space complexity analysis

### Time complexity

Constant-size matrix operations are O(1); processing all bits of n−1 costs O(log n).

### Space complexity

A constant number of two-element vectors and 2×2 matrices are live, O(1) auxiliary space.

### Approach comparison

| Approach | Time | Auxiliary space | Trade-off |
|---|---|---|---|
| Baseline | O(n·k^(n−2)) | O(n) | Direct definition and reference |
| Rolling two-state DP | O(n) | O(1) | Often the simplest interview implementation |
| Recommended | O(log n) | O(1) | Applies a repeated two-state recurrence in logarithmic time |

## 15. Edge cases and boundary conditions

- For k=2 the array must alternate, so the parity of n determines the last label.
- Every non-one x has the same answer.
- The initial state is one way to end at 1 and zero at any other label.

## 16. Test cases and expected results

The fixtures below ran locally on all three Java runtimes. Input and output cells preserve line order.

| Test case | Input | Expected output | Purpose | Verification |
|---|---|---|---|---|
| TC01 | 4 3 2 | 3 | Official worked example reconstructed as stdin | TESTED |
| TC02 | 3 2 1 | 1 | Forced odd-length alternation ending in 1 | TESTED |
| TC03 | 3 2 2 | 0 | Impossible end in two-label game | TESTED |
| TC04 | 3 4 2 | 2 | Multiple predecessor labels | TESTED |
| TC05 | 5 3 1 | 6 | Detailed dry run | TESTED |
| TC06 | Forced alternating labels at maximum length (generated) | 1 | Forced alternating labels at maximum length | TESTED |

## 17. Common mistakes and interview pitfalls

- Aggregating all non-one endings then multiplying again by k−1 overcounts.
- Using n powers instead of n−1 produces arrays one position too long.
- Computing products as int before reducing causes overflow.

## 18. Interview follow-up questions and answers

- **Can you solve it without matrix multiplication?** Apply the two scalar recurrence updates n−1 times in O(n).
- **Can labels carry different weights?** That can break label symmetry, requiring more than two states.
- **How would you answer many length queries for fixed k?** Precompute transition powers once and apply selected powers per query.

## 19. Key takeaways and revision notes

Compress endpoints into symmetric classes and exponentiate a fixed linear transition.

- Time O(log n).
- Auxiliary space O(1).

## 20. References and validation status

- Official specification and Java starter. [HackerRank — Construct the Array](https://www.hackerrank.com/challenges/construct-the-array/problem)
- **VERIFIED**. The public statement and Java submission contract agree for the implemented behavior.
- **COMPILED**. JDK 17 compiled the code in Java 8 and Java 17 release modes.
- **TESTED**. 1 official sample or worked-example fixture(s), 3 additional fixture(s), the dry run and 1 stress or numeric-width fixture(s) passed on each of Java 8, 17 and 21.
- **DIFFERENTIAL_TESTED**. 100 generated comparisons passed on each JVM with seed 1729. The reference used enumeration of all interior labels followed by adjacent-equality checks.
- HackerRank acceptance **UNVERIFIED**. No platform submission was made.
