# LeetCode 518 — Coin Change II

## 1. Problem Statement

Given distinct coin denominations `coins` and a nonnegative integer `amount`, return the number of unordered combinations that sum to the amount. Each denomination may be used arbitrarily many times. Return zero if there is no combination. The empty selection makes amount zero in one way. Leave `coins` unchanged.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 518 |
| Difficulty | Medium |
| Primary Pattern | Dynamic Programming |
| Supporting Patterns | Unbounded knapsack, counting combinations |
| Data Structures | Long array |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/coin-change-ii/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `amount=5, coins=[1,2,5]` | `4` | The choices are five ones, three ones and a two, one one and two twos, or a five. |
| `amount=3, coins=[2]` | `0` | Repeated twos cannot form an odd sum. |

### Constraints

- `1 ≤ coins.length ≤ 300`, `1 ≤ coins[i] ≤ 5000`, and `0 ≤ amount ≤ 5000`.
- Denominations are unique. The final answer fits a signed 32-bit integer.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

Treat a combination as counts for each denomination. When adding a coin type, split combinations of each sum into those using none of it and those using at least one, which come from the sum one coin smaller.

### 2.2 Pattern Recognition

The question asks for combinations and unlimited copies. Introduce each denomination once in the outer loop and process sums upward to let the smaller state reuse the current denomination.

### 2.3 Optimal Strategy

After processing a denomination, the row represents counts for the introduced denominations. Initialize `ways[0]=1`. For each coin c, in ascending sums s add `ways[s-c]` to the existing `ways[s]`, saturating at one past the greatest signed int.

### 2.4 Why This Approach?

A single array retains both the prior denomination count and the already-updated smaller count for the same row. Capping safely handles large irrelevant intermediate counts without changing a final answer that fits.

## 3. Interview Explanation

I would define a count by target sum and by which coin types are available. With no types, there is one way to make zero. For a new coin, combinations either omit it or contain at least one. Removing one copy in the second case leaves a combination at the smaller sum which may still use this coin. I loop over coin types outside and sums in increasing order, so that smaller count already includes the current type. This counts unordered combinations once, even with repeated coins. Some intermediate sums can have more ways than the final one, so I use a long array and cap every count at one above Integer.MAX_VALUE. Since all updates just add counts, the cap cannot change a final value below it. Time is O(c(A+1)) and auxiliary space is O(A+1).

## 4. Step-by-Step Algorithm

1. Allocate a row for sums zero through amount and set the count for zero to one.
2. Visit denominations in input order. For each coin, visit all sums from its value through amount.
3. Add the count at sum minus the coin to the existing count at sum and cap at one more than the largest int.
4. Return the amount entry as an int under the final-answer guarantee.

## 5. Optimal Java Solution

```java
class Solution {
    public int change(int amount, int[] coins) {
        long[] ways = new long[amount + 1];
        ways[0] = 1;
        long cap = (long) Integer.MAX_VALUE + 1;
        for (int coin : coins) {
            for (int sum = coin; sum <= amount; sum++) {
                ways[sum] = Math.min(cap, ways[sum] + ways[sum - coin]);
            }
        }
        return (int) ways[amount];
    }
}
```

### Code Explanation

At each update the destination still counts ways without this coin, and the lower index already permits this coin. The maximum value is `2³¹`, and any addition before capping is at most `2³²`, which fits in a long.

## 6. Detailed Dry Run

### 6.1 Input

`amount=5, coins=[1,2,5]`.

### 6.2 Initial State

The row for sums 0 through 5 is `[1,0,0,0,0,0]`.

```mermaid
flowchart TD
    A["Previous type row, sum s"] -->|"zero of current coin"| C["Current row, sum s"]
    B["Current type row, sum s - coin"] -->|"add a current coin"| C
```

### 6.3 Execution Trace

| Coin | Sums updated in order | Values written in order | Row after coin |
| --- | --- | --- | --- |
| 1 | 1,2,3,4,5 | 1,1,1,1,1 | [1,1,1,1,1,1] |
| 2 | 2,3,4,5 | 2,2,3,3 | [1,1,2,2,3,3] |
| 5 | 5 | 4 | [1,1,2,2,3,4] |

### 6.4 Final State and Output

Return 4. Distinct orders of the same coins contribute a single combination because the count groups choices by denomination.

## 7. Correctness Reasoning

The empty selection establishes the base row. For each additional type and sum, the combinations using zero copies and those using at least one copy are disjoint. Removing one current coin is a bijection from the latter set to combinations for the smaller sum under the current type set. Ascending updates provide that smaller entry. For nonnegative counts and cap C, capping either argument before adding and then capping the sum equals capping the exact sum. Thus each stored value is the capped true count by induction, and the promised final answer is exact.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Zero amount | `0, [2]` | `1` | The empty selection is counted. |
| Unreachable sum | `3, [2]` | `0` | Unreachable entries stay zero. |
| Reuse a denomination | `6, [2]` | `1` | The ascending order permits three copies. |
| Do not count permutations | `3, [1,2]` | `2` | The two orders of 1 and 2 form one combination. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

An exact target, distinct denominations, unlimited reuse, and unordered counting point to unbounded knapsack DP.

### 9.2 Problem-Solving Mental Model

Partition the count by whether the current denomination has a positive multiplicity. Which smaller state counts all combinations after removing one copy?

### 9.3 Key Insight to Remember

Place coins outside the loop to count combinations. Place sums in ascending order to reuse the current coin.

### 9.4 Common Mistakes and Pitfalls

Use one way for amount zero, and count the input types in the outer loop. The signed-int guarantee applies to the final sum only.

### 9.5 Interviewer Expectations

Explain the DP counting invariant, the reason order of loops matters, and the arithmetic safety of the chosen cap.

### 9.6 Pattern Transfer

Coin Change (322) uses the same unbounded denomination structure but minimizes the number of coins.

### 9.7 Memory Hook

One coin type at a time, add its copies through increasing sums.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**O(c(A + 1)).** With c denominations and target A, the active loop visits at most A states per denomination, plus the outer loop and row initialization.

### 10.2 Space Complexity

**O(A + 1) auxiliary.** One array covers sums zero through A. **O(1) output.** Return one bounded integer count.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | O(c(A + 1)) | With c denominations and target A, the active loop visits at most A states per denomination, plus the outer loop and row initialization. |
| Auxiliary Space | O(A + 1) | One array covers sums zero through A. |
| Output Space | O(1) | Return one bounded integer count. |

## 11. Quick Revision Notes

- Pattern: unbounded counting DP.
- State: ways to make a sum with types introduced so far.
- Initialize zero to one and use ascending sums.
- Bounds: O(c(A+1)) time and O(A+1) auxiliary space.
- Hook: types outside, increasing sums inside.
- Time O(c(A + 1)). Auxiliary space O(A + 1).
- One coin type at a time, add its copies through increasing sums.

## 12. References

- [LeetCode 518 — Coin Change II](https://leetcode.com/problems/coin-change-ii/description/)
