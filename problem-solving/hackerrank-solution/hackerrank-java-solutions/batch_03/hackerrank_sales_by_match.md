# Problem 59: Sales by Match

## 1. Problem overview

| Attribute | Details |
|---|---|
| Problem number | 59 |
| Platform | HackerRank |
| Problem title | Sales by Match |
| Difficulty | Easy |
| Category | Arrays |
| Primary pattern | Parity per color |
| Secondary patterns | Frequency accounting |
| Data structures | Boolean array for 100 colors |
| Programming language | Java |
| Java compatibility | Java 17 target. Executed locally on Java 8, 17, and 21. |
| Optimal time complexity | O(n) |
| Auxiliary space complexity | O(1) |
| Problem URL | [Official HackerRank challenge](https://www.hackerrank.com/challenges/sock-merchant/problem) |
| Verification status | Verified |

## 2. Problem statement

Count how many disjoint pairs of socks can be formed if members of each pair must have the same integer color.

## 3. Constraints

- 1 ≤ n ≤ 100.
- Every color is in 1..100.

A direct color index avoids hashing. Only one unmatched occurrence per color needs to be remembered.

## 4. Input and output format

### Input format

Read n and then n color values.

### Output format

Return the number of matched pairs as int.

### Function signature

```java
public static int sockMerchant(int n, List<Integer> ar)
```

### Sample input

The first official sample is shown below.

```text
9
10 20 20 10 10 30 50 10 20
```

### Sample output

```text
3
```

### Sample explanation

Color 10 contributes two pairs and color 20 contributes one. Other colors do not contribute a pair.

## 5. Interview explanation

I break the pile into independent color groups. A group of frequency f can produce floor(f divided by two) pairs. I could count every group first, but it is enough to remember whether each color currently has one unmatched sock. The first occurrence sets its flag. The next one consumes that unmatched sock, increments the result, and clears the flag. This pairs all possible occurrences in each color regardless of input order. Because colors are between one and one hundred, I use a fixed boolean array. Every sock is processed once, and with the verified color range the auxiliary space is constant. A third sock of a color opens a new pair instead of increasing the completed pair count immediately.

## 6. Algorithmic intuition and pattern recognition

Pair formation only depends on parity of the previous frequency. This is a streaming variant of counting and dividing a histogram by two.

## 7. Approach 1 — Brute-force solution

### Intuition

Find and mark a matching partner for each unpaired sock.

### Algorithm

1. Visit unpaired socks in input order.
2. Search the rest for the same color.
3. Mark the two used when a match is found.

### Pseudocode

```text
for each unmatched i:
    scan later unmatched positions for first equal color
```

### Complexity

- Time O(n²).
- Auxiliary space O(n).

### Limitations

Most comparisons look at unrelated colors.

## 8. Approach 2 — Improved solution

Build an integer histogram and sum floor(count/2) over the color domain. This has the same O(n) time for fixed color count and is convenient when reporting each frequency.

## 9. Approach 3 — Optimal solution

### 9.1 Core insight

The next arrival completes a pair exactly when an unmatched sock of that color exists.

### 9.2 Algorithm

1. Allocate one unmatched flag per valid color.
2. For each sock, count one pair if the flag is set.
3. Toggle the flag.

### 9.3 Data structure selection

Index the boolean array directly with the verified one-based color value.

### 9.4 Pseudocode

```text
for color in socks:
    if unmatched[color]: pairs++
    toggle unmatched[color]
```

### 9.5 Algorithm visualization

The problem-specific trace in section 12 shows the state transitions.

## 10. Optimal Java code solution

Replace the supplied Result class and keep the driver. Put any imports above the class. 

```java
import java.util.List;

class Result {
    public static int sockMerchant(int n, List<Integer> ar) {
        boolean[] unmatched = new boolean[101];
        int pairs = 0;
        for (int color : ar) {
            if (unmatched[color]) {
                pairs++;
            }
            unmatched[color] = !unmatched[color];
        }
        return pairs;
    }
}
```

## 11. Code walkthrough

The count happens before toggling. This makes occurrences 2,4,6,… contribute one pair each.

## 12. Detailed dry run

### Input

```text
6
3 7 3 3 7 7
```

### Initial state

All colors have no pending sock.

### Step-by-step execution

| Color | Unmatched colors after arrival | Total pairs |
|---|---|---|
| 3 | {3} | 0 |
| 7 | {3,7} | 0 |
| 3 | {7} | 1 |
| 3 | {3,7} | 1 |
| 7 | {3} | 2 |
| 7 | {3,7} | 2 |

### Final output

```text
2
```

## 13. Proof of correctness

Within a color, every two arrivals can form one disjoint pair, and no solution can form more than floor(f/2) pairs from f socks. The flag starts false and toggles on each arrival, so the method adds exactly once for each even-numbered arrival of that color. Summing across independent color groups meets their combined upper bound.

## 14. Time and space complexity analysis

Let n be the sock count.

### Time complexity

Every element causes one constant-time update. The fixed 101-entry allocation does not grow with n.

### Space complexity

The boolean array takes constant space for the verified domain.

### Approach comparison

| Approach | Time | Auxiliary space | Advantages | Limitations |
|---|---|---|---|---|
| Baseline | O(n²) | O(n) | Direct correctness reference | Most comparisons look at unrelated colors. |
| Frequency histogram | O(n+U) | O(U) | Retains raw counts | Scans the color domain U |
| Recommended | O(n) | O(1) | The next arrival completes a pair exactly when an unmatched sock of that color exists. | Uses the verified input contract |

## 15. Edge cases and boundary conditions

- A singleton gives zero.
- Three copies of the same color give one pair.
- Color 100 is a valid index.

## 16. Test cases and expected results

Slashes in test inputs and outputs separate lines. Additional expected results were independently derived and then compared through the Java driver.

| Test | Input | Expected output | Purpose | Verification |
|---|---|---|---|---|
| TC01 | `9 / 10 20 20 10 10 30 50 10 20` | `3` | Official sample 1 | TESTED |
| TC02 | `1 / 100` | `0` | One endpoint color | TESTED |
| TC03 | `4 / 1 2 3 100` | `0` | All distinct | TESTED |
| TC04 | `5 / 100 100 100 100 100` | `2` | Odd count of one color | TESTED |
| TC05 | `6 / 3 7 3 3 7 7` | `2` | Interleaved | TESTED |

## 17. Common mistakes and interview pitfalls

- Do not count all pairs of distinct positions because a sock can be used only once.
- Remember to clear the flag on the second occurrence.
- Preserve the top index in the array.

## 18. Interview follow-up questions and answers

- How would a sparse unrestricted color range change it? Use a HashSet of unmatched colors.
- What if groups require three socks? Track frequency modulo three.
- Can you return the actual matching positions? Retain the unmatched index for each color.

## 19. Key takeaways and revision notes

Each even arrival of a color completes one pair. Time O(n), extra space O(1).

## 20. References and validation status

- Specification **VERIFIED**. The canonical challenge page supplies the problem statement, difficulty, constraints, examples, and Java starter. [Official HackerRank challenge](https://www.hackerrank.com/challenges/sock-merchant/problem).
- Compilation **COMPILED**. JDK 17 compiled Java 8 and Java 17 builds, which ran locally on Java 8, 17, and 21.
- Samples and additional cases **TESTED**. 1 official sample sets, 4 additional cases, the dry run, and 0 separate stress cases passed.
- Differential testing **DIFFERENTIAL_TESTED**. 100 generated comparisons passed with seed 1729. Reference method — Count full color frequencies and divide by two.
- HackerRank submission **UNVERIFIED**. No submission was made.
