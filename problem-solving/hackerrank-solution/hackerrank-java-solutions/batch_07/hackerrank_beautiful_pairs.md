# Problem 153: Beautiful Pairs

## 1. Problem overview

| Attribute | Details |
|---|---|
| Problem number | 153 |
| Platform | HackerRank |
| Problem title | Beautiful Pairs |
| Difficulty | Easy |
| Category | Hashing |
| Primary pattern | Frequency matching and forced replacement |
| Secondary patterns | Multiset intersection |
| Data structures | Bounded frequency array |
| Programming language | Java |
| Java compatibility | Java 17 target, tested on Java 8, 17 and 21 |
| Optimal time complexity | O(n+U) |
| Auxiliary space complexity | O(U) |
| Problem URL | [Official challenge](https://www.hackerrank.com/challenges/beautiful-pairs/problem) |
| Verification status | Verified |

## 2. Problem statement

A beautiful pair matches one index of A to one index of B with the same value. Across chosen pairs no index can be reused. Change exactly one element of B to a different value and maximize the resulting number of pairs.

## 3. Constraints

Both arrays have 1–1,000 entries, each originally in 1–1,000. Frequencies give the disjoint matching size. The replacement must actually change the value.

## 4. Input and output format

### Input format

Read n, then n values of A and n values of B.

### Output format

Return the maximum number of disjoint pairs after the one mandatory replacement.

### Function signature

```java
public static int beautifulPairs(List<Integer> A, List<Integer> B)
```

### Sample input

Official sample.

```text
4
1 2 3 4
1 2 3 3
```

### Sample output

```text
4
```

### Sample explanation

In [1,2,3,4] and [1,2,3,3], three pairs exist. Change the spare 3 in B to 4 to create the fourth pair.

## 5. Interview explanation

I first count the best matching before any edit. Copies of the same value are interchangeable, so each value contributes the smaller of its two frequencies. I can implement that by counting A and consuming a copy whenever I see a matching B value. If the result is below n, there is both an unused B occurrence and an unmatched A occurrence. Their values differ; otherwise another match would already be possible. Replacing the surplus B value with the deficient A value gains exactly one match, which is the best one edit can do. If all n entries already match, the two multisets are identical. Any actual replacement creates one deficit and one surplus, so the forced edit drops the result to n minus one.

## 6. Algorithmic intuition and pattern recognition

Match by value rather than by index. The edit affects exactly two frequency groups: the old value and the replacement value.

## 7. Approach 1 — Brute-force solution

### Intuition

Try each editable index and each candidate replacement and recompute disjoint matches.

### Algorithm

1. Choose one B index.
2. Try changing it to every value present in A or a spare distinct value.
3. Recompute the best equality matching and keep the maximum.

### Pseudocode

```text
for index i in B:
    for replacement value v different from B[i]:
        evaluate maximum disjoint matches with B[i] replaced
```

### Complexity

Time O(nU(n+U)) with bounded counts. Auxiliary space O(n+U).

### Limitations

Recomputing the same frequency match for every edit wastes work.

## 8. Approach 2 — Improved solution

Sort copies and count common values with two advancing pointers, then apply the same edit rule.

Time O(n log n). Auxiliary space O(n). Sorting supports an arbitrary value domain. The stated bounded inputs support a direct frequency array.

## 9. Approach 3 — Optimal solution

### 9.1 Core insight

An imperfect initial matching gains one by fixing a surplus. A perfect initial matching must lose one to the required change.

### 9.2 Algorithm

1. Count the occurrence of every value in A.
2. Consume available counts while walking B and track matches.
3. Return n−1 if all values matched, otherwise matches+1.

### 9.3 Data structure selection

The counter array tracks unused copies in A by value, so repeated values are matched at most once per occurrence.

### 9.4 Pseudocode

```text
count A
for b in B:
    if remainingA[b] > 0: decrement and increment matched
return matched-1 if matched == n else matched+1
```

### 9.5 Algorithm visualization

Section 12 traces how the unmatched occurrence in each array identifies the improving edit.

## 10. Optimal Java code solution

Replace the supplied `Result` class with the class below. Put its imports with the starter imports and retain the supplied driver.

```java
import java.util.*;

class Result {
    public static int beautifulPairs(List<Integer> A, List<Integer> B) {
        int[] available = new int[1001];
        for (int value : A) {
            available[value]++;
        }
        int pairs = 0;
        for (int value : B) {
            if (available[value] > 0) {
                available[value]--;
                pairs++;
            }
        }
        return pairs == A.size() ? pairs - 1 : pairs + 1;
    }
}
```

## 11. Code walkthrough

- Nonzero counts indicate an unmatched A occurrence with the desired value.
- Decrementing on use enforces disjointness.
- No explicit reconstruction is required for the requested maximum.

## 12. Detailed dry run

### Input

```text
5
2 2 4 7 7
2 4 4 7 9
```

### Initial state

A has two 2s, one 4 and two 7s.

### Step-by-step execution

| Step | Current element/state | Operation | Updated state | Result |
|---:|---|---|---|---|
| 1 | B values 2 and 4 | Consume one available copy of each | A still has 2,7,7 | 2 matches |
| 2 | Second 4 | No 4 remains | This 4 is unmatched | 2 matches |
| 3 | B values 7 and 9 | Match 7; 9 stays unmatched | A still has 2,7 | 3 matches |
| 4 | Edit surplus | Replace 9 with 2 | Gains one match | 4 |

### Final output

```text
4
```

## 13. Proof of correctness

Matching equal values independently attains the min of their frequencies for every value, and no value can contribute more. The scan computes this exact sum. If the sum is below n, an unmatched A value and an unmatched B value differ; otherwise they could have matched. Changing the latter to the former increases one bucket's minimum by one and leaves other minima unchanged. No edit can add more than one pair, since only one B occurrence changes. If all occurrences match, reducing an old frequency removes one from the sum and increasing a different full frequency does not help. Thus the returned adjustment is exact.

## 14. Time and space complexity analysis

### Time complexity

For n entries per array and value bound U, initialization is O(U) and the two scans O(n), total O(n+U).

### Space complexity

The frequency array is O(U). The lists are passed in and the result is scalar.

### Approach comparison

| Approach | Time | Auxiliary space | Trade-off |
|---|---|---|---|
| Baseline | O(nU(n+U)) with bounded counts | O(n+U) | Small exact edit oracle |
| Sorted multiset intersection | O(n log n) | O(n) | Avoids allocating by value range |
| Recommended | O(n+U) | O(U) | Avoids searching individual replacement choices |

## 15. Edge cases and boundary conditions

- If n=1 and values match, the forced change gives zero pairs.
- If the original multisets differ, at least one pair can be gained.
- Duplicates do not allow an index to be reused.

## 16. Test cases and expected results

The fixtures below ran locally on all three Java runtimes. Input and output cells preserve line order.

| Test case | Input | Expected output | Purpose | Verification |
|---|---|---|---|---|
| TC01 | 4<br>1 2 3 4<br>1 2 3 3 | 4 | Official sample | TESTED |
| TC02 | 6<br>3 5 7 11 5 8<br>5 7 11 10 5 8 | 6 | Official sample | TESTED |
| TC03 | 1<br>5<br>5 | 0 | One matching value | TESTED |
| TC04 | 1<br>4<br>5 | 1 | One mismatched value | TESTED |
| TC05 | 4<br>1 1 3 3<br>3 3 1 1 | 3 | Two identical multisets with duplicates | TESTED |
| TC06 | 5<br>2 2 4 7 7<br>2 4 4 7 9 | 4 | Detailed dry run | TESTED |
| TC07 | Maximum duplicate counts with forced change (generated) | 999 | Maximum duplicate counts with forced change | TESTED |

## 17. Common mistakes and interview pitfalls

- Leaving B unchanged when it already matches ignores the mandatory edit.
- Counting all pairs of equal occurrences overcounts combinations that share an index.
- Adding one even when all n entries match claims an impossible result.

## 18. Interview follow-up questions and answers

- **Can you return a concrete replacement?** Find any unmatched B index and any unmatched A value, or choose any genuinely different value in the perfect case.
- **How would an unbounded value range change the implementation?** Use a map or sorted copies to compute the multiset intersection.
- **What if the change were optional?** Keep n if already fully matched.

## 19. Key takeaways and revision notes

Reduce equal-value matching to frequencies, then handle the compulsory edit separately.

- Time O(n+U).
- Auxiliary space O(U).

## 20. References and validation status

- Official specification and Java starter. [HackerRank — Beautiful Pairs](https://www.hackerrank.com/challenges/beautiful-pairs/problem)
- **VERIFIED**. The public statement and Java submission contract agree for the implemented behavior.
- **COMPILED**. JDK 17 compiled the code in Java 8 and Java 17 release modes.
- **TESTED**. 2 official sample or worked-example fixture(s), 3 additional fixture(s), the dry run and 1 stress or numeric-width fixture(s) passed on each of Java 8, 17 and 21.
- **DIFFERENTIAL_TESTED**. 100 generated comparisons passed on each JVM with seed 1729. The reference used trying all relevant replacement values and matching individual unused positions.
- HackerRank acceptance **UNVERIFIED**. No platform submission was made.
