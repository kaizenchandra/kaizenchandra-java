# LeetCode 287 — Find the Duplicate Number

## 1. Problem Statement

An array of n+1 integers contains values from 1 through n. Exactly one value appears more than once, possibly several times. Return that repeated value without modifying the array and with constant auxiliary storage.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 287 |
| Difficulty | Medium |
| Primary Pattern | Fast and Slow Pointers |
| Supporting Patterns | Floyd cycle entry; functional graph |
| Data Structures | Array used as an implicit successor function |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/find-the-duplicate-number/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `[1,3,4,2,2]` | 2 | Two entries point to value 2. |
| `[3,3,3,3,3]` | 3 | One distinct value can repeat more than twice. |

### Constraints

- `1 <= n <= 100,000`, `nums.length == n+1`, and `1 <= nums[i] <= n`.
- All values other than the unique repeated value appear at most once. The follow-up requests linear time.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

Interpret index i as pointing to nums[i]. Starting from zero enters a cycle, and that cycle's entry has at least two distinct predecessors: one on the incoming path and one inside the cycle.

### 2.2 Pattern Recognition

The values are valid indices, zero has no incoming edge, and exactly one value is repeated. This makes the duplicate precisely the entry of the reachable cycle.

### 2.3 Optimal Strategy

Run Floyd's two-speed traversal until the pointers meet. Reset one pointer to index zero and advance both by one until they meet at the cycle entry.

### 2.4 Why This Approach?

Implicit successor lookups avoid sorting, mutation, and extra storage. The unique cycle entry reached from zero identifies the duplicate even when it occurs more than twice.

## 3. Interview Explanation

The values in this array are all valid indices, so I can treat index i as pointing to nums of i. Starting from zero, I follow a chain that must eventually enter a cycle because the indices form a finite set. Zero can’t be inside that cycle because no value points to it. The entry has two distinct predecessors, which means its index appears as a value at least twice. Since the repeated value is unique, that entry is the answer. I’ll find it using Floyd’s algorithm: first advance one pointer by one hop and another by two until they meet, then restart one from zero and move both one hop at a time. Their next meeting gives the entry.

## 4. Step-by-Step Algorithm

1. Initialize slow and fast to index zero.
2. Follow one successor with slow and two with fast until they coincide.
3. Start a new pointer at zero. Advance it and the meeting pointer by one successor at a time until they meet.
4. Return their common index as the duplicate value.

## 5. Optimal Java Solution

```java
class Solution {
    public int findDuplicate(int[] nums) {
        int slow = 0;
        int fast = 0;
        do {
            slow = nums[slow];
            fast = nums[nums[fast]];
        } while (slow != fast);

        int entry = 0;
        while (entry != slow) {
            entry = nums[entry];
            slow = nums[slow];
        }
        return entry;
    }
}
```

### Code Explanation

Every successor is within the valid index range. The first phase starts with a do-while so initial equality at zero does not count as a meeting.

## 6. Detailed Dry Run

### 6.1 Input

`nums=[1,3,4,2,2]` gives 0→1→3→2→4→2.

### 6.2 Initial State

Both traversal pointers are at 0.

```mermaid
flowchart LR
    A["0"] --> B["1"] --> C["3"] --> D["2, entry"] --> E["4, first meeting"]
    E --> D
```

### 6.3 Execution Trace

| Phase and step | Restart/slow | Fast or meeting pointer |
| --- | --- | --- |
| Detect 1 | 1 | 3 |
| Detect 2 | 3 | 4 |
| Detect 3 | 2 | 4 |
| Detect 4 | 4 | 4 |
| Locate 0 | 0 | 4 |
| Locate 1 | 1 | 2 |
| Locate 2 | 3 | 4 |
| Locate 3 | 2 | 2 |

### 6.4 Final State and Output

Return 2, where the tail from index 3 enters the reachable cycle.

## 7. Correctness Reasoning

A finite successor walk from zero eventually repeats, and zero itself has no predecessor. The cycle entry therefore has one predecessor on the outside path and one from the cycle, which proves its label is repeated. For Floyd's recovery, let μ be the distance to the entry and λ the cycle length. At the first meeting after t slow steps, fast has walked 2t steps, so t is a multiple of λ. The meeting point is t−μ steps into the cycle modulo λ. Moving that pointer by μ steps places it at the entry, while a pointer from zero also arrives there after μ steps. They cannot meet earlier while the restarted pointer is outside the cycle. Thus the second meeting is the required entry.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Smallest array | `[1,1]` | 1 | Cycle is a self-loop after zero. |
| Repeated many times | `[3,3,3,3,3]` | 3 | Multiple incoming edges still give one duplicate label. |
| Nontrivial tail | `[1,3,4,2,2]` | 2 | Entry need not equal the first collision. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

The value range permits in-bounds indexing without modifying the array, and zero starts outside the cycle.

### 9.2 Problem-Solving Mental Model

Map each value to a successor, then relate the reachable cycle entry to two incoming edges.

### 9.3 Key Insight to Remember

Returning the entry matters, because the first Floyd collision can occur elsewhere in the cycle.

### 9.4 Common Mistakes and Pitfalls

Returning the first meeting point misses some duplicates. Sorting or placing values in their intended slots violates the read-only requirement.

### 9.5 Interviewer Expectations

Prove both the graph encoding and the entry recovery arithmetic.

### 9.6 Pattern Transfer

LeetCode 141 — Linked List Cycle uses the same first phase to detect a loop in explicit node links.

### 9.7 Memory Hook

Treat values as next links and return the cycle entrance.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**O(n) worst case.** Each phase takes at most a linear number of successor steps over n+1 indices.

### 10.2 Space Complexity

**O(1) auxiliary.** Track two traversal indices and a reset pointer. **O(1) output.** Return the repeated value.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | O(n) worst case | Each phase takes at most a linear number of successor steps over n+1 indices. |
| Auxiliary Space | O(1) | Track two traversal indices and a reset pointer. |
| Output Space | O(1) | Return the repeated value. |

## 11. Quick Revision Notes

- Pattern and state — Floyd over array successors.
- Invariant — every pointer follows valid indices.
- Boundary — zero is outside every reachable cycle.
- Pitfall — run the entry phase after detection.
- Time O(n) worst case. Auxiliary space O(1).
- Treat values as next links and return the cycle entrance.

## 12. References

- [LeetCode 287 — Find the Duplicate Number](https://leetcode.com/problems/find-the-duplicate-number/description/)
