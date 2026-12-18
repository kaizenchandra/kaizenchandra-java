# Problem 188: Down to Zero II

## 1. Problem overview

| Attribute | Details |
|---|---|
| Problem number | 188 |
| Platform | HackerRank |
| Problem title | Down to Zero II |
| Difficulty | Medium |
| Category | Dynamic programming |
| Primary pattern | Reverse relaxation of decreasing moves |
| Secondary patterns | Factor enumeration, shared query preprocessing |
| Data structures | One static minimum-distance array |
| Programming language | Java |
| Java compatibility | Java 17 target, tested on Java 8, 17 and 21 |
| Optimal time complexity | O(N log(N+1)+Q) |
| Auxiliary space complexity | O(N) |
| Problem URL | [Official challenge](https://www.hackerrank.com/challenges/down-to-zero-ii/problem) |
| Verification status | Verified |

## 2. Problem statement

Starting at n, in one move either decrement by one, or factor n as a·b with a,b>1 and replace it by max(a,b). Find the fewest moves to reach zero for each query.

## 3. Constraints

There are 1–1,000 queries with 0≤n≤10⁶. Every allowed move strictly decreases a positive number.

## 4. Input and output format

### Input format

Read Q and then one starting value per line.

### Output format

Return the minimum move count for each query.

### Function signature

```java
public static int downToZero(int n)
```

### Sample input

Official sample.

```text
2
3
4
```

### Sample output

```text
3
3
```

### Sample explanation

3 needs three decrements. 4 can go to 2 by factoring 2×2, then to 1 and 0, also three moves.

## 5. Interview explanation

I view the integers as a directed graph. Every move decreases the value, so the shortest distances to zero can be evaluated in increasing numerical order. Factoring every number independently would repeat trial divisions. Instead, when I reach value a and know its best distance, I relax all reverse factor edges from products a times b where two is at most b and b is at most a. Those are exactly the numbers that can move to a as their larger factor. I also use the decrement predecessor when I compute each state. The product bound keeps the loops finite. I precompute once for the verified million-value limit, and then each query just indexes the immutable-by-use distance table. For example, distance for two can immediately supply a candidate for four, but one is never considered as a factor.

## 6. Algorithmic intuition and pattern recognition

Reverse the factor move to generate products of known states. This turns independent factoring into bounded loops over factor pairs.

## 7. Approach 1 — Brute-force solution

### Intuition

For each query, run a breadth-first search from n using trial division to generate legal moves.

### Algorithm

1. Start from the query value.
2. For each visited integer, enqueue its decrement and its larger factor for every valid product.
3. Stop when zero is first reached.

### Pseudocode

```text
BFS(n):
    neighbors(x) = x-1 and max(a,b) for each a*b=x with a,b>1
    return first distance to 0
```

### Complexity

Time O(Q·N√N) upper bound. Auxiliary space O(N).

### Limitations

Separate searches repeat states and trial division work across queries.

## 8. Approach 2 — Improved solution

Compute distance[n] in ascending order, factoring each n by testing all divisors through √n.

Time O(N√N+Q). Auxiliary space O(N). This shares state distances but still explores many nondivisors. Reverse product generation visits only legal factor edges.

## 9. Approach 3 — Optimal solution

### 9.1 Core insight

Every factor edge to a from a·b can be relaxed once from a when 2≤b≤a.

### 9.2 Algorithm

1. Initialize zero's distance to zero and other entries to a safe fallback.
2. Process x from 1 to N and relax it via x−1.
3. Use x's finalized distance to relax products x·b within the bound and with 2≤b≤x.
4. Answer every query by looking up its stored distance.

### 9.3 Data structure selection

A static int array amortizes initialization across queries. Relaxations only touch greater indices, except the current decrement update.

### 9.4 Pseudocode

```text
dist[0]=0
for x = 1..N:
    dist[x] = min(dist[x],dist[x-1]+1)
    for b = 2..min(x,N/x):
        dist[x*b] = min(dist[x*b],dist[x]+1)
return dist[query]
```

### 9.5 Algorithm visualization

Section 12 traces the first factor routes that beat repeated decrements.

## 10. Optimal Java code solution

Replace the supplied `Result` class with the class below. Put its imports with the starter imports and retain the supplied driver.

```java
import java.util.*;

class Result {
    private static final int LIMIT = 1_000_000;
    private static final int[] DISTANCE = precompute();

    public static int downToZero(int n) {
        return DISTANCE[n];
    }

    private static int[] precompute() {
        int[] distance = new int[LIMIT + 1];
        Arrays.fill(distance, LIMIT);
        distance[0] = 0;
        for (int from = 1; from <= LIMIT; from++) {
            distance[from] = Math.min(distance[from], distance[from - 1] + 1);
            int largestFactor = Math.min(from, LIMIT / from);
            for (int factor = 2; factor <= largestFactor; factor++) {
                int product = from * factor;
                distance[product] = Math.min(distance[product], distance[from] + 1);
            }
        }
        return distance;
    }
}
```

## 11. Code walkthrough

- The factor loop skips b=1 because no legal factor move uses it.
- The upper bound N/x prevents a product past the table and b≤x makes x the larger factor.
- The decrement update is applied before reverse products so the source cost is final.

## 12. Detailed dry run

### Input

```text
3
6
10
12
```

### Initial state

Distance zero is 0. Other entries start at a safe upper sentinel.

### Step-by-step execution

| Step | Current element/state | Operation | Updated state | Result |
|---:|---|---|---|---|
| 1 | Process 1 and 2 | Decrement gives 1 and 2 moves | Factor reverse edge 4→2 records 3 | d[4]=3 |
| 2 | Process 3 | Distance 3; relax 6→3 | Record 4 for 6 | d[6]=4 |
| 3 | Process 4 | Final d[4]=3; relax 12→4 | Record 4 for 12 | d[12]=4 |
| 4 | Process 5 | Final d[5]=4; relax 10→5 | Record 5 for 10 | d[10]=5 |

### Final output

```text
4
5
4
```

## 13. Proof of correctness

Every legal successor of x is strictly smaller. The decrement candidate x−1 is already finalized when x is processed. For a factor transition x=a·b to a≥b>1, the relaxation was already made when processing a, since its product loop includes b. Conversely every product relaxation is such a legal transition. Thus the final minimum at x is over exactly its legal moves with correct successor distances. Induction from zero proves every table entry.

## 14. Time and space complexity analysis

### Time complexity

N is the preprocessing bound and Q the query count. The product loops perform at most a harmonic sum of N/x operations, O(N log(N+1)); all queries then take O(Q).

### Space complexity

The static table has N+1 integers. Query processing needs no additional array.

### Approach comparison

| Approach | Time | Auxiliary space | Trade-off |
|---|---|---|---|
| Baseline | O(Q·N√N) upper bound | O(N) | Independent query oracle |
| Ascending DP with trial division | O(N√N+Q) | O(N) | Simpler transitions, more divisor checks |
| Recommended | O(N log(N+1)+Q) | O(N) | Preprocesses every query result with one legal-edge sweep |

## 15. Edge cases and boundary conditions

- Zero is already solved and takes no moves.
- One can only decrement to zero.
- A perfect square permits going immediately to its square root.

## 16. Test cases and expected results

The fixtures below ran locally on all three Java runtimes. Input and output cells preserve line order.

| Test case | Input | Expected output | Purpose | Verification |
|---|---|---|---|---|
| TC01 | 2<br>3<br>4 | 3<br>3 | Official sample | TESTED |
| TC02 | 1<br>0 | 0 | Minimum value | TESTED |
| TC03 | 1<br>1 | 1 | Only one decrement | TESTED |
| TC04 | 1<br>16 | 4 | A perfect square | TESTED |
| TC05 | 3<br>6<br>10<br>12 | 4<br>5<br>4 | Detailed dry run | TESTED |
| TC06 | Largest queries and zero in one run (generated) | 7<br>7<br>0 | Largest queries and zero in one run | TESTED |

## 17. Common mistakes and interview pitfalls

- Replacing a composite value by the smaller factor violates the move rule.
- Allowing factor one creates a self transition instead of a legal decrease.
- Computing product relaxations before finalizing the source can use a stale distance.

## 18. Interview follow-up questions and answers

- **Why is ascending order sufficient?** All forward moves go to smaller values, so every dependency is already computed.
- **Would you precompute for a single small query?** A bounded table or on-demand BFS might be cheaper than initializing all one million slots.
- **Can you recover a shortest move sequence?** Record the successor achieving each final relaxation and follow it down to zero.

## 19. Key takeaways and revision notes

Generate reverse multiplication edges from finalized states instead of factoring each input separately.

- Time O(N log(N+1)+Q).
- Auxiliary space O(N).

## 20. References and validation status

- Official specification and Java starter. [HackerRank — Down to Zero II](https://www.hackerrank.com/challenges/down-to-zero-ii/problem)
- **VERIFIED**. The public statement and Java submission contract agree for the implemented behavior.
- **COMPILED**. JDK 17 compiled the code in Java 8 and Java 17 release modes.
- **TESTED**. 1 official sample or worked-example fixture(s), 3 additional fixture(s), the dry run and 1 stress or numeric-width fixture(s) passed on each of Java 8, 17 and 21.
- **DIFFERENTIAL_TESTED**. 100 generated comparisons passed on each JVM with seed 1729. The reference used trial-division recurrence on tiny values and reverse-free forward wavefront search on the largest cases.
- HackerRank acceptance **UNVERIFIED**. No platform submission was made.
