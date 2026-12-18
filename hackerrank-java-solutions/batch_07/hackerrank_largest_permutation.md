# Problem 156: Largest Permutation

## 1. Problem overview

| Attribute | Details |
|---|---|
| Problem number | 156 |
| Platform | HackerRank |
| Problem title | Largest Permutation |
| Difficulty | Easy |
| Category | Greedy |
| Primary pattern | Leftmost lexicographic maximization |
| Secondary patterns | Inverse permutation, arbitrary transpositions |
| Data structures | Position index and mutable result list |
| Programming language | Java |
| Java compatibility | Java 17 target, tested on Java 8, 17 and 21 |
| Optimal time complexity | O(n) |
| Auxiliary space complexity | O(n) |
| Problem URL | [Official challenge](https://www.hackerrank.com/challenges/largest-permutation/problem) |
| Verification status | Verified |

## 2. Problem statement

The input is a permutation of 1 through n. You may swap any two positions at most k times. Return the lexicographically largest permutation reachable within that budget.

## 3. Constraints

There are 1–100,000 values and 1≤k≤10⁹. Direct indexing by permutation values gives constant-time position lookups. Additional swaps are optional.

## 4. Input and output format

### Input format

Read n and k followed by the n permutation values.

### Output format

Return the rearranged permutation. The driver prints its entries separated by spaces.

### Function signature

```java
public static List<Integer> largestPermutation(int k, List<Integer> arr)
```

### Sample input

Official sample.

```text
5 1
4 2 3 5 1
```

### Sample output

```text
5 2 3 4 1
```

### Sample explanation

With one swap, moving 5 to the first position in [4,2,3,5,1] gives [5,2,3,4,1].

## 5. Interview explanation

Lexicographic order makes the earliest unresolved position the priority. If I still have a swap, I put the largest remaining value there. The permutation property lets me keep an array mapping each value to its current index, so the needed swap and both index updates are constant-time. Positions already holding the required value cost nothing. To justify the exact swap, consider any optimal target that puts the wanted value at the current position: in the permutation mapping current positions to their targets, the source of that value and the target position lie in the same cycle. Swapping them fixes the position and cuts the minimum remaining swap distance by one. So choosing the direct swap preserves feasibility for that target.

## 6. Algorithmic intuition and pattern recognition

A larger value at the earliest difference outweighs all suffix choices. An inverse index makes each such choice a single lookup and swap.

## 7. Approach 1 — Brute-force solution

### Intuition

Explore all permutations reachable in up to k swaps.

### Algorithm

1. Start from the input.
2. Generate every two-position swap up to the budget.
3. Return the largest visited permutation.

### Pseudocode

```text
BFS permutations to depth at most k
keep lexicographically largest visited state
```

### Complexity

Time O(S·n³). Auxiliary space O(Sn).

### Limitations

S can be factorial in n, and copying each state adds work.

## 8. Approach 2 — Improved solution

For each position scan the remaining suffix for the wanted value.

Time O(n²). Auxiliary space O(n) for an input copy. The greedy choice is the same, but repeatedly searching the suffix can dominate.

## 9. Approach 3 — Optimal solution

### 9.1 Core insight

Use the budget on the earliest improvable position and update the inverse permutation after every swap.

### 9.2 Algorithm

1. Copy the input and build value-to-index positions.
2. At index i aim to put n−i there.
3. If the value is elsewhere and budget remains, swap and update its position and the displaced position.
4. Return the resulting permutation.

### 9.3 Data structure selection

The list is random-access and writable. indexOf locates each distinct value in constant time.

### 9.4 Pseudocode

```text
for i while swaps remain:
    desired = n-i
    j = indexOf[desired]
    if j != i:
        swap positions i,j
        update indices of both values
        swaps--
```

### 9.5 Algorithm visualization

Section 12 traces the position map after each selected transposition.

## 10. Optimal Java code solution

Replace the supplied `Result` class with the class below. Put its imports with the starter imports and retain the supplied driver.

```java
import java.util.*;

class Result {
    public static List<Integer> largestPermutation(int k, List<Integer> arr) {
        List<Integer> result = new ArrayList<>(arr);
        int n = result.size();
        int[] indexOf = new int[n + 1];
        for (int i = 0; i < n; i++) {
            indexOf[result.get(i)] = i;
        }
        for (int i = 0; i < n && k > 0; i++) {
            int wanted = n - i;
            int oldIndex = indexOf[wanted];
            if (oldIndex != i) {
                int displaced = result.get(i);
                result.set(i, wanted);
                result.set(oldIndex, displaced);
                indexOf[wanted] = i;
                indexOf[displaced] = oldIndex;
                k--;
            }
        }
        return result;
    }
}
```

## 11. Code walkthrough

- An already maximal prefix never consumes budget.
- The displaced value must be remapped as well as the desired value.
- The copy keeps the caller's list unchanged.

## 12. Detailed dry run

### Input

```text
6 2
2 5 1 6 4 3
```

### Initial state

The budget is two and the prefix is empty.

### Step-by-step execution

| Step | Current element/state | Operation | Updated state | Result |
|---:|---|---|---|---|
| 1 | Index 0 | Swap needed 6 with position 3 | [6,5,1,2,4,3] | One swap remains |
| 2 | Index 1 | Value 5 already correct | Unchanged | One swap remains |
| 3 | Index 2 | Swap needed 4 with position 4 | [6,5,4,2,1,3] | Budget exhausted |

### Final output

```text
6 5 4 2 1 3
```

## 13. Proof of correctness

With a positive budget the maximal available value can be put at the next position using at most one swap, so every lexicographically optimal completion fixes that value there. Consider an optimal reachable target with the existing prefix. The permutation of current positions to targets has minimum swap distance equal to n minus its cycle count. If the desired value is elsewhere, its current position points to i in that permutation, so swapping it into i splits off i as a fixed point and reduces that distance by one. The target remains reachable with the remaining budget. Inductively every chosen position can belong to an optimal target. If the budget runs out, the current permutation is the only reachable completion.

## 14. Time and space complexity analysis

### Time complexity

Initialize n positions and process at most n indices, O(n) total.

### Space complexity

The returned list holds n values. The inverse-position array needs O(n) auxiliary space.

### Approach comparison

| Approach | Time | Auxiliary space | Trade-off |
|---|---|---|---|
| Baseline | O(S·n³) | O(Sn) | Exact bounded-swap oracle |
| Greedy suffix scan | O(n²) | O(n) for an input copy | No inverse map, slower searches |
| Recommended | O(n) | O(n) | Constant-time value lookup per greedy step |

## 15. Edge cases and boundary conditions

- An already descending permutation requires no swaps.
- A single value never changes.
- A spare budget greater than n does not require extra moves.

## 16. Test cases and expected results

The fixtures below ran locally on all three Java runtimes. Input and output cells preserve line order.

| Test case | Input | Expected output | Purpose | Verification |
|---|---|---|---|---|
| TC01 | 5 1<br>4 2 3 5 1 | 5 2 3 4 1 | Official sample | TESTED |
| TC02 | 3 1<br>2 1 3 | 3 1 2 | Official sample | TESTED |
| TC03 | 2 1<br>2 1 | 2 1 | Official sample | TESTED |
| TC04 | 1 7<br>1 | 1 | Single value | TESTED |
| TC05 | 4 2<br>4 3 2 1 | 4 3 2 1 | Already descending | TESTED |
| TC06 | 4 2<br>1 2 3 4 | 4 3 2 1 | Two swaps complete the order | TESTED |
| TC07 | 6 2<br>2 5 1 6 4 3 | 6 5 4 2 1 3 | Detailed dry run | TESTED |
| TC08 | Maximum length and large swap budget (generated) | 100000 99999 99998 99997… (588894 characters) | Maximum length and large swap budget | TESTED |

## 17. Common mistakes and interview pitfalls

- Spending budget on an already correct position prevents later improvements.
- Updating only one entry of the index array breaks future lookups.
- Locking a smaller value at the earliest improvable position makes a lexicographically weaker result.

## 18. Interview follow-up questions and answers

- **How could you output the swaps?** Record each chosen pair of indices before applying the transposition.
- **What if swaps had to be adjacent?** A value's move cost depends on its distance, so the direct-swap proof no longer applies.
- **Could the solution edit the input in place?** Yes for a mutable random-access list, with the same inverse array.

## 19. Key takeaways and revision notes

Fix the earliest improvable position to its maximum feasible value and locate it through an inverse permutation.

- Time O(n).
- Auxiliary space O(n).

## 20. References and validation status

- Official specification and Java starter. [HackerRank — Largest Permutation](https://www.hackerrank.com/challenges/largest-permutation/problem)
- **VERIFIED**. The public statement and Java submission contract agree for the implemented behavior.
- **COMPILED**. JDK 17 compiled the code in Java 8 and Java 17 release modes.
- **TESTED**. 3 official sample or worked-example fixture(s), 3 additional fixture(s), the dry run and 1 stress or numeric-width fixture(s) passed on each of Java 8, 17 and 21.
- **DIFFERENTIAL_TESTED**. 100 generated comparisons passed on each JVM with seed 1729. The reference used enumerating all states reachable by the allowed number of swaps.
- HackerRank acceptance **UNVERIFIED**. No platform submission was made.
