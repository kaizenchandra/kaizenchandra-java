# Problem 195: Knapsack

## 1. Problem overview

| Attribute | Details |
|---|---|
| Problem number | 195 |
| Platform | HackerRank |
| Problem title | Knapsack |
| Difficulty | Medium |
| Category | Dynamic programming |
| Primary pattern | Unbounded subset-sum reachability |
| Secondary patterns | Ascending sums, duplicate filtering |
| Data structures | Usable value and reachable sum arrays |
| Programming language | Java |
| Java compatibility | Java 17 target, tested on Java 8, 17 and 21 |
| Optimal time complexity | O(n+k+Uk) |
| Auxiliary space complexity | O(k) |
| Problem URL | [Official challenge](https://www.hackerrank.com/challenges/unbounded-knapsack/problem) |
| Verification status | Verified |

## 2. Problem statement

Choose any number of copies of available positive integers, including repeated copies of the same value. Return the largest sum no greater than k.

## 3. Constraints

There are 1–10 cases. Array size, capacity and each value lie in 1–2,000. Equal input values expose the same unlimited choice and can be merged.

## 4. Input and output format

### Input format

Read t, then n k and one line of n values for every case.

### Output format

Return the largest achievable total at most k. The driver must output one result per case.

### Function signature

```java
public static int unboundedKnapsack(int k, List<Integer> arr)
```

### Sample input

Official sample.

```text
2
3 12
1 6 9
5 9
3 4 4 4 8
```

### Sample output

```text
12
9
```

### Sample explanation

With capacity 12, using the value 6 twice reaches 12. With capacity 9, three copies of 3 reach 9 despite the repeated 4 values in the input list.

## 5. Interview explanation

I treat every achievable total as a Boolean state. Zero is reachable without taking anything. For each allowed value I scan totals upward, because if total minus that value became reachable earlier in the same pass I want to reuse the value again. This is the opposite of the descending update for a zero-one knapsack. After processing the weights, the highest reachable sum up to the capacity is the answer. I ignore weights above the limit and merge duplicate values, since every distinct value is already reusable arbitrarily. If the exact capacity becomes reachable I can return immediately. The work is proportional to capacity times the number of usable values, and I only store two arrays indexed by the small capacity.

## 6. Algorithmic intuition and pattern recognition

Unlimited reuse is established by the update direction. A newly reachable smaller total can immediately support a larger total using the current value again.

## 7. Approach 1 — Brute-force solution

### Intuition

Enumerate a feasible multiplicity for every distinct value and compare resulting sums.

### Algorithm

1. Try zero or more copies of each value up to the remaining capacity.
2. Accumulate the resulting total.
3. Keep the best feasible total.

### Pseudocode

```text
search(weightIndex, remaining):
    try count 0..remaining div value[weightIndex]
    maximize packed total
```

### Complexity

Time Exponential in the number of weighted choices. Auxiliary space O(U).

### Limitations

Different multiplicity combinations reach the same sum and repeat subsequent work.

## 8. Approach 2 — Improved solution

Treat sums as graph vertices and visit every reachable one by adding available values.

Time O(n+k+Uk). Auxiliary space O(k). A visited traversal is equally efficient asymptotically and may visit fewer sums. The ascending DP uses direct array scans and a simple reuse invariant.

## 9. Approach 3 — Optimal solution

### 9.1 Core insight

Process totals upward for each distinct fitting weight, so every reachable smaller sum can use that weight again.

### 9.2 Algorithm

1. Record distinct values no larger than k.
2. Mark total zero reachable.
3. For each usable weight, propagate reachability upward across k.
4. Return k once achievable or scan downward for the largest recorded sum.

### 9.3 Data structure selection

One Boolean table deduplicates weights, and another records all achievable sums through capacity.

### 9.4 Pseudocode

```text
reachable[0]=true
for each distinct value v <= k:
    for s=v..k: reachable[s] |= reachable[s-v]
return largest reachable s
```

### 9.5 Algorithm visualization

Section 12 traces a value made reusable via its newly reached totals in the same scan.

## 10. Optimal Java code solution

Replace the supplied `Result` class with the class below. Put its imports with the starter imports and retain the supplied driver.

The public Java 8 driver reads `t` but processes only one case. In `Solution.main`, wrap the block from reading `firstMultipleInput` through that case's `bufferedWriter.newLine()` inside `for (int caseIndex = 0; caseIndex < t; caseIndex++) { ... }`. Keep reader and writer closure after the loop. The exact signature and corrected multi-case driver were tested.

```java
import java.util.*;

class Result {
    public static int unboundedKnapsack(int k, List<Integer> arr) {
        boolean[] usable = new boolean[k + 1];
        for (int value : arr) {
            if (value <= k) {
                usable[value] = true;
            }
        }
        boolean[] reachable = new boolean[k + 1];
        reachable[0] = true;
        for (int value = 1; value <= k; value++) {
            if (usable[value]) {
                for (int sum = value; sum <= k; sum++) {
                    reachable[sum] |= reachable[sum - value];
                }
                if (reachable[k]) {
                    return k;
                }
            }
        }
        int best = k;
        while (!reachable[best]) {
            best--;
        }
        return best;
    }
}
```

## 11. Code walkthrough

- The usable table collapses duplicate inputs and filters values above k.
- The ascending recurrence allows reuse without explicitly trying multiplicities.
- The final backward scan cannot pass zero because it is always reachable.

## 12. Detailed dry run

### Input

```text
1
3 15
4 7 7
```

### Initial state

Distinct usable values are 4 and 7. Reachable sums start at {0}.

### Step-by-step execution

| Step | Current element/state | Operation | Updated state | Result |
|---:|---|---|---|---|
| 1 | Process 4 | Scan upward and reuse new sums | {0,4,8,12} | Exact capacity unavailable |
| 2 | Process 7 | Add 7,11,14 and 15 where its predecessor is reachable | 15 achieved from 8+7 | Return 15 |

### Final output

```text
15
```

## 13. Proof of correctness

After a value v is processed, reachable[s] holds exactly when s can be formed using old values and any count of v. An achievable total either uses no v and was already reachable, or uses at least one v and can remove one copy to reach s−v. Ascending order has already considered any number of copies in that smaller total, yielding exact closure by induction on the sum. Thus all valid totals through k are marked by the end. Choosing the greatest marked total maximizes the requested sum.

## 14. Time and space complexity analysis

### Time complexity

For n entries, capacity k and U distinct fitting values, filtering costs O(n+k), and the sum passes O(Uk) worst case.

### Space complexity

The two size-(k+1) Boolean arrays use O(k) auxiliary space.

### Approach comparison

| Approach | Time | Auxiliary space | Trade-off |
|---|---|---|---|
| Baseline | Exponential in the number of weighted choices | O(U) | Direct unlimited-choice model |
| Sum graph traversal | O(n+k+Uk) | O(k) | Expands only currently reachable sums |
| Recommended | O(n+k+Uk) | O(k) | Simple unlimited-use reachability with exact-capacity exit |

## 15. Edge cases and boundary conditions

- If every weight exceeds k, zero is the only reachable total.
- Value one can fill any capacity.
- Duplicates cannot expand the set of achievable sums under unlimited reuse.

## 16. Test cases and expected results

The fixtures below ran locally on all three Java runtimes. Input and output cells preserve line order.

| Test case | Input | Expected output | Purpose | Verification |
|---|---|---|---|---|
| TC01 | 2<br>3 12<br>1 6 9<br>5 9<br>3 4 4 4 8 | 12<br>9 | Official sample | TESTED |
| TC02 | 1<br>2 3<br>4 8 | 0 | No item fits | TESTED |
| TC03 | 1<br>1 11<br>3 | 9 | Repeated copies improve the result | TESTED |
| TC04 | 2<br>2 8<br>3 5<br>2 7<br>4 9 | 8<br>4 | Mixed reachable and unreachable cases | TESTED |
| TC05 | 1<br>3 15<br>4 7 7 | 15 | Detailed dry run | TESTED |
| TC06 | Maximum capacity and many duplicate weights (generated) | 1999 | Maximum capacity and many duplicate weights | TESTED |

## 17. Common mistakes and interview pitfalls

- Descending totals incorrectly treats each value as once-only.
- Returning the first reachable total misses larger valid results.
- Ignoring the starter's missing test loop drops results after the first case.

## 18. Interview follow-up questions and answers

- **What if each weight could be used only once?** Iterate totals downward and retain separate occurrences if duplicates are allowed.
- **Can you reconstruct a choice?** Record the value which first made each sum reachable and follow sum minus value until zero.
- **Would this solve maximizing value with distinct weights and values?** That requires a numeric optimization DP, rather than Boolean total reachability.

## 19. Key takeaways and revision notes

In unbounded subset sum, ascending updates let a value's newly made totals feed the same pass.

- Time O(n+k+Uk).
- Auxiliary space O(k).

## 20. References and validation status

- Official specification and Java starter. [HackerRank — Knapsack](https://www.hackerrank.com/challenges/unbounded-knapsack/problem)
- **VERIFIED**. The public statement and Java submission contract agree for the implemented behavior.
- **COMPILED**. JDK 17 compiled the code in Java 8 and Java 17 release modes.
- **TESTED**. 1 official sample or worked-example fixture(s), 3 additional fixture(s), the dry run and 1 stress or numeric-width fixture(s) passed on each of Java 8, 17 and 21.
- **DIFFERENTIAL_TESTED**. 100 generated comparisons passed on each JVM with seed 1729. The reference used graph reachability over sums obtained by repeatedly adding any input value.
- HackerRank acceptance **UNVERIFIED**. No platform submission was made.
