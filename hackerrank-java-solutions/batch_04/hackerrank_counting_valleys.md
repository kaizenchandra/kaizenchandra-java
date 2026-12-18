# Problem 79: Counting Valleys

## 1. Problem overview

| Attribute | Details |
|---|---|
| Problem number | 79 |
| Platform | HackerRank |
| Problem title | Counting Valleys |
| Difficulty | Easy |
| Category | Simulation |
| Primary pattern | Prefix altitude and crossings |
| Secondary patterns | Running sum |
| Data structures | Two scalar counters |
| Programming language | Java |
| Java compatibility | Java 17 target. Executed locally on Java 8, 17, and 21. |
| Optimal time complexity | O(n) |
| Auxiliary space complexity | O(1) |
| Problem URL | [Official HackerRank challenge](https://www.hackerrank.com/challenges/counting-valleys/problem) |
| Verification status | Verified |

## 2. Problem statement

Track a hike of unit steps from and back to sea level. Count complete excursions strictly below sea level.

## 3. Constraints

- 2 ≤ steps ≤ 1,000,000.
- The path consists of U and D.
- The hike starts and ends at altitude zero.

An altitude change of one makes any step back up to zero an unambiguous valley ending.

## 4. Input and output format

### Input format

Read the path length, then the step string.

### Output format

Return the number of valleys.

### Function signature

```java
public static int countingValleys(int steps, String path)
```

### Sample input

The first official sample is shown below.

```text
8
UDDDUDUU
```

### Sample output

```text
1
```

### Sample explanation

The sample descends below zero once and finishes that excursion on its last step.

## 5. Interview explanation

I represent sea level by zero and update a running altitude for each step. The only event I need to count is an upward step whose new altitude is zero, since that step must have started at minus one. It closes one continuous below-sea-level excursion. Downward returns to zero close mountains and do not contribute. The prompt says the hike ends at sea level, so every valley entered is also completed. I can count it once at completion without storing the altitude sequence or tracking valley depth. The implementation makes one pass and needs only the current altitude and the result counter. Another descent while already below sea level stays in the same excursion, so it never counts a second valley.

## 6. Algorithmic intuition and pattern recognition

Reframe excursion counting as detecting an oriented boundary crossing. A running sum supplies the state at the crossing.

## 7. Approach 1 — Brute-force solution

### Intuition

Materialize all prefix altitudes, then count the negative runs that exit at zero.

### Algorithm

1. Build the cumulative altitude array.
2. Scan for an adjacent negative and zero pair.
3. Count each such pair.

### Pseudocode

```text
alt[0]=0; build alt from steps
count i where alt[i-1]<0 and alt[i]==0
```

### Complexity

- Time O(n).
- Auxiliary space O(n).

### Limitations

Stores all earlier altitudes even though only the current crossing matters.

## 8. Approach 2 — Improved solution

Count downward departures from zero instead. Under the balanced-path guarantee that also gives one event per valley, while counting exits matches the completion definition directly.

## 9. Approach 3 — Optimal solution

### 9.1 Core insight

A valley ends exactly on an upward move from −1 to 0.

### 9.2 Algorithm

1. Initialize altitude and valleys to zero.
2. Update altitude for every step.
3. When a U step makes altitude zero, increment valleys.

### 9.3 Data structure selection

No sequence needs to be buffered.

### 9.4 Pseudocode

```text
for step in path:
    altitude += (+1 if U else -1)
    if step == U and altitude == 0: valleys++
```

### 9.5 Algorithm visualization

The problem-specific trace in section 12 shows the state transitions.

## 10. Optimal Java code solution

Replace the supplied Result class and keep the driver. Put any imports above the class. 

```java
class Result {
    public static int countingValleys(int steps, String path) {
        int altitude = 0;
        int valleys = 0;
        for (int i = 0; i < steps; i++) {
            if (path.charAt(i) == 'U') {
                if (++altitude == 0) {
                    valleys++;
                }
            } else {
                altitude--;
            }
        }
        return valleys;
    }
}
```

## 11. Code walkthrough

The check runs after updating the altitude. Testing the step direction separates mountain returns from valley returns.

## 12. Detailed dry run

### Input

```text
8
DUUDDDUU
```

### Initial state

Start at sea level, altitude 0, with no valleys.

### Step-by-step execution

| Step | New altitude | Valleys |
|---|---|---|
| D | −1 | 0 |
| U | 0 | 1 |
| U | 1 | 1 |
| D | 0 | 1 |
| D | −1 | 1 |
| D | −2 | 1 |
| U | −1 | 1 |
| U | 0 | 2 |

### Final output

```text
2
```

## 13. Proof of correctness

The running altitude is exact by induction because each letter changes it by the prescribed unit. Every completed valley has exactly one final step from altitude −1 to zero, and each step from −1 to zero closes one preceding negative excursion. With unit steps these are exactly the U steps landing on zero, so the counter is a bijection with completed valleys.

## 14. Time and space complexity analysis

n is the number of steps.

### Time complexity

The scan performs constant work per character, for Θ(n).

### Space complexity

The altitude and count both fit int and require constant auxiliary space.

### Approach comparison

| Approach | Time | Auxiliary space | Advantages | Limitations |
|---|---|---|---|---|
| Baseline | O(n) | O(n) | Direct correctness reference | Stores all earlier altitudes even though only the current crossing matters. |
| Count entries | O(n) | O(1) | Equivalent on a balanced hike | Counts departures rather than completed exits |
| Recommended | O(n) | O(1) | A valley ends exactly on an upward move from −1 to 0. | Uses the verified input contract |

## 15. Edge cases and boundary conditions

- DU is one valley.
- UD is one mountain and yields zero valleys.
- Going deeper does not start another valley.
- A return to zero separates adjacent valleys.

## 16. Test cases and expected results

Slashes in test inputs and outputs separate lines. Additional expected results were independently derived and then compared through the Java driver.

| Test | Input | Expected output | Purpose | Verification |
|---|---|---|---|---|
| TC01 | `8 / UDDDUDUU` | `1` | Official sample 1 | TESTED |
| TC02 | `2 / DU` | `1` | Shortest valley | TESTED |
| TC03 | `2 / UD` | `0` | Shortest mountain | TESTED |
| TC04 | `4 / DUDU` | `2` | Two isolated valleys | TESTED |
| TC05 | `6 / DDDUUU` | `1` | A deep valley | TESTED |

## 17. Common mistakes and interview pitfalls

- Check an upward step, not every zero altitude.
- Start altitude at zero.
- Do not conflate valleys with time spent below sea level.

## 18. Interview follow-up questions and answers

- What if the hike can end below sea level? Counting exits counts only completed valleys.
- Can you count mountains too? Increment on downward moves reaching zero.
- What if moves can jump across zero? Define boundary-crossing semantics and compare the previous and new signs.

## 19. Key takeaways and revision notes

Count upward returns to zero, one per completed valley. Time O(n), extra space O(1).

## 20. References and validation status

- Specification **VERIFIED**. The canonical challenge page supplies the problem statement, difficulty, constraints, examples, and Java starter. [Official HackerRank challenge](https://www.hackerrank.com/challenges/counting-valleys/problem).
- Compilation **COMPILED**. JDK 17 compiled Java 8 and Java 17 builds, which ran locally on Java 8, 17, and 21.
- Samples and additional cases **TESTED**. 1 official sample set, 4 additional cases, the dry run, and 1 separate stress case passed.
- Differential testing **DIFFERENTIAL_TESTED**. 100 generated comparisons passed with seed 1729. Reference method — Count downward departures from altitude zero on balanced paths.
- HackerRank submission **UNVERIFIED**. No submission was made.
