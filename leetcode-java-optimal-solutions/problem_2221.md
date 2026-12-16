# LeetCode 2221 — Find Triangular Sum of an Array

## 1. Problem Statement

Repeatedly replace a digit array by the adjacent-pair sums modulo ten until one digit remains. For each shorter row, entry i is the old entries i and i+1 added modulo ten. Return the final digit without modifying the input.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 2221 |
| Difficulty | Medium |
| Primary Pattern | Mathematics and Number Theory |
| Supporting Patterns | Binomial coefficients, modular arithmetic |
| Data Structures | Scalar prime exponents and unit residue |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/find-triangular-sum-of-an-array/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `[1,2,3,4,5]` | `8` | The intermediate rows are [3,5,7,9], [8,2,6], [0,8], [8]. |
| `[5]` | `5` | No reduction needed. |

### Constraints

- `1 ≤ nums.length ≤ 1000`. Each element is a digit from 0 through 9.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

Repeated neighboring sums create Pascal-triangle weights. The final digit is the dot product with row n−1 of the binomial coefficients modulo ten.

### 2.2 Pattern Recognition

Repeated adjacent addition suggests Pascal's identity. Generating an entire triangle is quadratic; streaming one binomial row removes the nested work.

### 2.3 Optimal Strategy

Update successive coefficients using `C(N,i+1)=C(N,i)(N−i)/(i+1)`. Since ten is composite, separate all factors of 2 and 5 from the numerator and denominator. The remaining unit component has a modular inverse, allowing the update modulo ten.

### 2.4 Why This Approach?

Prime exponents and a unit residue are sufficient to reconstruct each digit-weight modulo ten. The algorithm avoids generating the intermediate rows or storing large coefficients.

## 3. Interview Explanation

I would first express the final digit as a weighted sum of the original digits. Adjacent pair addition makes each coefficient follow Pascal's triangle, so the weights are the binomial coefficients for row n minus one. I can stream that row using the ratio between consecutive coefficients. The complication is that ordinary division modulo ten is not always valid. I strip powers of two and five from the ratio and track their exponents separately. The remaining denominator is coprime to ten, so I can use its modular inverse. I reconstruct the coefficient modulo ten and add its contribution. Across all ratios the total number of stripped factors is linear, so this uses O(n) time and constant space.

## 4. Step-by-Step Algorithm

1. Start with coefficient one, both prime exponents zero, and unit residue one.
2. For each digit, reconstruct its coefficient residue and add the digit contribution modulo ten.
3. Unless this is the last digit, take the ratio numerator N−i and denominator i+1.
4. Strip their factors of two and five, adding numerator exponents and subtracting denominator exponents. Multiply the unit residue by the remaining numerator and inverse denominator modulo ten.
5. Return the modular sum.

## 5. Optimal Java Solution

```java
class Solution {
    private static final int[] INVERSE = {0, 1, 0, 7, 0, 0, 0, 3, 0, 9};
    private static final int[] POWERS_OF_TWO = {2, 4, 8, 6};

    public int triangularSum(int[] nums) {
        int n = nums.length - 1;
        int twos = 0;
        int fives = 0;
        int unit = 1;
        int sum = 0;
        for (int i = 0; i <= n; i++) {
            int coefficient = unit;
            if (fives > 0) {
                coefficient = twos > 0 ? 0 : 5;
            } else if (twos > 0) {
                coefficient = unit * POWERS_OF_TWO[(twos - 1) % 4] % 10;
            }
            sum = (sum + coefficient * nums[i]) % 10;
            if (i == n) {
                break;
            }

            int numerator = n - i;
            int denominator = i + 1;
            while ((numerator & 1) == 0) {
                numerator >>= 1;
                twos++;
            }
            while ((denominator & 1) == 0) {
                denominator >>= 1;
                twos--;
            }
            while (numerator % 5 == 0) {
                numerator /= 5;
                fives++;
            }
            while (denominator % 5 == 0) {
                denominator /= 5;
                fives--;
            }
            unit = unit * (numerator % 10) * INVERSE[denominator % 10] % 10;
        }
        return sum;
    }
}
```

### Code Explanation

The units modulo ten are 1, 3, 7 and 9. If both tracked prime exponents are positive, the coefficient is zero modulo ten. If only the exponent of five is positive, the coefficient is five because its remaining factor is odd. Otherwise powers of two use their four-term cycle.

## 6. Detailed Dry Run

### 6.1 Input

`nums=[1,2,3,4,5]`.

### 6.2 Initial State

N=4. The first coefficient is 1, with exponents zero and unit residue one.

```mermaid
flowchart TD
    A["One original digit contributes to two adjacent sums"] --> B["Pascal recurrence combines neighboring weights"]
    B --> C["Final row: C(n-1,i) for input position i"]
```

### 6.3 Execution Trace

| Index | Two exponent | Five exponent | Unit | Coefficient mod 10 | Running sum mod 10 |
| --- | --- | --- | --- | --- | --- |
| 0 | 0 | 0 | 1 | 1 | 1 |
| 1 | 2 | 0 | 1 | 4 | 9 |
| 2 | 1 | 0 | 3 | 6 | 7 |
| 3 | 2 | 0 | 1 | 4 | 3 |
| 4 | 0 | 0 | 1 | 1 | 8 |

### 6.4 Final State and Output

Return 8.

## 7. Correctness Reasoning

After r reductions, each value is a weighted sum of r+1 original neighbors with binomial weights, by Pascal's identity and because reducing modulo ten commutes with addition. Thus the final row uses coefficients C(N,i). The ratio identity updates their exact exponents of 2 and 5. After removing those factors, its denominator is invertible modulo ten, so the unit residue is updated exactly. Recombining the tracked factors yields the correct coefficient residue and hence the correct weighted sum.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Single digit | `[5]` | `5` | Coefficient one. |
| Even and five factors | `[0,0,1,0,0,0]` | `0` | C(5,2)=10. |
| Five only | `[0,1,0,0,0,0]` | `5` | C(5,1)=5. |
| All zeros | `[0,0,0]` | `0` | Every product zero. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

A repeated adjacent-addition process has binomial coefficients, but ratios modulo a composite base need care.

### 9.2 Problem-Solving Mental Model

Split each coefficient into noninvertible prime factors of the modulus and an invertible part.

### 9.3 Key Insight to Remember

Track the factors that cannot be divided modulo ten separately.

### 9.4 Common Mistakes and Pitfalls

Do not invert even multiples or multiples of five. Skip the ratio update after the final digit to avoid a zero numerator.

### 9.5 Interviewer Expectations

Derive Pascal's identity and justify the aggregate factor-stripping cost instead of charging a logarithmic cost per digit.

### 9.6 Pattern Transfer

Pascal's Triangle II (119) deals with the same binomial row, with different output and arithmetic requirements.

### 9.7 Memory Hook

Stream Pascal weights by separating twos, fives, and modular units.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**O(n).** Process n coefficients. The total stripping work is linear because the sum of the 2-adic and 5-adic valuations over 1 through n−1 is O(n), counting both numerators and denominators.

### 10.2 Space Complexity

**O(1) auxiliary.** Two fixed lookup tables and scalar state. **O(1) output.** Return one decimal digit.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | O(n) | Process n coefficients. The total stripping work is linear because the sum of the 2-adic and 5-adic valuations over 1 through n−1 is O(n), counting both numerators and denominators. |
| Auxiliary Space | O(1) | Two fixed lookup tables and scalar state. |
| Output Space | O(1) | Return one decimal digit. |

## 11. Quick Revision Notes

- Pattern is binomial coefficient streaming modulo a composite base.
- Maintain exponents for factors 2 and 5 and invert only units.
- Time O(n). Auxiliary space O(1).
- Stream Pascal weights by separating twos, fives, and modular units.

## 12. References

- [LeetCode 2221 — Find Triangular Sum of an Array](https://leetcode.com/problems/find-triangular-sum-of-an-array/description/)
