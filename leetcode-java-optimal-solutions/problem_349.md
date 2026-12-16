# LeetCode 349 — Intersection of Two Arrays

## 1. Problem Statement

Return every distinct integer that appears in both input arrays. Each shared value occurs once in the result, which can be in any order. The inputs remain unchanged.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 349 |
| Difficulty | Easy |
| Primary Pattern | Hashing and Frequency Counting |
| Supporting Patterns | Direct-address membership |
| Data Structures | Byte table |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/intersection-of-two-arrays/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `[1,2,2,1], [2,2]` | `[2]` | Repetition does not increase the output count. |
| `[4,9,5], [9,4,9,8,4]` | `[4,9]` | Both are present in each input. |

### Constraints

- Both lengths are between 1 and 1000. Every value lies in `[0,1000]`, which allows direct-address storage.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

Classify each possible value as unseen, present in the first array, or confirmed in both. The second transition is made once per shared value.

### 2.2 Pattern Recognition

Unordered unique intersection requires membership checks, and a small bounded nonnegative key domain makes an array appropriate.

### 2.3 Optimal Strategy

Mark first-array values with 1. While scanning the second array, turn a mark of 1 into 2 and increment the answer length. Enumerate all marks of 2 into a new exact-sized result.

### 2.4 Why This Approach?

The markers eliminate duplicates while computing result length up front. A bounded domain also makes ordered output inexpensive.

## 3. Interview Explanation

I would use a direct-address membership table because all values are between zero and one thousand. Scanning the first array marks the values that are available. When I scan the second array, a value with the first-array mark is shared, so I upgrade its mark and increment my result size. Later occurrences see the upgraded mark and do not count again. Then I allocate an array of exactly that size and scan the table to emit the shared values. The result happens to be ascending, which is allowed. It takes linear time in the array lengths plus the fixed domain scan and uses one small table. It handles duplicates on both sides without changing either input.

## 4. Step-by-Step Algorithm

1. Allocate the 1001-entry flag table and mark every first-array value as 1.
2. Visit the second array. If a value has mark 1, change it to 2 and increment the unique count.
3. Allocate a result array of that count. Scan values in ascending order and write each mark-2 value.
4. Return the result.

## 5. Optimal Java Solution

```java
class Solution {
    public int[] intersection(int[] nums1, int[] nums2) {
        byte[] presence = new byte[1001];
        for (int value : nums1) {
            presence[value] = 1;
        }
        int count = 0;
        for (int value : nums2) {
            if (presence[value] == 1) {
                presence[value] = 2;
                count++;
            }
        }
        int[] result = new int[count];
        int write = 0;
        for (int value = 0; value < presence.length; value++) {
            if (presence[value] == 2) {
                result[write++] = value;
            }
        }
        return result;
    }
}
```

### Code Explanation

Mark 2 is both membership in the final intersection and a duplicate-suppression flag. The count increments on the only transition into that state.

## 6. Detailed Dry Run

### 6.1 Input

`nums1=[4,9,5], nums2=[9,4,9,8,4]`.

### 6.2 Initial State

After the first scan, values 4, 5, and 9 have mark 1.

### 6.3 Execution Trace

| Second-array value | Prior mark | New mark | Count |
| --- | --- | --- | --- |
| 9 | 1 | 2 | 1 |
| 4 | 1 | 2 | 2 |
| 9 | 2 | 2 | 2 |
| 8 | 0 | 0 | 2 |
| 4 | 2 | 2 | 2 |

### 6.4 Final State and Output

The final table scan returns `[4,9]`.

## 7. Correctness Reasoning

A value's mark is 1 after the first pass exactly when it appears there. During the second pass the mark becomes 2 if and only if that value also appears in the second array, and only once. Reading all 2 markers therefore emits precisely the desired distinct values.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Duplicates in both | `[2,2],[2,2]` | `[2]` | One transition. |
| Disjoint | `[0],[1000]` | `[]` | No shared value. |
| Both endpoints | `[0,1000],[1000,0]` | `[0,1000]` | Full table range. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Presence matters, multiplicity does not, and the value domain is small.

### 9.2 Problem-Solving Mental Model

Ask whether one per-value state can represent seen and emitted status together.

### 9.3 Key Insight to Remember

One state transition per value distinguishes an intersection from repeated occurrences.

### 9.4 Common Mistakes and Pitfalls

Do not count mark 2 as another match. Include both domain endpoints.

### 9.5 Interviewer Expectations

Explain why direct addressing is practical here and why duplicates count only once.

### 9.6 Pattern Transfer

Intersection of Two Arrays II (350) changes the objective to multiplicities, requiring counts.

### 9.7 Memory Hook

Mark first membership, upgrade to shared once.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**O(n+m+U).** With input lengths n,m and domain size U=1001, mark both arrays and scan the table to emit matches. The domain is fixed, making this linear in input lengths.

### 10.2 Space Complexity

**O(U) auxiliary.** One byte per possible value; constant relative to the input under the specified domain. **O(r) output.** Return r distinct shared values in an exact-sized array.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | O(n+m+U) | With input lengths n,m and domain size U=1001, mark both arrays and scan the table to emit matches. The domain is fixed, making this linear in input lengths. |
| Auxiliary Space | O(U) | One byte per possible value; constant relative to the input under the specified domain. |
| Output Space | O(r) | Return r distinct shared values in an exact-sized array. |

## 11. Quick Revision Notes

- Pattern: direct-address set intersection.
- Flags 0, 1, 2 represent unseen, first, and both.
- Output each 2 flag once.
- Bounds: O(n+m+U) time and O(U) auxiliary space.
- Hook: upgrade each shared value once.
- Time O(n+m+U). Auxiliary space O(U).
- Mark first membership, upgrade to shared once.

## 12. References

- [LeetCode 349 — Intersection of Two Arrays](https://leetcode.com/problems/intersection-of-two-arrays/description/)
