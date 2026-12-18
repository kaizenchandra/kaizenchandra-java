# Problem 81: Permuting Two Arrays

## 1. Problem overview

| Attribute | Details |
|---|---|
| Problem number | 81 |
| Platform | HackerRank |
| Problem title | Permuting Two Arrays |
| Difficulty | Easy |
| Category | Greedy |
| Primary pattern | Opposite sorted pairing |
| Secondary patterns | Exchange argument |
| Data structures | Two sorted int copies |
| Programming language | Java |
| Java compatibility | Java 17 target. Executed locally on Java 8, 17, and 21. |
| Optimal time complexity | O(n log n) |
| Auxiliary space complexity | O(n) |
| Problem URL | [Official HackerRank challenge](https://www.hackerrank.com/challenges/two-arrays/problem) |
| Verification status | Verified |

## 2. Problem statement

Permute two equally long integer arrays so the sum at every corresponding pair is at least k, if possible.

## 3. Constraints

- 1 ≤ q ≤ 10.
- 1 ≤ n ≤ 1,000.
- 1 ≤ k ≤ 10⁹.
- Values in either array are between 0 and 10⁹.

Sorting opposite ways pairs the weakest available entry with the strongest potential partner. Use long for the sum to make the arithmetic explicit.

## 4. Input and output format

### Input format

Read q. For each case read n and k, then one line for each array.

### Output format

Return YES if feasible, otherwise NO.

### Function signature

```java
public static String twoArrays(int k, List<Integer> A, List<Integer> B)
```

### Sample input

The first official sample is shown below.

```text
2
3 10
2 1 3
7 8 9
4 5
1 2 2 1
3 3 3 4
```

### Sample output

```text
YES
NO
```

### Sample explanation

The first case pairs (1,9), (2,8), and (3,7). In the second case two 1s each need a value at least 4, but only one is available.

## 5. Interview explanation

I sort A from smallest to largest and consider its smallest remaining value first. The largest remaining B value is its best possible partner. If even that sum is too small, there can be no valid pairing. Otherwise I can commit to this pair. If a feasible solution had matched the largest B value with a larger A value, I swap the two B partners. The smaller A can only get a better partner, and the larger A can accept what the smaller one originally used. This exchange preserves feasibility, so I repeat the decision. Sorting both arrays dominates the runtime, and the paired scan is linear. Two equal entries still represent separate items, and every sorted position takes part in one pairing.

## 6. Algorithmic intuition and pattern recognition

Threshold matching here is monotone in both inputs. The most constrained item can consume the strongest available partner without excluding a feasible matching.

## 7. Approach 1 — Brute-force solution

### Intuition

Try every permutation of one array.

### Algorithm

1. Fix the order of A.
2. Enumerate assignments of B values.
3. Check the threshold on each pair.

### Pseudocode

```text
for every permutation B: return YES if all paired sums meet k
```

### Complexity

- Time O(n·n!).
- Auxiliary space O(n).

### Limitations

Exhaustive enumeration is impractical even at moderate n.

## 8. Approach 2 — Improved solution

A sorted multiset of B can instead supply the smallest value that meets each A value’s requirement. This also takes O(n log n), but uses more bookkeeping than an opposite-order scan.

## 9. Approach 3 — Optimal solution

### 9.1 Core insight

If a matching exists, it can pair the smallest A with the largest B.

### 9.2 Algorithm

1. Copy and sort both arrays ascending.
2. Pair index i from A with n−1−i from B.
3. Return NO on the first insufficient sum or YES after all pairs.

### 9.3 Data structure selection

Primitive arrays hold the sorted copies and avoid mutating the supplied lists.

### 9.4 Pseudocode

```text
sort a,b ascending
for i in 0..n-1: if a[i]+b[n-1-i]<k: return NO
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
    public static String twoArrays(int k, List<Integer> A, List<Integer> B) {
        int[] first = sortedCopy(A);
        int[] second = sortedCopy(B);
        for (int i = 0; i < first.length; i++) {
            if ((long) first[i] + second[second.length - 1 - i] < k) {
                return "NO";
            }
        }
        return "YES";
    }

    private static int[] sortedCopy(List<Integer> source) {
        int[] values = new int[source.size()];
        int index = 0;
        for (int value : source) {
            values[index++] = value;
        }
        Arrays.sort(values);
        return values;
    }
}
```

## 11. Code walkthrough

The code sorts both copies in the same direction and indexes the second backward. Equality with k qualifies.

## 12. Detailed dry run

### Input

```text
1
4 9
6 1 4 3
3 5 8 6
```

### Initial state

Sorted A is [1,3,4,6]. Reverse-sorted B is [8,6,5,3].

### Step-by-step execution

| A | B | Sum | Result |
|---|---|---|---|
| 1 | 8 | 9 | pass |
| 3 | 6 | 9 | pass |
| 4 | 5 | 9 | pass |
| 6 | 3 | 9 | pass |

### Final output

```text
YES
```

## 13. Proof of correctness

If the smallest A plus the largest available B fails the threshold, no available B can satisfy that A. Otherwise consider any feasible matching. If the smallest A is paired with b and the largest B with another value a, exchanging those partners leaves the smallest A feasible and lets a use b because a is at least that smallest A. Thus a feasible matching exists with the chosen pair whenever one existed before. Induction on remaining pairs proves the algorithm.

## 14. Time and space complexity analysis

n is the length of either array.

### Time complexity

Sorting the copies costs O(n log n). Copying and validating pairs are O(n).

### Space complexity

The two primitive copies take O(n) space. Java’s primitive sort workspace also fits the O(n) bound.

### Approach comparison

| Approach | Time | Auxiliary space | Advantages | Limitations |
|---|---|---|---|---|
| Baseline | O(n·n!) | O(n) | Direct correctness reference | Exhaustive enumeration is impractical even at moderate n. |
| Sorted multiset matching | O(n log n) | O(n) | Finds a partner meeting the threshold | Maintains an ordered structure |
| Recommended | O(n log n) | O(n) | If a matching exists, it can pair the smallest A with the largest B. | Uses the verified input contract |

## 15. Edge cases and boundary conditions

- A one-element case needs just one comparison.
- Exactly k is accepted.
- A zero in A may force the use of a large B.
- Duplicates are distinct occurrences.

## 16. Test cases and expected results

Slashes in test inputs and outputs separate lines. Additional expected results were independently derived and then compared through the Java driver.

| Test | Input | Expected output | Purpose | Verification |
|---|---|---|---|---|
| TC01 | `2 / 3 10 / 2 1 3 / 7 8 9 / 4 5 / 1 2 2 1 / 3 3 3 4` | `YES / NO` | Official sample 1 | TESTED |
| TC02 | `1 / 1 5 / 2 / 3` | `YES` | Singleton equality | TESTED |
| TC03 | `1 / 1 3 / 1 / 1` | `NO` | Singleton impossible | TESTED |
| TC04 | `1 / 4 9 / 6 1 4 3 / 3 5 8 6` | `YES` | Every pair exactly meets threshold | TESTED |
| TC05 | `1 / 2 1000000000 / 1000000000 0 / 1000000000 1000000000` | `YES` | Large values and zero | TESTED |

## 17. Common mistakes and interview pitfalls

- Do not sort both arrays and pair matching indices.
- Do not reject equality.
- Widen before adding when generalizing beyond the verified limits.

## 18. Interview follow-up questions and answers

- Can we return a feasible assignment? Keep source indices alongside sorted values.
- Why does the same argument not optimize every pairing objective? It specifically preserves a lower-bound feasibility constraint.
- Can feasibility be checked faster with a small key domain? Build histograms and run the opposite pairing over occupied bins.

## 19. Key takeaways and revision notes

Match the smallest remaining value to the largest remaining option. Time O(n log n), extra space O(n).

## 20. References and validation status

- Specification **VERIFIED**. The canonical challenge page supplies the problem statement, difficulty, constraints, examples, and Java starter. [Official HackerRank challenge](https://www.hackerrank.com/challenges/two-arrays/problem).
- Compilation **COMPILED**. JDK 17 compiled Java 8 and Java 17 builds, which ran locally on Java 8, 17, and 21.
- Samples and additional cases **TESTED**. 1 official sample set, 4 additional cases, the dry run, and 0 separate stress cases passed.
- Differential testing **DIFFERENTIAL_TESTED**. 100 generated comparisons passed with seed 1729. Reference method — Enumerate partner permutations for small arrays.
- HackerRank submission **UNVERIFIED**. No submission was made.
