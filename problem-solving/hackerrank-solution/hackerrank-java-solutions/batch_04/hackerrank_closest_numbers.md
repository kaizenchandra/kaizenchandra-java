# Problem 87: Closest Numbers

## 1. Problem overview

| Attribute | Details |
|---|---|
| Problem number | 87 |
| Platform | HackerRank |
| Problem title | Closest Numbers |
| Difficulty | Easy |
| Category | Sorting |
| Primary pattern | Minimum adjacent gaps |
| Secondary patterns | Ordered difference |
| Data structures | Sorted primitive copy and result list |
| Programming language | Java |
| Java compatibility | Java 17 target. Executed locally on Java 8, 17, and 21. |
| Optimal time complexity | O(n log n) |
| Auxiliary space complexity | O(n) |
| Problem URL | [Official HackerRank challenge](https://www.hackerrank.com/challenges/closest-numbers/problem) |
| Verification status | Verified |

## 2. Problem statement

Return all pairs with the minimum absolute difference. Order pairs by ascending values and flatten each pair into the returned list.

## 3. Constraints

- 2 ≤ n ≤ 200,000.
- −10⁷ ≤ arr[i] ≤ 10⁷.
- Values are distinct.

After sorting, minimum-distance pairs must be adjacent. The maximum difference under the bound is 20,000,000, which fits int.

## 4. Input and output format

### Input format

Read n and a line of n distinct integers.

### Output format

Return [a,b,c,d,…], where each consecutive two entries make one minimum-gap pair.

### Function signature

```java
public static List<Integer> closestNumbers(List<Integer> arr)
```

### Sample input

The first official sample is shown below.

```text
10
-20 -3916237 -357920 -3620601 7374819 -7330761 30 6246457 -6461594 266854
```

### Sample output

```text
-20 30
```

### Sample explanation

The first official array has minimum gap 50 at pair −20,30.

## 5. Interview explanation

I sort the numbers and only compare neighbors. If two sorted values have at least one value strictly between them, their distance is the sum of at least two positive gaps. One of those gaps is strictly smaller, so the nonadjacent pair cannot achieve the minimum. I first find the smallest adjacent difference, then scan again and append every adjacent pair with that difference. The sorted traversal also gives the requested result order, and pairs may overlap. I sort a primitive copy so I leave the input list untouched. The two scans are linear and sorting dominates. When two minimum pairs share an endpoint, I emit that value in both pairs.

## 6. Algorithmic intuition and pattern recognition

For ordered coordinates, differences telescope as sums of adjacent positive gaps. A nonadjacent pair cannot minimize a strictly positive distance.

## 7. Approach 1 — Brute-force solution

### Intuition

Evaluate every unordered pair.

### Algorithm

1. Scan all i<j to find the minimum gap.
2. Gather all attaining pairs.
3. Sort pairs into output order.

### Pseudocode

```text
best=min absolute gap over all pairs
collect and order every attaining pair
```

### Complexity

- Time O(n²).
- Auxiliary space O(n) with output sorting.

### Limitations

Examines Θ(n²) pairs.

## 8. Approach 2 — Improved solution

A balanced ordered set permits online predecessor/successor checks, but the final list still needs ordered extraction. Sorting a copy is simpler for an offline array.

## 9. Approach 3 — Optimal solution

### 9.1 Core insight

Every closest pair is adjacent in the sorted sequence.

### 9.2 Algorithm

1. Copy and sort the values.
2. Scan adjacent differences for the minimum.
3. Append both values for every matching pair in a second scan.

### 9.3 Data structure selection

An int[] provides a compact sorted copy and an ArrayList holds flattened pair results.

### 9.4 Pseudocode

```text
sort a
best = min(a[i]-a[i-1])
for i from 1..n-1:
    if gap==best: append a[i-1],a[i]
```

### 9.5 Algorithm visualization

The problem-specific trace in section 12 shows the state transitions.

## 10. Optimal Java code solution

Replace the supplied Result class and keep the driver. Put any imports above the class. 

```java
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

class Result {
    public static List<Integer> closestNumbers(List<Integer> arr) {
        int[] sorted = new int[arr.size()];
        int index = 0;
        for (int value : arr) {
            sorted[index++] = value;
        }
        Arrays.sort(sorted);

        int best = Integer.MAX_VALUE;
        for (int i = 1; i < sorted.length; i++) {
            best = Math.min(best, sorted[i] - sorted[i - 1]);
        }
        List<Integer> answer = new ArrayList<>();
        for (int i = 1; i < sorted.length; i++) {
            if (sorted[i] - sorted[i - 1] == best) {
                answer.add(sorted[i - 1]);
                answer.add(sorted[i]);
            }
        }
        return answer;
    }
}
```

## 11. Code walkthrough

Sorting and both passes use ascending order. A single value can appear in two adjacent minimum-gap pairs and is appended in both.

## 12. Detailed dry run

### Input

```text
6
8 4 -1 7 -3 6
```

### Initial state

Sorted list is [−3,−1,4,6,7,8].

### Step-by-step execution

| Pair | Gap | Selected on second pass |
|---|---|---|
| −3,−1 | 2 | no |
| −1,4 | 5 | no |
| 4,6 | 2 | no |
| 6,7 | 1 | yes |
| 7,8 | 1 | yes |

### Final output

```text
6 7 7 8
```

## 13. Proof of correctness

For sorted unique a and any j>i+1, a[j]−a[i] equals a sum of at least two strictly positive adjacent gaps. It is strictly larger than each of those individual gaps. Therefore no nonadjacent pair attains the global minimum. The first pass finds the exact minimum among adjacent pairs, and the second emits all of them in sorted order. This includes both pairs around a shared value when both gaps attain the minimum.

## 14. Time and space complexity analysis

n denotes the number of values.

### Time complexity

Copying and both post-sort scans take Θ(n). The primitive comparison sort dominates with O(n log n) time on the validated JDKs.

### Space complexity

The sorted copy uses O(n) auxiliary space. The return value can contain up to 2(n−1) integers.

### Approach comparison

| Approach | Time | Auxiliary space | Advantages | Limitations |
|---|---|---|---|---|
| Baseline | O(n²) | O(n) with output sorting | Direct correctness reference | Examines Θ(n²) pairs. |
| Ordered predecessor and successor | O(n log n) | O(n) | Supports incremental insertions | Needs final ordered extraction |
| Recommended | O(n log n) | O(n) | Every closest pair is adjacent in the sorted sequence. | Uses the verified input contract |

## 15. Edge cases and boundary conditions

- Two values produce exactly one pair.
- Equally spaced values make every adjacent pair an answer.
- Negative numbers require ordinary signed sorting.
- Overlapping pairs must be retained.

## 16. Test cases and expected results

Slashes in test inputs and outputs separate lines. Additional expected results were independently derived and then compared through the Java driver.

| Test | Input | Expected output | Purpose | Verification |
|---|---|---|---|---|
| TC01 | `10 / -20 -3916237 -357920 -3620601 7374819 -7330761 30 6246457 -6461594 266854` | `-20 30` | Official sample 1 | TESTED |
| TC02 | `12 / -20 -3916237 -357920 -3620601 7374819 -7330761 30 6246457 -6461594 266854 -520 -470` | `-520 -470 -20 30` | Official sample 2 | TESTED |
| TC03 | `4 / 5 4 3 2` | `2 3 3 4 4 5` | Official sample 3 | TESTED |
| TC04 | `2 / 10000000 -10000000` | `-10000000 10000000` | Two extreme bounds | TESTED |
| TC05 | `6 / 8 4 -1 7 -3 6` | `6 7 7 8` | Multiple overlapping minima | TESTED |
| TC06 | `4 / -3 -1 1 9` | `-3 -1 -1 1` | Negative and positive ties | TESTED |

## 17. Common mistakes and interview pitfalls

- Do not print only a single minimum pair.
- Do not deduplicate overlapping pair endpoints in the output.
- A full int-domain generalization would need long gap subtraction.

## 18. Interview follow-up questions and answers

- How would you find only the minimum gap? Keep only the first post-sort scan.
- Could sorting be linear under fixed-width integers? A radix sort can do so at the cost of an auxiliary buffer.
- Could values equal each other? Then closest distance is zero and all duplicate occurrence pairs would need a clearly defined output policy.

## 19. Key takeaways and revision notes

Sort, compute the smallest neighbor gap, then emit every matching adjacent pair. Time O(n log n), extra space O(n).

## 20. References and validation status

- Specification **VERIFIED**. The canonical challenge page supplies the problem statement, difficulty, constraints, examples, and Java starter. [Official HackerRank challenge](https://www.hackerrank.com/challenges/closest-numbers/problem).
- Compilation **COMPILED**. JDK 17 compiled Java 8 and Java 17 builds, which ran locally on Java 8, 17, and 21.
- Samples and additional cases **TESTED**. 3 official sample sets, 3 additional cases, the dry run, and 1 separate stress case passed.
- Differential testing **DIFFERENTIAL_TESTED**. 100 generated comparisons passed with seed 1729. Reference method — Enumerate all pairs and collect every exact minimum gap.
- HackerRank submission **UNVERIFIED**. No submission was made.
- Java API reference. [Arrays.sort(int[])](https://docs.oracle.com/en/java/javase/17/docs/api/java.base/java/util/Arrays.html#sort(int%5B%5D)).
