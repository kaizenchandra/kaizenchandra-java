# Problem 141: Matrix Layer Rotation

## 1. Problem overview

| Attribute | Details |
|---|---|
| Problem number | 141 |
| Platform | HackerRank |
| Problem title | Matrix Layer Rotation |
| Difficulty | Hard |
| Category | Arrays |
| Primary pattern | Cyclic ring indexing |
| Secondary patterns | Modular arithmetic, perimeter traversal |
| Data structures | Primitive matrix copy, two perimeter buffers |
| Programming language | Java |
| Java compatibility | Java 17 target, tested on Java 8, 17 and 21 |
| Optimal time complexity | O(RC) |
| Auxiliary space complexity | O(RC) |
| Problem URL | [Official challenge](https://www.hackerrank.com/challenges/matrix-rotation-algo/problem) |
| Verification status | Verified |

## 2. Problem statement

Rotate each concentric ring of a rectangular matrix counterclockwise by r steps, independently of the other rings. Print the resulting matrix.

## 3. Constraints

Both dimensions are 2–300, min(R,C) is even, r is 1–10⁹ and entries are 1–10⁸. The even minimum dimension means every cell belongs to a ring.

## 4. Input and output format

### Input format

Read R C r, then R rows of C integers.

### Output format

Print the rotated matrix, one space-separated row per line. The method returns void.

### Function signature

```java
public static void matrixRotation(List<List<Integer>> matrix, int r)
```

### Sample input

Official sample.

```text
4 4 2
1 2 3 4
5 6 7 8
9 10 11 12
13 14 15 16
```

### Sample output

```text
3 4 8 12
2 11 10 16
1 7 6 15
5 9 13 14
```

### Sample explanation

The 4×4 matrix has a length-12 outer ring and a length-4 inner ring. Shifting each by two gives the stated result, with 3 in its top-left corner and 11 in its next layer's top-left.

## 5. Interview explanation

I treat each layer as a circular sequence. Starting at its top-left, I list positions clockwise and include each corner just once. A counterclockwise rotation moves old index i toward lower indices, so the value at destination i comes from old index i plus the shift, taken modulo the ring's length. I can reduce the potentially huge rotation count modulo that length before writing anything. I extract the old values first so assignments do not overwrite a later source. The same perimeter buffers can be reused for every layer. Each input cell is copied, read, written and printed a constant number of times, which is linear in the matrix size and matches the amount of output. The top edge of the outer ring makes a useful check: after one counterclockwise step, its leftmost cell takes the value immediately to its right.

## 6. Algorithmic intuition and pattern recognition

A ring is a cycle even when the matrix is rectangular. Rotation depends only on the remainder of r for that ring, not the number of full cycles.

## 7. Approach 1 — Brute-force solution

### Intuition

Repeat a one-position rotation r times on every ring.

### Algorithm

1. For each step move every ring value to its next counterclockwise position.
2. Preserve originals during each simultaneous shift.
3. Print the final matrix.

### Pseudocode

```text
repeat r times:
    for each ring:
        move each cell one counterclockwise position
```

### Complexity

Time O(rRC). Auxiliary space O(RC).

### Limitations

A billion rotations make repeatedly touching every cell impractical.

## 8. Approach 2 — Improved solution

Reduce r modulo each ring length, then repeat only the reduced number of single-step rotations.

Time O(RC(R+C)) worst case. Auxiliary space O(RC). Modulo removes full cycles. Direct indexed assignment removes the remaining dependence on the reduced count.

## 9. Approach 3 — Optimal solution

### 9.1 Core insight

Enumerating clockwise positions turns counterclockwise rotation into a direct read from a clockwise offset.

### 9.2 Algorithm

1. Copy the input matrix into primitive coordinates.
2. For each layer enumerate its clockwise perimeter without duplicated corners.
3. Extract the perimeter values and reduce r modulo its length.
4. Write destination i using saved value at (i+shift) modulo length.

### 9.3 Data structure selection

Use flattened perimeter position IDs to encode row and column. The ring array holds immutable-for-this-write source values.

### 9.4 Pseudocode

```text
for layer:
    positions = clockwise perimeter of layer
    source = values along positions
    shift = r mod positions.length
    for i: matrix[positions[i]] = source[(i+shift) mod length]
```

### 9.5 Algorithm visualization

```mermaid
flowchart TD
    A[Choose next matrix layer] --> B[List its perimeter clockwise]
    B --> C[Copy original values and reduce shift by ring length]
    C --> D[Read each destination from the shifted source index]
    D --> E{Another layer?}
    E -->|Yes| A
    E -->|No| F[Print all matrix rows]
```

## 10. Optimal Java code solution

Replace the supplied `Result` class with the class below. Put its imports with the starter imports and retain the supplied driver.

```java
import java.util.*;

class Result {
    public static void matrixRotation(List<List<Integer>> matrix, int r) {
        int rows = matrix.size();
        int columns = matrix.get(0).size();
        int[][] values = new int[rows][columns];
        int row = 0;
        for (List<Integer> entries : matrix) {
            int column = 0;
            for (int value : entries) {
                values[row][column++] = value;
            }
            row++;
        }
        int[] positions = new int[2 * (rows + columns) - 4];
        int[] ring = new int[positions.length];
        for (int layer = 0; layer < Math.min(rows, columns) / 2; layer++) {
            int top = layer;
            int left = layer;
            int bottom = rows - 1 - layer;
            int right = columns - 1 - layer;
            int length = 0;
            for (int c = left; c < right; c++) {
                positions[length++] = top * columns + c;
            }
            for (int i = top; i < bottom; i++) {
                positions[length++] = i * columns + right;
            }
            for (int c = right; c > left; c--) {
                positions[length++] = bottom * columns + c;
            }
            for (int i = bottom; i > top; i--) {
                positions[length++] = i * columns + left;
            }

            for (int i = 0; i < length; i++) {
                int position = positions[i];
                ring[i] = values[position / columns][position % columns];
            }
            int shift = r % length;
            for (int i = 0; i < length; i++) {
                int position = positions[i];
                values[position / columns][position % columns] = ring[(i + shift) % length];
            }
        }
        for (int[] entries : values) {
            StringBuilder line = new StringBuilder();
            for (int value : entries) {
                if (line.length() != 0) {
                    line.append(' ');
                }
                line.append(value);
            }
            System.out.println(line);
        }
    }
}
```

## 11. Code walkthrough

- Each side loop includes its starting corner and omits its ending corner.
- Two buffers allocated for the largest ring are reused for all inner rings.
- Flattening row and column positions avoids point objects.

## 12. Detailed dry run

### Input

```text
2 4 2
1 2 3 4
5 6 7 8
```

### Initial state

The single clockwise ring has values [1,2,3,4,8,7,6,5]. Length is eight, shift is two.

### Step-by-step execution

| Step | Current element/state | Operation | Updated state | Result |
|---:|---|---|---|---|
| 1 | Destinations 0–3 | Read offsets 2–5 | First row receives 3,4,8,7 | Top row ready |
| 2 | Destinations 4–7 | Read offsets 6,7,0,1 | Clockwise bottom order receives 6,5,1,2 | Ring ready |
| 3 | Print row-major | Bottom row is opposite traversal direction | Bottom row 2,1,5,6 | Final |

### Final output

```text
3 4 8 7
2 1 5 6
```

## 13. Proof of correctness

The four side loops enumerate each boundary cell of a layer exactly once. Each input cell has a unique layer under the even minimum-dimension constraint. In clockwise perimeter order, one counterclockwise move sends position j to j−1 modulo length. After r such moves, destination i receives source (i+r) modulo length, the assignment performed using saved data. Layers are disjoint, so applying the assignment to all layers gives the required matrix.

## 14. Time and space complexity analysis

### Time complexity

Each one of RC cells is copied, processed in one perimeter and printed. Input values have bounded digit length. Total O(RC).

### Space complexity

The writable copy holds RC values and the reused perimeter buffers have O(R+C) entries. One output row is buffered at a time. Total auxiliary O(RC).

### Approach comparison

| Approach | Time | Auxiliary space | Trade-off |
|---|---|---|---|
| Baseline | O(rRC) | O(RC) | Direct physical-step simulation |
| Modulo step simulation | O(RC(R+C)) worst case | O(RC) | Eliminates full turns but repeats cell visits |
| Recommended | O(RC) | O(RC) | Reads and writes each ring once regardless of r |

## 15. Edge cases and boundary conditions

- Matrices with two rows or two columns have exactly one ring.
- Different ring lengths can give different effective shifts.
- A shift equal to a ring length leaves that ring unchanged.

## 16. Test cases and expected results

The fixtures below ran locally on all three Java runtimes. Input and output cells preserve line order.

| Test case | Input | Expected output | Purpose | Verification |
|---|---|---|---|---|
| TC01 | 4 4 2<br>1 2 3 4<br>5 6 7 8<br>9 10 11 12<br>13 14 15 16 | 3 4 8 12<br>2 11 10 16<br>1 7 6 15<br>5 9 13 14 | Official sample | TESTED |
| TC02 | 5 4 7<br>1 2 3 4<br>7 8 9 10<br>13 14 15 16<br>19 20 21 22<br>25 26 27 28 | 28 27 26 25<br>22 9 15 19<br>16 8 21 13<br>10 14 20 7<br>4 3 2 1 | Official sample | TESTED |
| TC03 | 2 2 3<br>1 1<br>1 1 | 1 1<br>1 1 | Official sample | TESTED |
| TC04 | 2 3 1<br>1 2 3<br>4 5 6 | 2 3 6<br>1 4 5 | One step on a rectangle | TESTED |
| TC05 | 2 2 4<br>1 2<br>3 4 | 1 2<br>3 4 | Full cycle | TESTED |
| TC06 | 2 4 2<br>1 2 3 4<br>5 6 7 8 | 3 4 8 7<br>2 1 5 6 | Detailed dry run | TESTED |
| TC07 | Maximum matrix and rotations (generated) | 12 12 12 12 12 12 12 12 … (300 lines) | Maximum matrix and rotations | TESTED |

## 17. Common mistakes and interview pitfalls

- Duplicating a corner changes the ring modulus and corrupts positions.
- Using i−shift with a clockwise array rotates in the opposite direction.
- Overwriting a ring before saving its input loses source values.

## 18. Interview follow-up questions and answers

- **How do you rotate clockwise?** Read from i−shift modulo length, or convert the shift to its complementary counterclockwise shift.
- **Can you avoid perimeter copies?** On a mutable matrix, use cycle decomposition of each cyclic shift and temporary storage for one cell.
- **What if the minimum dimension were odd?** Define how to handle any remaining middle row or column. The published constraints avoid that ambiguity.

## 19. Key takeaways and revision notes

Choose a consistent perimeter orientation and use modular source indices instead of repeat-step rotation.

- Time O(RC).
- Auxiliary space O(RC).

## 20. References and validation status

- Official specification and Java starter. [HackerRank — Matrix Layer Rotation](https://www.hackerrank.com/challenges/matrix-rotation-algo/problem)
- **VERIFIED**. The public statement and Java submission contract agree for the implemented behavior.
- **COMPILED**. JDK 17 compiled the code in Java 8 and Java 17 release modes.
- **TESTED**. 3 official sample or worked-example fixture(s), 2 additional fixture(s), the dry run and 1 stress or numeric-width fixture(s) passed on each of Java 8, 17 and 21.
- **DIFFERENTIAL_TESTED**. 100 generated comparisons passed on each JVM with seed 1729. The reference used repetition of single-step geometric neighbor moves on eligible rectangular layers.
- HackerRank acceptance **UNVERIFIED**. No platform submission was made.
