# Problem 144: Encryption

## 1. Problem overview

| Attribute | Details |
|---|---|
| Problem number | 144 |
| Platform | HackerRank |
| Problem title | Encryption |
| Difficulty | Medium |
| Category | Strings |
| Primary pattern | Implicit row-major grid and column scan |
| Secondary patterns | Index arithmetic, square-root dimensions |
| Data structures | Normalized string, output builder |
| Programming language | Java |
| Java compatibility | Java 17 target, tested on Java 8, 17 and 21 |
| Optimal time complexity | O(n) |
| Auxiliary space complexity | O(n) |
| Problem URL | [Official challenge](https://www.hackerrank.com/challenges/encryption/problem) |
| Verification status | Verified |

## 2. Problem statement

Remove ordinary spaces. Lay the characters into a row-major grid with dimensions bounded by the floor and ceiling of the square root of the length and choose the minimum feasible area. Read each column from top to bottom and separate columns by a single space.

## 3. Constraints

The public statement gives length 1–81 and lowercase letters or ASCII spaces. Grid dimensions use the normalized message length. The last row may be incomplete.

## 4. Input and output format

### Input format

Read one line of text.

### Output format

Return the encoded column groups separated by one space, without trailing spaces.

### Function signature

```java
public static String encryption(String s)
```

### Sample input

Official sample.

```text
haveaniceday
```

### Sample output

```text
hae and via ecy
```

### Sample explanation

The normalized haveaniceday has 12 characters and uses four columns. Reading column positions 0,4,8 yields hae, and the rest yield and, via and ecy.

## 5. Interview explanation

I remove spaces first, because they do not take up cells. For the remaining length L the permitted row and column counts lie between floor and ceiling of its square root, with rows no greater than columns. For a nonsquare length, the floor-sized square is too small and every feasible minimum-area choice therefore uses the ceiling as its column count. At a perfect square there is only one choice. I do not need to materialize rows. In row-major order, the indices for a column are its starting column plus repeated steps of the column count. I follow those indices until I reach the string length, which also handles the incomplete final row. The work is linear in the input and output sizes.

## 6. Algorithmic intuition and pattern recognition

A row-major grid is an implicit layout over consecutive indices. Moving down in one column adds a constant stride.

## 7. Approach 1 — Brute-force solution

### Intuition

Construct an actual grid with empty cells and read each column while skipping empty positions.

### Algorithm

1. Normalize the text and choose dimensions.
2. Fill a two-dimensional grid in row order.
3. Read it by columns with the required separators.

### Pseudocode

```text
fill grid row-major with normalized text
for each column: emit its nonempty chars downward
```

### Complexity

Time O(n). Auxiliary space O(n).

### Limitations

The grid is extra storage for a layout already encoded by the string indices.

## 8. Approach 2 — Improved solution

Split the normalized text into row substrings and read each column of those rows.

Time O(n). Auxiliary space O(n). That represents a partial final row naturally, but allocates row substrings that the stride method does not need.

## 9. Approach 3 — Optimal solution

### 9.1 Core insight

Use a width of ceil(sqrt(L)), then gather column c at c,c+width,c+2width and so on.

### 9.2 Algorithm

1. Remove all ASCII spaces.
2. Compute the column count from the normalized length.
3. For each column, append its strided characters.
4. Insert a single separator between consecutive groups.

### 9.3 Data structure selection

The normalized message remains a sequential string. StringBuilder accumulates the formatted output.

### 9.4 Pseudocode

```text
message = remove spaces(s)
width = ceil(sqrt(length(message)))
for col in 0..width-1:
    separate from prior group
    for i = col; i < length(message); i += width: emit message[i]
```

### 9.5 Algorithm visualization

Section 12 traces the strided indices for a normalized message with a short last row.

## 10. Optimal Java code solution

Replace the supplied `Result` class with the class below. Put its imports with the starter imports and retain the supplied driver.

```java
class Result {
    public static String encryption(String s) {
        String message = s.replace(" ", "");
        int length = message.length();
        int columns = (int) Math.ceil(Math.sqrt(length));
        StringBuilder answer = new StringBuilder(length + columns);
        for (int column = 0; column < columns; column++) {
            if (column != 0) {
                answer.append(' ');
            }
            for (int index = column; index < length; index += columns) {
                answer.append(message.charAt(index));
            }
        }
        return answer.toString();
    }
}
```

## 11. Code walkthrough

- replace removes literal spaces without treating its first argument as a regex.
- The initial column index stays within a nonempty first row.
- The loop bound avoids accessing nonexistent cells in the last row.

## 12. Detailed dry run

### Input

```text
abc de
```

### Initial state

The normalized text is abcde, with width 3 and rows abc and de.

### Step-by-step execution

| Step | Current element/state | Operation | Updated state | Result |
|---:|---|---|---|---|
| 1 | Column 0 | Read indices 0 and 3 | Group ad | ad |
| 2 | Column 1 | Read indices 1 and 4 | Group be | ad be |
| 3 | Column 2 | Read index 2; index 5 is outside | Group c | ad be c |

### Final output

```text
ad be c
```

## 13. Proof of correctness

For a nonsquare length L, floor(sqrt(L)) squared is too small, so the column count must be ceil(sqrt(L)). With that width, ceil(L/width) rows are feasible and minimal. A square length forces equal dimensions. In the row-major layout, index row·width+column is exactly the character at that grid cell if it lies below L. Stepping by width within each column therefore emits every character exactly once in the required order.

## 14. Time and space complexity analysis

### Time complexity

n is input length and L is normalized length. Normalizing costs O(n), and the column walks visit exactly L characters with O(sqrt(L)) separators. Total O(n).

### Space complexity

The normalized string has O(n) characters. The builder holds O(L) output characters, with no two-dimensional grid.

### Approach comparison

| Approach | Time | Auxiliary space | Trade-off |
|---|---|---|---|
| Baseline | O(n) | O(n) | Easy to visualize with explicit cells |
| List of row slices | O(n) | O(n) | Explicit representation of a partial row |
| Recommended | O(n) | O(n) | Writes the column groups from implicit indices |

## 15. Edge cases and boundary conditions

- A single letter returns unchanged.
- A square length has full columns of equal size.
- A partial last row shortens only the later groups.

## 16. Test cases and expected results

The fixtures below ran locally on all three Java runtimes. Input and output cells preserve line order.

| Test case | Input | Expected output | Purpose | Verification |
|---|---|---|---|---|
| TC01 | haveaniceday | hae and via ecy | Official sample | TESTED |
| TC02 | feedthedog | fto ehg ee dd | Official sample | TESTED |
| TC03 | chillout | clu hlt io | Official sample | TESTED |
| TC04 | a | a | Single character | TESTED |
| TC05 | abcd | ac bd | Square message | TESTED |
| TC06 | if man | ia fn m | Internal spaces and ragged row | TESTED |
| TC07 | abc de | ad be c | Detailed dry run | TESTED |
| TC08 | Maximum length square (generated) | aaaaaaaaa bbbbbbbbb cccc… (89 characters) | Maximum length square | TESTED |

## 17. Common mistakes and interview pitfalls

- Using the original length including spaces can choose the wrong width.
- Reading all rows of all columns without checking index bounds can include nonexistent cells.
- Trailing whitespace changes the requested group format.

## 18. Interview follow-up questions and answers

- **How could you decrypt the result?** Use the group lengths and column order to assign characters back to strided positions.
- **What if every whitespace character should be removed?** Change normalization to the required definition; the grid arithmetic stays the same.
- **Why is the number of rows unnecessary in Java?** The normalized length bounds the row-major offsets directly.

## 19. Key takeaways and revision notes

Use the ceiling square-root width and read an implicit row-major layout by constant strides.

- Time O(n).
- Auxiliary space O(n).

## 20. References and validation status

- Official specification and Java starter. [HackerRank — Encryption](https://www.hackerrank.com/challenges/encryption/problem)
- **VERIFIED**. The public statement and Java submission contract agree for the implemented behavior.
- **COMPILED**. JDK 17 compiled the code in Java 8 and Java 17 release modes.
- **TESTED**. 3 official sample or worked-example fixture(s), 3 additional fixture(s), the dry run and 1 stress or numeric-width fixture(s) passed on each of Java 8, 17 and 21.
- **DIFFERENTIAL_TESTED**. 100 generated comparisons passed on each JVM with seed 1729. The reference used building padded rows and transposing the character grid.
- HackerRank acceptance **UNVERIFIED**. No platform submission was made.
