# LeetCode 790 — Domino and Tromino Tiling

## 1. Problem Statement

Count the ways to tile a 2-by-n board completely and without overlaps using rotatable 2-by-1 dominoes and L-shaped three-cell trominoes. Two tilings differ when some neighboring cell pair shares a tile in one tiling but not the other. Return the count modulo 1,000,000,007.

### Problem Information

| Attribute | Details |
| --- | --- |
| LeetCode Number | 790 |
| Difficulty | Medium |
| Primary Pattern | Dynamic Programming |
| Supporting Patterns | Profile states, matrix exponentiation |
| Data Structures | Fixed 3-by-3 matrices |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/domino-and-tromino-tiling/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| n = 3 | 5 | Three domino-only layouts and two reflected tromino layouts cover the board. |
| n = 1 | 1 | One vertical domino is the only option. |

### Constraints

- 1 ≤ n ≤ 1000.
- The height is fixed at two, giving a constant number of relevant right-edge profiles. Arithmetic is modulo 1,000,000,007.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

Let F(i) count full boards of width i and G(i) count boards missing one specified corner of the last column. Reflection gives equal counts for either missing corner. Tracking the gap makes all right-edge transitions local.

### 2.2 Pattern Recognition

A long narrow board with tiles crossing column boundaries suggests frontier DP. The same transition repeats per column and its full-board recurrence has fixed order, so binary exponentiation can jump across widths.

### 2.3 Optimal Strategy

For i≥2, F(i)=F(i−1)+F(i−2)+2G(i−1), and G(i)=G(i−1)+F(i−2). Use F(0)=1, F(1)=1, F(2)=2 and G(1)=0. Eliminating G gives F(i)=2F(i−1)+F(i−3) for i≥3. Encode that as a matrix over (F(i),F(i−1),F(i−2)). Compute the matrix to power n−2 and apply its first row to (2,1,1).

### 2.4 Why This Approach?

The recurrence accounts for both complete and partial borders without enumerating tilings. Matrix squaring preserves the same transition while evaluating only logarithmically many powers.

## 3. Interview Explanation

I would count complete boards and boards with a single missing corner at the right edge. The incomplete state matters because a tromino can finish a board by filling that corner and the two new cells. For a complete board, the other endings are one vertical domino or two horizontal dominoes. For a board with a single missing corner, I either extend the opposite gap with a horizontal domino or start from a complete shorter board and add a tromino. The two gap orientations have equal counts by symmetry. Combining the recurrences gives the complete count at width i as twice the count at i minus one plus the count at i minus three. I encode the fixed recurrence in a three-by-three matrix and use binary exponentiation, keeping the arithmetic modulo the required constant.

## 4. Step-by-Step Algorithm

1. Return the known count for widths one and two.
2. Initialize the recurrence matrix M and accumulator I. Set the exponent to n−2.
3. For each exponent bit, multiply the accumulator by the current power when that bit is set, then square the current power and shift the exponent.
4. Take the dot product of the accumulated matrix's first row and the base vector (2,1,1), then reduce modulo MOD.

## 5. Optimal Java Solution

```java
class Solution {
    private static final long MOD = 1_000_000_007L;

    public int numTilings(int n) {
        if (n <= 2) {
            return n;
        }
        long[][] power = {{2, 0, 1}, {1, 0, 0}, {0, 1, 0}};
        long[][] result = {{1, 0, 0}, {0, 1, 0}, {0, 0, 1}};
        for (int exponent = n - 2; exponent > 0; exponent >>= 1) {
            if ((exponent & 1) != 0) {
                result = multiply(result, power);
            }
            power = multiply(power, power);
        }
        return (int) ((2 * result[0][0] + result[0][1] + result[0][2]) % MOD);
    }

    private long[][] multiply(long[][] left, long[][] right) {
        long[][] product = new long[3][3];
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 3; col++) {
                long sum = 0;
                for (int i = 0; i < 3; i++) {
                    sum += left[row][i] * right[i][col];
                }
                product[row][col] = sum % MOD;
            }
        }
        return product;
    }
}
```

### Code Explanation

The first matrix row calculates twice the most recent count plus the count three widths behind. Rows two and three shift previous counts into the correct positions. Matrix products accumulate residues in long before taking the modulus.

## 6. Detailed Dry Run

### 6.1 Input

n = 5.

### 6.2 Initial State

Exponent = 3, accumulator I, power M with rows [2,0,1], [1,0,0], [0,1,0].

```mermaid
flowchart LR
    A["Full width i−1"] -->|vertical domino| F["Full width i"]
    B["Full width i−2"] -->|two horizontal dominoes| F
    C["Either corner gap at i−1"] -->|closing tromino| F
    B -->|L-tromino creates a gap| G["Specified corner gap at i"]
    H["Opposite gap at i−1"] -->|horizontal domino| G
```

### 6.3 Execution Trace

| Exponent before iteration | Bit | Accumulator after multiplication | Power after squaring |
| --- | --- | --- | --- |
| 3 | 1 | M | M² |
| 1 | 1 | M³ | M⁴ |

### 6.4 Final State and Output

The first row of M³ is [9,2,4]. Multiplying it by (2,1,1) gives 18+2+4 = 24, so return 24.

## 7. Correctness Reasoning

A complete board ends in a vertical domino, two horizontal dominoes, or a tromino that closes a prior corner gap. These disjoint cases establish the full-state recurrence. A one-gap board ends in a horizontal domino above or below an opposite gap, or in a tromino over a full board of width i−2. Those cases give the gap recurrence. Substituting 2G(i−1)=2G(i−2)+2F(i−3) and 2G(i−2)=F(i−1)−F(i−2)−F(i−3) gives F(i)=2F(i−1)+F(i−3). The matrix performs one application of this recurrence. During exponentiation, the accumulator times the current power raised to the remaining exponent equals M^(n−2). At exponent zero the accumulator therefore advances the width-two count vector to width n. Modulo arithmetic preserves every addition and multiplication.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Minimum | n = 1 | 1 | One vertical tile. |
| Second base | n = 2 | 2 | Two vertical or two horizontal dominoes. |
| First tromino width | n = 3 | 5 | Exercises gap contributions. |
| Several transitions | n = 5 | 24 | Uses two set exponent bits. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Look for fixed board height, tiles that cross a moving frontier, and a constant transition applied many times.

### 9.2 Problem-Solving Mental Model

Identify incomplete right-edge profiles needed to finish a tiling, then check whether the resulting recurrence can be expressed as a fixed linear transition.

### 9.3 Key Insight to Remember

The one-corner profile explains the tromino transitions and disappears from the resulting third-order recurrence.

### 9.4 Common Mistakes and Pitfalls

Count both reflected corner states in the full-board recurrence, keep the empty board base F(0)=1, and use long arithmetic before reducing.

### 9.5 Interviewer Expectations

Derive the two local recurrences, justify the base vector, and explain why the transition power is n−2.

### 9.6 Pattern Transfer

Other fixed-width tiling problems can use profile transitions and matrix exponentiation when the rules repeat across columns.

### 9.7 Memory Hook

Close a corner gap, then power the recurring transition.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**O(log(n+1)).** Binary exponentiation takes O(log n) matrix multiplications. Each matrix has constant dimensions.

### 10.2 Space Complexity

**O(1) auxiliary.** The iterative algorithm holds a constant number of fixed-size matrices. **O(1) output.** Return the count modulo 1,000,000,007.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
| --- | --- | --- |
| Time Complexity | O(log(n+1)) | Binary exponentiation takes O(log n) matrix multiplications. Each matrix has constant dimensions. |
| Auxiliary Space | O(1) | The iterative algorithm holds a constant number of fixed-size matrices. |
| Output Space | O(1) | Return the count modulo 1,000,000,007. |

## 11. Quick Revision Notes

- Pattern: frontier DP compressed into matrix exponentiation.
- Complete tilings follow F(i)=2F(i−1)+F(i−3).
- Matrix starts from width two and returns its first component.
- O(log(n+1)) time, O(1) auxiliary space.
- Close a corner gap, then power the recurring transition.

## 12. References

- [LeetCode 790 — Domino and Tromino Tiling](https://leetcode.com/problems/domino-and-tromino-tiling/description/)
