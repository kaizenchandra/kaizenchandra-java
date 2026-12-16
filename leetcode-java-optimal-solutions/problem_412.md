# LeetCode 412 — Fizz Buzz

## 1. Problem Statement

Return n strings, in order, one for each integer from 1 through n. For a multiple of both 3 and 5 use FizzBuzz. For a multiple of just 3 use Fizz, and for a multiple of just 5 use Buzz. Use the integer's ordinary base-ten representation for every remaining position.

### Problem Information

| Attribute | Details |
| --- | --- |
| LeetCode Number | 412 |
| Difficulty | Easy |
| Primary Pattern | Divisibility |
| Supporting Patterns | Conditional ordering, sequential output |
| Data Structures | Preallocated list |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/fizz-buzz/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| n = 5 | ["1","2","Fizz","4","Buzz"] | Three and five exercise separate rules. |
| n = 1 | ["1"] | The first integer uses its decimal form. |

### Constraints

- 1 ≤ n ≤ 10,000. A direct pass is sufficient because every requested position contributes an output entry.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

The two divisibility predicates are independent. Their intersection is the multiples of 15, so handling that case first lets each later branch decide the final string on its own.

### 2.2 Pattern Recognition

The prompt asks for every entry in index order and each entry depends only on the current integer. Overlapping classification rules suggest checking the most specific condition first.

### 2.3 Optimal Strategy

Allocate a result list with capacity n. Visit 1 through n and append the first matching representation in order of precedence, checking 15, then 3, then 5, then decimal text.

### 2.4 Why This Approach?

Each output slot is filled once and the list is sized ahead of time. The scan meets the lower bound of producing n entries, with additional work proportional to the numeric text produced.

## 3. Interview Explanation

I would map each integer from one through n to exactly one list entry. The only place where the rules overlap is when the integer is divisible by both three and five. Since they are coprime, that is equivalent to divisibility by fifteen, so I would test it first. The next checks are divisibility by three and by five. If all three tests fail, I would append the decimal representation. I can preallocate the list because its final length is known. After each iteration the list holds the correct entries through the current number, so the loop returns them in the requested order. The loop is linear in the number of entries, plus the work of writing decimal characters. The workspace outside the returned list is constant.

## 4. Step-by-Step Algorithm

1. Initialize an ArrayList with capacity n.
2. Visit each integer from 1 through n.
3. Append FizzBuzz on a multiple of 15, Fizz on the remaining multiples of 3, Buzz on the remaining multiples of 5, and the decimal representation otherwise.
4. Return the populated list.

## 5. Optimal Java Solution

```java
import java.util.ArrayList;
import java.util.List;

class Solution {
    public List<String> fizzBuzz(int n) {
        List<String> result = new ArrayList<>(n);
        for (int value = 1; value <= n; value++) {
            if (value % 15 == 0) {
                result.add("FizzBuzz");
            } else if (value % 3 == 0) {
                result.add("Fizz");
            } else if (value % 5 == 0) {
                result.add("Buzz");
            } else {
                result.add(Integer.toString(value));
            }
        }
        return result;
    }
}
```

### Code Explanation

The mutually exclusive branches append exactly one string per iteration. Integer.toString converts only values with no matching divisibility rule.

## 6. Detailed Dry Run

### 6.1 Input

n = 15.

### 6.2 Initial State

The output list is empty with capacity 15. The first integer is 1.

### 6.3 Execution Trace

| Integers visited | Appended entries | Trigger |
| --- | --- | --- |
| 1, 2 | 1, 2 | Decimal fallback |
| 3 | Fizz | Multiple of 3 |
| 4 | 4 | Decimal fallback |
| 5 | Buzz | Multiple of 5 |
| 6 | Fizz | Multiple of 3 |
| 7, 8 | 7, 8 | Decimal fallback |
| 9 | Fizz | Multiple of 3 |
| 10 | Buzz | Multiple of 5 |
| 11 | 11 | Decimal fallback |
| 12 | Fizz | Multiple of 3 |
| 13, 14 | 13, 14 | Decimal fallback |
| 15 | FizzBuzz | Multiple of 15 |

### 6.4 Final State and Output

The list is ["1","2","Fizz","4","Buzz","Fizz","7","8","Fizz","Buzz","11","Fizz","13","14","FizzBuzz"]. Its entry at index 14 uses the combined rule.

## 7. Correctness Reasoning

Before processing integer i, the list holds the required strings for 1 through i−1. This is true for the empty prefix. Testing i for divisibility by 15 identifies precisely the joint case. When that fails, divisibility by 3 or 5 identifies the corresponding exclusive case. Otherwise the decimal conversion is required. Appending extends the invariant by one entry. On termination the prefix covers 1 through n.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Minimum | n = 1 | ["1"] | Bounds and decimal fallback. |
| First Fizz | n = 3 | ["1","2","Fizz"] | Ends at the first multiple of 3. |
| First overlap | n = 15 | 15 entries ending in "FizzBuzz" | Checks precedence and inclusion of n. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Look for overlapping rules, fixed divisors, and one output value for each integer.

### 9.2 Problem-Solving Mental Model

Ask which rules can fire for the same input. Recognize that their intersection has a simple arithmetic test and decide that branch before any rule that includes it.

### 9.3 Key Insight to Remember

A multiple of the least common multiple satisfies both divisibility tests.

### 9.4 Common Mistakes and Pitfalls

Start at 1 and include n. If a test for 3 or 5 precedes 15 in an exclusive branch chain, FizzBuzz becomes unreachable.

### 9.5 Interviewer Expectations

Communicate precedence, keep each append in a single branch, and account for string production in the cost.

### 9.6 Pattern Transfer

The same ordering works for classifying values under several divisibility rules. Compute or recognize the intersections, and apply the rule for an intersection before its individual rules.

### 9.7 Memory Hook

Check fifteen first.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**O(n+B).** Visit n integers and materialize B decimal characters. B grows as Θ(n log(n+1)) when the bound is treated parametrically.

### 10.2 Space Complexity

**O(1) auxiliary.** Keep the current integer and constant-size state, excluding returned entries. **O(n+B) output.** The list holds n references and its newly generated decimal strings hold B characters.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
| --- | --- | --- |
| Time Complexity | O(n+B) | Visit n integers and materialize B decimal characters. B grows as Θ(n log(n+1)) when the bound is treated parametrically. |
| Auxiliary Space | O(1) | Keep the current integer and constant-size state, excluding returned entries. |
| Output Space | O(n+B) | The list holds n references and its newly generated decimal strings hold B characters. |

## 11. Quick Revision Notes

- Pattern: process each number with ordered divisibility tests.
- The output prefix always represents the integers already visited.
- The joint case is first and the upper endpoint is inclusive.
- O(n+B) time, O(1) auxiliary space.
- Check fifteen first.

## 12. References

- [LeetCode 412 — Fizz Buzz](https://leetcode.com/problems/fizz-buzz/description/)
