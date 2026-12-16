# LeetCode 1146 — Snapshot Array

## 1. Problem Statement

Implement `SnapshotArray(int length)` with an all-zero current array. `set(index,val)` changes the current array. `snap()` freezes the current values and returns successive IDs starting at zero. `get(index,snapId)` returns the value at that index as it stood in the indicated completed snapshot.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 1146 |
| Difficulty | Medium |
| Primary Pattern | Data Structure Design |
| Supporting Patterns | Versioning; Binary Search |
| Data Structures | Per-index change histories |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/snapshot-array/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `length=2; set(0,5),snap(),set(0,6),get(0,0)` | void,0,void,5 | The later write does not modify the snapshot. |
| `length=1; snap(),get(0,0)` | 0,0 | An untouched slot defaults to zero. |

### Constraints

- `1 <= length <= 50,000`, indices are in range, and `0 <= val <= 10^9`.
- A queried snapshot ID was returned by an earlier snap. At most 50,000 calls are made across set, snap, and get.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

A value written at version v stays valid until the next recorded write at that index. Looking up an older snapshot is a predecessor search within that position's history.

### 2.2 Pattern Recognition

Snapshots are frequent and the array may be large. Only indexes written since a prior snapshot need new history, so a full copy per snapshot is unnecessary.

### 2.3 Optimal Strategy

Track the next snapshot ID and use it as the version for current writes. Keep one sorted change list per index, lazily created. Coalesce multiple writes in the same current version by replacing the last value. For get, find the rightmost version at most the requested ID.

### 2.4 Why This Approach?

An unchanged index needs no work when snap runs, and repeated writes before one snapshot consume one retained history entry.

## 3. Interview Explanation

I’ll avoid copying the whole array on every snapshot. Instead I’ll store a history at each index, where each entry contains a snapshot version and the value written in that version. The counter for the next snapshot ID also tells me which version the current writes belong to. If I change the same index several times before snapping, I only need its final value so I overwrite that history entry. Snap itself increments the version and returns the one it just froze. For a read, I binary search that index’s history for the last version no later than the requested snapshot, returning zero if no entry exists yet. This keeps snapshots constant time and reads logarithmic in the relevant history.

## 4. Step-by-Step Algorithm

1. Create L empty history slots and start the version counter at zero.
2. On set, create the index history if absent. Update its last value if that entry uses the current version, or append a version-value pair.
3. On snap, return the current version and increment it.
4. On get, binary search the history for the first version greater than snapId.
5. Return the entry immediately before that boundary, or zero if there is none.

## 5. Optimal Java Solution

```java
import java.util.ArrayList;
import java.util.List;

class SnapshotArray {
    private final List<List<int[]>> histories;
    private int version;

    public SnapshotArray(int length) {
        histories = new ArrayList<>(length);
        for (int i = 0; i < length; i++) {
            histories.add(null);
        }
    }

    public void set(int index, int val) {
        List<int[]> changes = histories.get(index);
        if (changes == null) {
            changes = new ArrayList<>();
            histories.set(index, changes);
        }
        if (!changes.isEmpty() && changes.get(changes.size() - 1)[0] == version) {
            changes.get(changes.size() - 1)[1] = val;
        } else {
            changes.add(new int[] {version, val});
        }
    }

    public int snap() {
        return version++;
    }

    public int get(int index, int snapId) {
        List<int[]> changes = histories.get(index);
        if (changes == null) {
            return 0;
        }
        int low = 0;
        int high = changes.size();
        while (low < high) {
            int mid = low + (high - low) / 2;
            if (changes.get(mid)[0] <= snapId) {
                low = mid + 1;
            } else {
                high = mid;
            }
        }
        return low == 0 ? 0 : changes.get(low - 1)[1];
    }
}
```

### Code Explanation

Appending happens only in increasing version order. An in-progress write uses an ID larger than any completed snapshot ID, so the upper-bound search excludes it automatically.

## 6. Detailed Dry Run

### 6.1 Input

Length 2. Set index 0 to 5, then 8, snap, set it to 3, snap, then set it to 4.

### 6.2 Initial State

Version 0 and all histories absent.

```mermaid
flowchart LR
    A["Version 0: index 0 = 8"] --> B["Version 1: index 0 = 3"] --> C["Version 2: index 0 = 4, unsnapped"]
```

### 6.3 Execution Trace

| Action | History of index 0 | Next version | Result |
| --- | --- | --- | --- |
| set(0,5) then set(0,8) | [(0,8)] | 0 | — |
| snap() | [(0,8)] | 1 | 0 |
| set(0,3), snap() | [(0,8),(1,3)] | 2 | 1 |
| set(0,4) | [(0,8),(1,3),(2,4)] | 2 | — |
| get(0,0), get(0,1), get(1,1) | unchanged | 2 | 8,3,0 |

### 6.4 Final State and Output

Snapshot 0 preserves 8, snapshot 1 preserves 3, and index 1 defaults to zero. The unfinished version 2 does not affect either snapshot.

## 7. Correctness Reasoning

At each index the history records the last write from each version in which the index was written. The first write appends that version; subsequent writes before snap replace its entry. After a snap the counter changes, preventing future writes from altering any completed version. A read must observe the latest written version no greater than its snapshot ID or the default zero. The upper-bound search returns exactly the boundary after those eligible entries, establishing the correct value.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| No writes | `snap(); get(0,0)` | 0 | Missing history. |
| Several writes before snap | `set(0,1); set(0,2); snap(); get(0,0)` | 2 | Same version coalesces. |
| Write only after target | `snap(); set(0,4); get(0,0)` | 0 | The first history entry can be too new. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Many snapshots of an array that changes sparsely can share unchanged positions.

### 9.2 Problem-Solving Mental Model

Store changes indexed by time and ask for the latest change visible from a snapshot.

### 9.3 Key Insight to Remember

A change remains in force until a later recorded version at the same position replaces it.

### 9.4 Common Mistakes and Pitfalls

Returning the first version at least the snapshot id can read a future value. Updating an old entry after a snap corrupts a historical version.

### 9.5 Interviewer Expectations

Explain coalescing, the predecessor search, and operation-level bounds.

### 9.6 Pattern Transfer

Versioned key-value stores use the same per-key predecessor search to find the latest update visible at a time.

### 9.7 Memory Hook

Record changes, freeze by incrementing, read the past with upper bound.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**O(L) constructor; amortized O(1) set; O(1) snap; O(log(h+1)) get.** Initialize L slots, append or replace a versioned entry, or binary-search a history of length h. A resizing insertion can cost O(h).

### 10.2 Space Complexity

**O(L+C) auxiliary.** Keep one history slot per index and C retained change entries across those histories. **O(1) per query output.** Return a snapshot ID or one integer value.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | O(L) constructor; amortized O(1) set; O(1) snap; O(log(h+1)) get | Initialize L slots, append or replace a versioned entry, or binary-search a history of length h. A resizing insertion can cost O(h). |
| Auxiliary Space | O(L+C) | Keep one history slot per index and C retained change entries across those histories. |
| Output Space | O(1) per query | Return a snapshot ID or one integer value. |

## 11. Quick Revision Notes

- Pattern and state — versioned histories plus one snapshot counter.
- Invariant — each history is sorted by strictly increasing version.
- Boundary — a snapshot may precede the first write.
- Pitfall — search for first greater and step back.
- Time O(L) constructor; amortized O(1) set; O(1) snap; O(log(h+1)) get. Auxiliary space O(L+C).
- Record changes, freeze by incrementing, read the past with upper bound.

## 12. References

- [LeetCode 1146 — Snapshot Array](https://leetcode.com/problems/snapshot-array/description/)
