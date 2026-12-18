# Problem 83: Migratory Birds

## 1. Problem overview

| Attribute | Details |
|---|---|
| Problem number | 83 |
| Platform | HackerRank |
| Problem title | Migratory Birds |
| Difficulty | Easy |
| Category | Arrays |
| Primary pattern | Bounded histogram |
| Secondary patterns | Ascending tie resolution |
| Data structures | Six primitive counters |
| Programming language | Java |
| Java compatibility | Java 17 target. Executed locally on Java 8, 17, and 21. |
| Optimal time complexity | O(n) |
| Auxiliary space complexity | O(1) |
| Problem URL | [Official HackerRank challenge](https://www.hackerrank.com/challenges/migratory-birds/problem) |
| Verification status | Verified |

## 2. Problem statement

Return the most frequently observed bird type. If types share the maximum frequency, return the smallest ID.

## 3. Constraints

- 5 ≤ n ≤ 200,000.
- Every bird ID is in 1..5.

A fixed five-type domain needs only a small array. Counts fit int.

## 4. Input and output format

### Input format

Read n and the next line of n bird IDs.

### Output format

Return one type ID.

### Function signature

```java
public static int migratoryBirds(List<Integer> arr)
```

### Sample input

The first official sample is shown below.

```text
6
1 4 4 4 5 3
```

### Sample output

```text
4
```

### Sample explanation

Type 4 appears three times in the first sample, more than any other type.

## 5. Interview explanation

I count sightings in five buckets, indexed directly by the type ID. After reading all birds I scan the IDs from smallest to largest, keeping the best type seen so far. I replace it only on a strictly larger count. If a later type ties an earlier one, it is larger by construction and the earlier type must remain the winner. The counting pass dominates runtime, while the selection pass has exactly five candidates. I initialize the best type to one so the first comparison follows the same rule as all later ones. This uses constant storage under the verified domain. The tie rule works regardless of which type happens to appear first in the input.

## 6. Algorithmic intuition and pattern recognition

Tie-breaking can be encoded in the traversal order and update condition. A strict comparison preserves the first best ID in an ascending scan.

## 7. Approach 1 — Brute-force solution

### Intuition

Rescan the input for each bird type.

### Algorithm

1. Visit type IDs from 1 to 5.
2. Count that type over the entire input.
3. Choose the maximum frequency, favoring smaller IDs.

### Pseudocode

```text
for id from 1..5: count values equal to id
```

### Complexity

- Time O(nU).
- Auxiliary space O(1).

### Limitations

Makes five full input passes for this domain.

## 8. Approach 2 — Improved solution

A map works when bird IDs are sparse or unbounded. In that case explicitly compare IDs on frequency ties because map iteration order is unspecified.

## 9. Approach 3 — Optimal solution

### 9.1 Core insight

A single histogram counts all types, and ascending scanning with strict replacement enforces the tie-break.

### 9.2 Algorithm

1. Initialize six counters so IDs map directly.
2. Count every observation.
3. Scan 2 through 5 and replace the current best only on a larger count.

### 9.3 Data structure selection

The count array ignores slot zero.

### 9.4 Pseudocode

```text
for bird in arr: count[bird]++
best=1
for id=2..5: if count[id]>count[best]: best=id
```

### 9.5 Algorithm visualization

The problem-specific trace in section 12 shows the state transitions.

## 10. Optimal Java code solution

Replace the supplied Result class and keep the driver. Put any imports above the class. 

```java
import java.util.List;

class Result {
    public static int migratoryBirds(List<Integer> arr) {
        int[] frequency = new int[6];
        for (int id : arr) {
            frequency[id]++;
        }
        int best = 1;
        for (int id = 2; id <= 5; id++) {
            if (frequency[id] > frequency[best]) {
                best = id;
            }
        }
        return best;
    }
}
```

## 11. Code walkthrough

Doing the tie comparison after counting eliminates dependence on arrival order.

## 12. Detailed dry run

### Input

```text
7
5 4 2 5 2 4 3
```

### Initial state

Final frequencies by ID are [0,2,1,2,2]. Scan starts with best=1.

### Step-by-step execution

| ID | Frequency | Current best |
|---|---|---|
| 1 | 0 | 1 |
| 2 | 2 | 2 |
| 3 | 1 | 2 |
| 4 | 2 | 2, tie |
| 5 | 2 | 2, tie |

### Final output

```text
2
```

## 13. Proof of correctness

The counting pass gives exact frequencies by ID. At each selection step, best is the smallest ID with maximum frequency among all types processed so far. A strictly higher frequency makes the current ID the new unique best. A tie must keep the earlier, smaller ID. The invariant therefore gives the correct winner after type five.

## 14. Time and space complexity analysis

n is the number of observations and U=5 is the type count.

### Time complexity

One scan counts n items and one scans U bins. This is Θ(n) for fixed U.

### Space complexity

The six counters and current best occupy O(1) extra space.

### Approach comparison

| Approach | Time | Auxiliary space | Advantages | Limitations |
|---|---|---|---|---|
| Baseline | O(nU) | O(1) | Direct correctness reference | Makes five full input passes for this domain. |
| Sparse frequency map | O(n+U) expected | O(U) | Supports arbitrary identifiers | Needs an explicit tie comparison |
| Recommended | O(n) | O(1) | A single histogram counts all types, and ascending scanning with strict replacement enforces the tie-break. | Uses the verified input contract |

## 15. Edge cases and boundary conditions

- All sightings can share one type.
- A multiway tie returns the smallest ID.
- Type 5 is a valid winner.

## 16. Test cases and expected results

Slashes in test inputs and outputs separate lines. Additional expected results were independently derived and then compared through the Java driver.

| Test | Input | Expected output | Purpose | Verification |
|---|---|---|---|---|
| TC01 | `6 / 1 4 4 4 5 3` | `4` | Official sample 1 | TESTED |
| TC02 | `11 / 1 2 3 4 5 4 3 2 1 3 4` | `3` | Official sample 2 | TESTED |
| TC03 | `5 / 5 5 5 5 5` | `5` | All type five | TESTED |
| TC04 | `5 / 1 2 3 4 5` | `1` | All IDs once | TESTED |
| TC05 | `7 / 5 4 2 5 2 4 3` | `2` | Three-way tie above one | TESTED |

## 17. Common mistakes and interview pitfalls

- Do not update on >= in an ascending scan.
- Do not return the winning count instead of the ID.
- Leave room for index five.

## 18. Interview follow-up questions and answers

- Can you emit the winner after every sighting? Update its frequency and compare against the current winner with an explicit tie condition.
- What if IDs are arbitrary? Use a map.
- Why is zero unused? The permitted labels start at one.

## 19. Key takeaways and revision notes

Ascending tie candidates plus a strict update give the smallest winner. Time O(n), extra space O(1).

## 20. References and validation status

- Specification **VERIFIED**. The canonical challenge page supplies the problem statement, difficulty, constraints, examples, and Java starter. [Official HackerRank challenge](https://www.hackerrank.com/challenges/migratory-birds/problem).
- Compilation **COMPILED**. JDK 17 compiled Java 8 and Java 17 builds, which ran locally on Java 8, 17, and 21.
- Samples and additional cases **TESTED**. 2 official sample sets, 3 additional cases, the dry run, and 1 separate stress case passed.
- Differential testing **DIFFERENTIAL_TESTED**. 100 generated comparisons passed with seed 1729. Reference method — Count every type separately and take the frequency/ID minimum key.
- HackerRank submission **UNVERIFIED**. No submission was made.
