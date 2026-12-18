# Problem 148: Sherlock and Cost

## 1. Problem overview

| Attribute | Details |
|---|---|
| Problem number | 148 |
| Platform | HackerRank |
| Problem title | Sherlock and Cost |
| Difficulty | Medium |
| Category | Dynamic programming |
| Primary pattern | Endpoint-state maximization |
| Secondary patterns | Convexity, rolling state |
| Data structures | Two scores and the previous bound |
| Programming language | Java |
| Java compatibility | Java 17 target, tested on Java 8, 17 and 21 |
| Optimal time complexity | O(n) |
| Auxiliary space complexity | O(1) |
| Problem URL | [Official challenge](https://www.hackerrank.com/challenges/sherlock-and-cost/problem) |
| Verification status | Verified |

## 2. Problem statement

For each position choose A[i] from 1 through B[i]. Maximize the sum of absolute differences between consecutive chosen values.

## 3. Constraints

There are 1–20 cases, 2–100,000 entries per case, and 1≤B[i]≤100. The maximum total difference is at most 99(n−1), within int.

## 4. Input and output format

### Input format

Read the case count, then n and the bounds array for each case.

### Output format

Return the maximum total as int.

### Function signature

```java
public static int cost(List<Integer> B)
```

### Sample input

Official sample.

```text
1
5
10 1 10 1 10
```

### Sample output

```text
36
```

### Sample explanation

For [10,1,10,1,10], choosing each upper bound yields four differences of 9, for a total of 36.

## 5. Interview explanation

The straightforward dynamic program would keep one score for every possible value at the last position. We can reduce that to two. If I fix a position's neighbors, the part of the objective involving its value is a sum of absolute distances. That function is convex, so the maximum across its interval is attained at an endpoint, one or B at that position. Starting from an optimum, I can move each coordinate to an endpoint without reducing the total. Then I track the best score ending low and ending high. Each new state compares the two possibilities from the previous endpoint. I compute both updates from the old states before replacing them. This gives a constant amount of work per entry and constant extra storage.

## 6. Algorithmic intuition and pattern recognition

Inside a single interval, interior values cannot be better than both endpoints for a convex objective. Once positions have two choices, only the immediately previous position matters.

## 7. Approach 1 — Brute-force solution

### Intuition

Enumerate every allowed value assignment and calculate all adjacent differences.

### Algorithm

1. Choose one value from each interval 1 through B[i].
2. Evaluate the total edge cost for each complete assignment.
3. Return the best total.

### Pseudocode

```text
for A in product of each position's allowed values:
    score = sum abs(A[i]-A[i-1])
    maximize score
```

### Complexity

Time O(n·Mⁿ). Auxiliary space O(n).

### Limitations

M=max B[i]. The enumeration grows exponentially, even when many intervals are small.

## 8. Approach 2 — Improved solution

DP over all possible ending values, checking every preceding value before taking a maximum.

Time O(nM²). Auxiliary space O(M). This is polynomial and generalizes arbitrary transition costs. Convexity in this problem permits endpoint compression.

## 9. Approach 3 — Optimal solution

### 9.1 Core insight

Some optimal array picks only endpoints. The best score for either current endpoint depends only on whether the previous endpoint was low or high.

### 9.2 Algorithm

1. Initialize low and high to zero for the first position.
2. For each later bound compute both scores using the prior two states and the appropriate absolute differences.
3. Replace the previous states together.
4. Return max(low,high).

### 9.3 Data structure selection

The two scores summarize all prefixes ending at 1 or at the previous upper bound. The previous bound lets the current transition calculate high-to-high and high-to-low distances.

### 9.4 Pseudocode

```text
L,H = 0,0
for consecutive bounds p,b:
    nextL = max(L,H+p-1)
    nextH = max(L+b-1,H+abs(b-p))
    L,H = nextL,nextH
return max(L,H)
```

### 9.5 Algorithm visualization

Section 12 traces the endpoint transition scores at each prefix.

## 10. Optimal Java code solution

Replace the supplied `Result` class with the class below. Put its imports with the starter imports and retain the supplied driver.

```java
import java.util.*;

class Result {
    public static int cost(List<Integer> B) {
        Iterator<Integer> bounds = B.iterator();
        int previousBound = bounds.next();
        int low = 0;
        int high = 0;
        while (bounds.hasNext()) {
            int bound = bounds.next();
            int nextLow = Math.max(low, high + previousBound - 1);
            int nextHigh = Math.max(low + bound - 1, high + Math.abs(bound - previousBound));
            previousBound = bound;
            low = nextLow;
            high = nextHigh;
        }
        return Math.max(low, high);
    }
}
```

## 11. Code walkthrough

- The first bound is read before any transition, because a single chosen element has no adjacent cost.
- The low-to-low difference is zero.
- Both next scores are computed before the shared state is changed.

## 12. Detailed dry run

### Input

```text
1
4
5 2 4 6
```

### Initial state

At the first bound 5, both endpoint scores are zero.

### Step-by-step execution

| Step | Current element/state | Operation | Updated state | Result |
|---:|---|---|---|---|
| 1 | Previous 5, current 2 | Compare four transitions | L=max(0,4)=4; H=max(1,3)=3 | 4 |
| 2 | Previous 2, current 4 | Compare four transitions | L=max(4,4)=4; H=max(7,5)=7 | 7 |
| 3 | Previous 4, current 6 | Compare four transitions | L=max(4,10)=10; H=max(9,9)=9 | 10 |

### Final output

```text
10
```

## 13. Proof of correctness

Fix all positions except one. Its incident edges contribute a convex function of the chosen value, so at least one endpoint of its valid interval scores at least as high as any interior value. Starting from an optimum, make this replacement at each coordinate. The total never decreases and remains optimal, proving an endpoint-only optimum exists. Its ending value at the next index is determined by one of the two endpoint choices, and its prefix is optimal for its preceding endpoint or could be improved. The two transition formulas therefore give the best scores for each prefix and ending endpoint by induction.

## 14. Time and space complexity analysis

### Time complexity

For n bounds, each new position calculates four constant-time transitions, O(n).

### Space complexity

Two prior scores, temporary successors and the previous bound use O(1) auxiliary space.

### Approach comparison

| Approach | Time | Auxiliary space | Trade-off |
|---|---|---|---|
| Baseline | O(n·Mⁿ) | O(n) | Reference for short arrays |
| Full-value DP | O(nM²) | O(M) | Can handle costs with interior optima |
| Recommended | O(n) | O(1) | Optimal endpoint restriction with rolling state |

## 15. Edge cases and boundary conditions

- When every bound is one, the total is zero.
- When a single position has bound one, its two states are identical.
- Even on constant large bounds, alternating 1 and B can maximize the sum.

## 16. Test cases and expected results

The fixtures below ran locally on all three Java runtimes. Input and output cells preserve line order.

| Test case | Input | Expected output | Purpose | Verification |
|---|---|---|---|---|
| TC01 | 1<br>5<br>10 1 10 1 10 | 36 | Official sample | TESTED |
| TC02 | 1<br>2<br>1 3 | 2 | Two endpoints | TESTED |
| TC03 | 1<br>3<br>1 1 1 | 0 | All bounds one | TESTED |
| TC04 | 1<br>3<br>3 3 3 | 4 | Constant upper bounds | TESTED |
| TC05 | 1<br>4<br>5 2 4 6 | 10 | Detailed dry run | TESTED |
| TC06 | Maximum length and optimal alternating endpoints (generated) | 9899901 | Maximum length and optimal alternating endpoints | TESTED |

## 17. Common mistakes and interview pitfalls

- Greedily choosing the current largest difference may hurt the following edge.
- Updating low before calculating nextHigh can use a state from the wrong index.
- Assuming the high-to-high difference is never useful loses valid transitions.

## 18. Interview follow-up questions and answers

- **How would you reconstruct A?** Store which previous endpoint gave each DP state, then backtrack from the final maximum.
- **What if the objective were to minimize the sum?** Convexity no longer guarantees endpoints for minimization, and taking every A[i]=1 immediately works here.
- **How would an arbitrary transition cost change the DP?** Keep all allowed ending values unless a separate property justifies compression.

## 19. Key takeaways and revision notes

Prove endpoints suffice using convexity, then propagate both endpoint possibilities instead of making local greedy choices.

- Time O(n).
- Auxiliary space O(1).

## 20. References and validation status

- Official specification and Java starter. [HackerRank — Sherlock and Cost](https://www.hackerrank.com/challenges/sherlock-and-cost/problem)
- **VERIFIED**. The public statement and Java submission contract agree for the implemented behavior.
- **COMPILED**. JDK 17 compiled the code in Java 8 and Java 17 release modes.
- **TESTED**. 1 official sample or worked-example fixture(s), 3 additional fixture(s), the dry run and 1 stress or numeric-width fixture(s) passed on each of Java 8, 17 and 21.
- **DIFFERENTIAL_TESTED**. 100 generated comparisons passed on each JVM with seed 1729. The reference used enumeration of every allowed A array on short bounded inputs.
- HackerRank acceptance **UNVERIFIED**. No platform submission was made.
