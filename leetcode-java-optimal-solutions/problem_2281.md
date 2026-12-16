# LeetCode 2281 — Sum of Total Strength of Wizards

## 1. Problem Statement

For each nonempty contiguous subarray of strength, multiply its smallest element by the sum of its elements. Return the sum of these products modulo 1,000,000,007. The array is unchanged.

### Problem Information

| Attribute | Details |
| --- | --- |
| LeetCode Number | 2281 |
| Difficulty | Hard |
| Primary Pattern | Monotonic Stack |
| Supporting Patterns | Minimum ownership, prefix sums of prefix sums |
| Data Structures | Primitive index stack and modular prefix array |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/sum-of-total-strength-of-wizards/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| [1,3,1,2] | 44 | The singleton products contribute 15, length-two groups 11, length-three groups 11, and length-four group 7. |
| [5,4,6] | 213 | The minimum in every multi-element window is 4. |

### Constraints

- 1 ≤ strength.length ≤ 100,000 and 1 ≤ strength[i] ≤ 1,000,000,000.
- Products accumulated across many windows require modular arithmetic. Reduce the weighted range difference before the final multiplication.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

Assign every subarray to its rightmost minimum. For an owner i, the possible starts and ends form independent ranges. The subarray sum is a difference of two prefix sums, so its sum over all these endpoint pairs can be reduced to two weighted range sums.

### 2.2 Pattern Recognition

The expressions include both a minimum and a sum of each subarray. A monotone stack can partition by the minimum, while a second prefix layer adds up all the corresponding ordinary prefix sums.

### 2.3 Optimal Strategy

Let P[j] sum the first j strengths and Q[j] sum P[0] through P[j−1], modulo the modulus. For i with nearest strictly smaller index L on its left and nearest smaller-or-equal index R on its right, starts are L+1 through i and end-plus-one indices are i+1 through R. The total subarray sum owned by i is (i−L)·(Q[R+1]−Q[i+1])−(R−i)·(Q[i+1]−Q[L+1]). Multiply by strength[i]. A stack finds both boundaries when popping.

### 2.4 Why This Approach?

Each subarray has one owner even if minimum values tie. The two coefficient counts replace separate summation over every start and end.

## 3. Interview Explanation

I would assign each subarray to its rightmost minimum so that ties have a unique owner. For each index I need the nearest strictly smaller value to the left and the nearest smaller or equal value to the right. A monotonic stack gives those boundaries. Between them, a subarray owned by the index can use any allowed start and any allowed end independently. Its sum is a right prefix minus a left prefix. If I add that over all pairs, each right prefix is used once per start and each left prefix once per end. A prefix sum over the prefix sums gives both totals directly. I multiply the difference by the owner's strength and add it modulo the required constant. Each index is pushed and popped once.

## 4. Step-by-Step Algorithm

1. Accumulate the running ordinary prefix and store its cumulative prefix in Q, maintaining both modulo MOD.
2. Scan indices through the sentinel index n. While the top value is at least the current value, or at the sentinel, pop its index i.
3. After popping, take the remaining top as L, or −1 when absent. Use the current index as R.
4. Calculate the sums over the right and left prefix ranges using Q. Apply the endpoint multiplicities and reduce modulo MOD.
5. Add the weighted strength contribution to the answer and push each real current index. Normalize the final result to a nonnegative remainder.

## 5. Optimal Java Solution

```java
class Solution {
    private static final long MOD = 1_000_000_007L;

    public int totalStrength(int[] strength) {
        int n = strength.length;
        long[] prefixOfPrefix = new long[n + 2];
        long prefix = 0;
        for (int i = 0; i < n; i++) {
            prefix = (prefix + strength[i]) % MOD;
            prefixOfPrefix[i + 2] = (prefixOfPrefix[i + 1] + prefix) % MOD;
        }

        int[] stack = new int[n];
        int size = 0;
        long answer = 0;
        for (int right = 0; right <= n; right++) {
            while (size > 0 && (right == n || strength[stack[size - 1]] >= strength[right])) {
                int owner = stack[--size];
                int left = size == 0 ? -1 : stack[size - 1];
                long rightSum = prefixOfPrefix[right + 1] - prefixOfPrefix[owner + 1];
                long leftSum = prefixOfPrefix[owner + 1] - prefixOfPrefix[left + 1];
                long sum = (rightSum * (owner - left) - leftSum * (right - owner)) % MOD;
                answer = (answer + sum * strength[owner]) % MOD;
            }
            if (right < n) {
                stack[size++] = right;
            }
        }
        return (int) ((answer + MOD) % MOD);
    }
}
```

### Code Explanation

The stack is strictly increasing in strength because equal values are popped. A pop fixes the first right smaller-or-equal index and exposes the strictly smaller left index. Prefix differences may be negative as modular residues, so the final answer is normalized after accumulation.

## 6. Detailed Dry Run

### 6.1 Input

strength = [1,3,1,2].

### 6.2 Initial State

P = [0,1,4,5,7] and Q = [0,0,1,5,10,17]. The stack and answer start empty and zero, respectively.

### 6.3 Execution Trace

| Right boundary R | Popped owner i | Left boundary L | Right and left prefix sums | Owned sum before weighting | Contribution | Running answer |
| --- | --- | --- | --- | --- | --- | --- |
| 2 | 1 | 0 | 4,1 | 3 | 9 | 9 |
| 2 | 0 | −1 | 5,0 | 5 | 5 | 14 |
| 4 (sentinel) | 3 | 2 | 7,5 | 2 | 4 | 18 |
| 4 (sentinel) | 2 | −1 | 12,5 | 3×12−2×5 = 26 | 26 | 44 |

### 6.4 Final State and Output

Return 44. The tie at strength one assigns subarrays reaching both copies to index 2.

## 7. Correctness Reasoning

For any owner i, every legal left endpoint must be after the nearest strictly smaller strength on the left. Every legal right endpoint must be before the nearest smaller or equal value on the right, since a tied value to the right would own the subarray. Conversely, any pair inside these ranges has i as its rightmost minimum. Hence the ranges partition all subarrays. A strictly increasing stack resolves exactly those bounds on pop. Summing P[end+1]−P[start] over the allowed Cartesian product uses each right prefix i−L times and each left prefix R−i times, giving precisely the stated formula. Summing the owner contributions and reducing modulo MOD preserves the desired residue.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Singleton | [5] | 25 | Both endpoint choices have size one. |
| Equal minima | [2,2] | 16 | Two singleton products of 4 and one pair product of 8. |
| Late stack flush | [5,4,6] | 213 | Sentinel finalizes an increasing suffix. |
| Modulo arithmetic | [1000000000] | 49 | 1,000,000,000 is congruent to −7. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Look for sums over all subarrays that combine a selected extremum with a value that is additive over endpoints.

### 9.2 Problem-Solving Mental Model

Allocate each subarray to a unique representative. Once endpoints form independent intervals, exchange the order of summation to count each prefix value by its multiplicity.

### 9.3 Key Insight to Remember

Rightmost-minimum ownership turns the total into two weighted sums of prefix sums.

### 9.4 Common Mistakes and Pitfalls

Use asymmetric tie rules, get prefix endpoint indices right, and reduce before multiplying by strength.

### 9.5 Interviewer Expectations

Explain why every subarray has exactly one owner and derive the two multiplicity terms.

### 9.6 Pattern Transfer

Monotone-stack ownership also solves weighted minimum and maximum aggregation when the remaining subarray statistic can be factored over endpoints.

### 9.7 Memory Hook

Choose the rightmost minimum, then sum paired prefixes.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**Θ(n).** Build two prefix layers in one pass, then push and pop each of the n indices once. Each popped index takes constant-time range arithmetic.

### 10.2 Space Complexity

**O(n) auxiliary.** Store n stack indices and n+2 prefix-of-prefix entries. **O(1) output.** Return the sum modulo 1,000,000,007.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
| --- | --- | --- |
| Time Complexity | Θ(n) | Build two prefix layers in one pass, then push and pop each of the n indices once. Each popped index takes constant-time range arithmetic. |
| Auxiliary Space | O(n) | Store n stack indices and n+2 prefix-of-prefix entries. |
| Output Space | O(1) | Return the sum modulo 1,000,000,007. |

## 11. Quick Revision Notes

- Pattern: monotone minimum stack plus second-level prefix sums.
- Left is strictly smaller and right is smaller or equal.
- Reduce the contribution before multiplying by the owner value.
- Θ(n) time, O(n) auxiliary space.
- Choose the rightmost minimum, then sum paired prefixes.

## 12. References

- [LeetCode 2281 — Sum of Total Strength of Wizards](https://leetcode.com/problems/sum-of-total-strength-of-wizards/description/)
