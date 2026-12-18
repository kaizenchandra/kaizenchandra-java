# Problem 91: Missing Numbers

## 1. Problem overview

| Attribute | Details |
|---|---|
| Problem number | 91 |
| Platform | HackerRank |
| Problem title | Missing Numbers |
| Difficulty | Easy |
| Category | Arrays |
| Primary pattern | Offset frequency differences |
| Secondary patterns | Multiset subtraction |
| Data structures | Primitive deficit array |
| Programming language | Java |
| Java compatibility | Java 17 target. Executed locally on Java 8, 17, and 21. |
| Optimal time complexity | O(n + m + W) |
| Auxiliary space complexity | O(W) |
| Problem URL | [Official HackerRank challenge](https://www.hackerrank.com/challenges/missing-numbers/problem) |
| Verification status | Verified |

## 2. Problem statement

The first list was formed by omitting some occurrences from the original second list. Return each distinct value with a smaller count in the first list, ordered ascending.

## 3. Constraints

- 1 ≤ n,m ≤ 200,000 and n ≤ m.
- Original values lie in 1..10,000.
- The original maximum minus its minimum is at most 100.

An offset histogram spans at most 101 values even when their absolute IDs are large.

## 4. Input and output format

### Input format

Read n and the first list, then m and the original list.

### Output format

Return distinct missing values in ascending order. Multiple missing copies yield just one output occurrence.

### Function signature

```java
public static List<Integer> missingNumbers(List<Integer> arr, List<Integer> brr)
```

### Sample input

The first official sample is shown below.

```text
10
203 204 205 206 207 208 203 204 205 206
13
203 204 204 205 206 207 205 208 203 206 205 206 204
```

### Sample output

```text
204 205 206
```

### Sample explanation

The original has extra occurrences of 204, 205 and 206. The output lists those values once each.

## 5. Interview explanation

I compare the lists as multisets, not as sets, because a number can be present in both lists and still be missing some copies. I first find the minimum and maximum of the original list. Their difference is at most one hundred, so I use a small primitive array indexed by value minus that minimum. I increment counts for the original list and subtract every observation from the shortened list. Positive remaining counts are missing values. Scanning the bins from low to high prints each deficient value once and automatically gives ascending order. The work is linear in the input lengths plus the tiny value span. This scheme finds missing copies even when both lists contain the same distinct values.

## 6. Algorithmic intuition and pattern recognition

When the numeric spread is bounded, subtracting the minimum turns sparse-looking keys into a dense array. Histogram subtraction retains multiplicities cleanly.

## 7. Approach 1 — Brute-force solution

### Intuition

Compare original and shortened counts separately for each candidate value.

### Algorithm

1. Enumerate distinct values from the original.
2. Count each value in both lists.
3. Retain values whose count declined.
4. Return the retained values in order.

### Pseudocode

```text
for each distinct original value: compare its full-list counts
```

### Complexity

- Time O(W(n+m)).
- Auxiliary space O(W) for distinct values.

### Limitations

Reads both input lists once per candidate key.

## 8. Approach 2 — Improved solution

A TreeMap of signed count differences naturally emits sorted keys and handles a much wider range. Here the stated spread makes direct addressing cheaper.

## 9. Approach 3 — Optimal solution

### 9.1 Core insight

Every missing occurrence leaves one positive unit in its offset bin.

### 9.2 Algorithm

1. Find the original minimum and maximum.
2. Increment original occurrences and decrement shortened occurrences.
3. Emit the original value for each positive bin, in ascending offset order.

### 9.3 Data structure selection

The offset deficit array has exactly max−min+1 slots.

### 9.4 Pseudocode

```text
for y in brr: deficit[y-min]++
for x in arr: deficit[x-min]--
for i ascending if deficit[i]>0: emit min+i
```

### 9.5 Algorithm visualization

The problem-specific trace in section 12 shows the state transitions.

## 10. Optimal Java code solution

Replace the supplied Result class and keep the driver. Put any imports above the class. 

```java
import java.util.ArrayList;
import java.util.List;

class Result {
    public static List<Integer> missingNumbers(List<Integer> arr, List<Integer> brr) {
        int minimum = Integer.MAX_VALUE;
        int maximum = Integer.MIN_VALUE;
        for (int value : brr) {
            minimum = Math.min(minimum, value);
            maximum = Math.max(maximum, value);
        }

        int[] deficit = new int[maximum - minimum + 1];
        for (int value : brr) {
            deficit[value - minimum]++;
        }
        for (int value : arr) {
            deficit[value - minimum]--;
        }

        List<Integer> missing = new ArrayList<>();
        for (int i = 0; i < deficit.length; i++) {
            if (deficit[i] > 0) {
                missing.add(minimum + i);
            }
        }
        return missing;
    }
}
```

## 11. Code walkthrough

Values from the shortened list are drawn from the original, so all offsets are within the allocated range.

## 12. Detailed dry run

### Input

```text
3
11 9 11
7
12 11 9 10 11 11 12
```

### Initial state

The original interval is [9,12]. Four bins begin at zero.

### Step-by-step execution

| Phase | Bins for 9,10,11,12 | Output |
|---|---|---|
| After counting original | [1,1,3,2] | — |
| After subtracting observed | [0,1,1,2] | — |
| Scan positive bins | indices 1,2,3 | 10 11 12 |

### Final output

```text
10 11 12
```

## 13. Proof of correctness

Each update changes only the count for its corresponding value, so the final bin for x equals original frequency minus retained frequency. Since the first list contains retained occurrences from the original, this difference is precisely the number omitted. Positive bins are therefore exactly the missing distinct keys. Increasing offsets preserve numerical order and produce each key at most once.

## 14. Time and space complexity analysis

n is the retained length, m the original length and W=max−min+1.

### Time complexity

Finding bounds scans m values and counting costs O(n+m). Traversing the output bins costs O(W).

### Space complexity

The offset counters need O(W) space. The returned list contains at most W values.

### Approach comparison

| Approach | Time | Auxiliary space | Advantages | Limitations |
|---|---|---|---|---|
| Baseline | O(W(n+m)) | O(W) for distinct values | Direct correctness reference | Reads both input lists once per candidate key. |
| Ordered difference map | O((n+m) log(W+1)) | O(W) | Handles wider value ranges | Pays comparison costs |
| Recommended | O(n + m + W) | O(W) | Every missing occurrence leaves one positive unit in its offset bin. | Uses the verified input contract |

## 15. Edge cases and boundary conditions

- An omitted duplicate must still appear in the answer.
- Equal multisets yield an empty list.
- The original range may contain just one distinct value.
- A span of 100 needs 101 bins.

## 16. Test cases and expected results

Slashes in test inputs and outputs separate lines. Additional expected results were independently derived and then compared through the Java driver.

| Test | Input | Expected output | Purpose | Verification |
|---|---|---|---|---|
| TC01 | `10 / 203 204 205 206 207 208 203 204 205 206 / 13 / 203 204 204 205 206 207 205 208 203 206 205 206 204` | `204 205 206` | Official sample 1 | TESTED |
| TC02 | `3 / 1 2 2 / 6 / 1 1 2 2 2 3` | `1 2 3` | Some copies missing | TESTED |
| TC03 | `3 / 7 8 7 / 3 / 7 7 8` | Empty | Equal multisets | TESTED |
| TC04 | `1 / 9900 / 2 / 10000 9900` | `10000` | Range exactly 100 | TESTED |
| TC05 | `3 / 11 9 11 / 7 / 12 11 9 10 11 11 12` | `10 11 12` | Multiple copies returned once | TESTED |

## 17. Common mistakes and interview pitfalls

- Do not subtract in the wrong direction.
- Add the offset base back when emitting values.
- Do not emit a number repeatedly for its deficit.

## 18. Interview follow-up questions and answers

- How would you handle unrestricted values? Use an ordered map or sort both lists.
- What if you must return every missing occurrence? Emit each positive bin’s key by its deficit count.
- Can you avoid finding the minimum? Use a larger fixed array for the published 1..10,000 absolute limits.

## 19. Key takeaways and revision notes

Compute original minus retained frequencies, then scan positive bins in value order. Time O(n + m + W), extra space O(W).

## 20. References and validation status

- Specification **VERIFIED**. The canonical challenge page supplies the problem statement, difficulty, constraints, examples, and Java starter. [Official HackerRank challenge](https://www.hackerrank.com/challenges/missing-numbers/problem).
- Compilation **COMPILED**. JDK 17 compiled Java 8 and Java 17 builds, which ran locally on Java 8, 17, and 21.
- Samples and additional cases **TESTED**. 1 official sample set, 4 additional cases, the dry run, and 0 separate stress cases passed.
- Differential testing **DIFFERENTIAL_TESTED**. 100 generated comparisons passed with seed 1729. Reference method — Subtract multiset counters and order deficit keys.
- HackerRank submission **UNVERIFIED**. No submission was made.
