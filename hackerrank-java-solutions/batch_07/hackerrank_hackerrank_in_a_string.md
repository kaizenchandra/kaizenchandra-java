# Problem 152: HackerRank in a String!

## 1. Problem overview

| Attribute | Details |
|---|---|
| Problem number | 152 |
| Platform | HackerRank |
| Problem title | HackerRank in a String! |
| Difficulty | Easy |
| Category | Strings |
| Primary pattern | Greedy subsequence scan |
| Secondary patterns | Two pointers, prefix progress |
| Data structures | Fixed target string and index counter |
| Programming language | Java |
| Java compatibility | Java 17 target, tested on Java 8, 17 and 21 |
| Optimal time complexity | O(n) |
| Auxiliary space complexity | O(1) |
| Problem URL | [Official challenge](https://www.hackerrank.com/challenges/hackerrank-in-a-string/problem) |
| Verification status | Verified |

## 2. Problem statement

For every query, decide whether characters of the input string can spell hackerrank in order when other characters are skipped. The matching characters need not be adjacent.

## 3. Constraints

There are 2–100 queries. Each query string has 10–10,000 characters. Both occurrences of r and both occurrences of k in the target must be matched at separate positions.

## 4. Input and output format

### Input format

Read the number of queries, then one string per query.

### Output format

Return YES or NO for the given query. The driver prints one answer per line.

### Function signature

```java
public static String hackerrankInString(String s)
```

### Sample input

Official sample.

```text
2
hereiamstackerrank
hackerworld
```

### Sample output

```text
YES
NO
```

### Sample explanation

hereiamstackerrank contains the target as a subsequence, while hackerworld does not finish matching it.

## 5. Interview explanation

I track how many characters of the fixed target I have matched and scan the source left to right. A source character is useful only if it matches the next required character. Taking the first available match is safe because any solution that waits for a later copy could use this earlier copy instead and still keep all its later matches. After taking a character I advance the target pointer once, which matters for the repeated r and k. If the target pointer reaches the end I can return immediately. If the source ends first there is no possible match. This spends linear time in the source length, uses constant space, and never constructs a substring or a set of positions.

## 6. Algorithmic intuition and pattern recognition

Earlier matches leave at least as much source text available for later matches as any alternative. This is an earliest-position greedy choice.

## 7. Approach 1 — Brute-force solution

### Intuition

Enumerate all index combinations of target length and compare each selected word with the target.

### Algorithm

1. Generate all increasing selections of ten indices.
2. Compare their characters with hackerrank.
3. Return success if any selection matches.

### Pseudocode

```text
for selection in index combinations of size 10:
    if selected letters spell target: return YES
return NO
```

### Complexity

Time O(10·C(n,10)). Auxiliary space O(10).

### Limitations

Enumerating subsequences is impractical near the input bound.

## 8. Approach 2 — Improved solution

Use subsequence DP over prefixes of the source and target.

Time O(nm). Auxiliary space O(m). Here m=10. DP handles more complex subsequence variants but checking existence only needs the longest matched prefix.

## 9. Approach 3 — Optimal solution

### 9.1 Core insight

Matching a needed letter as early as possible cannot eliminate a later completion.

### 9.2 Algorithm

1. Start with zero matched target letters.
2. Scan each input letter and advance only when it equals the next target letter.
3. Return YES if all ten letters match, otherwise NO.

### 9.3 Data structure selection

The fixed literal supplies the required next character. An integer records progress through it.

### 9.4 Pseudocode

```text
matched = 0
scan source until end or target complete:
    if source letter == target[matched]: matched++
return YES if matched == target length else NO
```

### 9.5 Algorithm visualization

Section 12 traces the ordered matches and skipped characters.

## 10. Optimal Java code solution

Replace the supplied `Result` class with the class below. Put its imports with the starter imports and retain the supplied driver.

```java
class Result {
    public static String hackerrankInString(String s) {
        String target = "hackerrank";
        int matched = 0;
        for (int i = 0; i < s.length() && matched < target.length(); i++) {
            if (s.charAt(i) == target.charAt(matched)) {
                matched++;
            }
        }
        return matched == target.length() ? "YES" : "NO";
    }
}
```

## 11. Code walkthrough

- The loop condition prevents indexing past the target once it is complete.
- A nonmatching character changes no state.
- The matching pointer advances exactly once per consumed position.

## 12. Detailed dry run

### Input

```text
2
xhackerraqnku
hackerankz
```

### Initial state

For each string the next needed target character is h.

### Step-by-step execution

| Step | Current element/state | Operation | Updated state | Result |
|---:|---|---|---|---|
| 1 | xhackerraqnku | Skip x then match hackerra | Need n then k | Pending |
| 2 | qnku | Skip q, match n and k | Full target matched before u | YES |
| 3 | hackerankz | Match hacker, then no later r | Trapped at second r | NO |

### Final output

```text
YES
NO
```

## 13. Proof of correctness

For any target prefix of length p, greedy matches it at the earliest possible final source index. The base case p=0 consumes nothing. If greedy ended the previous prefix no later than any alternative, its earliest following occurrence of the next needed character is no later than any valid alternative occurrence. This proves the invariant by induction. Consequently greedy succeeds whenever any complete subsequence exists, and every successful scan itself witnesses the required subsequence.

## 14. Time and space complexity analysis

### Time complexity

With n characters in a query, scan at most n of them in O(n). Across queries the worst-case work is linear in their total length.

### Space complexity

The target is a constant and the match pointer uses O(1) auxiliary space.

### Approach comparison

| Approach | Time | Auxiliary space | Trade-off |
|---|---|---|---|
| Baseline | O(10·C(n,10)) | O(10) | Direct index definition |
| Rolling subsequence DP | O(nm) | O(m) | Generalizes to richer matching conditions |
| Recommended | O(n) | O(1) | Only stores subsequence progress |

## 15. Edge cases and boundary conditions

- An exact target string succeeds.
- The right letters in the wrong order can fail.
- One r cannot fill the two r positions.

## 16. Test cases and expected results

The fixtures below ran locally on all three Java runtimes. Input and output cells preserve line order.

| Test case | Input | Expected output | Purpose | Verification |
|---|---|---|---|---|
| TC01 | 2<br>hereiamstackerrank<br>hackerworld | YES<br>NO | Official sample | TESTED |
| TC02 | 2<br>hhaacckkekraraannk<br>rhbaasdndfsdskgbfefdbrsdfhuyatrjtcrtyytktjjt | YES<br>NO | Official sample | TESTED |
| TC03 | 2<br>hackerrank<br>hackerrakn | YES<br>NO | Exact target and wrong order | TESTED |
| TC04 | 2<br>hackerankzz<br>hhackerrank | NO<br>YES | One missing required repeated r | TESTED |
| TC05 | 2<br>zzzzzzzzzz<br>ankhackerr | NO<br>NO | No useful letters | TESTED |
| TC06 | 2<br>xhackerraqnku<br>hackerankz | YES<br>NO | Detailed dry run | TESTED |
| TC07 | Maximum query length with late completion (generated) | YES<br>NO | Maximum query length with late completion | TESTED |

## 17. Common mistakes and interview pitfalls

- Substring search ignores valid matches with skipped letters.
- Counting letter frequencies ignores order.
- Do not keep reading target.charAt after all required characters match.

## 18. Interview follow-up questions and answers

- **How can you return the matched indices?** Save the source index each time the target pointer advances.
- **What if the input arrives incrementally?** Keep the pointer between chunks and optionally stop once it reaches the end.
- **Can this count every possible matching subsequence?** Use a DP of numbers of ways by target prefix, updating backwards for each source character.

## 19. Key takeaways and revision notes

Match each required character at its earliest possible source index; it leaves the most room for the rest.

- Time O(n).
- Auxiliary space O(1).

## 20. References and validation status

- Official specification and Java starter. [HackerRank — HackerRank in a String!](https://www.hackerrank.com/challenges/hackerrank-in-a-string/problem)
- **VERIFIED**. The public statement and Java submission contract agree for the implemented behavior.
- **COMPILED**. JDK 17 compiled the code in Java 8 and Java 17 release modes.
- **TESTED**. 2 official sample or worked-example fixture(s), 3 additional fixture(s), the dry run and 1 stress or numeric-width fixture(s) passed on each of Java 8, 17 and 21.
- **DIFFERENTIAL_TESTED**. 100 generated comparisons passed on each JVM with seed 1729. The reference used independent iterator consumption for each needed target character.
- HackerRank acceptance **UNVERIFIED**. No platform submission was made.
