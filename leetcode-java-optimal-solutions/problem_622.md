# LeetCode 622 — Design Circular Queue

## 1. Problem Statement

Implement a fixed-capacity FIFO circular queue with class `MyCircularQueue`. `enQueue(value)` adds at the rear unless full, and `deQueue()` removes the front unless empty. Each returns whether it succeeded. `Front()` and `Rear()` return their respective value, or −1 when empty. `isEmpty()` and `isFull()` report state. Do not use a built-in queue.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 622 |
| Difficulty | Medium |
| Primary Pattern | Data Structure Design |
| Supporting Patterns | Ring buffer; modular indexing |
| Data Structures | Fixed primitive array |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/design-circular-queue/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `k=2; enQueue(4),enQueue(7),enQueue(9),Rear()` | true,true,false,7 | Full insertion is rejected. |
| `k=1; Front(),deQueue(),enQueue(0),Front()` | −1,false,true,0 | A real zero differs from the empty sentinel. |

### Constraints

- `1 <= k <= 1000`, `0 <= value <= 1000`, and at most 3000 calls to the queue operations.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

Live entries occupy a contiguous logical range even when that range wraps in the backing array. Its first physical slot and length determine every other position.

### 2.2 Pattern Recognition

FIFO with fixed capacity needs reuse of slots freed by dequeues and constant-time access at both ends, which suggests a circular array.

### 2.3 Optimal Strategy

Keep head and size. A logical offset is mapped by `(head+offset)%capacity`. Insert at offset size and remove by advancing head by one modulo the capacity.

### 2.4 Why This Approach?

The count distinguishes full from empty while allowing all k slots to be used. Values are neither shifted nor cleared.

## 3. Interview Explanation

I’ll use a fixed array and interpret it as a ring. The head is the index of the next value to dequeue, and the size says how many positions from that head are live. To enqueue, I first check for full, then I write to head plus size modulo the capacity. That gives the slot directly after the current rear. To dequeue, I check for empty, advance the head around the ring, and decrement the count. I don’t need to wipe the slot because reads only use the live range. With the count, empty is size zero and full is size equal to capacity. Front and rear are direct lookups, so each operation is constant time.

## 4. Step-by-Step Algorithm

1. Allocate k slots and initialize head and size to zero.
2. On enqueue, reject full, otherwise write at logical offset size and then increase size.
3. On dequeue, reject empty, otherwise advance head with wraparound and decrease size.
4. For Front and Rear, reject empty with −1. Otherwise use offset zero or size−1.
5. Return whether size matches zero or the capacity for the corresponding state query.

## 5. Optimal Java Solution

```java
class MyCircularQueue {
    private final int[] elements;
    private int head;
    private int size;

    public MyCircularQueue(int k) {
        elements = new int[k];
    }

    public boolean enQueue(int value) {
        if (isFull()) {
            return false;
        }
        elements[(head + size) % elements.length] = value;
        size++;
        return true;
    }

    public boolean deQueue() {
        if (isEmpty()) {
            return false;
        }
        head = (head + 1) % elements.length;
        size--;
        return true;
    }

    public int Front() {
        return isEmpty() ? -1 : elements[head];
    }

    public int Rear() {
        return isEmpty() ? -1 : elements[(head + size - 1) % elements.length];
    }

    public boolean isEmpty() {
        return size == 0;
    }

    public boolean isFull() {
        return size == elements.length;
    }
}
```

### Code Explanation

Head can wrap independently of the live count. Old entries outside the live range cannot affect reads, and a capacity of one works without special indexing.

## 6. Detailed Dry Run

### 6.1 Input

`k=3; enQueue(4),enQueue(7),enQueue(9),deQueue(),enQueue(2),Front(),Rear()`.

### 6.2 Initial State

Head 0, size 0, three unused slots.

```mermaid
flowchart LR
    A["Slot 1: front 7"] --> B["Slot 2: 9"] --> C["Slot 0: rear 2"]
```

### 6.3 Execution Trace

| Action | Head | Size | Physical array | Return |
| --- | --- | --- | --- | --- |
| enQueue(4) | 0 | 1 | [4,0,0] | true |
| enQueue(7) | 0 | 2 | [4,7,0] | true |
| enQueue(9) | 0 | 3 | [4,7,9] | true |
| deQueue() | 1 | 2 | [4,7,9] | true |
| enQueue(2) | 1 | 3 | [2,7,9] | true |
| Front(), Rear() | 1 | 3 | [2,7,9] | 7,2 |

### 6.4 Final State and Output

The logical order is `[7,9,2]`. The newest entry reused slot zero.

## 7. Correctness Reasoning

The logical element at offset i is stored at `(head+i)%k` for every `0 <= i < size`. Initially that set is empty. Appending at logical offset size extends the sequence without overwriting an occupied slot when not full. Advancing head on removal shifts the logical offsets by one and preserves the order of all remaining elements. The size invariant also guarantees that empty and full checks, front, and rear use the required contracts.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Empty read | `k=2; Rear()` | −1 | No live slots. |
| Full insertion | `k=1; enQueue(2), enQueue(3)` | true,false | Does not overwrite. |
| Wraparound | `k=2; enQueue(1), enQueue(2), deQueue(), enQueue(3)` | Logical order [2,3] | Reuses the old head slot. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Fixed capacity and FIFO ordering require recycling freed head slots at the rear.

### 9.2 Problem-Solving Mental Model

Describe the queue in logical offsets and derive their physical indices modulo k.

### 9.3 Key Insight to Remember

The occupied range can wrap in memory without changing its logical order.

### 9.4 Common Mistakes and Pitfalls

Head equality with the next write slot can mean empty or full. Reading rear with size zero computes an invalid logical offset.

### 9.5 Interviewer Expectations

Demonstrate wraparound, exact full capacity, and capacity-one behavior.

### 9.6 Pattern Transfer

LeetCode 239 — Sliding Window Maximum also uses a bounded circular buffer, with additional removal from the rear.

### 9.7 Memory Hook

Head plus logical offset wraps around the array.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**O(k) constructor, O(1) worst case per operation.** Allocate k initialized slots, then use a bounded number of index operations for every call.

### 10.2 Space Complexity

**O(k) auxiliary.** Store exactly k backing slots and two counters. **O(1) per operation output.** Each query or update returns a scalar.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | O(k) constructor, O(1) worst case per operation | Allocate k initialized slots, then use a bounded number of index operations for every call. |
| Auxiliary Space | O(k) | Store exactly k backing slots and two counters. |
| Output Space | O(1) per operation | Each query or update returns a scalar. |

## 11. Quick Revision Notes

- Pattern and state — head and live count in a ring.
- Invariant — the kth live item is at head+k modulo capacity.
- Boundary — front and rear of an empty queue return −1.
- Pitfall — reject full writes before choosing a slot.
- Time O(k) constructor, O(1) worst case per operation. Auxiliary space O(k).
- Head plus logical offset wraps around the array.

## 12. References

- [LeetCode 622 — Design Circular Queue](https://leetcode.com/problems/design-circular-queue/description/)
