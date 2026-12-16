# LeetCode 703 — Kth Largest Element in a Stream

## 1. Problem Statement

Implement `KthLargest(int k, int[] nums)` and `int add(int val)`. Each add appends one score to the conceptual stream and returns its kth largest value, counting duplicate occurrences separately. The initial array remains unchanged.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 703 |
| Difficulty | Easy |
| Primary Pattern | Heap and Priority Queue |
| Supporting Patterns | Streaming order statistics |
| Data Structures | Primitive min-heap of at most k scores |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/kth-largest-element-in-a-stream/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `k=3, nums=[4,5,8,2], add=[3,5,10,9,4]` | `[4,5,5,8,8]` | The third largest updates as better scores arrive. |
| `k=1, nums=[], add=[-5,-7,2]` | `[-5,-5,2]` | The first largest is the running maximum. |

### Constraints

- `0 ≤ nums.length ≤ 10,000`, `1 ≤ k ≤ nums.length+1`. Scores lie from −10,000 through 10,000.
- At most 10,000 add calls occur. There are at least k values after each add.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

If you retain the k largest observations, their smallest member is the kth largest overall.

### 2.2 Pattern Recognition

An online fixed-rank problem calls for keeping a bounded set of candidates. A min-heap supplies the cutoff for a top-k set.

### 2.3 Optimal Strategy

Heapify up to k initial scores, then absorb any remaining scores. While under capacity insert by sift-up. At capacity, ignore scores no greater than the root and replace that root for a larger score, restoring order by sift-down.

### 2.4 Why This Approach?

Discarded values can never enter the top k after the cutoff rises. A primitive heap avoids boxing and bounds persistent storage by k.

## 3. Interview Explanation

I would keep a min-heap containing the largest k scores seen so far. The root is the smallest score in that set, so it is the kth largest overall. I build the initial heap from the first k available scores, then feed any remaining scores through the same update rule. If the heap is not full, I insert the score. Once it is full, a score no greater than the root cannot improve the top k, and a larger score replaces the root. A sift-down restores the heap after replacement. The problem ensures the kth largest exists by the time add returns. The heap keeps only k integers, and each add takes at most logarithmic time, with constant-time rejection below the cutoff.

## 4. Step-by-Step Algorithm

1. Allocate a length-k heap, copy the available first k scores, and heapify bottom up.
2. Offer any remaining initial scores using the streaming update logic.
3. On add, append and sift up if the heap has space. Otherwise replace and sift down only when the new value exceeds the root.
4. Return the root from add.

## 5. Optimal Java Solution

```java
class KthLargest {
    private final int[] heap;
    private int size;

    public KthLargest(int k, int[] nums) {
        heap = new int[k];
        size = Math.min(k, nums.length);
        System.arraycopy(nums, 0, heap, 0, size);
        for (int parent = size / 2 - 1; parent >= 0; parent--) {
            siftDown(parent);
        }
        for (int i = size; i < nums.length; i++) {
            offer(nums[i]);
        }
    }

    public int add(int val) {
        offer(val);
        return heap[0];
    }

    private void offer(int value) {
        if (size < heap.length) {
            int child = size++;
            while (child > 0) {
                int parent = (child - 1) / 2;
                if (heap[parent] <= value) {
                    break;
                }
                heap[child] = heap[parent];
                child = parent;
            }
            heap[child] = value;
        } else if (value > heap[0]) {
            heap[0] = value;
            siftDown(0);
        }
    }

    private void siftDown(int parent) {
        int value = heap[parent];
        while (parent < size / 2) {
            int child = 2 * parent + 1;
            if (child + 1 < size && heap[child + 1] < heap[child]) {
                child++;
            }
            if (heap[child] >= value) {
                break;
            }
            heap[parent] = heap[child];
            parent = child;
        }
        heap[parent] = value;
    }
}
```

### Code Explanation

The heap stores occurrences, so values tied at the cutoff need no extra entry when the heap is already full. `size / 2` is the index of the first leaf in a zero-based binary heap.

## 6. Detailed Dry Run

### 6.1 Input

`k=3, nums=[4,5,8,2]`, then `add=[3,5,10,9,4]`.

### 6.2 Initial State

Heapify [4,5,8]. The initial score 2 is rejected.

```mermaid
flowchart LR
    A["Heap [5,5,8], root 5"] -->|"Observe 10"| B["Replace a minimum"]
    B --> C["Heap [5,10,8], root 5"]
```

### 6.3 Execution Trace

| New score | Action | Heap array afterward | Returned root |
| --- | --- | --- | --- |
| 3 | Reject | [4,5,8] | 4 |
| 5 | Replace root | [5,5,8] | 5 |
| 10 | Replace and sift | [5,10,8] | 5 |
| 9 | Replace and sift | [8,10,9] | 8 |
| 4 | Reject | [8,10,9] | 8 |

### 6.4 Final State and Output

Return the sequence `[4,5,5,8,8]`.

## 7. Correctness Reasoning

Before capacity, all observed scores are retained. Once full, any new score at or below the smallest retained one can be omitted without changing the multiset of k greatest values. A greater score enters that multiset and displaces exactly one minimum. Heap restoration preserves the same retained values and puts their minimum at the root, which is the desired rank.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Empty initial input | `k=1, nums=[], add(0)` | `0` | First insertion fills heap. |
| Initially underfull | `k=3, nums=[4,4], add(2)` | `2` | First add creates rank k. |
| Duplicate cutoff | `k=2, nums=[5,5], add(5)` | `5` | Rejection of equal score preserves rank. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

An unbounded stream with fixed top-k queries only needs k retained elements.

### 9.2 Problem-Solving Mental Model

Track the weakest value among currently selected candidates.

### 9.3 Key Insight to Remember

The minimum of the top-k set is the rank boundary for all future additions.

### 9.4 Common Mistakes and Pitfalls

Use a min-heap, count duplicates as separate scores, and handle a temporarily underfilled constructor heap.

### 9.5 Interviewer Expectations

Explain heap initialization, operation-level complexity, and why discards cannot later become necessary.

### 9.6 Pattern Transfer

Kth Largest Element in an Array (215) is the one-shot order statistic version of this streaming problem.

### 9.7 Memory Hook

Keep the top k and read the smallest kept score.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**Constructor O(1+p+(n−p) log(k+1)), add O(log(k+1)) worst case.** n initial scores and p=min(n,k). Bottom-up heap construction costs O(p). A replacement or insertion costs logarithmic time and a rejected score costs O(1).

### 10.2 Space Complexity

**O(k) auxiliary.** One primitive buffer retains the largest k occurrences seen so far. **O(1) per add output.** Return the heap minimum once the kth largest exists.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | Constructor O(1+p+(n−p) log(k+1)), add O(log(k+1)) worst case | n initial scores and p=min(n,k). Bottom-up heap construction costs O(p). A replacement or insertion costs logarithmic time and a rejected score costs O(1). |
| Auxiliary Space | O(k) | One primitive buffer retains the largest k occurrences seen so far. |
| Output Space | O(1) per add | Return the heap minimum once the kth largest exists. |

## 11. Quick Revision Notes

- Pattern is a bounded min-heap.
- Only scores above a filled heap's root can change the answer.
- Time Constructor O(1+p+(n−p) log(k+1)), add O(log(k+1)) worst case. Auxiliary space O(k).
- Keep the top k and read the smallest kept score.

## 12. References

- [LeetCode 703 — Kth Largest Element in a Stream](https://leetcode.com/problems/kth-largest-element-in-a-stream/description/)
