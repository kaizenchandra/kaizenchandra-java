# Problem 60: Sorting: Bubble Sort

## 1. Problem overview

| Attribute | Details |
|---|---|
| Problem number | 60 |
| Platform | HackerRank |
| Problem title | Sorting: Bubble Sort |
| Difficulty | Easy |
| Category | Sorting |
| Primary pattern | Bubble-sort pass invariant |
| Secondary patterns | Adjacent inversions |
| Data structures | Primitive copy and swap count |
| Programming language | Java |
| Java compatibility | Java 17 target. Executed locally on Java 8, 17, and 21. |
| Optimal time complexity | O(n²) |
| Auxiliary space complexity | O(n) |
| Problem URL | [Official HackerRank challenge](https://www.hackerrank.com/challenges/ctci-bubble-sort/problem) |
| Verification status | Verified |

## 2. Problem statement

Use bubble sort to order the input ascending and print the number of strict adjacent swaps and the smallest and largest final elements.

## 3. Constraints

- 2 ≤ n ≤ 600.
- 1 ≤ a[i] ≤ 2,000,000.
- The procedure explicitly calls for bubble sort.

At most n(n−1)/2 swaps fit int. The small n makes quadratic sorting practical under the named requirement.

## 4. Input and output format

### Input format

Read n followed by n integers.

### Output format

Print exactly three lines giving the swap count and the first and last sorted elements.

### Function signature

```java
public static void countSwaps(List<Integer> a)
```

### Sample input

The first official sample is shown below.

```text
3
1 2 3
```

### Sample output

```text
Array is sorted in 0 swaps.
First Element: 1
Last Element: 3
```

### Sample explanation

The first input is sorted already, so it needs zero swaps. Its endpoints are 1 and 3.

## 5. Interview explanation

I use bubble sort because the challenge asks for that procedure and its swap count. In each pass I compare adjacent values and swap only when they are reversed. This moves the largest element of the active prefix to its end. That suffix position is final, so later passes can stop before it. I also finish early when a pass makes no swaps, because the active prefix is then already ordered. Each swap removes exactly one inversion. Skipping comparisons that can’t cause swaps preserves the count of the full version. The method still has quadratic worst-case time, but it is linear when the input is sorted. For duplicate values I compare strictly. Swapping equal elements would change the tally without fixing any inversion.

## 6. Algorithmic intuition and pattern recognition

An adjacent swap of a reversed pair removes one inversion. This ties the required operational count to a property of the original array.

## 7. Approach 1 — Brute-force solution

### Intuition

Run the full nested loops from the statement.

### Algorithm

1. Perform n passes.
2. Check every adjacent pair on each pass.
3. Count strict swaps.

### Pseudocode

```text
repeat n times:
    for each adjacent pair: swap if descending
```

### Complexity

- Time O(n²).
- Auxiliary space O(n) for a copied array.

### Limitations

Continues comparing sorted suffix entries and fully sorted input.

## 8. Approach 2 — Improved solution

If a different task asked only for the same numeric outputs, merge-sort inversion counting plus min/max scanning would give O(n log n) time. Here the explicit sorting requirement favors a bubble implementation.

## 9. Approach 3 — Optimal solution

### 9.1 Core insight

After a pass the active maximum is fixed at the right edge.

### 9.2 Algorithm

1. Copy to a primitive array.
2. Scan adjacent pairs in the current prefix and count strict swaps.
3. Shrink the active prefix and stop after a swap-free pass.
4. Print the required lines.

### 9.3 Data structure selection

Use a copied primitive array for predictable indexed costs. The supplied list itself is unchanged.

### 9.4 Pseudocode

```text
for end from n-1 down to 1:
    changed = false
    for j < end: swap reversed neighbors and count
    if not changed: break
print count, first, last
```

### 9.5 Algorithm visualization

The problem-specific trace in section 12 shows the state transitions.

## 10. Optimal Java code solution

Replace the supplied Result class and keep the driver. Put any imports above the class. 

```java
import java.util.List;

class Result {
    public static void countSwaps(List<Integer> a) {
        int[] values = new int[a.size()];
        int write = 0;
        for (int value : a) {
            values[write++] = value;
        }
        int swaps = 0;
        for (int end = values.length - 1; end > 0; end--) {
            boolean changed = false;
            for (int j = 0; j < end; j++) {
                if (values[j] > values[j + 1]) {
                    int temp = values[j];
                    values[j] = values[j + 1];
                    values[j + 1] = temp;
                    swaps++;
                    changed = true;
                }
            }
            if (!changed) {
                break;
            }
        }
        System.out.println("Array is sorted in " + swaps + " swaps.");
        System.out.println("First Element: " + values[0]);
        System.out.println("Last Element: " + values[values.length - 1]);
    }
}
```

## 11. Code walkthrough

The early exit is tested only after the entire active prefix has been scanned. An equal pair does not trigger a swap.

## 12. Detailed dry run

### Input

```text
4
4 2 2 1
```

### Initial state

Copy [4,2,2,1]. The swap tally starts at zero.

### Step-by-step execution

| Active final index | Prefix after pass | Added swaps | Total |
|---|---|---|---|
| 3 | [2,2,1,4] | 3 | 3 |
| 2 | [2,1,2,4] | 1 | 4 |
| 1 | [1,2,2,4] | 1 | 5 |

### Final output

```text
Array is sorted in 5 swaps.
First Element: 1
Last Element: 4
```

## 13. Proof of correctness

Each pass bubbles the active maximum to the end, retaining a sorted suffix containing the largest elements. When an entire pass makes no swap, its prefix is nondecreasing and the array is sorted. Otherwise the prefix shrinks until all positions are ordered. Swapping an adjacent reversed pair removes exactly one inversion, because its order relative to all other elements is unchanged. The final sorted array has zero inversions, so the number of swaps equals the original inversion count and matches the full bubble loop.

## 14. Time and space complexity analysis

n is the number of input elements.

### Time complexity

The descending input realizes Θ(n²) comparisons. Already sorted input uses one pass plus copying, Θ(n).

### Space complexity

The copied int array dominates O(n) auxiliary space. Sorting a mutable primitive array directly would use constant extra space.

### Approach comparison

| Approach | Time | Auxiliary space | Advantages | Limitations |
|---|---|---|---|---|
| Baseline | O(n²) | O(n) for a copied array | Direct correctness reference | Continues comparing sorted suffix entries and fully sorted input. |
| Merge inversion counting | O(n log n) | O(n) | Same count and endpoints | Does not execute bubble sort |
| Recommended | O(n²) | O(n) | After a pass the active maximum is fixed at the right edge. | Uses the verified input contract |

## 15. Edge cases and boundary conditions

- Strictly ordered values produce zero swaps.
- Equal values must never swap.
- Reverse order reaches the maximum inversion count.

## 16. Test cases and expected results

Slashes in test inputs and outputs separate lines. Additional expected results were independently derived and then compared through the Java driver.

| Test | Input | Expected output | Purpose | Verification |
|---|---|---|---|---|
| TC01 | `3 / 1 2 3` | `Array is sorted in 0 swaps. / First Element: 1 / Last Element: 3` | Official sample 1 | TESTED |
| TC02 | `3 / 3 2 1` | `Array is sorted in 3 swaps. / First Element: 1 / Last Element: 3` | Official sample 2 | TESTED |
| TC03 | `2 / 2 2` | `Array is sorted in 0 swaps. / First Element: 2 / Last Element: 2` | Equal pair | TESTED |
| TC04 | `2 / 2 1` | `Array is sorted in 1 swaps. / First Element: 1 / Last Element: 2` | Two reversed | TESTED |
| TC05 | `4 / 4 2 2 1` | `Array is sorted in 5 swaps. / First Element: 1 / Last Element: 4` | Duplicates with inversion | TESTED |

## 17. Common mistakes and interview pitfalls

- Use > rather than ≥.
- Do not print intermediate states.
- Keep the period and capitalization in the required output.

## 18. Interview follow-up questions and answers

- What property determines the swap count? The original strict inversion count.
- How could you count it at larger scale? Count cross inversions in merge sort.
- Is the bubble sort stable? Yes, because equal entries are never swapped.

## 19. Key takeaways and revision notes

Every strict adjacent swap removes exactly one inversion. Time O(n²), extra space O(n).

## 20. References and validation status

- Specification **VERIFIED**. The canonical challenge page supplies the problem statement, difficulty, constraints, examples, and Java starter. [Official HackerRank challenge](https://www.hackerrank.com/challenges/ctci-bubble-sort/problem).
- Compilation **COMPILED**. JDK 17 compiled Java 8 and Java 17 builds, which ran locally on Java 8, 17, and 21.
- Samples and additional cases **TESTED**. 2 official sample sets, 3 additional cases, the dry run, and 1 separate stress cases passed.
- Differential testing **DIFFERENTIAL_TESTED**. 100 generated comparisons passed with seed 1729. Reference method — Compute all strict inversions and independent minimum/maximum.
- HackerRank submission **UNVERIFIED**. No submission was made.
