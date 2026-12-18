# Problem 32: Candies

## 1. Problem overview

| Attribute | Details |
|---|---|
| Problem number | 32 |
| Platform | HackerRank |
| Problem title | Candies |
| Difficulty | Medium |
| Category | Greedy |
| Primary pattern | Rising and falling run lengths |
| Secondary patterns | Two-sided lower bounds |
| Data structures | Scalar run counters |
| Programming language | Java |
| Java compatibility | Java 17 target. Execution checked on Java 8, 17 and 21. |
| Optimal time complexity | O(n) |
| Auxiliary space complexity | O(1) |
| Problem URL | [Official HackerRank challenge](https://www.hackerrank.com/challenges/candies/problem) |
| Verification status | Verified |

## 2. Problem statement

Give each child at least one candy. For each adjacent pair with different ratings, the higher-rated child must get more. Minimize the total.

## 3. Constraints

- 1 ≤ n ≤ 100,000.
- Ratings are integers from 1 through 100,000.
- Equal adjacent ratings impose no ordering.

A monotone chain may require 5,000,050,000 candies at maximum n. The total must be long; each run length fits int.

## 4. Input and output format

### Input format

Read n and one rating per line.

### Output format

Return the minimum total as long.

### Function signature


```java
public static long candies(int n, List<Integer> arr)
```

The first official example is shown below.

### Sample input


```text
3
1
2
2
```

### Sample output


```text
4
```

### Sample explanation

Ratings [1,2,2] need [1,2,1] candies. The equal ratings may receive different amounts.

## 5. Interview explanation

Each child has a lower bound from the rising streak on the left and from the falling streak on the right. Two passes with an array can compute those bounds directly. I can also aggregate them as I go. On an up step the new child adds one plus the rising length. During a descending run the new child needs one candy, and the earlier descending children need one extra each to maintain strict differences. The peak only needs an additional candy when the descending side becomes longer than the rise leading into it. Equality breaks both constraints and starts a fresh run. This maintains the minimum total for each prefix in linear time with constant extra state. On a descending slope, extending the run raises the minimum for earlier children. Accounting for that change in the total saves the need to update an array.

## 6. Algorithmic intuition and pattern recognition

The difficulty is a peak shared by a rising and falling chain. Its required count is one plus the larger of their lengths, not their sum.

## 7. Approach 1 — Brute-force solution

### Intuition

Repeatedly repair violations until all neighbor inequalities hold.

### Algorithm

1. Initialize every candy count to one.
2. Scan pairs and increase an underallocated higher-rating child as needed.
3. Repeat until a scan makes no changes, then sum.

### Pseudocode


```text
fill candies with 1
repeat until unchanged:
    for adjacent unequal pair:
        raise the higher-rated child to at least lower child's candies + 1
```

### Complexity

- Time O(n²).
- Auxiliary space O(n).

### Limitations

A long chain in the unfavorable scan direction propagates slowly.

## 8. Approach 2 — Improved solution

Scan left to right assigning each rising child one more than the previous child. Scan right to left and take the max of that count and the opposite directional requirement. This linear-time approach is useful when the allocation itself must be recovered.

## 9. Approach 3 — Optimal solution

### 9.1 Core insight

Appending to a descending run of d edges adds d to the nonpeak sum and one more only if the peak must rise.

### 9.2 Algorithm

1. Initialize the first child with one candy.
2. On a rise, extend the rising count, reset the descent, and add one plus the rise.
3. On a tie, reset both slopes and add one.
4. On a fall, extend the descent, add its length, and add one if it exceeds the recorded rise into the peak.

### 9.3 Data structure selection

The scan retains previous rating, rise, descent, and peak rise. The accumulated total is long.

### 9.4 Pseudocode


```text
total = 1
for next rating:
    if rising: extend up; peak = up; down = 0; total += up + 1
    else if equal: reset up, down, peak; total += 1
    else: up = 0; extend down; total += down + (down > peak ? 1 : 0)
return total
```

### 9.5 Algorithm visualization

The state transitions are shown in the dry-run table in section 12.

## 10. Optimal Java code solution

Replace the starter `Result` class with this class. Keep the supplied `Solution` driver. 


```java
import java.util.Iterator;
import java.util.List;

class Result {
    public static long candies(int n, List<Integer> arr) {
        Iterator<Integer> ratings = arr.iterator();
        int previous = ratings.next();
        int up = 0;
        int down = 0;
        int peak = 0;
        long total = 1;
        while (ratings.hasNext()) {
            int current = ratings.next();
            if (current > previous) {
                up++;
                peak = up;
                down = 0;
                total += up + 1;
            } else if (current == previous) {
                up = 0;
                down = 0;
                peak = 0;
                total++;
            } else {
                up = 0;
                down++;
                total += down + (down > peak ? 1 : 0);
            }
            previous = current;
        }
        return total;
    }
}
```

## 11. Code walkthrough

The rising count resets while descending. The saved peak records the required rise height until a tie or new ascent. The downward addition accounts for increased needs of earlier children without rewriting allocations.

## 12. Detailed dry run

### Input


```text
8
1
3
4
3
2
1
1
2
```

### Initial state

The first rating is 1, total is 1, and all slope counters are zero.

### Step-by-step execution

| Rating | Slope | Up, down, peak | Increase | Total |
|---|---|---|---|---|
| 3 | rise | 1,0,1 | 2 | 3 |
| 4 | rise | 2,0,2 | 3 | 6 |
| 3 | fall | 0,1,2 | 1 | 7 |
| 2 | fall | 0,2,2 | 2 | 9 |
| 1 | fall exceeds peak rise | 0,3,2 | 4 | 13 |
| 1 | equal | 0,0,0 | 1 | 14 |
| 2 | rise | 1,0,1 | 2 | 16 |

### Final output


```text
16
```

## 13. Proof of correctness

Each child needs at least one plus the length of every strictly rising chain ending there and every strictly falling chain starting there. Taking the maximum of those two bounds is feasible: across any unequal pair, the appropriate directional bound of the higher-rated child exceeds the lower-rated child’s entire requirement because the other direction at the lower child has chain length zero. This yields the componentwise minimum. When a prefix grows, a tie adds one, and a rise only adds the new child’s rising requirement. A descent of d edges has nonpeak counts d through 1, so extending it changes their sum by d. Its peak is one plus the maximum of the rise into it and d, increasing by one exactly when d exceeds the rise. These are precisely the total adjustments used by the loop.

## 14. Time and space complexity analysis

Let n be the number of children.

### Time complexity

One pass with constant work per rating takes Θ(n), which matches the cost of reading the input.

### Space complexity

Only scalar counters and the list iterator are needed. The supplied list remains unchanged.

### Approach comparison

| Approach | Time complexity | Auxiliary space | Advantages | Limitations |
|---|---|---|---|---|
| Baseline | O(n²) | O(n) | Direct constraint relaxation | A long chain in the unfavorable scan direction propagates slowly. |
| Two directional passes | O(n) | O(n) | Produces each child’s allocation | Stores n counts |
| Recommended | O(n) | O(1) | Linear one-pass sum | Recovering each allocation requires extra work |

## 15. Edge cases and boundary conditions

- A singleton needs one candy.
- All equal ratings need one each.
- Long monotone runs need a long total.
- A descending side longer than the rise increases the shared peak.

## 16. Test cases and expected results

A slash in the input or output column separates lines. Every listed case was executed locally through the official HackerRank Java 8 starter driver. Additional examples were independently derived before execution.

| Test case | Input | Expected output | Purpose | Verification |
|---|---|---|---|---|
| TC01 | `3 / 1 / 2 / 2` | `4` | Official sample 1 | TESTED |
| TC02 | `10 / 2 / 4 / 2 / 6 / 1 / 7 / 8 / 9 / 2 / 1` | `19` | Official sample 2 | TESTED |
| TC03 | `8 / 2 / 4 / 3 / 5 / 2 / 6 / 4 / 5` | `12` | Official sample 3 | TESTED |
| TC04 | `1 / 8` | `1` | Singleton | TESTED |
| TC05 | `4 / 3 / 3 / 3 / 3` | `4` | All equal | TESTED |
| TC06 | `4 / 1 / 4 / 3 / 2` | `7` | Peak extended by descent | TESTED |

## 17. Common mistakes and interview pitfalls

- Do not make equal ratings require equal candy counts.
- Reset the slope counters at ties.
- Avoid double counting the peak when combining slopes.

## 18. Interview follow-up questions and answers

- Which variant would you use to output every allocation? Use the two-pass array.
- Why can a local valley always receive one? Both neighbor directions impose stronger bounds on its neighbors, not on it.
- Can the one-pass version stream? Yes. Its state only includes the previous rating and counters.

## 19. Key takeaways and revision notes

At the shared peak use the longer slope, and update the sum without rewriting earlier children. Time O(n), auxiliary space O(1).

## 20. References and validation status

- Specification **VERIFIED**. The canonical challenge page supplies the statement, constraints, samples, and Java 8 starter. [HackerRank challenge](https://www.hackerrank.com/challenges/candies/problem).
- Java **COMPILED**. JDK 17 built the Java solution and its execution driver with both `--release 8` and `--release 17`. The Java 8 build ran on JDK 8. The Java 17 build ran on JDK 17 and JDK 21.
- Official samples **TESTED**. 3 official sample input/output sets passed.
- Additional cases **TESTED**. 3 table cases and the dry run passed. 1 stress cases passed.
- Differential testing **DIFFERENTIAL_TESTED**. 100 generated stdin cases matched an independent reference using seed 1729. Reference method — Compute left and right candy lower bounds independently with two full passes.
- HackerRank submission **UNVERIFIED**. No submission was made.
