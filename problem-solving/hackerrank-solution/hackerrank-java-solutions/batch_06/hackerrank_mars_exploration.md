# Problem 130: Mars Exploration

## 1. Problem overview

| Attribute | Details |
|---|---|
| Problem number | 130 |
| Platform | HackerRank |
| Problem title | Mars Exploration |
| Difficulty | Easy |
| Category | Strings |
| Primary pattern | Periodic template scan |
| Secondary patterns | Modulo indexing, Hamming distance |
| Data structures | Constant template and counter |
| Programming language | Java |
| Java compatibility | Java 17 target, tested on Java 8, 17 and 21 |
| Optimal time complexity | O(n) |
| Auxiliary space complexity | O(1) |
| Problem URL | [Official challenge](https://www.hackerrank.com/challenges/mars-exploration/problem) |
| Verification status | Verified |

## 2. Problem statement

A message was sent as consecutive copies of SOS. Count the positions at which the received message differs from the expected uncorrupted string.

## 3. Constraints

The received string contains only uppercase English letters. Its length is positive, at most 99, and divisible by three, so three is the minimum valid length.

## 4. Input and output format

### Input format

Read a single received message s.

### Output format

Return the number of changed positions as int.

### Function signature

```java
public static int marsExploration(String s)
```

### Sample input

Official sample.

```text
SOSSPSSQSSOR
```

### Sample output

```text
3
```

### Sample explanation

Grouping SOSSPSSQSSOR into blocks gives SOS, SPS, SQS and SOR. The last three blocks have one changed character each.

## 5. Interview explanation

The expected message is determined by position. At positions zero and two within each three-character block I expect S, and at position one I expect O. I can use the remainder of the index modulo three to obtain that expected letter without ever allocating the full uncorrupted string. Then I compare one character at a time and increment a counter whenever the letters differ. The counter is the number of damaged positions, so a block with two changes adds two. The scan is linear and uses constant extra space, and it can also process a stream if I retain only the current phase of SOS between reads. For example, one triplet changed from SOS to AAA contributes three rather than one. That is a useful quick check when describing the counting rule.

## 6. Algorithmic intuition and pattern recognition

The pattern is periodic. Reducing an index modulo the period maps it to its corresponding expected character.

## 7. Approach 1 — Brute-force solution

### Intuition

Construct the entire expected message and then compare the two strings.

### Algorithm

1. Repeat SOS until the expected string reaches the input length.
2. Compare corresponding indices.
3. Count unequal positions.

### Pseudocode

```text
expected = repeat("SOS", n/3)
return count i where received[i] != expected[i]
```

### Complexity

Time O(n). Auxiliary space O(n).

### Limitations

The time is already linear. A full expected string is unnecessary for positional lookup.

## 8. Approach 2 — Improved solution

Compare each chunk with SOS at its three indices.

Time O(n). Auxiliary space O(1). Direct indexing in groups of three is equivalent. The modulo scan avoids special code per position.

## 9. Approach 3 — Optimal solution

### 9.1 Core insight

The correct byte at index i is SOS[i mod 3].

### 9.2 Algorithm

1. Set the expected pattern to SOS and initialize the counter.
2. Visit all received positions.
3. Compare each to its template position and increment on differences.

### 9.3 Data structure selection

The three-character constant and one mismatch counter suffice.

### 9.4 Pseudocode

```text
mismatches = 0
for i in 0..n-1:
    if s[i] != "SOS"[i mod 3]: mismatches++
return mismatches
```

### 9.5 Algorithm visualization

Section 12 traces the expected character and running mismatch total for each position.

## 10. Optimal Java code solution

Replace the supplied `Result` class with the class below. Put its imports with the starter imports and retain the supplied driver.

```java
class Result {
    public static int marsExploration(String s) {
        String expected = "SOS";
        int mismatches = 0;
        for (int i = 0; i < s.length(); i++) {
            if (s.charAt(i) != expected.charAt(i % expected.length())) {
                mismatches++;
            }
        }
        return mismatches;
    }
}
```

## 11. Code walkthrough

- Modulo selects the template index without ever changing the input.
- Only changed positions increment the counter.
- The return value counts characters rather than damaged blocks.

## 12. Detailed dry run

### Input

```text
SXSZOS
```

### Initial state

The template is SOS and the mismatch count is zero.

### Step-by-step execution

| Step | Current element/state | Operation | Updated state | Result |
|---:|---|---|---|---|
| 1 | Index 0, S | Expected S | Match | 0 |
| 2 | Index 1, X | Expected O | Different | 1 |
| 3 | Index 2, S | Expected S | Match | 1 |
| 4 | Index 3, Z | Expected S | Different | 2 |
| 5 | Indices 4 and 5, OS | Expected O and S | Both match | 2 |

### Final output

```text
2
```

## 13. Proof of correctness

A contiguous repetition of SOS has expected character SOS[i mod 3] at every index. After processing any prefix, the counter equals the number of indices in that prefix differing from their expected characters. Processing the next comparison preserves this invariant, and the final prefix is the full message.

## 14. Time and space complexity analysis

### Time complexity

n characters are each compared once, for O(n) time. In the worst case every position must be inspected.

### Space complexity

The fixed template and counter use O(1) auxiliary space, apart from the input string.

### Approach comparison

| Approach | Time | Auxiliary space | Trade-off |
|---|---|---|---|
| Baseline | O(n) | O(n) | Explicit expected text |
| Three-character blocks | O(n) | O(1) | Equivalent fixed-block scan |
| Recommended | O(n) | O(1) | No full template allocation |

## 15. Edge cases and boundary conditions

- An exact SOS message has zero errors.
- All three characters of one block can be wrong.
- The final block is checked with the same phase as the first.

## 16. Test cases and expected results

The fixtures below ran locally on all three Java runtimes. Input and output cells preserve line order.

| Test case | Input | Expected output | Purpose | Verification |
|---|---|---|---|---|
| TC01 | SOSSPSSQSSOR | 3 | Official sample | TESTED |
| TC02 | SOSSOT | 1 | Official sample | TESTED |
| TC03 | SOSSOSSOS | 0 | Official sample | TESTED |
| TC04 | SOS | 0 | Minimum valid length | TESTED |
| TC05 | XYZ | 3 | All three incorrect | TESTED |
| TC06 | XOSSOX | 2 | Errors at block boundaries | TESTED |
| TC07 | SXSZOS | 2 | Detailed dry run | TESTED |
| TC08 | All 99 characters damaged (generated) | 99 | All 99 characters damaged | TESTED |

## 17. Common mistakes and interview pitfalls

- Counting altered three-letter blocks undercounts multiple changes in a block.
- Comparing every index against S misses middle O positions.
- A substring search for SOS can misalign matching after corruption.

## 18. Interview follow-up questions and answers

- **How would an arbitrary repeated word work?** Use its length as the modulus and index that word.
- **Can this be streamed?** Yes, carry an index modulo three across input chunks.
- **What if letters may be missing?** This Hamming-distance method assumes aligned equal lengths. Insertions or deletions require a different model.

## 19. Key takeaways and revision notes

Compare against the periodic template by phase and count changed positions individually.

- Time O(n).
- Auxiliary space O(1).

## 20. References and validation status

- Official specification and Java starter. [HackerRank — Mars Exploration](https://www.hackerrank.com/challenges/mars-exploration/problem)
- **VERIFIED**. The public statement and Java submission contract agree for the implemented behavior.
- **COMPILED**. JDK 17 compiled the code in Java 8 and Java 17 release modes.
- **TESTED**. 3 official sample or worked-example fixture(s), 3 additional fixture(s), the dry run and 1 stress or numeric-width fixture(s) passed on each of Java 8, 17 and 21.
- **DIFFERENTIAL_TESTED**. 100 generated comparisons passed on each JVM with seed 1729. The reference used construction of the complete expected text followed by direct position comparison.
- HackerRank acceptance **UNVERIFIED**. No platform submission was made.
