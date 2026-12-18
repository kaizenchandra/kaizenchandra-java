# Problem 131: Gaming Array 1

## 1. Problem overview

| Attribute | Details |
|---|---|
| Problem number | 131 |
| Platform | HackerRank |
| Problem title | Gaming Array 1 |
| Difficulty | Medium |
| Category | Arrays |
| Primary pattern | Prefix record parity |
| Secondary patterns | Deterministic game simulation |
| Data structures | Running maximum and Boolean flag |
| Programming language | Java |
| Java compatibility | Java 17 target, tested on Java 8, 17 and 21 |
| Optimal time complexity | O(n) |
| Auxiliary space complexity | O(1) |
| Problem URL | [Official challenge](https://www.hackerrank.com/challenges/three-month-preparation-kit-an-interesting-game-1/problem) |
| Verification status | Verified |

## 2. Problem statement

Bob moves first. Each move removes the current maximum and every element to its right. The numbers are distinct, so the move is forced. Return the name of the player making the last move.

## 3. Constraints

The full preparation-kit bounds are 1–100 games, 1–100,000 entries per game, positive values at most 10⁹ and a total length across games at most 100,000.

## 4. Input and output format

### Input format

Read the game count, then a length and a line of distinct values for each game.

### Output format

Return BOB or ANDY with uppercase letters. The driver prints one result per game.

### Function signature

```java
public static String gamingArray(List<Integer> arr)
```

### Sample input

Official worked example reconstructed as stdin.

```text
1
5
2 3 5 4 1
```

### Sample output

```text
BOB
```

### Sample explanation

In the statement's worked example Bob removes 5 and its suffix, Andy removes 3 and Bob removes 2. Bob wins on move three.

## 5. Interview explanation

There is no move to optimize because the maximum remaining element is unique. The literal simulation repeatedly searches a shrinking prefix. I can avoid these searches by identifying exactly the values that will ever be removed as maxima. A position matters if its value is larger than everything to its left. The global maximum is the last such record. When it is removed, the remaining prefix has the preceding record as its maximum. The game therefore visits all prefix records in reverse order. I scan forward, keeping the current maximum and toggling a flag for each new record. An odd number of moves ends with Bob and an even number ends with Andy, so I need only constant extra storage. As a boundary check, a descending array has one record and Bob ends the game on the first move.

## 6. Algorithmic intuition and pattern recognition

Deleting a suffix reveals the maximum of an earlier prefix. Prefix maxima change exactly at record indices, so only their count matters.

## 7. Approach 1 — Brute-force solution

### Intuition

Search for the maximum in the active prefix on every turn.

### Algorithm

1. Initialize the active end to n.
2. Find the index of the maximum before that end.
3. Move the end to that index and alternate until empty.

### Pseudocode

```text
while end > 0:
    end = index of maximum in array[0..end)
    moves++
```

### Complexity

Time O(n²). Auxiliary space O(1).

### Limitations

For an increasing array, each move shrinks the prefix by just one index.

## 8. Approach 2 — Improved solution

Build an array of prefix-maximum indices and jump between them during simulation.

Time O(n). Auxiliary space O(n). This produces the actual move sequence if needed. To determine the winner only the record parity is necessary.

## 9. Approach 3 — Optimal solution

### 9.1 Core insight

The chosen maxima are exactly the prefix records, in reverse order.

### 9.2 Algorithm

1. Start with a minimum possible running maximum and even move parity.
2. Scan left to right, updating the maximum and flipping parity on each record.
3. Return BOB for odd parity and ANDY for even parity.

### 9.3 Data structure selection

A scalar maximum determines record membership. A Boolean stores move parity without enumerating turns.

### 9.4 Pseudocode

```text
for x in array:
    if x > largest:
        largest = x
        odd = not odd
return BOB if odd else ANDY
```

### 9.5 Algorithm visualization

Section 12 traces the record indices and their relationship to the right-to-left game.

## 10. Optimal Java code solution

Replace the supplied `Result` class with the class below. Put its imports with the starter imports and retain the supplied driver.

```java
import java.util.*;

class Result {
    public static String gamingArray(List<Integer> arr) {
        int maximum = Integer.MIN_VALUE;
        boolean bobWins = false;
        for (int value : arr) {
            if (value > maximum) {
                maximum = value;
                bobWins = !bobWins;
            }
        }
        return bobWins ? "BOB" : "ANDY";
    }
}
```

## 11. Code walkthrough

- The initial minimum ensures the first allowed positive value is a record.
- A value below the record does not affect parity.
- The final flag names the last mover because Bob starts.

## 12. Detailed dry run

### Input

```text
1
6
3 1 7 4 9 8
```

### Initial state

There are no records and move parity is even.

### Step-by-step execution

| Step | Current element/state | Operation | Updated state | Result |
|---:|---|---|---|---|
| 1 | 3 then 1 | Record 3; ignore 1 | Maximum 3 | Odd |
| 2 | 7 then 4 | Record 7; ignore 4 | Maximum 7 | Even |
| 3 | 9 then 8 | Record 9; ignore 8 | Maximum 9 | Odd |
| 4 | Game order | Delete at 9, then 7, then 3 | Three forced moves | BOB |

### Final output

```text
BOB
```

## 13. Proof of correctness

The maximum of a nonempty prefix is its last record by definition. The first turn chooses the last record of the whole array. Deleting that record and its suffix leaves a prefix whose last record is the preceding one, or an empty prefix. Induction shows that moves visit every record exactly once. The forward scan counts those records by parity, which determines the last player's identity.

## 14. Time and space complexity analysis

### Time complexity

For n entries the record scan costs O(n). Across games replace n with their total length.

### Space complexity

The maximum, parity and list iterator use O(1) auxiliary space.

### Approach comparison

| Approach | Time | Auxiliary space | Trade-off |
|---|---|---|---|
| Baseline | O(n²) | O(1) | Directly matches the move rules |
| Prefix-maximum index array | O(n) | O(n) | Useful when the move sequence is requested |
| Recommended | O(n) | O(1) | Avoids repeated scans and stores no move history |

## 15. Edge cases and boundary conditions

- One element always gives Bob the win.
- A decreasing input has only a single record and ends on the first move.
- An increasing input uses exactly n moves.

## 16. Test cases and expected results

The fixtures below ran locally on all three Java runtimes. Input and output cells preserve line order.

| Test case | Input | Expected output | Purpose | Verification |
|---|---|---|---|---|
| TC01 | 1<br>5<br>2 3 5 4 1 | BOB | Official worked example reconstructed as stdin | TESTED |
| TC02 | 1<br>1<br>9 | BOB | Minimum case | TESTED |
| TC03 | 1<br>4<br>1 4 3 2 | ANDY | Even count of records | TESTED |
| TC04 | 1<br>5<br>9 4 3 2 1 | BOB | One leading maximum | TESTED |
| TC05 | 1<br>5<br>1 2 3 4 5 | BOB | Increasing odd length | TESTED |
| TC06 | 1<br>6<br>3 1 7 4 9 8 | BOB | Detailed dry run | TESTED |
| TC07 | Maximum increasing input (generated) | ANDY | Maximum increasing input | TESTED |

## 17. Common mistakes and interview pitfalls

- Treating this as an arbitrary-choice minimax game introduces unnecessary state.
- Counting suffix records instead of prefix records reads the wrong remaining segment.
- Returning Bob on even parity confuses who starts and who moves last.

## 18. Interview follow-up questions and answers

- **How would you output each removed maximum?** Store the prefix records and read them in reverse order.
- **Why do distinct values matter?** A repeated maximum would require a tie rule for selecting the truncation index.
- **Can arrivals be processed online?** Yes, each new value changes the record parity only if it exceeds the current maximum.

## 19. Key takeaways and revision notes

Forced suffix deletion at a maximum visits prefix records in reverse. The winner needs only their parity.

- Time O(n).
- Auxiliary space O(1).

## 20. References and validation status

- Official specification and Java starter. [HackerRank — Gaming Array 1](https://www.hackerrank.com/challenges/three-month-preparation-kit-an-interesting-game-1/problem)
- **VERIFIED**. The public statement and Java submission contract agree for the implemented behavior.
- **COMPILED**. JDK 17 compiled the code in Java 8 and Java 17 release modes.
- **TESTED**. 1 official sample or worked-example fixture(s), 4 additional fixture(s), the dry run and 1 stress or numeric-width fixture(s) passed on each of Java 8, 17 and 21.
- **DIFFERENTIAL_TESTED**. 100 generated comparisons passed on each JVM with seed 1729. The reference used literal maximum search and prefix truncation after each turn.
- HackerRank acceptance **UNVERIFIED**. No platform submission was made.
