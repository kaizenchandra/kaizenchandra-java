# LeetCode 347 — Top K Frequent Elements

## 1. Problem Statement

Return the k distinct values that occur most frequently in the input. The result order is unrestricted, and the answer set is unique. The solution preserves the input array.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 347 |
| Difficulty | Medium |
| Primary Pattern | Frequency Counting |
| Supporting Patterns | Bucket threshold |
| Data Structures | Two primitive frequency tables |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/top-k-frequent-elements/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `[1,1,1,2,2,3], k = 2` | `[1,2]` | Their frequencies are 3 and 2. |
| `[1], k = 1` | `[1]` | The sole distinct value is selected. |

### Constraints

- `1 <= nums.length <= 100,000` and `-10,000 <= nums[i] <= 10,000`.
- `1 <= k <= the number of distinct values`. The answer is unique and the requested time is better than `O(n log n)`.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

A frequency is a small integer. A histogram of how many values have each positive frequency identifies the kth-largest frequency without organizing values within a bucket.

### 2.2 Pattern Recognition

Top k gives a selection boundary, and both axes are bounded: values by the verified integer range and frequencies by the input length.

### 2.3 Optimal Strategy

Count occurrences by value, then build a histogram over the observed frequencies. Walk the histogram down until at least k values qualify. Collect every value at or above that threshold.

### 2.4 Why This Approach?

Two primitive arrays yield predictable linear-time passes. The unique answer guarantees the boundary frequency cannot split a tie between qualifying and excluded values.

## 3. Interview Explanation

First I need each value's frequency. The input values live in a small integer range, so I'll count directly in an array using the observed minimum as an offset. I also track the largest frequency. Next I build a histogram that answers how many distinct values occur once, twice, and so on. I scan that histogram from the highest frequency downward until I reach at least k candidates. Since the answer set is guaranteed unique, I can't split a group of equal-frequency values at the cutoff. I then scan the value counts to collect everything with frequency at least that cutoff. This takes linear work in the input and the bounded value span, with no sorting.

## 4. Step-by-Step Algorithm

1. Find the minimum and maximum value and allocate a count array for that span.
2. Count occurrences and retain the greatest count reached.
3. Build a histogram of positive counts so each observed value contributes once.
4. Sweep frequency downward, subtracting whole histogram buckets from the remaining rank until the threshold bucket covers it.
5. Collect k values whose counts meet or exceed the threshold, then return the result.

## 5. Optimal Java Solution

```java
class Solution {
    public int[] topKFrequent(int[] nums, int k) {
        int min = nums[0];
        int max = nums[0];
        for (int value : nums) {
            min = Math.min(min, value);
            max = Math.max(max, value);
        }

        int[] counts = new int[max - min + 1];
        int maxFrequency = 0;
        for (int value : nums) {
            maxFrequency = Math.max(maxFrequency, ++counts[value - min]);
        }

        int[] histogram = new int[maxFrequency + 1];
        for (int count : counts) {
            if (count > 0) {
                histogram[count]++;
            }
        }

        int rank = k;
        int threshold = maxFrequency;
        while (histogram[threshold] < rank) {
            rank -= histogram[threshold--];
        }

        int[] result = new int[k];
        int write = 0;
        for (int i = 0; i < counts.length; i++) {
            if (counts[i] >= threshold) {
                result[write++] = min + i;
            }
        }
        return result;
    }
}
```

### Code Explanation

The two tables have distinct meanings: one counts occurrences of a value, the other counts values with an occurrence count. Unseen values are excluded from the histogram and never reach a positive threshold.

## 6. Detailed Dry Run

### 6.1 Input

`nums = [-2,-2,4,4,4,1,-2,1,1,1,0]`, `k = 3`.

### 6.2 Initial State

Positive counts `{-2:3,0:1,1:4,4:3}`. Histogram `{1:1,3:2,4:1}`.

### 6.3 Execution Trace

| Frequency | Number of values | Rank entering | Action |
| --- | --- | --- | --- |
| 4 | 1 | 3 | Skip this bucket for selection and reduce rank to 2. |
| 3 | 2 | 2 | Threshold is 3. |
| Value scan | `-2, 1, 4` meet threshold | — | Emit them in increasing value order. |

### 6.4 Final State and Output

Return `[-2,1,4]`. Every chosen value occurs at least three times and 0 occurs once.

## 7. Correctness Reasoning

Every distinct value is assigned to exactly its count's histogram bin, so descending bins represent the values' descending frequency order. Subtracting higher bins locates the frequency of the kth rank. If this frequency straddled the cutoff, any choice among tied values would give multiple valid sets, contrary to the guarantee. Therefore collecting all values at or above the threshold returns exactly the desired k.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| One value | `[1], 1` | `[1]` | Minimal range and frequency. |
| Every value required | `[-10000,0,10000], 3` | All three values | Ties are allowed when they do not cross the cutoff. |
| Equal leaders | `[1,1,2,2,3], 2` | `[1,2]` | Both tied leaders qualify. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

The cutoff is by integer frequency, and the answer set is unique.

### 9.2 Problem-Solving Mental Model

Ask whether you need the selected values in rank order or only a threshold that separates them.

### 9.3 Key Insight to Remember

The histogram finds the cutoff, while the first table supplies the actual values.

### 9.4 Common Mistakes and Pitfalls

Counting frequency zero would add values absent from the input. A tie crossing k would invalidate collecting the whole threshold bucket, so the uniqueness guarantee matters.

### 9.5 Interviewer Expectations

Use the bounds to justify direct addressing and account for both arrays.

### 9.6 Pattern Transfer

LeetCode 215 — Kth Largest Element in an Array uses the same descending bucket-rank calculation, with values as the bucket axis instead of frequencies.

### 9.7 Memory Hook

Count occurrences, count the counts, then find the cutoff.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**O(n + U + F) worst case.** Count n values, scan range U twice, and scan at most F observed frequency levels. F is at most n and U is at most 20,001.

### 10.2 Space Complexity

**O(U + F) auxiliary.** Store counts by value and counts by frequency. **O(k) output.** The answer array contains k values.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | O(n + U + F) worst case | Count n values, scan range U twice, and scan at most F observed frequency levels. F is at most n and U is at most 20,001. |
| Auxiliary Space | O(U + F) | Store counts by value and counts by frequency. |
| Output Space | O(k) | The answer array contains k values. |

## 11. Quick Revision Notes

- Pattern and state — frequency histogram over direct value counts.
- Invariant — the remaining rank excludes all higher bins already passed.
- Boundary — threshold ties can be included in full under the uniqueness guarantee.
- Pitfall — ignore unobserved values in the histogram.
- Time O(n + U + F) worst case. Auxiliary space O(U + F).
- Count occurrences, count the counts, then find the cutoff.

## 12. References

- [LeetCode 347 — Top K Frequent Elements](https://leetcode.com/problems/top-k-frequent-elements/description/)
