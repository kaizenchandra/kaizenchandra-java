# Problem 150: Sam and substrings

## 1. Problem overview

| Attribute | Details |
|---|---|
| Problem number | 150 |
| Platform | HackerRank |
| Problem title | Sam and substrings |
| Difficulty | Medium |
| Category | Dynamic programming |
| Primary pattern | Sum of substrings ending at each index |
| Secondary patterns | Decimal place value, modular arithmetic |
| Data structures | Two long accumulators |
| Programming language | Java |
| Java compatibility | Java 17 target, tested on Java 8, 17 and 21 |
| Optimal time complexity | O(L) |
| Auxiliary space complexity | O(1) |
| Problem URL | [Official challenge](https://www.hackerrank.com/challenges/sam-and-substrings/problem) |
| Verification status | Verified |

## 2. Problem statement

Given a positive number as a decimal string without leading zeroes, add the numeric values of all contiguous substrings, counting each occurrence, and return the sum modulo 1,000,000,007.

## 3. Constraints

The public constraint says the number cast as an integer is from 1 through 2×10⁵. The implementation processes digits directly and works for longer decimal strings, without assuming a separate published length bound.

## 4. Input and output format

### Input format

Read one decimal string.

### Output format

Return the modular sum as int.

### Function signature

```java
public static int substrings(String n)
```

### Sample input

Official sample.

```text
16
```

### Sample output

```text
23
```

### Sample explanation

The substrings of 16 give values 1, 6 and 16, whose sum is 23.

## 5. Interview explanation

I group substrings by where they end. If the new digit is d, every substring that ended on the previous digit grows by one decimal position, so its old value is multiplied by ten and d is added. The single-digit substring containing only d is new as well. At zero-based index i there are i plus one starts, so the new sum is ten times the previous ending sum plus i plus one copies of d. I add that to the overall total at each index. Since addition and multiplication preserve congruence, I can reduce both values at every step. This counts every substring once in linear time and never needs to parse a full substring into a large integer. An internal zero is still processed. It adds no new digit value, but the old ending sums must shift left by one decimal place.

## 6. Algorithmic intuition and pattern recognition

All old substrings ending at the previous index transform in the same affine way when appending a digit. Summing the transformations avoids enumerating the substrings.

## 7. Approach 1 — Brute-force solution

### Intuition

Enumerate all start and end pairs and parse each substring as a number.

### Algorithm

1. Choose each start.
2. Choose each end at or beyond that start.
3. Parse, add and reduce modulo M.

### Pseudocode

```text
for i in positions:
    for j from i to last:
        total += parse(s[i..j]) modulo M
```

### Complexity

Time O(L³) digit work. Auxiliary space O(L) temporary digits.

### Limitations

The same digits are repeatedly read, and direct numeric parsing of longer extensions can overflow.

## 8. Approach 2 — Improved solution

For each starting index, extend its numeric residue as the ending index advances.

Time O(L²). Auxiliary space O(1). This avoids repeating numeric parsing, but still visits all substring occurrences.

## 9. Approach 3 — Optimal solution

### 9.1 Core insight

At position i, the sum of substrings ending there equals 10 times the prior ending sum plus (i+1) times the new digit.

### 9.2 Algorithm

1. Initialize the ending sum and total to zero.
2. For each digit form its ending contribution with the recurrence.
3. Reduce the ending sum and accumulated total modulo M.
4. Return the final total as int.

### 9.3 Data structure selection

ending is the sum over one ending index. total accumulates all ending indices. Use long before products.

### 9.4 Pseudocode

```text
for i,digit in s:
    ending = (10*ending + (i+1)*digit) mod M
    total = (total + ending) mod M
return total
```

### 9.5 Algorithm visualization

Section 12 traces the new ending sums and accumulated total for a string containing zero.

## 10. Optimal Java code solution

Replace the supplied `Result` class with the class below. Put its imports with the starter imports and retain the supplied driver.

```java
class Result {
    private static final long MOD = 1_000_000_007L;

    public static int substrings(String n) {
        long ending = 0;
        long total = 0;
        for (int i = 0; i < n.length(); i++) {
            int digit = n.charAt(i) - '0';
            ending = (10 * ending + (i + 1L) * digit) % MOD;
            total = (total + ending) % MOD;
        }
        return (int) total;
    }
}
```

## 11. Code walkthrough

- i+1L casts before multiplying by the digit.
- A zero digit still makes older ending substrings ten times their old values.
- The final int cast is safe since the value is a residue below M.

## 12. Detailed dry run

### Input

```text
1050
```

### Initial state

ending and total are both zero.

### Step-by-step execution

| Step | Current element/state | Operation | Updated state | Result |
|---:|---|---|---|---|
| 1 | Index 0, digit 1 | 10×0+1×1 | Ending 1 | Total 1 |
| 2 | Index 1, digit 0 | 10×1+2×0 | Ending 10 | Total 11 |
| 3 | Index 2, digit 5 | 10×10+3×5 | Ending 115 | Total 126 |
| 4 | Index 3, digit 0 | 10×115+4×0 | Ending 1150 | Total 1276 |

### Final output

```text
1276
```

## 13. Proof of correctness

Every substring ending at i either extends one substring ending at i−1 or consists of the current digit alone. Extensions multiply each previous value by ten and add the digit. Together there are i+1 resulting substrings, so their ending sum follows the recurrence. Initially the old ending sum is zero, which gives the correct first digit. Each substring has exactly one ending index, so summing those groups counts each occurrence once. Taking residues at each step preserves the result modulo M.

## 14. Time and space complexity analysis

### Time complexity

L is the number of digits. One constant-time arithmetic update per digit costs O(L).

### Space complexity

Two wide accumulators and loop variables take O(1) auxiliary space.

### Approach comparison

| Approach | Time | Auxiliary space | Trade-off |
|---|---|---|---|
| Baseline | O(L³) digit work | O(L) temporary digits | Definition-based validation |
| Incremental value per start | O(L²) | O(1) | Good independent test oracle |
| Recommended | O(L) | O(1) | Aggregates all starts ending at a position |

## 15. Edge cases and boundary conditions

- A one-digit number contributes itself.
- Substrings starting with an internal zero count at their numerical values.
- Repeated text at separate indices contributes with multiplicity.

## 16. Test cases and expected results

The fixtures below ran locally on all three Java runtimes. Input and output cells preserve line order.

| Test case | Input | Expected output | Purpose | Verification |
|---|---|---|---|---|
| TC01 | 16 | 23 | Official sample | TESTED |
| TC02 | 123 | 164 | Official sample | TESTED |
| TC03 | 9 | 9 | Single digit | TESTED |
| TC04 | 102 | 117 | Internal zero | TESTED |
| TC05 | 1111 | 1370 | Repeated digits | TESTED |
| TC06 | 1050 | 1276 | Detailed dry run | TESTED |
| TC07 | Maximum numeric value as written in the public constraint (generated) | 222222 | Maximum numeric value as written in the public constraint | TESTED |

## 17. Common mistakes and interview pitfalls

- Using i rather than i+1 omits the singleton substring.
- Parsing each substring ignores the linear recurrence and can overflow for longer strings.
- Skipping zero digits loses the decimal shift of existing terms.

## 18. Interview follow-up questions and answers

- **Does the recurrence generalize to another base?** Yes. Replace 10 with that base and decode its digits.
- **Can it process a stream?** Yes. Keep the number of seen digits and the two residues.
- **How do substrings beginning with zero behave?** The same recurrence counts them correctly because numeric leading zeros add no value.

## 19. Key takeaways and revision notes

Group by ending index. All old ending values shift by one decimal place, and all current endings receive the same new digit.

- Time O(L).
- Auxiliary space O(1).

## 20. References and validation status

- Official specification and Java starter. [HackerRank — Sam and substrings](https://www.hackerrank.com/challenges/sam-and-substrings/problem)
- **VERIFIED**. The public statement and Java submission contract agree for the implemented behavior.
- **COMPILED**. JDK 17 compiled the code in Java 8 and Java 17 release modes.
- **TESTED**. 2 official sample or worked-example fixture(s), 3 additional fixture(s), the dry run and 1 stress or numeric-width fixture(s) passed on each of Java 8, 17 and 21.
- **DIFFERENTIAL_TESTED**. 100 generated comparisons passed on each JVM with seed 1729. The reference used direct decimal conversion of every substring and summation.
- HackerRank acceptance **UNVERIFIED**. No platform submission was made.
