# Problem 55: Arrays: Left Rotation

## 1. Problem overview

| Attribute | Details |
|---|---|
| Problem number | 55 |
| Platform | HackerRank |
| Problem title | Arrays: Left Rotation |
| Difficulty | Easy |
| Category | Arrays |
| Primary pattern | Rotation as a split |
| Secondary patterns | Modular indexing |
| Data structures | Input sublist views and result list |
| Programming language | Java |
| Java compatibility | Java 17 target. Executed locally on Java 8, 17, and 21. |
| Optimal time complexity | O(n) |
| Auxiliary space complexity | O(1) excluding output |
| Problem URL | [Official HackerRank challenge](https://www.hackerrank.com/challenges/ctci-array-left-rotation/problem) |
| Verification status | Verified |

## 2. Problem statement

Rotate an array d positions to the left, moving the removed prefix to the end in its original order. Return the resulting list.

## 3. Constraints

- 1 ≤ n ≤ 100,000.
- 1 ≤ d ≤ n.
- 1 ≤ a[i] ≤ 10⁶.

Repeated shifting can be quadratic. A single allocation for the returned list is sufficient.

## 4. Input and output format

### Input format

Read n and d, followed by a line of n values.

### Output format

Return the rotated integer list. The driver prints a space-separated row.

### Function signature

```java
public static List<Integer> rotLeft(List<Integer> a, int d)
```

### Sample input

The first official sample is shown below.

```text
5 4
1 2 3 4 5
```

### Sample output

```text
5 1 2 3 4
```

### Sample explanation

Four left moves put the final value 5 first, followed by the original prefix 1,2,3,4.

## 5. Interview explanation

I interpret a left rotation as cutting the input before index d and exchanging the two pieces without reversing either one. Doing that as d single shifts repeatedly touches the same elements, so I find the effective shift with a modulus first. I append the suffix starting at that index, followed by the prefix before it. The result is a new list and the input remains intact. Every input occurrence is copied exactly once, so the method is linear in the array length. If d equals the length, the effective shift is zero and the result is a copy in the original order. This separation also handles repeated values without tracking identities. For example, rotating [7,7,3,9,4] by two keeps [3,9,4] in that order and moves [7,7] after it.

## 6. Algorithmic intuition and pattern recognition

Rotation changes the boundary between prefix and suffix. The ordering inside each segment is preserved.

## 7. Approach 1 — Brute-force solution

### Intuition

Perform d individual left shifts.

### Algorithm

1. Save the first element.
2. Shift the rest of the array one step left.
3. Put the saved element last and repeat.

### Pseudocode

```text
repeat d times: rotate left by one
```

### Complexity

- Time O(nd).
- Auxiliary space O(1) with mutable array.

### Limitations

Most entries move many times.

## 8. Approach 2 — Improved solution

Three reversals rotate a mutable random-access array in O(n) time and O(1) auxiliary space. The direct split is more natural when returning a fresh result.

## 9. Approach 3 — Optimal solution

### 9.1 Core insight

The post-rotation order is suffix followed by prefix.

### 9.2 Algorithm

1. Calculate d modulo n.
2. Copy elements at and after the cut.
3. Append elements before the cut.

### 9.3 Data structure selection

The returned ArrayList is pre-sized. Linked or random-access lists can both be traversed through iterators.

### 9.4 Pseudocode

```text
cut = d mod n
append a[cut:n] to result
append a[0:cut] to result
```

### 9.5 Algorithm visualization

The problem-specific trace in section 12 shows the state transitions.

## 10. Optimal Java code solution

Replace the supplied Result class and keep the driver. Put any imports above the class. 

```java
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.ListIterator;

class Result {
    public static List<Integer> rotLeft(List<Integer> a, int d) {
        int size = a.size();
        int cut = d % size;
        List<Integer> result = new ArrayList<>(size);
        ListIterator<Integer> suffix = a.listIterator(cut);
        while (suffix.hasNext()) {
            result.add(suffix.next());
        }
        Iterator<Integer> prefix = a.iterator();
        for (int i = 0; i < cut; i++) {
            result.add(prefix.next());
        }
        return result;
    }
}
```

## 11. Code walkthrough

The first iterator starts at the cut and advances to the end. The second iterator handles exactly the first cut positions.

## 12. Detailed dry run

### Input

```text
5 2
7 7 3 9 4
```

### Initial state

The cut is d % n = 2. The result is empty.

### Step-by-step execution

| Phase | Values appended | Result |
|---|---|---|
| Suffix | 3,9,4 | [3,9,4] |
| Prefix | 7,7 | [3,9,4,7,7] |

### Final output

```text
3 9 4 7 7
```

## 13. Proof of correctness

After one left rotation the value at output index i comes from (i+1) mod n. Repeating d times gives (i+d) mod n. Iterating from cut to n−1 and then from zero to cut−1 visits exactly that cyclic index sequence. Each index occurs once, so the result has the right order and length.

## 14. Time and space complexity analysis

n is the list length and d is the requested rotation.

### Time complexity

Every element is copied once. Reaching the cut can cost O(n) for a sequential list, preserving the total O(n) bound.

### Space complexity

The n-element answer is output storage. The iterators and loop indices add constant auxiliary state.

### Approach comparison

| Approach | Time | Auxiliary space | Advantages | Limitations |
|---|---|---|---|---|
| Baseline | O(nd) | O(1) with mutable array | Direct correctness reference | Most entries move many times. |
| Three reversals | O(n) | O(1) | In-place rotation | Requires mutable random access |
| Recommended | O(n) | O(1) excluding output | The post-rotation order is suffix followed by prefix. | Uses the verified input contract |

## 15. Edge cases and boundary conditions

- d=n returns the original order.
- A singleton remains unchanged.
- Duplicates are copied separately.

## 16. Test cases and expected results

Slashes in test inputs and outputs separate lines. Additional expected results were independently derived and then compared through the Java driver.

| Test | Input | Expected output | Purpose | Verification |
|---|---|---|---|---|
| TC01 | `5 4 / 1 2 3 4 5` | `5 1 2 3 4` | Official sample 1 | TESTED |
| TC02 | `1 1 / 8` | `8` | Singleton | TESTED |
| TC03 | `3 3 / 1 2 3` | `1 2 3` | Full rotation | TESTED |
| TC04 | `3 1 / 4 8 3` | `8 3 4` | Single left rotation | TESTED |
| TC05 | `5 2 / 7 7 3 9 4` | `3 9 4 7 7` | Duplicate values | TESTED |

## 17. Common mistakes and interview pitfalls

- Rotate in the correct direction.
- Keep the order within both segments.
- Use a modulus before indexing.

## 18. Interview follow-up questions and answers

- How would you rotate right? Cut at (n−d mod n) mod n.
- Can input mutation remove output allocation? Yes, for an array use three reversals or permutation cycles.
- What if queries only request an element? Use the corresponding modular index without building the whole rotation.

## 19. Key takeaways and revision notes

Cut once and concatenate suffix before prefix. Time O(n), extra space O(1) excluding output.

## 20. References and validation status

- Specification **VERIFIED**. The canonical challenge page supplies the problem statement, difficulty, constraints, examples, and Java starter. [Official HackerRank challenge](https://www.hackerrank.com/challenges/ctci-array-left-rotation/problem).
- Compilation **COMPILED**. JDK 17 compiled Java 8 and Java 17 builds, which ran locally on Java 8, 17, and 21.
- Samples and additional cases **TESTED**. 1 official sample sets, 4 additional cases, the dry run, and 0 separate stress cases passed.
- Differential testing **DIFFERENTIAL_TESTED**. 100 generated comparisons passed with seed 1729. Reference method — Perform d literal single-position rotations.
- HackerRank submission **UNVERIFIED**. No submission was made.
