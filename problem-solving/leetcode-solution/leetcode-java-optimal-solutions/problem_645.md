# LeetCode 645 — Set Mismatch

## 1. Problem Statement

The integers from 1 through n were intended to appear once each, but one became another value, leaving a duplicate and a missing number. Given the resulting length-n array, return `[duplicate, missing]` without changing the input.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 645 |
| Difficulty | Easy |
| Primary Pattern | Bit Manipulation |
| Supporting Patterns | XOR cancellation and partitioning |
| Data Structures | Scalar accumulators |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/set-mismatch/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `[1,2,2,4]` | `[2,3]` | The second 2 replaces 3. |
| `[1,1]` | `[1,2]` | Minimum array length. |

### Constraints

- `2 ≤ nums.length ≤ 10,000`; listed value bounds are 1 through 10,000, with the problem contract restricting the corrupted set to values 1 through n.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

XORing all expected and actual values cancels every matching occurrence, leaving duplicate XOR missing. Any set bit in that result separates the two values.

### 2.2 Pattern Recognition

Almost-equal multisets with two unmatched values suggest XOR cancellation and a bit partition to isolate the residues.

### 2.3 Optimal Strategy

Compute the combined XOR. Isolate its lowest set bit and XOR only labels with that bit in both arrays. The isolated candidate and its XOR complement are the two answers. Scan the input to determine which one is present.

### 2.4 Why This Approach?

The bit partition cancels every unaffected value within its own group. There is no marker array, and the input is preserved.

## 3. Interview Explanation

I would XOR the actual values together with all the values we expected from one through n. Every unaffected value appears twice in that combined stream and cancels. The duplicate appears three times and the missing value once, so I get their XOR. Those values are distinct, so the XOR has a set bit where they differ. I isolate one such bit and XOR the two streams again, but only for items that have that bit. That leaves exactly one of the candidates. XORing it with the original combined value gives the other. I make a final scan to see which candidate occurs, since only the duplicate can be present, and return it first. This takes linear time and constant extra space.

## 4. Step-by-Step Algorithm

1. XOR the given entries and labels from 1 through n into one value.
2. Find its lowest set bit.
3. XOR only actual and expected items that contain this bit to recover the first candidate.
4. Recover the second by XORing the candidate with the combined residue.
5. Return candidates in duplicate-first order based on input membership.

## 5. Optimal Java Solution

```java
class Solution {
    public int[] findErrorNums(int[] nums) {
        int combined = 0;
        for (int i = 0; i < nums.length; i++) {
            combined ^= nums[i] ^ (i + 1);
        }

        int bit = combined & -combined;
        int first = 0;
        for (int i = 0; i < nums.length; i++) {
            if ((nums[i] & bit) != 0) {
                first ^= nums[i];
            }
            if (((i + 1) & bit) != 0) {
                first ^= i + 1;
            }
        }
        int second = combined ^ first;
        for (int value : nums) {
            if (value == first) {
                return new int[]{first, second};
            }
        }
        return new int[]{second, first};
    }
}
```

### Code Explanation

`combined & -combined` isolates one differing bit. Only one group is explicitly accumulated because the total already contains both residues.

## 6. Detailed Dry Run

### 6.1 Input

`nums=[1,3,3,4]`.

### 6.2 Initial State

Both XOR accumulators begin at zero.

### 6.3 Execution Trace

| Phase | Values or condition | Result |
| --- | --- | --- |
| Cancel unaffected | Actual XOR expected | 3 XOR 2 = 1 |
| Isolate bit | 1 AND −1 | 1 |
| Partition | Actual odd [1,3,3], expected odd [1,3] | XOR result 3 |
| Complement | 3 XOR 1 | 2 |
| Classify | Scan finds 3 | [3,2] |

### 6.4 Final State and Output

Return `[3,2]`.

## 7. Correctness Reasoning

XOR cancellation leaves only the two exceptional labels with odd total multiplicities. As the separating bit differs, the chosen group contains one exceptional label and cancels all other labels, producing that candidate exactly. XOR with the combined residue recovers the other. Of the two exceptional labels, only the duplicate is present in the actual input.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Minimum | `[1,1]` | `[1,2]` | Duplicate can be first label. |
| Candidate is missing | `[2,2]` | `[2,1]` | Final classification reverses candidates. |
| Unsorted | `[3,1,2,3]` | `[3,4]` | Order does not affect XOR. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Two discrepancies remain after pairwise cancellation, and a bit distinguishes them.

### 9.2 Problem-Solving Mental Model

Use XOR to narrow to the two identities, then use one differing bit to separate them.

### 9.3 Key Insight to Remember

Partitioning by a bit preserves all cancellations while putting the two residues into different buckets.

### 9.4 Common Mistakes and Pitfalls

Return the duplicate first and include the full expected range 1 through n.

### 9.5 Interviewer Expectations

Explain the XOR multiplicities and the membership test.

### 9.6 Pattern Transfer

Single Number III (260) uses the same differing-bit partition without a duplicate/missing classification step.

### 9.7 Memory Hook

Cancel, split on one bit, then classify.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**O(n).** Scan n items and their corresponding expected labels in two passes, then classify the candidates in one more scan.

### 10.2 Space Complexity

**O(1) auxiliary.** Store two XOR accumulators and one bit mask. **O(1) output.** Return the two-element result.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | O(n) | Scan n items and their corresponding expected labels in two passes, then classify the candidates in one more scan. |
| Auxiliary Space | O(1) | Store two XOR accumulators and one bit mask. |
| Output Space | O(1) | Return the two-element result. |

## 11. Quick Revision Notes

- Pattern is XOR partitioning.
- A nonzero combined XOR guarantees a separating bit.
- Time O(n). Auxiliary space O(1).
- Cancel, split on one bit, then classify.

## 12. References

- [LeetCode 645 — Set Mismatch](https://leetcode.com/problems/set-mismatch/description/)
