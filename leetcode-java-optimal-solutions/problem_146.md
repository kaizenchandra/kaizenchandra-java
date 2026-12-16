# LeetCode 146 — LRU Cache

## 1. Problem Statement

Implement `LRUCache(int capacity)` for a positive capacity. `get(key)` returns the associated value or -1 when absent. A hit makes that entry most recently used. `put(key, value)` updates or creates the entry and marks it most recently used. If a new entry would exceed capacity, discard the least recently used key. Both operations must run in average constant time.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 146 |
| Difficulty | Medium |
| Primary Pattern | Data Structure Design |
| Supporting Patterns | Hashing; doubly linked list |
| Data Structures | HashMap and doubly linked nodes |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/lru-cache/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `capacity = 2; put(1,10), put(2,20), get(1), put(3,30), get(2)` | `[null,null,10,null,-1]` | Reading key 1 protects it from the next eviction. |
| `capacity = 1; put(0,0), put(0,5), get(0)` | `[null,null,5]` | An update changes the value without evicting. |

### Constraints

- `1 <= capacity <= 3000`, `0 <= key <= 10,000`, `0 <= value <= 100,000`.
- There are at most 200,000 calls to `get` and `put`. Returning -1 is unambiguous.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

Fast lookup and fast recency updates are different operations. Use a map to locate a node directly, and make that same node part of a doubly linked order so moving it or evicting the oldest only changes a few links.

### 2.2 Pattern Recognition

A mutable ordered set needs lookup by key, move-to-front on arbitrary hits, and removal from the opposite end. This combination points to a map plus a doubly linked list.

### 2.3 Optimal Strategy

Keep the most recent entry after a front sentinel and the least recent before a back sentinel. On a hit or update, unlink the node and reinsert it at the front. Before inserting a new key into a full cache, remove the back predecessor and its map entry.

### 2.4 Why This Approach?

Every lookup leads directly to the same object that stores the links. Sentinels make the relinking logic independent of whether a node is first, last, or the only live entry.

## 3. Interview Explanation

The cache needs to find a key quickly and still know which entry is oldest. I'll store nodes in a map and link them in recency order, with the newest beside a front sentinel. A get miss returns minus one. A hit gives me a node directly, so I can detach it and reinsert at the front, then return its value. A put for an existing key updates that same node and also moves it. When I insert a new key and the cache is full, I evict the node immediately before the back sentinel from both structures. There's constant pointer work per operation and average constant-time map operations. The number of live nodes is bounded by capacity.

## 4. Step-by-Step Algorithm

1. Save capacity, create the map, and join the front and back sentinels.
2. On `get`, look up the key and return -1 if missing. Move a hit to the front and return its value.
3. On `put`, look up the key. Update and promote an existing node, then return.
4. For a new key in a full cache, unlink the back predecessor and remove its key from the map.
5. Allocate the new node, put it in the map, and link it at the front.

## 5. Optimal Java Solution

```java
import java.util.HashMap;
import java.util.Map;

class LRUCache {
    private static class Entry {
        final int key;
        int value;
        Entry previous;
        Entry next;

        Entry(int key, int value) {
            this.key = key;
            this.value = value;
        }
    }

    private final int capacity;
    private final Map<Integer, Entry> entries = new HashMap<>();
    private final Entry front = new Entry(-1, -1);
    private final Entry back = new Entry(-1, -1);

    public LRUCache(int capacity) {
        this.capacity = capacity;
        front.next = back;
        back.previous = front;
    }

    public int get(int key) {
        Entry entry = entries.get(key);
        if (entry == null) {
            return -1;
        }
        unlink(entry);
        addFirst(entry);
        return entry.value;
    }

    public void put(int key, int value) {
        Entry entry = entries.get(key);
        if (entry != null) {
            entry.value = value;
            unlink(entry);
            addFirst(entry);
            return;
        }
        if (entries.size() == capacity) {
            Entry oldest = back.previous;
            unlink(oldest);
            entries.remove(oldest.key);
        }

        Entry inserted = new Entry(key, value);
        entries.put(key, inserted);
        addFirst(inserted);
    }

    private void unlink(Entry entry) {
        entry.previous.next = entry.next;
        entry.next.previous = entry.previous;
    }

    private void addFirst(Entry entry) {
        entry.previous = front;
        entry.next = front.next;
        front.next.previous = entry;
        front.next = entry;
    }
}
```

### Code Explanation

Each node carries its key so evicting by list position can remove the matching map entry. `unlink` bridges its neighbors. `addFirst` links it between the front sentinel and the old first node.

## 6. Detailed Dry Run

### 6.1 Input

`capacity = 2; put(1,10), put(2,20), get(1), put(3,30), get(2), put(1,11), get(1)`.

### 6.2 Initial State

The map is empty and the sentinels are adjacent. After the first successful get in the trace, key 1 is the most recent entry and key 2 is the next eviction candidate.

```mermaid
flowchart LR
    A["Front sentinel"] <--> B["Key 1, value 10"]
    B <--> C["Key 2, value 20"]
    C <--> D["Back sentinel"]
    M["Map entries"] --> B
    M --> C
```

### 6.3 Execution Trace

| Operation | Recency before, newest first | Action | Recency after | Result |
| --- | --- | --- | --- | --- |
| `put(1,10)` | `[]` | Insert 1. | `[1]` | null |
| `put(2,20)` | `[1]` | Insert 2. | `[2,1]` | null |
| `get(1)` | `[2,1]` | Promote 1. | `[1,2]` | 10 |
| `put(3,30)` | `[1,2]` | Evict 2, insert 3. | `[3,1]` | null |
| `get(2)` | `[3,1]` | Miss, leave state unchanged. | `[3,1]` | -1 |
| `put(1,11)` | `[3,1]` | Update and promote 1. | `[1,3]` | null |
| `get(1)` | `[1,3]` | Reinsert 1 at the front. | `[1,3]` | 11 |

### 6.4 Final State and Output

The final map contains `{1:11,3:30}`, with key 3 the next eviction candidate.

## 7. Correctness Reasoning

Initially the map and real list are empty. After each operation, the map and list contain exactly the same real entries, the list is ordered by last successful access, and its length is at most capacity. A miss changes neither structure. Moving an accessed node to the front puts it ahead of all older accesses. An insertion into a full cache removes the tail predecessor, whose key is oldest by the invariant, and removes its mapping. The new node and mapping then restore the correspondence and recency order.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Cold miss | `capacity 1; get(5)` | `-1` | Empty cache behavior. |
| Zero value | `capacity 1; put(0,0), get(0)` | `0` | Zero is a real value. |
| Replace at capacity | `capacity 1; put(1,1), put(1,2), get(1)` | `2` | Update never removes the only entry. |
| Read changes eviction | `capacity 2; put(1,1), put(2,2), get(1), put(3,3), get(2)` | `1, -1` for the two reads | Distinguishes recency from insertion order. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Average constant-time key lookup, recency refresh, and eviction from a known end require fast access and fast local pointer updates.

### 9.2 Problem-Solving Mental Model

Write the invariant about membership and order before writing pointer code. For every operation, say which nodes must move and what must happen to their map entries.

### 9.3 Key Insight to Remember

The map finds the node, and the node itself knows both neighbors.

### 9.4 Common Mistakes and Pitfalls

A hit must change order even when it is a read. Removing only the list node creates a stale map hit. Evicting before checking for an existing key discards an entry unnecessarily.

### 9.5 Interviewer Expectations

Preserve capacity and synchronization between both structures across sequences of operations.

### 9.6 Pattern Transfer

A recency queue supports eviction based on last touch. Eviction based on frequency needs a different ordering key and can use recency as a tie-breaker within each frequency class.

### 9.7 Memory Hook

Look up by key, promote at the front, evict at the back.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**Constructor O(1); get O(1) average; put O(1) average amortized.** The pointer work is worst-case constant. Hash lookups depend on bucket dispersion. A put triggering a table resize can cost O(c), where c is capacity.

### 10.2 Space Complexity

**O(c) auxiliary.** Store at most c live mappings and list nodes plus two sentinels. **O(1) per get output.** A get returns a scalar. Constructor and put return no data.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | Constructor O(1); get O(1) average; put O(1) average amortized | The pointer work is worst-case constant. Hash lookups depend on bucket dispersion. A put triggering a table resize can cost O(c), where c is capacity. |
| Auxiliary Space | O(c) | Store at most c live mappings and list nodes plus two sentinels. |
| Output Space | O(1) per get | A get returns a scalar. Constructor and put return no data. |

## 11. Quick Revision Notes

- Pattern and state — a map to entries plus a sentinel-based doubly linked list.
- Invariant — the structures have identical members in recency order on the list.
- Boundary — update and get hits promote without increasing size.
- Pitfall — remove an evicted key from both structures.
- Time Constructor O(1); get O(1) average; put O(1) average amortized. Auxiliary space O(c).
- Look up by key, promote at the front, evict at the back.

## 12. References

- [LeetCode 146 — LRU Cache](https://leetcode.com/problems/lru-cache/description/)
- [Oracle Java 21 HashMap documentation](https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/util/HashMap.html)
