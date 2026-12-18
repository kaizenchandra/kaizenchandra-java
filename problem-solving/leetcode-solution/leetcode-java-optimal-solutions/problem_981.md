# LeetCode 981 — Time Based Key-Value Store

## 1. Problem Statement

Implement the `TimeMap` constructor and `set(key,value,timestamp)`, which records a timestamped value. `get(key,timestamp)` returns the value recorded at the greatest timestamp no greater than the query for that key, or the empty string if none qualifies. Calls to set have globally strictly increasing timestamps.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 981 |
| Difficulty | Medium |
| Primary Pattern | Data Structure Design |
| Supporting Patterns | Hashing, binary search |
| Data Structures | Map of per-key ordered ArrayLists |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/time-based-key-value-store/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `set("foo","bar",1), get("foo",3), set("foo","baz",4), get("foo",4)` | `"bar", "baz"` for the gets | A get uses the latest eligible entry. |
| `set("a","x",5), get("a",4), get("b",5)` | `"", ""` | Query too early and an absent key both return empty. |

### Constraints

- Keys and values have length 1 through 100 and contain lowercase English letters and digits. Timestamps are between 1 and 10,000,000.
- Set timestamps strictly increase. There are at most 200,000 combined set and get calls.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

Each key's versions already arrive in sorted order. Store separate histories and use predecessor search on the requested history.

### 2.2 Pattern Recognition

The query asks for a floor timestamp, which is the entry before the first value greater than the query time. Sorted arrivals permit cheap append.

### 2.3 Optimal Strategy

Map each key to a list of immutable timestamp/value pairs. Append on set. On get, find the first index with timestamp strictly larger than the query, and return the value just before it or empty.

### 2.4 Why This Approach?

There is no need to sort histories or maintain a per-key tree when all appends preserve order. ArrayList supports random access in each binary-search step.

## 3. Interview Explanation

I would give each key its own history of timestamped values. The set operation arrives in increasing timestamp order, so it can append an immutable pair to an array list. For a get I look up the key. If it exists, I binary search its history for the first timestamp greater than the requested time. The preceding entry is the latest value at or before the query. If that boundary is index zero, the history has no eligible entry. If it is the history size, the most recent entry qualifies. This partition also handles a query exactly at a stored timestamp. Set is expected amortized constant under the bounded key lengths, and an existing key's get is logarithmic in its history length, plus the hash lookup.

## 4. Step-by-Step Algorithm

1. Initialize an empty map.
2. For set, obtain or create the key's history and append its timestamp and value.
3. For get, return empty for an absent key. Otherwise binary search `[0,size]` for the first entry with timestamp greater than requested.
4. Return empty when the boundary is zero, or return the record immediately before the boundary.

## 5. Optimal Java Solution

```java
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

class TimeMap {
    private record Entry(int timestamp, String value) {}

    private final Map<String, List<Entry>> histories = new HashMap<>();

    public TimeMap() {}

    public void set(String key, String value, int timestamp) {
        histories.computeIfAbsent(key, unused -> new ArrayList<>()).add(new Entry(timestamp, value));
    }

    public String get(String key, int timestamp) {
        List<Entry> history = histories.get(key);
        if (history == null) {
            return "";
        }
        int low = 0;
        int high = history.size();
        while (low < high) {
            int mid = low + (high - low) / 2;
            if (history.get(mid).timestamp() <= timestamp) {
                low = mid + 1;
            } else {
                high = mid;
            }
        }
        return low == 0 ? "" : history.get(low - 1).value();
    }
}
```

### Code Explanation

A record keeps each value associated with the correct time. Midpoint is always within the list while low < high, even though the upper boundary starts at size.

## 6. Detailed Dry Run

### 6.1 Input

Set `("a","old",2)`, `("b","other",3)`, and `("a","new",6)`. Query `get("a",5)`.

### 6.2 Initial State

The history for a is `[(2,old),(6,new)]`. Search bounds are 0 and 2.

```mermaid
flowchart LR
    A["Key a: time 2, old"] --> B["Key a: time 6, new"]
    C["Query a at time 5"] -->|"First later time"| B
    B -->|"Predecessor result"| A
```

### 6.3 Execution Trace

| Low | High | Mid | Stored time | Next bounds |
| --- | --- | --- | --- | --- |
| 0 | 2 | 1 | 6 > 5 | [0,1] |
| 0 | 1 | 0 | 2 ≤ 5 | [1,1] |

### 6.4 Final State and Output

Return `"old"`, the value at list index zero.

## 7. Correctness Reasoning

Per-key histories are strictly sorted because global insertion timestamps increase. During get, timestamps before the lower bound are eligible, and positions at or above the upper bound are too late. Each comparison extends one of these regions. The final boundary is the first too-late position, proving the predecessor is the maximal eligible timestamp when one exists.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Missing key | `get("absent",9)` | `""` | No history. |
| Earlier than first | `set("a","x",5); get("a",4)` | `""` | Boundary is zero. |
| Exact time | `set("a","x",5); get("a",5)` | `"x"` | Inclusive query. |
| Past latest | `set("a","x",5); get("a",9)` | `"x"` | Boundary equals size. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Version history with sorted arrival and latest-at-or-before queries suggests append plus binary predecessor search.

### 9.2 Problem-Solving Mental Model

Separate keys first. For one key, find the transition from permitted times to times in the future.

### 9.3 Key Insight to Remember

The first too-late timestamp identifies the answer one record earlier.

### 9.4 Common Mistakes and Pitfalls

Use a strict greater-than boundary and handle the empty predecessor case. Search only the requested key's history.

### 9.5 Interviewer Expectations

Explain order preservation, operation-level bounds, and how exact-match queries work.

### 9.6 Pattern Transfer

Search Insert Position (35) uses a related binary boundary search on an ordered sequence.

### 9.7 Memory Hook

Append history and find the entry before the first future timestamp.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**Constructor O(1), set expected amortized O(L+1), get expected O(L+log(r+1)).** L bounds inspected key length and r is the stored history length for that key. Map costs depend on hashing and collision behavior; append may occasionally resize in O(r). The timestamp search always takes O(log(r+1)).

### 10.2 Space Complexity

**O(S) auxiliary.** With S total set operations, the store retains one record per call and at most S distinct keys. The method retains String references and uses O(1) working space per query. **O(1) per get output.** Return a stored String reference or the empty string.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | Constructor O(1), set expected amortized O(L+1), get expected O(L+log(r+1)) | L bounds inspected key length and r is the stored history length for that key. Map costs depend on hashing and collision behavior; append may occasionally resize in O(r). The timestamp search always takes O(log(r+1)). |
| Auxiliary Space | O(S) | With S total set operations, the store retains one record per call and at most S distinct keys. The method retains String references and uses O(1) working space per query. |
| Output Space | O(1) per get | Return a stored String reference or the empty string. |

## 11. Quick Revision Notes

- Pattern: per-key list plus upper bound.
- Global insertion order sorts each history.
- Boundary zero means no value.
- Expected amortized constant append, logarithmic search, O(S) storage.
- Hook: return the predecessor of the first future entry.
- Time Constructor O(1), set expected amortized O(L+1), get expected O(L+log(r+1)). Auxiliary space O(S).
- Append history and find the entry before the first future timestamp.

## 12. References

- [LeetCode 981 — Time Based Key-Value Store](https://leetcode.com/problems/time-based-key-value-store/description/)
- [Oracle Java 21 HashMap documentation](https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/util/HashMap.html)
