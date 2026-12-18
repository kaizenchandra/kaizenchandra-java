# Problem 198: Jim and the Orders

## 1. Problem overview

| Attribute | Details |
|---|---|
| Problem number | 198 |
| Platform | HackerRank |
| Problem title | Jim and the Orders |
| Difficulty | Easy |
| Category | Sorting |
| Primary pattern | Composite sort by completion time and ID |
| Secondary patterns | Stable tie handling, numeric key packing |
| Data structures | Primitive long keys and output list |
| Programming language | Java |
| Java compatibility | Java 17 target, tested on Java 8, 17 and 21 |
| Optimal time complexity | O(n log(n+1)) |
| Auxiliary space complexity | O(n) |
| Problem URL | [Official challenge](https://www.hackerrank.com/challenges/jim-and-the-orders/problem) |
| Verification status | Verified |

## 2. Problem statement

Each customer's delivery time is the order number plus preparation duration. Return customer numbers in increasing delivery time, breaking equal times by increasing customer number.

## 3. Constraints

There are 1–1,000 customers. Order numbers and preparation durations are 1–10⁶. IDs are one-based input positions.

## 4. Input and output format

### Input format

Read n, then n pairs orderNumber preparationTime in customer order.

### Output format

Return the ordered customer IDs, printed by the driver on one line.

### Function signature

```java
public static List<Integer> jimOrders(List<List<Integer>> orders)
```

### Sample input

Official sample.

```text
3
1 3
2 3
3 3
```

### Sample output

```text
1 2 3
```

### Sample explanation

The first sample has completion times 4, 5 and 6 for customers 1, 2 and 3, so the result is 1 2 3.

## 5. Interview explanation

Each order has an independent completion time, so I compute order number plus preparation time once for every customer. The only remaining problem is ordering by a primary key, completion time, then by a secondary key, original one-based customer ID. I encode those two fields in a long: time takes the high bits and ID the low thirty-two bits. Under the numeric bounds the key stays positive, so ordinary numerical order is exactly the required two-level order. Then I sort the primitive key array and read the IDs back from the low bits. A record comparator with the same two fields would work too. In either form sorting dominates, and I keep the tie rule explicit. This also handles an all-tie input naturally: the low bits then determine the complete order.

## 6. Algorithmic intuition and pattern recognition

Compute the delivery key once per record. Ordering by the pair (completion, original ID) gives both requested comparisons directly.

## 7. Approach 1 — Brute-force solution

### Intuition

Repeatedly scan undelivered customers for the next earliest completion and ID.

### Algorithm

1. Compute each order's completion time.
2. Find the smallest remaining pair of time and ID.
3. Append it and repeat until all orders are delivered.

### Pseudocode

```text
while IDs remain:
    select minimum (completion,ID)
    output ID and remove it
```

### Complexity

Time O(n²). Auxiliary space O(n).

### Limitations

Repeated selection scans reorder only one customer per pass.

## 8. Approach 2 — Improved solution

Sort order records with a comparator for completion time then customer ID.

Time O(n log(n+1)). Auxiliary space O(n). This is equally efficient and readily exposes the two keys. Packed longs avoid per-order record allocation.

## 9. Approach 3 — Optimal solution

### 9.1 Core insight

A packed key with time in the upper bits and ID in the lower bits sorts by the requested two-level order.

### 9.2 Algorithm

1. Assign each customer its one-based ID.
2. Compute completion as order number plus preparation time.
3. Pack completion and ID into a long and sort all packed values.
4. Return the ID from each sorted key.

### 9.3 Data structure selection

The high 32 bits hold completion time and the low 32 bits hold the positive bounded ID.

### 9.4 Pseudocode

```text
keys = [(completion << 32) OR id for each customer]
sort keys
return low 32 bits of each key
```

### 9.5 Algorithm visualization

Section 12 traces completion ties resolved by the original customer IDs.

## 10. Optimal Java code solution

Replace the supplied `Result` class with the class below. Put its imports with the starter imports and retain the supplied driver.

```java
import java.util.*;

class Result {
    public static List<Integer> jimOrders(List<List<Integer>> orders) {
        long[] keys = new long[orders.size()];
        int id = 1;
        for (List<Integer> order : orders) {
            long completion = (long) order.get(0) + order.get(1);
            keys[id - 1] = (completion << 32) | id;
            id++;
        }
        Arrays.sort(keys);
        List<Integer> answer = new ArrayList<>(keys.length);
        for (long key : keys) {
            answer.add((int) key);
        }
        return answer;
    }
}
```

## 11. Code walkthrough

- The sum and shift are evaluated as long before packing.
- Distinct customer IDs give distinct sort keys even when times coincide.
- Casting the sorted key to int extracts just the legal low-bit ID.

## 12. Detailed dry run

### Input

```text
4
4 5
2 4
4 2
1 2
```

### Initial state

Customers are numbered 1 through 4 in input order.

### Step-by-step execution

| Step | Current element/state | Operation | Updated state | Result |
|---:|---|---|---|---|
| 1 | Compute completion keys | Times 9,6,6,3 | Pairs (9,1),(6,2),(6,3),(3,4) | Unsorted |
| 2 | Sort time first | Time 3, then both time-6 orders, then 9 | 4, {2,3}, 1 | — |
| 3 | Resolve tie | Lower ID 2 precedes 3 | All pairs ordered | 4 2 3 1 |

### Final output

```text
4 2 3 1
```

## 13. Proof of correctness

The required delivery comparison is lexicographic on (completion time, customer ID). In the key, a larger time changes the high field by at least 2³², more than any change in the legal ID field. With equal times, ordering is exactly ordering of the low IDs. Since the key fits positive signed long, sorting it gives the required sequence. Extracting the unchanged ID field returns one reference to every order.

## 14. Time and space complexity analysis

### Time complexity

For n orders, filling and extracting the keys cost O(n). Sorting costs O(n log(n+1)) under the target JDK sort implementation.

### Space complexity

The key copy and sort workspace fit O(n) auxiliary storage. The list of output IDs also takes O(n).

### Approach comparison

| Approach | Time | Auxiliary space | Trade-off |
|---|---|---|---|
| Baseline | O(n²) | O(n) | Direct lexicographic selection oracle |
| Comparator-based record sort | O(n log(n+1)) | O(n) | Clear field representation |
| Recommended | O(n log(n+1)) | O(n) | Explicit tie handling with one primitive sort |

## 15. Edge cases and boundary conditions

- One customer is always first.
- All equal completion times return input ID order.
- A shorter preparation time does not imply earlier completion.

## 16. Test cases and expected results

The fixtures below ran locally on all three Java runtimes. Input and output cells preserve line order.

| Test case | Input | Expected output | Purpose | Verification |
|---|---|---|---|---|
| TC01 | 3<br>1 3<br>2 3<br>3 3 | 1 2 3 | Official sample | TESTED |
| TC02 | 5<br>8 1<br>4 2<br>5 6<br>3 1<br>4 3 | 4 2 5 1 3 | Official sample | TESTED |
| TC03 | 1<br>1 1 | 1 | Single order | TESTED |
| TC04 | 3<br>1 5<br>2 4<br>3 3 | 1 2 3 | All times tied | TESTED |
| TC05 | 2<br>10 1<br>1 8 | 2 1 | Short prep is still late | TESTED |
| TC06 | 4<br>4 5<br>2 4<br>4 2<br>1 2 | 4 2 3 1 | Detailed dry run | TESTED |
| TC07 | Maximum equal completion times, tie by input ID (generated) | 1 2 3 4 5 6 7 8 9 10 11 … (3892 characters) | Maximum equal completion times, tie by input ID | TESTED |

## 17. Common mistakes and interview pitfalls

- Sorting by order number or preparation duration alone ignores the sum.
- Returning time values instead of customer IDs changes the contract.
- Shifting an int by 32 in Java does not create the intended high field.

## 18. Interview follow-up questions and answers

- **Could you rely on stable sorting instead of an explicit ID comparator?** Yes if records already appear in ID order and the sort is guaranteed stable.
- **How would the answer change for one shared oven?** Completion times become dependent on service order; this task supplies independent times by definition.
- **Can you stream deliveries from a list of already known order records?** A min-heap keyed by the same pair can emit the next ID on demand.

## 19. Key takeaways and revision notes

Compute the independent completion time, then sort by time and original ID as one composite key.

- Time O(n log(n+1)).
- Auxiliary space O(n).

## 20. References and validation status

- Official specification and Java starter. [HackerRank — Jim and the Orders](https://www.hackerrank.com/challenges/jim-and-the-orders/problem)
- **VERIFIED**. The public statement and Java submission contract agree for the implemented behavior.
- **COMPILED**. JDK 17 compiled the code in Java 8 and Java 17 release modes.
- **TESTED**. 2 official sample or worked-example fixture(s), 3 additional fixture(s), the dry run and 1 stress or numeric-width fixture(s) passed on each of Java 8, 17 and 21.
- **DIFFERENTIAL_TESTED**. 100 generated comparisons passed on each JVM with seed 1729. The reference used ordering explicit tuples of completion time and original ID.
- HackerRank acceptance **UNVERIFIED**. No platform submission was made.
