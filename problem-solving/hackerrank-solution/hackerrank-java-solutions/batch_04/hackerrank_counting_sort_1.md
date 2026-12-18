# Problem 78: Counting Sort 1

## 1. Problem overview

| Attribute | Details |
|---|---|
| Problem number | 78 |
| Platform | HackerRank |
| Problem title | Counting Sort 1 |
| Difficulty | Easy |
| Category | Arrays |
| Primary pattern | Direct frequency indexing |
| Secondary patterns | Histogram for a bounded domain |
| Data structures | Primitive counts and output list |
| Programming language | Java |
| Java compatibility | Java 17 target. Executed locally on Java 8, 17, and 21. |
| Optimal time complexity | O(n + U) |
| Auxiliary space complexity | O(U) |
| Problem URL | [Official HackerRank challenge](https://www.hackerrank.com/challenges/countingsort1/problem) |
| Verification status | Verified |

## 2. Problem statement

Count occurrences of each key from 0 through 99 and return all 100 frequencies, including zero-count bins.

## 3. Constraints

- 100 ≤ n ≤ 1,000,000.
- Values are in 0..99.
- Output always has exactly 100 entries.

The key range is fixed and small. Frequencies never exceed n, so int suffices.

## 4. Input and output format

### Input format

Use n on the first line and space-separated keys on the second for the Java starter. The prose describes keys on successive lines, while the sample and starter group them on one line.

### Output format

Return 100 frequencies ordered by their indices.

### Function signature

```java
public static List<Integer> countingSort(List<Integer> arr)
```

### Sample input

The first official sample is shown below.

```text
100
63 25 73 1 98 73 56 84 86 57 16 83 8 25 81 56 9 53 98 67 99 12 83 89 80 91 39 86 76 85 74 39 25 90 59 10 94 32 44 3 89 30 27 79 46 96 27 32 18 21 92 69 81 40 40 34 68 78 24 87 42 69 23 41 78 22 6 90 99 89 50 30 20 1 43 3 70 95 33 46 44 9 69 48 33 60 65 16 82 67 61 32 21 79 75 75 13 87 70 33
```

### Sample output

```text
0 2 0 2 0 0 1 0 1 2 1 0 1 1 0 0 2 0 1 0 1 2 1 1 1 3 0 2 0 0 2 0 3 3 1 0 0 0 0 2 2 1 1 1 2 0 2 0 1 0 1 0 0 1 0 0 2 1 0 1 1 1 0 1 0 1 0 2 1 3 2 0 0 2 1 2 1 0 2 2 1 2 1 2 1 1 2 2 0 3 2 1 1 0 1 1 1 0 2 2
```

### Sample explanation

In the official sample, bins 0, 1, 2, and 3 contain 0, 2, 0, and 2. Every other bin is displayed even if its count is zero.

## 5. Interview explanation

I read the problem as a histogram exercise. The return value has one position for each permitted key, so I use those keys directly as array indices. I initialize one hundred counters to zero, scan the input once, and increment the counter at each value. I then copy all counters into the list required by the starter, in index order. Emitting all one hundred bins matters even when most do not occur. This takes input-linear work plus the fixed cost of producing the output. No comparisons between elements are needed, and sorting the values themselves would return a different form of result. If every key is 99, I still return a hundred entries, with zero in every bin except the last.

## 6. Algorithmic intuition and pattern recognition

The value domain fits a dense frequency array. This is the counting stage that later variants can extend to reconstruct a sorted sequence.

## 7. Approach 1 — Brute-force solution

### Intuition

Count each possible key by rescanning the list.

### Algorithm

1. For each of the 100 keys, start a counter.
2. Count equal elements over the input.
3. Emit the counter.

### Pseudocode

```text
for key in 0..99:
    output count of key
```

### Complexity

- Time O(nU).
- Auxiliary space O(1) excluding output.

### Limitations

Scans the input once for every output bin.

## 8. Approach 2 — Improved solution

A hash map can store only occupied keys, but the output still needs all bins. Direct indexing avoids boxed-key operations for this verified range.

## 9. Approach 3 — Optimal solution

### 9.1 Core insight

The required output slot is exactly the integer key.

### 9.2 Algorithm

1. Allocate 100 zeroed bins.
2. Increment bins[value] for every occurrence.
3. Copy all 100 bins into the output.

### 9.3 Data structure selection

Use an int array for counting and an ArrayList for the verified return signature.

### 9.4 Pseudocode

```text
bins[0..99] = 0
for key in arr: bins[key]++
return bins as a list
```

### 9.5 Algorithm visualization

The problem-specific trace in section 12 shows the state transitions.

## 10. Optimal Java code solution

Replace the supplied Result class and keep the driver. Put any imports above the class. 

```java
import java.util.ArrayList;
import java.util.List;

class Result {
    public static List<Integer> countingSort(List<Integer> arr) {
        int[] bins = new int[100];
        for (int value : arr) {
            bins[value]++;
        }
        List<Integer> result = new ArrayList<>(bins.length);
        for (int count : bins) {
            result.add(count);
        }
        return result;
    }
}
```

## 11. Code walkthrough

A primitive array keeps updates simple. Conversion occurs once and retains the required order.

## 12. Detailed dry run

### Input

```text
100
0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 3 99 3
```

### Initial state

Start with 100 zero bins. The input consists of 97 zeros followed by 3,99,3.

### Step-by-step execution

| Processed input | Changed bins | Notes |
|---|---|---|
| 97 zeros | bin 0 = 97 | remaining bins zero |
| 3 | bin 3 = 1 | count the first 3 |
| 99 | bin 99 = 1 | upper valid index |
| 3 | bin 3 = 2 | final histogram |

### Final output

```text
97 0 0 2 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 1
```

## 13. Proof of correctness

After scanning any prefix, bin x is exactly the number of occurrences of x in that prefix. The zero initialization establishes the invariant. Reading x increments only bin x and preserves every other count. Therefore the bins after the entire input are the required histogram. Copying them in array order preserves the mapping to keys.

## 14. Time and space complexity analysis

n is the input length and U=100 is the number of possible keys.

### Time complexity

There are n increments, followed by U output entries. Time is O(n+U), matching the cost of reading the values and returning every bin.

### Space complexity

The counting array uses O(U) auxiliary space and the returned list uses O(U) output space.

### Approach comparison

| Approach | Time | Auxiliary space | Advantages | Limitations |
|---|---|---|---|---|
| Baseline | O(nU) | O(1) excluding output | Direct correctness reference | Scans the input once for every output bin. |
| Sparse frequency map | O(n+U) expected | O(U) | Stores occupied bins only | Hashes keys before dense output |
| Recommended | O(n + U) | O(U) | The required output slot is exactly the integer key. | Uses the verified input contract |

## 15. Edge cases and boundary conditions

- All values can occupy one bin.
- Both 0 and 99 are valid.
- The sum of all returned bins equals n.

## 16. Test cases and expected results

Slashes in test inputs and outputs separate lines. Additional expected results were independently derived and then compared through the Java driver.

| Test | Input | Expected output | Purpose | Verification |
|---|---|---|---|---|
| TC01 | `100 values in the official sample shown above` | `100 bins printed in the sample above` | Official sample 1 | TESTED |
| TC02 | `100 copies of 0` | `bin[0]=100. All other bins zero` | All at zero | TESTED |
| TC03 | `100 copies of 99` | `bin[99]=100. All other bins zero` | All at upper endpoint | TESTED |
| TC04 | `Values 0 through 99, once each` | `All 100 entries are 1` | One occurrence per bin | TESTED |
| TC05 | `97 zeros, then 3,99,3` | `bin[0]=97, bin[3]=2, bin[99]=1. Other bins zero` | Sparse edge bins | TESTED |

## 17. Common mistakes and interview pitfalls

- Use an array of length 100, not 99.
- Do not omit empty bins.
- Return frequencies instead of the sorted original items.

## 18. Interview follow-up questions and answers

- What if keys included −50? Subtract the lower domain bound before indexing.
- What if keys were sparse across a huge range? Use a map or coordinate compression.
- How do you recover sorted values? Emit each key as many times as its count.

## 19. Key takeaways and revision notes

Use the value itself as the counter index. Time O(n + U), extra space O(U).

## 20. References and validation status

- Specification **VERIFIED**. The official Input Format prose mentions one integer per line. The official sample and Java starter read the values on one line, which is the format used in the local tests. [Official HackerRank challenge](https://www.hackerrank.com/challenges/countingsort1/problem).
- Compilation **COMPILED**. JDK 17 compiled Java 8 and Java 17 builds, which ran locally on Java 8, 17, and 21.
- Samples and additional cases **TESTED**. 1 official sample set, 4 additional cases, the dry run, and 1 separate stress case passed.
- Differential testing **DIFFERENTIAL_TESTED**. 100 generated comparisons passed with seed 1729. Reference method — Rescan the input separately for each of the 100 output bins.
- HackerRank submission **UNVERIFIED**. No submission was made.
