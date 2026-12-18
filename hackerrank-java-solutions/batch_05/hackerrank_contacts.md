# Problem 122: Contacts

## 1. Problem overview

| Attribute | Details |
|---|---|
| Problem number | 122 |
| Platform | HackerRank |
| Problem title | Contacts |
| Difficulty | Medium |
| Category | Tries |
| Primary pattern | Prefix counts on trie nodes |
| Secondary patterns | Online insert and exact prefix walking |
| Data structures | Array-backed trie with sibling chains |
| Programming language | Java |
| Java compatibility | Java 17 target, tested on Java 8, 17 and 21 |
| Optimal time complexity | O(L) |
| Auxiliary space complexity | O(A) |
| Problem URL | [Official challenge](https://www.hackerrank.com/challenges/contacts/problem) |
| Verification status | Verified |

## 2. Problem statement

Handle a stream of add name and find partial operations. Each find returns how many previously added names start with the given prefix. A name equal to the prefix counts.

## 3. Constraints

There are 1–100,000 operations. Names and prefixes contain 1–21 lowercase English characters. Add operations do not repeat a name. Counts fit int.

## 4. Input and output format

### Input format

Read n, then n lines containing add name or find partial.

### Output format

Return the find results in order as a list of integers. The driver writes one count per line.

### Function signature

```java
public static List<Integer> contacts(List<List<String>> queries)
```

### Sample input

Official sample.

```text
4
add hack
add hackerrank
find hac
find hak
```

### Sample output

```text
2
0
```

### Sample explanation

Both hack and hackerrank start with hac. Neither starts with hak, so the answers are 2 and 0.

## 5. Interview explanation

A find query is asking about every name under the node for a prefix. I can count that subtree once incrementally while adding each name. For every letter I follow or create its edge and increment the destination node's count. Then a find can walk the same path and simply read the final count. If a required edge is missing, no inserted name has that prefix and the answer is zero. I use primitive arrays with sibling lists to store only the edges that exist. Looking for one letter may scan up to 26 siblings, a fixed bound here. Time is linear in the input characters and query results arrive in the original order. A name that exactly equals the prefix is included automatically because its insertion passed through that endpoint as well.

## 6. Algorithmic intuition and pattern recognition

Shared prefixes create shared paths. A count on each path node summarizes all complete names descending through it, including a name that ends at the node.

## 7. Approach 1 — Brute-force solution

### Intuition

Store added names in a list and scan them for every find.

### Algorithm

1. Append new names to the list.
2. For find, compare the prefix against each existing name.
3. Return the number of matches.

### Pseudocode

```text
for op:
    if add: append name
    if find: count names for which startsWith(prefix) is true
```

### Complexity

Time O(q²W). Auxiliary space O(q).

### Limitations

Many finds after many inserts repeat the same comparisons.

## 8. Approach 2 — Improved solution

Maintain a map of materialized prefixes and their frequencies.

Time O(qW²) expected. Auxiliary space O(AW) characters. A lookup is fast, but creating all prefixes of each name copies a quadratic number of characters on modern Java. The trie shares those character paths.

## 9. Approach 3 — Optimal solution

### 9.1 Core insight

Each inserted name contributes exactly one to every prefix it traverses, so a terminal node count answers a prefix query without exploring descendants.

### 9.2 Algorithm

1. Create an empty trie.
2. For add, follow or create each edge and increment its child count.
3. For find, follow the existing path without mutation and return zero on a missing edge.
4. Otherwise emit the final node's count.

### 9.3 Data structure selection

Each trie node stores its count, incoming letter, next sibling and first-child index in parallel arrays. The answer list holds only actual find results.

### 9.4 Pseudocode

```text
for command and text:
    node = root
    for c in text:
        find child labeled c
        on missing child: create for add, return 0 for find
        node = child
        if add: node.count++
    if find: output node.count
```

### 9.5 Algorithm visualization

Section 12 traces prefix counts before and after inserting a name shorter than an existing name.

## 10. Optimal Java code solution

Replace the supplied `Result` class with the class below. Put its imports with the starter imports and retain the supplied driver.

```java
import java.util.*;

class Result {
    public static List<Integer> contacts(List<List<String>> queries) {
        List<Integer> answer = new ArrayList<>();
        Trie trie = new Trie();
        for (List<String> query : queries) {
            boolean add = query.get(0).equals("add");
            int count = trie.walk(query.get(1), add);
            if (!add) {
                answer.add(count);
            }
        }
        return answer;
    }

    private static class Trie {
        private int[] firstChild = new int[16];
        private int[] nextSibling = new int[16];
        private int[] count = new int[16];
        private byte[] label = new byte[16];
        private int nodes = 1;

        int walk(String text, boolean add) {
            int node = 1;
            for (int i = 0; i < text.length(); i++) {
                byte letter = (byte) text.charAt(i);
                int child = firstChild[node];
                while (child != 0 && label[child] != letter) {
                    child = nextSibling[child];
                }
                if (child == 0) {
                    if (!add) {
                        return 0;
                    }
                    child = ++nodes;
                    if (child == label.length) {
                        int capacity = label.length * 2;
                        firstChild = Arrays.copyOf(firstChild, capacity);
                        nextSibling = Arrays.copyOf(nextSibling, capacity);
                        count = Arrays.copyOf(count, capacity);
                        label = Arrays.copyOf(label, capacity);
                    }
                    label[child] = letter;
                    nextSibling[child] = firstChild[node];
                    firstChild[node] = child;
                }
                node = child;
                if (add) {
                    count[node]++;
                }
            }
            return count[node];
        }
    }
}
```

## 11. Code walkthrough

- walk uses the add flag to decide whether it may create nodes and change counts.
- Checking siblings is bounded by 26 choices. Geometric capacity growth keeps total copying linear.
- Finding a partially present path returns zero when the first missing edge is reached.

## 12. Detailed dry run

### Input

```text
7
find app
add apple
add app
add apt
find app
find ap
find apply
```

### Initial state

No contacts are stored and only the root exists.

### Step-by-step execution

| Step | Current element/state | Operation | Updated state | Result |
|---:|---|---|---|---|
| 1 | find app | First edge missing | Trie unchanged | 0 |
| 2 | add apple | Create path through apple | Count at ap and app is 1 | — |
| 3 | add app | Reuse shared prefix nodes | ap=2 and app=2 | — |
| 4 | add apt | Create a distinct t branch under ap | ap=3, app=2 | — |
| 5 | find app and find ap | Read endpoint counts | Trie unchanged | 2,3 |
| 6 | find apply | Missing y continuation | Trie unchanged | 0 |

### Final output

```text
0
2
3
0
```

## 13. Proof of correctness

For each existing trie node, its count equals the number of inserted names with that node's prefix. The invariant holds initially. Adding a name creates any necessary zero-initialized nodes and increments exactly the nodes corresponding to the new name's nonempty prefixes. A find changes no state. If its path exists the endpoint count equals the desired number by the invariant, and if a link is missing no earlier insert could have included that prefix.

## 14. Time and space complexity analysis

### Time complexity

L is the total character count across commands, A counts inserted characters, q is the command count and W is the length limit. Each character scans at most 26 child edges, and resizing costs O(A) amortized overall. Total O(L), since every operation carries a nonempty string.

### Space complexity

At most A new nodes are created. The arrays occupy O(A+1) auxiliary space using geometric growth. The caller's command list and O(number of finds) returned values are separate.

### Approach comparison

| Approach | Time | Auxiliary space | Trade-off |
|---|---|---|---|
| Baseline | O(q²W) | O(q) | Direct prefix checks over live names |
| Hash map of prefixes | O(qW²) expected | O(AW) characters | Easy lookup, repeated prefix storage |
| Recommended | O(L) | O(A) | Single path walk per command |

## 15. Edge cases and boundary conditions

- A find on an empty trie returns zero.
- A name that equals a queried prefix counts alongside longer names.
- A missing last letter returns zero even when every earlier letter matches.

## 16. Test cases and expected results

The fixtures below ran locally on all three Java runtimes. Input and output cells preserve line order.

| Test case | Input | Expected output | Purpose | Verification |
|---|---|---|---|---|
| TC01 | 4<br>add hack<br>add hackerrank<br>find hac<br>find hak | 2<br>0 | Official sample | TESTED |
| TC02 | 1<br>find cat | 0 | Find before any addition | TESTED |
| TC03 | 4<br>add cat<br>add catalog<br>find cat<br>find catalog | 2<br>1 | Exact and longer names | TESTED |
| TC04 | 2<br>add ab<br>find abc | 0 | Prefix longer than a name | TESTED |
| TC05 | 7<br>find app<br>add apple<br>add app<br>add apt<br>find app<br>find ap<br>find apply | 0<br>2<br>3<br>0 | Detailed dry run | TESTED |

## 17. Common mistakes and interview pitfalls

- Counting only terminal names misses longer contacts.
- Incrementing counts during find corrupts subsequent results.
- Adding a terminal flag without incrementing each prefix does not answer the required count.

## 18. Interview follow-up questions and answers

- **Would duplicate additions be easy to support?** This code counts duplicate insertions as separate contacts. Use an exact-terminal flag to reject duplicates when set semantics are needed.
- **How could you delete a contact?** Confirm the exact word exists, decrement counts along its path and optionally prune empty branches.
- **What if find returned every matching name?** Start a traversal at the prefix endpoint and emit terminal strings, with cost proportional to the traversed subtree and output.

## 19. Key takeaways and revision notes

A node count answers how many insertions passed through the prefix. It counts exact matches and descendants together.

- Time O(L).
- Auxiliary space O(A).

## 20. References and validation status

- Official specification and Java starter. [HackerRank — Contacts](https://www.hackerrank.com/challenges/contacts/problem)
- **VERIFIED**. The public statement and Java submission contract agree for the implemented behavior.
- **COMPILED**. JDK 17 compiled the code in Java 8 and Java 17 release modes.
- **TESTED**. 1 official sample fixture(s), 3 additional fixture(s), the dry run and 0 stress or numeric-width fixture(s) passed on each of Java 8, 17 and 21.
- **DIFFERENTIAL_TESTED**. 100 generated comparisons passed on each JVM with seed 1729. The reference used a list of inserted names with Java-style prefix semantics implemented in Python.
- HackerRank acceptance **UNVERIFIED**. No platform submission was made.
