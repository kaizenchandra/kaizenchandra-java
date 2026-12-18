# Problem 11: Sherlock and Anagrams

## 1. Problem overview

| Attribute | Details |
|---|---|
| Problem number | 11 |
| Platform | HackerRank |
| Problem title | Sherlock and Anagrams |
| Difficulty | Medium |
| Category | Hashing |
| Primary pattern | Frequency signatures |
| Secondary patterns | Sliding window and pair counting |
| Data structures | Character count vector and frequency map |
| Programming language | Java |
| Java compatibility | Java 17 target. Execution checked on Java 8, 17 and 21. |
| Optimal time complexity | O(σn²) expected |
| Auxiliary space complexity | O(σn) |
| Problem URL | [Official HackerRank challenge](https://www.hackerrank.com/challenges/sherlock-and-anagrams/problem) |
| Verification status | Verified |

## 2. Problem statement

Count unordered pairs of distinct substring occurrences whose letters can be rearranged into one another. Substrings may overlap.

## 3. Constraints

- 1 ≤ q ≤ 10.
- 2 ≤ n ≤ 100.
- Only lowercase English letters occur.

Enumerating all windows is practical. Pairing every pair explicitly wastes work. Identical-letter input maximizes the result at C(101,3) = 166,650, which fits int.

## 4. Input and output format

### Input format

Read q then one string per query.

### Output format

Return the number of anagrammatic substring pairs for the current string.

### Function signature


```java
public static int sherlockAndAnagrams(String s)
```

The first official example is shown below.

### Sample input


```text
2
abba
abcd
```

### Sample output


```text
4
0
```

### Sample explanation

For abba, single letters contribute two pairs, length two contributes one and length three contributes one. abcd has zero pairs.

## 5. Interview explanation

For two substrings to be anagrams, they need identical counts for every letter. Comparing pairs of substrings repeats that same information many times. I group windows by length and use a sliding frequency vector as their signature. For every new window, the number of previously seen windows with that signature is exactly the number of new pairs it creates. I add that count before updating the signature’s frequency. Processing by length lets me discard the map after each pass, because different lengths cannot match. With the fixed alphabet this gives expected quadratic time and linear auxiliary space in the string length. If a signature appears three times, its successive contributions are zero, one and two. That example shows why adding the previous count counts all three unordered pairs.

## 6. Algorithmic intuition and pattern recognition

Group objects by the invariant that defines equivalence. Add the prior group size on arrival to count unordered pairs once, including overlaps.

## 7. Approach 1 — Brute-force solution

### Intuition

Compare substring pairs of the same length.

### Algorithm

1. For each length enumerate distinct pairs of start indices.
2. Count both substring multisets.
3. Increment the result on equality.

### Pseudocode


```text
for length in 1..n:
    for each pair of starts i < j:
        if frequency vectors of the windows match: answer++
```

### Complexity

- Time O(n⁴).
- Auxiliary space O(σ).

### Limitations

Up to cubic pairs, each taking up to linear work.

## 8. Approach 2 — Improved solution

Sort the characters of each window and hash the sorted sequence, resetting the map at each length. Worst-case sort work is O(n³ log n) and peak key storage is O(n²).

## 9. Approach 3 — Optimal solution

### 9.1 Core insight

A 26-entry count vector completely characterizes anagrams. Updating one window needs one outgoing and one incoming letter.

### 9.2 Algorithm

1. For each length below n, initialize the first count vector and an empty map.
2. For every window, snapshot the counts, add prior matches, and increment its map count.
3. Slide by updating the two affected entries and discard the map at the next length.

### 9.3 Data structure selection

A char array of counts fits the verified upper bound of 100. Constructing a String from it creates an immutable exact key with 26 positions.

### 9.4 Pseudocode


```text
for length = 1..n-1:
    initialize counts for the first window
    clear seen
    for each window of this length:
        key = immutable snapshot of counts
        answer += seen[key]
        seen[key] += 1
        if another window exists: slide counts
return answer
```

### 9.5 Algorithm visualization

The state transitions are shown in the dry-run table in section 12.

## 10. Optimal Java code solution

Replace the starter `Result` class with this class. Keep the supplied `Solution` driver. 


```java
import java.util.HashMap;
import java.util.Map;

class Result {
    public static int sherlockAndAnagrams(String s) {
        int pairs = 0;
        for (int length = 1; length < s.length(); length++) {
            char[] counts = new char[26];
            for (int i = 0; i < length; i++) {
                counts[s.charAt(i) - 'a']++;
            }
            Map<String, Integer> seen = new HashMap<>();
            for (int start = 0; start + length <= s.length(); start++) {
                String signature = new String(counts);
                int previous = seen.getOrDefault(signature, 0);
                pairs += previous;
                seen.put(signature, previous + 1);

                int next = start + length;
                if (next < s.length()) {
                    counts[s.charAt(start) - 'a']--;
                    counts[s.charAt(next) - 'a']++;
                }
            }
        }
        return pairs;
    }
}
```

## 11. Code walkthrough

At each length every start position is visited. Each key stores count values, including NUL for absent letters. Java String equality uses the entire sequence, so these are ordinary valid key contents.

## 12. Detailed dry run

### Input


```text
1
abba
```

### Initial state

The result is zero and the map resets for every length.

### Step-by-step execution

| Length | Windows in visitation order | Earlier matching counts | Cumulative answer |
|---|---|---|---|
| 1 | a, b, b, a | 0, 0, 1, 1 | 2 |
| 2 | ab, bb, ba | 0, 0, 1 | 3 |
| 3 | abb, bba | 0, 1 | 4 |

### Final output


```text
4
```

## 13. Proof of correctness

The sliding updates make each signature equal to the window’s exact counts. Two occurrences are anagrams exactly when those signatures agree. On each window, the map counts precisely the earlier occurrences of that length by signature. Adding the earlier count therefore creates one contribution for every unordered pair at its later start. Cross-length pairs cannot match, and length n has only one occurrence.

## 14. Time and space complexity analysis

Let n be string length and σ be the alphabet size (26).

### Time complexity

There are Θ(n²) windows. Snapshotting and hashing takes O(σ) per window, with expected constant dictionary work aside from key operations. Initialization and sliding take O(n²) additional work.

### Space complexity

At one length there are at most n keys of σ characters and one mutable σ-cell vector. This is O(σn) peak auxiliary space.

### Approach comparison

| Approach | Time complexity | Auxiliary space | Advantages | Limitations |
|---|---|---|---|---|
| Baseline | O(n⁴) | O(σ) | Direct pairwise check | Up to cubic pairs, each taking up to linear work. |
| Sorted string keys | O(n³ log n) | O(n²) | Canonical key without a bounded alphabet | Repeated sorting and larger keys |
| Recommended | O(σn²) expected | O(σn) | Reuses neighboring window counts | Allocates immutable keys |

## 15. Edge cases and boundary conditions

- Two identical letters contribute one pair.
- Matching windows may overlap.
- All-identical input maximizes the answer.
- A length-n window cannot pair with itself.

## 16. Test cases and expected results

A slash in the input or output column separates lines. Every listed case was executed locally through the HackerRank Java 8 starter driver. Additional examples were independently derived before execution.

| Test case | Input | Expected output | Purpose | Verification |
|---|---|---|---|---|
| TC01 | `2 / abba / abcd` | `4 / 0` | Official sample 1 | TESTED |
| TC02 | `2 / ifailuhkqq / kkkk` | `3 / 10` | Official sample 2 | TESTED |
| TC03 | `1 / cdcd` | `5` | Official sample 3 | TESTED |
| TC04 | `1 / aa` | `1` | Two equal letters | TESTED |
| TC05 | `1 / aba` | `2` | Overlapping pair behavior | TESTED |

## 17. Common mistakes and interview pitfalls

- Using the mutable count array as a hash key loses value equality or safe mutation.
- Incrementing seen before adding its value counts a self-pair.
- Different start positions still matter for identical substrings.

## 18. Interview follow-up questions and answers

- Can you use prefix counts? Yes, extract each 26-entry signature by subtracting two prefix vectors.
- How would Unicode change this? Use a canonical sparse key or compress the observed alphabet.
- How can you count after grouping? Each signature with k occurrences contributes k(k − 1)/2.

## 19. Key takeaways and revision notes

Canonical counts plus prior multiplicity count every anagram pair once. Time O(σn²) expected, auxiliary space O(σn).

## 20. References and validation status

- Specification **VERIFIED**. The canonical challenge page supplies the statement, constraints, samples, and Java 8 starter. [HackerRank challenge](https://www.hackerrank.com/challenges/sherlock-and-anagrams/problem).
- Java **COMPILED**. JDK 17 built the assembled starter with both `--release 8` and `--release 17`. The Java 8 build ran on JDK 8. The Java 17 build ran on JDK 17 and JDK 21.
- Official samples **TESTED**. 3 official sample input/output sets passed.
- Additional cases **TESTED**. 2 table cases and the dry run passed. 1 stress cases passed.
- Differential testing **DIFFERENTIAL_TESTED**. 100 generated stdin cases matched an independent reference using seed 1729. Reference method — Sorting every substring and explicitly comparing same-length pairs.
- HackerRank submission **UNVERIFIED**. No submission was made.
- Java reference. [Java 17 HashMap API and complexity assumptions](https://docs.oracle.com/en/java/javase/17/docs/api/java.base/java/util/HashMap.html).
