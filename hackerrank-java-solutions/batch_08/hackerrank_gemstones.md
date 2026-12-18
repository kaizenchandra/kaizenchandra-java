# Problem 180: Gemstones

## 1. Problem overview

| Attribute | Details |
|---|---|
| Problem number | 180 |
| Platform | HackerRank |
| Problem title | Gemstones |
| Difficulty | Easy |
| Category | Bit manipulation |
| Primary pattern | Set intersection across compositions |
| Secondary patterns | Alphabet occupancy masks |
| Data structures | One mask per current rock and a running mask |
| Programming language | Java |
| Java compatibility | Java 17 target, tested on Java 8, 17 and 21 |
| Optimal time complexity | O(L) |
| Auxiliary space complexity | O(1) |
| Problem URL | [Official challenge](https://www.hackerrank.com/challenges/gem-stones/problem) |
| Verification status | Verified |

## 2. Problem statement

Each rock is described by a string of mineral letters. Count how many different minerals occur at least once in every rock.

## 3. Constraints

There are 1–100 rocks, each containing 1–100 lowercase Latin letters. Repetition within one composition does not increase the number of minerals.

## 4. Input and output format

### Input format

Read n followed by one composition string per rock.

### Output format

Return the count of distinct mineral letters present in every composition.

### Function signature

```java
public static int gemstones(List<String> arr)
```

### Sample input

Official sample.

```text
3
abcdde
baccd
eeabg
```

### Sample output

```text
2
```

### Sample explanation

Only a and b occur in abcdde, baccd and eeabg, so the answer is two.

## 5. Interview explanation

I treat each rock as a set of minerals. The answer is the intersection of those sets, because the same mineral must appear at least once in every rock. There are only twenty-six possible symbols, so I encode a rock's set in an integer mask by setting one bit per letter. Repeated copies set the same bit again and have no effect. I start the running intersection with all alphabet bits set, then AND it with each rock's mask. If the intersection becomes empty, no later rock can make it nonempty, so I can return zero early. Otherwise the number of set bits at the end is the answer. I read every inspected character once and hold only two masks.

## 6. Algorithmic intuition and pattern recognition

The problem asks for intersection of presence sets, rather than a shared count of individual occurrences.

## 7. Approach 1 — Brute-force solution

### Intuition

For each alphabet letter, search all rocks to see whether every rock contains it.

### Algorithm

1. Enumerate the 26 candidate letters.
2. For each candidate scan every rock until a match or the end.
3. Count candidates that are present in all rocks.

### Pseudocode

```text
for letter in alphabet:
    if every rock contains letter: answer++
```

### Complexity

Time O(U·L). Auxiliary space O(1).

### Limitations

Up to U complete scans repeat character comparisons.

## 8. Approach 2 — Improved solution

Construct a set of letters for each rock and retain common entries after every rock.

Time O(L+Un) expected. Auxiliary space O(U). Set operations generalize to arbitrary symbols. A bit mask puts all 26 members into one word.

## 9. Approach 3 — Optimal solution

### 9.1 Core insight

All rocks must set a letter's bit for it to remain set after repeated bitwise AND.

### 9.2 Algorithm

1. Initialize the common mask to all 26 allowed bits.
2. Build a presence mask by ORing one letter bit at a time for each rock.
3. AND that mask into the common mask.
4. Return the number of set bits after all rocks or an empty intersection.

### 9.3 Data structure selection

One int holds each set of lowercase minerals. The masks can be reused from rock to rock.

### 9.4 Pseudocode

```text
common = all alphabet bits
for rock:
    present = OR of its letter bits
    common &= present
    if common == 0: stop
return bitCount(common)
```

### 9.5 Algorithm visualization

Section 12 traces the progressively smaller mineral intersection.

## 10. Optimal Java code solution

Replace the supplied `Result` class with the class below. Put its imports with the starter imports and retain the supplied driver.

```java
import java.util.*;

class Result {
    public static int gemstones(List<String> arr) {
        int common = (1 << 26) - 1;
        for (String rock : arr) {
            int minerals = 0;
            for (int i = 0; i < rock.length(); i++) {
                minerals |= 1 << (rock.charAt(i) - 'a');
            }
            common &= minerals;
            if (common == 0) {
                break;
            }
        }
        return Integer.bitCount(common);
    }
}
```

## 11. Code walkthrough

- The current rock mask resets to zero for every rock.
- OR ensures duplicates cannot inflate this mask.
- Once common is zero it will stay zero under further AND operations.

## 12. Detailed dry run

### Input

```text
3
abcc
bcdd
bce
```

### Initial state

All alphabet letters are initially eligible.

### Step-by-step execution

| Step | Current element/state | Operation | Updated state | Result |
|---:|---|---|---|---|
| 1 | Rock abcc | Mask represents {a,b,c} | Common {a,b,c} | 3 eligible |
| 2 | Rock bcdd | Intersect with {b,c,d} | Common {b,c} | 2 eligible |
| 3 | Rock bce | Intersect with {b,c,e} | Common {b,c} | 2 |

### Final output

```text
2
```

## 13. Proof of correctness

After processing zero rocks the all-letters mask is the identity for intersection. Assume a bit is set after some prefix exactly when that mineral occurs in every processed rock. The next AND keeps it set if and only if it was already common and occurs in the next rock. Induction establishes the invariant, so the final bit count is exactly the number requested. Early termination is correct because an intersection cannot regain removed members.

## 14. Time and space complexity analysis

### Time complexity

L is the total number of composition characters, n the number of rocks and U=26. Scanning and combining masks uses O(L+n)=O(L) time.

### Space complexity

Current and common masks fit in two ints, O(1) auxiliary space.

### Approach comparison

| Approach | Time | Auxiliary space | Trade-off |
|---|---|---|---|
| Baseline | O(U·L) | O(1) | Simple direct containment check |
| Running hash-set intersection | O(L+Un) expected | O(U) | General alphabet representation |
| Recommended | O(L) | O(1) | One word per presence set |

## 15. Edge cases and boundary conditions

- With one rock, count its distinct letters.
- Disjoint compositions yield zero.
- A repeated mineral in one rock is still one candidate.

## 16. Test cases and expected results

The fixtures below ran locally on all three Java runtimes. Input and output cells preserve line order.

| Test case | Input | Expected output | Purpose | Verification |
|---|---|---|---|---|
| TC01 | 3<br>abcdde<br>baccd<br>eeabg | 2 | Official sample | TESTED |
| TC02 | 1<br>zzza | 2 | One rock with repeats | TESTED |
| TC03 | 2<br>abc<br>def | 0 | No common mineral | TESTED |
| TC04 | 3<br>az<br>bz<br>zzz | 1 | One letter survives all compositions | TESTED |
| TC05 | 3<br>abcc<br>bcdd<br>bce | 2 | Detailed dry run | TESTED |
| TC06 | Maximum number and length of compositions (generated) | 2 | Maximum number and length of compositions | TESTED |

## 17. Common mistakes and interview pitfalls

- Using OR across rocks computes a union.
- Incrementing the answer per character occurrence overcounts repeats.
- Starting the intersection mask at zero forces an incorrect empty result.

## 18. Interview follow-up questions and answers

- **What if there were more than 64 minerals?** Use BitSet, a set, or a table over the larger alphabet.
- **How would you return the mineral names?** Iterate the set bits of the final mask and decode their letter offsets.
- **How could you ask for minerals present in at least k rocks?** Count each mineral once per rock in a separate frequency array.

## 19. Key takeaways and revision notes

Within a rock use union to record presence. Across rocks use intersection to enforce universal presence.

- Time O(L).
- Auxiliary space O(1).

## 20. References and validation status

- Official specification and Java starter. [HackerRank — Gemstones](https://www.hackerrank.com/challenges/gem-stones/problem)
- **VERIFIED**. The public statement and Java submission contract agree for the implemented behavior.
- **COMPILED**. JDK 17 compiled the code in Java 8 and Java 17 release modes.
- **TESTED**. 1 official sample or worked-example fixture(s), 3 additional fixture(s), the dry run and 1 stress or numeric-width fixture(s) passed on each of Java 8, 17 and 21.
- **DIFFERENTIAL_TESTED**. 100 generated comparisons passed on each JVM with seed 1729. The reference used testing every candidate letter against all compositions.
- HackerRank acceptance **UNVERIFIED**. No platform submission was made.
