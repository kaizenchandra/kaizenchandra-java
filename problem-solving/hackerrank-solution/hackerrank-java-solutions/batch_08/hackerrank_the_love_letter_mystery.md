# Problem 182: The Love-Letter Mystery

## 1. Problem overview

| Attribute | Details |
|---|---|
| Problem number | 182 |
| Platform | HackerRank |
| Problem title | The Love-Letter Mystery |
| Difficulty | Easy |
| Category | Strings |
| Primary pattern | Independent mirrored-pair reductions |
| Secondary patterns | Two pointers, additive lower bound |
| Data structures | Gap sum and two indices |
| Programming language | Java |
| Java compatibility | Java 17 target, tested on Java 8, 17 and 21 |
| Optimal time complexity | O(n) |
| Auxiliary space complexity | O(1) |
| Problem URL | [Official challenge](https://www.hackerrank.com/challenges/the-love-letter-mystery/problem) |
| Verification status | Verified |

## 2. Problem statement

In one operation, decrease a letter by one alphabet position, without going below a. Find the fewest such operations required to make the string a palindrome.

## 3. Constraints

There are 1–10 lowercase queries of length 1–10,000. Increments are not allowed.

## 4. Input and output format

### Input format

Read q followed by q strings without spaces.

### Output format

Return one minimum operation count per query.

### Function signature

```java
public static int theLoveLetterMystery(String s)
```

### Sample input

Official sample.

```text
4
abc
abcba
abcd
cba
```

### Sample output

```text
2
0
4
2
```

### Sample explanation

abc and cba each have a gap of two between the outer letters. abcba is already symmetric. In abcd, outer gap three plus inner gap one gives four.

## 5. Interview explanation

The palindrome requirement splits into disjoint pairs of mirrored positions. For a pair, the final common letter cannot be higher than the smaller original letter, since I may only decrease characters. Choosing that smaller letter is optimal because any lower target forces extra decrements on both sides. The number of operations for a pair is therefore exactly the absolute difference of its letters. I scan the pairs from the outside inward and sum the gaps. A middle character does not constrain anything, so I leave it alone. Because each character appears in only one pair, the pairwise lower bounds can all be achieved independently. The implementation does not need to build the final palindrome and takes constant extra space. Under the length bound, even replacing every larger mirrored character by a costs no more than twenty-five times the number of pairs.

## 6. Algorithmic intuition and pattern recognition

Each operation affects one position, and each mirrored equality constraint involves a separate pair. Optimize the pairs independently.

## 7. Approach 1 — Brute-force solution

### Intuition

Enumerate palindromic targets reachable by decreasing characters, then compare costs.

### Algorithm

1. Enumerate one common letter per mirrored pair, no larger than either endpoint.
2. Build the target and count the required decrements.
3. Choose the smallest total cost.

### Pseudocode

```text
for valid mirrored target:
    minimize sum of ordinal(original)-ordinal(target)
```

### Complexity

Time O(n·26^floor(n/2)). Auxiliary space O(n).

### Limitations

Evaluating many targets is unnecessary because changing one pair cannot help another.

## 8. Approach 2 — Improved solution

Apply unit decrements one by one to the greater character in each pair.

Time O(n+K). Auxiliary space O(n) for a mutable copy. K is the number of operations. For the requested count only, subtract character values directly.

## 9. Approach 3 — Optimal solution

### 9.1 Core insight

The minimum cost for each mirrored pair is the positive distance between the original letters.

### 9.2 Algorithm

1. Start pointers at the first and last positions.
2. Add the absolute difference of their letter values.
3. Advance inward until no distinct pair remains.
4. Return the accumulated sum.

### 9.3 Data structure selection

Both the pair difference and total fit int under the verified size.

### 9.4 Pseudocode

```text
for each mirrored pair (left,right):
    changes += abs(s[left]-s[right])
return changes
```

### 9.5 Algorithm visualization

Section 12 traces two distinct pair costs and the unchanged center.

## 10. Optimal Java code solution

Replace the supplied `Result` class with the class below. Put its imports with the starter imports and retain the supplied driver.

```java
class Result {
    public static int theLoveLetterMystery(String s) {
        int changes = 0;
        for (int left = 0, right = s.length() - 1; left < right; left++, right--) {
            changes += Math.abs(s.charAt(left) - s.charAt(right));
        }
        return changes;
    }
}
```

## 11. Code walkthrough

- Subtracting character values measures alphabet steps for the contiguous lowercase range.
- Absolute difference picks the greater letter without another branch.
- The loop skips the single center character.

## 12. Detailed dry run

### Input

```text
1
azbyc
```

### Initial state

The pair endpoints are indices 0 and 4. The total is zero.

### Step-by-step execution

| Step | Current element/state | Operation | Updated state | Result |
|---:|---|---|---|---|
| 1 | a,c | Decrease c to a | Add 2 | Total 2 |
| 2 | z,y | Decrease z to y | Add 1 | Total 3 |
| 3 | Center b | Already its own mirror | Unchanged | 3 |

### Final output

```text
3
```

## 13. Proof of correctness

For a pair with ordinal values x≤y, any final shared letter t must satisfy t≤x. Its operation count is (x−t)+(y−t), minimized at t=x, where the cost is y−x. Summing over all mirrored pairs gives a lower bound on every valid solution. Carrying out those independent decrements attains the bound and leaves the center unchanged. The loop computes precisely that sum.

## 14. Time and space complexity analysis

### Time complexity

For n letters, there are floor(n/2) constant-time pair checks, O(n).

### Space complexity

The indices and accumulator need O(1) auxiliary space.

### Approach comparison

| Approach | Time | Auxiliary space | Trade-off |
|---|---|---|---|
| Baseline | O(n·26^floor(n/2)) | O(n) | Exact tiny-string oracle |
| Simulate each decrement | O(n+K) | O(n) for a mutable copy | Can show the actual sequence of edits |
| Recommended | O(n) | O(1) | Computes the exact operation count without edits |

## 15. Edge cases and boundary conditions

- A one-character string requires zero operations.
- An existing palindrome has zero total gap.
- The greatest possible individual gap is 25 for a and z.

## 16. Test cases and expected results

The fixtures below ran locally on all three Java runtimes. Input and output cells preserve line order.

| Test case | Input | Expected output | Purpose | Verification |
|---|---|---|---|---|
| TC01 | 4<br>abc<br>abcba<br>abcd<br>cba | 2<br>0<br>4<br>2 | Official sample | TESTED |
| TC02 | 1<br>z | 0 | Single character | TESTED |
| TC03 | 1<br>za | 25 | Greatest individual gap | TESTED |
| TC04 | 1<br>zabc | 24 | Two distinct pair gaps | TESTED |
| TC05 | 1<br>azbyc | 3 | Detailed dry run | TESTED |
| TC06 | Maximum paired decrease distance (generated) | 125000 | Maximum paired decrease distance | TESTED |

## 17. Common mistakes and interview pitfalls

- Counting one per mismatched pair ignores unit decrements.
- Increasing the smaller letter violates the allowed direction.
- Counting all positions independently of mirrored pairs can double the sum.

## 18. Interview follow-up questions and answers

- **How would you output the resulting palindrome?** Set both mirrored positions to the smaller original in a mutable character array.
- **What if both increments and decrements were allowed for equal unit cost?** Any final letter between the pair's endpoints achieves the same difference cost.
- **What if decrements had unequal costs by letter?** Use cumulative transition costs down the alphabet to price each pair.

## 19. Key takeaways and revision notes

Lower each higher mirrored letter to the lower one, then sum the gap lengths.

- Time O(n).
- Auxiliary space O(1).

## 20. References and validation status

- Official specification and Java starter. [HackerRank — The Love-Letter Mystery](https://www.hackerrank.com/challenges/the-love-letter-mystery/problem)
- **VERIFIED**. The public statement and Java submission contract agree for the implemented behavior.
- **COMPILED**. JDK 17 compiled the code in Java 8 and Java 17 release modes.
- **TESTED**. 1 official sample or worked-example fixture(s), 3 additional fixture(s), the dry run and 1 stress or numeric-width fixture(s) passed on each of Java 8, 17 and 21.
- **DIFFERENTIAL_TESTED**. 100 generated comparisons passed on each JVM with seed 1729. The reference used enumerating reachable palindrome targets on a small alphabet and evaluating total decrements.
- HackerRank acceptance **UNVERIFIED**. No platform submission was made.
