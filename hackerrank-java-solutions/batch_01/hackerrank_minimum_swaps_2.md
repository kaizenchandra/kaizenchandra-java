# Problem 2: Minimum Swaps 2

## 1. Problem overview

| Attribute | Details |
|---|---|
| Problem number | 2 |
| Platform | HackerRank |
| Problem title | Minimum Swaps 2 |
| Difficulty | Medium |
| Category | Arrays |
| Primary pattern | Permutation cycles |
| Secondary patterns | Direct indexing |
| Data structures | Boolean visited array |
| Programming language | Java |
| Java compatibility | Java 17 target. Execution checked on Java 8, 17 and 21. |
| Optimal time complexity | O(n) |
| Auxiliary space complexity | O(n) |
| Problem URL | [Official HackerRank challenge](https://www.hackerrank.com/challenges/minimum-swaps-2/problem) |
| Verification status | Verified |

## 2. Problem statement

The input contains each integer from 1 through n exactly once. A swap can exchange any two positions. Return the fewest swaps needed to put the numbers in increasing order.

## 3. Constraints

- 1 ≤ n ≤ 100,000.
- Each value lies in 1 through n and occurs once.

Each number directly identifies its target index, which eliminates a search for the element that belongs at a position. An iterative traversal avoids recursion on a cycle of length n.

## 4. Input and output format

### Input format

Read n, then a line with n integers.

### Output format

Return the minimum swap count as an int. The driver writes it on one line.

### Function signature


```java
static int minimumSwaps(int[] arr)
```

The first official example is shown below.

### Sample input


```text
4
4 3 1 2
```

### Sample output


```text
3
```

### Sample explanation

The permutation `[4,3,1,2]` has a single cycle through all four indices, which can be resolved in three swaps.

## 5. Interview explanation

I start by viewing the array as a mapping from each position to the position where its value belongs. Because the values are exactly 1 through n, the mapping is a permutation. I could repeatedly scan for the correct value at each position, which takes quadratic time. Instead I walk each permutation cycle once. A length-L cycle needs L minus one swaps: each swap can increase the total number of cycles by at most one, and we can keep fixing one position of a cycle until only a fixed point remains. I mark visited positions so that every cycle is counted once. That gives linear time and linear auxiliary space while preserving the input. For example, two disjoint cycles of lengths two and three contribute one and two swaps. An already correct position is a cycle of length one and costs zero.

## 6. Algorithmic intuition and pattern recognition

A target index computed from a value is a directed edge. Unique targets guarantee disjoint cycles, so the problem reduces to measuring their lengths. The same decomposition works for arbitrary distinct values after computing their sorted ranks.

## 7. Approach 1 — Brute-force solution

### Intuition

Place the correct value in each position by searching the suffix.

### Algorithm

1. Visit positions from left to right.
2. Scan for the required value when the current value differs.
3. Swap it into position and count the swap.

### Pseudocode


```text
for i from 0 to n - 1:
    if a[i] differs from i + 1:
        find i + 1 in the suffix
        swap into i and increment count
```

### Complexity

- Time O(n²).
- Auxiliary space O(1).

### Limitations

Each placement splits an existing cycle. The search can take linear time for each of n positions.

## 8. Approach 2 — Improved solution

Map each value to its current index with an int array. When fixing the next unsorted position, look up the target value and update the positions of the two swapped values. This takes linear time and space, mutates the input, and yields the swap sequence.

## 9. Approach 3 — Optimal solution

### 9.1 Core insight

The identity permutation has n cycles. A cycle of length L can be transformed into L fixed points in L − 1 swaps.

### 9.2 Algorithm

1. Initialize all indices as unvisited.
2. From each unvisited index follow the destination `arr[index] - 1` until reaching a visited index.
3. Add one less than the number of newly visited positions to the answer.

### 9.3 Data structure selection

The boolean array records counted positions without changing the original permutation.

### 9.4 Pseudocode


```text
for each index i:
    if i is unvisited:
        count positions while following j = arr[j] - 1
        answer += cycle length - 1
return answer
```

### 9.5 Algorithm visualization

The state transitions are shown in the dry-run table in section 12.

## 10. Optimal Java code solution

`minimumSwaps` and its helpers belong inside the supplied `Solution` class. Put any imports above the class. 


```java
static int minimumSwaps(int[] arr) {
    boolean[] visited = new boolean[arr.length];
    int swaps = 0;
    for (int start = 0; start < arr.length; start++) {
        if (visited[start]) {
            continue;
        }
        int length = 0;
        int position = start;
        while (!visited[position]) {
            visited[position] = true;
            length++;
            position = arr[position] - 1;
        }
        swaps += length - 1;
    }
    return swaps;
}
```

## 11. Code walkthrough

The outer loop chooses one start for each cycle. The inner walk converts 1-based values to 0-based destinations and records the number of positions discovered. A fixed point contributes zero.

## 12. Detailed dry run

### Input


```text
6
2 1 4 5 3 6
```

### Initial state

All indices unvisited. The swap count is zero.

### Step-by-step execution

| Start index | Destinations followed | Newly counted length | Total swaps |
|---:|---|---:|---:|
| 0 | 0 → 1 → 0 | 2 | 1 |
| 2 | 2 → 3 → 4 → 2 | 3 | 3 |
| 5 | 5 → 5 | 1 | 3 |

### Final output


```text
3
```

## 13. Proof of correctness

A permutation connects each index to exactly one successor and gives it one predecessor. Thus a walk from an unvisited index closes its own cycle. Swapping any two destinations either merges two cycles or splits one, so increasing the cycle count from c to n takes at least n − c swaps. In a length-L cycle, swapping a value into its correct position splits off one fixed point and leaves a length-(L − 1) cycle. Repeating attains the lower bound. The loop counts each original cycle once, giving n − c.

## 14. Time and space complexity analysis

Let n be the number of elements.

### Time complexity

Each position is considered once by the outer loop and marked once by an inner loop. This is worst-case O(n), the cost of reading the full permutation.

### Space complexity

There are n visitation flags and a constant number of integer counters. Input storage is reused without mutation.

### Approach comparison

| Approach | Time complexity | Auxiliary space | Advantages | Limitations |
|---|---|---|---|---|
| Baseline | O(n²) | O(1) | Direct sequence of swaps | Mutates the array and rescans suffixes |
| Position map | O(n) | O(n) | Produces swaps | Mutates input |
| Recommended | O(n) | O(n) | Preserves input and attains linear time | Tracks one flag per index |

## 15. Edge cases and boundary conditions

- A singleton or already sorted array has only fixed points.
- One maximal cycle needs n − 1 swaps.
- A reverse permutation consists of mirror swaps and may include one fixed center.

## 16. Test cases and expected results

A slash in the input or output column separates lines. Every listed case was executed locally through the HackerRank Java 8 starter driver. Additional examples were independently derived before execution.

| Test case | Input | Expected output | Purpose | Verification |
|---|---|---|---|---|
| TC01 | `4 / 4 3 1 2` | `3` | Official sample 1 | TESTED |
| TC02 | `5 / 2 3 4 1 5` | `3` | Official sample 2 | TESTED |
| TC03 | `7 / 1 3 5 2 4 6 7` | `3` | Official sample 3 | TESTED |
| TC04 | `1 / 1` | `0` | Singleton | TESTED |
| TC05 | `5 / 5 4 3 2 1` | `2` | Reverse order | TESTED |

## 17. Common mistakes and interview pitfalls

- Subtract one from values before accessing zero-based arrays.
- A length-L cycle needs L − 1 swaps.
- The argument relies on a permutation and requires a different model if target choices can repeat.

## 18. Interview follow-up questions and answers

- Can auxiliary space be constant? Yes. Mutate the array by repeatedly swapping the current value to its target index.
- What changes with adjacent swaps only? Each swap resolves one inversion, so the minimum is the inversion count.
- Can you recover the swaps? Fix one element at a time inside each cycle and record the traded indices.

## 19. Key takeaways and revision notes

A permutation needs one fewer swap than entries in each cycle. Follow destinations directly. Time O(n), auxiliary space O(n).

## 20. References and validation status

- Specification **VERIFIED**. The canonical challenge page supplies the statement, constraints, samples, and Java 8 starter. [HackerRank challenge](https://www.hackerrank.com/challenges/minimum-swaps-2/problem).
- Java **COMPILED**. JDK 17 built the assembled starter with both `--release 8` and `--release 17`. The Java 8 build ran on JDK 8. The Java 17 build ran on JDK 17 and JDK 21.
- Official samples **TESTED**. 3 official sample input/output sets passed.
- Additional cases **TESTED**. 2 table cases and the dry run passed. 1 stress cases passed.
- Differential testing **DIFFERENTIAL_TESTED**. 100 generated stdin cases matched an independent reference using seed 1729. Reference method — Breadth-first search over permutations linked by any one swap.
- HackerRank submission **UNVERIFIED**. No submission was made.
