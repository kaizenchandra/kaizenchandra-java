# Problem 94: Sansa and XOR

## 1. Problem overview

| Attribute | Details |
|---|---|
| Problem number | 94 |
| Platform | HackerRank |
| Problem title | Sansa and XOR |
| Difficulty | Medium |
| Category | Bit manipulation |
| Primary pattern | Contribution parity by index |
| Secondary patterns | XOR cancellation |
| Data structures | One accumulator |
| Programming language | Java |
| Java compatibility | Java 17 target. Executed locally on Java 8, 17, and 21. |
| Optimal time complexity | O(n) |
| Auxiliary space complexity | O(1) |
| Problem URL | [Official HackerRank challenge](https://www.hackerrank.com/challenges/sansa-and-xor/problem) |
| Verification status | Verified |

## 2. Problem statement

For every contiguous subarray take its XOR. Return the XOR of all those subarray XOR results.

## 3. Constraints

- 1 ≤ t ≤ 5.
- 2 ≤ n ≤ 100,000.
- Values are 1 through 10⁸.

Only the parity of the number of times each index appears affects the final XOR.

## 4. Input and output format

### Input format

Read t. Each test has n, then n array values on the next line.

### Output format

Return the aggregate XOR for each case.

### Function signature

```java
public static int sansaXor(List<Integer> arr)
```

### Sample input

The first official sample is shown below.

```text
2
3
1 2 3
4
4 5 7 5
```

### Sample output

```text
2
0
```

### Sample explanation

For n=3 and [1,2,3], indices 0 and 2 contribute, so 1 XOR 3 is 2. The even-length sample cancels entirely.

## 5. Interview explanation

I don’t need to compute the XOR of each subarray separately. XOR is associative, so I can regroup the final expression by input index. For a zero-based index i, there are i plus one ways to choose the left boundary and n minus i ways to choose the right boundary. Its value survives only if that product is odd. For even n the two factors cannot both be odd. For odd n they are both odd exactly at even indices. The implementation returns zero immediately for an even length, and otherwise XORs the first, third, fifth, and later alternating values. The surviving positions still follow the same rule when their values happen to cancel each other.

## 6. Algorithmic intuition and pattern recognition

Count how often a contribution occurs across all intervals. Under XOR, parity lets a closed form replace explicit enumeration.

## 7. Approach 1 — Brute-force solution

### Intuition

Enumerate subarrays and maintain a running XOR for each start.

### Algorithm

1. Choose a left endpoint.
2. Extend the right endpoint while updating its subarray XOR.
3. XOR each result into the answer.

### Pseudocode

```text
for l: current=0; for r≥l: current ^= a[r]; answer ^= current
```

### Complexity

- Time O(n²).
- Auxiliary space O(1).

### Limitations

Visits a quadratic number of subarrays.

## 8. Approach 2 — Improved solution

Compute the contribution parity from (i+1)(n−i) for each position. The odd/even simplification removes the position-product computation.

## 9. Approach 3 — Optimal solution

### 9.1 Core insight

The contribution count is odd exactly when n is odd and i is even.

### 9.2 Algorithm

1. Read the length and return zero if it is even.
2. Otherwise traverse the values and XOR those at even indices.
3. Return the accumulator.

### 9.3 Data structure selection

Keep only the loop index and XOR value.

### 9.4 Pseudocode

```text
if n even: return 0
for index in 0..n-1: if even index: answer ^= value
```

### 9.5 Algorithm visualization

The problem-specific trace in section 12 shows the state transitions.

## 10. Optimal Java code solution

Replace the supplied Result class and keep the driver. Put any imports above the class. 

```java
import java.util.List;

class Result {
    public static int sansaXor(List<Integer> arr) {
        if ((arr.size() & 1) == 0) {
            return 0;
        }
        int result = 0;
        int index = 0;
        for (int value : arr) {
            if ((index++ & 1) == 0) {
                result ^= value;
            }
        }
        return result;
    }
}
```

## 11. Code walkthrough

The sequential foreach avoids relying on constant-time indexing of an arbitrary List. Products are never materialized.

## 12. Detailed dry run

### Input

```text
1
5
7 3 5 2 6
```

### Initial state

There are five positions, so only indices 0,2,4 have odd multiplicity.

### Step-by-step execution

| Index/value | Occurrences | XOR so far |
|---|---|---|
| 0 | 5×1=5 | 7 |
| 1 | 4×2=8 | 7 |
| 2 | 3×3=9 | 2 |
| 3 | 2×4=8 | 2 |
| 4 | 1×5=5 | 4 |

### Final output

```text
4
```

## 13. Proof of correctness

An index i lies in exactly (i+1)(n−i) contiguous subarrays because their starts and ends can be chosen independently. Associative, commutative XOR allows grouping each value by that occurrence count. Even counts cancel. Both factors are odd precisely when i is even and n is odd. The code keeps exactly those contributors and returns their XOR.

## 14. Time and space complexity analysis

n counts array elements.

### Time complexity

O(1) inside the function for even n and Θ(n) for odd n. The platform still must read the full input.

### Space complexity

Only the index and accumulator are retained.

### Approach comparison

| Approach | Time | Auxiliary space | Advantages | Limitations |
|---|---|---|---|---|
| Baseline | O(n²) | O(1) | Direct correctness reference | Visits a quadratic number of subarrays. |
| Per-index parity formula | O(n) | O(1) | Computes each index contribution directly | Scans even-length inputs unnecessarily |
| Recommended | O(n) | O(1) | The contribution count is odd exactly when n is odd and i is even. | Uses the verified input contract |

## 15. Edge cases and boundary conditions

- Every even length gives zero.
- Duplicate contributing values can cancel.
- Index zero contributes when n is odd.

## 16. Test cases and expected results

Slashes in test inputs and outputs separate lines. Additional expected results were independently derived and then compared through the Java driver.

| Test | Input | Expected output | Purpose | Verification |
|---|---|---|---|---|
| TC01 | `2 / 3 / 1 2 3 / 4 / 4 5 7 5` | `2 / 0` | Official sample 1 | TESTED |
| TC02 | `2 / 3 / 98 74 12 / 3 / 50 13 2` | `110 / 48` | Official sample 2 | TESTED |
| TC03 | `1 / 2 / 100000000 99` | `0` | Shortest even case | TESTED |
| TC04 | `1 / 3 / 7 1 7` | `0` | Odd case cancels contributors | TESTED |
| TC05 | `1 / 5 / 7 3 5 2 6` | `4` | Five-value trace | TESTED |

## 17. Common mistakes and interview pitfalls

- Use zero-based even indices.
- Count contiguous intervals rather than arbitrary subsets.
- Do not multiply two int occurrence factors just to find parity.

## 18. Interview follow-up questions and answers

- Can the odd-length case be streamed? XOR even positions while counting length, and use the parity at end.
- What changes for a sum rather than XOR? Multiply each value by its full occurrence count.
- How do fixed-length subarrays change it? Count only valid starts whose length-m interval includes the index.

## 19. Key takeaways and revision notes

Group by index, then keep only elements with odd occurrence counts. Time O(n), extra space O(1).

## 20. References and validation status

- Specification **VERIFIED**. The canonical challenge page supplies the problem statement, difficulty, constraints, examples, and Java starter. [Official HackerRank challenge](https://www.hackerrank.com/challenges/sansa-and-xor/problem).
- Compilation **COMPILED**. JDK 17 compiled Java 8 and Java 17 builds, which ran locally on Java 8, 17, and 21.
- Samples and additional cases **TESTED**. 2 official sample sets, 3 additional cases, the dry run, and 0 separate stress cases passed.
- Differential testing **DIFFERENTIAL_TESTED**. 100 generated comparisons passed with seed 1729. Reference method — Enumerate each subarray and XOR its direct running value.
- HackerRank submission **UNVERIFIED**. No submission was made.
