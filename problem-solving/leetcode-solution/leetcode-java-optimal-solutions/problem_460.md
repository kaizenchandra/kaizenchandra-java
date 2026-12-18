# LeetCode 460 — LFU Cache

## 1. Problem Statement

Implement `LFUCache(int capacity)`, `int get(int key)`, and `void put(int key, int value)`. A missing get returns −1. Accessing a present key by get or updating it by put increments its frequency. A new key starts at frequency one. When a new insertion requires eviction, remove the least frequently used key, breaking frequency ties by least recent use. Both operations must run in average constant time.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 460 |
| Difficulty | Hard |
| Primary Pattern | Data Structure Design |
| Supporting Patterns | Hashing, frequency buckets, LRU tie-break |
| Data Structures | HashMap and LinkedHashSet |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/lfu-cache/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `capacity=2; put(1,1), put(2,2), get(1), put(3,3), get(2)` | get results `1,-1` | Key 2 is evicted despite being inserted more recently. |
| `capacity=2; put(1,1), put(2,2), put(3,3), get(1), get(2)` | get results `-1,2` | Equal-frequency keys evict the older one. |

### Constraints

- `1 ≤ capacity ≤ 10,000`; keys are from 0 through 100,000 and values from 0 through 10⁹.
- At most 200,000 calls to get and put combined.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

Eviction asks for two keys of ordering information: smallest frequency and oldest access within that frequency. Store those dimensions separately.

### 2.2 Pattern Recognition

Fast lookup plus frequent promotions make a single priority queue too expensive. A hash map finds the entry, and a linked insertion-order set per frequency gives the oldest member.

### 2.3 Optimal Strategy

Index entries by key and group them by frequency. Maintain a minimum-frequency field. On access, remove the entry from its old group and add it to the end of the next group. When full, evict the first entry of the minimum group, then insert the new key at frequency one.

### 2.4 Why This Approach?

Each access uses only a constant number of expected constant-time lookups and updates. When the smallest bucket empties during promotion, the promoted entry proves the next minimum is exactly one higher.

## 3. Interview Explanation

I would keep one map from keys to cache entries and another map from frequencies to insertion-ordered sets. Each set orders entries by when they last reached that frequency, which is their most recent access because every successful access increments frequency. A get hit or put update moves its entry from the old set to the end of the next set. I track the minimum frequency explicitly. When a promotion empties that minimum bucket, the entry we just moved becomes part of the next frequency, so the minimum advances by one. A new insertion evicts the first entry of the minimum bucket if needed, then enters frequency one and resets the minimum. The maps and linked sets give expected amortized constant time and O(capacity) storage.

## 4. Step-by-Step Algorithm

1. On get, return −1 on a miss, otherwise promote the entry and return its value.
2. On put of an existing key, update its value and promote it.
3. On a new put into a full cache, evict the oldest entry in the minimum bucket and remove any empty bucket.
4. Insert the new entry at frequency one and set the minimum to one.
5. To promote, remove from the original frequency, update the minimum if that bucket became empty, and append to the next bucket.

## 5. Optimal Java Solution

```java
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.Map;

class LFUCache {
    private static class Entry {
        final int key;
        int value;
        int frequency = 1;

        Entry(int key, int value) {
            this.key = key;
            this.value = value;
        }
    }

    private final int capacity;
    private final Map<Integer, Entry> entries = new HashMap<>();
    private final Map<Integer, LinkedHashSet<Entry>> buckets = new HashMap<>();
    private int minimum;

    public LFUCache(int capacity) {
        this.capacity = capacity;
    }

    public int get(int key) {
        Entry entry = entries.get(key);
        if (entry == null) {
            return -1;
        }
        promote(entry);
        return entry.value;
    }

    public void put(int key, int value) {
        Entry existing = entries.get(key);
        if (existing != null) {
            existing.value = value;
            promote(existing);
            return;
        }

        if (entries.size() == capacity) {
            LinkedHashSet<Entry> least = buckets.get(minimum);
            Entry victim = least.iterator().next();
            least.remove(victim);
            entries.remove(victim.key);
            if (least.isEmpty()) {
                buckets.remove(minimum);
            }
        }

        Entry entry = new Entry(key, value);
        entries.put(key, entry);
        buckets.computeIfAbsent(1, unused -> new LinkedHashSet<>()).add(entry);
        minimum = 1;
    }

    private void promote(Entry entry) {
        int oldFrequency = entry.frequency;
        LinkedHashSet<Entry> oldBucket = buckets.get(oldFrequency);
        oldBucket.remove(entry);
        if (oldBucket.isEmpty()) {
            buckets.remove(oldFrequency);
            if (minimum == oldFrequency) {
                minimum++;
            }
        }
        entry.frequency++;
        buckets.computeIfAbsent(entry.frequency, unused -> new LinkedHashSet<>()).add(entry);
    }
}
```

### Code Explanation

`Entry` uses reference identity in its linked set, so mutating its frequency after removal does not affect hashing. Iterating the first item of an insertion-ordered set identifies its LRU member. Bucket cleanup keeps the number of resident groups proportional to capacity.

## 6. Detailed Dry Run

### 6.1 Input

Capacity 2, then `put(1,10), put(2,20), get(1), put(3,30), get(3), put(4,40), get(1)`.

### 6.2 Initial State

Both maps empty. The minimum field has no active bucket yet.

```mermaid
flowchart LR
    A["Key map finds entry 1"] --> B["Promote 1 from f1 to f2"]
    B --> C["Low bucket f1 holds 2"]
    C --> D["New key evicts 2 and enters f1"]
```

### 6.3 Execution Trace

| Call | Buckets oldest first | Minimum | Output or eviction |
| --- | --- | --- | --- |
| put(1,10) | f1:[1] | 1 | — |
| put(2,20) | f1:[1,2] | 1 | — |
| get(1) | f1:[2], f2:[1] | 1 | 10 |
| put(3,30) | f1:[3], f2:[1] | 1 | Evict 2 |
| get(3) | f2:[1,3] | 2 | 30 |
| put(4,40) | f1:[4], f2:[3] | 1 | Evict 1 by recency |
| get(1) | f1:[4], f2:[3] | 1 | −1 |

### 6.4 Final State and Output

The get values are 10, 30 and −1, with keys 3 and 4 remaining.

## 7. Correctness Reasoning

Every resident key is found in the key map and in exactly one bucket matching its frequency. A successful access moves it to a new bucket as the most recent member. Therefore each bucket preserves ascending last-access order. When promotion empties the minimum bucket, lower groups are absent and the promoted member guarantees the immediate successor frequency exists. New insertion always creates frequency one. Consequently eviction using the oldest member of the minimum nonempty bucket implements both required priorities.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Capacity one | put(0,1), get(0), put(1,2), get(0) | get results 1,−1 | Evicts even a frequently used sole key. |
| Update is use | put(1,7), put(2,8), put(1,9), put(3,10), get(1) with capacity 2 | 9 | Update promotes 1 and preserves new value. |
| Tie and miss | Dry-run sequence | 10,30,−1 | Miss changes no order. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Find the minimum frequency and apply LRU only within that frequency.

### 9.2 Problem-Solving Mental Model

Keep direct key lookup, frequency membership, and oldest-member access synchronized.

### 9.3 Key Insight to Remember

A departing last member of the minimum bucket promotes into exactly the new minimum frequency.

### 9.4 Common Mistakes and Pitfalls

Promote on existing-key puts, leave misses untouched, and remove empty groups.

### 9.5 Interviewer Expectations

Explain recency ordering within each frequency and operation-level expected bounds.

### 9.6 Pattern Transfer

LRU Cache (146) implements the recency ordering that LFU uses as its tie-break.

### 9.7 Memory Hook

Evict the oldest member of the lowest-frequency bucket.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**Constructor O(1), get/put expected amortized O(1).** Each operation makes a constant number of hash-table and linked-set operations, assuming well-distributed hashing. Hash-table growth may make one operation linear in capacity C.

### 10.2 Space Complexity

**O(C) auxiliary.** Store at most C cache entries and C nonempty frequency groups. **O(1) per get output.** Return a value or −1.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | Constructor O(1), get/put expected amortized O(1) | Each operation makes a constant number of hash-table and linked-set operations, assuming well-distributed hashing. Hash-table growth may make one operation linear in capacity C. |
| Auxiliary Space | O(C) | Store at most C cache entries and C nonempty frequency groups. |
| Output Space | O(1) per get | Return a value or −1. |

## 11. Quick Revision Notes

- Pattern is two hash indexes plus linked-order frequency buckets.
- New keys reset the minimum to one. Hits and updates promote.
- Time Constructor O(1), get/put expected amortized O(1). Auxiliary space O(C).
- Evict the oldest member of the lowest-frequency bucket.

## 12. References

- [LeetCode 460 — LFU Cache](https://leetcode.com/problems/lfu-cache/description/)
