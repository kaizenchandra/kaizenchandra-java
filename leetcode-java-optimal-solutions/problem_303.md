# LeetCode 303 — Range Sum Query - Immutable

## 1. Problem Statement

Implement `NumArray(int[] nums)` and `int sumRange(int left, int right)`. Return the sum of the values at original indices left through right, inclusive, without changing the input. Queries are valid against the original array length.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 303 |
| Difficulty | Easy |
| Primary Pattern | Prefix Sum |
| Supporting Patterns | Immutable range queries |
| Data Structures | Integer array |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/range-sum-query-immutable/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `nums=[-2,0,3,-5,2,-1], sumRange(0,2)` | `1` | Add −2, zero, and 3. |
| `nums=[-2,0,3,-5,2,-1], sumRange(2,5)` | `-1` | The range includes both endpoint values. |

### Constraints

- `1 ≤ nums.length ≤ 10,000` and `−100,000 ≤ nums[i] ≤ 100,000`.
- `0 ≤ left ≤ right < nums.length`; at most 10,000 queries.
- Every prefix and every valid range sum has absolute value at most 10⁹.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

A range sum is the difference between the total through its right endpoint and the total before its left endpoint.

### 2.2 Pattern Recognition

The array is fixed and the object answers many arbitrary contiguous sum queries. A prefix table trades one initial scan for constant query work.

### 2.3 Optimal Strategy

Store `prefix[i]` as the sum of the first i elements. The array begins with zero. Answer every request with `prefix[right+1] - prefix[left]`.

### 2.4 Why This Approach?

Each query uses only two precomputed totals. A leading empty prefix removes the left-zero special case and the object keeps a snapshot independent of later writes to the caller's array.

## 3. Interview Explanation

I would preprocess the immutable array because there can be many queries. I store one running sum for each prefix length, starting with the empty prefix at zero. During construction, each entry adds the next input value to the previous total. For a query from left through right, the longer prefix ends just after right. The shorter prefix ends just before left. Subtracting cancels every earlier element and leaves exactly the requested entries. This indexing also works when left is zero and when both endpoints are the same. Negative values require no special case, and the constraints keep both sums and the exact difference within int. The constructor takes linear time and storage. Every query takes constant time.

## 4. Step-by-Step Algorithm

1. Allocate one more sum slot than the input length.
2. Set each slot i+1 to slot i plus element i, leaving slot zero as the empty sum.
3. On a query, subtract prefix[left] from prefix[right+1].

## 5. Optimal Java Solution

```java
class NumArray {
    private final int[] prefix;

    public NumArray(int[] nums) {
        prefix = new int[nums.length + 1];
        for (int i = 0; i < nums.length; i++) {
            prefix[i + 1] = prefix[i] + nums[i];
        }
    }

    public int sumRange(int left, int right) {
        return prefix[right + 1] - prefix[left];
    }
}
```

### Code Explanation

A prefix index denotes a count of included elements. Thus inclusive right must be incremented once, while left already represents the correct number to exclude.

## 6. Detailed Dry Run

### 6.1 Input

`nums=[-2,0,3,-5,2,-1]`, then calls with (0,2), (2,5), and (0,5).

### 6.2 Initial State

The seven-entry prefix array begins at zero.

### 6.3 Execution Trace

| Phase | Input or bounds | Result |
| --- | --- | --- |
| Build | −2, 0, 3, −5, 2, −1 in order | [0,−2,−2,1,−4,−2,−3] |
| Query | [0,2] | 1−0 = 1 |
| Query | [2,5] | −3−(−2) = −1 |
| Query | [0,5] | −3−0 = −3 |

### 6.4 Final State and Output

The queries return 1, −1 and −3 respectively, with the prefix array unchanged.

## 7. Correctness Reasoning

Initially the empty prefix sums to zero. Adding `nums[i]` preserves the prefix-sum definition inductively. Both totals in the query contain exactly the same terms before left, so cancellation leaves every term in the requested range once.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Singleton | `[-7], (0,0)` | `-7` | Single inclusive element. |
| Whole array | `[1,-2,3], (0,2)` | `2` | Both array boundaries. |
| Interior zero | `[5,0,8], (1,1)` | `0` | Equal adjacent prefix sums. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Repeated range sums plus immutable data favor preprocessing.

### 9.2 Problem-Solving Mental Model

Count how many values each prefix contains before converting inclusive endpoints.

### 9.3 Key Insight to Remember

Subtract the prefix before the range from the prefix through the range.

### 9.4 Common Mistakes and Pitfalls

Use right+1 for the inclusive endpoint and allocate the empty prefix slot.

### 9.5 Interviewer Expectations

Explain the preprocessing and per-query bounds separately and justify the numeric type.

### 9.6 Pattern Transfer

Range Sum Query 2D - Immutable (304) extends the same idea to two dimensions with inclusion–exclusion.

### 9.7 Memory Hook

Two prefixes give one range.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**Constructor O(n), sumRange O(1).** Build n prefix sums once. Each query makes two reads and one subtraction.

### 10.2 Space Complexity

**O(n) auxiliary.** An n+1 entry array is retained by the object. **O(1) per query output.** Each query returns one integer.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | Constructor O(n), sumRange O(1) | Build n prefix sums once. Each query makes two reads and one subtraction. |
| Auxiliary Space | O(n) | An n+1 entry array is retained by the object. |
| Output Space | O(1) per query | Each query returns one integer. |

## 11. Quick Revision Notes

- Pattern is prefix sums. Slot zero represents the empty prefix.
- Construction snapshots all required information and queries are read-only.
- Time Constructor O(n), sumRange O(1). Auxiliary space O(n).
- Two prefixes give one range.

## 12. References

- [LeetCode 303 — Range Sum Query - Immutable](https://leetcode.com/problems/range-sum-query-immutable/description/)
