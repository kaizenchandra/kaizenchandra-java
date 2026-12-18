# Problem 61: Sorting: Comparator

## 1. Problem overview

| Attribute | Details |
|---|---|
| Problem number | 61 |
| Platform | HackerRank |
| Problem title | Sorting: Comparator |
| Difficulty | Medium |
| Category | Sorting |
| Primary pattern | Two-key comparator |
| Secondary patterns | Lexicographic ordering |
| Data structures | Provided Player records |
| Programming language | Java |
| Java compatibility | Java 17 target. Executed locally on Java 8, 17, and 21. |
| Optimal time complexity | O(n L log n) worst case |
| Auxiliary space complexity | O(1) comparator, O(n) sort workspace |
| Problem URL | [Official HackerRank challenge](https://www.hackerrank.com/challenges/ctci-comparator-sorting/problem) |
| Verification status | Verified |

## 2. Problem statement

Implement Checker so players sort by descending score, with equal scores sorted by ascending name. The locked driver sorts and prints the records.

## 3. Constraints

- Scores are 0 through 1,000.
- Names contain lowercase English letters.
- Duplicate names are permitted.
- The constraints section does not publish separate player-count or name-length limits.

Use a comparator that is transitive and sign-symmetric. Java accepts any negative or positive result with the right sign.

## 4. Input and output format

### Input format

Read n, then n lines of whitespace-separated name and score.

### Output format

The compare method returns an int ordering signal. The driver prints one sorted name and score per line.

### Function signature

```java
public int compare(Player a, Player b)
```

### Sample input

The first official sample is shown below.

```text
5
amy 100
david 100
heraldo 50
aakansha 75
aleksa 150
```

### Sample output

```text
aleksa 150
amy 100
david 100
aakansha 75
heraldo 50
```

### Sample explanation

The highest score 150 comes first, and amy precedes david because they tie at 100.

## 5. Interview explanation

I compare the score first, reversing the operands so larger scores come earlier in an ascending array sort. I only read the name when the scores match. At that point I use the natural string comparison, which gives ascending order for the lowercase names. I use Integer.compare rather than arithmetic subtraction, so the code stays safe if the score range grows. A pair with equal scores and equal names compares as zero even if the objects are different. This ordering is simply lexicographic on two keys, which ensures transitivity. I return the comparison result and let the supplied driver handle sorting and printing. Neither method has to implement sorting itself. The comparator describes the relative order of any two records, and the standard sort handles the array.

## 6. Algorithmic intuition and pattern recognition

A tie-breaker is conditional. Keeping the primary and secondary comparisons separate makes their directions visible and avoids artificial composite keys.

## 7. Approach 1 — Brute-force solution

### Intuition

Order a small array by repeatedly selecting the best remaining record.

### Algorithm

1. Scan remaining records for the highest score.
2. Break score ties by name.
3. Emit that record and repeat.

### Pseudocode

```text
repeat n times: choose best remaining record by score then name
```

### Complexity

- Time O(n²L).
- Auxiliary space O(1) with mutable array.

### Limitations

Quadratic sorting repeats many comparisons.

## 8. Approach 2 — Improved solution

The built-in comparator combinators can express the same ordering using a reversed score comparator followed by thenComparing on the name.

## 9. Approach 3 — Optimal solution

### 9.1 Core insight

Return the score comparison unless it is zero, then compare names.

### 9.2 Algorithm

1. Compare b.score against a.score.
2. Return its sign if nonzero.
3. Otherwise return a.name.compareTo(b.name).

### 9.3 Data structure selection

No per-comparison data structure is allocated. Checker uses the supplied Player fields.

### 9.4 Pseudocode

```text
byScore = compare(b.score,a.score)
return byScore if nonzero, else compare(a.name,b.name)
```

### 9.5 Algorithm visualization

The problem-specific trace in section 12 shows the state transitions.

## 10. Optimal Java code solution

Replace only Checker. The starter provides Player and Solution. 

```java
import java.util.Comparator;

class Checker implements Comparator<Player> {
    @Override
    public int compare(Player a, Player b) {
        int byScore = Integer.compare(b.score, a.score);
        return byScore != 0 ? byScore : a.name.compareTo(b.name);
    }
}
```

## 11. Code walkthrough

Reversing only the numeric comparator is important. Reversing the full comparator would reverse alphabetical order too.

## 12. Detailed dry run

### Input

```text
4
bob 30
al 20
a 30
bob 40
```

### Initial state

The driver sorts [bob 30, al 20, a 30, bob 40]. The rows illustrate the key decisions, independently of TimSort’s internal call order.

### Step-by-step execution

| Pair compared | Deciding key | Comes first |
|---|---|---|
| bob 30 vs al 20 | Score | bob 30 |
| bob 30 vs a 30 | Name | a 30 |
| bob 40 vs a 30 | Score | bob 40 |

### Final output

```text
bob 40
a 30
bob 30
al 20
```

## 13. Proof of correctness

For unequal scores, sign(compare(b.score,a.score)) puts the larger score first. Equal scores defer to the ascending string comparator. These are the two ordered keys required by the task; combining them lexicographically preserves transitivity and sign symmetry. Equal keys compare as zero, and the starter’s comparator-based sort therefore produces the requested sequence.

## 14. Time and space complexity analysis

Let n be the player count and L the maximum name length.

### Time complexity

One comparison is O(1) for differing scores and O(L) worst case for tied scores. The object sort performs O(n log n) comparisons.

### Space complexity

Checker uses constant auxiliary state. The library array sort can use up to O(n) temporary references, separate from the supplied array.

### Approach comparison

| Approach | Time | Auxiliary space | Advantages | Limitations |
|---|---|---|---|---|
| Baseline | O(n²L) | O(1) with mutable array | Direct correctness reference | Quadratic sorting repeats many comparisons. |
| Comparator combinators | O(n L log n) sorting | O(1) per comparison | Declarative key composition | Avoid reversing both keys |
| Recommended | O(n L log n) worst case | O(1) comparator, O(n) sort workspace | Return the score comparison unless it is zero, then compare names. | Uses the verified input contract |

## 15. Edge cases and boundary conditions

- A repeated name with different scores still follows score order.
- Equal names and scores compare as zero.
- One name can be a prefix of another.

## 16. Test cases and expected results

Slashes in test inputs and outputs separate lines. Additional expected results were independently derived and then compared through the Java driver.

| Test | Input | Expected output | Purpose | Verification |
|---|---|---|---|---|
| TC01 | `5 / amy 100 / david 100 / heraldo 50 / aakansha 75 / aleksa 150` | `aleksa 150 / amy 100 / david 100 / aakansha 75 / heraldo 50` | Official sample 1 | TESTED |
| TC02 | `1 / a 0` | `a 0` | Singleton | TESTED |
| TC03 | `3 / ab 4 / a 4 / b 4` | `a 4 / ab 4 / b 4` | Equal score and name prefix | TESTED |
| TC04 | `3 / x 1 / x 1 / y 2` | `y 2 / x 1 / x 1` | Duplicate records | TESTED |
| TC05 | `2 / a 0 / z 1000` | `z 1000 / a 0` | Primary key dominates | TESTED |

## 17. Common mistakes and interview pitfalls

- Do not reverse the name comparison.
- Compare score first on every pair.
- The solver should not print directly.

## 18. Interview follow-up questions and answers

- What if the name comparison must be locale-aware? Use an appropriate Collator for the tie-breaker.
- What is the return value for identical keys? Zero.
- What would happen in a TreeSet? It could treat two records with the same keys as equivalent and keep one.

## 19. Key takeaways and revision notes

Reverse the score only, then compare names normally. Time O(n L log n) worst case, extra space O(1) comparator, O(n) sort workspace.

## 20. References and validation status

- Specification **VERIFIED**. HackerRank’s prose uses −1 and +1 illustratively. Java Comparator.compare specifies the sign, which is what the provided sort uses. [Official HackerRank challenge](https://www.hackerrank.com/challenges/ctci-comparator-sorting/problem).
- Compilation **COMPILED**. JDK 17 compiled Java 8 and Java 17 builds, which ran locally on Java 8, 17, and 21.
- Samples and additional cases **TESTED**. 1 official sample sets, 4 additional cases, the dry run, and 0 separate stress cases passed.
- Differential testing **DIFFERENTIAL_TESTED**. 100 generated comparisons passed with seed 1729. Reference method — Stable Python sorts by name, then by descending score.
- HackerRank submission **UNVERIFIED**. No submission was made.
- Java API reference. [Java Comparator.compare contract](https://docs.oracle.com/en/java/javase/17/docs/api/java.base/java/util/Comparator.html#compare(T,T)).
