# Problem 173: AND xor OR

## 1. Problem overview

| Attribute | Details |
|---|---|
| Problem number | 173 |
| Platform | HackerRank |
| Problem title | AND xor OR |
| Difficulty | Hard |
| Category | Stacks |
| Primary pattern | Monotonic nearest-smaller candidates |
| Secondary patterns | Bitwise identity, interval minima |
| Data structures | Primitive increasing stack |
| Programming language | Java |
| Java compatibility | Java 17 target, tested on Java 8, 17 and 21 |
| Optimal time complexity | O(n) |
| Auxiliary space complexity | O(n) |
| Problem URL | [Official challenge](https://www.hackerrank.com/challenges/and-xor-or/problem) |
| Verification status | Verified |

## 2. Problem statement

For every contiguous interval of length at least two, let a and b be its two smallest values. Maximize the expression ((a AND b) XOR (a OR b)) AND (a XOR b). The input values are distinct.

## 3. Constraints

There are 2–1,000,000 distinct values, each 1–10⁹. Quadratic interval enumeration cannot scale. Results fit int.

## 4. Input and output format

### Input format

Read n then a line of n distinct integers.

### Output format

Return the greatest value of the expression.

### Function signature

```java
public static int andXorOr(List<Integer> a)
```

### Sample input

Official sample.

```text
5
9 6 3 5 2
```

### Sample output

```text
15
```

### Sample explanation

For [9,6,3,5,2], the pair 9 and 6 from the first two positions yields 15. No other eligible interval's two smallest values give a larger XOR.

## 5. Interview explanation

I simplify the expression first. Bit by bit, the XOR of AND and OR is exactly XOR, so the final AND just returns a xor b. Then I ask which pairs can be the two minima of an interval. Between their positions, every value has to exceed the larger of the two. That makes the smaller endpoint the first smaller neighbor on the appropriate side of the larger endpoint. I scan with an increasing stack. When a new value pops larger entries, it is their next smaller value on the right; if a smaller top survives, it's the nearest smaller on the left of the new item. I evaluate each such pair. Every index is pushed once and popped at most once, so the large input stays linear.

## 6. Algorithmic intuition and pattern recognition

After simplifying the operation, the hard part is eligibility of a pair. The interval between the endpoints contains no value below the larger endpoint, which gives a nearest-smaller characterization.

## 7. Approach 1 — Brute-force solution

### Intuition

Enumerate every interval and maintain its two minima during extension.

### Algorithm

1. Choose an interval start.
2. Extend it one element at a time and update the two smallest values.
3. Evaluate the expression for each interval of length at least two.

### Pseudocode

```text
for each left:
    for each right at or after left:
        update two minima
        if interval length >= 2: maximize their xor
```

### Complexity

Time O(n²). Auxiliary space O(1).

### Limitations

Maintaining minima avoids rescanning each interval but still processes all quadratic boundary pairs.

## 8. Approach 2 — Improved solution

Compute nearest smaller neighbors in two stack passes, then compare XORs against both neighbors.

Time O(n). Auxiliary space O(n). This gives the same candidate pairs. One pass evaluates right-neighbor edges on pops and left-neighbor edges at the surviving top.

## 9. Approach 3 — Optimal solution

### 9.1 Core insight

A valid pair is the larger value and its nearest smaller neighbor on one side. The increasing stack visits all such candidates.

### 9.2 Algorithm

1. Scan values from left to right.
2. Consider XOR with the stack top and pop it if it is larger than the current value.
3. Stop when the stack is empty or the considered top is smaller.
4. Push the current value.

### 9.3 Data structure selection

The primitive stack holds values in increasing order, representing unresolved next-smaller relationships and the visible previous-smaller chain.

### 9.4 Pseudocode

```text
for value:
    while stack not empty:
        best = max(best, top XOR value)
        if top < value: break
        pop
    push value
return best
```

### 9.5 Algorithm visualization

Section 12 traces the larger values popped and the one smaller value retained.

## 10. Optimal Java code solution

Replace the supplied `Result` class with the class below. Put its imports with the starter imports and retain the supplied driver.

```java
import java.util.*;

class Result {
    public static int andXorOr(List<Integer> a) {
        int[] stack = new int[a.size()];
        int size = 0;
        int best = 0;
        for (int value : a) {
            while (size > 0) {
                int previous = stack[size - 1];
                best = Math.max(best, previous ^ value);
                if (previous < value) {
                    break;
                }
                size--;
            }
            stack[size++] = value;
        }
        return best;
    }
}
```

## 11. Code walkthrough

- Compute the XOR before popping, so each discovered neighbor pair is included.
- Distinct values allow a simple strictly-smaller stopping test.
- The array stack avoids boxing up to a million values.

## 12. Detailed dry run

### Input

```text
5
8 3 6 5 9
```

### Initial state

The stack is empty and the best XOR is zero.

### Step-by-step execution

| Step | Current element/state | Operation | Updated state | Result |
|---:|---|---|---|---|
| 1 | 8 then 3 | Push 8, then compare 8 xor 3=11 and pop | [3] | 11 |
| 2 | 6 | Compare 3 xor 6=5 and keep smaller top | [3,6] | 11 |
| 3 | 5 | Compare 6 xor 5=3 and pop, then compare 3 xor 5=6 | [3,5] | 11 |
| 4 | 9 | Compare 5 xor 9=12 and keep top | [3,5,9] | 12 |

### Final output

```text
12
```

## 13. Proof of correctness

At each bit, AND xor OR is one exactly when the operands differ, so the full expression is a xor b. If the two minima of an interval occur at positions p and q, all values between them exceed the larger minimum. Therefore the smaller minimum is the nearest value smaller than the larger on that side. Conversely that nearest-smaller relationship yields an interval between the two positions where they are the two minima. The monotone stack pops an element when the first smaller value to its right arrives. After those pops, the top, if present, is the current value's nearest smaller to the left: any removed earlier candidate was dominated by a later smaller value. All and only eligible pair types are considered, so maximizing their XORs is correct.

## 14. Time and space complexity analysis

### Time complexity

Each of n values is pushed once, each can be popped once, and each scan has at most one nonpopping comparison. Total O(n).

### Space complexity

The primitive stack can contain all n values, so auxiliary space is O(n).

### Approach comparison

| Approach | Time | Auxiliary space | Trade-off |
|---|---|---|---|
| Baseline | O(n²) | O(1) | Exact interval oracle |
| Two directional nearest-smaller passes | O(n) | O(n) | Useful when both neighbor arrays are needed |
| Recommended | O(n) | O(n) | Visits only linearly many eligible pairs |

## 15. Edge cases and boundary conditions

- With two values there is exactly one XOR candidate.
- An increasing array only compares adjacent values.
- A decreasing run repeatedly pops the preceding larger value.

## 16. Test cases and expected results

The fixtures below ran locally on all three Java runtimes. Input and output cells preserve line order.

| Test case | Input | Expected output | Purpose | Verification |
|---|---|---|---|---|
| TC01 | 5<br>9 6 3 5 2 | 15 | Official sample | TESTED |
| TC02 | 2<br>8 9 | 1 | Minimum length | TESTED |
| TC03 | 4<br>1 2 3 4 | 7 | Increasing values | TESTED |
| TC04 | 4<br>9 8 7 6 | 15 | Decreasing values | TESTED |
| TC05 | 5<br>8 3 6 5 9 | 12 | Detailed dry run | TESTED |
| TC06 | Million-element increasing stack (generated) | 1048575 | Million-element increasing stack | TESTED |

## 17. Common mistakes and interview pitfalls

- Maximizing XOR over arbitrary pairs ignores the two-minima restriction.
- Popping before evaluation drops nearest-smaller pairs.
- Scanning both ends of every interval misses the linear candidate reduction.

## 18. Interview follow-up questions and answers

- **Can the solution return a maximizing interval?** Store indices in the stack and retain the two relevant endpoints when the best improves.
- **What happens with duplicate values?** The distinctness proof relies on strict comparisons. Ties need a carefully specified eligibility convention.
- **Could you similarly get two maxima?** Reverse the stack ordering and use nearest greater neighbors.

## 19. Key takeaways and revision notes

Reduce the expression to XOR and prove interval eligibility through nearest-smaller relationships.

- Time O(n).
- Auxiliary space O(n).

## 20. References and validation status

- Official specification and Java starter. [HackerRank — AND xor OR](https://www.hackerrank.com/challenges/and-xor-or/problem)
- **VERIFIED**. The public statement and Java submission contract agree for the implemented behavior.
- **COMPILED**. JDK 17 compiled the code in Java 8 and Java 17 release modes.
- **TESTED**. 1 official sample or worked-example fixture(s), 3 additional fixture(s), the dry run and 1 stress or numeric-width fixture(s) passed on each of Java 8, 17 and 21.
- **DIFFERENTIAL_TESTED**. 100 generated comparisons passed on each JVM with seed 1729. The reference used enumeration of every interval with explicit two-minimum tracking and the original bit expression.
- HackerRank acceptance **UNVERIFIED**. No platform submission was made.
