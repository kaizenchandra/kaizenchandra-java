# Problem 167: Password Cracker

## 1. Problem overview

| Attribute | Details |
|---|---|
| Problem number | 167 |
| Platform | HackerRank |
| Problem title | Password Cracker |
| Difficulty | Medium |
| Category | Dynamic programming |
| Primary pattern | Suffix word break with reconstruction |
| Secondary patterns | Ordered token selection |
| Data structures | Feasibility array and chosen tokens |
| Programming language | Java |
| Java compatibility | Java 17 target, tested on Java 8, 17 and 21 |
| Optimal time complexity | O(L·n·W) |
| Auxiliary space complexity | O(L) |
| Problem URL | [Official challenge](https://www.hackerrank.com/challenges/password-cracker/problem) |
| Verification status | Verified |

## 2. Problem statement

Given a list of allowed words and a concatenated string from the challenge, recover a space-separated sequence of allowed words whose concatenation equals the target. A word may be reused. Return WRONG PASSWORD when no decomposition exists.

## 3. Constraints

There are 1–10 cases, 1–10 distinct lowercase words of length 1–10, and target length between 2 and 2,000. Several decompositions may exist; the implementation tries tokens in input order to produce a deterministic result.

## 4. Input and output format

### Input format

Read t, then n, a line of n allowed words, and the concatenated target line for each case.

### Output format

Return a space-separated decomposition, or exactly WRONG PASSWORD.

### Function signature

```java
public static String passwordCracker(List<String> passwords, String loginAttempt)
```

### Sample input

Official sample.

```text
3
6
because can do must we what
wedowhatwemustbecausewecan
2
hello planet
helloworld
3
ab abcd cd
abcd
```

### Sample output

```text
we do what we must because we can
WRONG PASSWORD
ab cd
```

### Sample explanation

The first string decomposes as we do what we must because we can. The second has no complete decomposition. For abcd, choosing ab before abcd gives ab cd.

## 5. Interview explanation

This is a word-break problem with reconstruction. At any position I need to know whether the suffix starting there can be completed, because a matching prefix can still leave an impossible remainder. I fill the suffix feasibility table from right to left, starting with the empty suffix as feasible. For each position I try the allowed words in their input order. If a word matches at that position and the remainder is feasible, I save it as the chosen first word. I can then reconstruct the result by advancing through those choices. This replaces an exponential backtracking tree with one state per string position, and avoids deep recursion or repeated substring allocations when the input contains many overlapping choices.

## 6. Algorithmic intuition and pattern recognition

Different segmentation paths can reach the same suffix. Cache the feasibility of that suffix and store a witness word for reconstructing one valid path.

## 7. Approach 1 — Brute-force solution

### Intuition

Recursively try every matching token and backtrack on impossible suffixes.

### Algorithm

1. At the current offset enumerate tokens that match.
2. Try each token recursively until the target ends or all choices fail.
3. Return the first successful token chain.

### Pseudocode

```text
parse(i):
    if i==length: return empty sequence
    for matching token at i:
        if parse(i+len(token)) succeeds: prepend token and return
    fail
```

### Complexity

Time O(W·nᴸ) upper bound. Auxiliary space O(L).

### Limitations

Repeated overlapping tokens can make the same impossible suffix get visited exponentially often.

## 8. Approach 2 — Improved solution

Memoize the recursive result or failed positions.

Time O(L·n·W). Auxiliary space O(L). This is equally efficient and can short-circuit unreachable states; bottom-up iteration avoids a Java call stack proportional to the length.

## 9. Approach 3 — Optimal solution

### 9.1 Core insight

The suffix at i is feasible exactly when some matching allowed word ends at a feasible later suffix.

### 9.2 Algorithm

1. Mark the empty suffix feasible.
2. Scan target offsets in descending order.
3. Save the first word that matches and leads to a feasible endpoint.
4. If offset zero is feasible, follow the saved choices to the end.

### 9.3 Data structure selection

A Boolean table answers suffix feasibility. A token reference per offset stores the witness without copying suffix text.

### 9.4 Pseudocode

```text
feasible[L] = true
for i from L-1 down to 0:
    for word in input order:
        if matches at i and feasible[i+len(word)]:
            feasible[i]=true; choice[i]=word; break
if not feasible[0]: report failure
follow choices from 0 to L
```

### 9.5 Algorithm visualization

Section 12 traces a matching prefix that leads to an infeasible suffix and is skipped.

## 10. Optimal Java code solution

Replace the supplied `Result` class with the class below. Put its imports with the starter imports and retain the supplied driver.

```java
import java.util.*;

class Result {
    public static String passwordCracker(List<String> passwords, String loginAttempt) {
        int length = loginAttempt.length();
        String[] choice = new String[length];
        boolean[] feasible = new boolean[length + 1];
        feasible[length] = true;
        for (int start = length - 1; start >= 0; start--) {
            for (String token : passwords) {
                int end = start + token.length();
                if (end <= length && feasible[end] && loginAttempt.startsWith(token, start)) {
                    feasible[start] = true;
                    choice[start] = token;
                    break;
                }
            }
        }
        if (!feasible[0]) {
            return "WRONG PASSWORD";
        }
        StringJoiner answer = new StringJoiner(" ");
        for (int start = 0; start < length; ) {
            String token = choice[start];
            answer.add(token);
            start += token.length();
        }
        return answer.toString();
    }
}
```

## 11. Code walkthrough

- startsWith at an offset checks the token directly against the target.
- Checking the endpoint first avoids an out-of-range DP lookup.
- StringJoiner places one separator between emitted words without trailing whitespace.

## 12. Detailed dry run

### Input

```text
1
3
abc ab cd
abcd
```

### Initial state

Length is 4. Feasible[4] is true and other offsets start false.

### Step-by-step execution

| Step | Current element/state | Operation | Updated state | Result |
|---:|---|---|---|---|
| 1 | Offset 3 | No allowed token matches d | feasible[3]=false | — |
| 2 | Offset 2 | cd matches and reaches offset 4 | choice[2]=cd | Feasible |
| 3 | Offset 1 | No word begins at b | feasible[1]=false | — |
| 4 | Offset 0 | abc ends at infeasible 3; ab reaches feasible 2 | choice[0]=ab | ab cd |

### Final output

```text
ab cd
```

## 13. Proof of correctness

An empty suffix is exactly the concatenation of no words. Inductively take any nonempty suffix at i. A valid decomposition begins with an allowed word matching at i, after which its remainder starts later and must be feasible. Conversely a matching word followed by a feasible suffix forms a valid decomposition. All later states are known when i is processed, so the table records the equivalence. Following stored choices moves strictly forward and reaches the known feasible empty suffix.

## 14. Time and space complexity analysis

### Time complexity

L is the target length, n the number of allowed words and W their maximum length. The table tests at most n words at each offset with O(W) comparisons, O(LnW), followed by linear reconstruction.

### Space complexity

Two offset arrays use O(L) auxiliary storage; the returned spaced string also takes O(L) output space.

### Approach comparison

| Approach | Time | Auxiliary space | Trade-off |
|---|---|---|---|
| Baseline | O(W·nᴸ) upper bound | O(L) | Natural independent small-case model |
| Memoized word break | O(L·n·W) | O(L) | May compute fewer suffix states |
| Recommended | O(L·n·W) | O(L) | Eliminates repeated exploration of impossible suffixes |

## 15. Edge cases and boundary conditions

- A complete word match is a valid decomposition.
- A single missing suffix character can make all earlier branches fail.
- A word can appear more than once in a valid result.

## 16. Test cases and expected results

The fixtures below ran locally on all three Java runtimes. Input and output cells preserve line order.

| Test case | Input | Expected output | Purpose | Verification |
|---|---|---|---|---|
| TC01 | 3<br>6<br>because can do must we what<br>wedowhatwemustbecausewecan<br>2<br>hello planet<br>helloworld<br>3<br>ab abcd cd<br>abcd | we do what we must because we can<br>WRONG PASSWORD<br>ab cd | Official sample | TESTED |
| TC02 | 3<br>4<br>ozkxyhkcst xvglh hpdnb zfzahm<br>zfzahm<br>4<br>gurwgrb maqz holpkhqx aowypvopu<br>gurwgrb<br>10<br>a aa aaa aaaa aaaaa aaaaaa aaaaaaa aaaaaaaa aaaaaaaaa aaaaaaaaaa<br>aaaaaaaaaab | zfzahm<br>gurwgrb<br>WRONG PASSWORD | Official sample | TESTED |
| TC03 | 1<br>1<br>go<br>gogo | go go | Reuse the same token | TESTED |
| TC04 | 1<br>2<br>ab aa<br>aba | WRONG PASSWORD | Matched prefix but impossible remainder | TESTED |
| TC05 | 1<br>2<br>a cat<br>cat | cat | One exact token | TESTED |
| TC06 | 1<br>3<br>abc ab cd<br>abcd | ab cd | Detailed dry run | TESTED |
| TC07 | Maximum-length ambiguous prefix and impossible suffix (generated) | WRONG PASSWORD | Maximum-length ambiguous prefix and impossible suffix | TESTED |

## 17. Common mistakes and interview pitfalls

- Taking the first matching prefix without checking its remainder can fail despite a valid alternative.
- Memoizing words rather than positions misses that the same word may work in one context but not another.
- Changing token order can select a different valid decomposition than the canonical example.

## 18. Interview follow-up questions and answers

- **How would you count all segmentations?** Sum the number of segmentations from every feasible next offset instead of retaining the first.
- **How would you minimize the number of tokens?** Store the fewest words needed for each suffix with an argmin choice.
- **What if the dictionary were very large?** Use a trie to find matching words from each start without scanning all words.

## 19. Key takeaways and revision notes

Decide suffix feasibility before committing to a prefix match, and keep a witness for reconstruction.

- Time O(L·n·W).
- Auxiliary space O(L).

## 20. References and validation status

- Official specification and Java starter. [HackerRank — Password Cracker](https://www.hackerrank.com/challenges/password-cracker/problem)
- **VERIFIED**. The public statement and Java submission contract agree for the implemented behavior.
- **COMPILED**. JDK 17 compiled the code in Java 8 and Java 17 release modes.
- **TESTED**. 2 official sample or worked-example fixture(s), 3 additional fixture(s), the dry run and 1 stress or numeric-width fixture(s) passed on each of Java 8, 17 and 21.
- **DIFFERENTIAL_TESTED**. 100 generated comparisons passed on each JVM with seed 1729. The reference used memoized recursive prefix selection in the given token order.
- HackerRank acceptance **UNVERIFIED**. No platform submission was made.
