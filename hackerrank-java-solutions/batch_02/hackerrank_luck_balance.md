# Problem 48: Luck Balance

## 1. Problem overview

| Attribute | Details |
|---|---|
| Problem number | 48 |
| Platform | HackerRank |
| Problem title | Luck Balance |
| Difficulty | Easy |
| Category | Greedy |
| Primary pattern | Pick largest important losses |
| Secondary patterns | Exchange argument |
| Data structures | Primitive important-luck array |
| Programming language | Java |
| Java compatibility | Java 17 target. Execution checked on Java 8, 17 and 21. |
| Optimal time complexity | O(n + m log(m + 1)) |
| Auxiliary space complexity | O(n) |
| Problem URL | [Official HackerRank challenge](https://www.hackerrank.com/challenges/luck-balance/problem) |
| Verification status | Verified |

## 2. Problem statement

Losing a contest adds its luck value and winning deducts it. Lose at most k important contests, but any number of unimportant contests. Return the largest attainable final luck.

## 3. Constraints

- 1 ≤ n ≤ 100.
- 0 ≤ k ≤ n.
- 1 ≤ L[i] ≤ 10,000.
- Importance flags are 0 or 1.

All positive unimportant contests should be lost. The total magnitude is at most 1,000,000, which fits int.

## 4. Input and output format

### Input format

Read n and k, followed by n lines of luck value and importance flag.

### Output format

Return the maximum luck as int. A negative result is possible.

### Function signature


```java
public static int luckBalance(int k, List<List<Integer>> contests)
```

The first official example is shown below.

### Sample input


```text
6 3
5 1
2 1
1 1
8 1
10 0
5 0
```

### Sample output


```text
29
```

### Sample explanation

Lose the important contests worth 8, 5 and 2, win the one worth 1, and lose both unimportant contests. The total is 29.

## 5. Interview explanation

Losing an unimportant contest always helps because its luck is positive and uses no quota. For important ones, losing instead of winning improves the balance by twice the luck value. Therefore the quota should be spent on the largest important values. I compute the total as if every contest were lost, then change the required number of important contests to wins. Each change subtracts twice its luck. To minimize that deduction, I sort only the important values and switch the smallest ones first. An exchange between a smaller loss and a larger win can only improve the balance. The sort dominates the work, and the calculation is safe with int. If k is already at least the number of important contests, no switches are needed and the all-loss total is achievable.

## 6. Algorithmic intuition and pattern recognition

Convert every decision into its gain relative to a common baseline. Then spend the quota on the largest gains, or remove the smallest gains when starting from all losses.

## 7. Approach 1 — Brute-force solution

### Intuition

Enumerate the win/loss decision for each important contest.

### Algorithm

1. Always lose unimportant contests.
2. Try every subset of important contests to lose.
3. Keep the best total among those of size at most k.

### Pseudocode


```text
for subset of important contests with size <= k:
    calculate net luck using losses in subset and wins outside
    update best
```

### Complexity

- Time O(n + m2ᵐ).
- Auxiliary space O(m).

### Limitations

Exponential number of important-contest choices.

## 8. Approach 2 — Improved solution

Begin from all important wins. Keep the k largest loss improvements in a size-k min-heap, adding their contributions to the baseline. This can help for larger streams with a small k.

## 9. Approach 3 — Optimal solution

### 9.1 Core insight

Changing a loss to a win reduces luck by twice that contest’s value.

### 9.2 Algorithm

1. Sum all luck values and extract the important ones.
2. Sort the important values in ascending order.
3. Win the smallest max(0,m−k) important contests by subtracting twice their luck.

### 9.3 Data structure selection

A primitive array holds at most n important values. Only its populated prefix is sorted.

### 9.4 Pseudocode


```text
total = sum of all luck values
sort important luck values
for the smallest max(0,m-k) values: total -= 2*value
return total
```

### 9.5 Algorithm visualization

The state transitions are shown in the dry-run table in section 12.

## 10. Optimal Java code solution

Replace the starter `Result` class with this class. Keep the supplied `Solution` driver. 


```java
import java.util.Arrays;
import java.util.List;

class Result {
    public static int luckBalance(int k, List<List<Integer>> contests) {
        int[] important = new int[contests.size()];
        int count = 0;
        int total = 0;
        for (List<Integer> contest : contests) {
            int luck = contest.get(0);
            total += luck;
            if (contest.get(1) == 1) {
                important[count++] = luck;
            }
        }
        Arrays.sort(important, 0, count);
        for (int i = 0; i < count - k; i++) {
            total -= 2 * important[i];
        }
        return total;
    }
}
```

## 11. Code walkthrough

The all-loss sum includes every contest. The loop subtracts exactly one deduction per mandatory win, and its condition naturally skips when k covers all important contests.

## 12. Detailed dry run

### Input


```text
6 3
5 1
2 1
1 1
8 1
10 0
5 0
```

### Initial state

All-loss total is 31 and sorted important values are [1,2,5,8].

### Step-by-step execution

| Stage | Selected value | Adjustment | Balance |
|---|---|---|---|
| Lose all initially | all six | +31 | 31 |
| Enforce quota | smallest important value 1 | −2 | 29 |
| Stop | three important losses remain | none | 29 |

### Final output


```text
29
```

## 13. Proof of correctness

Losing each unimportant contest adds positive luck with no effect on the quota. Since every important loss also improves the result, an optimum loses min(k,m) important contests. Starting from all losses, this requires exactly max(0,m−k) important wins. Each win reduces the total by twice its luck. Choosing the smallest values minimizes the sum of those deductions. Equivalently, any inversion with a larger win than a loss can be swapped to improve or retain the balance.

## 14. Time and space complexity analysis

Let n be total contests and m the number of important ones.

### Time complexity

Reading and summing takes Θ(n). Sorting the populated important prefix takes O(m log(m + 1)) and applying deductions takes O(m).

### Space complexity

The primitive array reserves n slots. It holds only important values and does not mutate the input.

### Approach comparison

| Approach | Time complexity | Auxiliary space | Advantages | Limitations |
|---|---|---|---|---|
| Baseline | O(n + m2ᵐ) | O(m) | Exhaustive correctness oracle | Exponential number of important-contest choices. |
| Heap of chosen losses | O(n log(k + 2)) | O(min(k,m)) | Supports streaming important contests | More state to maintain when sorting this small input is simpler |
| Recommended | O(n + m log(m + 1)) | O(n) | Simple quota enforcement | Copies storage sized for all contests |

## 15. Edge cases and boundary conditions

- k=0 requires winning every important contest.
- When k is at least the important count, lose all contests.
- No important contests means the total is the sum.
- All important wins can yield negative luck.

## 16. Test cases and expected results

A slash in the input or output column separates lines. Every listed case was executed locally through the official HackerRank Java 8 starter driver. Additional examples were independently derived before execution.

| Test case | Input | Expected output | Purpose | Verification |
|---|---|---|---|---|
| TC01 | `6 3 / 5 1 / 2 1 / 1 1 / 8 1 / 10 0 / 5 0` | `29` | Official sample 1 | TESTED |
| TC02 | `1 0 / 10 1` | `-10` | Must win singleton | TESTED |
| TC03 | `1 0 / 8 0` | `8` | Unimportant at zero quota | TESTED |
| TC04 | `3 3 / 5 1 / 6 0 / 7 1` | `18` | Quota exceeds important count | TESTED |
| TC05 | `3 1 / 2 1 / 2 1 / 2 1` | `-2` | Equal importance values | TESTED |

## 17. Common mistakes and interview pitfalls

- Only important losses count against k.
- A loss switched to a win changes luck by twice its value.
- Winning the higher-value important contests gives up more luck.

## 18. Interview follow-up questions and answers

- What if some luck values were negative? A loss is no longer always beneficial; consider only positive gains when selecting up to k.
- What if exactly k losses were required? Select the best k even when a gain is nonpositive.
- How can memory shrink for streaming? Keep a heap of the best losses while accumulating the base total.

## 19. Key takeaways and revision notes

Use the loss quota on the largest positive improvements. Time O(n + m log(m + 1)), auxiliary space O(n).

## 20. References and validation status

- Specification **VERIFIED**. The canonical challenge page supplies the statement, constraints, samples, and Java 8 starter. [HackerRank challenge](https://www.hackerrank.com/challenges/luck-balance/problem).
- Java **COMPILED**. JDK 17 built the Java solution and its execution driver with both `--release 8` and `--release 17`. The Java 8 build ran on JDK 8. The Java 17 build ran on JDK 17 and JDK 21.
- Official samples **TESTED**. 1 official sample input/output sets passed.
- Additional cases **TESTED**. 4 table cases and the dry run passed.
- Differential testing **DIFFERENTIAL_TESTED**. 100 generated stdin cases matched an independent reference using seed 1729. Reference method — Enumerate every valid subset of losses.
- HackerRank submission **UNVERIFIED**. No submission was made.
