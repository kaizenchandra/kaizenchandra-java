# Problem 140: Almost Sorted

## 1. Problem overview

| Attribute | Details |
|---|---|
| Problem number | 140 |
| Platform | HackerRank |
| Problem title | Almost Sorted |
| Difficulty | Medium |
| Category | Arrays |
| Primary pattern | First and last descent |
| Secondary patterns | Candidate verification, two-pointer reversal |
| Data structures | Primitive working copy |
| Programming language | Java |
| Java compatibility | Java 17 target, tested on Java 8, 17 and 21 |
| Optimal time complexity | O(n) |
| Auxiliary space complexity | O(n) |
| Problem URL | [Official challenge](https://www.hackerrank.com/challenges/almost-sorted/problem) |
| Verification status | Verified |

## 2. Problem statement

Decide whether the array is already sorted or can be sorted by exactly one swap or one contiguous reversal. If both work, prefer the swap. Print the operation with one-based indices when needed.

## 3. Constraints

There are 2–100,000 distinct values in 0–1,000,000. Strict ascents and descents are unambiguous, and linear full-array verification is affordable.

## 4. Input and output format

### Input format

Read n then n integers.

### Output format

Print yes for an already sorted array. If one operation suffices, print yes and then swap l r or reverse l r. Otherwise print no.

### Function signature

```java
public static void almostSorted(List<Integer> arr)
```

### Sample input

Official sample.

```text
2
4 2
```

### Sample output

```text
yes
swap 1 2
```

### Sample explanation

For [4,2], swapping the two entries sorts the list, so the second line is swap 1 2.

## 5. Interview explanation

I find the first adjacent descent and the last one. If there is no descent, the array is already sorted. Otherwise, for a fixable array, the left index of the first descent and the right index of the last descent are the only possible operation endpoints. A valid reversal turns one increasing segment backward, so its first and last internal pairs descend and everything outside the segment remains sorted across the boundary. A valid swap similarly produces descents at the swapped endpoints when viewed from the sorted array. I test the swap first because the problem gives it priority, then undo it and test the reversal. Checking the entire result catches cases where intervals look promising but still violate a boundary comparison.

## 6. Algorithmic intuition and pattern recognition

Any valid one-operation edit has a localized footprint in adjacent order. The first and last descents reveal that footprint's endpoints when a solution exists.

## 7. Approach 1 — Brute-force solution

### Intuition

Try every pair of indices as both a swap and a reversal.

### Algorithm

1. Return yes if the array is already sorted.
2. Test every swap, then every reversal.
3. Print the first permitted result in the required priority.

### Pseudocode

```text
for all i < j: if swap(i,j) makes sorted: report swap
for all i < j: if reverse(i,j) makes sorted: report reverse
report no
```

### Complexity

Time O(n³). Auxiliary space O(n).

### Limitations

Each of O(n²) candidate pairs requires a full check.

## 8. Approach 2 — Improved solution

Sort a copy and use the first and last mismatched indices as candidates.

Time O(n log n). Auxiliary space O(n). This also produces unique endpoints and is easy to verify, but sorting is unnecessary when endpoints can be obtained from descents.

## 9. Approach 3 — Optimal solution

### 9.1 Core insight

A sortable unsorted input's first descent starts at its left operation endpoint, and its last descent ends at its right endpoint.

### 9.2 Algorithm

1. Find the first descent, or print yes if absent.
2. Find the right index of the last descent.
3. Swap those endpoints on a working copy and check sortedness.
4. If the swap fails, restore it and try reversing the candidate interval.

### 9.3 Data structure selection

The primitive copy isolates candidate edits from the caller's list and supports constant-time index operations.

### 9.4 Pseudocode

```text
left = first index of a descent
right = last index that ends a descent
if no descent: print yes
else if swapping left,right sorts: report swap
else if reversing left..right sorts original: report reverse
else print no
```

### 9.5 Algorithm visualization

Section 12 traces why a candidate swap can fail before a reversal succeeds.

## 10. Optimal Java code solution

Replace the supplied `Result` class with the class below. Put its imports with the starter imports and retain the supplied driver.

```java
import java.util.*;

class Result {
    public static void almostSorted(List<Integer> arr) {
        int[] values = new int[arr.size()];
        int index = 0;
        for (int value : arr) {
            values[index++] = value;
        }
        int left = 0;
        while (left < values.length - 1 && values[left] < values[left + 1]) {
            left++;
        }
        if (left == values.length - 1) {
            System.out.println("yes");
            return;
        }
        int right = values.length - 1;
        while (values[right - 1] < values[right]) {
            right--;
        }

        swap(values, left, right);
        if (sorted(values)) {
            print("swap", left, right);
            return;
        }
        swap(values, left, right);
        for (int i = left, j = right; i < j; i++, j--) {
            swap(values, i, j);
        }
        if (sorted(values)) {
            print("reverse", left, right);
        } else {
            System.out.println("no");
        }
    }

    private static boolean sorted(int[] values) {
        for (int i = 1; i < values.length; i++) {
            if (values[i - 1] > values[i]) {
                return false;
            }
        }
        return true;
    }

    private static void swap(int[] values, int first, int second) {
        int temporary = values[first];
        values[first] = values[second];
        values[second] = temporary;
    }

    private static void print(String operation, int left, int right) {
        System.out.println("yes");
        System.out.println(operation + " " + (left + 1) + " " + (right + 1));
    }
}
```

## 11. Code walkthrough

- A forward scan locates the left endpoint and a backward scan locates the right endpoint.
- The swap is undone before the second operation so candidates are independent.
- The print helper converts the zero-based indices to one-based indices.

## 12. Detailed dry run

### Input

```text
7
1 6 5 4 3 2 7
```

### Initial state

The working copy starts as [1,6,5,4,3,2,7].

### Step-by-step execution

| Step | Current element/state | Operation | Updated state | Result |
|---:|---|---|---|---|
| 1 | First and last descents | Locate 6>5 and 3>2 | Candidate indices 1 and 5 internally | — |
| 2 | Swap endpoints | Array becomes [1,2,5,4,3,6,7] | Descents remain | Rejected |
| 3 | Restore and reverse | Flip positions 2 through 6 | [1,2,3,4,5,6,7] | Valid |

### Final output

```text
yes
reverse 2 6
```

## 13. Proof of correctness

Suppose the unsorted input came from a sorted distinct array by a swap at l<r. Before l and after r all adjacent pairs remain increasing, including pairs at the exterior boundaries of the changed segment. Inside, the larger swapped value at l is followed by a lesser value, and a larger value precedes the smaller swapped value at r. Thus the first and last descent endpoints are l and r. A reversal of a sorted segment likewise yields a descending run with the same exterior boundary behavior. Both operations are their own inverse. Therefore if a valid edit exists, it is among the two tested edits on the derived endpoints. Each candidate is verified in full, and swap is tested first.

## 14. Time and space complexity analysis

### Time complexity

The array copy, boundary scans, swaps or reversal and at most two sortedness checks cost O(n) total.

### Space complexity

The working copy uses O(n) auxiliary space. Input is preserved.

### Approach comparison

| Approach | Time | Auxiliary space | Trade-off |
|---|---|---|---|
| Baseline | O(n³) | O(n) | Exact validator for short lists |
| Sorted-copy comparison | O(n log n) | O(n) | Identifies mismatches against the target directly |
| Recommended | O(n) | O(n) | Linear endpoint discovery and validation |

## 15. Edge cases and boundary conditions

- Two inverted elements require swap, even though a length-two reversal also works.
- Already sorted input produces no second line.
- A valid segment can start at the first element or end at the last element.

## 16. Test cases and expected results

The fixtures below ran locally on all three Java runtimes. Input and output cells preserve line order.

| Test case | Input | Expected output | Purpose | Verification |
|---|---|---|---|---|
| TC01 | 2<br>4 2 | yes  <br>swap 1 2 | Official sample | TESTED |
| TC02 | 3<br>3 1 2 | no | Official sample | TESTED |
| TC03 | 6<br>1 5 4 3 2 6 | yes<br>reverse 2 5 | Official sample | TESTED |
| TC04 | 4<br>0 5 7 9 | yes | Already sorted | TESTED |
| TC05 | 5<br>1 4 3 2 5 | yes<br>swap 2 4 | Nonadjacent swap | TESTED |
| TC06 | 5<br>5 4 3 2 1 | yes<br>reverse 1 5 | Whole interval reversal | TESTED |
| TC07 | 7<br>1 6 5 4 3 2 7 | yes<br>reverse 2 6 | Detailed dry run | TESTED |
| TC08 | Maximum reversed array (generated) | yes<br>reverse 1 100000 | Maximum reversed array | TESTED |

## 17. Common mistakes and interview pitfalls

- Only checking internal order can miss a reversal that still violates an exterior boundary.
- Choosing reversal ahead of a valid swap violates the output preference.
- Testing reversal on the already-swapped state tests two operations instead of one.

## 18. Interview follow-up questions and answers

- **Can the extra copy be avoided?** An array can be read through simulated swap and reversal index mappings, or changed temporarily and restored.
- **What if duplicates were legal?** Boundary descents can hide parts of a valid reversal; endpoint logic must account for equal runs.
- **How do you find both valid operations if any?** Evaluate both candidates independently instead of returning after the swap.

## 19. Key takeaways and revision notes

Locate the only possible endpoints using descents, then verify the full result of each allowed edit.

- Time O(n).
- Auxiliary space O(n).

## 20. References and validation status

- Official specification and Java starter. [HackerRank — Almost Sorted](https://www.hackerrank.com/challenges/almost-sorted/problem)
- **VERIFIED**. The public statement and Java submission contract agree for the implemented behavior.
- **COMPILED**. JDK 17 compiled the code in Java 8 and Java 17 release modes.
- **TESTED**. 3 official sample or worked-example fixture(s), 3 additional fixture(s), the dry run and 1 stress or numeric-width fixture(s) passed on each of Java 8, 17 and 21.
- **DIFFERENTIAL_TESTED**. 100 generated comparisons passed on each JVM with seed 1729. The reference used exhaustive swap-then-reversal verification over all intervals.
- HackerRank acceptance **UNVERIFIED**. No platform submission was made.
