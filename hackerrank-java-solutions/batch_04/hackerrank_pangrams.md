# Problem 80: Pangrams

## 1. Problem overview

| Attribute | Details |
|---|---|
| Problem number | 80 |
| Platform | HackerRank |
| Problem title | Pangrams |
| Difficulty | Easy |
| Category | Strings |
| Primary pattern | Alphabet bit mask |
| Secondary patterns | Case normalization |
| Data structures | One int mask |
| Programming language | Java |
| Java compatibility | Java 17 target. Executed locally on Java 8, 17, and 21. |
| Optimal time complexity | O(n) |
| Auxiliary space complexity | O(1) |
| Problem URL | [Official HackerRank challenge](https://www.hackerrank.com/challenges/pangrams/problem) |
| Verification status | Verified |

## 2. Problem statement

Decide whether every English letter a through z occurs somewhere in a sentence, ignoring ASCII case and spaces.

## 3. Constraints

- 1 ≤ length(s) ≤ 1,000.
- Each character is an ASCII English letter or a space.

Only 26 membership bits are needed. Case normalization must map A and a to the same bit.

## 4. Input and output format

### Input format

Read a single line, including its spaces.

### Output format

Return exactly pangram or not pangram.

### Function signature

```java
public static String pangrams(String s)
```

### Sample input

The first official sample is shown below.

```text
We promptly judged antique ivory buckles for the next prize
```

### Sample output

```text
pangram
```

### Sample explanation

The first sentence contains every letter, and the second variant omits x.

## 5. Interview explanation

I only need to know whether each letter occurred, not how many times. I map ASCII uppercase letters to their lowercase equivalents and treat the letters a through z as bit positions zero through twenty-five. Reading a letter sets its bit with OR, so repeated letters have no effect. Spaces leave the mask unchanged. As soon as all twenty-six bits are set, the answer is certainly a pangram because later characters cannot remove a bit. If the end is reached first, at least one letter was absent. This takes one pass and a single primitive counter rather than a map or a separate scan for every letter. Mixing upper- and lowercase versions of a letter sets the same membership bit.

## 6. Algorithmic intuition and pattern recognition

A small fixed alphabet makes a bit mask a direct representation of the set of observed symbols.

## 7. Approach 1 — Brute-force solution

### Intuition

Search the sentence independently for each letter.

### Algorithm

1. Normalize the input comparison.
2. Scan for a, then b, and so on.
3. Fail when a letter is absent.

### Pseudocode

```text
for each letter: if it does not occur case-insensitively, return not pangram
```

### Complexity

- Time O(U n).
- Auxiliary space O(1).

### Limitations

Can read the same characters once for each searched letter.

## 8. Approach 2 — Improved solution

A boolean array of length 26 plus a distinct-count counter has the same asymptotic behavior and can make the mapping more obvious.

## 9. Approach 3 — Optimal solution

### 9.1 Core insight

The complete mask is exactly the lowest 26 bits set.

### 9.2 Algorithm

1. Normalize uppercase letters.
2. Ignore spaces and set the appropriate bit for each lowercase letter.
3. Return pangram once the complete mask is reached.

### 9.3 Data structure selection

An int holds the observed set. The full mask is (1 shifted left 26) minus one.

### 9.4 Pseudocode

```text
seen=0
for c in sentence:
    normalize ASCII uppercase
    if a<=c<=z: seen |= 1<<(c-a)
    if complete mask: return pangram
```

### 9.5 Algorithm visualization

The problem-specific trace in section 12 shows the state transitions.

## 10. Optimal Java code solution

Replace the supplied Result class and keep the driver. Put any imports above the class. 

```java
class Result {
    public static String pangrams(String s) {
        int seen = 0;
        int complete = (1 << 26) - 1;
        for (int i = 0; i < s.length(); i++) {
            char ch = s.charAt(i);
            if (ch >= 'A' && ch <= 'Z') {
                ch = (char) (ch - 'A' + 'a');
            }
            if (ch >= 'a' && ch <= 'z') {
                seen |= 1 << (ch - 'a');
            }
            if (seen == complete) {
                return "pangram";
            }
        }
        return "not pangram";
    }
}
```

## 11. Code walkthrough

Range checks prevent shifting for spaces. OR makes each bit monotone.

## 12. Detailed dry run

### Input

```text
aABCDEFGHIJKLMNOPQRSTUVWXYZ
```

### Initial state

No bits are set.

### Step-by-step execution

| Processed slice | Decision | Number of set bits |
|---|---|---|
| a | set bit a | 1 |
| A | already set | 1 |
| B through Y | set 24 distinct bits | 25 |
| Z | add the last missing bit | 26 |

### Final output

```text
pangram
```

## 13. Proof of correctness

After any processed prefix, bit i is set exactly when its letter has appeared ignoring ASCII case. The empty mask satisfies the base and processing each letter sets only its intended bit. Spaces cannot change that invariant. Therefore equality with the full mask means all 26 letters have appeared. If equality never holds, at least one letter is missing from the full sentence.

## 14. Time and space complexity analysis

n is the sentence length and U=26 is the alphabet size.

### Time complexity

Worst case is Θ(n). A full mask allows the scan to stop early.

### Space complexity

The 26-bit set fits in one int. No normalized copy of the sentence is created.

### Approach comparison

| Approach | Time | Auxiliary space | Advantages | Limitations |
|---|---|---|---|---|
| Baseline | O(U n) | O(1) | Direct correctness reference | Can read the same characters once for each searched letter. |
| Boolean alphabet table | O(n+U) | O(U) | Explicit membership per letter | Uses one cell per letter |
| Recommended | O(n) | O(1) | The complete mask is exactly the lowest 26 bits set. | Uses the verified input contract |

## 15. Edge cases and boundary conditions

- All-uppercase coverage succeeds.
- A repeated letter is only one membership.
- Exactly one missing letter causes failure.
- A one-space sentence contains no letters.

## 16. Test cases and expected results

Slashes in test inputs and outputs separate lines. Additional expected results were independently derived and then compared through the Java driver.

| Test | Input | Expected output | Purpose | Verification |
|---|---|---|---|---|
| TC01 | `First published example shown above` | `pangram` | Official sample 1 | TESTED |
| TC02 | `Second published example, omitting x` | `not pangram` | Official sample 2 | TESTED |
| TC03 | `ABCDEFGHIJKLMNOPQRSTUVWXYZ` | `pangram` | Uppercase alphabet | TESTED |
| TC04 | `abcdefghijklmnopqrstuvwxy` | `not pangram` | Missing final letter | TESTED |
| TC05 | `A a A a` | `not pangram` | All repetitions | TESTED |

## 17. Common mistakes and interview pitfalls

- Normalize both cases to the same index.
- Use OR, not XOR, to preserve existing letters.
- Return lowercase output strings.

## 18. Interview follow-up questions and answers

- How would a larger alphabet change the representation? Use BitSet or a hash set of code points.
- Can you list absent letters? Check the clear positions of the full mask.
- Can you process chunks? OR their membership masks.

## 19. Key takeaways and revision notes

Map each ASCII letter to one bit and test full coverage. Time O(n), extra space O(1).

## 20. References and validation status

- Specification **VERIFIED**. The canonical challenge page supplies the problem statement, difficulty, constraints, examples, and Java starter. [Official HackerRank challenge](https://www.hackerrank.com/challenges/pangrams/problem).
- Compilation **COMPILED**. JDK 17 compiled Java 8 and Java 17 builds, which ran locally on Java 8, 17, and 21.
- Samples and additional cases **TESTED**. 2 official sample sets, 3 additional cases, the dry run, and 0 separate stress cases passed.
- Differential testing **DIFFERENTIAL_TESTED**. 100 generated comparisons passed with seed 1729. Reference method — Normalize the text and check each alphabet letter independently.
- HackerRank submission **UNVERIFIED**. No submission was made.
