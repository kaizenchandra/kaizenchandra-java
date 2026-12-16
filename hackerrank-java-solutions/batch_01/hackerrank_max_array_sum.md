# Problem 19: Max Array Sum

## 1. Problem overview

| Attribute | Details |
|---|---|
| Problem number | 19 |
| Platform | HackerRank |
| Problem title | Max Array Sum |
| Difficulty | Medium |
| Category | Dynamic programming |
| Primary pattern | Take-or-skip recurrence |
| Secondary patterns | Nonadjacent selection |
| Data structures | Two rolling DP states |
| Programming language | Java |
| Java compatibility | Java 17 target. Execution checked on Java 8, 17 and 21. |
| Optimal time complexity | O(n) |
| Auxiliary space complexity | O(1) |
| Problem URL | [Official HackerRank challenge](https://www.hackerrank.com/challenges/max-array-sum/problem) |
| Verification status | Verified |

## 2. Problem statement

Choose a subset of array positions with no adjacent selections, maximizing the sum. The empty subset is permitted, so negative-only input returns zero.

## 3. Constraints

- 1 ≤ n ≤ 100,000.
- −10,000 ≤ arr[i] ≤ 10,000.

The maximum number of picks is ceil(n/2). Its product with 10,000 is at most 500,000,000, so int suffices. Use iteration to handle long arrays.

## 4. Input and output format

### Input format

Read n, then n space-separated integers.

### Output format

Return the largest sum as int.

### Function signature


```java
static int maxSubsetSum(int[] arr)
```

The first official example is shown below.

### Sample input


```text
5
3 7 4 6 5
```

### Sample output


```text
13
```

### Sample explanation

For [3,7,4,6,5], choosing 7 and 6 at indices 1 and 3 gives the maximum 13.

## 5. Interview explanation

At each index I either skip the value or take it. If I skip, I keep the best sum from the previous prefix. If I take it, the previous element must be excluded, so I add its value to the best sum ending two positions back. Exhaustive branching repeats those prefix computations, while an iterative DP evaluates each prefix once. The empty subset gives a base value of zero and naturally protects negative-only cases. Since each state needs only the two previous states, I keep two integers and advance them after computing the new best. That gives linear time and constant space. For a prefix where the current value is negative, the skip option remains available. For a positive peak, the take option may still lose if the adjacent previous peak is better.

## 6. Algorithmic intuition and pattern recognition

Local exclusion creates a bounded dependency between adjacent prefixes. The same take-or-skip structure appears in path independent-set and scheduling problems.

## 7. Approach 1 — Brute-force solution

### Intuition

Recursively branch at each item.

### Algorithm

1. Branch to the next item when skipping.
2. Branch two positions forward when taking.
3. Keep the larger total.

### Pseudocode


```text
solve(i) = max(solve(i+1), a[i] + solve(i+2))
solve(i) = 0 for i outside the array
```

### Complexity

- Time O(2ⁿ) upper bound.
- Auxiliary space O(n).

### Limitations

Repeated subproblems and deep recursion.

## 8. Approach 2 — Improved solution

Fill a prefix table with dp[i] = max(dp[i−1], dp[i−2] + current). Time is linear and the stored decisions allow traceback.

## 9. Approach 3 — Optimal solution

### 9.1 Core insight

The current optimum is determined by the preceding two prefix answers.

### 9.2 Algorithm

1. Initialize the virtual previous prefix states to zero.
2. For every element compute the best of skipping and selecting it.
3. Advance the rolling states and return the final best.

### 9.3 Data structure selection

Two int values represent the last two prefix optima. No input mutation is required.

### 9.4 Pseudocode


```text
twoBack = 0; oneBack = 0
for value in arr:
    current = max(oneBack, twoBack + value)
    twoBack = oneBack
    oneBack = current
return oneBack
```

### 9.5 Algorithm visualization

The state transitions are shown in the dry-run table in section 12.

## 10. Optimal Java code solution

`maxSubsetSum` and its helpers belong inside the supplied `Solution` class. Put any imports above the class. 


```java
static int maxSubsetSum(int[] arr) {
    int twoBack = 0;
    int oneBack = 0;
    for (int value : arr) {
        int current = Math.max(oneBack, twoBack + value);
        twoBack = oneBack;
        oneBack = current;
    }
    return oneBack;
}
```

## 11. Code walkthrough

The update order preserves the old smaller-prefix states. Negative values cannot force the total below zero because skipping remains possible.

## 12. Detailed dry run

### Input


```text
6
4 -3 5 9 -2 7
```

### Initial state

The two virtual base states are both zero.

### Step-by-step execution

| Index | Value | Skip | Take | Best through index |
|---|---|---|---|---|
| 0 | 4 | 0 | 4 | 4 |
| 1 | −3 | 4 | −3 | 4 |
| 2 | 5 | 4 | 9 | 9 |
| 3 | 9 | 9 | 13 | 13 |
| 4 | −2 | 13 | 7 | 13 |
| 5 | 7 | 13 | 20 | 20 |

### Final output


```text
20
```

## 13. Proof of correctness

For a prefix ending at i, any optimum either omits i or includes it. In the omit case the optimum of the prefix through i−1 applies. Including i forces omission of i−1 and leaves precisely the subproblem through i−2, plus arr[i]. Each option is feasible and covers every valid subset. Starting at zero includes the empty subset. Induction establishes the optimal result for every processed prefix.

## 14. Time and space complexity analysis

Let n be array length.

### Time complexity

There is one constant-time recurrence per value. Reading all entries is required in the worst case.

### Space complexity

The two rolling prefix values and temporary current have constant size. The source array stays intact.

### Approach comparison

| Approach | Time complexity | Auxiliary space | Advantages | Limitations |
|---|---|---|---|---|
| Baseline | O(2ⁿ) upper bound | O(n) | Explains all feasible choices | Repeated subproblems and deep recursion. |
| DP array | O(n) | O(n) | Supports recovering picks | Stores previous states that length-only computation can discard |
| Recommended | O(n) | O(1) | Linear scan with constant state | Cannot reconstruct choices from the final state alone |

## 15. Edge cases and boundary conditions

- Negative singleton returns zero.
- Positive singleton returns itself.
- Adjacent local peaks can block one another.
- All positive maximum values fit int under the verified bound.

## 16. Test cases and expected results

A slash in the input or output column separates lines. Every listed case was executed locally through the HackerRank Java 8 starter driver. Additional examples were independently derived before execution.

| Test case | Input | Expected output | Purpose | Verification |
|---|---|---|---|---|
| TC01 | `5 / 3 7 4 6 5` | `13` | Official sample 1 | TESTED |
| TC02 | `5 / 2 1 5 8 4` | `11` | Official sample 2 | TESTED |
| TC03 | `5 / 3 5 -7 8 10` | `15` | Official sample 3 | TESTED |
| TC04 | `1 / -6` | `0` | Negative singleton | TESTED |
| TC05 | `1 / 9` | `9` | Positive singleton | TESTED |
| TC06 | `4 / 1 10 12 1` | `13` | Adjacent peaks | TESTED |

## 17. Common mistakes and interview pitfalls

- Starting at the first element can force a negative total.
- Use the state from two positions back when taking a value.
- Sorting destroys the adjacency relationship.

## 18. Interview follow-up questions and answers

- How can you reconstruct a maximizing subset? Keep the prefix table and trace which recurrence choice produced the best.
- What if the array is circular? Compare excluding the first position with excluding the last, handling a singleton separately.
- What if at least one pick is required? Add a nonempty-state condition or explicitly handle the all-nonpositive case.

## 19. Key takeaways and revision notes

Taking the current value skips its neighbor, so use the optimum two positions back. Time O(n), auxiliary space O(1).

## 20. References and validation status

- Specification **VERIFIED**. The Java 8 starter uses int[]. The Java 15 starter uses List<Integer>. This guide targets the Java 8 contract. [HackerRank challenge](https://www.hackerrank.com/challenges/max-array-sum/problem).
- Java **COMPILED**. JDK 17 built the assembled starter with both `--release 8` and `--release 17`. The Java 8 build ran on JDK 8. The Java 17 build ran on JDK 17 and JDK 21.
- Official samples **TESTED**. 3 official sample input/output sets passed.
- Additional cases **TESTED**. 3 table cases and the dry run passed. 1 stress cases passed.
- Differential testing **DIFFERENTIAL_TESTED**. 100 generated stdin cases matched an independent reference using seed 1729. Reference method — Enumerating all subsets of positions and rejecting adjacent picks.
- HackerRank submission **UNVERIFIED**. No submission was made.
