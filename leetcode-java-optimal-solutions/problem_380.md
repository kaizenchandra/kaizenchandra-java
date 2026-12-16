# LeetCode 380 — Insert Delete GetRandom O(1)

## 1. Problem Statement

Implement a mutable `RandomizedSet`. Its constructor creates an empty set. `insert(val)` inserts a missing value and returns true exactly when it was added. `remove(val)` removes a present value and returns true exactly when it was found. `getRandom()` must return each currently stored value with equal probability. Each operation is required to take average constant time.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 380 |
| Difficulty | Medium |
| Primary Pattern | Data Structure Design |
| Supporting Patterns | Hashing; dense array; randomized algorithms |
| Data Structures | HashMap and growable primitive array |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/insert-delete-getrandom-o1/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `insert(1), remove(2), insert(2), getRandom(), remove(1), insert(2), getRandom()` | `true,false,true,1 or 2,true,false,2` | Both values are equally likely at the first pick, and only 2 remains at the last. |

### Constraints

- Values are signed 32-bit integers.
- At most 200,000 calls are made to insert, remove, and getRandom. Every getRandom call has at least one live value.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

An array gives one equally likely slot per value, and a map gives direct access to a value's slot. To delete without shifting, move the last live array value into the hole.

### 2.2 Pattern Recognition

The operations require lookup by value and random access by dense rank. Two representations connected by indices give both, and removing order constraints permits swap-removal.

### 2.3 Optimal Strategy

Keep live values in slots 0 through size−1 and store each value's slot in the map. Append on insertion. On deletion, shrink the live prefix and repair the moved last value's index if a hole remains.

### 2.4 Why This Approach?

A removal changes at most one other value's slot. Picking a uniform bounded integer over the live prefix makes all elements equally likely, regardless of how deletions rearrange them.

## 3. Interview Explanation

I'll keep the values in a dense array for random access and in a hash map from each value to its array index. To insert, I first check the map, then append to the live array and save the index. The interesting operation is removing an item from the middle. Rather than shifting the following values, I move the last live value into that hole and update its map entry. Then I shorten the live array and remove the deleted value from the map. If the deleted value was already the last one, I don't need to move anything. To get a random value, I draw a uniform index below the live size. Every element has exactly one slot, giving equal probability and average constant-time operations.

## 4. Step-by-Step Algorithm

1. Initialize an empty map, an array with a small starting capacity, and size zero.
2. On insert, return false if the value is already present. Grow the array geometrically if full, then write the value at size, store the index, and advance size.
3. On remove, remove the map entry and return false if it does not exist. Decrease size and, if the deleted slot differs from the old last slot, move that last value and update its map index.
4. On getRandom, draw a bounded integer below size and return the value at that live index.

## 5. Optimal Java Solution

```java
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;

class RandomizedSet {
    private final Map<Integer, Integer> indexByValue = new HashMap<>();
    private int[] values = new int[4];
    private int size;

    public RandomizedSet() {
    }

    public boolean insert(int val) {
        if (indexByValue.containsKey(val)) {
            return false;
        }
        if (size == values.length) {
            values = Arrays.copyOf(values, values.length * 2);
        }
        values[size] = val;
        indexByValue.put(val, size);
        size++;
        return true;
    }

    public boolean remove(int val) {
        Integer index = indexByValue.remove(val);
        if (index == null) {
            return false;
        }
        int last = values[--size];
        if (index != size) {
            values[index] = last;
            indexByValue.put(last, index);
        }
        return true;
    }

    public int getRandom() {
        return values[ThreadLocalRandom.current().nextInt(size)];
    }
}
```

### Code Explanation

The backing array may keep stale values beyond size, but they cannot be sampled. `index != size` after decrementing size distinguishes middle deletion from deleting the last live slot.

## 6. Detailed Dry Run

### 6.1 Input

`insert(4), insert(-2), insert(7), remove(-2), getRandom(), remove(7), getRandom()`.

### 6.2 Initial State

Live prefix and map empty.

### 6.3 Execution Trace

| Operation | Live prefix after | Index map after | Returned result |
| --- | --- | --- | --- |
| insert(4) | `[4]` | `{4:0}` | true |
| insert(-2) | `[4,-2]` | `{4:0,-2:1}` | true |
| insert(7) | `[4,-2,7]` | `{4:0,-2:1,7:2}` | true |
| remove(-2) | `[4,7]` | `{4:0,7:1}` | true |
| getRandom() | `[4,7]` | unchanged | 4 or 7, each with probability 1/2 |
| remove(7) | `[4]` | `{4:0}` | true |
| getRandom() | `[4]` | unchanged | 4 |

### 6.4 Final State and Output

After the sequence, only 4 is stored. A draw never samples a removed value.

## 7. Correctness Reasoning

The invariant pairs each distinct live value with exactly one array slot below size, and the map records precisely those pairs. Inserting an absent value appends one new pair. Deleting the final slot requires only removing its map entry. Deleting another slot moves the final value into the hole and updates its index, restoring the invariant in the shortened prefix. The draw chooses uniformly among live indices, so every stored value has probability `1/size`.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Duplicate insert | `insert(0), insert(0)` | true, false | No extra array copy. |
| Missing delete | `remove(-1)` on empty | false | Size stays zero. |
| One random option | `insert(Integer.MIN_VALUE), getRandom()` | true, minimum int | Sentinel-free storage. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Fast random choice requires dense slots, but fast deletion by value also requires a direct locator.

### 9.2 Problem-Solving Mental Model

Maintain a bijection between live values and indices, and repair only the pair disturbed by a removal.

### 9.3 Key Insight to Remember

Moving the last value fills a hole without needing to preserve order.

### 9.4 Common Mistakes and Pitfalls

Failing to update the moved value's map entry breaks its next removal. Drawing from array capacity can return stale values.

### 9.5 Interviewer Expectations

Explain the dense-prefix invariant, last-element deletion, amortized growth, and equal probabilities.

### 9.6 Pattern Transfer

LeetCode 528 — Random Pick with Weight also maps a bounded uniform draw to output outcomes, with multiple tickets per outcome for an unequal distribution.

### 9.7 Memory Hook

Find it by map, fill its hole with the tail.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**Insert expected amortized O(1); remove expected O(1); getRandom expected O(1).** Lookup and updates assume good hash dispersion, and growth is amortized. A growing insertion can copy O(P) entries for peak size P. Bounded randomness may resample.

### 10.2 Space Complexity

**O(P) auxiliary.** The array and map retain capacity for the peak number of simultaneous elements, with O(1) temporary state apart from growth copying. **O(1) per operation output.** Return either a boolean or one sampled value.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | Insert expected amortized O(1); remove expected O(1); getRandom expected O(1) | Lookup and updates assume good hash dispersion, and growth is amortized. A growing insertion can copy O(P) entries for peak size P. Bounded randomness may resample. |
| Auxiliary Space | O(P) | The array and map retain capacity for the peak number of simultaneous elements, with O(1) temporary state apart from growth copying. |
| Output Space | O(1) per operation | Return either a boolean or one sampled value. |

## 11. Quick Revision Notes

- Pattern and state — value-to-slot map and dense array.
- Invariant — exactly one slot per live element.
- Boundary — deleting the last element moves nothing.
- Pitfall — sample below live size, never across unused capacity.
- Time Insert expected amortized O(1); remove expected O(1); getRandom expected O(1). Auxiliary space O(P).
- Find it by map, fill its hole with the tail.

## 12. References

- [LeetCode 380 — Insert Delete GetRandom O(1)](https://leetcode.com/problems/insert-delete-getrandom-o1/description/)
- [Oracle Java 21 HashMap documentation](https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/util/HashMap.html)
- [Oracle Java 21 Arrays documentation](https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/util/Arrays.html)
- [Oracle Java 21 ThreadLocalRandom](https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/util/concurrent/ThreadLocalRandom.html)
