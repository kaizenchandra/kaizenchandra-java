# LeetCode 402 — Remove K Digits

## 1. Problem Statement

Remove exactly k digits from the decimal representation `num`, keeping the remaining digits in their original order. Return the numerically smallest result as a string, suppressing leading zeros. When all digits are removed or all retained digits are zero, return `"0"`. The input string is unchanged.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 402 |
| Difficulty | Medium |
| Primary Pattern | Monotonic Stack |
| Supporting Patterns | Greedy, strings |
| Data Structures | Character array stack |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/remove-k-digits/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `num="1432219", k=3` | `"1219"` | Delete 4, 3, and one of the adjacent 2s. |
| `num="10200", k=1` | `"200"` | Remove the leading 1. The retained sequence 0200 normalizes to 200. |

### Constraints

- `1 ≤ k ≤ num.length ≤ 100,000`.
- `num` contains only decimal digits and has no leading zeros, unless it is `"0"`.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

Before normalization all candidate subsequences have the same length, so a smaller earlier digit always wins. If a smaller incoming digit follows a larger retained digit, spend a deletion to move the smaller one earlier.

### 2.2 Pattern Recognition

“Remove k” preserves subsequence order, and “smallest” rewards the earliest improvement. Repeatedly discarding the most recent larger digit points to a stack.

### 2.3 Optimal Strategy

Maintain a char array and the number of retained digits. While deletions remain and the top exceeds the current digit, pop the top. Push the current digit. If any deletions remain after the scan, take them from the end, then strip leading zeros.

### 2.4 Why This Approach?

Each tentative digit needs at most one push and pop. Strict comparison avoids spending a deletion on equal digits while a larger later digit may still be removable.

## 3. Interview Explanation

After exactly k deletions all candidates have the same number of retained digits, so I can compare them lexicographically before stripping zeros. A smaller digit placed earlier outweighs anything in the suffix. I scan the number and keep a stack of tentative digits. When a smaller digit arrives and I still have deletions available, I pop larger digits from the end of that stack so the smaller digit can advance. I keep equal digits because replacing one with an equal digit gains nothing. If I still have a budget when the scan ends, the retained sequence is nondecreasing and I remove the last digits, preserving the smallest prefix. I then trim leading zeros and use the string zero for an empty result. Each digit is pushed once and popped at most once, giving O(n) time and O(n) auxiliary space.

## 4. Step-by-Step Algorithm

1. Allocate a char buffer and initialize its logical size and deletion budget.
2. For each input digit, pop larger buffered suffix digits while a deletion remains, charging the budget. Append the digit.
3. Subtract the remaining deletion budget from the logical size to trim the suffix.
4. Skip leading zeros within the retained segment. Return zero when nothing remains, otherwise construct the string from that segment.

## 5. Optimal Java Solution

```java
class Solution {
    public String removeKdigits(String num, int k) {
        char[] stack = new char[num.length()];
        int size = 0;
        for (int i = 0; i < num.length(); i++) {
            char digit = num.charAt(i);
            while (k > 0 && size > 0 && stack[size - 1] > digit) {
                size--;
                k--;
            }
            stack[size++] = digit;
        }

        size -= k;
        int first = 0;
        while (first < size && stack[first] == '0') {
            first++;
        }
        return first == size ? "0" : new String(stack, first, size - first);
    }
}
```

### Code Explanation

`size` tracks the active stack region and makes deletion just an index adjustment. Because exactly one input digit is pushed per iteration, `size - k` at the end always equals the original length minus the original budget.

## 6. Detailed Dry Run

### 6.1 Input

`num="1432219", k=3`.

### 6.2 Initial State

The stack is empty and three deletions remain.

### 6.3 Execution Trace

| Digit | Stack before | Operation | Stack after | Budget after |
| --- | --- | --- | --- | --- |
| 1 | Empty | Push 1 | 1 | 3 |
| 4 | 1 | Push 4 | 14 | 3 |
| 3 | 14 | Pop 4, push 3 | 13 | 2 |
| 2 | 13 | Pop 3, push 2 | 12 | 1 |
| 2 | 12 | Keep equal 2, push | 122 | 1 |
| 1 | 122 | Pop last 2, push 1 | 121 | 0 |
| 9 | 121 | Push 9 | 1219 | 0 |

### 6.4 Final State and Output

Return `"1219"`. No suffix trim or leading-zero normalization changes the stack.

## 7. Correctness Reasoning

For one deletion, deleting the left endpoint of the first descent yields a minimum lexicographic result. Any earlier deletion within the nondecreasing prefix can be shifted to its end without worsening the result, and deleting later keeps the larger digit at the first improvement. If there is no descent, deleting the last digit preserves the smallest possible prefix. For multiple deletions, an optimum can first delete that same descent endpoint: if it keeps the endpoint, trade a deletion with it. If the smaller successor was deleted, restore it and delete the endpoint to put that smaller digit in its place. If the successor was kept and some later digit was deleted, restore a later deleted digit and delete the endpoint to move the successor forward. If all deletions lie earlier, restore the latest earlier deleted digit and delete the endpoint instead. The characters from the restored position to the endpoint are nondecreasing, so this shift cannot increase the result. After fixing a deletion, repeat on the residual sequence. The stack locates these successive descents by revisiting the previous digit on each pop and leaves only a nondecreasing sequence if budget remains. Leading-zero stripping preserves numeric value.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Strictly increasing | `"12345", 2` | `"123"` | Remaining removals come from the end. |
| Leading zeros | `"10200", 1` | `"200"` | Normalize the retained sequence. |
| Remove all | `"10", 2` | `"0"` | Empty result. |
| Repeated prefix | `"112", 1` | `"11"` | Equal digits should not trigger a pop. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

A fixed number of deletions, preserved order, and a lexicographic objective favor removing a larger digit before a smaller one.

### 9.2 Problem-Solving Mental Model

Identify the earliest location where one deletion improves the prefix. Preserve future choices whenever the current digit ties.

### 9.3 Key Insight to Remember

An early smaller digit dominates suffix choices. Once the prefix cannot improve, trim the largest-position suffix.

### 9.4 Common Mistakes and Pitfalls

Pop only on strict decrease. Apply the full deletion budget before stripping zeros. Never parse a 100,000-digit input as a number.

### 9.5 Interviewer Expectations

Explain the greedy exchange, the suffix rule, and why each digit costs amortized constant stack work.

### 9.6 Pattern Transfer

Remove Duplicate Letters (316) also uses a greedy stack, with remaining occurrences as a constraint on which letters can be popped.

### 9.7 Memory Hook

Spend deletions at descents, then trim the tail.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**O(n).** For n digits, each enters the buffer once and is popped at most once. Leading-zero removal and output conversion are linear.

### 10.2 Space Complexity

**O(n) auxiliary.** The char array reserves one slot per input digit. **O(n − k + 1) output.** The normalized answer holds at most n−k retained digits or one zero.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | O(n) | For n digits, each enters the buffer once and is popped at most once. Leading-zero removal and output conversion are linear. |
| Auxiliary Space | O(n) | The char array reserves one slot per input digit. |
| Output Space | O(n − k + 1) | The normalized answer holds at most n−k retained digits or one zero. |

## 11. Quick Revision Notes

- Pattern: greedy stack.
- Pop larger digits while budget remains, then append.
- Trim leftover budget before normalizing leading zeros.
- Bounds: O(n) time and O(n) auxiliary space.
- Hook: spend at descents, then trim the tail.
- Time O(n). Auxiliary space O(n).
- Spend deletions at descents, then trim the tail.

## 12. References

- [LeetCode 402 — Remove K Digits](https://leetcode.com/problems/remove-k-digits/description/)
