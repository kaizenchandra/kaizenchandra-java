# Problem 93: Grid Challenge

## 1. Problem overview

| Attribute | Details |
|---|---|
| Problem number | 93 |
| Platform | HackerRank |
| Problem title | Grid Challenge |
| Difficulty | Easy |
| Category | Sorting |
| Primary pattern | Row histogram and column monotonicity |
| Secondary patterns | Canonical row ordering |
| Data structures | Alphabet buckets and previous row |
| Programming language | Java |
| Java compatibility | Java 17 target. Executed locally on Java 8, 17, and 21. |
| Optimal time complexity | O(N + R U) |
| Auxiliary space complexity | O(C + U) |
| Problem URL | [Official HackerRank challenge](https://www.hackerrank.com/challenges/grid-challenge/problem) |
| Verification status | Verified |

## 2. Problem statement

Sort the letters within each row ascending. Return YES if the resulting columns also ascend from top to bottom, otherwise NO.

## 3. Constraints

- 1 ≤ t ≤ 100.
- The public input describes n square rows with 1 ≤ n ≤ 100.
- Characters are lowercase English letters.

Each row’s ascending order is uniquely determined by its multiset. A histogram yields the row’s sorted sequence without comparisons.

## 4. Input and output format

### Input format

Read t, then n and n lowercase lines per case.

### Output format

Return YES when all columns are nondecreasing after the rows are sorted, else NO.

### Function signature

```java
public static String gridChallenge(List<String> grid)
```

### Sample input

The first official sample is shown below.

```text
1
5
ebacd
fghij
olmkn
trpqs
xywuv
```

### Sample output

```text
YES
```

### Sample explanation

Sorting the sample rows yields abcde, fghij, klmno, pqrst and uvwxy, which makes every column ascend.

## 5. Interview explanation

I sort each row conceptually, but I do not need to keep the entire sorted grid. There are only twenty-six lowercase letters, so I count a row’s characters and generate them in alphabetical order from the bins. At each column I compare the next emitted letter against the entry from the previous sorted row. If the current letter is smaller, that column already fails and no later row can fix it. Otherwise I store the current letter in that same slot for the next row. Sorting a row only rearranges values within that row, so there is no alternative ascending order to try. Each previous-row cell is read once before replacement, so the previous-row buffer can be updated in place.

## 6. Algorithmic intuition and pattern recognition

Row sorting is canonical, so the remaining work is a validation pass. Adjacent comparisons in each column are sufficient for global order.

## 7. Approach 1 — Brute-force solution

### Intuition

Sort copied row arrays with a generic sort, then scan the columns.

### Algorithm

1. Copy each row and sort its characters.
2. Store sorted rows.
3. Compare adjacent values in each column.

### Pseudocode

```text
for row: sort copy
for adjacent rows: check every column
```

### Complexity

- Time O(R C log(C+1)).
- Auxiliary space O(RC).

### Limitations

Keeps all sorted rows and performs comparison sorting.

## 8. Approach 2 — Improved solution

Sort one primitive row at a time and compare to the preceding row. This reduces auxiliary space; alphabet counting removes the sorting factor.

## 9. Approach 3 — Optimal solution

### 9.1 Core insight

Once a sorted row is emitted, only its column values are needed to validate the next row.

### 9.2 Algorithm

1. Count letters in each row.
2. Emit its letters in sorted order by visiting the bins ascending.
3. Reject any comparison smaller than the stored previous row character.
4. Replace stored characters as the new row emits.

### 9.3 Data structure selection

One row buffer holds previous column values. A 26-slot histogram is reused.

### 9.4 Pseudocode

```text
for row:
    count letters
    for each letter emitted in sorted order:
        if letter<previous[column]: return NO
        previous[column]=letter
return YES
```

### 9.5 Algorithm visualization

The problem-specific trace in section 12 shows the state transitions.

## 10. Optimal Java code solution

Replace the supplied Result class and keep the driver. Put any imports above the class. 

```java
import java.util.Arrays;
import java.util.List;

class Result {
    public static String gridChallenge(List<String> grid) {
        char[] previous = new char[grid.get(0).length()];
        int[] frequency = new int[26];
        for (String row : grid) {
            Arrays.fill(frequency, 0);
            for (int i = 0; i < row.length(); i++) {
                frequency[row.charAt(i) - 'a']++;
            }
            int column = 0;
            for (int letter = 0; letter < frequency.length; letter++) {
                char current = (char) ('a' + letter);
                for (int copy = 0; copy < frequency[letter]; copy++) {
                    if (current < previous[column]) {
                        return "NO";
                    }
                    previous[column++] = current;
                }
            }
        }
        return "YES";
    }
}
```

## 11. Code walkthrough

The previous array begins with zero characters, below every allowed letter, so the first row cannot fail. Each column is only written after its old value is compared.

## 12. Detailed dry run

### Input

```text
1
3
cba
agd
feh
```

### Initial state

Previous row buffer initially contains three sentinel zeros.

### Step-by-step execution

| Raw row | Sorted emission | Comparison result |
|---|---|---|
| cba | abc | install abc |
| agd | adg | columns 0,1,2 all pass |
| feh | efh | e≥a, f≥d, h≥g |

### Final output

```text
YES
```

## 13. Proof of correctness

Each row’s frequency array reconstructs the only nondecreasing arrangement of its multiset. With the previous emitted row stored, every comparison checks exactly one adjacent vertical pair. The arrays are processed in row order, so all adjacent pairs are checked if there is no failure. A column is nondecreasing iff every adjacent pair is nondecreasing. No row rearrangement alternative can change these canonical rows.

## 14. Time and space complexity analysis

R is the row count, C is the column count, N=RC is the number of input characters and U=26.

### Time complexity

Counting and emitting each row costs O(C+U), for O(N+RU). With the fixed alphabet this is Θ(N).

### Space complexity

The previous row occupies C characters and the histogram has U integers. The input strings are not mutated.

### Approach comparison

| Approach | Time | Auxiliary space | Advantages | Limitations |
|---|---|---|---|---|
| Baseline | O(R C log(C+1)) | O(RC) | Direct correctness reference | Keeps all sorted rows and performs comparison sorting. |
| Sort one row at a time | O(R C log(C+1)) | O(C) | Supports an arbitrary alphabet | Uses comparison sorting on each row |
| Recommended | O(N + R U) | O(C + U) | Once a sorted row is emitted, only its column values are needed to validate the next row. | Uses the verified input contract |

## 15. Edge cases and boundary conditions

- A singleton row is automatically valid.
- Equal letters can appear vertically.
- Any one inverted column requires NO.
- Reordering entire rows is forbidden.

## 16. Test cases and expected results

Slashes in test inputs and outputs separate lines. Additional expected results were independently derived and then compared through the Java driver.

| Test | Input | Expected output | Purpose | Verification |
|---|---|---|---|---|
| TC01 | `1 / 5 / ebacd / fghij / olmkn / trpqs / xywuv` | `YES` | Official sample 1 | TESTED |
| TC02 | `1 / 1 / z` | `YES` | Singleton | TESTED |
| TC03 | `1 / 2 / ba / ab` | `YES` | Vertical equality | TESTED |
| TC04 | `1 / 2 / zz / aa` | `NO` | Inverted column | TESTED |
| TC05 | `1 / 3 / cba / agd / feh` | `YES` | Unsorted rows can work | TESTED |

## 17. Common mistakes and interview pitfalls

- Do not sort each column again.
- Check with <, not ≤.
- Clear the histogram for every row.

## 18. Interview follow-up questions and answers

- What if the alphabet is much larger? Use comparison sort or ordered counts per row.
- Can you stream from input? Yes, only the previous processed row must remain.
- What if row permutation were also legal? This would be a different feasibility problem.

## 19. Key takeaways and revision notes

Sort within rows and compare adjacent rows at matching columns. Time O(N + R U), extra space O(C + U).

## 20. References and validation status

- Specification **VERIFIED**. The canonical challenge page supplies the problem statement, difficulty, constraints, examples, and Java starter. [Official HackerRank challenge](https://www.hackerrank.com/challenges/grid-challenge/problem).
- Compilation **COMPILED**. JDK 17 compiled Java 8 and Java 17 builds, which ran locally on Java 8, 17, and 21.
- Samples and additional cases **TESTED**. 1 official sample set, 4 additional cases, the dry run, and 0 separate stress cases passed.
- Differential testing **DIFFERENTIAL_TESTED**. 100 generated comparisons passed with seed 1729. Reference method — Sort complete row copies and independently inspect each full column.
- HackerRank submission **UNVERIFIED**. No submission was made.
