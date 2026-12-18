# Problem 183: Equalize the Array

## 1. Problem overview

| Attribute | Details |
|---|---|
| Problem number | 183 |
| Platform | HackerRank |
| Problem title | Equalize the Array |
| Difficulty | Easy |
| Category | Hashing |
| Primary pattern | Maximum frequency |
| Secondary patterns | Direct-address counts |
| Data structures | Frequency array over the verified values |
| Programming language | Java |
| Java compatibility | Java 17 target, tested on Java 8, 17 and 21 |
| Optimal time complexity | O(n+U) |
| Auxiliary space complexity | O(U) |
| Problem URL | [Official challenge](https://www.hackerrank.com/challenges/equality-in-a-array/problem) |
| Verification status | Verified |

## 2. Problem statement

Delete as few entries as possible so that every remaining value is equal.

## 3. Constraints

The input has 1–100 entries, with values from 1 through 100.

## 4. Input and output format

### Input format

Read n followed by the n values.

### Output format

Return the minimum number of deletions.

### Function signature

```java
public static int equalizeArray(List<Integer> arr)
```

### Sample input

Official sample.

```text
5
3 3 2 1 3
```

### Sample output

```text
2
```

### Sample explanation

In [3,3,2,1,3], retaining the three copies of 3 removes only two entries.

## 5. Interview explanation

Any valid final array contains copies of only one value. Once I choose that value, keeping every copy of it can only reduce the number of deletions. So the best choice is the most frequent value, and the answer is the original length minus its frequency. I do not need to know which value wins, since ties all give the same deletion count. The published values run from one to a hundred, so I count them in a small direct-address array. Every increment can also update the running maximum. This avoids sorting and keeps the count linear in the length plus the fixed counter initialization. For example, three copies of a value scattered through seven positions beat a contiguous run of two copies of another value. Their positions do not matter because deletion can remove any entries.

## 6. Algorithmic intuition and pattern recognition

Minimizing removed entries is equivalent to maximizing the number that can stay. The best survivors are one entire frequency group.

## 7. Approach 1 — Brute-force solution

### Intuition

For each value in the input, scan the whole array and count its matches.

### Algorithm

1. Try each observed value as the one to keep.
2. Count entries equal to it.
3. Return n minus the largest count.

### Pseudocode

```text
best = max(count occurrences of x for every x in arr)
return n-best
```

### Complexity

Time O(n²). Auxiliary space O(1).

### Limitations

Multiple copies make the same frequency be recomputed repeatedly.

## 8. Approach 2 — Improved solution

Sort the array and count the longest identical run.

Time O(n log n). Auxiliary space O(n) for a copy. Sorting works without value bounds. An indexed frequency table is simpler for small positive values.

## 9. Approach 3 — Optimal solution

### 9.1 Core insight

Choose a value of maximum frequency and delete all other entries.

### 9.2 Algorithm

1. Initialize all frequency counters and the maximum to zero.
2. Increment the current value's count as each entry is read.
3. Update the running largest frequency.
4. Return n minus that maximum.

### 9.3 Data structure selection

A direct-address array holds counts by value. The running maximum avoids a second scan of the array.

### 9.4 Pseudocode

```text
for value:
    count[value]++
    best = max(best,count[value])
return n-best
```

### 9.5 Algorithm visualization

Section 12 traces a frequency leader that changes during the scan.

## 10. Optimal Java code solution

Replace the supplied `Result` class with the class below. Put its imports with the starter imports and retain the supplied driver.

```java
import java.util.*;

class Result {
    public static int equalizeArray(List<Integer> arr) {
        int[] count = new int[101];
        int largest = 0;
        for (int value : arr) {
            largest = Math.max(largest, ++count[value]);
        }
        return arr.size() - largest;
    }
}
```

## 11. Code walkthrough

- Using the incoming value as the array index is safe at the verified bound.
- The maximum can only increase during the pass.
- Deleting entries need not be simulated.

## 12. Detailed dry run

### Input

```text
7
4 2 4 3 2 2 3
```

### Initial state

Every value count and the maximum start at zero.

### Step-by-step execution

| Step | Current element/state | Operation | Updated state | Result |
|---:|---|---|---|---|
| 1 | 4,2,4 | Counts 4:2 and 2:1 | Maximum 2 | 2 kept so far |
| 2 | 3,2 | Counts 3:1 and 2:2 | Maximum still 2 | — |
| 3 | 2,3 | Counts 2:3 and 3:2 | Maximum 3 | 7−3=4 |

### Final output

```text
4
```

## 13. Proof of correctness

Every valid deletion result contains only one value. For value v it can contain no more than frequency[v], and retaining all copies of v attains this. Thus the maximum valid retained size is the maximum frequency. The scan tracks that frequency exactly as counts are increased. Removing the complement minimizes deletions.

## 14. Time and space complexity analysis

### Time complexity

For n entries and U=100 possible values, the scan and initialization take O(n+U), linear in n for the stated fixed U.

### Space complexity

The frequency table uses O(U) auxiliary space.

### Approach comparison

| Approach | Time | Auxiliary space | Trade-off |
|---|---|---|---|
| Baseline | O(n²) | O(1) | Directly checks all possible survivor values |
| Sorted runs | O(n log n) | O(n) for a copy | Works with arbitrary comparable values |
| Recommended | O(n+U) | O(U) | Counts the best keeper group in one pass |

## 15. Edge cases and boundary conditions

- All equal values require zero deletions.
- All distinct values require n−1 deletions.
- Multiple equally frequent modes have the same deletion count.

## 16. Test cases and expected results

The fixtures below ran locally on all three Java runtimes. Input and output cells preserve line order.

| Test case | Input | Expected output | Purpose | Verification |
|---|---|---|---|---|
| TC01 | 5<br>3 3 2 1 3 | 2 | Official sample | TESTED |
| TC02 | 1<br>100 | 0 | Single maximum-valued entry | TESTED |
| TC03 | 4<br>1 2 3 4 | 3 | All unique | TESTED |
| TC04 | 4<br>2 1 2 1 | 2 | Equal-frequency tie | TESTED |
| TC05 | 7<br>4 2 4 3 2 2 3 | 4 | Detailed dry run | TESTED |
| TC06 | Maximum number of distinct values (generated) | 99 | Maximum number of distinct values | TESTED |

## 17. Common mistakes and interview pitfalls

- Tracking only adjacent equal values can miss duplicates far apart.
- Deleting the most frequent value maximizes the wrong side of the objective.
- Using an array of size 100 omits the legal value 100.

## 18. Interview follow-up questions and answers

- **How would you handle negative or huge labels?** Use HashMap or sort a copy.
- **Can you output the indices to delete?** Keep any maximum-frequency value then scan for positions whose values differ.
- **What if the goal were to keep at most k distinct values?** Keep the k largest frequency groups.

## 19. Key takeaways and revision notes

Keep all copies of one most frequent value. The minimum deletion count is the complement.

- Time O(n+U).
- Auxiliary space O(U).

## 20. References and validation status

- Official specification and Java starter. [HackerRank — Equalize the Array](https://www.hackerrank.com/challenges/equality-in-a-array/problem)
- **VERIFIED**. The public statement and Java submission contract agree for the implemented behavior.
- **COMPILED**. JDK 17 compiled the code in Java 8 and Java 17 release modes.
- **TESTED**. 1 official sample or worked-example fixture(s), 3 additional fixture(s), the dry run and 1 stress or numeric-width fixture(s) passed on each of Java 8, 17 and 21.
- **DIFFERENTIAL_TESTED**. 100 generated comparisons passed on each JVM with seed 1729. The reference used evaluating each possible surviving value against every input position.
- HackerRank acceptance **UNVERIFIED**. No platform submission was made.
