# Problem 114: Lily's Homework

## 1. Problem overview

| Attribute | Details |
|---|---|
| Problem number | 114 |
| Platform | HackerRank |
| Problem title | Lily's Homework |
| Difficulty | Medium |
| Category | Sorting |
| Primary pattern | Minimum swaps via permutation cycles |
| Secondary patterns | Sorted target characterization |
| Data structures | Sorted array, rank map, visited array |
| Programming language | Java |
| Java compatibility | Java 17 target, tested on Java 8, 17 and 21 |
| Optimal time complexity | O(n log n) expected |
| Auxiliary space complexity | O(n) |
| Problem URL | [Official challenge](https://www.hackerrank.com/challenges/lilys-homework/problem) |
| Verification status | Verified |

## 2. Problem statement

An array of distinct values is beautiful when its sum of adjacent absolute differences is as small as possible among permutations of the values. Return the minimum number of arbitrary two-position swaps needed to reach a beautiful arrangement.

## 3. Constraints

There are 1–100,000 distinct values, each 1–2,000,000,000. Either sorted orientation attains the min-to-max distance. Computing that distance or sorting with arithmetic comparators is unnecessary.

## 4. Input and output format

### Input format

Read n, then n distinct integers.

### Output format

Return the minimum swap count as int.

### Function signature

```java
public static int lilysHomework(List<Integer> arr)
```

### Sample input

Official sample.

```text
4
2 5 3 1
```

### Sample output

```text
2
```

### Sample explanation

For [2,5,3,1] one can reach [1,2,3,5] with two swaps, and neither sorted direction can be reached in one.

## 5. Interview explanation

I first characterize the targets. Following the sequence from its global minimum to its maximum costs at least their difference. Any extra movement or any material before or after that path makes the sum larger because the numbers are distinct. So the only targets are sorted ascending and descending. After sorting a copy once, I map each value to its rank. That supplies a permutation from current indices to target indices for either direction. A cycle with L positions takes L minus one swaps, since a swap can increase the number of cycles by at most one, and the cycle can be repaired that many times. I count cycles for both directions and take the smaller count. Sorting dominates the running time. The cycle scans touch each position once per direction, and the input stays unchanged.

## 6. Algorithmic intuition and pattern recognition

The objective describes the target order, while the allowed swaps describe the distance to a target. Solve these two subproblems separately.

## 7. Approach 1 — Brute-force solution

### Intuition

Use breadth-first search over arrays reachable by arbitrary swaps until an increasing or decreasing sequence is found.

### Algorithm

1. Put the input permutation into a BFS queue.
2. Generate all neighbors obtained by swapping two values.
3. Return the distance to the first sorted target reached.

### Pseudocode

```text
BFS from input using every swap as an edge
return distance of first ascending or descending state
```

### Complexity

Time O(n³·n!). Auxiliary space O(n·n!).

### Limitations

Even a small increase in n causes a factorial state explosion.

## 8. Approach 2 — Improved solution

Sort the target and perform swaps that place the correct value at the next unresolved position, maintaining a current-location map.

Time O(n log n) expected. Auxiliary space O(n). The approach gives an explicit swap sequence. It mutates a working copy and must keep location entries synchronized for both orientations.

## 9. Approach 3 — Optimal solution

### 9.1 Core insight

Both orientations induce permutations on the same input indices, and their minimum swap counts equal n minus the number of permutation cycles.

### 9.2 Algorithm

1. Copy and sort the values and record each ascending rank.
2. Convert each original position to its ascending target rank.
3. For each direction, count cycles using the corresponding target index.
4. Return the smaller value of n minus cycle count.

### 9.3 Data structure selection

The ascending target array represents the permutation. Descending target indices are n−1−rank. A visited array ensures every vertex is counted once per direction.

### 9.4 Pseudocode

```text
rank = position of each value in sorted copy
for orientation in ascending, descending:
    cycles = count cycles of index -> oriented rank[value at index]
    answer = min(answer, n - cycles)
```

### 9.5 Algorithm visualization

Section 12 traces the index cycles induced by each sorted direction.

## 10. Optimal Java code solution

Replace the supplied `Result` class with the class below. Put its imports with the starter imports and retain the supplied driver.

```java
import java.util.*;

class Result {
    public static int lilysHomework(List<Integer> arr) {
        int n = arr.size();
        int[] values = new int[n];
        int index = 0;
        for (int value : arr) {
            values[index++] = value;
        }
        int[] sorted = values.clone();
        Arrays.sort(sorted);

        Map<Integer, Integer> rank = new HashMap<>();
        for (int i = 0; i < n; i++) {
            rank.put(sorted[i], i);
        }
        int[] ascendingTargets = new int[n];
        for (int i = 0; i < n; i++) {
            ascendingTargets[i] = rank.get(values[i]);
        }
        return Math.min(swaps(ascendingTargets, false), swaps(ascendingTargets, true));
    }

    private static int swaps(int[] targets, boolean descending) {
        boolean[] visited = new boolean[targets.length];
        int count = 0;
        for (int start = 0; start < targets.length; start++) {
            if (visited[start]) {
                continue;
            }
            count--;
            int position = start;
            while (!visited[position]) {
                visited[position] = true;
                count++;
                int rank = targets[position];
                position = descending ? targets.length - 1 - rank : rank;
            }
        }
        return count;
    }
}
```

## 11. Code walkthrough

- The original order is copied rather than changed.
- In swaps, starting a fresh cycle debits one and each visited node credits one, yielding L−1.
- The descending orientation reflects each ascending rank without a second sort.

## 12. Detailed dry run

### Input

```text
5
3 5 4 2 1
```

### Initial state

The sorted copy is [1,2,3,4,5]. Ascending targets are [2,4,3,1,0], descending targets [2,0,1,3,4].

### Step-by-step execution

| Step | Current element/state | Operation | Updated state | Result |
|---:|---|---|---|---|
| 1 | Ascending cycle | Follow 0→2→3→1→4→0 | One cycle of length 5 | 4 swaps |
| 2 | Descending nontrivial cycle | Follow 0→2→1→0 | One cycle of length 3 | 2 swaps |
| 3 | Descending fixed points | Visit indices 3 and 4 | Two singleton cycles | 0 additional swaps |
| 4 | Choose orientation | min(4,2) | Descending wins | 2 |

### Final output

```text
2
```

## 13. Proof of correctness

Any ordering includes a path between its smallest and largest values. The sum of absolute steps along that path is at least their difference. With distinct elements, equality for the entire array requires both extremes at the ends and all movement in one direction. Ascending and descending orders attain the bound.

For a target order, the value at each position gives a unique destination and thus a permutation. To become the identity, the cycle count must become n. One swap changes that count by at most one, and a cycle of length L can be split into fixed points by L−1 swaps. Counting both targets gives the minimum.

## 14. Time and space complexity analysis

### Time complexity

For n entries, sorting the primitive copy costs O(n log n) on the tested JDK 17 implementation. Rank-map operations are expected O(1) under ordinary hash distribution, and the cycle traversals are linear.

### Space complexity

Copies, map, and visited arrays use O(n) auxiliary space including sorting overhead. The answer is scalar.

### Approach comparison

| Approach | Time | Auxiliary space | Trade-off |
|---|---|---|---|
| Baseline | O(n³·n!) | O(n·n!) | Independent exact oracle on tiny arrays |
| Simulate optimal swaps | O(n log n) expected | O(n) | Produces a concrete sequence, needs map updates |
| Recommended | O(n log n) expected | O(n) | Computes both swap distances from one sorted copy |

## 15. Edge cases and boundary conditions

- A single element is already beautiful.
- Input sorted in either direction gives zero swaps.
- A target with many short cycles can beat the opposite direction’s one long cycle.

## 16. Test cases and expected results

The fixtures below ran locally on all three Java runtimes. Input and output cells preserve line order.

| Test case | Input | Expected output | Purpose | Verification |
|---|---|---|---|---|
| TC01 | 4<br>2 5 3 1 | 2 | Official sample | TESTED |
| TC02 | 1<br>2000000000 | 0 | Single element | TESTED |
| TC03 | 4<br>1 2 3 4 | 0 | Already ascending | TESTED |
| TC04 | 4<br>4 3 2 1 | 0 | Already descending | TESTED |
| TC05 | 5<br>3 5 4 2 1 | 2 | Detailed dry run | TESTED |
| TC06 | Maximum-size descending target (generated) | 0 | Maximum-size descending target | TESTED |

## 17. Common mistakes and interview pitfalls

- Considering only ascending order can overestimate the answer.
- Assuming one swap per misplaced value overcounts cycles.
- With duplicate values the value-to-rank map would not be a permutation, so the supplied distinctness matters.

## 18. Interview follow-up questions and answers

- **Could you avoid hashing?** Binary-search each value in the sorted copy and retain the same O(n log n) time.
- **How could you output the swaps?** Resolve each cycle by swapping a fixed anchor with the other cycle positions in the order needed by its direction.
- **What if only adjacent swaps were allowed?** Count inversions relative to each of the two sorted targets and take the smaller count.

## 19. Key takeaways and revision notes

Derive the exact target permutations before counting swaps. For arbitrary swaps, a length-L cycle costs L−1.

- Time O(n log n) expected.
- Auxiliary space O(n).

## 20. References and validation status

- Official specification and Java starter. [HackerRank — Lily's Homework](https://www.hackerrank.com/challenges/lilys-homework/problem)
- **VERIFIED**. The public statement and Java submission contract agree for the implemented behavior.
- **COMPILED**. JDK 17 compiled the code in Java 8 and Java 17 release modes.
- **TESTED**. 1 official sample fixture(s), 3 additional fixture(s), the dry run and 1 stress or numeric-width fixture(s) passed on each of Java 8, 17 and 21.
- **DIFFERENTIAL_TESTED**. 100 generated comparisons passed on each JVM with seed 1729. The reference used breadth-first search over all single-swap neighbors until a sorted orientation is reached.
- HackerRank acceptance **UNVERIFIED**. No platform submission was made.
