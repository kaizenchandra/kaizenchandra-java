# Problem 10: Hash Tables: Ransom Note

## 1. Problem overview

| Attribute | Details |
|---|---|
| Problem number | 10 |
| Platform | HackerRank |
| Problem title | Hash Tables: Ransom Note |
| Difficulty | Easy |
| Category | Hashing |
| Primary pattern | Multiset containment |
| Secondary patterns | Frequency counting |
| Data structures | HashMap of word counts |
| Programming language | Java |
| Java compatibility | Java 17 target. Execution checked on Java 8, 17 and 21. |
| Optimal time complexity | O(L) expected |
| Auxiliary space complexity | O(u) |
| Problem URL | [Official HackerRank challenge](https://www.hackerrank.com/challenges/ctci-ransom-note/problem) |
| Verification status | Partial |

## 2. Problem statement

Determine whether the available magazine words can supply every requested note word. Consume a whole occurrence per match. Matching is case sensitive and order is irrelevant.

## 3. Constraints

- 1 ≤ m,n ≤ 30,000.
- The written word length bound is 1 through 5. Official samples include longer words.
- Words consist of English letters, with both cases allowed.

A unique-word set loses multiplicity. Hashing can count occurrences while preserving the original spelling.

## 4. Input and output format

### Input format

Read m and n, magazine words on the next line, then note words.

### Output format

Print exactly `Yes` or `No` on its own line.

### Function signature


```java
public static void checkMagazine(List<String> magazine, List<String> note)
```

The first official example is shown below.

### Sample input


```text
6 4
give me one grand today night
give one grand today
```

### Sample output


```text
Yes
```

### Sample explanation

The first magazine contains all four requested words with sufficient multiplicity.

## 5. Interview explanation

This is multiset containment. A scan for each requested word would need to remember which occurrences were already consumed and could do thousands of redundant comparisons. I count the magazine words by exact spelling in a hash map. For each note word, I look up its remaining number of copies. When it is zero I know we cannot fulfill the note, and otherwise I decrement it. The invariant is that the map holds the original supply minus the fulfilled requests. Because exact words are interchangeable within their own group, choosing any occurrence preserves future options. The expected work is linear in total input characters with space for distinct magazine words. For repeated words I distinguish a missing spelling from an exhausted supply only conceptually. Both mean the next copy cannot be matched, and either condition yields No.

## 6. Algorithmic intuition and pattern recognition

The requirement to use each occurrence once turns membership checking into inventory accounting. Hash exact tokens and decrement their capacities.

## 7. Approach 1 — Brute-force solution

### Intuition

Search unused magazine occurrences for each note token.

### Algorithm

1. Mark magazine indices initially unused.
2. Find and mark one exact occurrence for each request.
3. Fail if any search finds none.

### Pseudocode


```text
for word in note:
    find an unused magazine token equal to word
    if missing: print No and stop
    mark its index used
print Yes
```

### Complexity

- Time O(mnℓ).
- Auxiliary space O(m).

### Limitations

Repeats token comparisons.

## 8. Approach 2 — Improved solution

Sort copies of the two token lists, then use two pointers to consume each sorted note occurrence with a matching magazine occurrence. Worst-case time is O(ℓ(m log m + n log n)) with O(m + n) reference storage.

## 9. Approach 3 — Optimal solution

### 9.1 Core insight

Every exact spelling is an independent count. Matching an occurrence of one token never affects another.

### 9.2 Algorithm

1. Count magazine tokens exactly as supplied.
2. For each note token, reject if no copies remain.
3. Otherwise decrement its count or remove it at zero.
4. Print Yes after all requests succeed.

### 9.3 Data structure selection

HashMap maps case-sensitive strings to remaining counts. String keys are references to existing tokens.

### 9.4 Pseudocode


```text
count all words in magazine
for word in note:
    if count[word] is absent or zero: print No and return
    consume one copy
print Yes
```

### 9.5 Algorithm visualization

The state transitions are shown in the dry-run table in section 12.

## 10. Optimal Java code solution

Replace the starter `Result` class with this class. Keep the supplied `Solution` driver. 


```java
import java.util.HashMap;
import java.util.List;
import java.util.Map;

class Result {
    public static void checkMagazine(List<String> magazine, List<String> note) {
        if (note.size() > magazine.size()) {
            System.out.println("No");
            return;
        }
        Map<String, Integer> remaining = new HashMap<>();
        for (String word : magazine) {
            remaining.merge(word, 1, Integer::sum);
        }
        for (String word : note) {
            Integer count = remaining.get(word);
            if (count == null) {
                System.out.println("No");
                return;
            }
            if (count == 1) {
                remaining.remove(word);
            } else {
                remaining.put(word, count - 1);
            }
        }
        System.out.println("Yes");
    }
}
```

## 11. Code walkthrough

A size check short-circuits when there are fewer tokens than requests. Removing a count at one keeps exhausted keys out of the map while preserving other inventory.

## 12. Detailed dry run

### Input


```text
6 4
red blue red RED green blue
blue red red green
```

### Initial state

Supply is red=2, blue=2, RED=1 and green=1.

### Step-by-step execution

| Token | Copies before | Change | Supply after |
|---|---|---|---|
| blue | 2 | Decrement | red=2, blue=1, RED=1, green=1 |
| red | 2 | Decrement | red=1, blue=1, RED=1, green=1 |
| red | 1 | Remove | blue=1, RED=1, green=1 |
| green | 1 | Remove | blue=1, RED=1 |

### Final output


```text
Yes
```

## 13. Proof of correctness

Before each request, every map entry is the original supply for that spelling minus previously consumed copies. A positive count permits the request and decrementing preserves the invariant. A missing key proves there are more requests of that spelling than copies, so no rearrangement can succeed. Finishing all requests witnesses a complete allocation.

## 14. Time and space complexity analysis

Let m and n be token counts, ℓ the maximum word length, L the total number of characters, and u the number of distinct magazine words.

### Time complexity

Expected hash operations cost constant per token aside from O(ℓ) hashing and comparisons. Summed over input the expected cost is O(L). Collisions can increase lookup cost.

### Space complexity

The map uses O(u) entries and reuses the supplied string references. Inputs and the printed constant-sized result are separate.

### Approach comparison

| Approach | Time complexity | Auxiliary space | Advantages | Limitations |
|---|---|---|---|---|
| Baseline | O(mnℓ) | O(m) | Models each individual copy | Repeats token comparisons. |
| Sort and merge | O(ℓ(m log m + n log n)) | O(m + n) | Uses ordered comparisons | Sorts before consuming |
| Recommended | O(L) expected | O(u) | Preserves token multiplicities | Depends on hash-table behavior |

## 15. Edge cases and boundary conditions

- Same spelling with different case is distinct.
- Requests can exceed supply even when each spelling appears.
- A note length above magazine length fails immediately.

## 16. Test cases and expected results

A slash in the input or output column separates lines. Every listed case was executed locally through the HackerRank Java 8 starter driver. Additional examples were independently derived before execution.

| Test case | Input | Expected output | Purpose | Verification |
|---|---|---|---|---|
| TC01 | `6 4 / give me one grand today night / give one grand today` | `Yes` | Official sample 1 | TESTED |
| TC02 | Second official sample (repeated request) | `No` | Official sample 2 | TESTED |
| TC03 | Third official sample (missing word) | `No` | Official sample 3 | TESTED |
| TC04 | `1 1 / a / a` | `Yes` | Smallest match | TESTED |
| TC05 | `1 1 / a / A` | `No` | Case mismatch | TESTED |

## 17. Common mistakes and interview pitfalls

- A set ignores multiplicity.
- Using lowercase normalization changes the contract.
- Output capitalization is Yes or No.

## 18. Interview follow-up questions and answers

- Can you avoid holding magazine words that are never requested? Count demands first and decrement them while reading supply.
- Can you stream the note? Yes, once supply counts have been built.
- Can two shorter words form a requested word? No, token boundaries are part of the match.

## 19. Key takeaways and revision notes

Model whole-word reuse as a count of remaining copies. Time O(L) expected, auxiliary space O(u).

## 20. References and validation status

- Specification **PARTIAL**. The official constraints give length 1 through 5, but the sample includes words such as `coconuts`. The implementation and Java starter accept those sample words. [HackerRank challenge](https://www.hackerrank.com/challenges/ctci-ransom-note/problem).
- Java **COMPILED**. JDK 17 built the assembled starter with both `--release 8` and `--release 17`. The Java 8 build ran on JDK 8. The Java 17 build ran on JDK 17 and JDK 21.
- Official samples **TESTED**. 3 official sample input/output sets passed.
- Additional cases **TESTED**. 2 table cases and the dry run passed. 1 stress cases passed.
- Differential testing **DIFFERENTIAL_TESTED**. 100 generated stdin cases matched an independent reference using seed 1729. Reference method — Greedy removal of exact word occurrences from a mutable list.
- HackerRank submission **UNVERIFIED**. No submission was made.
- Java reference. [Java 17 HashMap API and complexity assumptions](https://docs.oracle.com/en/java/javase/17/docs/api/java.base/java/util/HashMap.html).
