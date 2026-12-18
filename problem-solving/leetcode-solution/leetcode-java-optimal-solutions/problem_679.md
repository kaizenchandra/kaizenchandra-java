# LeetCode 679 — 24 Game

## 1. Problem Statement

Use each of the four given numbers once in a binary arithmetic expression made with addition, subtraction, multiplication, real division, and parentheses. Decide whether the expression can evaluate to 24. Concatenation and unary operators are forbidden, as is division by zero. The input is unchanged.

### Problem Information

| Attribute | Details |
| --- | --- |
| LeetCode Number | 679 |
| Difficulty | Hard |
| Primary Pattern | Backtracking |
| Supporting Patterns | Expression trees, exact rational arithmetic |
| Data Structures | Primitive arrays by recursion depth |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/24-game/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| [2,3,2,2] | true | Multiplying all four gives 24. |
| [1,2,1,2] | false | No expression under the required rules reaches 24. |

### Constraints

- There are exactly four cards, each an integer from 1 to 9.
- The tiny search space allows full expression coverage with exact rational arithmetic.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

Each valid expression is a binary tree. Reducing two operands to one new operand mimics evaluating a pair of sibling subtrees. Repeat until only one value is left.

### 2.2 Pattern Recognition

Parentheses allow arbitrary evaluation structures and the operand count is fixed at four. Look for a search state that captures intermediate results along with the yet-unused operands.

### 2.3 Optimal Strategy

Store signed rational numerators and denominators. For every unordered pair try product, sum, both subtraction orders, and either valid division order. Put the new value first in the next scratch row along with the untouched values. Recurse until one value remains and compare to 24 with exact multiplication.

### 2.4 Why This Approach?

Pair reduction covers every expression tree without separately generating permutations and parentheses. Commutative operations need one order, and exact fractions avoid tolerance selection.

## 3. Interview Explanation

I would treat each expression as a tree of binary operations. At any point I have a multiset of values that already represent disjoint groups of cards. I choose two of those values, combine them with one legal operation, and put the result back with the remaining values. Trying all pairs covers all possible parenthesizations. I only need one order for addition and multiplication, but I try both orders for subtraction and division. I store intermediate results as fractions and skip division when the divisor's numerator is zero. This makes the final test exact. When there is only one value, I check whether its numerator equals twenty-four times its denominator. The search has a small fixed bound because the problem always supplies four cards.

## 4. Step-by-Step Algorithm

1. Set the size-four row to the card values with denominators one.
2. At size one, compare the numerator with 24 times its denominator.
3. For each unordered pair of positions, copy the other fractions into positions 1 onward of the smaller row.
4. Try the six legal operation orders, skipping zero divisors. Put each computed fraction into position zero and recurse on the smaller row.
5. Return true immediately on a success or false after all pairs and operations fail.

## 5. Optimal Java Solution

```java
class Solution {
    public boolean judgePoint24(int[] cards) {
        int count = cards.length;
        long[][] numerators = new long[count + 1][count];
        long[][] denominators = new long[count + 1][count];
        for (int i = 0; i < count; i++) {
            numerators[count][i] = cards[i];
            denominators[count][i] = 1;
        }
        return canReach(count, numerators, denominators);
    }

    private boolean canReach(int size, long[][] numerators, long[][] denominators) {
        if (size == 1) {
            return numerators[1][0] == 24 * denominators[1][0];
        }
        for (int i = 0; i < size; i++) {
            for (int j = i + 1; j < size; j++) {
                int next = 1;
                for (int index = 0; index < size; index++) {
                    if (index != i && index != j) {
                        numerators[size - 1][next] = numerators[size][index];
                        denominators[size - 1][next++] = denominators[size][index];
                    }
                }
                long a = numerators[size][i];
                long b = denominators[size][i];
                long c = numerators[size][j];
                long d = denominators[size][j];
                long first = a * d;
                long second = c * b;
                long denominator = b * d;
                if (tryValue(size - 1, a * c, denominator, numerators, denominators)
                        || tryValue(size - 1, first + second, denominator, numerators, denominators)
                        || tryValue(size - 1, first - second, denominator, numerators, denominators)
                        || tryValue(size - 1, second - first, denominator, numerators, denominators)
                        || (c != 0 && tryValue(size - 1, a * d, b * c, numerators, denominators))
                        || (a != 0 && tryValue(size - 1, c * b, d * a, numerators, denominators))) {
                    return true;
                }
            }
        }
        return false;
    }

    private boolean tryValue(int size, long numerator, long denominator,
                             long[][] numerators, long[][] denominators) {
        numerators[size][0] = numerator;
        denominators[size][0] = denominator;
        return canReach(size, numerators, denominators);
    }
}
```

### Code Explanation

Each recursive call writes only shorter rows, so the current operands stay intact. There is no need to normalize fractions because equality is exact and denominators stay nonzero. At a k-card subexpression, each numerator and denominator has magnitude at most 2^(k−1)·9^k by induction on the expression tree.

## 6. Detailed Dry Run

### 6.1 Input

cards = [2,3,2,2].

### 6.2 Initial State

The four fractions are [2/1,3/1,2/1,2/1].

```mermaid
flowchart TD
    A["2, 3, 2, 2"] -->|multiply 2 and 3| B["6, 2, 2"]
    B -->|multiply 6 and 2| C["12, 2"]
    C -->|multiply 12 and 2| D["24"]
```

### 6.3 Execution Trace

| Operands | First pair | Operation | Next row |
| --- | --- | --- | --- |
| [2/1,3/1,2/1,2/1] | 2/1 and 3/1 | Multiply | [6/1,2/1,2/1] |
| [6/1,2/1,2/1] | 6/1 and 2/1 | Multiply | [12/1,2/1] |
| [12/1,2/1] | 12/1 and 2/1 | Multiply | [24/1] |
| [24/1] | None | Compare 24 with 24×1 | true |

### 6.4 Final State and Output

The very first branch succeeds. Every unwinding call returns true without trying its other choices.

## 7. Correctness Reasoning

Initially each fraction represents one distinct card. A reduction combines two disjoint card sets using a permitted binary operation and preserves the rest, so a winning leaf gives a valid expression using all cards. Conversely, a valid expression tree can be evaluated bottom-up by choosing pairs of completed sibling subexpressions. Each such choice appears in the pair enumeration with its correct operator order, and the zero-division check excludes only invalid expressions. Therefore any valid tree reaching 24 appears in the search. Exact fraction arithmetic establishes the terminal comparison without rounding.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Fraction needed | [3,3,8,8] | true | 8/(3−8/3) = 24. |
| No solution | [1,2,1,2] | false | Search exhausts valid reductions. |
| All equal | [6,6,6,6] | true | Four additions reach the target, with three operations. |
| Zero divisor branch | [1,1,1,1] | false | Subtraction creates zeros that cannot be divisors. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Look for a tiny input size, binary operators, and unrestricted parenthesization.

### 9.2 Problem-Solving Mental Model

Reduce a valid partial expression to its value. Track operands by position so equal cards remain distinct leaves.

### 9.3 Key Insight to Remember

Each reduction is an internal node in a complete expression tree.

### 9.4 Common Mistakes and Pitfalls

Explore both orders for division and subtraction, skip exact zero divisors, and keep numerator and denominator paired during state changes.

### 9.5 Interviewer Expectations

Prove search completeness via expression trees and justify the arithmetic representation within the fixed bounds.

### 9.6 Pattern Transfer

Merge-based backtracking applies to other small expression synthesis tasks where all operands are used once.

### 9.7 Memory Hook

Choose a pair, reduce it exactly, and repeat.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**O(1) under the four-card contract.** A size-m state has at most 6·binom(m,2) children. With four cards the maximum number of leaves is 36×18×6 = 3888.

### 10.2 Space Complexity

**O(1) under the four-card contract auxiliary.** Two scratch tables hold a row per depth and the recursion has depth at most four. The same layout uses O(n²) slots for n operands. **O(1) output.** Return whether 24 is attainable.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
| --- | --- | --- |
| Time Complexity | O(1) under the four-card contract | A size-m state has at most 6·binom(m,2) children. With four cards the maximum number of leaves is 36×18×6 = 3888. |
| Auxiliary Space | O(1) under the four-card contract | Two scratch tables hold a row per depth and the recursion has depth at most four. The same layout uses O(n²) slots for n operands. |
| Output Space | O(1) | Return whether 24 is attainable. |

## 11. Quick Revision Notes

- Pattern: pair-reduction backtracking.
- Each state partitions the original cards into disjoint expression values.
- Keep both noncommutative orders and test the final rational exactly.
- O(1) under the four-card contract time, O(1) under the four-card contract auxiliary space.
- Choose a pair, reduce it exactly, and repeat.

## 12. References

- [LeetCode 679 — 24 Game](https://leetcode.com/problems/24-game/description/)
