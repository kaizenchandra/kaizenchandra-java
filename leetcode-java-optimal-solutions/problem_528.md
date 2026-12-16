# LeetCode 528 — Random Pick with Weight

## 1. Problem Statement

Construct a `Solution` from a positive-weight array `w`. Each call to `pickIndex()` must randomly return a zero-based index i with probability `w[i] / sum(w)`. Repeated calls use the same distribution. The solution reads the input weights without modifying them and precomputes its own tables.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 528 |
| Difficulty | Medium |
| Primary Pattern | Randomized Algorithms |
| Supporting Patterns | Alias method; exact integer sampling |
| Data Structures | Primitive cutoff and alias arrays |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/random-pick-with-weight/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `w = [1]` | Always 0 | There is only one outcome. |
| `w = [1,3]` | 0 with probability 1/4; 1 with probability 3/4 | Any valid sequence of random draws can occur. |

### Constraints

- `1 <= w.length <= 10,000`, and each weight is between 1 and 100,000.
- There are at most 10,000 picks. The weight sum and n times an individual weight fit int; n times the sum needs long.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

Take the desired probability mass in integer units. Make n columns of equal capacity S, the weight sum, and give each outcome n times its weight in units. A column can hold its own units up to a cutoff and one other outcome for the rest.

### 2.2 Pattern Recognition

The weights are fixed and samples may be repeated. The alias method trades linear preprocessing for a constant-time table lookup per draw.

### 2.3 Optimal Strategy

Classify scaled masses as lighter or heavier than a column, grouping exact fills with the latter. Use a heavy column's excess to fill a light column, then reclassify the donor. Sample a uniform ticket across all equal-size columns.

### 2.4 Why This Approach?

The construction preserves exact integer masses and needs no floating-point boundaries. It reads the n weights in linear time and uses one bounded draw per pick.

## 3. Interview Explanation

I can build a lookup table once since the weights never change. I'll make one equal-capacity sampling column per index. The capacity is the total weight, and I multiply each outcome's weight by the number of columns so the units add up to the full table. A light column keeps all its own units and borrows just enough from a heavy outcome to fill the gap. I record where that borrowed portion comes from. The heavy outcome's remaining mass may become light, so I reclassify it and continue. To pick, I draw a uniform ticket, split it into a column and a position within that column, and use the cutoff to choose the column's index or its alias. Preprocessing is linear and sampling takes constant expected time.

## 4. Step-by-Step Algorithm

1. Sum the weights and allocate the retained cutoff and alias arrays.
2. Initialize each cutoff to `n * w[i]`. Push the index onto the light or heavy worklist according to whether the mass is below S.
3. While both worklists are nonempty, pop a light and a donor. Set the light alias to that donor and deduct the light column's unfilled portion from the donor mass.
4. Reclassify the donor. Any remaining columns have mass exactly S and can use their own index for every ticket.
5. On each pick, draw a long ticket uniformly in `[0,n*S)`; find its column by division and offset by remainder, and return the column if the offset is below its cutoff, alias otherwise.

## 5. Optimal Java Solution

```java
import java.util.concurrent.ThreadLocalRandom;

class Solution {
    private final int total;
    private final long bound;
    private final int[] cutoff;
    private final int[] alias;

    public Solution(int[] w) {
        int n = w.length;
        int sum = 0;
        for (int weight : w) {
            sum += weight;
        }
        total = sum;
        bound = (long) n * total;
        cutoff = new int[n];
        alias = new int[n];
        int[] light = new int[n];
        int[] heavy = new int[n];
        int lightSize = 0;
        int heavySize = 0;

        for (int i = 0; i < n; i++) {
            cutoff[i] = n * w[i];
            if (cutoff[i] < total) {
                light[lightSize++] = i;
            } else {
                heavy[heavySize++] = i;
            }
        }
        while (lightSize > 0 && heavySize > 0) {
            int column = light[--lightSize];
            int donor = heavy[--heavySize];
            alias[column] = donor;
            cutoff[donor] -= total - cutoff[column];
            if (cutoff[donor] < total) {
                light[lightSize++] = donor;
            } else {
                heavy[heavySize++] = donor;
            }
        }
    }

    public int pickIndex() {
        long ticket = ThreadLocalRandom.current().nextLong(bound);
        int column = (int) (ticket / total);
        int offset = (int) (ticket % total);
        return offset < cutoff[column] ? column : alias[column];
    }
}
```

### Code Explanation

`cutoff` first stores the unfinished masses, then the finalized direct-ticket counts. `bound` widens before multiplying. The retained arrays are only read after the constructor returns.

## 6. Detailed Dry Run

### 6.1 Input

`w = [1,3,2]`, so n = 3 and S = 6.

### 6.2 Initial State

Masses `[3,9,6]`, light stack `[0]`, heavy stack `[1,2]` with 2 on top.

### 6.3 Execution Trace

| Stage | Column | Action | State |
| --- | --- | --- | --- |
| Pair 1 | Light 0, donor 2 | Give 0 three tickets from 2. | Alias 0→2, donor 2 falls to 3. |
| Pair 2 | Light 2, donor 1 | Give 2 three tickets from 1. | Alias 2→1, donor 1 falls to 6. |
| Finish | Column 1 | All six tickets are direct. | Cutoffs `[3,6,3]`. |
| Sample | Ticket 4 | Column 0, offset 4. | Return alias 2. |
| Sample | Ticket 10 | Column 1, offset 4. | Return 1. |
| Sample | Ticket 13 | Column 2, offset 1. | Return 2. |

### 6.4 Final State and Output

Tickets 0–2 return 0. Tickets 6–11 and 15–17 return 1. Tickets 3–5 and 12–14 return 2. The counts 3, 9, and 6 give probabilities 1/6, 1/2, and 1/3.

## 7. Correctness Reasoning

Initially unassigned mass for outcome i equals `n*w[i]`. Finalizing a light column assigns its remaining own mass and consumes exactly the missing capacity from the donor. That preserves the relationship between assigned tickets and unassigned mass for every outcome. Each pairing removes one open column, and remaining mass always equals the number of open columns times S. When no pairing remains, all remaining masses equal S by this total and the classifications. Every ticket is therefore assigned once and index i owns exactly `n*w[i]` tickets. A uniform bounded draw gives its required probability.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| One outcome | `[100000]` | Always 0 | The unfinished column is exactly full. |
| Equal weights | `[2,2,2]` | Each index has probability 1/3 | No borrowing is needed. |
| Unequal weights | `[1,3,2]` | Exact ticket counts `[3,9,6]` | A donor becomes light. |
| Largest bound | 10,000 weights of 100,000 | Uniform across 10,000 indices | The ticket bound exceeds int. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

A weighted categorical distribution is immutable and may be sampled many times.

### 9.2 Problem-Solving Mental Model

Represent probabilities as counts of equally likely tickets. Keep each outcome's unassigned mass consistent while filling columns.

### 9.3 Key Insight to Remember

All columns have the same capacity, and each needs at most one borrowing source.

### 9.4 Common Mistakes and Pitfalls

Multiplying the draw bound as int overflows. Using an inclusive cutoff assigns a ticket to the wrong outcome. A random result sequence is never a fixed expected output.

### 9.5 Interviewer Expectations

Explain exact probabilities, construction cost, and how bounded randomness affects the per-call time claim.

### 9.6 Pattern Transfer

An alias table can sample any fixed discrete distribution whose outcome masses are known ahead of time.

### 9.7 Memory Hook

Fill equal columns, then draw one ticket.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**Constructor O(n); pickIndex expected O(1).** The constructor classifies n columns and finalizes one per pairing. A pick uses a constant number of arithmetic steps and one bounded random draw. Java's bounded draw may resample, so no finite worst-case number of attempts is assumed.

### 10.2 Space Complexity

**O(n) auxiliary.** Two retained tables of length n and two temporary worklists of length n. Calls use constant auxiliary space. **O(1) per pick output.** Each call returns one index.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | Constructor O(n); pickIndex expected O(1) | The constructor classifies n columns and finalizes one per pairing. A pick uses a constant number of arithmetic steps and one bounded random draw. Java's bounded draw may resample, so no finite worst-case number of attempts is assumed. |
| Auxiliary Space | O(n) | Two retained tables of length n and two temporary worklists of length n. Calls use constant auxiliary space. |
| Output Space | O(1) per pick | Each call returns one index. |

## 11. Quick Revision Notes

- Pattern and state — an alias table with integer cutoffs.
- Invariant — assigned and remaining mass sum to n times the individual weight.
- Boundary — the draw bound is exclusive and may exceed int.
- Pitfall — compare the column offset strictly below its cutoff.
- Time Constructor O(n); pickIndex expected O(1). Auxiliary space O(n).
- Fill equal columns, then draw one ticket.

## 12. References

- [LeetCode 528 — Random Pick with Weight](https://leetcode.com/problems/random-pick-with-weight/description/)
- [Alias-method construction and analysis](https://www.keithschwarz.com/darts-dice-coins/)
- [Oracle Java 21 ThreadLocalRandom](https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/util/concurrent/ThreadLocalRandom.html)
