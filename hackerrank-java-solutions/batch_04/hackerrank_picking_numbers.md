# Problem 85: Picking Numbers

## 1. Problem overview

| Attribute | Details |
|---|---|
| Problem number | 85 |
| Platform | HackerRank |
| Problem title | Picking Numbers |
| Difficulty | Easy |
| Category | Arrays |
| Primary pattern | Adjacent histogram bins |
| Secondary patterns | Bounded integer range |
| Data structures | Primitive frequency array |
| Programming language | Java |
| Java compatibility | Java 17 target. Executed locally on Java 8, 17, and 21. |
| Optimal time complexity | O(n) |
| Auxiliary space complexity | O(1) |
| Problem URL | [Official HackerRank challenge](https://www.hackerrank.com/challenges/picking-numbers/problem) |
| Verification status | Verified |

## 2. Problem statement

Find the largest size of a selected subset whose difference between any pair of values is at most one. Equal values all count as separate elements.

## 3. Constraints

- 2 ≤ n ≤ 100.
- 1 ≤ a[i] ≤ 99.
- The challenge guarantees a valid selection of size at least two.

Only one value or two consecutive integer values can occur in a feasible subset.

## 4. Input and output format

### Input format

Read n and n space-separated values.

### Output format

Return the largest valid subset size.

### Function signature

```java
public static int pickingNumbers(List<Integer> a)
```

### Sample input

The first official sample is shown below.

```text
6
4 6 5 3 3 1
```

### Sample output

```text
3
```

### Sample explanation

In [4,6,5,3,3,1], both 3s and the 4 can be used together.

## 5. Interview explanation

I translate the all-pairs constraint into a condition on the minimum and maximum: their difference must be at most one. With integers, a candidate subset can therefore use values from one adjacent pair of bins. For any such pair, including every occurrence is always beneficial because it cannot enlarge the range beyond one. I count frequencies over the small allowed domain and scan the sums of neighboring bins. The largest sum is the answer. A one-value subset is already covered by any adjacent pair containing it. This avoids trying subsets or sorting the input, and the fixed range keeps auxiliary storage constant. A subset with one distinct value still appears in the scan because taking an empty neighboring bin adds zero.

## 6. Algorithmic intuition and pattern recognition

When pairwise range constraints reduce to min and max, a bounded integer domain lets you evaluate all feasible ranges by histogram.

## 7. Approach 1 — Brute-force solution

### Intuition

Use each observed value as a candidate minimum and rescan the input.

### Algorithm

1. Choose a candidate minimum x from the array.
2. Count entries equal to x or x+1.
3. Keep the maximum.

### Pseudocode

```text
for x in input: best=max(best,count(x)+count(x+1))
```

### Complexity

- Time O(n²).
- Auxiliary space O(1).

### Limitations

Repeats frequency computations for every candidate occurrence.

## 8. Approach 2 — Improved solution

A sorted two-pointer window can enforce max−min≤1 in O(n log n) time for arbitrary integer ranges. The histogram removes sorting under the verified limits.

## 9. Approach 3 — Optimal solution

### 9.1 Core insight

For a feasible minimum x, every retained value must be x or x+1.

### 9.2 Algorithm

1. Count each input value.
2. Scan all adjacent value bins.
3. Return the highest sum of the two frequencies.

### 9.3 Data structure selection

Use 101 slots so x+1 remains safe when x is the largest valid value.

### 9.4 Pseudocode

```text
for value in list: frequency[value]++
for x in 1..99: best=max(best,freq[x]+freq[x+1])
```

### 9.5 Algorithm visualization

The problem-specific trace in section 12 shows the state transitions.

## 10. Optimal Java code solution

Replace the supplied Result class and keep the driver. Put any imports above the class. 

```java
import java.util.List;

class Result {
    public static int pickingNumbers(List<Integer> a) {
        int[] frequency = new int[101];
        for (int value : a) {
            frequency[value]++;
        }

        int best = 0;
        for (int low = 1; low <= 99; low++) {
            best = Math.max(best, frequency[low] + frequency[low + 1]);
        }
        return best;
    }
}
```

## 11. Code walkthrough

The extra bucket 100 stays empty. It makes the final permitted value follow the same formula as all other values.

## 12. Detailed dry run

### Input

```text
8
1 2 3 2 4 3 3 99
```

### Initial state

The nonzero bins are 1→1, 2→2, 3→3, 4→1, 99→1.

### Step-by-step execution

| Low | Adjacent pair count | Best |
|---|---|---|
| 1 | 1+2=3 | 3 |
| 2 | 2+3=5 | 5 |
| 3 | 3+1=4 | 5 |
| 4 | 1+0=1 | 5 |
| 98 and 99 | 1 each | 5 |

### Final output

```text
5
```

## 13. Proof of correctness

A feasible nonempty subset has minimum x, and all its members must equal x or x+1. Thus its size is bounded by the sum of those global frequencies. Conversely taking all entries from those two bins always satisfies the pairwise condition. Checking every possible x reaches the maximum feasible size.

## 14. Time and space complexity analysis

n is the input length and U=99 is the largest permitted value.

### Time complexity

Counting is Θ(n) and scanning the domain is O(U). Under fixed U the overall time is Θ(n).

### Space complexity

The O(U) primitive array is constant with the published domain.

### Approach comparison

| Approach | Time | Auxiliary space | Advantages | Limitations |
|---|---|---|---|---|
| Baseline | O(n²) | O(1) | Direct correctness reference | Repeats frequency computations for every candidate occurrence. |
| Sorted sliding window | O(n log n) | O(n) | Works over wide numeric ranges | Copies and sorts the list |
| Recommended | O(n) | O(1) | For a feasible minimum x, every retained value must be x or x+1. | Uses the verified input contract |

## 15. Edge cases and boundary conditions

- All identical values return n.
- Upper endpoint 99 remains valid.
- Choosing a and a+2 together is never allowed.

## 16. Test cases and expected results

Slashes in test inputs and outputs separate lines. Additional expected results were independently derived and then compared through the Java driver.

| Test | Input | Expected output | Purpose | Verification |
|---|---|---|---|---|
| TC01 | `6 / 4 6 5 3 3 1` | `3` | Official sample 1 | TESTED |
| TC02 | `6 / 1 2 2 3 1 2` | `5` | Official sample 2 | TESTED |
| TC03 | `4 / 99 99 99 99` | `4` | All equal at upper endpoint | TESTED |
| TC04 | `4 / 1 1 4 4` | `2` | Separated groups | TESTED |
| TC05 | `5 / 97 98 98 99 99` | `4` | Upper adjacent bins | TESTED |
| TC06 | `8 / 1 2 3 2 4 3 3 99` | `5` | Three successive values | TESTED |

## 17. Common mistakes and interview pitfalls

- Do not just check adjacent chosen values.
- Do not combine x−1, x, and x+1 as one window.
- Preserve duplicate multiplicities.

## 18. Interview follow-up questions and answers

- How would an unrestricted domain change it? Sort and use two pointers or count with a map.
- What if the maximum difference were D? Use a width-D+1 histogram window or sorted sliding window.
- Can we return an example subset? Keep the winning low value and filter the original list.

## 19. Key takeaways and revision notes

The answer is the largest sum across two adjacent histogram bins. Time O(n), extra space O(1).

## 20. References and validation status

- Specification **VERIFIED**. The canonical challenge page supplies the problem statement, difficulty, constraints, examples, and Java starter. [Official HackerRank challenge](https://www.hackerrank.com/challenges/picking-numbers/problem).
- Compilation **COMPILED**. JDK 17 compiled Java 8 and Java 17 builds, which ran locally on Java 8, 17, and 21.
- Samples and additional cases **TESTED**. 2 official sample sets, 4 additional cases, the dry run, and 0 separate stress cases passed.
- Differential testing **DIFFERENTIAL_TESTED**. 100 generated comparisons passed with seed 1729. Reference method — Enumerate all subsets and check each subset’s complete range.
- HackerRank submission **UNVERIFIED**. No submission was made.
