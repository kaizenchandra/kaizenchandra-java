# Problem 28: Fraudulent Activity Notifications

## 1. Problem overview

| Attribute | Details |
|---|---|
| Problem number | 28 |
| Platform | HackerRank |
| Problem title | Fraudulent Activity Notifications |
| Difficulty | Medium |
| Category | Sliding window |
| Primary pattern | Bounded histogram median |
| Secondary patterns | Order statistics |
| Data structures | 201-bin count array and iterators |
| Programming language | Java |
| Java compatibility | Java 17 target. Execution checked on Java 8, 17 and 21. |
| Optimal time complexity | O(n + (n − d)U) |
| Auxiliary space complexity | O(U) |
| Problem URL | [Official HackerRank challenge](https://www.hackerrank.com/challenges/fraudulent-activity-notifications/problem) |
| Verification status | Verified |

## 2. Problem statement

After d days of history, notify on every day whose expenditure is at least twice the median of the previous d expenditures. Return the total notifications.

## 3. Constraints

- 1 ≤ n ≤ 200,000.
- 1 ≤ d ≤ n.
- Expenditures are integers from 0 through 200.

The bounded range permits a histogram. Comparing twice the median as an integer also covers even windows without floating point.

## 4. Input and output format

### Input format

Read n and d, then n space-separated expenditures.

### Output format

Return the number of notifications as int.

### Function signature


```java
public static int activityNotifications(List<Integer> expenditure, int d)
```

The first official example is shown below.

### Sample input


```text
9 5
2 3 4 2 3 6 8 4 5
```

### Sample output


```text
2
```

### Sample explanation

With d = 5, the sixth and seventh spending values meet the doubled median; the eighth and ninth do not.

## 5. Interview explanation

Only the last d values matter on each notification day. Sorting that full window again repeats almost all the previous work. Because spending is between zero and 200, I use a small histogram and slide it by decrementing the outgoing value and incrementing the incoming one. To find the median I scan cumulative frequencies until I reach the middle ranks. For an odd window those ranks coincide, so their sum is twice that value. For an even window their sum is exactly twice the median. I compare before updating the window because the current expenditure must not influence its own threshold. Each day needs at most 201 bins and two frequency changes. On the first d days I only build the window. After that, the outgoing iterator points to the earliest day included in the comparison.

## 6. Algorithmic intuition and pattern recognition

When keys are bounded integers, use frequency buckets to implement order statistics. Sliding the histogram is cheaper than rebuilding or sorting it.

## 7. Approach 1 — Brute-force solution

### Intuition

Sort the trailing d days for each decision.

### Algorithm

1. Extract the previous d values.
2. Sort them and read the middle ranks.
3. Compare current spending with their sum.

### Pseudocode


```text
for day d through n-1:
    sorted = sort(previous d values)
    count if today >= sum of middle ranks
```

### Complexity

- Time O(n + (n − d)d log(d + 1)).
- Auxiliary space O(d).

### Limitations

Repeats sorting for overlapping windows.

## 8. Approach 2 — Improved solution

For a much larger bounded domain, maintain counts in a Fenwick tree and find the two middle ranks by descending cumulative weights in O(log U). The challenge’s 201 bins favor a simpler scan.

## 9. Approach 3 — Optimal solution

### 9.1 Core insight

The two middle ranks sum to exactly the notification threshold.

### 9.2 Algorithm

1. Populate the first d histogram entries by processing the input in order.
2. For each later day find the values at ranks (d−1)/2 and d/2 using cumulative counts.
3. Compare spending with their sum, then remove the outgoing value and add today’s value.

### 9.3 Data structure selection

An int array indexes the whole 0..200 domain. A second iterator supplies the outgoing day directly even when the List has sequential access.

### 9.4 Pseudocode


```text
for spending in input order:
    if day >= d:
        if spending >= sum of middle histogram ranks: count++
        decrement next outgoing value
    increment spending count
return count
```

### 9.5 Algorithm visualization

The state transitions are shown in the dry-run table in section 12.

## 10. Optimal Java code solution

Replace the starter `Result` class with this class. Keep the supplied `Solution` driver. 


```java
import java.util.Iterator;
import java.util.List;

class Result {
    public static int activityNotifications(List<Integer> expenditure, int d) {
        int[] frequency = new int[201];
        Iterator<Integer> outgoing = expenditure.iterator();
        int notices = 0;
        int day = 0;
        for (int spending : expenditure) {
            if (day >= d) {
                if (spending >= doubledMedian(frequency, d)) {
                    notices++;
                }
                frequency[outgoing.next()]--;
            }
            frequency[spending]++;
            day++;
        }
        return notices;
    }

    private static int doubledMedian(int[] frequency, int size) {
        int lowerRank = (size - 1) / 2;
        int upperRank = size / 2;
        int lower = -1;
        int seen = 0;
        for (int value = 0; value < frequency.length; value++) {
            seen += frequency[value];
            if (lower < 0 && seen > lowerRank) {
                lower = value;
            }
            if (seen > upperRank) {
                return lower + value;
            }
        }
        throw new IllegalStateException("Incomplete trailing window");
    }
}
```

## 11. Code walkthrough

The median scan owns zero-based rank values and checks whether cumulative frequency is strictly greater than a rank. The second iterator starts at the first input element and advances once per notification-eligible day.

## 12. Detailed dry run

### Input


```text
6 2
1 3 4 2 8 3
```

### Initial state

Days 1 and 2 build the histogram for values 1 and 3.

### Step-by-step execution

| Day | Previous window | Doubled median | Spending | Notices |
|---|---|---|---|---|
| 3 | [1,3] | 4 | 4 | 1 |
| 4 | [3,4] | 7 | 2 | 1 |
| 5 | [4,2] | 6 | 8 | 2 |
| 6 | [2,8] | 10 | 3 | 2 |

### Final output


```text
2
```

## 13. Proof of correctness

At the start of each eligible day the histogram represents exactly the previous d values. Initialization builds that multiset; decrementing the earliest value and incrementing today’s value advances it by one day. A histogram’s first cumulative count above rank r identifies the r-th sorted value under zero-based indexing. For either parity, summing the two chosen ranks equals twice the median. The test therefore makes exactly the official decision each eligible day, and the counter sums those decisions.

## 14. Time and space complexity analysis

Let U = 201 and d be the trailing window length.

### Time complexity

Input iteration is Θ(n); each eligible day scans up to U bins. This is Θ(n) with U fixed.

### Space complexity

The U bins and two iterators constitute auxiliary storage. No window copy or sorting buffer is allocated.

### Approach comparison

| Approach | Time complexity | Auxiliary space | Advantages | Limitations |
|---|---|---|---|---|
| Baseline | O(n + (n − d)d log(d + 1)) | O(d) | Direct definition | Repeats sorting for overlapping windows. |
| Fenwick tree | O(n log U) | O(U) | Scales to wider numeric domains | More code for each update and lookup |
| Recommended | O(n + (n − d)U) | O(U) | One small exact histogram | Relies on bounded nonnegative expenditures |

## 15. Edge cases and boundary conditions

- When d=n there is no eligible day.
- When d=1 the threshold doubles the immediately previous value.
- Zero median makes every eligible nonnegative day notify.
- Equality with twice the median notifies.

## 16. Test cases and expected results

A slash in the input or output column separates lines. Every listed case was executed locally through the official HackerRank Java 8 starter driver. Additional examples were independently derived before execution.

| Test case | Input | Expected output | Purpose | Verification |
|---|---|---|---|---|
| TC01 | `9 5 / 2 3 4 2 3 6 8 4 5` | `2` | Official sample 1 | TESTED |
| TC02 | `5 4 / 1 2 3 4 4` | `0` | Official sample 2 | TESTED |
| TC03 | `1 1 / 200` | `0` | One day only | TESTED |
| TC04 | `3 2 / 0 0 0` | `1` | Median and spending both zero | TESTED |
| TC05 | `2 1 / 100 200` | `1` | Upper bound and exact threshold | TESTED |

## 17. Common mistakes and interview pitfalls

- Compare before sliding to exclude today from its threshold.
- For even d, add both central values without truncating their mean.
- A rank is reached when cumulative frequency exceeds that zero-based rank.

## 18. Interview follow-up questions and answers

- Can it process a one-shot stream? Retain outgoing values in a ring buffer of d entries.
- What if expenditure is unbounded? Use two balanced multisets or two heaps with lazy deletion.
- How would another percentile work? Replace the middle ranks with the desired order statistic.

## 19. Key takeaways and revision notes

Sliding medians on small integer domains are frequency scans. Time O(n + (n − d)U), auxiliary space O(U).

## 20. References and validation status

- Specification **VERIFIED**. The canonical challenge page supplies the statement, constraints, samples, and Java 8 starter. [HackerRank challenge](https://www.hackerrank.com/challenges/fraudulent-activity-notifications/problem).
- Java **COMPILED**. JDK 17 built the Java solution and its execution driver with both `--release 8` and `--release 17`. The Java 8 build ran on JDK 8. The Java 17 build ran on JDK 17 and JDK 21.
- Official samples **TESTED**. 2 official sample input/output sets passed.
- Additional cases **TESTED**. 3 table cases and the dry run passed. 1 stress cases passed.
- Differential testing **DIFFERENTIAL_TESTED**. 100 generated stdin cases matched an independent reference using seed 1729. Reference method — Sort each trailing window and inspect its middle ranks.
- HackerRank submission **UNVERIFIED**. No submission was made.
