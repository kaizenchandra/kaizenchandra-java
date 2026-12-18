# Problem 184: Cut the sticks

## 1. Problem overview

| Attribute | Details |
|---|---|
| Problem number | 184 |
| Platform | HackerRank |
| Problem title | Cut the sticks |
| Difficulty | Easy |
| Category | Sorting |
| Primary pattern | Frequency buckets by original length |
| Secondary patterns | Sorted thresholds, batched removals |
| Data structures | Bounded count array and live stick count |
| Programming language | Java |
| Java compatibility | Java 17 target, tested on Java 8, 17 and 21 |
| Optimal time complexity | O(n+U) |
| Auxiliary space complexity | O(U) |
| Problem URL | [Official challenge](https://www.hackerrank.com/challenges/cut-the-sticks/problem) |
| Verification status | Verified |

## 2. Problem statement

At each round record how many sticks remain, subtract the shortest current length from every stick, then discard the zero-length results. Return the list of recorded counts.

## 3. Constraints

There are 1–1,000 sticks of lengths 1–1,000. The statement's return table says “after” each iteration, while the function description and both official outputs count before each cut. This guide follows the examples and function description.

## 4. Input and output format

### Input format

Read n, then n positive stick lengths.

### Output format

Return the number of live sticks before each nonempty cutting round. The driver prints one count per line.

### Function signature

```java
public static List<Integer> cutTheSticks(List<Integer> arr)
```

### Sample input

Official sample.

```text
6
5 4 4 2 2 8
```

### Sample output

```text
6
4
2
1
```

### Sample explanation

For [5,4,4,2,2,8], the original lengths removed in successive rounds are 2, 4, 5 and 8. Counts before those rounds are 6, 4, 2 and 1.

## 5. Interview explanation

Every remaining stick has had the same total amount cut away. That means the ordering of their residual lengths is exactly the ordering of their original lengths. The next round removes every copy of the smallest remaining original length, regardless of how much was cut previously. I count how many sticks have each starting length, then scan the lengths in order. For each nonempty bucket I record the live total before subtracting the bucket size. The range is only one thousand, so this avoids sorting and avoids simulating any physical subtractions. The output has one entry per distinct length, and the final zero is not recorded because the process has already ended at that point. When all lengths are equal, this predicts one output: the entire starting count before those sticks are discarded.

## 6. Algorithmic intuition and pattern recognition

A uniform subtraction never changes the rank order or equality groups of remaining lengths. Distinct original lengths identify the rounds.

## 7. Approach 1 — Brute-force solution

### Intuition

Repeatedly find the minimum remaining length, subtract it from each stick and filter out zero remainders.

### Algorithm

1. Record the number of sticks before each round.
2. Compute the minimum live length.
3. Rebuild the live list by subtracting it and dropping zeros.

### Pseudocode

```text
while sticks remain:
    output count
    shortest = min(sticks)
    replace sticks with positive residuals
```

### Complexity

Time O(n²). Auxiliary space O(n).

### Limitations

When all lengths differ, each pass processes almost the whole remaining list.

## 8. Approach 2 — Improved solution

Sort a copy and output the remaining count at the first occurrence of each new length.

Time O(n log n). Auxiliary space O(n). Sorting generalizes to large lengths. Here direct counts provide the ascending groups with no comparison sort.

## 9. Approach 3 — Optimal solution

### 9.1 Core insight

Each distinct original length causes one round, and every copy of that length disappears together.

### 9.2 Algorithm

1. Count frequencies of original lengths.
2. Start the remaining stick count at n.
3. For every positive bucket in ascending order, append the current remaining count, then remove the bucket.
4. Stop once there are no sticks left.

### 9.3 Data structure selection

The frequency table is a compact sorted representation of the original length groups.

### 9.4 Pseudocode

```text
remaining = n
for length in ascending order:
    if count[length] > 0:
        emit remaining
        remaining -= count[length]
```

### 9.5 Algorithm visualization

Section 12 traces which original length disappears at each recorded step.

## 10. Optimal Java code solution

Replace the supplied `Result` class with the class below. Put its imports with the starter imports and retain the supplied driver.

```java
import java.util.*;

class Result {
    public static List<Integer> cutTheSticks(List<Integer> arr) {
        int[] count = new int[1001];
        for (int length : arr) {
            count[length]++;
        }
        List<Integer> answer = new ArrayList<>();
        int remaining = arr.size();
        for (int length = 1; remaining > 0; length++) {
            if (count[length] != 0) {
                answer.add(remaining);
                remaining -= count[length];
            }
        }
        return answer;
    }
}
```

## 11. Code walkthrough

- The live counter is recorded before subtracting the current bucket.
- Empty buckets produce no round.
- The final nonempty bucket leaves zero and ends the scan.

## 12. Detailed dry run

### Input

```text
6
1 3 3 5 5 7
```

### Initial state

Buckets are 1:1, 3:2, 5:2 and 7:1. All six sticks are live.

### Step-by-step execution

| Step | Current element/state | Operation | Updated state | Result |
|---:|---|---|---|---|
| 1 | Length 1 | Record 6, remove one stick | Remaining 5 | 6 |
| 2 | Length 3 | Record 5, remove two sticks | Remaining 3 | 5 |
| 3 | Length 5 | Record 3, remove two sticks | Remaining 1 | 3 |
| 4 | Length 7 | Record 1, remove one stick | Remaining 0 | 1 |

### Final output

```text
6
5
3
1
```

## 13. Proof of correctness

Initially lengths are unchanged. Suppose all live sticks have a common total cut amount c. Subtracting the smallest residual advances c to the minimum original length among the live sticks. Exactly that group attains zero; every larger original length stays positive with the same new cut amount. Induction shows groups disappear in ascending original order. The algorithm emits the exact live population just before each group disappears.

## 14. Time and space complexity analysis

### Time complexity

For n sticks and U=1000 maximum length, counting and ordered bucket traversal cost O(n+U).

### Space complexity

An O(U) counter table is auxiliary. The output needs one entry per distinct length.

### Approach comparison

| Approach | Time | Auxiliary space | Trade-off |
|---|---|---|---|
| Baseline | O(n²) | O(n) | Literal round simulator |
| Sort and scan groups | O(n log n) | O(n) | Independent of the numeric length range |
| Recommended | O(n+U) | O(U) | Derives round totals without mutating lengths |

## 15. Edge cases and boundary conditions

- One stick emits one.
- Identical lengths emit a single count n.
- Unequal lengths that are far apart create no intervening empty rounds.

## 16. Test cases and expected results

The fixtures below ran locally on all three Java runtimes. Input and output cells preserve line order.

| Test case | Input | Expected output | Purpose | Verification |
|---|---|---|---|---|
| TC01 | 6<br>5 4 4 2 2 8 | 6<br>4<br>2<br>1 | Official sample | TESTED |
| TC02 | 8<br>1 2 3 4 3 3 2 1 | 8<br>6<br>4<br>1 | Official sample | TESTED |
| TC03 | 1<br>1000 | 1 | One maximum-length stick | TESTED |
| TC04 | 4<br>5 5 5 5 | 4 | All equal | TESTED |
| TC05 | 3<br>2 40 999 | 3<br>2<br>1 | Gaps between lengths | TESTED |
| TC06 | 6<br>1 3 3 5 5 7 | 6<br>5<br>3<br>1 | Detailed dry run | TESTED |
| TC07 | Maximum number of distinct cutting rounds (generated) | 1000… (1000 lines) | Maximum number of distinct cutting rounds | TESTED |

## 17. Common mistakes and interview pitfalls

- Emitting after subtracting drops the first count and can add a trailing zero.
- Processing a duplicate length as a second round overcounts operations.
- Using a cutoff that excludes length 1000 rejects a valid stick.

## 18. Interview follow-up questions and answers

- **How could you output the actual cut amounts?** Subtract the previous processed original length from the current group length.
- **What if lengths were arbitrary positive floating-point numbers?** Sort exact representations if equality and arithmetic have defined semantics.
- **Can the result be streamed?** With sorted sticks you can report each group when its first member arrives and its size is known.

## 19. Key takeaways and revision notes

Uniform shortening preserves original relative order. Emit one live count per distinct starting length.

- Time O(n+U).
- Auxiliary space O(U).

## 20. References and validation status

- Official specification and Java starter. [HackerRank — Cut the sticks](https://www.hackerrank.com/challenges/cut-the-sticks/problem)
- **VERIFIED**. The public statement and Java submission contract agree for the implemented behavior.
- **COMPILED**. JDK 17 compiled the code in Java 8 and Java 17 release modes.
- **TESTED**. 2 official sample or worked-example fixture(s), 3 additional fixture(s), the dry run and 1 stress or numeric-width fixture(s) passed on each of Java 8, 17 and 21.
- **DIFFERENTIAL_TESTED**. 100 generated comparisons passed on each JVM with seed 1729. The reference used literal minimum-cut simulation with filtering of zero residuals.
- HackerRank acceptance **UNVERIFIED**. No platform submission was made.
