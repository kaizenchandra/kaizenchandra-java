# LeetCode 1672 — Richest Customer Wealth

## 1. Problem Statement

The row for a customer contains their balances across banks. A customer's wealth is the sum of those balances. Return the largest customer wealth. The rectangular input remains unchanged.

### Problem Information

| Attribute | Details |
| --- | --- |
| LeetCode Number | 1672 |
| Difficulty | Easy |
| Primary Pattern | Arrays and Strings |
| Supporting Patterns | Matrix traversal, running aggregation |
| Data Structures | Input matrix |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/richest-customer-wealth/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| [[1,5],[7,3],[3,5]] | 10 | The row totals are 6, 10, and 8. |
| [[1,2,3],[3,2,1]] | 6 | The richest customers can tie. |

### Constraints

- 1 ≤ m,n ≤ 50. The matrix has m rows, each with n balances.
- Each balance is between 1 and 100, so a customer's wealth is at most 5000.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

A row sum is the only relevant quantity for each customer. Track the maximum as soon as a row is complete.

### 2.2 Pattern Recognition

Look for aggregation within independent groups followed by a maximum over groups. Rows already group the balances by customer.

### 2.3 Optimal Strategy

Start the best wealth at zero. Sum one row at a time into a fresh accumulator and update the best after every row.

### 2.4 Why This Approach?

The algorithm reads each balance once and does not allocate an array of all totals. Reading all cells is required in a worst case where a change in any cell could alter the maximum.

## 3. Interview Explanation

I would calculate the total balance for each customer and track the largest total seen so far. The input already groups each customer's balances into one row, so the natural approach is an outer loop over customers and an inner loop over balances. I reset the current wealth to zero at the beginning of each row. After the inner loop, I compare the total with the running maximum. A tie needs no special handling because the result is the wealth value itself. The permitted balances are positive and the largest possible row sum is five thousand, so an int is enough and zero is a safe initial maximum. I visit every matrix entry once and use constant auxiliary space.

## 4. Step-by-Step Algorithm

1. Initialize the largest wealth to zero.
2. For every customer row, initialize a temporary wealth sum to zero.
3. Add each balance from that row to the sum.
4. Update the largest wealth from the row sum and return it after all rows.

## 5. Optimal Java Solution

```java
class Solution {
    public int maximumWealth(int[][] accounts) {
        int best = 0;
        for (int[] customer : accounts) {
            int wealth = 0;
            for (int balance : customer) {
                wealth += balance;
            }
            best = Math.max(best, wealth);
        }
        return best;
    }
}
```

### Code Explanation

The local wealth variable is scoped inside the outer loop, so balances from different customers cannot mix. The best variable records the maximum over fully processed customers.

## 6. Detailed Dry Run

### 6.1 Input

accounts = [[1,5],[7,3],[3,5]].

### 6.2 Initial State

best = 0. The first row's wealth is initialized to zero.

### 6.3 Execution Trace

| Customer row | Wealth after each balance | Final row sum | Best |
| --- | --- | --- | --- |
| [1,5] | 1,6 | 6 | 6 |
| [7,3] | 7,10 | 10 | 10 |
| [3,5] | 3,8 | 8 | 10 |

### 6.4 Final State and Output

Return 10, the wealth of the customer with balances 7 and 3.

## 7. Correctness Reasoning

The inner accumulator equals the sum of balances processed in its current row, so at row end it is the customer's wealth. After each update, best is the maximum of all completed row sums, by induction. Because at least one positive row exists, the initial zero is a valid lower bound. After all rows, best is exactly the desired wealth.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| One account | [[100]] | 100 | Minimum dimensions. |
| One bank | [[1],[100],[2]] | 100 | Compare across customers. |
| Tie | [[1,2],[2,1]] | 3 | Return the value, not a customer. |
| Maximum row | One row of fifty 100s | 5000 | int easily fits. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Look for a row-based group total followed by one maximum.

### 9.2 Problem-Solving Mental Model

Choose one accumulator for the current group and one for the finished groups.

### 9.3 Key Insight to Remember

Once a row sum has updated the maximum, it is no longer needed.

### 9.4 Common Mistakes and Pitfalls

Reset the row sum for every customer and do not take a maximum over single balances.

### 9.5 Interviewer Expectations

Identify the two aggregation levels and justify the integer bound.

### 9.6 Pattern Transfer

The same nested scan applies to largest daily total, maximum account-group sum, or any pre-grouped positive total problem.

### 9.7 Memory Hook

Sum each row and keep the largest.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**Θ(mn).** Add every balance in the m-by-n matrix once and compare each of the m row totals.

### 10.2 Space Complexity

**O(1) auxiliary.** Keep only the current sum and the maximum. **O(1) output.** Return one wealth value.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
| --- | --- | --- |
| Time Complexity | Θ(mn) | Add every balance in the m-by-n matrix once and compare each of the m row totals. |
| Auxiliary Space | O(1) | Keep only the current sum and the maximum. |
| Output Space | O(1) | Return one wealth value. |

## 11. Quick Revision Notes

- Pattern: streaming maximum of row totals.
- The row accumulator starts fresh for each customer.
- Only the wealth value is returned.
- Θ(mn) time, O(1) auxiliary space.
- Sum each row and keep the largest.

## 12. References

- [LeetCode 1672 — Richest Customer Wealth](https://leetcode.com/problems/richest-customer-wealth/description/)
