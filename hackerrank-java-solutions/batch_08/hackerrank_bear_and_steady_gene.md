# Problem 178: Bear and Steady Gene

## 1. Problem overview

| Attribute | Details |
|---|---|
| Problem number | 178 |
| Platform | HackerRank |
| Problem title | Bear and Steady Gene |
| Difficulty | Medium |
| Category | Sliding window |
| Primary pattern | Shortest feasible replacement window |
| Secondary patterns | Complement counts, monotone two pointers |
| Data structures | Four base counters and window endpoints |
| Programming language | Java |
| Java compatibility | Java 17 target, tested on Java 8, 17 and 21 |
| Optimal time complexity | O(n) |
| Auxiliary space complexity | O(1) |
| Problem URL | [Official challenge](https://www.hackerrank.com/challenges/bear-and-steady-gene/problem) |
| Verification status | Verified |

## 2. Problem statement

A steady DNA string has the same count of A, C, G and T. Replace a single contiguous substring with any string of the same length. Return the shortest length that can make the entire string steady, or zero if it is steady already.

## 3. Constraints

The gene has 4–500,000 letters from A, C, G, T, and its length is divisible by four. The replacement can fill only positions inside the chosen window.

## 4. Input and output format

### Input format

Read n followed by the gene string.

### Output format

Return the minimum replacement length as int.

### Function signature

```java
public static int steadyGene(String gene)
```

### Sample input

Official sample.

```text
8
GAAATAAA
```

### Sample output

```text
5
```

### Sample explanation

GAAATAAA has too many A bases. A shortest length-five window removes enough A copies from the unchanged outside region, so the window can be filled with the missing bases.

## 5. Interview explanation

I count bases outside the window I plan to replace. Each outside count must be at most one quarter of the total length, because positions outside cannot be edited. This condition is also sufficient: for each base I fill the window with the difference between its quota and outside count, and those four deficits add up exactly to the window length. That gives a monotone sliding window. Extending right removes one base from the unchanged counts, so it can make the window feasible. Once feasible, I try shrinking from the left while tracking the shortest valid length. Every base enters and leaves at most once. I store only four counts, and if the initial whole-string counts already meet quota, I return zero immediately.

## 6. Algorithmic intuition and pattern recognition

Instead of describing every possible replacement, describe the portion that stays fixed. The missing counts uniquely determine a feasible replacement multiset.

## 7. Approach 1 — Brute-force solution

### Intuition

Evaluate every substring by recounting all outside bases.

### Algorithm

1. Enumerate all window start and end pairs, including the empty window.
2. Count bases outside the candidate window.
3. Minimize length over windows with no outside count above quota.

### Pseudocode

```text
for each candidate window:
    outside = count characters not in window
    if all outside counts <= quota: minimize length
```

### Complexity

Time O(n³). Auxiliary space O(1).

### Limitations

Repeated outside counts and quadratic windows are too costly for the input limit.

## 8. Approach 2 — Improved solution

Binary-search the minimum feasible length and test each length by a fixed-size rolling window.

Time O(n log n). Auxiliary space O(1). Feasibility is monotone in length since a valid window can be extended. The variable-window algorithm exploits monotone endpoints directly.

## 9. Approach 3 — Optimal solution

### 9.1 Core insight

Only outside counts matter, and adding positions to the replacement can never increase those counts.

### 9.2 Algorithm

1. Count all four bases and check if the empty window is valid.
2. Expand right, decrementing the entering base's outside count.
3. While valid, save the length and restore the base at the left edge before advancing it.
4. Return the smallest observed valid length.

### 9.3 Data structure selection

Four counters represent outside frequencies. Endpoint movement updates one counter per step.

### 9.4 Pseudocode

```text
if outside <= quota for all bases: return 0
for right from 0 to n-1:
    decrement outside[gene[right]]
    while all outside <= quota:
        best = min(best,window length)
        increment outside[gene[left++]]
```

### 9.5 Algorithm visualization

Section 12 traces the outside A count during expansions and successful shrinks.

## 10. Optimal Java code solution

Replace the supplied `Result` class with the class below. Put its imports with the starter imports and retain the supplied driver.

```java
class Result {
    public static int steadyGene(String gene) {
        int[] outside = new int[4];
        for (int i = 0; i < gene.length(); i++) {
            outside[index(gene.charAt(i))]++;
        }
        int quota = gene.length() / 4;
        if (fits(outside, quota)) {
            return 0;
        }

        int best = gene.length();
        int left = 0;
        for (int right = 0; right < gene.length(); right++) {
            outside[index(gene.charAt(right))]--;
            while (fits(outside, quota)) {
                best = Math.min(best, right - left + 1);
                outside[index(gene.charAt(left++))]++;
            }
        }
        return best;
    }

    private static boolean fits(int[] count, int quota) {
        return count[0] <= quota && count[1] <= quota && count[2] <= quota && count[3] <= quota;
    }

    private static int index(char base) {
        switch (base) {
            case 'A': return 0;
            case 'C': return 1;
            case 'G': return 2;
            default: return 3;
        }
    }
}
```

## 11. Code walkthrough

- The fixed base mapping keeps the counter updates branch-light.
- Each window has a computable replacement whenever its outside counts fit.
- Since the already-steady case returns early, a feasible window never shrinks past empty.

## 12. Detailed dry run

### Input

```text
8
GAATATAA
```

### Initial state

Counts are A=5, C=0, G=1, T=2. Each quota is 2.

### Step-by-step execution

| Step | Current element/state | Operation | Updated state | Result |
|---:|---|---|---|---|
| 1 | Extend to index 4 | Window GAATA removes three As | Outside [A=2,C=0,G=0,T=1] | Best 5 |
| 2 | Drop index 0 | Restore G, still feasible | Window AATA, outside A=2 | Best 4 |
| 3 | Drop index 1 | Restore A, which exceeds quota | Outside A=3 | Expand again |
| 4 | Extend through index 7 | Later feasible window ATAA at indices 4–7 | Another length 4 solution | Best 4 |

### Final output

```text
4
```

## 13. Proof of correctness

A window is feasible only if no outside count exceeds quota. If all outside counts are within the bound, their deficits are nonnegative and sum to the window length, so filling those exact counts makes the gene steady. The sliding window tests feasibility at every step. For a fixed right endpoint, shrinking left while feasible finds the shortest available window ending there. Any earlier start already discarded was part of a recorded feasible window with a smaller or equal right endpoint, so retaining that start for a later endpoint cannot improve the best length. Thus no optimal window is missed.

## 14. Time and space complexity analysis

### Time complexity

Each of n positions enters once and leaves at most once. The four-counter test is constant-time, so total O(n).

### Space complexity

The four counters and two indices use O(1) auxiliary space.

### Approach comparison

| Approach | Time | Auxiliary space | Trade-off |
|---|---|---|---|
| Baseline | O(n³) | O(1) | Exact small-case baseline |
| Binary search on the length | O(n log n) | O(1) | Reuses a fixed-window feasibility check |
| Recommended | O(n) | O(1) | Linear shortest feasible-window search |

## 15. Edge cases and boundary conditions

- An already steady gene needs zero replacement.
- A gene of one repeated base needs to replace three quarters of its letters.
- A minimum window can end at the last character.

## 16. Test cases and expected results

The fixtures below ran locally on all three Java runtimes. Input and output cells preserve line order.

| Test case | Input | Expected output | Purpose | Verification |
|---|---|---|---|---|
| TC01 | 8  <br>GAAATAAA | 5 | Official sample | TESTED |
| TC02 | 4<br>ACGT | 0 | Minimum steady string | TESTED |
| TC03 | 4<br>AAAA | 3 | Minimum all one base | TESTED |
| TC04 | 8<br>AACCGGTA | 1 | Only one base needs replacement | TESTED |
| TC05 | 8<br>GAATATAA | 4 | Detailed dry run | TESTED |
| TC06 | Maximum-length single-base gene (generated) | 375000 | Maximum-length single-base gene | TESTED |

## 17. Common mistakes and interview pitfalls

- Requiring the window itself to contain equal base counts solves the wrong condition.
- Counting a window that still leaves a base over quota cannot be fixed by any replacement.
- Restoring the wrong base during shrink corrupts the outside count invariant.

## 18. Interview follow-up questions and answers

- **Would any quotas summing to n work?** Yes, compare each outside count to its own target quota.
- **Can you return the actual valid replacement?** Save the best window, recompute outside deficits and fill the window with them in any order.
- **What if replacements were restricted to at most k isolated positions?** The substring requirement disappears, so simply sum all positive global surpluses.

## 19. Key takeaways and revision notes

Check the complement of the candidate window. Feasibility needs only outside counts no greater than their quotas.

- Time O(n).
- Auxiliary space O(1).

## 20. References and validation status

- Official specification and Java starter. [HackerRank — Bear and Steady Gene](https://www.hackerrank.com/challenges/bear-and-steady-gene/problem)
- **VERIFIED**. The public statement and Java submission contract agree for the implemented behavior.
- **COMPILED**. JDK 17 compiled the code in Java 8 and Java 17 release modes.
- **TESTED**. 1 official sample or worked-example fixture(s), 3 additional fixture(s), the dry run and 1 stress or numeric-width fixture(s) passed on each of Java 8, 17 and 21.
- **DIFFERENTIAL_TESTED**. 100 generated comparisons passed on each JVM with seed 1729. The reference used independent increasing-length window search with outside substring histograms.
- HackerRank acceptance **UNVERIFIED**. No platform submission was made.
