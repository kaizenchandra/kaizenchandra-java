# Problem 74: Maximum Xor

## 1. Problem overview

| Attribute | Details |
|---|---|
| Problem number | 74 |
| Platform | HackerRank |
| Problem title | Maximum Xor |
| Difficulty | Medium |
| Category | Tries |
| Primary pattern | Greedy bitwise maximum XOR |
| Secondary patterns | Most-significant bit priority |
| Data structures | Primitive binary trie arrays |
| Programming language | Java |
| Java compatibility | Java 17 target. Executed locally on Java 8, 17, and 21. |
| Optimal time complexity | O(B(n + m)) |
| Auxiliary space complexity | O(Bn) |
| Problem URL | [Official HackerRank challenge](https://www.hackerrank.com/challenges/maximum-xor/problem) |
| Verification status | Verified |

## 2. Problem statement

For each query integer x, find the largest value x XOR a over all input array values a. Return maxima in query order.

## 3. Constraints

- 1 ≤ n,m ≤ 100,000.
- Array and query values are in 0..10⁹.

Bits 0 through 29 suffice. A trie avoids comparing every query against every value. The XOR result fits int.

## 4. Input and output format

### Input format

Read n and a line of n values, then m and one query per line.

### Output format

Return an int array of the maximum XOR values.

### Function signature

```java
static int[] maxXor(int[] arr, int[] queries)
```

### Sample input

The first official sample is shown below.

```text
3
0 1 2
3
3
7
2
```

### Sample output

```text
3
7
3
```

### Sample explanation

For x=3 choose a=0 to obtain 3. For x=7 choose 0 to obtain 7. For x=2 choose 1 to obtain 3.

## 5. Interview explanation

I store each array value as a path from the highest relevant bit to the lowest. For the query I want an XOR result with the most significant possible one bits, since setting a higher bit outweighs any choice among lower bits. At each trie level I first try the branch opposite to the query bit. If the branch exists, there is still at least one full array value with that prefix, so the choice is safe. If it doesn’t exist, I must take the equal bit. I record which result bits become one. Construction costs thirty steps per array element and each query costs thirty more. The walk identifies a single real stored value. It never combines unrelated array elements to manufacture one favorable result.

## 6. Algorithmic intuition and pattern recognition

XOR maximization is lexicographic maximization of the result’s bit string. Prefix feasibility comes from the trie branch that still has a corresponding value.

## 7. Approach 1 — Brute-force solution

### Intuition

Evaluate every array element against each query.

### Algorithm

1. For each query, XOR it with each input value.
2. Track and return the largest XOR.

### Pseudocode

```text
for x in queries: best = max(x xor a for a in arr)
```

### Complexity

- Time O(nm).
- Auxiliary space O(1) excluding output.

### Limitations

Too many pairwise combinations at 100,000 elements and queries.

## 8. Approach 2 — Improved solution

Sorting by numeric value gives useful prefixes, so you can restrict the interval by binary-searching bit boundaries. A trie keeps branch lookup constant with a direct memory trade-off.

## 9. Approach 3 — Optimal solution

### 9.1 Core insight

An obtainable high XOR bit of one is always preferable to zero, independent of the lower choices.

### 9.2 Algorithm

1. Insert all values from bit 29 down to 0.
2. For each query walk from the root.
3. Prefer the opposite available bit, set that result bit, and otherwise follow the matching branch.

### 9.3 Data structure selection

Two int arrays represent children for bit zero and one. Index zero is the root; also use zero as the absent child marker because children receive positive IDs.

### 9.4 Pseudocode

```text
insert values into a B-bit trie
for query bit from high to low:
    take the opposite branch if present and set the XOR bit
    otherwise take the equal branch
```

### 9.5 Algorithm visualization

The problem-specific trace in section 12 shows the state transitions.

## 10. Optimal Java code solution

Paste the method and helpers into the supplied Solution class. Put imports above the class. 

```java
static int[] maxXor(int[] arr, int[] queries) {
    final int bits = 30;
    int capacity = 1 + arr.length * bits;
    int[] zero = new int[capacity];
    int[] one = new int[capacity];
    int nodes = 0;
    for (int value : arr) {
        int node = 0;
        for (int bit = bits - 1; bit >= 0; bit--) {
            int[] children = ((value >>> bit) & 1) == 0 ? zero : one;
            if (children[node] == 0) {
                children[node] = ++nodes;
            }
            node = children[node];
        }
    }

    int[] answer = new int[queries.length];
    for (int i = 0; i < queries.length; i++) {
        int value = queries[i];
        int node = 0;
        int best = 0;
        for (int bit = bits - 1; bit >= 0; bit--) {
            boolean set = ((value >>> bit) & 1) != 0;
            int opposite = (set ? zero : one)[node];
            if (opposite != 0) {
                best |= 1 << bit;
                node = opposite;
            } else {
                node = (set ? one : zero)[node];
            }
        }
        answer[i] = best;
    }
    return answer;
}
```

## 11. Code walkthrough

At most B child nodes can first appear per input, so Bn+1 slots suffice. Each chosen prefix comes from the same trie path and can reach a stored value.

## 12. Detailed dry run

### Input

```text
4
1 3 5 7
2
17
6
```

### Initial state

Three low bits dominate differences among stored values; use their padded five-bit strings for the example.

### Step-by-step execution

| Query | Relevant preferred branches | Stored witness | XOR result |
|---|---|---|---|
| 17 = 10001 | prefer zero at bit 4 then one at bits 2 and 1 | 7 = 00111 | 10110 = 22 |
| 6 = 00110 | choose zero at bits 2 and 1 then one at bit 0 | 1 = 00001 | 00111 = 7 |

### Final output

```text
22
7
```

## 13. Proof of correctness

At a trie node the remaining feasible values share the chosen prefix. If the opposite child exists, all of its values produce a one at the current XOR position, which leads to a strictly greater numeric result than any value taking the matching child. If it does not exist, all feasible values must take the equal branch. Each step keeps at least one feasible value and fixes the optimal next bit. Induction over the bits proves the final maximum.

## 14. Time and space complexity analysis

n is array length, m is query count, and B=30 is the fixed bit width.

### Time complexity

Insertion and lookup each process B bits per value.

### Space complexity

The two primitive child arrays have Bn+1 entries each. Results use O(m) additional output space.

### Approach comparison

| Approach | Time | Auxiliary space | Advantages | Limitations |
|---|---|---|---|---|
| Baseline | O(nm) | O(1) excluding output | Direct correctness reference | Too many pairwise combinations at 100,000 elements and queries. |
| Sorted prefix intervals | O(n log n + mB log n) | O(n) | Avoids a fixed-width trie | Repeated binary searches |
| Recommended | O(B(n + m)) | O(Bn) | An obtainable high XOR bit of one is always preferable to zero, independent of the lower choices. | Uses the verified input contract |

## 15. Edge cases and boundary conditions

- All zeros yield exactly the query value.
- Duplicates share paths and do not affect maxima.
- In-range XOR can exceed the input upper bound while remaining positive int.

## 16. Test cases and expected results

Slashes in test inputs and outputs separate lines. Additional expected results were independently derived and then compared through the Java driver.

| Test | Input | Expected output | Purpose | Verification |
|---|---|---|---|---|
| TC01 | `3 / 0 1 2 / 3 / 3 / 7 / 2` | `3 / 7 / 3` | Official sample 1 | TESTED |
| TC02 | `5 / 5 1 7 4 3 / 2 / 2 / 0` | `7 / 7` | Official sample 2 | TESTED |
| TC03 | `4 / 1 3 5 7 / 2 / 17 / 6` | `22 / 7` | Official sample 3 | TESTED |
| TC04 | `3 / 0 0 0 / 2 / 0 / 1000000000` | `0 / 1000000000` | All zeros | TESTED |
| TC05 | `1 / 12 / 2 / 12 / 3` | `0 / 15` | One stored value | TESTED |
| TC06 | `2 / 999999999 1000000000 / 1 / 73741823` | `1073741823` | XOR above input cap | TESTED |

## 17. Common mistakes and interview pitfalls

- Always test the most significant bit first.
- Return the XOR score rather than the matched element.
- Keep a matching branch when the preferred branch is absent.

## 18. Interview follow-up questions and answers

- Can you retrieve the chosen array value? Track the branch bits as well as the XOR bits.
- What if candidates are removed? Use branch reference counts.
- Why is a linear XOR basis different? It optimizes XOR over combinations rather than one stored element.

## 19. Key takeaways and revision notes

An opposite high bit wins whenever its prefix remains feasible. Time O(B(n + m)), extra space O(Bn).

## 20. References and validation status

- Specification **VERIFIED**. The Java 8 tab uses primitive arrays. The Java 15 tab has a list-based contract. This guide verifies the Java 8 entry point. [Official HackerRank challenge](https://www.hackerrank.com/challenges/maximum-xor/problem).
- Compilation **COMPILED**. JDK 17 compiled Java 8 and Java 17 builds, which ran locally on Java 8, 17, and 21.
- Samples and additional cases **TESTED**. 3 official sample sets, 3 additional cases, the dry run, and 1 separate stress cases passed.
- Differential testing **DIFFERENTIAL_TESTED**. 100 generated comparisons passed with seed 1729. Reference method — Compute XOR with every array value and take the maximum.
- HackerRank submission **UNVERIFIED**. No submission was made.
