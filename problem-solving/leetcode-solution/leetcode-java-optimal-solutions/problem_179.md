# LeetCode 179 — Largest Number

## 1. Problem Statement

Permute the given nonnegative integers and concatenate their usual decimal representations to form the largest possible number. Return the value as decimal text because it may exceed primitive numeric ranges. Represent an all-zero result as "0". Leave the input array unchanged.

### Problem Information

| Attribute | Details |
| --- | --- |
| LeetCode Number | 179 |
| Difficulty | Medium |
| Primary Pattern | Sorting |
| Supporting Patterns | Greedy exchange argument, lexicographic comparison |
| Data Structures | String array and builder |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/largest-number/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| [10,2] | "210" | Concatenation 210 exceeds 102. |
| [3,30,34,5,9] | "9534330" | 3 precedes 30 because 330 exceeds 303. |

### Constraints

- 1 ≤ nums.length ≤ 100 and 0 ≤ nums[i] ≤ 1,000,000,000.
- Each input representation is at most ten characters, but their complete concatenation can be hundreds of digits.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

The order of two adjacent strings a and b should be whichever of ab and ba is lexicographically greater. The rest of the concatenation is unchanged by this swap. This comparison also has a consistent global ordering.

### 2.2 Pattern Recognition

The goal is to maximize a concatenation and inputs have different digit lengths, so ordering them by numeric value or ordinary lexical order can fail. Compare the actual contribution of placing either one first.

### 2.3 Optimal Strategy

Convert inputs to strings and sort them by the larger of the two virtual concatenations, using a character scan without producing temporary concatenation strings. Return "0" if the sorted first entry is zero. Otherwise append the sorted parts to a builder.

### 2.4 Why This Approach?

The comparison captures the exact effect of an adjacent swap. Once sorted, each pair follows this rule, and the comparison remains well-defined when concatenations are equal.

## 3. Interview Explanation

I would compare the two orders in which any pair can appear. For strings a and b, if ab is larger than ba, placing a first improves that segment while keeping the same prefix and suffix. The rule also gives a consistent sort order. Algebraically it is the order of each numeric value divided by ten to its digit length minus one. That lets me safely use a comparator. I compare the digits of the two virtual concatenations directly to avoid temporary strings. After sorting, I append the parts in order. If the first part is zero, every part is zero and I return a single zero. The time is dominated by sorting, with a comparison cost bounded by the combined digit lengths.

## 4. Step-by-Step Algorithm

1. Convert all numbers to decimal strings and count their total digits.
2. Sort the strings using descending order of the two virtual concatenations.
3. Inside each comparison, scan digit positions from zero through the combined length minus one, returning on the first difference.
4. If the first string is "0", return "0".
5. Append each string to the preallocated builder and return its contents.

## 5. Optimal Java Solution

```java
import java.util.Arrays;

class Solution {
    public String largestNumber(int[] nums) {
        String[] parts = new String[nums.length];
        int totalDigits = 0;
        for (int i = 0; i < nums.length; i++) {
            parts[i] = Integer.toString(nums[i]);
            totalDigits += parts[i].length();
        }
        Arrays.sort(parts, this::compare);
        if (parts[0].equals("0")) {
            return "0";
        }
        StringBuilder result = new StringBuilder(totalDigits);
        for (String part : parts) {
            result.append(part);
        }
        return result.toString();
    }

    private int compare(String first, String second) {
        int firstLength = first.length();
        int secondLength = second.length();
        for (int i = 0; i < firstLength + secondLength; i++) {
            char left = i < firstLength ? first.charAt(i) : second.charAt(i - firstLength);
            char right = i < secondLength ? second.charAt(i) : first.charAt(i - secondLength);
            if (left != right) {
                return Character.compare(right, left);
            }
        }
        return 0;
    }
}
```

### Code Explanation

The comparator reads the proper half of ab and ba based on their respective first-string lengths. Returning the comparison of ba's digit to ab's digit ensures a sorts first when ab is greater. Neither the pair nor the final output is parsed numerically.

## 6. Detailed Dry Run

### 6.1 Input

nums = [10,2,21].

### 6.2 Initial State

The representation array is ["10","2","21"] and the result capacity is 5.

### 6.3 Execution Trace

| Sort comparison on Java 21 | ab | ba | Preferred order |
| --- | --- | --- | --- |
| ("2","10") | 210 | 102 | 2 before 10 |
| ("21","2") | 212 | 221 | 2 before 21 |
| ("21","10") | 2110 | 1021 | 21 before 10 |
| ("21","2") | 212 | 221 | 2 before 21 |
| Append sorted strings | "2", then "221", then "22110" | — | Finished |

### 6.4 Final State and Output

The sorted representations are ["2","21","10"], giving "22110". The comparator ordering is independent of the sort implementation's comparison sequence.

## 7. Correctness Reasoning

For a and b of lengths p and q, ab≥ba exactly when a·(10^q−1)≥b·(10^p−1), treating a and b here as decimal numeric values. Hence the pair order is the order of a/(10^p−1) and b/(10^q−1), so it is transitive. Swapping any adjacent pair contrary to descending order increases the overall concatenation because the shared prefix and suffix are unaffected. Sorting any permutation by adjacent exchanges thus reaches a maximum, with equal-key swaps preserving the result. Zero has the lowest key, and its presence first implies all entries are zero.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| All zeros | [0,0] | "0" | Canonical decimal representation. |
| Prefix conflict | [3,30] | "330" | Ordinary sorting gives the wrong order. |
| Comparator tie | [12,1212] | "121212" | Either relative order yields the same concatenation. |
| Maximum individual value | [1000000000,1] | "11000000000" | Never parse the joined output. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Look for concatenation to maximize and compare the exact result of swapping two adjacent inputs.

### 9.2 Problem-Solving Mental Model

Derive the pairwise preference from the objective, then check that it defines a transitive comparator.

### 9.3 Key Insight to Remember

Relative order depends on ab versus ba, regardless of the surrounding numbers.

### 9.4 Common Mistakes and Pitfalls

Compare the virtual sequences in descending order and collapse an all-zero result. Ordinary numeric and string sorts both fail.

### 9.5 Interviewer Expectations

Give an exchange argument and explain why the comparator is consistent with transitive ordering.

### 9.6 Pattern Transfer

Other concatenation ranking problems can use an adjacent exchange test when the rest of the objective is unchanged by a local reorder.

### 9.7 Memory Hook

Sort by which of ab and ba reads larger.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**O(S+n log(n+1)·L).** Convert and append S total digits, and perform O(n log(n+1)) comparisons, each inspecting at most 2L digits for maximum representation length L.

### 10.2 Space Complexity

**O(n+S) auxiliary.** String representations and the builder retain a linear number of digit characters; sorting may use O(n) reference slots. **O(S) worst case output.** The returned string contains all S digits for a nonzero answer, or a single zero.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
| --- | --- | --- |
| Time Complexity | O(S+n log(n+1)·L) | Convert and append S total digits, and perform O(n log(n+1)) comparisons, each inspecting at most 2L digits for maximum representation length L. |
| Auxiliary Space | O(n+S) | String representations and the builder retain a linear number of digit characters; sorting may use O(n) reference slots. |
| Output Space | O(S) worst case | The returned string contains all S digits for a nonzero answer, or a single zero. |

## 11. Quick Revision Notes

- Pattern: greedy pair ordering followed by sort.
- Compare virtual concatenations and break equal comparisons with zero.
- If the first entry is zero, every entry is zero.
- O(S+n log(n+1)·L) time, O(n+S) auxiliary space.
- Sort by which of ab and ba reads larger.

## 12. References

- [LeetCode 179 — Largest Number](https://leetcode.com/problems/largest-number/description/)
