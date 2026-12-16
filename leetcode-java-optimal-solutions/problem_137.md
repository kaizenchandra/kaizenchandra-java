# LeetCode 137 — Single Number II

## 1. Problem Statement

Exactly one integer appears once in the array and every other integer appears three times. Return the singleton using linear time and constant auxiliary space.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 137 |
| Difficulty | Medium |
| Primary Pattern | Bit Manipulation |
| Supporting Patterns | Modulo-three finite state machine |
| Data Structures | Two integer bit masks |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/single-number-ii/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `[2,2,3,2]` | `3` | The three copies of 2 cancel. |
| `[0,1,0,1,0,1,99]` | `99` | Only 99 has frequency one. |

### Constraints

- `1 ≤ nums.length ≤ 30,000`; signed 32-bit integers are allowed, and frequency conditions are guaranteed.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

For each bit position, values repeated three times contribute a multiple of three. The singleton's set bits are the positions whose totals have remainder one.

### 2.2 Pattern Recognition

Use per-bit modular counters when the cancellation multiplicity is odd. Two masks can store the three possible residue states in parallel.

### 2.3 Optimal Strategy

Use ones to mark residues one and twos to mark residues two. On each value toggle its set bits into ones unless already in twos. Then toggle them into twos unless now in ones. This cycles a set position 00→01→10→00.

### 2.4 Why This Approach?

Bitwise operations process all signed-int bits simultaneously, avoiding frequency dictionaries and individual counters.

## 3. Interview Explanation

I would count how often each bit is set, modulo three. Every value appearing three times contributes zero modulo three to each of its set bits. That leaves exactly the singleton's pattern. Instead of keeping thirty-two separate counters, I use two masks. A bit in ones means the current residue is one, a bit in twos means it is two, and a bit in neither means zero. For each input I update the two masks so every set input bit cycles through zero, one, two, then back to zero. An unset bit leaves its state unchanged. At the end all residues are zero or one, so ones is the answer. That includes the sign bit, and the scan uses linear time and constant space.

## 4. Step-by-Step Algorithm

1. Initialize both masks to zero.
2. For each value, XOR its bits into ones but mask away bits previously in twos.
3. Then XOR those bits into twos but mask away bits in the updated ones.
4. Return ones.

## 5. Optimal Java Solution

```java
class Solution {
    public int singleNumber(int[] nums) {
        int ones = 0;
        int twos = 0;
        for (int value : nums) {
            ones = (ones ^ value) & ~twos;
            twos = (twos ^ value) & ~ones;
        }
        return ones;
    }
}
```

### Code Explanation

The update order matters because the second assignment deliberately uses the new ones mask. Java int bitwise operations include the sign bit with the same rules as the others.

## 6. Detailed Dry Run

### 6.1 Input

`nums=[2,2,3,2]`.

### 6.2 Initial State

ones=00 and twos=00 in the low two bits.

### 6.3 Execution Trace

| Value bits | ones afterward | twos afterward |
| --- | --- | --- |
| 10 | 10 | 00 |
| 10 | 00 | 10 |
| 11 | 01 | 00 |
| 10 | 11 | 00 |

### 6.4 Final State and Output

Return 3, binary 11.

## 7. Correctness Reasoning

For a zero input bit, the state is unchanged because the two masks never share a set bit. For a one input bit, evaluate the three valid states: neither becomes ones, ones becomes twos, and twos becomes neither. The updates thus maintain the count modulo three at each bit position by induction. Triplicates contribute zero and the singleton contributes exactly its bit, so the final ones mask is its value.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Singleton negative | `[-5]` | `-5` | Sign bit preserved. |
| Singleton zero | `[7,7,0,7]` | `0` | All bit residues zero. |
| Signed minimum | `[1,1,1,-2147483648]` | `-2147483648` | Only sign bit remains. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Frequency three means count modulo three per bit rather than plain XOR.

### 9.2 Problem-Solving Mental Model

Describe each bit as a small state machine and then lift the transition to all bits using masks.

### 9.3 Key Insight to Remember

Two disjoint masks encode three residues without using a table per number.

### 9.4 Common Mistakes and Pitfalls

Use the updated ones in the twos assignment. Plain XOR only cancels even multiplicities.

### 9.5 Interviewer Expectations

Show the three transitions explicitly and explain negative numbers.

### 9.6 Pattern Transfer

Single Number (136) uses the simpler modulo-two case directly through XOR.

### 9.7 Memory Hook

Cycle each set bit through zero, ones, twos, then zero.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**O(n).** Process all 32 bit positions simultaneously with a fixed number of bitwise operations per input item.

### 10.2 Space Complexity

**O(1) auxiliary.** Keep two masks. **O(1) output.** Return one signed int.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | O(n) | Process all 32 bit positions simultaneously with a fixed number of bitwise operations per input item. |
| Auxiliary Space | O(1) | Keep two masks. |
| Output Space | O(1) | Return one signed int. |

## 11. Quick Revision Notes

- Pattern is parallel modulo-three bit counting.
- The final ones mask includes the singleton's signed bit pattern.
- Time O(n). Auxiliary space O(1).
- Cycle each set bit through zero, ones, twos, then zero.

## 12. References

- [LeetCode 137 — Single Number II](https://leetcode.com/problems/single-number-ii/description/)
