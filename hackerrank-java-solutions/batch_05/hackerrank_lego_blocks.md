# Problem 107: Lego Blocks

## 1. Problem overview

| Attribute | Details |
|---|---|
| Problem number | 107 |
| Platform | HackerRank |
| Problem title | Lego Blocks |
| Difficulty | Medium |
| Category | Dynamic programming |
| Primary pattern | First-crack convolution |
| Secondary patterns | Modular exponentiation, row tilings |
| Data structures | Three width-indexed long arrays |
| Programming language | Java |
| Java compatibility | Java 17 target, tested on Java 8, 17 and 21 |
| Optimal time complexity | O(m² + m log(n+1)) |
| Auxiliary space complexity | O(m) |
| Problem URL | [Official challenge](https://www.hackerrank.com/challenges/lego-blocks/problem) |
| Verification status | Verified |

## 2. Problem statement

Build a wall of n horizontal rows and width m from blocks of widths 1, 2, 3 or 4 and height one. Blocks may be used without limit. Count walls with no internal vertical seam shared by every row, modulo 1,000,000,007.

## 3. Constraints

There are 1–100 cases. The height n and width m are each 1–1,000. Counts grow exponentially, so reduce after each operation and use long for products.

## 4. Input and output format

### Input format

Read t, then one line n m for each case.

### Output format

Return the count modulo 1,000,000,007 as int, one answer per case.

### Function signature

```java
public static int legoBlocks(int n, int m)
```

### Sample input

Official sample.

```text
4
2 2
3 2
2 3
4 4
```

### Sample output

```text
3
7
9
3375
```

### Sample explanation

At width two each row has two tilings. Among all four height-two walls exactly one has a full seam, giving 3. The next cases give 7, 9 and 3375 by the same subtraction.

## 5. Interview explanation

I count all walls first, including walls with cracks. A row of width w can end in any block of width one to four, so the row counts come from a short recurrence. With n independent rows, I raise each row count to the nth power modulo the required modulus. To remove cracked walls without double counting, I classify them by the first seam that runs through every row. The portion to the left of that seam is solid, and the right portion can be any wall. Multiplying those two counts and summing over split positions yields the cracked walls exactly once. Increasing width ensures the solid left-side count has already been computed. The split sum takes quadratic time in the width, and modular exponentiation handles the height. I store only a few values per width.

## 6. Algorithmic intuition and pattern recognition

Subtracting walls that crack at arbitrary positions would count walls with several cracks multiple times. The first crack gives a unique decomposition with a smaller solid prefix.

## 7. Approach 1 — Brute-force solution

### Intuition

Enumerate all tilings of a row, then all n-row combinations and inspect their common cuts.

### Algorithm

1. Generate every composition of m with parts 1–4.
2. Choose one row tiling for each level.
3. Intersect the internal seam positions and count the empty intersections.

### Pseudocode

```text
rows = enumerate tilings(m)
for wall in CartesianProduct(rows, n):
    if intersection(rowSeams(wall)) is empty: count++
```

### Complexity

Time O(n·m·R(m)ⁿ). Auxiliary space O(nm + mR(m)).

### Limitations

R(m) row tilings already grow exponentially with width.

## 8. Approach 2 — Improved solution

Compute total wall counts with the row recurrence and use inclusion–exclusion over subsets of required seam positions.

Time O(m·2ᵐ + m log(n+1)). Auxiliary space O(m). This avoids explicit wall generation but enumerates exponentially many seam subsets. Classifying by first seam eliminates that enumeration.

## 9. Approach 3 — Optimal solution

### 9.1 Core insight

Every cracked wall has one leftmost crack. If it lies at width i, the prefix is solid and the remainder is unconstrained.

### 9.2 Algorithm

1. Initialize row[0]=1 and build single-row tilings by appending blocks.
2. For each width compute total as row count raised to n modulo M.
3. Subtract the sum of solid[split] times total[width−split] over internal splits.
4. Return solid[m].

### 9.3 Data structure selection

Width-indexed row, total and solid arrays allow constant-time use of smaller widths. Binary modular exponentiation calculates each independent-row product.

### 9.4 Pseudocode

```text
row[0] = 1
for w = 1..m:
    row[w] = sum(row[w-block] for valid block in 1..4)
    total[w] = powmod(row[w], n)
    solid[w] = total[w] - sum(solid[i]*total[w-i], i=1..w-1)
    reduce all counts modulo M
return solid[m]
```

### 9.5 Algorithm visualization

Section 12 traces the contribution of each possible first crack at three successive widths.

## 10. Optimal Java code solution

Replace the supplied `Result` class with the class below. Put its imports with the starter imports and retain the supplied driver.

```java
class Result {
    private static final long MOD = 1_000_000_007L;

    public static int legoBlocks(int n, int m) {
        long[] row = new long[m + 1];
        long[] total = new long[m + 1];
        long[] solid = new long[m + 1];
        row[0] = 1;
        for (int width = 1; width <= m; width++) {
            for (int block = 1; block <= 4 && block <= width; block++) {
                row[width] += row[width - block];
            }
            row[width] %= MOD;
            total[width] = power(row[width], n);

            long cracked = 0;
            for (int split = 1; split < width; split++) {
                cracked = (cracked + solid[split] * total[width - split]) % MOD;
            }
            solid[width] = (total[width] - cracked + MOD) % MOD;
        }
        return (int) solid[m];
    }

    private static long power(long base, int exponent) {
        long result = 1;
        while (exponent > 0) {
            if ((exponent & 1) == 1) {
                result = result * base % MOD;
            }
            base = base * base % MOD;
            exponent >>= 1;
        }
        return result;
    }
}
```

## 11. Code walkthrough

- Each width receives every possible last block once.
- power uses binary exponentiation with modular squares.
- The cracked accumulator is reduced term by term, and adding MOD before remainder yields a nonnegative solid count.

## 12. Detailed dry run

### Input

```text
1
2 4
```

### Initial state

row[0]=1. The height is two, so total[w]=row[w]² modulo M.

### Step-by-step execution

| Step | Current element/state | Operation | Updated state | Result |
|---:|---|---|---|---|
| 1 | Width 1 | One row tiling, no split | Total 1, cracked 0 | Solid 1 |
| 2 | Width 2 | Two row tilings, split 1 | Total 4, cracked 1×1 | Solid 3 |
| 3 | Width 3 | Four row tilings, splits 1 and 2 | Total 16, cracked 1×4 + 3×1 = 7 | Solid 9 |
| 4 | Width 4 | Eight row tilings, splits 1 to 3 | Total 64, cracked 1×16 + 3×4 + 9×1 = 37 | Solid 27 |

### Final output

```text
27
```

## 13. Proof of correctness

Removing a final block partitions row tilings by its legal width, establishing the row recurrence. The power counts independent row choices. For a cracked wall with leftmost seam i, cutting at that seam gives one solid width-i wall and one arbitrary width-(w−i) wall. Conversely those two pieces concatenate to a wall whose first seam is i. This bijection makes the summed products disjoint and exhaustive. Increasing width starts with the crack-free width-one case and preserves the recurrence at every width.

## 14. Time and space complexity analysis

### Time complexity

n is height, m is width, and R(m) is the row count in the baseline. Row construction costs O(m), exponentiation O(m log(n+1)), and the split loops O(m²).

### Space complexity

Each of the three arrays holds m+1 residues. Iterative exponentiation uses constant local state, so auxiliary space is O(m).

### Approach comparison

| Approach | Time | Auxiliary space | Trade-off |
|---|---|---|---|
| Baseline | O(n·m·R(m)ⁿ) | O(nm + mR(m)) | Useful as an independent small-input checker |
| Seam inclusion–exclusion | O(m·2ᵐ + m log(n+1)) | O(m) | Handles overlaps, with exponential subsets |
| Recommended | O(m² + m log(n+1)) | O(m) | Polynomial work with unique crack decomposition |

## 15. Edge cases and boundary conditions

- At width one every height yields one solid wall.
- At height one the wall is solid only when a single legal block spans it.
- Residue subtraction may go negative before modular normalization.

## 16. Test cases and expected results

The fixtures below ran locally on all three Java runtimes. Input and output cells preserve line order.

| Test case | Input | Expected output | Purpose | Verification |
|---|---|---|---|---|
| TC01 | 4<br>2 2<br>3 2<br>2 3<br>4 4 | 3  <br>7  <br>9  <br>3375 | Official sample | TESTED |
| TC02 | 1<br>1000 1 | 1 | Width one at maximum height | TESTED |
| TC03 | 1<br>1 4 | 1 | One row can use one block | TESTED |
| TC04 | 1<br>1 5 | 0 | One row wider than a block | TESTED |
| TC05 | 1<br>2 4 | 27 | Detailed dry run | TESTED |
| TC06 | Maximum width with no solid single-row wall (generated) | 0 | Maximum width with no solid single-row wall | TESTED |

## 17. Common mistakes and interview pitfalls

- Using total[split] on the left counts walls with an earlier crack again.
- Using int multiplication overflows before taking the modulus.
- Treating an interior seam in a single row as a wall-level crack excludes valid walls.

## 18. Interview follow-up questions and answers

- **How do the recurrences change for a different set of block widths?** Sum row tilings over that set. The total and first-crack formulas are unchanged.
- **Can multiple queries share work?** Reuse row counts for all heights and solid/total tables for repeated heights.
- **Why does ordering of rows matter?** Rows occupy distinct vertical levels, so tiling choices multiply independently.

## 19. Key takeaways and revision notes

Count unrestricted configurations, then subtract a disjoint family by using the first violation.

- Time O(m² + m log(n+1)).
- Auxiliary space O(m).

## 20. References and validation status

- Official specification and Java starter. [HackerRank — Lego Blocks](https://www.hackerrank.com/challenges/lego-blocks/problem)
- **VERIFIED**. The public statement and Java submission contract agree for the implemented behavior.
- **COMPILED**. JDK 17 compiled the code in Java 8 and Java 17 release modes.
- **TESTED**. 1 official sample fixture(s), 3 additional fixture(s), the dry run and 1 stress or numeric-width fixture(s) passed on each of Java 8, 17 and 21.
- **DIFFERENTIAL_TESTED**. 100 generated comparisons passed on each JVM with seed 1729. The reference used explicit row tiling enumeration and intersection of all row seam masks.
- HackerRank acceptance **UNVERIFIED**. No platform submission was made.
