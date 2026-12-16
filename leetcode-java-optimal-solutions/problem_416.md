# LeetCode 416 — Partition Equal Subset Sum

## 1. Problem Statement

Return whether the input array can be partitioned into two subsets with equal sums, assigning each input occurrence to exactly one subset. Equal values at different indices are separate choices. Leave the input unchanged.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 416 |
| Difficulty | Medium |
| Primary Pattern | Dynamic Programming |
| Supporting Patterns | 0/1 subset sum; bit-parallel transitions |
| Data Structures | Packed long-array bitset |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/partition-equal-subset-sum/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `[1,5,11,5]` | true | One subset has 11, and the other has 1+5+5. |
| `[1,2,3,5]` | false | The total is odd. |

### Constraints

- There are 1 through 200 values, each in [1,100]. Total sum is at most 20,000.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

An equal partition exists exactly when the total is even and some subset reaches half that total. A bitset can represent all reachable sums simultaneously.

### 2.2 Pattern Recognition

The target is bounded and each occurrence may be used once. This suggests 0/1 subset-sum DP, with a bit shift performing all take transitions in parallel.

### 2.3 Optimal Strategy

Start with bit zero set. For each value x, OR the bitset with its previous contents shifted left by x. Implement the shift in place from high word to low word so each source still describes the previous prefix.

### 2.4 Why This Approach?

The packed states replace per-sum tests with word-level operations. Bits above T can be ignored because later positive shifts can never move them back into range.

## 3. Interview Explanation

I’ll first sum the numbers. An odd total makes an equal partition impossible, and otherwise I need a subset that reaches half the total. I’ll represent reachable sums as bits, starting with only zero reachable. When I see a value, every old reachable sum stays reachable if I skip it, and shifting the old bitset left by that value represents taking it. I OR those together. I’ll implement the shift from high words to low words so the sources still represent the previous state, which prevents using the same occurrence twice. For shifts that cross a word boundary I combine parts of two words. I can return as soon as the target bit is set, since the remaining items can all go into the complement.

## 4. Step-by-Step Algorithm

1. Sum values, reject odd totals, and set target to half. Set bit zero as the base reachable sum.
2. For each value, split the shift into a whole-word offset and a residual bit offset. A value above half makes partitioning impossible.
3. Visit destination words from high to low, combining the shifted source word with its neighboring spill when needed. OR it into the destination.
4. After each transition, check the target bit. Return false if no occurrence makes it reachable.

## 5. Optimal Java Solution

```java
class Solution {
    public boolean canPartition(int[] nums) {
        int total = 0;
        for (int value : nums) {
            total += value;
        }
        if ((total & 1) != 0) {
            return false;
        }

        int target = total / 2;
        int last = target >>> 6;
        long targetBit = 1L << (target & 63);
        long[] reachable = new long[last + 1];
        reachable[0] = 1L;
        for (int value : nums) {
            if (value > target) {
                return false;
            }
            int whole = value >>> 6;
            int shift = value & 63;
            for (int dest = last; dest >= whole; dest--) {
                int source = dest - whole;
                long moved = reachable[source] << shift;
                if (shift != 0 && source > 0) {
                    moved |= reachable[source - 1] >>> (64 - shift);
                }
                reachable[dest] |= moved;
            }
            if ((reachable[last] & targetBit) != 0) {
                return true;
            }
        }
        return false;
    }
}
```

### Code Explanation

Unsigned right shift brings upper bits down from the previous source word. A zero residual shift is special because Java masks long shift distances modulo 64.

## 6. Detailed Dry Run

### 6.1 Input

`nums=[2,3,7,8]`.

### 6.2 Initial State

Total 20, target 10. Only bit zero is set.

```mermaid
flowchart LR
    A["Old reachable sums"] --> B["Keep old positions"]
    A --> C["Shift left by x"]
    B --> D["OR into next reachable set"]
    C --> D
```

### 6.3 Execution Trace

| Value | Reachable sums at most 10 | Target set? |
| --- | --- | --- |
| 2 | {0,2} | No |
| 3 | {0,2,3,5} | No |
| 7 | {0,2,3,5,7,9,10} | Yes |

### 6.4 Final State and Output

Return true. [3,7] and [2,8] both sum to 10.

## 7. Correctness Reasoning

After a prefix, its reachable sums are exactly those produced by subsets of that prefix. The base state corresponds to the empty subset. Adding a value x splits new possibilities into the old sums for skipping x and each old sum plus x for taking it. The OR and left shift perform exactly that update. Descending destinations read only their own old word or lower words, so no bit produced by the current occurrence becomes its own source. The target bit therefore certifies a subset of half the total; its complement has the same sum.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Odd total | `[1,2,3,5]` | false | Immediate rejection. |
| Even impossible | `[2,2,2,2,2]` | false | Target 5 cannot be formed. |
| Cross-word shift | `[63,65,64,64]` | true | Bits spill across a 64-bit boundary. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

A bounded exact sum, two complementary subsets, and each item usable once.

### 9.2 Problem-Solving Mental Model

Translate selecting the current item into an offset of all previously reachable states.

### 9.3 Key Insight to Remember

Descending updates enforce single use, even when states are packed into words.

### 9.4 Common Mistakes and Pitfalls

Iterating upward silently allows reuse. Shifting by 64 in Java is equivalent to shifting by zero, so skip the spill calculation when the residual shift is zero.

### 9.5 Interviewer Expectations

Explain the half-sum equivalence, the carry between words, and the 0/1 transition order.

### 9.6 Pattern Transfer

LeetCode 322 — Coin Change uses a related sum index but allows unlimited reuse, which changes the required update dependency.

### 9.7 Memory Hook

Reachable sums stay put or move up once by the new value.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**O(n·ceil((T+1)/64)) worst case.** Check n values, updating all words of the bitset for half-sum T with constant work per word.

### 10.2 Space Complexity

**O(ceil((T+1)/64)) auxiliary.** One bit per useful sum, packed 64 per Java long. **O(1) output.** Return a boolean.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | O(n·ceil((T+1)/64)) worst case | Check n values, updating all words of the bitset for half-sum T with constant work per word. |
| Auxiliary Space | O(ceil((T+1)/64)) | One bit per useful sum, packed 64 per Java long. |
| Output Space | O(1) | Return a boolean. |

## 11. Quick Revision Notes

- Pattern — word-packed 0/1 subset-sum DP.
- Invariant — live bits represent sums reachable from the processed prefix.
- Boundary — odd totals cannot split equally.
- Pitfall — process high words first and handle zero bit shifts.
- Time O(n·ceil((T+1)/64)) worst case. Auxiliary space O(ceil((T+1)/64)).
- Reachable sums stay put or move up once by the new value.

## 12. References

- [LeetCode 416 — Partition Equal Subset Sum](https://leetcode.com/problems/partition-equal-subset-sum/description/)
