# Problem 112: Queries with Fixed Length

## 1. Problem overview

| Attribute | Details |
|---|---|
| Problem number | 112 |
| Platform | HackerRank |
| Problem title | Queries with Fixed Length |
| Difficulty | Hard |
| Category | Stacks |
| Primary pattern | Monotonic maximum spans |
| Secondary patterns | Offline length aggregation, range dominance |
| Data structures | Index stack and length-indexed minima |
| Programming language | Java |
| Java compatibility | Java 17 target, tested on Java 8, 17 and 21 |
| Optimal time complexity | O(n + q) |
| Auxiliary space complexity | O(n) |
| Problem URL | [Official challenge](https://www.hackerrank.com/challenges/queries-with-fixed-length/problem) |
| Verification status | Verified |

## 2. Problem statement

For each requested length d, take every contiguous window of length d and compute its maximum. Return the minimum of those maxima in query order.

## 3. Constraints

Array length n is 1–100,000, values are 0 through 999,999, q is 1–100, and each d is between 1 and n. The input is unchanged between queries, so one preprocessing pass can answer every d.

## 4. Input and output format

### Input format

Read n and q, then n integers, then q lines with the window lengths.

### Output format

Return one minimum window maximum per query. The driver prints them on separate lines.

### Function signature

```java
public static List<Integer> solve(List<Integer> arr, List<Integer> queries)
```

### Sample input

Official sample.

```text
5 5
33 11 44 11 55
1
2
3
4
5
```

### Sample output

```text
11
33
44
44
55
```

### Sample explanation

Length one gives the global minimum 11. Length two has maximum 33 in the window [33,11]. Lengths three and four can attain 44, and length five must contain 55.

## 5. Interview explanation

For a single length, a monotonic deque would find all window maxima in linear time. I can avoid repeating that work by asking which windows can use a particular element as their maximum. I assign ties to the rightmost occurrence. That gives each index an interval bounded on the left by a strictly greater value and on the right by a greater-or-equal value. A monotonic stack discovers both boundaries. Each such interval can shrink around its pivot to any shorter length, so I record its value at the full length and propagate minima toward shorter lengths. Every window belongs to one pivot under the tie rule. Preprocessing and answering all queries therefore take linear time in the input and query counts. For a quick check, the answer at length one must be the global minimum and at full length it must be the global maximum.

## 6. Algorithmic intuition and pattern recognition

Treat a window as owned by its rightmost maximum. The owning maximum determines how far the window can expand without losing that ownership.

## 7. Approach 1 — Brute-force solution

### Intuition

For each query compute every window maximum by scanning its elements.

### Algorithm

1. For each d, enumerate window starts from 0 to n−d.
2. Scan the d elements to find the window maximum.
3. Take the smallest maximum.

### Pseudocode

```text
for d in queries:
    best = infinity
    for start in 0..n-d: best = min(best, max(arr[start..start+d)))
    emit best
```

### Complexity

Time O(sum_d (n−d+1)d). Auxiliary space O(1).

### Limitations

Overlapping windows recompute most of their maxima.

## 8. Approach 2 — Improved solution

Use a monotonic deque for each requested d. Expire old indices at the front and remove dominated values at the back.

Time O(nq). Auxiliary space O(n). This solves one length efficiently. Each new length still needs its own scan.

## 9. Approach 3 — Optimal solution

### 9.1 Core insight

A value chosen as the rightmost maximum owns windows inside one dominance interval, with at least one owned window for each length up to that interval length.

### 9.2 Algorithm

1. Scan indices with a decreasing stack, using a virtual final position to flush it.
2. When a value is popped, use the current index and remaining stack top as exclusive right and left boundaries.
3. Minimize the answer at the resulting full span length.
4. Sweep lengths downward to propagate every possible shorter window.

### 9.3 Data structure selection

The stack stores unresolved indices. The length table stores the smallest value of any pivot whose full span has that size before propagation.

### 9.4 Pseudocode

```text
for right from 0 to n:
    while stack nonempty and (right==n or topValue<=arr[right]):
        pivot = pop()
        left = topIndex or -1
        relax best[right-left-1] with arr[pivot]
    push right when right < n
for d from n-1 down to 1: best[d] = min(best[d], best[d+1])
```

### 9.5 Algorithm visualization

```mermaid
flowchart TD
    A[Scan next index or sentinel] --> B{Top value at most current value or sentinel?}
    B -->|Yes| C[Pop pivot and read left boundary]
    C --> D[Relax minimum for full pivot span]
    D --> B
    B -->|No and index exists| E[Push index]
    E --> A
    B -->|No and sentinel reached| F[Propagate minima toward shorter lengths]
    F --> G[Answer requested lengths]
```

## 10. Optimal Java code solution

Replace the supplied `Result` class with the class below. Put its imports with the starter imports and retain the supplied driver.

```java
import java.util.*;

class Result {
    public static List<Integer> solve(List<Integer> arr, List<Integer> queries) {
        int n = arr.size();
        int[] values = new int[n];
        int index = 0;
        for (int value : arr) {
            values[index++] = value;
        }

        int[] stack = new int[n];
        int size = 0;
        int[] best = new int[n + 1];
        Arrays.fill(best, Integer.MAX_VALUE);

        for (int right = 0; right <= n; right++) {
            while (size > 0 && (right == n || values[stack[size - 1]] <= values[right])) {
                int pivot = stack[--size];
                int left = size == 0 ? -1 : stack[size - 1];
                int length = right - left - 1;
                best[length] = Math.min(best[length], values[pivot]);
            }
            if (right < n) {
                stack[size++] = right;
            }
        }

        for (int length = n - 1; length >= 1; length--) {
            best[length] = Math.min(best[length], best[length + 1]);
        }

        List<Integer> answer = new ArrayList<>(queries.size());
        for (int length : queries) {
            answer.add(best[length]);
        }
        return answer;
    }
}
```

## 11. Code walkthrough

- The scan copies the list into a primitive array so index access is constant-time.
- Popping on equality hands ownership of tied windows to the rightward index.
- The virtual final position flushes all unresolved pivots without indexing arr[n].

## 12. Detailed dry run

### Input

```text
5 5
4 2 2 5 3
1
2
3
4
5
```

### Initial state

The stack is empty and all length entries start at infinity. Indices are zero-based.

### Step-by-step execution

| Step | Current element/state | Operation | Updated state | Result |
|---:|---|---|---|---|
| 1 | Right 0, 1 | Push 0 and 1 | Stack [0,1] | — |
| 2 | Right 2, value 2 | Pop equal index 1 then push 2 | Span 1, stack [0,2] | best[1]=2 |
| 3 | Right 3, value 5 | Pop indices 2 and 0 | Spans 2 and 3, then push 3 | best[2]=2, best[3]=4 |
| 4 | Right 4 then sentinel 5 | Push 4, then pop 4 and 3 | Spans 1 and 5 | best[5]=5 |
| 5 | Lengths 4 down to 1 | Propagate minima | Length 4 inherits length 5 | 2,2,4,5,5 |

### Final output

```text
2
2
4
5
5
```

## 13. Proof of correctness

When pivot p is popped, the current index is the first later greater-or-equal value. The remaining stack top is the nearest preceding strictly greater value, since dominated earlier indices were removed by a closer equal or greater index. The open interval between them contains p, has no value larger than p, and has no equal value to p's right. Any window with rightmost maximum p lies within it. Conversely for every length up to the interval size we can take a window within the interval containing p. Minimizing pivot values over eligible spans thus gives exactly the minimum window maximum for each length. Downward propagation implements that minimization.

## 14. Time and space complexity analysis

### Time complexity

For n values and q queries, each index is pushed and popped once. The length sweep is O(n), and answering queries is O(q), for O(n+q) total.

### Space complexity

The copy, stack and answer-by-length table each use O(n). The returned list has O(q) entries.

### Approach comparison

| Approach | Time | Auxiliary space | Trade-off |
|---|---|---|---|
| Baseline | O(sum_d (n−d+1)d) | O(1) | Direct expression of the objective |
| Per-query monotonic deque | O(nq) | O(n) | One pass per distinct window length |
| Recommended | O(n + q) | O(n) | Precomputes all lengths once |

## 15. Edge cases and boundary conditions

- Length one yields the minimum element and length n yields the maximum.
- Duplicate maxima follow the same rightmost ownership throughout.
- An increasing or decreasing array exercises different stack pop timing.

## 16. Test cases and expected results

The fixtures below ran locally on all three Java runtimes. Input and output cells preserve line order.

| Test case | Input | Expected output | Purpose | Verification |
|---|---|---|---|---|
| TC01 | 5 5<br>33 11 44 11 55<br>1<br>2<br>3<br>4<br>5 | 11<br>33<br>44<br>44<br>55 | Official sample | TESTED |
| TC02 | 5 5<br>1 2 3 4 5<br>1<br>2<br>3<br>4<br>5 | 1<br>2<br>3<br>4<br>5 | Official sample | TESTED |
| TC03 | 1 1<br>0<br>1 | 0 | Single zero | TESTED |
| TC04 | 4 4<br>7 7 7 7<br>4<br>2<br>2<br>1 | 7<br>7<br>7<br>7 | All equal with repeated queries | TESTED |
| TC05 | 4 3<br>8 6 4 2<br>2<br>3<br>4 | 4<br>6<br>8 | Decreasing array | TESTED |
| TC06 | 5 5<br>4 2 2 5 3<br>1<br>2<br>3<br>4<br>5 | 2<br>2<br>4<br>5<br>5 | Detailed dry run | TESTED |
| TC07 | Maximum increasing array and sentinel flush (generated) | 0<br>49999<br>99999 | Maximum increasing array and sentinel flush | TESTED |

## 17. Common mistakes and interview pitfalls

- Using symmetric strict boundaries in both directions can leave some tied windows unowned.
- Skipping the fallback sweep leaves lengths that have no full span unanswered.
- Forgetting the final flush loses spans that extend to the array end.

## 18. Interview follow-up questions and answers

- **If there is exactly one query, what would you use?** A monotonic deque is simpler and uses only O(d) window storage.
- **What if we wanted the maximum of window minima?** Reverse the comparisons and propagate maxima instead.
- **Why do longer spans contribute to shorter windows?** A matching-length window can be placed inside the span while still containing its pivot.

## 19. Key takeaways and revision notes

Use a unique owner for each window, then aggregate what each owner can contribute across lengths.

- Time O(n + q).
- Auxiliary space O(n).

## 20. References and validation status

- Official specification and Java starter. [HackerRank — Queries with Fixed Length](https://www.hackerrank.com/challenges/queries-with-fixed-length/problem)
- **VERIFIED**. The public statement and Java submission contract agree for the implemented behavior.
- **COMPILED**. JDK 17 compiled the code in Java 8 and Java 17 release modes.
- **TESTED**. 2 official sample fixture(s), 3 additional fixture(s), the dry run and 1 stress or numeric-width fixture(s) passed on each of Java 8, 17 and 21.
- **DIFFERENTIAL_TESTED**. 100 generated comparisons passed on each JVM with seed 1729. The reference used scanning the contents of every candidate window at each queried length.
- HackerRank acceptance **UNVERIFIED**. No platform submission was made.
