# Problem 136: Bigger is Greater

## 1. Problem overview

| Attribute | Details |
|---|---|
| Problem number | 136 |
| Platform | HackerRank |
| Problem title | Bigger is Greater |
| Difficulty | Medium |
| Category | Strings |
| Primary pattern | Next lexicographic permutation |
| Secondary patterns | Pivot scan, successor choice, suffix reversal |
| Data structures | Mutable character array |
| Programming language | Java |
| Java compatibility | Java 17 target, tested on Java 8, 17 and 21 |
| Optimal time complexity | O(n) |
| Auxiliary space complexity | O(n) |
| Problem URL | [Official challenge](https://www.hackerrank.com/challenges/bigger-is-greater/problem) |
| Verification status | Verified |

## 2. Problem statement

Rearrange the letters of w to get the smallest lexicographic string strictly greater than w. Return no answer when w is already the greatest arrangement.

## 3. Constraints

There are 1–100,000 cases, each with 1–100 lowercase English letters. Duplicate letters are permitted. The work per case must avoid generating permutations.

## 4. Input and output format

### Input format

Read T and then one word per line.

### Output format

Return the next greater arrangement or exactly no answer.

### Function signature

```java
public static String biggerIsGreater(String w)
```

### Sample input

Official sample.

```text
5
ab
bb
hefg
dhck
dkhc
```

### Sample output

```text
ba
no answer
hegf
dhkc
hcdk
```

### Sample explanation

ab advances to ba. bb has no greater permutation. The remaining three inputs advance from hefg to hegf, dhck to dhkc and dkhc to hcdk.

## 5. Interview explanation

To get the smallest bigger permutation, I want to keep as much of the prefix as possible. I scan backward over the nonincreasing suffix, because those characters are already arranged in their greatest possible order. The position just before that suffix is the rightmost character I can increase. I replace it with the smallest suffix value strictly greater than it; in the descending suffix, that is the rightmost qualifying character. The remaining suffix must then become as small as possible. It is still nonincreasing after the swap, so I reverse it instead of sorting. If I cannot find a pivot, the whole word is already maximal. The three scans take linear time and handle duplicates through strict comparisons at the right places.

## 6. Algorithmic intuition and pattern recognition

Lexicographic order depends on the first difference. Minimize its effect by changing the latest feasible position and then minimizing everything that follows.

## 7. Approach 1 — Brute-force solution

### Intuition

Enumerate permutations of the letters and select the least greater one.

### Algorithm

1. Generate every letter arrangement.
2. Compare each to the input word.
3. Keep the minimum strictly greater arrangement.

### Pseudocode

```text
for candidate in permutations(w):
    if candidate > w: minimize candidate
```

### Complexity

Time O(n·n!). Auxiliary space O(n).

### Limitations

Factorial enumeration cannot handle words of length 100.

## 8. Approach 2 — Improved solution

Find and swap the pivot and successor, then sort the suffix in increasing order.

Time O(n log(n+1)). Auxiliary space O(n). Sorting is correct but misses the order already guaranteed by the pivot and successor choice.

## 9. Approach 3 — Optimal solution

### 9.1 Core insight

The rightmost increase identifies the pivot, and swapping with the rightmost greater character preserves a nonincreasing suffix ready to reverse.

### 9.2 Algorithm

1. Find the rightmost pivot with its next character larger.
2. If no pivot exists, return no answer.
3. Swap the pivot with the rightmost strictly greater suffix character.
4. Reverse the suffix and return the resulting word.

### 9.3 Data structure selection

A char array supports in-place swaps and reversal without altering the immutable input string.

### 9.4 Pseudocode

```text
p = rightmost i with w[i] < w[i+1]
if absent: return "no answer"
q = rightmost j > p with w[j] > w[p]
swap(p,q)
reverse suffix after p
```

### 9.5 Algorithm visualization

Section 12 traces how the pivot and successor determine the final suffix ordering.

## 10. Optimal Java code solution

Replace the supplied `Result` class with the class below. Put its imports with the starter imports and retain the supplied driver.

```java
class Result {
    public static String biggerIsGreater(String w) {
        char[] letters = w.toCharArray();
        int pivot = letters.length - 2;
        while (pivot >= 0 && letters[pivot] >= letters[pivot + 1]) {
            pivot--;
        }
        if (pivot < 0) {
            return "no answer";
        }
        int successor = letters.length - 1;
        while (letters[successor] <= letters[pivot]) {
            successor--;
        }
        swap(letters, pivot, successor);
        for (int left = pivot + 1, right = letters.length - 1; left < right; left++, right--) {
            swap(letters, left, right);
        }
        return new String(letters);
    }

    private static void swap(char[] letters, int first, int second) {
        char temporary = letters[first];
        letters[first] = letters[second];
        letters[second] = temporary;
    }
}
```

## 11. Code walkthrough

- The pivot scan skips equality so a string of identical letters has no pivot.
- The backward successor scan skips letters less than or equal to the pivot.
- The final reversal excludes the pivot itself.

## 12. Detailed dry run

### Input

```text
1
abccba
```

### Initial state

The suffix after the second character is ccba, in nonincreasing order.

### Step-by-step execution

| Step | Current element/state | Operation | Updated state | Result |
|---:|---|---|---|---|
| 1 | Scan from the right | Skip a, b, and equal c values | Pivot b at index 1 | Prefix a retained |
| 2 | Find successor | Skip a and b in the suffix | Rightmost c at index 3 | Successor c |
| 3 | Swap | Exchange pivot b and successor c | accbba | Suffix cbba |
| 4 | Reverse suffix | Write suffix abbc | acabbc | Final |

### Final output

```text
acabbc
```

## 13. Proof of correctness

The maximal nonincreasing suffix cannot increase while its earlier prefix is fixed. The pivot immediately before it can increase, so any better permutation that changes an earlier index is larger than one preserving that prefix. The rightmost strictly greater suffix value is the smallest legal increase. Replacing it with the old pivot preserves descending order because entries right of it are at most the old pivot and entries left of it are at least the selected value. Reversing produces the smallest remaining suffix. This yields the immediate lexicographic successor.

## 14. Time and space complexity analysis

### Time complexity

For word length n, finding the pivot, searching the successor and reversing visit O(n) positions altogether.

### Space complexity

The char array is O(n) auxiliary storage and the new string is O(n) output. Working swaps use constant additional space.

### Approach comparison

| Approach | Time | Auxiliary space | Trade-off |
|---|---|---|---|
| Baseline | O(n·n!) | O(n) | Independent exact test oracle |
| Pivot and suffix sort | O(n log(n+1)) | O(n) | Straightforward but adds a sort |
| Recommended | O(n) | O(n) | Linear next-permutation construction |

## 15. Edge cases and boundary conditions

- A single character has no next arrangement.
- An all-equal or descending word is already largest.
- Strict successor comparisons preserve correctness with duplicates.

## 16. Test cases and expected results

The fixtures below ran locally on all three Java runtimes. Input and output cells preserve line order.

| Test case | Input | Expected output | Purpose | Verification |
|---|---|---|---|---|
| TC01 | 5<br>ab<br>bb<br>hefg<br>dhck<br>dkhc | ba<br>no answer<br>hegf<br>dhkc<br>hcdk | Official sample | TESTED |
| TC02 | 6<br>lmno<br>dcba<br>dcbb<br>abdc<br>abcd<br>fedcbabcd | lmon<br>no answer<br>no answer<br>acbd<br>abdc<br>fedcbabdc | Official sample | TESTED |
| TC03 | 1<br>k | no answer | One letter | TESTED |
| TC04 | 1<br>aab | aba | Repeated letters, last position can change | TESTED |
| TC05 | 1<br>aaaa | no answer | All letters equal | TESTED |
| TC06 | 1<br>abccba | acabbc | Detailed dry run | TESTED |
| TC07 | Maximum-length descending suffix (generated) | no answer | Maximum-length descending suffix | TESTED |

## 17. Common mistakes and interview pitfalls

- Choosing the leftmost suffix character larger than the pivot may over-increase it.
- Reversing the whole string destroys the preserved prefix.
- Using a non-strict pivot comparison can misclassify equal neighbors.

## 18. Interview follow-up questions and answers

- **How do you compute the previous permutation?** Reverse the comparison directions and reverse the resulting suffix.
- **Could you do it in place?** Yes if the caller supplies a mutable character array.
- **What if output order were based on another alphabet?** Use that ordering consistently in both scans.

## 19. Key takeaways and revision notes

Keep the longest feasible prefix, minimally increase its next character and minimize the remaining suffix.

- Time O(n).
- Auxiliary space O(n).

## 20. References and validation status

- Official specification and Java starter. [HackerRank — Bigger is Greater](https://www.hackerrank.com/challenges/bigger-is-greater/problem)
- **VERIFIED**. The public statement and Java submission contract agree for the implemented behavior.
- **COMPILED**. JDK 17 compiled the code in Java 8 and Java 17 release modes.
- **TESTED**. 2 official sample or worked-example fixture(s), 3 additional fixture(s), the dry run and 1 stress or numeric-width fixture(s) passed on each of Java 8, 17 and 21.
- **DIFFERENTIAL_TESTED**. 100 generated comparisons passed on each JVM with seed 1729. The reference used permutation enumeration and lexicographic minimum selection.
- HackerRank acceptance **UNVERIFIED**. No platform submission was made.
