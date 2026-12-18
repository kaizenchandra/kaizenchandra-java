# Problem 121: Merging Communities

## 1. Problem overview

| Attribute | Details |
|---|---|
| Problem number | 121 |
| Platform | HackerRank |
| Problem title | Merging Communities |
| Difficulty | Hard |
| Category | Graphs |
| Primary pattern | Disjoint set union with component sizes |
| Secondary patterns | Path halving, union by size |
| Data structures | Parent and size arrays |
| Programming language | Java |
| Java compatibility | Java 17 target, tested on Java 8, 17 and 21 |
| Optimal time complexity | O(n + q·α(n)) |
| Auxiliary space complexity | O(n) |
| Problem URL | [Official challenge](https://www.hackerrank.com/challenges/merging-communities/problem) |
| Verification status | Verified |

## 2. Problem statement

Each person initially belongs to a singleton community. A merge joins both people’s entire communities if they differ. A query asks how many people belong to the community containing one person.

## 3. Constraints

There are 1–100,000 people and 1–200,000 operations. Labels are 1 through n. Community sizes never exceed n. Merge and size operations must be supported online.

## 4. Input and output format

### Input format

Read n and q, then q lines of M i j or Q i.

### Output format

Print the size of the relevant community for each Q operation on its own line.

### Function signature

```java
public static void main(String[] args) throws IOException
```

### Sample input

Official sample.

```text
3 6
Q 1
M 1 2
Q 2
M 2 3
Q 3
Q 2
```

### Sample output

```text
1
2
3
3
```

### Sample explanation

The first query returns 1. Merging 1 and 2 gives size 2. Merging that community with person 3 makes both remaining queries return 3.

## 5. Interview explanation

Community membership is connectivity that only grows. I use disjoint set union so I don’t have to relabel people every time two communities merge. Each root stores the size of its component. For a merge I find both roots, skip the operation if they are equal, and attach the smaller component’s root to the larger one. That keeps the tree shallow. While finding a root I also shorten paths by pointing each visited node at its grandparent. A size query finds the representative and reads its size. The structure starts with one component per person and handles commands as they arrive, with almost constant amortized time per command. The arrays take linear space. Redundant merges need a separate equality check because adding a community size to itself would corrupt all later queries.

## 6. Algorithmic intuition and pattern recognition

Only a merge changes connectivity, and it changes a whole component at a time. A representative is enough to reroute the component without visiting all its members.

## 7. Approach 1 — Brute-force solution

### Intuition

Keep a community label on every person and relabel an entire community on merge.

### Algorithm

1. Initialize distinct labels.
2. On merge scan people and change the second label to the first.
3. Count the queried label to answer each size request.

### Pseudocode

```text
M i j: replace all labels equal to label[j] with label[i]
Q i: count all entries equal to label[i]
```

### Complexity

Time O(nq). Auxiliary space O(n).

### Limitations

Both commands can trigger full scans. The largest n and q make this impractical.

## 8. Approach 2 — Improved solution

Maintain member lists and move the smaller list into the larger on a successful merge.

Time O(n log(n+1) + q). Auxiliary space O(n). A person moves at most logarithmically often because its new list at least doubles. DSU gives a root lookup without copying members.

## 9. Approach 3 — Optimal solution

### 9.1 Core insight

Store component sizes at current roots, and change only a single representative pointer when components join.

### 9.2 Algorithm

1. Initialize each person as its own root and size one.
2. For a command find the root of the first person using path halving.
3. For a merge find the second root and join distinct roots by size.
4. For a size query print the root's size.

### 9.3 Data structure selection

parent identifies the representative forest and size tracks authoritative cardinalities at roots. Both arrays are indexed by the problem's one-based labels.

### 9.4 Pseudocode

```text
find(i): follow parent links, halving the path
merge(i,j):
    a,b = find(i),find(j)
    if a != b:
        attach smaller root to larger
        add smaller size into larger
size(i): return size[find(i)]
```

### 9.5 Algorithm visualization

Section 12 traces root sizes through both successful and redundant merges.

## 10. Optimal Java code solution

Use the complete program as `Solution.java`. Read from standard input and write to standard output.

```java
import java.io.*;
import java.util.*;

public class Solution {
    public static void main(String[] args) throws IOException {
        BufferedReader input = new BufferedReader(new InputStreamReader(System.in));
        BufferedWriter output = new BufferedWriter(new OutputStreamWriter(System.out));
        StringTokenizer header = new StringTokenizer(input.readLine());
        int people = Integer.parseInt(header.nextToken());
        int queries = Integer.parseInt(header.nextToken());
        int[] parent = new int[people + 1];
        int[] size = new int[people + 1];
        for (int person = 1; person <= people; person++) {
            parent[person] = person;
            size[person] = 1;
        }

        for (int i = 0; i < queries; i++) {
            StringTokenizer query = new StringTokenizer(input.readLine());
            String type = query.nextToken();
            int first = find(parent, Integer.parseInt(query.nextToken()));
            if (type.equals("Q")) {
                output.write(Integer.toString(size[first]));
                output.newLine();
            } else {
                int second = find(parent, Integer.parseInt(query.nextToken()));
                if (first != second) {
                    if (size[first] < size[second]) {
                        int temporary = first;
                        first = second;
                        second = temporary;
                    }
                    parent[second] = first;
                    size[first] += size[second];
                }
            }
        }
        output.flush();
    }

    private static int find(int[] parent, int person) {
        while (person != parent[person]) {
            parent[person] = parent[parent[person]];
            person = parent[person];
        }
        return person;
    }
}
```

## 11. Code walkthrough

- find shortens the path but preserves the representative.
- The merge swaps root variables when necessary so first remains the larger component.
- Only Q writes output. Redundant merges leave sizes alone.

## 12. Detailed dry run

### Input

```text
5 7
Q 4
M 1 2
M 3 4
M 2 4
Q 3
M 1 3
Q 1
```

### Initial state

Representatives are 1, 2, 3, 4 and 5, each of size one.

### Step-by-step execution

| Step | Current element/state | Operation | Updated state | Result |
|---:|---|---|---|---|
| 1 | Q 4 | Find root 4 | Size 1 | 1 |
| 2 | M 1 2 | Attach 2 to 1 | Root 1 has size 2 | — |
| 3 | M 3 4 | Attach 4 to 3 | Root 3 has size 2 | — |
| 4 | M 2 4 | Find roots 1 and 3, attach 3 to 1 | Root 1 has size 4 | — |
| 5 | Q 3 | Read root 1 size | Size 4 | 4 |
| 6 | M 1 3 | Both find root 1 | No update | — |
| 7 | Q 1 | Read root 1 size | Size 4 | 4 |

### Final output

```text
1
4
4
```

## 13. Proof of correctness

Initially the representative forest describes exactly the singleton communities and root sizes are one. find follows links within the same component and path halving only changes an ancestor link within that component. If two roots differ, joining them unites exactly their disjoint sets and adds their sizes at the surviving root. Equal-root merges must do nothing. Induction over the commands proves that each queried root size equals the current community size.

## 14. Time and space complexity analysis

### Time complexity

Initialize n people in O(n). With union by size and path halving, q commands require O(q·α(n)) amortized work, where α is inverse Ackermann. Each command performs at most two finds.

### Space complexity

The parent and size arrays use O(n). Input and output are streamed with bounded buffering.

### Approach comparison

| Approach | Time | Auxiliary space | Trade-off |
|---|---|---|---|
| Baseline | O(nq) | O(n) | Explicit component membership |
| Small-to-large member lists | O(n log(n+1) + q) | O(n) | Preserves explicit member enumeration |
| Recommended | O(n + q·α(n)) | O(n) | Tracks connectivity without moving all members |

## 15. Edge cases and boundary conditions

- A query before any merge returns one.
- A self merge and an indirect repeated merge preserve size.
- Merging two equal-sized roots may choose either representative without changing answers.

## 16. Test cases and expected results

The fixtures below ran locally on all three Java runtimes. Input and output cells preserve line order.

| Test case | Input | Expected output | Purpose | Verification |
|---|---|---|---|---|
| TC01 | 3 6<br>Q 1<br>M 1 2<br>Q 2<br>M 2 3<br>Q 3<br>Q 2 | 1<br>2<br>3<br>3 | Official sample | TESTED |
| TC02 | 1 1<br>Q 1 | 1 | Smallest population | TESTED |
| TC03 | 2 3<br>M 1 1<br>Q 1<br>Q 2 | 1<br>1 | Self merge | TESTED |
| TC04 | 4 4<br>M 1 2<br>M 3 2<br>M 4 3<br>Q 4 | 4 | Transitive merges | TESTED |
| TC05 | 5 7<br>Q 4<br>M 1 2<br>M 3 4<br>M 2 4<br>Q 3<br>M 1 3<br>Q 1 | 1<br>4<br>4 | Detailed dry run | TESTED |
| TC06 | Maximum people and operations (generated) | 100000… (100001 lines) | Maximum people and operations | TESTED |

## 17. Common mistakes and interview pitfalls

- Adding sizes when the roots match doubles a component incorrectly.
- Reading size[person] instead of size[find(person)] can use stale nonroot data.
- Indexing arrays to n−1 fails for the valid person labeled n.

## 18. Interview follow-up questions and answers

- **Can DSU remove a connection online?** Ordinary DSU cannot split a component. Offline rollback or dynamic connectivity structures are alternatives.
- **Can you enumerate every current member?** Find the root of every person, or maintain explicit lists alongside the DSU.
- **Can you count components?** Keep a count initialized to n and decrement on successful unions only.

## 19. Key takeaways and revision notes

For online merge and size queries, maintain sizes only at roots and update them only on successful unions.

- Time O(n + q·α(n)).
- Auxiliary space O(n).

## 20. References and validation status

- Official specification and Java starter. [HackerRank — Merging Communities](https://www.hackerrank.com/challenges/merging-communities/problem)
- **VERIFIED**. The public statement and Java submission contract agree for the implemented behavior.
- **COMPILED**. JDK 17 compiled the code in Java 8 and Java 17 release modes.
- **TESTED**. 1 official sample fixture(s), 3 additional fixture(s), the dry run and 1 stress or numeric-width fixture(s) passed on each of Java 8, 17 and 21.
- **DIFFERENTIAL_TESTED**. 100 generated comparisons passed on each JVM with seed 1729. The reference used full relabeling of communities and counting members by label.
- HackerRank acceptance **UNVERIFIED**. No platform submission was made.
