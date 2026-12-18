# Problem 71: Recursive Digit Sum

## 1. Problem overview

| Attribute | Details |
|---|---|
| Problem number | 71 |
| Platform | HackerRank |
| Problem title | Recursive Digit Sum |
| Difficulty | Medium |
| Category | Mathematics |
| Primary pattern | Digital root modulo nine |
| Secondary patterns | Digit sums and modular arithmetic |
| Data structures | Long digit sum |
| Programming language | Java |
| Java compatibility | Java 17 target. Executed locally on Java 8, 17, and 21. |
| Optimal time complexity | O(L) |
| Auxiliary space complexity | O(1) |
| Problem URL | [Official HackerRank challenge](https://www.hackerrank.com/challenges/recursive-digit-sum/problem) |
| Verification status | Verified |

## 2. Problem statement

Concatenate k copies of the decimal digit string n, then repeatedly sum the digits until one digit remains. Return that digit.

## 3. Constraints

- 1 ≤ n < 10¹⁰⁰⁰⁰⁰.
- 1 ≤ k ≤ 100,000.
- n is supplied as a decimal string.

The concatenation could contain billions of digits. Summing the base block first reduces the arithmetic to a long product.

## 4. Input and output format

### Input format

Read digit string n and repeat count k on one line.

### Output format

Return the final single digit as int.

### Function signature

```java
public static int superDigit(String n, int k)
```

### Sample input

The first official sample is shown below.

```text
148 3
```

### Sample output

```text
3
```

### Sample explanation

148 has digit sum 13. Repeating it three times has digit sum 39, whose next sums are 12 and 3.

## 5. Interview explanation

I never build the repeated number. Its first digit sum is k times the digit sum of the base string because every copy contributes the same digits. After that all I want is the digital root. Every power of ten is one modulo nine, so summing decimal digits preserves the value modulo nine. For positive inputs the final digit is between one and nine, so a zero remainder means nine rather than zero. I scan the base digits once, multiply the sum by k using long, and map that residue to the answer. The time depends on the input string length rather than on the number of characters in its conceptual expansion. For example, an intermediate sum of eighteen has residue zero, and its final positive digit is nine.

## 6. Algorithmic intuition and pattern recognition

Separate repeated input from repeated reduction. The repetition is linear in the number of copies, and digit reduction preserves a modular invariant.

## 7. Approach 1 — Brute-force solution

### Intuition

Construct the full repeated string and repeatedly sum digits.

### Algorithm

1. Append k copies.
2. Scan the expanded sequence to calculate its digit sum.
3. Repeat while the result contains multiple digits.

### Pseudocode

```text
digits = concatenate k copies
while digits has more than one digit: digits = digit sum
```

### Complexity

- Time O(kL).
- Auxiliary space O(kL).

### Limitations

The expanded string may be too large to store.

## 8. Approach 2 — Improved solution

Calculate k×base digit sum and then reduce that much smaller long by repeated digit summation. The formula below replaces those final reduction steps by one modulo.

## 9. Approach 3 — Optimal solution

### 9.1 Core insight

The digital root of a positive value is one plus its predecessor modulo nine.

### 9.2 Algorithm

1. Scan the given digits and sum them into a long.
2. Multiply by k.
3. Return 1 + (total−1) mod 9.

### 9.3 Data structure selection

A scalar long covers the largest first digit sum.

### 9.4 Pseudocode

```text
total = k * sum of digits(n)
return 1 + (total-1) mod 9
```

### 9.5 Algorithm visualization

The problem-specific trace in section 12 shows the state transitions.

## 10. Optimal Java code solution

Replace the supplied Result class and keep the driver. Put any imports above the class. 

```java
class Result {
    public static int superDigit(String n, int k) {
        long sum = 0;
        for (int i = 0; i < n.length(); i++) {
            sum += n.charAt(i) - '0';
        }
        long total = sum * k;
        return (int) (1 + (total - 1) % 9);
    }
}
```

## 11. Code walkthrough

Subtracting one before the remainder and adding it back maps multiples of nine to nine. Positivity follows from the stated domain.

## 12. Detailed dry run

### Input

```text
9875 4
```

### Initial state

Running base sum is zero.

### Step-by-step execution

| Event | Updated number | Meaning |
|---|---|---|
| Read digits | 9, 17, 24, 29 | base sum states |
| Apply k | 116 | first expanded digit sum |
| Compute predecessor mod nine | 115 mod 9 = 7 | restore one |
| Return | 8 | digital root |

### Final output

```text
8
```

## 13. Proof of correctness

The conceptual concatenation has first digit sum t=k times the base digit sum. Since 10≡1 modulo 9, replacing any positive integer by its digit sum preserves its residue modulo 9. Repeated digit sums eventually reach a positive single digit because numbers with two or more digits strictly decrease. Digits 1 through 9 provide exactly one representative of each residue, and 1+(t−1) mod 9 selects it.

## 14. Time and space complexity analysis

L denotes the number of input digits.

### Time complexity

The digit scan takes Θ(L) and the final arithmetic is fixed width.

### Space complexity

One long accumulator suffices. The product is at most 9×100,000×100,000.

### Approach comparison

| Approach | Time | Auxiliary space | Advantages | Limitations |
|---|---|---|---|---|
| Baseline | O(kL) | O(kL) | Direct correctness reference | The expanded string may be too large to store. |
| Repeat digit sums on the compact product | O(L + log(kL)) | O(1) | Mirrors the definition | More reduction steps |
| Recommended | O(L) | O(1) | The digital root of a positive value is one plus its predecessor modulo nine. | Uses the verified input contract |

## 15. Edge cases and boundary conditions

- A positive multiple of nine maps to nine.
- k=1 still may require reduction.
- Zeros within the number contribute nothing.

## 16. Test cases and expected results

Slashes in test inputs and outputs separate lines. Additional expected results were independently derived and then compared through the Java driver.

| Test | Input | Expected output | Purpose | Verification |
|---|---|---|---|---|
| TC01 | `148 3` | `3` | Official sample 1 | TESTED |
| TC02 | `9875 4` | `8` | Official sample 2 | TESTED |
| TC03 | `123 3` | `9` | Official sample 3 | TESTED |
| TC04 | `1 1` | `1` | Smallest value | TESTED |
| TC05 | `9 100000` | `9` | Positive multiple of nine | TESTED |
| TC06 | `1002 2` | `6` | Zeros inside input | TESTED |

## 17. Common mistakes and interview pitfalls

- Do not construct the repeated number.
- Use long before multiplying.
- A zero remainder represents nine for positive input.

## 18. Interview follow-up questions and answers

- How would zero input change the formula? Handle total zero explicitly and return zero.
- Why does this work in other bases? Replace 9 with base minus one.
- Can the base digit sum be streamed? Yes, accumulate just modulo nine and track positivity.

## 19. Key takeaways and revision notes

Multiply the base digit sum by the copy count, then map its residue to 1 through 9. Time O(L), extra space O(1).

## 20. References and validation status

- Specification **VERIFIED**. The canonical challenge page supplies the problem statement, difficulty, constraints, examples, and Java starter. [Official HackerRank challenge](https://www.hackerrank.com/challenges/recursive-digit-sum/problem).
- Compilation **COMPILED**. JDK 17 compiled Java 8 and Java 17 builds, which ran locally on Java 8, 17, and 21.
- Samples and additional cases **TESTED**. 3 official sample sets, 3 additional cases, the dry run, and 1 separate stress cases passed.
- Differential testing **DIFFERENTIAL_TESTED**. 100 generated comparisons passed with seed 1729. Reference method — Materialize small concatenations and repeat digit sums.
- HackerRank submission **UNVERIFIED**. No submission was made.
