# Problem 20: Hash Tables: Ice Cream Parlor

## 1. Problem overview

| Attribute | Details |
|---|---|
| Problem number | 20 |
| Platform | HackerRank |
| Problem title | Hash Tables: Ice Cream Parlor |
| Difficulty | Medium |
| Category | Hashing |
| Primary pattern | One-pass complement lookup |
| Secondary patterns | Two-sum |
| Data structures | HashMap from cost to earlier ID |
| Programming language | Java |
| Java compatibility | Java 17 target. Execution checked on Java 8, 17 and 21. |
| Optimal time complexity | O(n) expected |
| Auxiliary space complexity | O(n) |
| Problem URL | [Official HackerRank challenge](https://www.hackerrank.com/challenges/ctci-ice-cream-parlor/problem) |
| Verification status | Verified |

## 2. Problem statement

For each trip choose two distinct flavors whose prices add to the available money. The input guarantees one valid pair of IDs. Print both one-based IDs in ascending order.

## 3. Constraints

- 1 ≤ t ≤ 50.
- 2 ≤ money ≤ 1,000,000,000.
- 2 ≤ n ≤ 50,000.
- 1 ≤ cost[i] ≤ 1,000,000,000.

Scanning every pair can take over a billion comparisons. The complement subtraction fits int under these bounds.

## 4. Input and output format

### Input format

Read t. Each trip gives money, n, and then a line with n prices.

### Output format

Print the smaller and larger IDs separated by one space.

### Function signature


```java
public static void whatFlavors(List<Integer> cost, int money)
```

The first official example is shown below.

### Sample input


```text
2
4
5
1 4 5 3 2
4
4
2 2 4 3
```

### Sample output


```text
1 4
1 2
```

### Sample explanation

For the first trip IDs 1 and 4 cost 1 + 3. For the second, the two separate occurrences of price 2 are IDs 1 and 2.

## 5. Interview explanation

The price I need for a chosen flavor is completely determined by the budget minus its cost. Checking every pair repeats that lookup. I scan the prices in ID order and hold a map of prices seen earlier to their first IDs. Before recording the current price, I check whether its complement is already in the map. This prevents matching the same flavor to itself and permits equal prices at distinct indices. When found, the earlier ID is already the smaller one. Since the input guarantees a unique solution, I can stop as soon as I see it. The scan takes expected linear time and linear auxiliary space. For a target of four and prices two and two, the first two enters the map. The second finds it and the resulting IDs are distinct.

## 6. Algorithmic intuition and pattern recognition

When two values must reach an exact total, subtract one to get a lookup key for the other. Query before inserting if the two positions must differ.

## 7. Approach 1 — Brute-force solution

### Intuition

Check every distinct pair of IDs.

### Algorithm

1. Choose i.
2. Try every j > i until the sum matches.
3. Print the pair in the visitation order.

### Pseudocode


```text
for i < j:
    if cost[i] + cost[j] == money: print i+1 and j+1; stop
```

### Complexity

- Time O(n²).
- Auxiliary space O(1).

### Limitations

Can scan nearly all pairs.

## 8. Approach 2 — Improved solution

Sort price-and-ID pairs by price and use two pointers from opposite ends. Move the low pointer up if the sum is too small, or move the high pointer down if it is too large. This takes O(n log n) time and O(n) space for the pairs.

## 9. Approach 3 — Optimal solution

### 9.1 Core insight

For each current price, only an earlier flavor priced at money minus current can complete the pair.

### 9.2 Algorithm

1. Start with an empty price map and ID one.
2. Look up the required complement before adding the current price.
3. If it exists, print both IDs. Otherwise preserve the first ID for the price and continue.

### 9.3 Data structure selection

The map stores one earlier ID per price. The loop visits the input list in order without requiring random access.

### 9.4 Pseudocode


```text
for price with one-based id:
    earlier = seen[money - price]
    if earlier exists: print earlier and id; return
    record first id for price
```

### 9.5 Algorithm visualization

The state transitions are shown in the dry-run table in section 12.

## 10. Optimal Java code solution

Replace the starter `Result` class with this class. Keep the supplied `Solution` driver. 


```java
import java.util.HashMap;
import java.util.List;
import java.util.Map;

class Result {
    public static void whatFlavors(List<Integer> cost, int money) {
        Map<Integer, Integer> firstId = new HashMap<>();
        int id = 1;
        for (int price : cost) {
            Integer earlier = firstId.get(money - price);
            if (earlier != null) {
                System.out.println(earlier + " " + id);
                return;
            }
            firstId.putIfAbsent(price, id);
            id++;
        }
    }
}
```

## 11. Code walkthrough

The lookup comes before insertion. Distinct index order guarantees sorted IDs, and storing the first ID safely preserves a witness whenever a complement is needed.

## 12. Detailed dry run

### Input


```text
1
12
5
8 2 5 9 7
```

### Initial state

The map is empty and id starts at 1.

### Step-by-step execution

| ID | Price | Required complement | Map or result |
|---|---|---|---|
| 1 | 8 | 4 | 8→1 |
| 2 | 2 | 10 | 8→1, 2→2 |
| 3 | 5 | 7 | add 5→3 |
| 4 | 9 | 3 | add 9→4 |
| 5 | 7 | 5 | print 3 5 |

### Final output


```text
3 5
```

## 13. Proof of correctness

Before an iteration the map has one earlier representative of each price. A returned pair is correct because the lookup ensures the sum and the stored ID precedes the current ID. Conversely, when the greater ID of the guaranteed pair is processed, its complement must already occur in the map. Any matching pair must be the unique valid pair, so the printed witness satisfies the specification.

## 14. Time and space complexity analysis

Let n be the number of flavors.

### Time complexity

The loop uses expected constant-time hash operations per flavor. It takes O(n) expected time, and may return earlier.

### Space complexity

At most n distinct price keys are retained, separate from the input list. The printed pair has constant size.

### Approach comparison

| Approach | Time complexity | Auxiliary space | Advantages | Limitations |
|---|---|---|---|---|
| Baseline | O(n²) | O(1) | No auxiliary storage | Can scan nearly all pairs. |
| Sort with IDs | O(n log n) | O(n) | Deterministic comparison-based solution | Must retain and reorder IDs |
| Recommended | O(n) expected | O(n) | Produces sorted distinct IDs directly | Depends on hash-table lookup |

## 15. Edge cases and boundary conditions

- Two equal prices can qualify at different IDs.
- Prices greater than the budget yield a negative complement with no match.
- The only solution can involve the last flavor.
- Large prices still fit the complement computation.

## 16. Test cases and expected results

A slash in the input or output column separates lines. Every listed case was executed locally through the HackerRank Java 8 starter driver. Additional examples were independently derived before execution.

| Test case | Input | Expected output | Purpose | Verification |
|---|---|---|---|---|
| TC01 | `2 / 4 / 5 / 1 4 5 3 2 / 4 / 4 / 2 2 4 3` | `1 4 / 1 2` | Official sample 1 | TESTED |
| TC02 | `1 / 2 / 2 / 1 1` | `1 2` | Minimum flavor count | TESTED |
| TC03 | `1 / 11 / 4 / 8 1 2 9` | `3 4` | Last position required | TESTED |
| TC04 | `1 / 1000000000 / 3 / 999999999 1000000000 1` | `1 3` | Large prices | TESTED |
| TC05 | `1 / 5 / 3 / 10 2 3` | `2 3` | Over-budget candidate | TESTED |

## 17. Common mistakes and interview pitfalls

- Adding the current cost before lookup can match one ID twice.
- Print IDs instead of prices.
- The return contract is void and output needs one-based IDs.

## 18. Interview follow-up questions and answers

- What if all solutions are needed? Keep every prior ID for each price and emit each matching pair as the later ID arrives.
- Can the input stream? Yes, maintain the map and an increasing ID.
- What if memory is constrained and prices are sorted? Use paired pointers while retaining the original IDs.

## 19. Key takeaways and revision notes

Look for the exact complement among previously visited flavor IDs. Time O(n) expected, auxiliary space O(n).

## 20. References and validation status

- Specification **VERIFIED**. The canonical challenge page supplies the statement, constraints, samples, and Java 8 starter. [HackerRank challenge](https://www.hackerrank.com/challenges/ctci-ice-cream-parlor/problem).
- Java **COMPILED**. JDK 17 built the assembled starter with both `--release 8` and `--release 17`. The Java 8 build ran on JDK 8. The Java 17 build ran on JDK 17 and JDK 21.
- Official samples **TESTED**. 1 official sample input/output sets passed.
- Additional cases **TESTED**. 4 table cases and the dry run passed. 1 stress cases passed.
- Differential testing **DIFFERENTIAL_TESTED**. 100 generated stdin cases matched an independent reference using seed 1729. Reference method — Enumerating all ID pairs and selecting sole-solution inputs.
- HackerRank submission **UNVERIFIED**. No submission was made.
- Java reference. [Java 17 HashMap API and complexity assumptions](https://docs.oracle.com/en/java/javase/17/docs/api/java.base/java/util/HashMap.html).
