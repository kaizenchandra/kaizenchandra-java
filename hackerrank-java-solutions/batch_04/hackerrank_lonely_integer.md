# Problem 77: Lonely Integer

## 1. Problem overview

| Attribute | Details |
|---|---|
| Problem number | 77 |
| Platform | HackerRank |
| Problem title | Lonely Integer |
| Difficulty | Easy |
| Category | Bit manipulation |
| Primary pattern | XOR cancellation |
| Secondary patterns | Parity and commutativity |
| Data structures | One int accumulator |
| Programming language | Java |
| Java compatibility | Java 17 target. Executed locally on Java 8, 17, and 21. |
| Optimal time complexity | O(n) |
| Auxiliary space complexity | O(1) |
| Problem URL | [Official HackerRank challenge](https://www.hackerrank.com/challenges/lonely-integer/problem) |
| Verification status | Verified |

## 2. Problem statement

Every value appears twice except one, which appears once. Return the value without a partner.

## 3. Constraints

- 1 ≤ n < 100.
- n is odd and the unique value is guaranteed.
- 0 ≤ a[i] ≤ 100.

XOR makes equal pairs cancel with no sorting or auxiliary frequency table.

## 4. Input and output format

### Input format

Read n and a line of n integers.

### Output format

Return the single unpaired int.

### Function signature

```java
public static int lonelyinteger(List<Integer> a)
```

### Sample input

The first official sample is shown below.

```text
1
1
```

### Sample output

```text
1
```

### Sample explanation

The first sample has only one entry, so the answer is 1.

## 5. Interview explanation

I first distinguish an exactly-once value from a value that is merely rare. The contract guarantees one singleton and pairs everywhere else, so I can rely on XOR cancellation. XOR is associative and commutative, zero is its identity, and a value XOR itself is zero. That means I can XOR the entire input in any order. Every pair disappears and the remaining accumulator is the singleton. I initialize to zero so the same code works when the answer is zero or the array has a single element. This uses one pass and a single integer of state, with no assumptions about input order. Two matching values can be anywhere in the list, so there is no need to arrange them before the scan.

## 6. Algorithmic intuition and pattern recognition

XOR retains the parity of each bit. A pairing guarantee converts parity into an exact answer.

## 7. Approach 1 — Brute-force solution

### Intuition

For every occurrence, count its matching entries.

### Algorithm

1. Choose a value.
2. Count equal values in the entire list.
3. Return the value with count one.

### Pseudocode

```text
for v in a:
    if count(a,v)==1: return v
```

### Complexity

- Time O(n²).
- Auxiliary space O(1).

### Limitations

Many comparisons count the same paired values repeatedly.

## 8. Approach 2 — Improved solution

A frequency table over 0..100 also takes linear time and constant space under the fixed bound. XOR avoids allocating the table and works without this bound.

## 9. Approach 3 — Optimal solution

### 9.1 Core insight

Each paired value contributes x XOR x = 0.

### 9.2 Algorithm

1. Initialize the answer to zero.
2. XOR every item into the accumulator.
3. Return the accumulator.

### 9.3 Data structure selection

One primitive int is enough.

### 9.4 Pseudocode

```text
unique = 0
for v in a: unique ^= v
return unique
```

### 9.5 Algorithm visualization

The problem-specific trace in section 12 shows the state transitions.

## 10. Optimal Java code solution

Replace the supplied Result class and keep the driver. Put any imports above the class. 

```java
import java.util.List;

class Result {
    public static int lonelyinteger(List<Integer> a) {
        int unique = 0;
        for (int value : a) {
            unique ^= value;
        }
        return unique;
    }
}
```

## 11. Code walkthrough

Enhanced iteration traverses the input list once and the method never modifies it.

## 12. Detailed dry run

### Input

```text
5
6 0 2 6 2
```

### Initial state

Accumulator starts at 000.

### Step-by-step execution

| Value | Bits | After XOR |
|---|---|---|
| 6 | 110 | 110 |
| 0 | 000 | 110 |
| 2 | 010 | 100 |
| 6 | 110 | 010 |
| 2 | 010 | 000 |

### Final output

```text
0
```

## 13. Proof of correctness

After each step the accumulator is the XOR of the processed prefix. Associativity and commutativity let the completed expression be grouped by equal values. Each pair evaluates to zero, leaving the singleton under the identity law 0 XOR x=x. Thus the final value is exactly the required element.

## 14. Time and space complexity analysis

n is the input size.

### Time complexity

Each element costs one constant-width XOR and must be considered in the worst case.

### Space complexity

Only one accumulator and fixed iteration state are needed.

### Approach comparison

| Approach | Time | Auxiliary space | Advantages | Limitations |
|---|---|---|---|---|
| Baseline | O(n²) | O(1) | Direct correctness reference | Many comparisons count the same paired values repeatedly. |
| Direct frequency table | O(n+U) | O(U) | Retains every frequency | Relies on a bounded domain |
| Recommended | O(n) | O(1) | Each paired value contributes x XOR x = 0. | Uses the verified input contract |

## 15. Edge cases and boundary conditions

- A singleton is returned unchanged.
- Zero can be the unique value.
- Paired values need not be adjacent.

## 16. Test cases and expected results

Slashes in test inputs and outputs separate lines. Additional expected results were independently derived and then compared through the Java driver.

| Test | Input | Expected output | Purpose | Verification |
|---|---|---|---|---|
| TC01 | `1 / 1` | `1` | Official sample 1 | TESTED |
| TC02 | `3 / 1 1 2` | `2` | Official sample 2 | TESTED |
| TC03 | `5 / 0 0 1 2 1` | `2` | Official sample 3 | TESTED |
| TC04 | `5 / 6 0 2 6 2` | `0` | Zero is unique | TESTED |
| TC05 | `3 / 99 100 99` | `100` | Bound value unpaired | TESTED |
| TC06 | `7 / 7 9 4 2 9 4 2` | `7` | Nonadjacent pairs | TESTED |

## 17. Common mistakes and interview pitfalls

- Use XOR rather than OR.
- Avoid summing duplicates to cancel them.
- Do not assume a zero accumulator indicates failure.

## 18. Interview follow-up questions and answers

- What if each repeated value occurs three times? Count per-bit occurrences modulo three.
- What if two values appear once? Split the inputs using a set bit in their combined XOR.
- Can this stream? Yes, update the same accumulator.

## 19. Key takeaways and revision notes

Equal pairs cancel independently of order. Time O(n), extra space O(1).

## 20. References and validation status

- Specification **VERIFIED**. The canonical challenge page supplies the problem statement, difficulty, constraints, examples, and Java starter. [Official HackerRank challenge](https://www.hackerrank.com/challenges/lonely-integer/problem).
- Compilation **COMPILED**. JDK 17 compiled Java 8 and Java 17 builds, which ran locally on Java 8, 17, and 21.
- Samples and additional cases **TESTED**. 3 official sample sets, 3 additional cases, the dry run, and 0 separate stress cases passed.
- Differential testing **DIFFERENTIAL_TESTED**. 100 generated comparisons passed with seed 1729. Reference method — Tally occurrences and select the sole singleton.
- HackerRank submission **UNVERIFIED**. No submission was made.
