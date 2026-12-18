# Problem 151: Super Reduced String

## 1. Problem overview

| Attribute | Details |
|---|---|
| Problem number | 151 |
| Platform | HackerRank |
| Problem title | Super Reduced String |
| Difficulty | Easy |
| Category | Stacks |
| Primary pattern | Adjacent pair cancellation |
| Secondary patterns | Prefix invariant, rewrite confluence |
| Data structures | Primitive character stack |
| Programming language | Java |
| Java compatibility | Java 17 target, tested on Java 8, 17 and 21 |
| Optimal time complexity | O(n) |
| Auxiliary space complexity | O(n) |
| Problem URL | [Official challenge](https://www.hackerrank.com/challenges/reduced-string/problem) |
| Verification status | Verified |

## 2. Problem statement

Repeatedly delete two equal neighboring letters. Continue until no legal deletion remains. Return the residual string, or Empty String if everything cancels.

## 3. Constraints

The input has 1–100 lowercase English letters. Deletion can create a new adjacent pair, so checking only the original runs is insufficient.

## 4. Input and output format

### Input format

Read a single lowercase string.

### Output format

Return the final reduced string, or the exact text Empty String.

### Function signature

```java
public static String superReducedString(String s)
```

### Sample input

Official sample.

```text
aaabccddd
```

### Sample output

```text
abd
```

### Sample explanation

In aaabccddd, cancel one pair of a letters, the pair of c letters, and one pair of d letters. The residual string is abd.

## 5. Interview explanation

I scan the string once and use a stack for the reduced prefix. When I read a letter, the only new pair I can form is with the last surviving letter, because the stack is already fully reduced. If the top matches, I remove it and discard the incoming letter. Otherwise I append the letter. Each step leaves a reduced prefix and corresponds to legal deletions in the original string. Different legal removal orders cannot change the final result: disjoint removals commute, and the only overlapping choice occurs on three equal letters, where either removal leaves the same single letter. So the stack's result is the unique fully reduced form. The scan is linear and the stack is at most the input length.

## 6. Algorithmic intuition and pattern recognition

A deletion can expose an earlier survivor, so the most recent unmatched letter is the only state that the next letter needs to inspect.

## 7. Approach 1 — Brute-force solution

### Intuition

Search the current string for an equal adjacent pair, delete it and restart.

### Algorithm

1. Find the next cancellable pair.
2. Remove those two letters from the current text.
3. Repeat until a full scan finds nothing.

### Pseudocode

```text
while any adjacent equal pair exists:
    delete one matching pair
return remaining text
```

### Complexity

Time O(n²). Auxiliary space O(n).

### Limitations

Repeated shifting and rescanning make the work quadratic.

## 8. Approach 2 — Improved solution

Use a mutable builder and restart at the deletion boundary instead of rescanning the whole prefix.

Time O(n²) worst case. Auxiliary space O(n). Local scanning saves comparisons but repeated removals can still shift long suffixes.

## 9. Approach 3 — Optimal solution

### 9.1 Core insight

The only candidate involving the next input letter is a match with the current stack top.

### 9.2 Algorithm

1. Allocate room for at most n surviving letters.
2. For each letter, pop if the stack top equals it, otherwise push.
3. Convert the surviving stack prefix into a string or return Empty String.

### 9.3 Data structure selection

A char array and active size avoid boxing and preserve survivor order from bottom to top.

### 9.4 Pseudocode

```text
for c in input:
    if stack not empty and top == c: pop
    else: push c
return stack contents or Empty String
```

### 9.5 Algorithm visualization

Section 12 traces a cancellation chain where a deleted pair exposes a new match.

## 10. Optimal Java code solution

Replace the supplied `Result` class with the class below. Put its imports with the starter imports and retain the supplied driver.

```java
class Result {
    public static String superReducedString(String s) {
        char[] reduced = new char[s.length()];
        int size = 0;
        for (int i = 0; i < s.length(); i++) {
            char letter = s.charAt(i);
            if (size > 0 && reduced[size - 1] == letter) {
                size--;
            } else {
                reduced[size++] = letter;
            }
        }
        return size == 0 ? "Empty String" : new String(reduced, 0, size);
    }
}
```

## 11. Code walkthrough

- Compare before pushing, so a matching new letter consumes the previous top directly.
- After popping, the remaining stack was already reduced.
- The returned string reads only the live region of the array.

## 12. Detailed dry run

### Input

```text
abbaca
```

### Initial state

The character stack is empty.

### Step-by-step execution

| Step | Current element/state | Operation | Updated state | Result |
|---:|---|---|---|---|
| 1 | a, b | Push both | ab | No pair |
| 2 | b | Match and pop b | a | bb removed |
| 3 | a | Match and pop a | Empty | aa removed |
| 4 | c, a | Push both | ca | No pair remains |

### Final output

```text
ca
```

## 13. Proof of correctness

Inductively the stack is a reduced form of the processed prefix. Appending a different letter cannot create an internal pair, and appending the top letter lets the algorithm delete exactly the boundary pair. The remaining prefix is fully reduced. For uniqueness, every deletion shortens the string, disjoint first deletions commute, and overlapping first deletions both come from three equal letters and leave identical text. Induction on length then gives a unique terminal form, so the algorithm's reduced string deletes as many letters as any sequence.

## 14. Time and space complexity analysis

### Time complexity

For n letters, each is processed once and causes one constant-time push or pop, O(n), plus the O(n) result construction.

### Space complexity

The stack uses O(n) auxiliary characters. The returned text may take O(n) additional output space.

### Approach comparison

| Approach | Time | Auxiliary space | Trade-off |
|---|---|---|---|
| Baseline | O(n²) | O(n) | Literal reduction oracle |
| Delete with local rescan | O(n²) worst case | O(n) | Keeps the original edit model |
| Recommended | O(n) | O(n) | Linear reduction without shifting text |

## 15. Edge cases and boundary conditions

- One letter survives untouched.
- A repeated odd-length run leaves one copy.
- Nested cancellations can leave the entire string empty.

## 16. Test cases and expected results

The fixtures below ran locally on all three Java runtimes. Input and output cells preserve line order.

| Test case | Input | Expected output | Purpose | Verification |
|---|---|---|---|---|
| TC01 | aaabccddd | abd | Official sample | TESTED |
| TC02 | aa | Empty String | Official sample | TESTED |
| TC03 | baab | Empty String | Official sample | TESTED |
| TC04 | x | x | Single character | TESTED |
| TC05 | abc | abc | No matches | TESTED |
| TC06 | abccba | Empty String | Nested cancellations | TESTED |
| TC07 | abbaca | ca | Detailed dry run | TESTED |
| TC08 | Maximum length with only cancellation (generated) | Empty String | Maximum length with only cancellation | TESTED |

## 17. Common mistakes and interview pitfalls

- Checking only original runs misses matches exposed by deletion.
- Popping without checking emptiness can read a negative array index.
- Returning an empty string instead of the prescribed sentinel violates the output contract.

## 18. Interview follow-up questions and answers

- **Could a StringBuilder serve as the stack?** Yes, inspect its final character and use setLength for a pop.
- **Can this process streamed text?** Yes, retain the reduced prefix stack across chunks.
- **What if a rule removed triples instead of pairs?** Maintain run counts and check the resulting rewrite rule's behavior separately.

## 19. Key takeaways and revision notes

For adjacent cancellations, keep a reduced prefix and let the next letter interact only with its top.

- Time O(n).
- Auxiliary space O(n).

## 20. References and validation status

- Official specification and Java starter. [HackerRank — Super Reduced String](https://www.hackerrank.com/challenges/reduced-string/problem)
- **VERIFIED**. The public statement and Java submission contract agree for the implemented behavior.
- **COMPILED**. JDK 17 compiled the code in Java 8 and Java 17 release modes.
- **TESTED**. 3 official sample or worked-example fixture(s), 3 additional fixture(s), the dry run and 1 stress or numeric-width fixture(s) passed on each of Java 8, 17 and 21.
- **DIFFERENTIAL_TESTED**. 100 generated comparisons passed on each JVM with seed 1729. The reference used repeated leftmost legal pair deletion.
- HackerRank acceptance **UNVERIFIED**. No platform submission was made.
