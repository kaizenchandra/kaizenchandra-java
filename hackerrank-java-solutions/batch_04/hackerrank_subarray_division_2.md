# Problem 82: Subarray Division 2

## 1. Problem overview

| Attribute | Details |
|---|---|
| Problem number | 82 |
| Platform | HackerRank |
| Problem title | Subarray Division 2 |
| Difficulty | Easy |
| Category | Sliding windows |
| Primary pattern | Fixed-length rolling sum |
| Secondary patterns | Prefix-sum alternative |
| Data structures | Two iterators and scalar counters |
| Programming language | Java |
| Java compatibility | Java 17 target. Executed locally on Java 8, 17, and 21. |
| Optimal time complexity | O(n) |
| Auxiliary space complexity | O(1) |
| Problem URL | [Official HackerRank challenge](https://www.hackerrank.com/challenges/three-month-preparation-kit-the-birthday-bar/problem) |
| Verification status | Verified |

## 2. Problem statement

Count contiguous segments of exactly m squares whose values add up to d. Overlapping segments can both qualify.

## 3. Constraints

- 1 ≤ n ≤ 100.
- Each square has value from 1 through 5.
- 1 ≤ d ≤ 31 and 1 ≤ m ≤ 12.

The length is fixed rather than chosen dynamically. Adjacent windows share every element except the outgoing and incoming squares.

## 4. Input and output format

### Input format

Read n, then n space-separated square values, then d and m.

### Output format

Return the count of qualifying segments.

### Function signature

```java
public static int birthday(List<Integer> s, int d, int m)
```

### Sample input

This stdin is reconstructed from the worked example on the exact Subarray Division 2 challenge page.

```text
5
2 2 1 3 2
4 2
```

### Sample output

```text
2
```

### Sample explanation

For [2,2,1,3,2] and target 4 at length 2, the first and third windows qualify.

## 5. Interview explanation

I use a fixed-length sliding window because the task asks about contiguous segments of one exact length. I add each new value as I scan. If it brings the total number of seen elements above the window size, I subtract the next outgoing value using a second iterator. I only compare the sum once the window contains exactly m items. Each ending position then corresponds to one candidate segment. The same recurrence works with overlapping windows because only the first item leaves. I use iterators rather than assuming that the supplied Java list supports constant-time random access. The result is linear time and constant extra state. If the requested window is longer than the input, I never reach the comparison step and return zero.

## 6. Algorithmic intuition and pattern recognition

Fixed-width segment aggregates usually admit an add-one, remove-one update. This holds for signed values too, unlike many variable-width windows.

## 7. Approach 1 — Brute-force solution

### Intuition

Sum every length-m segment independently.

### Algorithm

1. For each candidate start, scan the next m values.
2. Compare the sum to d.
3. Increment if it matches.

### Pseudocode

```text
for start from 0 through n-m: count if sum of next m values == d
```

### Complexity

- Time O(nm).
- Auxiliary space O(1) excluding list-index costs.

### Limitations

Every overlapping window recomputes most of the same values.

## 8. Approach 2 — Improved solution

Prefix sums allow O(1) sums for arbitrary windows after O(n) preprocessing and O(n) additional space. Here one window length only needs a running sum.

## 9. Approach 3 — Optimal solution

### 9.1 Core insight

Adjacent windows differ by exactly one outgoing and one incoming value.

### 9.2 Algorithm

1. Iterate from the beginning, adding the incoming value.
2. Once the processed count exceeds m, remove the next outgoing value.
3. Compare the sum whenever the window has reached length m.

### 9.3 Data structure selection

Use two sequential iterator cursors on the same unchanged list.

### 9.4 Pseudocode

```text
sum=0; seen=0
for value in list:
    add value, increment seen
    if seen>m: subtract next outgoing value
    if seen>=m and sum==d: count++
```

### 9.5 Algorithm visualization

The problem-specific trace in section 12 shows the state transitions.

## 10. Optimal Java code solution

Replace the supplied Result class and keep the driver. Put any imports above the class. 

```java
import java.util.Iterator;
import java.util.List;

class Result {
    public static int birthday(List<Integer> s, int d, int m) {
        Iterator<Integer> outgoing = s.iterator();
        int sum = 0;
        int seen = 0;
        int ways = 0;
        for (int value : s) {
            sum += value;
            if (++seen > m) {
                sum -= outgoing.next();
            }
            if (seen >= m && sum == d) {
                ways++;
            }
        }
        return ways;
    }
}
```

## 11. Code walkthrough

The outgoing iterator does not advance until the first full window has been counted. The code first removes any excess, then compares.

## 12. Detailed dry run

### Input

```text
6
1 2 1 2 3 1
4 3
```

### Initial state

Both cursors are at the start. The sum and count are zero.

### Step-by-step execution

| End index | Current eligible window | Sum | Count |
|---|---|---|---|
| 0 | not full | 1 | 0 |
| 1 | not full | 3 | 0 |
| 2 | [1,2,1] | 4 | 1 |
| 3 | [2,1,2] | 5 | 1 |
| 4 | [1,2,3] | 6 | 1 |
| 5 | [2,3,1] | 6 | 1 |

### Final output

```text
1
```

## 13. Proof of correctness

After the first i values have been processed, sum equals the final min(i,m) values of that prefix. The invariant is initialized at zero and preserved by adding the new last value and removing the oldest when necessary. Every length-m segment corresponds to exactly one ending position with i≥m. The method counts exactly those positions at which the invariant gives sum d.

## 14. Time and space complexity analysis

n is the number of squares and m the window length.

### Time complexity

The incoming cursor advances n times and the outgoing one at most n−m times, giving Θ(n).

### Space complexity

Two cursors and constant scalar state are auxiliary. The source list is not copied.

### Approach comparison

| Approach | Time | Auxiliary space | Advantages | Limitations |
|---|---|---|---|---|
| Baseline | O(nm) | O(1) excluding list-index costs | Direct correctness reference | Every overlapping window recomputes most of the same values. |
| Prefix sums | O(n) | O(n) | Supports arbitrary interval sums | Stores all prefixes |
| Recommended | O(n) | O(1) | Adjacent windows differ by exactly one outgoing and one incoming value. | Uses the verified input contract |

## 15. Edge cases and boundary conditions

- m=1 counts individual occurrences of d.
- m>n returns zero.
- Consecutive overlapping matches count separately.

## 16. Test cases and expected results

Slashes in test inputs and outputs separate lines. Additional expected results were independently derived and then compared through the Java driver.

| Test | Input | Expected output | Purpose | Verification |
|---|---|---|---|---|
| TC01 | `5 / 2 2 1 3 2 / 4 2` | `2` | Official worked example 1 | TESTED |
| TC02 | `1 / 4 / 4 1` | `1` | Single square | TESTED |
| TC03 | `2 / 1 1 / 3 3` | `0` | Requested length too large | TESTED |
| TC04 | `5 / 1 1 1 1 1 / 2 2` | `4` | All windows match | TESTED |
| TC05 | `6 / 1 2 1 2 3 1 / 4 3` | `1` | Only first full window matches | TESTED |

## 17. Common mistakes and interview pitfalls

- Compare only full windows.
- Subtract the outgoing element before checking.
- Do not shrink or grow based on whether the current sum exceeds d.

## 18. Interview follow-up questions and answers

- What if the input is a one-shot stream? Keep the last m observations in a circular buffer.
- What if there are many query lengths? Prefix sums can support access to any individual window.
- What if elements can be negative? The same fixed-width update still works.

## 19. Key takeaways and revision notes

Slide a fixed-width sum by adding one element and subtracting one. Time O(n), extra space O(1).

## 20. References and validation status

- Specification **VERIFIED**. The three-month preparation kit supplies the exact title Subarray Division 2 and the verified Java contract. Its public page gives a worked example; the guide encodes that example as stdin. [Official HackerRank challenge](https://www.hackerrank.com/challenges/three-month-preparation-kit-the-birthday-bar/problem).
- Compilation **COMPILED**. JDK 17 compiled Java 8 and Java 17 builds, which ran locally on Java 8, 17, and 21.
- Samples and additional cases **TESTED**. 1 official worked example fixture, 4 additional cases, the dry run, and 0 separate stress cases passed.
- Differential testing **DIFFERENTIAL_TESTED**. 100 generated comparisons passed with seed 1729. Reference method — Recompute the sum of each fixed-width slice independently.
- HackerRank submission **UNVERIFIED**. No submission was made.
