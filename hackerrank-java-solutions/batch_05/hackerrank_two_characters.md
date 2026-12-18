# Problem 104: Two Characters

## 1. Problem overview

| Attribute | Details |
|---|---|
| Problem number | 104 |
| Platform | HackerRank |
| Problem title | Two Characters |
| Difficulty | Easy |
| Category | Strings |
| Primary pattern | Enumerate letter pairs and scan |
| Secondary patterns | Frequency pruning |
| Data structures | Fixed frequency array, previous-character state |
| Programming language | Java |
| Java compatibility | Java 17 target, tested on Java 8, 17 and 21 |
| Optimal time complexity | O(U²n) |
| Auxiliary space complexity | O(U) |
| Problem URL | [Official challenge](https://www.hackerrank.com/challenges/two-characters/problem) |
| Verification status | Verified |

## 2. Problem statement

Delete all occurrences of any letters you choose. The remaining string must use exactly two distinct letters and strictly alternate between them. Return the greatest possible length, or 0 when no pair works.

## 3. Constraints

The string has 1–1,000 lowercase English letters. The alphabet U is 26, so there are at most 325 unordered pairs. Retaining two letters fixes all their positions.

## 4. Input and output format

### Input format

Read the string length and then the string on the next line.

### Output format

Return the greatest achievable length as int. The driver writes the result.

### Function signature

```java
public static int alternate(String s)
```

### Sample input

Official sample.

```text
10
beabeefeab
```

### Sample output

```text
5
```

### Sample explanation

Keeping a and b in beabeefeab produces babab, of length 5.

## 5. Interview explanation

I can choose which letters survive, but within a chosen pair I have no further decisions. I therefore enumerate unordered letter pairs instead of enumerating subsequences. For a pair I scan the original string, ignoring every other letter, and reject as soon as two retained neighbors match. The potential length is the sum of the two frequencies. I skip candidates that cannot improve the best answer, that have a missing letter or whose frequencies differ by more than one. That last condition is necessary for alternation, but the scan still checks the actual order. With only 26 letters, I can make those scans without building any candidate strings. The worst case is alphabet-size squared times the input length, with only the frequency table as auxiliary storage. That suits this fixed alphabet and short string.

## 6. Algorithmic intuition and pattern recognition

When deletions act on character types, the search domain is alphabet subsets. Exactly two surviving types means a pair search, and only consecutive kept characters determine its validity.

## 7. Approach 1 — Brute-force solution

### Intuition

Build the filtered candidate string for each letter pair, then scan it for alternating neighbors.

### Algorithm

1. Enumerate pairs of present letters.
2. Build the string retaining those two types.
3. Check its adjacent characters and maximize length.

### Pseudocode

```text
for each pair a,b:
    candidate = filter s to a and b
    if every adjacent pair differs: maximize length
```

### Complexity

Time O(U²n). Auxiliary space O(n + U).

### Limitations

Building many candidate strings allocates temporary buffers, including for pairs that fail early.

## 8. Approach 2 — Improved solution

A frequency-only pass can exclude impossible pairs before any scan.

Time O(n + U²) for filtering. Auxiliary space O(U). This is a screening stage. Equal counts alone can still leave adjacent identical letters after filtering.

## 9. Approach 3 — Optimal solution

### 9.1 Core insight

A pair’s retained string can be validated in place by remembering only the previous retained character.

### 9.2 Algorithm

1. Count each letter in the input.
2. Consider every pair with both letters present and frequencies within one of each other.
3. Skip pairs whose total cannot beat the best.
4. Scan the survivors conceptually and update the maximum if no adjacent retained letters match.

### 9.3 Data structure selection

The frequency array identifies viable pairs. A character variable replaces a temporary filtered string.

### 9.4 Pseudocode

```text
frequencies = count input
best = 0
for unordered a,b:
    if present and possible and count[a]+count[b] > best:
        if filtered order alternates: best = count[a]+count[b]
return best
```

### 9.5 Algorithm visualization

Section 12 traces the retained and skipped characters for the best pair in the worked input.

## 10. Optimal Java code solution

Replace the supplied `Result` class with the class below. Put its imports with the starter imports and retain the supplied driver.

```java
class Result {
    public static int alternate(String s) {
        int[] frequency = new int[26];
        for (int i = 0; i < s.length(); i++) {
            frequency[s.charAt(i) - 'a']++;
        }

        int longest = 0;
        for (int first = 0; first < 26; first++) {
            for (int second = first + 1; second < 26; second++) {
                int length = frequency[first] + frequency[second];
                if (frequency[first] == 0 || frequency[second] == 0 || length <= longest
                        || Math.abs(frequency[first] - frequency[second]) > 1) {
                    continue;
                }
                if (alternates(s, (char) ('a' + first), (char) ('a' + second))) {
                    longest = length;
                }
            }
        }
        return longest;
    }

    private static boolean alternates(String s, char first, char second) {
        char previous = 0;
        for (int i = 0; i < s.length(); i++) {
            char current = s.charAt(i);
            if (current == first || current == second) {
                if (current == previous) {
                    return false;
                }
                previous = current;
            }
        }
        return true;
    }
}
```

## 11. Code walkthrough

- The two nested loops visit each pair of letters once.
- Frequency checks precede the scan so impossible or inferior pairs need no additional processing.
- alternates updates previous only on characters of the chosen pair.

## 12. Detailed dry run

### Input

```text
7
acbacba
```

### Initial state

The frequencies are a=3, b=2, c=2. The best length starts at zero.

### Step-by-step execution

| Step | Current element/state | Operation | Updated state | Result |
|---:|---|---|---|---|
| 1 | Pair a,b | Skip both c characters | Retained a,b,a,b,a | Best 5 |
| 2 | Pair a,c | Candidate length 5 equals current best, so skip scan | Best unchanged | 5 |
| 3 | Pair b,c | Candidate length 4, so skip scan | Best unchanged | 5 |

### Final output

```text
5
```

## 13. Proof of correctness

Each legal result corresponds to exactly one unordered pair of present letters, and its order equals the original string filtered to that pair. The frequency difference in an alternating string is at most one, so frequency pruning removes no valid winner. The scan checks every adjacency in the filtered order. Pruning by candidate length cannot skip a strict improvement. The maximum over the validated pairs is therefore the desired answer.

## 14. Time and space complexity analysis

### Time complexity

n is the length and U is the alphabet size. Frequency counting is O(n), pair screening is O(U²), and each surviving scan costs O(n). Worst-case time is O(U²n). With U fixed to 26 this scales linearly with n.

### Space complexity

Frequency storage costs O(U). Each scan keeps two letter identifiers and one previous character, and the returned answer is scalar.

### Approach comparison

| Approach | Time | Auxiliary space | Trade-off |
|---|---|---|---|
| Baseline | O(U²n) | O(n + U) | Explicit candidates aid debugging |
| Frequency filter | O(n + U²) for filtering | O(U) | Prunes candidates before exact validation |
| Recommended | O(U²n) | O(U) | Avoids constructing filtered strings |

## 15. Edge cases and boundary conditions

- A one-letter string cannot supply a pair.
- A frequency difference greater than one rules out alternation.
- Interleaving deleted letters does not interrupt the retained adjacency.

## 16. Test cases and expected results

The fixtures below ran locally on all three Java runtimes. Input and output cells preserve line order.

| Test case | Input | Expected output | Purpose | Verification |
|---|---|---|---|---|
| TC01 | 10<br>beabeefeab | 5 | Official sample | TESTED |
| TC02 | 1<br>a | 0 | Minimum length | TESTED |
| TC03 | 4<br>aabb | 0 | Equal counts in invalid order | TESTED |
| TC04 | 2<br>ab | 2 | Two distinct letters | TESTED |
| TC05 | 5<br>aaaab | 0 | A frequency imbalance | TESTED |
| TC06 | 7<br>acbacba | 5 | Detailed dry run | TESTED |
| TC07 | Maximum alternating length (generated) | 1000 | Maximum alternating length | TESTED |

## 17. Common mistakes and interview pitfalls

- Checking adjacency before filtering can miss repeated neighbors separated by a deleted letter.
- Allowing deletion of individual occurrences changes the problem. All occurrences of a retained letter stay.
- A pair with only one present letter must be excluded even if its retained sequence has length one.

## 18. Interview follow-up questions and answers

- **Would a streaming solution be possible?** Track previous letter and validity for every pair, updating pairs that contain the new symbol.
- **What if three symbols were required in a repeating cycle?** Enumerate triples for a small alphabet and check the retained order against its repeating period.
- **Can the scan stop early?** Yes. Once a retained adjacency repeats, no later character can fix it.

## 19. Key takeaways and revision notes

The pair determines the subsequence. Compare retained neighbors, and use frequency checks to avoid unnecessary scans.

- Time O(U²n).
- Auxiliary space O(U).

## 20. References and validation status

- Official specification and Java starter. [HackerRank — Two Characters](https://www.hackerrank.com/challenges/two-characters/problem)
- **VERIFIED**. The public statement and Java submission contract agree for the implemented behavior.
- **COMPILED**. JDK 17 compiled the code in Java 8 and Java 17 release modes.
- **TESTED**. 1 official sample fixture(s), 4 additional fixture(s), the dry run and 1 stress or numeric-width fixture(s) passed on each of Java 8, 17 and 21.
- **DIFFERENTIAL_TESTED**. 100 generated comparisons passed on each JVM with seed 1729. The reference used materialized filtered strings followed by adjacency checks.
- HackerRank acceptance **UNVERIFIED**. No platform submission was made.
