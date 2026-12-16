# LeetCode 134 — Gas Station

## 1. Problem Statement

At station i collect gas[i] units of fuel, then pay cost[i] to reach the next station clockwise, wrapping to station zero at the end. Starting with an empty unlimited tank, return the index from which one full circuit is possible, or −1 if none exists. If a feasible start exists it is unique. Both arrays stay unchanged.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 134 |
| Difficulty | Medium |
| Primary Pattern | Greedy Algorithms |
| Supporting Patterns | Prefix minimum; circular feasibility |
| Data Structures | Two input arrays and scalar balances |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/gas-station/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `gas=[1,2,3,4,5], cost=[3,4,5,1,2]` | 3 | Starting at the fourth station provides the fuel needed to reach and pass the earlier stations. |
| `gas=[2,3,4], cost=[3,4,3]` | −1 | Total fuel cannot cover one circuit. |

### Constraints

- `n == gas.length == cost.length`, `1 <= n <= 100,000`, and each fuel or cost is in `[0,10^4]`.
- Totals and running net changes fit int.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

If a chosen start experiences a first negative balance at station i, every start between it and i also fails before leaving i. The total fuel surplus determines whether any start can complete the wrap.

### 2.2 Pattern Recognition

The circular inputs can be reduced to one sequence of net differences. A single prefix-minimum scan identifies where the tank first reaches its lowest level.

### 2.3 Optimal Strategy

Accumulate total net fuel and a running balance from the active candidate. Whenever the balance goes below zero, discard that candidate segment and restart after it. Return the candidate only when the total is nonnegative.

### 2.4 Why This Approach?

Each reset eliminates an entire infeasible range, and the final candidate is a minimum prefix boundary. No circular resimulation is necessary.

## 3. Interview Explanation

I’ll convert each station to a net gain, gas minus the travel cost to the next station. If the total is negative, no start can finish the circuit. While scanning, I’ll also keep a candidate start and its current tank balance. If that balance goes negative at a station, none of the positions between my candidate and that station can be the answer. Until that failure, the earlier candidate had accumulated a nonnegative balance, so starting any later in the segment can only leave as much fuel or less for the failing leg. I move the candidate to the next station and reset the tank. At the end, a nonnegative total guarantees the candidate can also complete the wrap. The work is linear with constant extra space.

## 4. Step-by-Step Algorithm

1. Initialize net total, candidate tank, and start index to zero.
2. For each station, add gas minus cost to both the net total and candidate tank.
3. If the candidate tank is negative, set start to the next index and reset the candidate tank to zero.
4. Return −1 if net total is negative. Otherwise return the saved start.

## 5. Optimal Java Solution

```java
class Solution {
    public int canCompleteCircuit(int[] gas, int[] cost) {
        int total = 0;
        int tank = 0;
        int start = 0;
        for (int i = 0; i < gas.length; i++) {
            int difference = gas[i] - cost[i];
            total += difference;
            tank += difference;
            if (tank < 0) {
                start = i + 1;
                tank = 0;
            }
        }
        return total < 0 ? -1 : start;
    }
}
```

### Code Explanation

The reset makes start the latest strictly lower prefix boundary encountered. If total is nonnegative, that boundary cannot be n because the total at n is not strictly below the initial zero.

## 6. Detailed Dry Run

### 6.1 Input

`gas=[1,2,3,4,5], cost=[3,4,5,1,2]`.

### 6.2 Initial State

Start 0, tank 0, total 0.

### 6.3 Execution Trace

| Index | Difference | Tank before any reset | Candidate after | Total |
| --- | --- | --- | --- | --- |
| 0 | −2 | −2 | 1 | −2 |
| 1 | −2 | −2 | 2 | −4 |
| 2 | −2 | −2 | 3 | −6 |
| 3 | 3 | 3 | 3 | −3 |
| 4 | 3 | 6 | 3 | 0 |

### 6.4 Final State and Output

Return 3. Its two initial gains cover the three deficits after wrapping.

## 7. Correctness Reasoning

Let P[i] be the net sum before index i. The candidate tank is P[i+1]−P[start], so resetting on a negative value updates start exactly when the scan finds a strictly lower prefix. At completion, P[start] is a minimum prefix sum. Traveling from start to the end leaves nonnegative fuel after each leg because all later prefixes are at least that minimum. On the wrapped segment, the balance after any earlier prefix j is `P[n]-P[start]+P[j]`, which is at least P[n]. Thus when P[n]≥0 the circuit is valid. When P[n]<0 no start can finish because every full circuit consumes the same aggregate net fuel.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| One valid station | `[0],[0]` | 0 | No deficit. |
| Negative total | `[2,3,4],[3,4,3]` | −1 | Global supply is insufficient. |
| Wrap needed | `[1,2,3,4,5],[3,4,5,1,2]` | 3 | Earlier deficits are handled after wrap. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

An unlimited tank makes running balance depend only on prefix sums, even on a circle.

### 9.2 Problem-Solving Mental Model

Check aggregate feasibility, then find a starting prefix whose value is minimum.

### 9.3 Key Insight to Remember

Starting just after a new prefix minimum makes subsequent balances nonnegative.

### 9.4 Common Mistakes and Pitfalls

Restarting at the failing station retains a known infeasible start. Returning the last tentative candidate without checking total may claim a nonexistent circuit.

### 9.5 Interviewer Expectations

Prove both segment elimination and sufficient fuel after the wrap.

### 9.6 Pattern Transfer

Prefix-minimum techniques also solve circular balance problems where each element supplies or consumes a resource.

### 9.7 Memory Hook

Discard failed segments, then trust the minimum prefix if total fuel suffices.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**Θ(n) worst case.** Compute one net difference per station in a single pass.

### 10.2 Space Complexity

**O(1) auxiliary.** Track total net fuel, the candidate portion's balance, and its starting index. **O(1) output.** Return one start index or −1.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | Θ(n) worst case | Compute one net difference per station in a single pass. |
| Auxiliary Space | O(1) | Track total net fuel, the candidate portion's balance, and its starting index. |
| Output Space | O(1) | Return one start index or −1. |

## 11. Quick Revision Notes

- Pattern and state — greedy resets and global net sum.
- Invariant — the candidate marks the smallest prefix seen.
- Boundary — zero total can still be feasible.
- Pitfall — check total fuel before returning the candidate.
- Time Θ(n) worst case. Auxiliary space O(1).
- Discard failed segments, then trust the minimum prefix if total fuel suffices.

## 12. References

- [LeetCode 134 — Gas Station](https://leetcode.com/problems/gas-station/description/)
