# Problem 76: Sparse Arrays

## 1. Problem overview

| Attribute | Details |
|---|---|
| Problem number | 76 |
| Platform | HackerRank |
| Problem title | Sparse Arrays |
| Difficulty | Medium |
| Category | Hashing |
| Primary pattern | Frequency map |
| Secondary patterns | Exact equality and query batching |
| Data structures | HashMap and result list |
| Programming language | Java |
| Java compatibility | Java 17 target. Executed locally on Java 8, 17, and 21. |
| Optimal time complexity | O((n + q)L) expected |
| Auxiliary space complexity | O(u) excluding output |
| Problem URL | [Official HackerRank challenge](https://www.hackerrank.com/challenges/sparse-arrays/problem) |
| Verification status | Verified |

## 2. Problem statement

For each query string return the number of exact occurrences in the input list. Preserve query order and return zero for a missing string.

## 3. Constraints

- 1 ≤ n,q ≤ 1,000.
- Input and query string lengths are 1 through 20.

Precomputing frequencies makes repeated queries cheap. String equality is exact, so a prefix of an input word does not count.

## 4. Input and output format

### Input format

Read n, then n string lines, then q, then q query lines.

### Output format

Return one integer per query. The driver writes them on separate lines.

### Function signature

```java
public static List<Integer> matchingStrings(List<String> stringList, List<String> queries)
```

### Sample input

The first official sample is shown below.

```text
4
aba
baba
aba
xzxb
3
aba
xzxb
ab
```

### Sample output

```text
2
1
0
```

### Sample explanation

Two entries equal aba and one equals xzxb. No entry equals ab.

## 5. Interview explanation

I describe it as repeated equality counting. The direct solution scans all of the input strings for every query, which repeats the same comparisons. I make one pass to build a map from each distinct string to its multiplicity. A second pass answers each query from its count, using zero when the map has no entry. That naturally preserves the order of the queries and does not collapse repeated queries into one output. A hash lookup is expected constant time in the number of keys, plus the work of hashing or comparing the string characters. Since strings are short here, the algorithm is expected linear in the number of inputs plus queries. Repeated queries reuse the cached count and still produce a result at every query position.

## 6. Algorithmic intuition and pattern recognition

Repeated exact-match questions are a signal to index the input. Use counts rather than a set when multiplicity matters.

## 7. Approach 1 — Brute-force solution

### Intuition

Scan the input for each query.

### Algorithm

1. Take the next query.
2. Compare against every input string.
3. Append the number of exact matches.

### Pseudocode

```text
for query in queries:
    count equal input strings
```

### Complexity

- Time O(nqL).
- Auxiliary space O(1) excluding output.

### Limitations

Recounts a string each time it is queried.

## 8. Approach 2 — Improved solution

An ordered map gives deterministic logarithmic lookup and can also help when an ordered key range is needed. No ordering by key is needed for this contract.

## 9. Approach 3 — Optimal solution

### 9.1 Core insight

A query depends only on the precomputed multiplicity of its entire string.

### 9.2 Algorithm

1. Build a frequency map.
2. Read queries in order and retrieve their counts with a default of zero.
3. Return the accumulated results.

### 9.3 Data structure selection

HashMap maps existing string references to counts. A pre-sized list stores the query results.

### 9.4 Pseudocode

```text
for s in strings: frequency[s]++
for q in queries: append frequency.getOrDefault(q,0)
```

### 9.5 Algorithm visualization

The problem-specific trace in section 12 shows the state transitions.

## 10. Optimal Java code solution

Replace the supplied Result class and keep the driver. Put any imports above the class. 

```java
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

class Result {
    public static List<Integer> matchingStrings(List<String> stringList, List<String> queries) {
        Map<String, Integer> frequency = new HashMap<>();
        for (String word : stringList) {
            frequency.merge(word, 1, Integer::sum);
        }

        List<Integer> answer = new ArrayList<>(queries.size());
        for (String query : queries) {
            answer.add(frequency.getOrDefault(query, 0));
        }
        return answer;
    }
}
```

## 11. Code walkthrough

Map.merge increments an existing count or starts at one. getOrDefault leaves the map unchanged on a miss.

## 12. Detailed dry run

### Input

```text
5
ab
abc
ab
z
abc
4
abc
a
ab
abc
```

### Initial state

The map is {ab:2, abc:2, z:1}.

### Step-by-step execution

| Query | Lookup | Results |
|---|---|---|
| abc | 2 | [2] |
| a | absent | [2,0] |
| ab | 2 | [2,0,2] |
| abc | 2 | [2,0,2,2] |

### Final output

```text
2
0
2
2
```

## 13. Proof of correctness

After processing the first i input strings, each map entry equals its count among those i strings. This holds for the empty map and is preserved by incrementing exactly the newly encountered word. Therefore lookup returns the full exact count, or zero for absent keys. Appending once per query in its original order gives the required list.

## 14. Time and space complexity analysis

n and q are the input and query counts, L is the maximum key length, and u is the number of distinct input strings.

### Time complexity

With expected constant-time dictionary operations by key count, string work gives O((n+q)L) in the worst character-length case. For fixed L≤20 this is expected O(n+q).

### Space complexity

The map has O(u) entries and reuses input keys. The q result entries are output space.

### Approach comparison

| Approach | Time | Auxiliary space | Advantages | Limitations |
|---|---|---|---|---|
| Baseline | O(nqL) | O(1) excluding output | Direct correctness reference | Recounts a string each time it is queried. |
| Ordered map | O((n+q)L log(u+1)) | O(u) | Deterministic lookup bound | Pays for key ordering |
| Recommended | O((n + q)L) expected | O(u) excluding output | A query depends only on the precomputed multiplicity of its entire string. | Uses the verified input contract |

## 15. Edge cases and boundary conditions

- A single missing query gives zero.
- Identical query strings repeat their output count.
- A prefix and a longer word are different keys.

## 16. Test cases and expected results

Slashes in test inputs and outputs separate lines. Additional expected results were independently derived and then compared through the Java driver.

| Test | Input | Expected output | Purpose | Verification |
|---|---|---|---|---|
| TC01 | `4 / aba / baba / aba / xzxb / 3 / aba / xzxb / ab` | `2 / 1 / 0` | Official sample 1 | TESTED |
| TC02 | `3 / def / de / fgh / 3 / de / lmn / fgh` | `1 / 0 / 1` | Official sample 2 | TESTED |
| TC03 | Official sample 3 on the linked challenge page | `1 / 3 / 4 / 3 / 2` | Official sample 3 | TESTED |
| TC04 | `1 / z / 1 / a` | `0` | Single missing | TESTED |
| TC05 | `2 / ab / ab / 3 / ab / a / ab` | `2 / 0 / 2` | Repeated queries | TESTED |
| TC06 | `3 / Aa / BB / Aa / 3 / BB / Aa / B` | `1 / 2 / 0` | Hash collision with distinct keys | TESTED |

## 17. Common mistakes and interview pitfalls

- Do not count substring matches.
- Do not use a set when duplicates contribute.
- Preserve query order.

## 18. Interview follow-up questions and answers

- Can the inputs stream? Yes, build the map as input arrives, then answer queries.
- What if queries are prefixes? Store prefix counts in a trie or search a sorted list.
- Can memory depend on distinct queries? If queries are known first, tally only matching keys.

## 19. Key takeaways and revision notes

Index multiplicity once and look up whole strings. Time O((n + q)L) expected, extra space O(u) excluding output.

## 20. References and validation status

- Specification **VERIFIED**. The canonical challenge page supplies the problem statement, difficulty, constraints, examples, and Java starter. [Official HackerRank challenge](https://www.hackerrank.com/challenges/sparse-arrays/problem).
- Compilation **COMPILED**. JDK 17 compiled Java 8 and Java 17 builds, which ran locally on Java 8, 17, and 21.
- Samples and additional cases **TESTED**. 3 official sample sets, 3 additional cases, the dry run, and 0 separate stress cases passed.
- Differential testing **DIFFERENTIAL_TESTED**. 100 generated comparisons passed with seed 1729. Reference method — Count exact string equality independently for each query.
- HackerRank submission **UNVERIFIED**. No submission was made.
