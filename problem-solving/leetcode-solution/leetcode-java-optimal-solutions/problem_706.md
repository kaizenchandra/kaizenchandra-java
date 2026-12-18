# LeetCode 706 — Design HashMap

## 1. Problem Statement

Implement a map supporting put, get, and remove without a built-in hash table. Put inserts or overwrites a key, get returns its current value or −1 if absent, and remove deletes it if present.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 706 |
| Difficulty | Easy |
| Primary Pattern | Data Structure Design |
| Supporting Patterns | Direct addressing, sentinel encoding |
| Data Structures | Primitive integer array |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/design-hashmap/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `put(1,1),put(2,2),get(1),get(3),put(2,1),get(2),remove(2),get(2)` | Returns `1,-1,1,-1` from the gets | Overwrite and remove apply to the same slot. |
| `put(0,0),get(0),remove(0),get(0)` | Returns `0,-1` | Zero is a legitimate stored value. |

### Constraints

- Keys and values each lie between zero and 1,000,000. At most 10,000 put, get, and remove calls occur.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

A finite numeric key domain can index storage directly. Encode values one higher so the default zero denotes absence.

### 2.2 Pattern Recognition

A small enough dense key universe allows deterministic lookup without hash computation or collision handling.

### 2.3 Optimal Strategy

Allocate one slot per key. Write value+1 on put, subtract one on get, and clear the slot on remove.

### 2.4 Why This Approach?

Every operation takes worst-case constant time after initialization. The tradeoff is allocating for the entire key range even when few keys are used.

## 3. Interview Explanation

I would use direct addressing because the key bound guarantees every key can be an array index. I allocate one integer slot for each possible key. I need to distinguish an absent key from a stored zero, so I encode every stored value as one larger than the actual value. An untouched slot is zero, and subtracting one from it produces the required minus one. A put overwrites the encoded value at that key, so updates need no additional bookkeeping. Remove resets the slot to zero and works even if the key was already absent. The full table costs linear space in the key universe and takes that much work to initialize. Once it exists, each method performs one deterministic indexed access.

## 4. Step-by-Step Algorithm

1. Construct an integer array covering keys zero through 1,000,000.
2. For put, store value+1 at the requested key.
3. For get, return slot−1. For remove, write zero.

## 5. Optimal Java Solution

```java
class MyHashMap {
    private final int[] entries = new int[1_000_001];

    public void put(int key, int value) {
        entries[key] = value + 1;
    }

    public int get(int key) {
        return entries[key] - 1;
    }

    public void remove(int key) {
        entries[key] = 0;
    }
}
```

### Code Explanation

Values plus one are bounded by 1,000,001. The encoding makes zero safe as a default sentinel without a separate presence array.

## 6. Detailed Dry Run

### 6.1 Input

`put(4,0), get(4), put(4,8), get(4), remove(4), get(4)`.

### 6.2 Initial State

Slot 4 starts at zero.

```mermaid
flowchart LR
    A["Absent: stored 0"] -->|"put value 0"| B["Present: stored 1"]
    B -->|"Overwrite with 8"| C["Present: stored 9"]
    C -->|"Remove"| A
```

### 6.3 Execution Trace

| Operation | Slot after operation | Return when applicable |
| --- | --- | --- |
| put(4,0) | 1 | — |
| get(4) | 1 | 0 |
| put(4,8) | 9 | — |
| get(4) | 9 | 8 |
| remove(4) | 0 | — |
| get(4) | 0 | −1 |

### 6.4 Final State and Output

The gets yield zero, eight, and minus one.

## 7. Correctness Reasoning

The invariant is that each slot is zero exactly when its key is absent, otherwise its value is encoded by offset one. Initialization, put, and removal preserve the invariant. Decoding by subtraction therefore returns exactly the specified answer.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Absent key | `get(27)` | −1 | Default slot. |
| Zero value | `put(0,0),get(0)` | 0 | Distinguish zero from absence. |
| Upper bounds | `put(1000000,1000000),get(1000000)` | 1,000,000 | Array includes last key. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

A bounded nonnegative key can itself be the lookup address.

### 9.2 Problem-Solving Mental Model

Choose how to represent presence independently of valid values without allocating a second table.

### 9.3 Key Insight to Remember

Adding one on writes frees the default zero for missing keys.

### 9.4 Common Mistakes and Pitfalls

Allocate U+1 slots and store zero as encoded one.

### 9.5 Interviewer Expectations

Describe direct addressing's fixed-domain memory cost and the worst-case operation bounds.

### 9.6 Pattern Transfer

Design HashSet (705) uses the same domain idea without associated values.

### 9.7 Memory Hook

Key indexes the slot, value plus one encodes presence.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**Constructor O(U), put/get/remove O(1) worst case.** Allocate U+1 default-zero slots for maximum key U=1,000,000. Each later operation indexes one slot.

### 10.2 Space Complexity

**O(U) auxiliary.** Store one encoded value per possible key. **O(1) per get output.** Return the current value or −1.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | Constructor O(U), put/get/remove O(1) worst case | Allocate U+1 default-zero slots for maximum key U=1,000,000. Each later operation indexes one slot. |
| Auxiliary Space | O(U) | Store one encoded value per possible key. |
| Output Space | O(1) per get | Return the current value or −1. |

## 11. Quick Revision Notes

- Pattern is direct addressing with an offset sentinel. Capacity is the entire allowed key universe.
- Time Constructor O(U), put/get/remove O(1) worst case. Auxiliary space O(U).
- Key indexes the slot, value plus one encodes presence.

## 12. References

- [LeetCode 706 — Design HashMap](https://leetcode.com/problems/design-hashmap/description/)
