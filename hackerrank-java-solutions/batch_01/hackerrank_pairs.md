# Problem 21: Pairs

## 1. Problem overview

| Attribute | Details |
|---|---|
| Problem number | 21 |
| Platform | HackerRank |
| Problem title | Pairs |
| Difficulty | Medium |
| Category | Hashing |
| Primary pattern | Difference-pair lookup |
| Secondary patterns | Set membership |
| Data structures | HashSet of integers |
| Programming language | Java |
| Java compatibility | Java 17 target. Execution checked on Java 8, 17 and 21. |
| Optimal time complexity | O(n) expected |
| Auxiliary space complexity | O(n) |
| Problem URL | [Official HackerRank challenge](https://www.hackerrank.com/challenges/pairs/problem) |
| Verification status | Verified |

## 2. Problem statement

Count unordered pairs of distinct input values whose absolute difference is exactly k. The input values are unique and k is positive.

## 3. Constraints

- 2 ≤ n ≤ 100,000.
- 0 < k < 1,000,000,000.
- 0 < arr[i] < 2³¹ − 1.
- The input values are unique.

Every pair has one larger endpoint. Checking its predecessor by subtraction avoids the overflow risk of int addition near Integer.MAX_VALUE.

## 4. Input and output format

### Input format

Read n and k, then n space-separated integers.

### Output format

Return the number of pairs as int.

### Function signature


```java
public static int pairs(int k, List<Integer> arr)
```

The first official example is shown below.

### Sample input


```text
5 2
1 5 3 4 2
```

### Sample output


```text
3
```

### Sample explanation

For [1,5,3,4,2] and k = 2, the pairs are (1,3), (2,4) and (3,5).

## 5. Interview explanation

A valid pair has a smaller and a larger value because k is positive. I choose to count it at the larger endpoint. That means for each x I only need to ask whether x minus k belongs to the input. A pairwise scan would make this a quadratic search, so I preload a set of all input values. The set relies on the stated uniqueness, and looking only downward counts each pair exactly once regardless of input order. The subtraction fits Java int under these bounds. Overall it is expected linear time and linear auxiliary space. For k equal to two, a value of five only searches for three. Even if five appears before three in the input, preloading the set lets me count the pair.

## 6. Algorithmic intuition and pattern recognition

A fixed difference determines a single counterpart for each chosen endpoint. Choosing a canonical endpoint avoids double counting.

## 7. Approach 1 — Brute-force solution

### Intuition

Try each unordered pair.

### Algorithm

1. Visit each pair of positions with i < j.
2. Compare the absolute value difference to k.
3. Count successful comparisons.

### Pseudocode


```text
for each i < j:
    if abs(arr[i] - arr[j]) == k: count++
```

### Complexity

- Time O(n²).
- Auxiliary space O(1).

### Limitations

Quadratic comparisons.

## 8. Approach 2 — Improved solution

Sort a primitive copy. For a pair of indices i < j, advance j when the difference is too small and advance i when too large. At a match advance both, preserving i < j. Uniqueness makes each endpoint’s target unique.

## 9. Approach 3 — Optimal solution

### 9.1 Core insight

For the larger endpoint x, the only candidate partner is x − k.

### 9.2 Algorithm

1. Insert all values into a HashSet.
2. For each supplied value x, test membership of x − k.
3. Add one for each hit and return the count.

### 9.3 Data structure selection

The HashSet offers expected constant-time membership. No counts are needed because inputs are unique.

### 9.4 Pseudocode


```text
members = set of all values
answer = 0
for x in arr:
    if members contains (x - k): answer++
return answer
```

### 9.5 Algorithm visualization

The state transitions are shown in the dry-run table in section 12.

## 10. Optimal Java code solution

Replace the starter `Result` class with this class. Keep the supplied `Solution` driver. 


```java
import java.util.HashSet;
import java.util.List;
import java.util.Set;

class Result {
    public static int pairs(int k, List<Integer> arr) {
        Set<Integer> values = new HashSet<>(arr);
        int answer = 0;
        for (int value : arr) {
            if (values.contains(value - k)) {
                answer++;
            }
        }
        return answer;
    }
}
```

## 11. Code walkthrough

Constructing the set first handles any input ordering. Counting downward avoids double counting, and the low bound on x means x − k is also safely within int.

## 12. Detailed dry run

### Input


```text
5 2
8 2 6 4 11
```

### Initial state

Members are {2,4,6,8,11}; answer is zero.

### Step-by-step execution

| Current x | Target x−2 | Present? | Running count |
|---|---|---|---|
| 8 | 6 | Yes | 1 |
| 2 | 0 | No | 1 |
| 6 | 4 | Yes | 2 |
| 4 | 2 | Yes | 3 |
| 11 | 9 | No | 3 |

### Final output


```text
3
```

## 13. Proof of correctness

If x − k is in the set, then the two distinct values have difference k and form a valid pair. For any valid pair, the larger endpoint x will test exactly its smaller endpoint. The smaller endpoint cannot count the same pair using the downward test. Each input endpoint is processed once, establishing exact coverage.

## 14. Time and space complexity analysis

Let n be the input length.

### Time complexity

Set construction and n lookups take expected Θ(n) under ordinary hashing. The worst-case decision must allow reading the input.

### Space complexity

The set stores n keys. The result fits int because each larger endpoint contributes at most one pair.

### Approach comparison

| Approach | Time complexity | Auxiliary space | Advantages | Limitations |
|---|---|---|---|---|
| Baseline | O(n²) | O(1) | Direct condition | Quadratic comparisons. |
| Sort and two pointers | O(n log n) | O(n) | Comparison-based alternative | Requires sorting and a copy |
| Recommended | O(n) expected | O(n) | Expected linear input scan | Depends on hashing and uniqueness |

## 15. Edge cases and boundary conditions

- An isolated value contributes zero.
- A sequence spaced by k can generate n − 1 pairs.
- Near-maximum positive ints are safe with a downward search.

## 16. Test cases and expected results

A slash in the input or output column separates lines. Every listed case was executed locally through the HackerRank Java 8 starter driver. Additional examples were independently derived before execution.

| Test case | Input | Expected output | Purpose | Verification |
|---|---|---|---|---|
| TC01 | `5 2 / 1 5 3 4 2` | `3` | Official sample 1 | TESTED |
| TC02 | `2 1 / 1 2` | `1` | Minimum size with match | TESTED |
| TC03 | `3 5 / 1 3 4` | `0` | No pair | TESTED |
| TC04 | `3 2 / 2147483646 2147483644 1` | `1` | Near the positive int bound | TESTED |
| TC05 | `4 3 / 7 1 10 4` | `3` | Unsorted chain | TESTED |

## 17. Common mistakes and interview pitfalls

- Checking both x − k and x + k counts every pair twice.
- Using x + k in int can wrap.
- The uniqueness guarantee matters if pairs are counted by occurrence.

## 18. Interview follow-up questions and answers

- What if values repeat? Count occurrences and multiply frequencies for each larger value and its predecessor.
- What if k is zero? For occurrence pairs, each count f contributes f(f − 1)/2.
- Can you count pairs online? Check both offsets against earlier values in a set before inserting the current value.

## 19. Key takeaways and revision notes

Pick one endpoint and perform one membership check. Time O(n) expected, auxiliary space O(n).

## 20. References and validation status

- Specification **VERIFIED**. The canonical challenge page supplies the statement, constraints, samples, and Java 8 starter. [HackerRank challenge](https://www.hackerrank.com/challenges/pairs/problem).
- Java **COMPILED**. JDK 17 built the assembled starter with both `--release 8` and `--release 17`. The Java 8 build ran on JDK 8. The Java 17 build ran on JDK 17 and JDK 21.
- Official samples **TESTED**. 1 official sample input/output sets passed.
- Additional cases **TESTED**. 4 table cases and the dry run passed. 1 stress cases passed.
- Differential testing **DIFFERENTIAL_TESTED**. 100 generated stdin cases matched an independent reference using seed 1729. Reference method — Pairwise comparison of absolute differences.
- HackerRank submission **UNVERIFIED**. No submission was made.
- Java reference. [Java 17 HashMap API and complexity assumptions](https://docs.oracle.com/en/java/javase/17/docs/api/java.base/java/util/HashMap.html).
