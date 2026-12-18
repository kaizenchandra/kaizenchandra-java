# LeetCode 486 — Predict the Winner

## 1. Problem Statement

Two players alternately take a number from either end of a nonempty integer array and add it to their score, starting with player one. The game ends after all entries have been taken. Both players choose optimally. Return true if player one can finish with a score at least as large as player two's. The array remains unchanged.

### Problem Information

| Attribute | Details |
| --- | --- |
| LeetCode Number | 486 |
| Difficulty | Medium |
| Primary Pattern | Interval Dynamic Programming |
| Supporting Patterns | Minimax, rolling array |
| Data Structures | Primitive integer array |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/predict-the-winner/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| [1,5,2] | false | Whichever end player one takes, player two takes 5 and wins. |
| [1,5,233,7] | true | Player one can force a win with a choice that secures 233. |

### Constraints

- 1 ≤ nums.length ≤ 20 and 0 ≤ nums[i] ≤ 10,000,000.
- Scores and their difference have magnitude at most 200,000,000. The small length permits enumerating all intervals.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

After either endpoint is taken, the other player becomes the current player of a smaller interval. An advantage measured relative to the current player changes sign when the turn changes. This lets one state express both players' optimal decisions.

### 2.2 Pattern Recognition

Choices shrink an interval from either end. Different move sequences can produce the same interval, and each position has opposing objectives, suggesting minimax with interval memoization or bottom-up DP.

### 2.3 Optimal Strategy

For each left endpoint in descending order, initialize the singleton with its value. Visit right endpoints in increasing order and maximize nums[left] minus the prior row's state at right and nums[right] minus the updated state at right−1. Test whether the full interval's difference is nonnegative.

### 2.4 Why This Approach?

A single recurrence merges all move sequences with the same remaining interval. Saving one frontier row is enough because removing either end lands on one of two accessible states.

## 3. Interview Explanation

I would measure the best score difference from the perspective of the player whose turn it is. If there is one value left, that player gets the entire value. With a longer interval, taking the left end gives its value and then hands the remaining interval to the opponent. The opponent's advantage is measured in the opposite direction, so I subtract it. The right choice works the same way, and I keep whichever difference is larger. I evaluate intervals with the left endpoint moving backward and the right endpoint moving forward, which places both dependencies in one rolling array. At the end I check for a nonnegative difference because a tie counts for player one. The method takes quadratic time and linear auxiliary space.

## 4. Step-by-Step Algorithm

1. Allocate a score-difference array with one entry per right endpoint.
2. Process left endpoints from the end to the beginning.
3. Set the singleton state dp[left] to nums[left].
4. For each larger right endpoint in ascending order, compare the two endpoint choices using the two smaller states and store the larger value.
5. Return whether dp[n−1] is at least zero.

## 5. Optimal Java Solution

```java
class Solution {
    public boolean predictTheWinner(int[] nums) {
        int[] dp = new int[nums.length];
        for (int left = nums.length - 1; left >= 0; left--) {
            dp[left] = nums[left];
            for (int right = left + 1; right < nums.length; right++) {
                int takeLeft = nums[left] - dp[right];
                int takeRight = nums[right] - dp[right - 1];
                dp[right] = Math.max(takeLeft, takeRight);
            }
        }
        return dp[nums.length - 1] >= 0;
    }
}
```

### Code Explanation

Before overwriting dp[right], it represents the interval starting at left+1. The already-updated dp[right−1] represents the interval ending one place earlier with the same left. Subtraction converts each smaller state back to the current player's perspective.

## 6. Detailed Dry Run

### 6.1 Input

nums = [1,5,2].

### 6.2 Initial State

dp = [0,0,0]. The first left endpoint is 2.

### 6.3 Execution Trace

| Interval | Take left | Take right | Stored difference |
| --- | --- | --- | --- |
| [2,2] | 2 | Same endpoint | 2 |
| [1,1] | 5 | Same endpoint | 5 |
| [1,2] | 5−2 = 3 | 2−5 = −3 | 3 |
| [0,0] | 1 | Same endpoint | 1 |
| [0,1] | 1−5 = −4 | 5−1 = 4 | 4 |
| [0,2] | 1−3 = −2 | 2−4 = −2 | −2 |

### 6.4 Final State and Output

dp ends as [1,4,−2]. The optimal difference for player one is −2, so return false.

## 7. Correctness Reasoning

Use induction on interval length. On a singleton, the current player takes its value and the opponent gets zero. Any legal first move in a larger interval takes exactly one endpoint. From the resulting interval the opponent can achieve its previously computed optimal advantage, reducing the current player's advantage by that amount. The current player can select the larger of the two resulting advantages, and the opponent can enforce the smaller-state result after either choice. Thus the recurrence is exact. The evaluation order makes its two dependencies available. The final state describes the first move in the full game, and the nonnegative comparison implements the tie rule.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Singleton | [0] | true | Scores tie on zero. |
| Uneven ends | [1,5,2] | false | Greedily grabbing an end cannot avoid the loss. |
| Tie | [9,9] | true | Equality qualifies. |
| Large values | Twenty entries equal to 10,000,000 | true | Arithmetic stays in range and play is symmetric. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Look for alternating optimal players, two legal endpoint choices, and a winner determined by final totals.

### 9.2 Problem-Solving Mental Model

Ask whether the states can be expressed relative to the next mover. A score difference turns alternating maximization and minimization into one recurrence.

### 9.3 Key Insight to Remember

Taking an endpoint earns that value and gives the other player the remaining interval's advantage.

### 9.4 Common Mistakes and Pitfalls

Subtract the future difference, preserve the prior row until its entry has been read, and accept a difference of zero.

### 9.5 Interviewer Expectations

Define whose advantage each state measures, justify the sign change, and explain the overwrite order.

### 9.6 Pattern Transfer

For other end-taking games, adjust the legal moves and immediate gain, then subtract the opponent's best resulting advantage. More than one taken item may require additional retained dependencies.

### 9.7 Memory Hook

Take the points and subtract the reply.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**Θ(n²).** Evaluate one optimal score difference for every interval of the n entries.

### 10.2 Space Complexity

**O(n) auxiliary.** One rolling array holds the required intervals. **O(1) output.** The return value reports whether the first player can avoid a loss.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
| --- | --- | --- |
| Time Complexity | Θ(n²) | Evaluate one optimal score difference for every interval of the n entries. |
| Auxiliary Space | O(n) | One rolling array holds the required intervals. |
| Output Space | O(1) | The return value reports whether the first player can avoid a loss. |

## 11. Quick Revision Notes

- Pattern: minimax over intervals via score difference.
- Singleton advantage is its value. A tie returns true.
- Use old dp[right] and fresh dp[right−1] before replacing dp[right].
- Θ(n²) time, O(n) auxiliary space.
- Take the points and subtract the reply.

## 12. References

- [LeetCode 486 — Predict the Winner](https://leetcode.com/problems/predict-the-winner/description/)
