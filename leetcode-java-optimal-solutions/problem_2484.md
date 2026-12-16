# LeetCode 2484 — Count Palindromic Subsequences

## 1. Problem Statement

Count index subsequences of exactly five digits from s that read the same in either direction. Different index choices are counted separately even if they produce identical text. Return the result modulo 1,000,000,007.

### Problem Information

| Attribute | Details |
| --- | --- |
| LeetCode Number | 2484 |
| Difficulty | Hard |
| Primary Pattern | Dynamic Programming |
| Supporting Patterns | Ordered pairs, rolling prefix and suffix counts |
| Data Structures | Primitive digit and pair counts |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/count-palindromic-subsequences/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| "103301" | 2 | The two middle occurrences of 3 give different index choices for "10301". |
| "0000000" | 21 | Choosing any five of the seven positions forms a palindrome. |

### Constraints

- 1 ≤ s.length ≤ 10,000 and every character is a digit from 0 through 9.
- A digit-pair count is at most binom(10000,2) and fits int. Products and accumulated contributions use long.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

Every length-five palindrome has a center and a pair on each side. If the left pair is (a,b), the right pair must be (b,a). The center's value does not restrict either pair.

### 2.2 Pattern Recognition

The length is fixed and odd, the alphabet has size ten, and order matters for subsequences. Count ordered pairs by digit values on each side of a moving center.

### 2.3 Optimal Strategy

Build right-side singleton and pair counts for the full text. At each possible center, remove that digit from the right counts, multiply all mirrored left and right pair counts, then add the center to the left counts. Maintain pairs incrementally using singleton frequencies.

### 2.4 Why This Approach?

The moving split updates pairs with only one changing index per side. The 100 ordered pair combinations replace enumerating four other positions.

## 3. Interview Explanation

I would split any length-five palindrome by its middle index. The two positions to its left form an ordered digit pair, and the two positions to its right must form the reversed pair. I keep singleton and ordered-pair counts on both sides of a moving center. When I reach a center, I first remove it from the right side. Since it was the earliest index there, the pairs it belonged to all used it as the first digit. I multiply the left pair count by the reversed right pair count for every digit combination. Then I add the center to the left side, where it is the second digit of any newly created pair. The digit alphabet is fixed, giving linear time in the string length and constant space.

## 4. Step-by-Step Algorithm

1. Return zero for strings shorter than five.
2. Build right digit and ordered-pair counts left to right, adding existing first-digit frequencies to pairs ending at each new digit.
3. For each center, decrement its right singleton count and remove all right pairs starting at that center.
4. Sum products of left pair (a,b) with right pair (b,a), accumulating modulo MOD.
5. Add pairs that end with the center to the left table, then increment its left singleton count.

## 5. Optimal Java Solution

```java
class Solution {
    private static final int DIGITS = 10;
    private static final long MOD = 1_000_000_007L;

    public int countPalindromes(String s) {
        if (s.length() < 5) {
            return 0;
        }
        int[] leftCount = new int[DIGITS];
        int[] rightCount = new int[DIGITS];
        int[] leftPair = new int[DIGITS * DIGITS];
        int[] rightPair = new int[DIGITS * DIGITS];
        for (int i = 0; i < s.length(); i++) {
            int digit = s.charAt(i) - '0';
            for (int first = 0; first < DIGITS; first++) {
                rightPair[first * DIGITS + digit] += rightCount[first];
            }
            rightCount[digit]++;
        }

        long answer = 0;
        for (int i = 0; i < s.length(); i++) {
            int digit = s.charAt(i) - '0';
            rightCount[digit]--;
            for (int second = 0; second < DIGITS; second++) {
                rightPair[digit * DIGITS + second] -= rightCount[second];
            }
            for (int a = 0; a < DIGITS; a++) {
                for (int b = 0; b < DIGITS; b++) {
                    answer += (long) leftPair[a * DIGITS + b] * rightPair[b * DIGITS + a];
                }
            }
            answer %= MOD;
            for (int first = 0; first < DIGITS; first++) {
                leftPair[first * DIGITS + digit] += leftCount[first];
            }
            leftCount[digit]++;
        }
        return (int) answer;
    }
}
```

### Code Explanation

The pair key is firstDigit*10+secondDigit. Updating right singletons before removing pairs prevents matching the center with itself. Updating left singleton count after adding pairs has the same effect on the left.

## 6. Detailed Dry Run

### 6.1 Input

s = "103301".

### 6.2 Initial State

The left tables are empty. The right tables contain counts for all six positions.

### 6.3 Execution Trace

| Center index and digit | Left positions | Right positions | Matching pair product | Running total |
| --- | --- | --- | --- | --- |
| 0 and 1 | Empty | 1..5 | None | 0 |
| 1 and 0 | 0 | 2..5 | None | 0 |
| 2 and 3 | 0..1 | 3..5 | left 10 × right 01 = 1 | 1 |
| 3 and 3 | 0..2 | 4..5 | left 10 × right 01 = 1 | 2 |
| 4 and 0 | 0..3 | 5 | None | 2 |
| 5 and 1 | 0..4 | Empty | None | 2 |

### 6.4 Final State and Output

Return 2. The only two choices differ in the middle index.

## 7. Correctness Reasoning

Pair counts represent ordered pairs of distinct increasing indices within each side. Removing the first index affects only pairs where it was first, one for each remaining index of the corresponding second digit. Appending a new last index adds only pairs where it is second, one per matching earlier first digit. Thus the counts at each center describe exactly the indices strictly before and after that center. Choosing one left pair and one reversed right pair yields precisely one valid palindrome for the center, and every length-five palindrome determines one such choice and one unique center. Summing their products counts all subsequences exactly once.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Too short | "1234" | 0 | Cannot choose five positions. |
| One matching pattern | "01210" | 1 | All five positions are required. |
| Same digits | "0000000" | 21 | Separate index combinations count. |
| Mirrored pair order | "9999900000" | 2 | Only the all-nine and all-zero subsequences qualify. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Look for constant odd subsequence length and a small alphabet that allows tracking combinations of a few digits.

### 9.2 Problem-Solving Mental Model

Fix the middle index to separate left and right choices, then ask which signatures must match after reversal.

### 9.3 Key Insight to Remember

The palindrome count for a center is an inner product of left pair counts with reversed right pair counts.

### 9.4 Common Mistakes and Pitfalls

Use strictly separated sides and reverse the right pair order. Cast to long before multiplying counts.

### 9.5 Interviewer Expectations

Prove the rolling pair updates and clarify why equal digit strings can count several times.

### 9.6 Pattern Transfer

For longer fixed odd palindromes, a similar center decomposition matches reversed longer tuples, with a larger tuple-state space.

### 9.7 Memory Hook

Every center joins a pair to its reverse.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**Θ(nD²).** For n digits and D=10, each center removes and adds O(D) pairs and combines up to D² mirrored digit patterns.

### 10.2 Space Complexity

**O(D²) auxiliary.** Two pair tables and two digit-frequency arrays are kept for the moving center. **O(1) output.** Return the number of length-five palindromic subsequences modulo 1,000,000,007.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
| --- | --- | --- |
| Time Complexity | Θ(nD²) | For n digits and D=10, each center removes and adds O(D) pairs and combines up to D² mirrored digit patterns. |
| Auxiliary Space | O(D²) | Two pair tables and two digit-frequency arrays are kept for the moving center. |
| Output Space | O(1) | Return the number of length-five palindromic subsequences modulo 1,000,000,007. |

## 11. Quick Revision Notes

- Pattern: rolling prefix/suffix ordered pairs.
- Remove the center from the right before multiplying counts.
- Add the center to the left after counting its palindromes.
- Θ(nD²) time, O(D²) auxiliary space.
- Every center joins a pair to its reverse.

## 12. References

- [LeetCode 2484 — Count Palindromic Subsequences](https://leetcode.com/problems/count-palindromic-subsequences/description/)
