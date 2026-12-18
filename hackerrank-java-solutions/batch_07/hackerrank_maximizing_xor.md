# Problem 174: Maximizing XOR

## 1. Problem overview

| Attribute | Details |
|---|---|
| Problem number | 174 |
| Platform | HackerRank |
| Problem title | Maximizing XOR |
| Difficulty | Easy |
| Category | Bit manipulation |
| Primary pattern | Highest differing endpoint bit |
| Secondary patterns | Bit-mask construction, attainable upper bound |
| Data structures | Scalar int mask |
| Programming language | Java |
| Java compatibility | Java 17 target, tested on Java 8, 17 and 21 |
| Optimal time complexity | O(1) |
| Auxiliary space complexity | O(1) |
| Problem URL | [Official challenge](https://www.hackerrank.com/challenges/maximizing-xor/problem) |
| Verification status | Verified |

## 2. Problem statement

Choose integers l≤a≤b≤r and return the greatest possible XOR of a and b. The two chosen integers may be equal.

## 3. Constraints

The public HTML renders the bound as 1≤l≤r≤10³. Java int suffices. The solution uses fixed-width bit operations and handles l=r.

## 4. Input and output format

### Input format

Read l and r on separate lines.

### Output format

Return the maximum possible XOR as int.

### Function signature

```java
public static int maximizingXor(int l, int r)
```

### Sample input

Official sample.

```text
10
15
```

### Sample output

```text
7
```

### Sample explanation

For [10,15], the values 10 and 13 differ in all three low bits, giving XOR 7.

## 5. Interview explanation

The endpoints tell me the first bit that can vary. Any number in the interval shares the high prefix that l and r have above their highest differing bit, so no candidate XOR can have a one above that bit. The largest possible value is therefore a mask with ones from that bit down to zero. I still need to show that the bound is achievable. At the boundary where the differing bit flips, choose the last number before the boundary and the first one after it. Both are in range. One has the low bits all ones and the other all zeros, and their differing boundary bit also contributes one. Thus I can construct the answer directly from the highest set bit of l xor r.

## 6. Algorithmic intuition and pattern recognition

At the relevant binary boundary, consecutive numbers can differ in many bits. Their XOR attains the entire varying suffix mask.

## 7. Approach 1 — Brute-force solution

### Intuition

Try all pairs in the inclusive interval.

### Algorithm

1. Visit each choice for a.
2. Visit every b≥a up to r.
3. Maximize their XOR.

### Pseudocode

```text
for a=l..r:
    for b=a..r: best=max(best,a XOR b)
```

### Complexity

Time O(w²). Auxiliary space O(1).

### Limitations

With width w, pair enumeration is quadratic. It is okay at tiny widths but avoids no repeated bit work.

## 8. Approach 2 — Improved solution

Shift l xor r down one bit at a time and build an all-ones mask of the same length.

Time O(log(r+1)). Auxiliary space O(1). This makes the bit length explicit. highestOneBit identifies the required place directly with Java's fixed width.

## 9. Approach 3 — Optimal solution

### 9.1 Core insight

The greatest possible XOR and an attainable XOR are both the all-ones suffix ending at the top differing bit.

### 9.2 Algorithm

1. Compute l xor r and isolate its highest one-bit.
2. Return zero if no bit differs.
3. Otherwise OR that bit with all lower bits set.

### 9.3 Data structure selection

The highest one-bit is a power of two; subtracting one gives the lower all-ones mask.

### 9.4 Pseudocode

```text
highest = highestOneBit(l XOR r)
return 0 if highest==0 else highest OR (highest-1)
```

### 9.5 Algorithm visualization

Section 12 traces the boundary pair that realizes the upper-bit mask.

## 10. Optimal Java code solution

Replace the supplied `Result` class with the class below. Put its imports with the starter imports and retain the supplied driver.

```java
class Result {
    public static int maximizingXor(int l, int r) {
        int highest = Integer.highestOneBit(l ^ r);
        return highest == 0 ? 0 : highest | (highest - 1);
    }
}
```

## 11. Code walkthrough

- Using l xor r ignores their shared prefix automatically.
- The zero case prevents highest−1 from becoming -1.
- OR combines the highest varying bit and every bit below it.

## 12. Detailed dry run

### Input

```text
20
26
```

### Initial state

20 is 10100 and 26 is 11010, with XOR 01110.

### Step-by-step execution

| Step | Current element/state | Operation | Updated state | Result |
|---:|---|---|---|---|
| 1 | Highest varying bit | Isolate 01000 | highest=8 | Bits above it fixed |
| 2 | Lower mask | highest−1 gives 00111 | Combine with 01000 | 01111 |
| 3 | Witness | 23 (10111) xor 24 (11000) | Both inside [20,26] | 15 |

### Final output

```text
15
```

## 13. Proof of correctness

Let p be the highest bit where unequal endpoints differ. All numbers in the range share the prefix above p, since l and r lie in the same binary block at that width. Every XOR is therefore at most 2^(p+1)−1. The boundary between the two halves of the block lies strictly above l and at or below r. The last integer in the first half and the first in the second both lie in range. Their p bits differ, and all p lower bits differ as ones versus zeros. Thus they attain the upper bound. Equal endpoints force XOR zero, matching the separate branch.

## 14. Time and space complexity analysis

### Time complexity

The implementation performs a bounded fixed-width highestOneBit calculation and constant scalar work, O(1).

### Space complexity

Only scalar integers are stored, O(1).

### Approach comparison

| Approach | Time | Auxiliary space | Trade-off |
|---|---|---|---|
| Baseline | O(w²) | O(1) | Direct correctness oracle |
| Shift and fill low bits | O(log(r+1)) | O(1) | Portable simple bit loop |
| Recommended | O(1) | O(1) | Proves and constructs a tight bitwise upper bound |

## 15. Edge cases and boundary conditions

- l=r gives zero.
- Adjacent integers across a power-of-two boundary can give a large XOR.
- A shared high prefix has no effect on the answer.

## 16. Test cases and expected results

The fixtures below ran locally on all three Java runtimes. Input and output cells preserve line order.

| Test case | Input | Expected output | Purpose | Verification |
|---|---|---|---|---|
| TC01 | 10<br>15 | 7 | Official sample | TESTED |
| TC02 | 11<br>100 | 127 | Official sample | TESTED |
| TC03 | 7<br>7 | 0 | Singleton interval | TESTED |
| TC04 | 7<br>8 | 15 | Cross power of two | TESTED |
| TC05 | 24<br>27 | 3 | Common higher bits | TESTED |
| TC06 | 20<br>26 | 15 | Detailed dry run | TESTED |
| TC07 | Published full interval (generated) | 1023 | Published full interval | TESTED |

## 17. Common mistakes and interview pitfalls

- Assuming l xor r always reaches the maximum can leave lower bits unset.
- Using the highest bit of r instead of l xor r ignores shared high bits.
- Forgetting equal endpoints makes a minus-one mask invalid.

## 18. Interview follow-up questions and answers

- **Can you return witness values?** Use the consecutive pair directly on either side of the highest differing-bit boundary.
- **What changes for long bounds?** Use Long.highestOneBit and long masks.
- **Would the same mask work for noncontiguous allowed numbers?** It remains an upper bound but the attaining pair may be absent.

## 19. Key takeaways and revision notes

Use the entire varying bit suffix, and prove it can be reached by a consecutive boundary pair.

- Time O(1).
- Auxiliary space O(1).

## 20. References and validation status

- Official specification and Java starter. [HackerRank — Maximizing XOR](https://www.hackerrank.com/challenges/maximizing-xor/problem)
- **VERIFIED**. The public statement and Java submission contract agree for the implemented behavior.
- **COMPILED**. JDK 17 compiled the code in Java 8 and Java 17 release modes.
- **TESTED**. 2 official sample or worked-example fixture(s), 3 additional fixture(s), the dry run and 1 stress or numeric-width fixture(s) passed on each of Java 8, 17 and 21.
- **DIFFERENTIAL_TESTED**. 100 generated comparisons passed on each JVM with seed 1729. The reference used enumeration of all ordered endpoint pairs with a≤b.
- HackerRank acceptance **UNVERIFIED**. No platform submission was made.
