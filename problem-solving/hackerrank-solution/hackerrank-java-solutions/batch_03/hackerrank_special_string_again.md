# Problem 63: Special String Again

## 1. Problem overview

| Attribute | Details |
|---|---|
| Problem number | 63 |
| Platform | HackerRank |
| Problem title | Special String Again |
| Difficulty | Medium |
| Category | Strings |
| Primary pattern | Run-length counting |
| Secondary patterns | Symmetric center expansion |
| Data structures | Two previous run summaries |
| Programming language | Java |
| Java compatibility | Java 17 target. Executed locally on Java 8, 17, and 21. |
| Optimal time complexity | O(n) |
| Auxiliary space complexity | O(1) |
| Problem URL | [Official HackerRank challenge](https://www.hackerrank.com/challenges/special-palindrome-again/problem) |
| Verification status | Verified |

## 2. Problem statement

Count substring occurrences that are either uniform or have every character equal except a distinct middle character. Different index intervals count separately.

## 3. Constraints

- 1 ≤ n ≤ 1,000,000.
- s contains lowercase English letters.
- The verified Java signature receives both n and s.

The all-equal case has n(n+1)/2 substrings, so use long before multiplying. Tracking only three neighboring runs is enough.

## 4. Input and output format

### Input format

Read n and a line containing s.

### Output format

Return the total as long.

### Function signature

```java
static long substrCount(int n, String s)
```

### Sample input

The first official sample is shown below.

```text
5
asasd
```

### Sample output

```text
7
```

### Sample explanation

asasd contributes its five single characters plus asa and sas.

## 5. Interview explanation

I separate special substrings into uniform runs and those with one exceptional middle character. In a run of length r, there are r times r plus one over two uniform substrings. For the second category, the middle must be an entire run of length one. Its neighboring runs must hold the same character. Each radius up to the smaller neighboring length gives one valid substring centered there. I scan maximal runs in order and only keep the last two summaries. When I finish the current run I can count it and check whether it completes a three-run center pattern. Each character is visited once, so the implementation takes linear time with constant auxiliary space. The two classes do not overlap because a singleton center only contributes when its neighbors hold a genuinely different letter.

## 6. Algorithmic intuition and pattern recognition

The exceptional-center pattern is really three adjacent runs. The shorter side bounds the number of symmetric radii, without checking the same characters repeatedly.

## 7. Approach 1 — Brute-force solution

### Intuition

Enumerate every contiguous interval and test the definition.

### Algorithm

1. Choose its left and right endpoints.
2. Test uniformity or equality except at the center.
3. Count the valid intervals.

### Pseudocode

```text
for each interval: inspect characters and count if special
```

### Complexity

- Time O(n³).
- Auxiliary space O(1).

### Limitations

Repeated interval checks are too costly at n=10⁶.

## 8. Approach 2 — Improved solution

Compress the string into a run list, then scan uniform and centered contributions. It takes O(n) time and O(n) worst-case storage. Retaining only neighboring summaries removes the list.

## 9. Approach 3 — Optimal solution

### 9.1 Core insight

Uniform runs contribute triangular counts and a lone matching middle contributes one per radius.

### 9.2 Algorithm

1. Discover each maximal run.
2. Add its triangular count in long.
3. If the previous run has length one and the left and current run letters match, add the shorter length.
4. Shift the two summaries and continue.

### 9.3 Data structure selection

Two previous letter/length pairs and the current run are enough.

### 9.4 Pseudocode

```text
for each maximal run (ch,len):
    total += len*(len+1)/2
    if middle.len == 1 and older.ch == ch:
        total += min(older.len,len)
    shift older and middle summaries
```

### 9.5 Algorithm visualization

The problem-specific trace in section 12 shows the state transitions.

## 10. Optimal Java code solution

Paste the method and helpers into the supplied Solution class. Put imports above the class. 

```java
static long substrCount(int n, String s) {
    char olderChar = 0;
    char previousChar = 0;
    int olderLength = 0;
    int previousLength = 0;
    long count = 0;
    for (int start = 0; start < n; ) {
        char letter = s.charAt(start);
        int end = start + 1;
        while (end < n && s.charAt(end) == letter) {
            end++;
        }
        int length = end - start;
        count += (long) length * (length + 1) / 2;
        if (previousLength == 1 && olderChar == letter) {
            count += Math.min(olderLength, length);
        }
        olderChar = previousChar;
        olderLength = previousLength;
        previousChar = letter;
        previousLength = length;
        start = end;
    }
    return count;
}
```

## 11. Code walkthrough

The previous-length fields start at zero, so early run combinations cannot add an invalid center. Casting run length before multiplication avoids overflow.

## 12. Detailed dry run

### Input

```text
8
aaabaaac
```

### Initial state

Runs are a³, b¹, a³, c¹.

### Step-by-step execution

| Run | Uniform contribution | Center contribution | Total |
|---|---|---|---|
| a³ | 6 | 0 | 6 |
| b¹ | 1 | 0 | 7 |
| a³ | 6 | 3 (aba, aabaa, aaabaaa) | 16 |
| c¹ | 1 | 0 | 17 |

### Final output

```text
17
```

## 13. Proof of correctness

A uniform substring lies in exactly one maximal run. That run contributes one substring for each pair of start and end within its length, giving r(r+1)/2. A nonuniform special substring has a unique exceptional middle and equal-radius wings of one character. That middle belongs to a singleton run, while the neighboring runs share the wing character. Each positive radius at most their smaller length gives one valid occurrence. These two disjoint classes are exhaustive and the scan counts each center when its right run arrives.

## 14. Time and space complexity analysis

n is the input length.

### Time complexity

Each character is read during a left-to-right run scan with bounded revisits at boundaries, for Θ(n) work.

### Space complexity

Only two run summaries and a few scalars are retained.

### Approach comparison

| Approach | Time | Auxiliary space | Advantages | Limitations |
|---|---|---|---|---|
| Baseline | O(n³) | O(1) | Direct correctness reference | Repeated interval checks are too costly at n=10⁶. |
| Run array | O(n) | O(n) | Explicit run summaries | Stores all runs |
| Recommended | O(n) | O(1) | Uniform runs contribute triangular counts and a lone matching middle contributes one per radius. | Uses the verified input contract |

## 15. Edge cases and boundary conditions

- A singleton has one special substring.
- A center run of length two cannot contribute an exceptional-middle case.
- The maximum count requires long.

## 16. Test cases and expected results

Slashes in test inputs and outputs separate lines. Additional expected results were independently derived and then compared through the Java driver.

| Test | Input | Expected output | Purpose | Verification |
|---|---|---|---|---|
| TC01 | `5 / asasd` | `7` | Official sample 1 | TESTED |
| TC02 | `7 / abcbaba` | `10` | Official sample 2 | TESTED |
| TC03 | `4 / aaaa` | `10` | Official sample 3 | TESTED |
| TC04 | `1 / z` | `1` | Singleton | TESTED |
| TC05 | `5 / aabaa` | `9` | Two equal-wing radii | TESTED |
| TC06 | `6 / aabbaa` | `9` | Center run too long | TESTED |
| TC07 | `5 / aaaaa` | `15` | Uniform stress preview | TESTED |

## 17. Common mistakes and interview pitfalls

- Do not count mismatching wing characters.
- Use the shorter side for center expansion.
- Multiply in long before dividing.

## 18. Interview follow-up questions and answers

- How would you list the substrings? Emit each interval from each run or center, paying the output size.
- Can the string stream? Yes, flush a run on a letter change or end-of-stream.
- What about an even-length exceptional center? The official definition requires a single middle position, hence odd length for that class.

## 19. Key takeaways and revision notes

Count uniform runs plus singleton centers between equal-character wings. Time O(n), extra space O(1).

## 20. References and validation status

- Specification **VERIFIED**. The canonical challenge page supplies the problem statement, difficulty, constraints, examples, and Java starter. [Official HackerRank challenge](https://www.hackerrank.com/challenges/special-palindrome-again/problem).
- Compilation **COMPILED**. JDK 17 compiled Java 8 and Java 17 builds, which ran locally on Java 8, 17, and 21.
- Samples and additional cases **TESTED**. 3 official sample sets, 4 additional cases, the dry run, and 1 separate stress cases passed.
- Differential testing **DIFFERENTIAL_TESTED**. 100 generated comparisons passed with seed 1729. Reference method — Examine every interval and test its characters.
- HackerRank submission **UNVERIFIED**. No submission was made.
