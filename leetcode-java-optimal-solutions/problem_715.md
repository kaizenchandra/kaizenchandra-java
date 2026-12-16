# LeetCode 715 — Range Module

## 1. Problem Statement

Implement RangeModule to track coverage on the real number line using intervals [left,right). The constructor starts empty. addRange tracks every real number in the interval, removeRange clears coverage there, and queryRange returns true exactly when the entire requested interval is tracked. Operations share the state of the same object.

### Problem Information

| Attribute | Details |
| --- | --- |
| LeetCode Number | 715 |
| Difficulty | Hard |
| Primary Pattern | Segment Tree |
| Supporting Patterns | Lazy range assignment, data structure design |
| Data Structures | Sparse binary interval tree |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/range-module/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| add [10,20), remove [14,16), query [10,14), [13,15), [16,17) | true, false, true | Removal leaves two tracked subranges and excludes 16 from the removed interval. |
| add [2,4), add [4,7), query [2,7) | true | Touching half-open tracked ranges cover their union. |

### Constraints

- Each operation has 1 ≤ left < right ≤ 1,000,000,000.
- At most 10,000 calls are made to addRange, removeRange, and queryRange in total. The coordinate range calls for sparse allocation.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

Since all boundaries are integers, any unit span is uniformly tracked or untracked. A binary partition of the whole domain can treat a fully covered or fully empty subrange as one value and split it only for a partial update.

### 2.2 Pattern Recognition

The operations overwrite entire ranges and ask an all-covered predicate. Integer endpoints and a large coordinate span suggest a sparse segment tree with uniform-state compression.

### 2.3 Optimal Strategy

Represent all-empty and all-full nodes with shared sentinels. An update recursively descends only after a partially covered segment must change. It returns the assigned sentinel for a complete cover, otherwise updates intersecting children and merges equal uniform children. A query returns a uniform node's truth value, rejects a fully queried mixed node, and otherwise combines the intersecting child results.

### 2.4 Why This Approach?

A large overwrite can replace a whole subtree through one reference update. The two query or update boundaries limit the number of partially intersected intervals at every depth.

## 3. Interview Explanation

I would model each unit span as a binary tracked state because every operation has integer endpoints. I can place those spans in a segment tree over the full coordinate range without building it eagerly. An empty or full node is a shared marker, and only a mixed segment has children. When an update covers an entire segment, I replace its reference with the appropriate marker. For a partial overlap I update the intersecting children and collapse them if both become the same uniform state. For a query I can answer immediately at a uniform node, and otherwise check the relevant children. Only the two endpoints can force partially intersected intervals at a given depth. That keeps each operation logarithmic in the coordinate bound.

## 4. Step-by-Step Algorithm

1. Initialize the root to the empty sentinel over [1,1000000000).
2. On add or remove, choose the corresponding uniform target marker and call the recursive assignment.
3. Return the target when the entire segment is assigned or when its state is already the target. Otherwise obtain the effective left and right states and recurse into intersecting children.
4. Return one uniform marker when both children have that same marker, or save a mixed node containing both states.
5. For query, answer directly on a uniform node, reject a fully queried mixed node, or recursively require coverage in every intersecting child.

## 5. Optimal Java Solution

```java
class RangeModule {
    private static final int LIMIT = 1_000_000_000;
    private static final Node EMPTY = new Node(null, null);
    private static final Node FULL = new Node(null, null);

    private record Node(Node left, Node right) {}

    private Node root;

    public RangeModule() {
        root = EMPTY;
    }

    public void addRange(int left, int right) {
        root = assign(root, 1, LIMIT, left, right, FULL);
    }

    public boolean queryRange(int left, int right) {
        return covered(root, 1, LIMIT, left, right);
    }

    public void removeRange(int left, int right) {
        root = assign(root, 1, LIMIT, left, right, EMPTY);
    }

    private Node assign(Node node, int lo, int hi, int left, int right, Node target) {
        if (node == target || (left <= lo && hi <= right)) {
            return target;
        }
        int mid = lo + (hi - lo) / 2;
        boolean uniform = node == EMPTY || node == FULL;
        Node first = uniform ? node : node.left();
        Node second = uniform ? node : node.right();
        if (left < mid) {
            first = assign(first, lo, mid, left, right, target);
        }
        if (right > mid) {
            second = assign(second, mid, hi, left, right, target);
        }
        if (first == second && (first == EMPTY || first == FULL)) {
            return first;
        }
        return new Node(first, second);
    }

    private boolean covered(Node node, int lo, int hi, int left, int right) {
        if (node == FULL) {
            return true;
        }
        if (node == EMPTY || (left <= lo && hi <= right)) {
            return false;
        }
        int mid = lo + (hi - lo) / 2;
        return (left >= mid || covered(node.left(), lo, mid, left, right))
                && (right <= mid || covered(node.right(), mid, hi, left, right));
    }
}
```

### Code Explanation

Node identity distinguishes the two sentinel nodes from mixed nodes. The update never mutates the shared markers. At a mixed query node, child overlap is determined by queryLeft < mid and queryRight > mid, preserving half-open bounds.

## 6. Detailed Dry Run

### 6.1 Input

Operations are addRange(10,20), removeRange(14,16), and queries (10,14), (13,15), (16,17).

### 6.2 Initial State

The root is EMPTY. No partition children have been allocated.

```mermaid
flowchart TD
    R["Coverage after remove [14,16)"]
    R --> A["[10,14) tracked"]
    R --> B["[14,16) empty"]
    R --> C["[16,20) tracked"]
```

### 6.3 Execution Trace

| Operation | Relevant unit or segment states checked | Coverage represented after operation | Result |
| --- | --- | --- | --- |
| addRange(10,20) | Assign intersecting pieces within [10,20) to FULL | [10,20) | void |
| removeRange(14,16) | Clear unit spans [14,15) and [15,16) | [10,14) and [16,20) | void |
| queryRange(10,14) | Every intersecting piece is FULL | [10,14) and [16,20) | true |
| queryRange(13,15) | [13,14) is tracked and [14,15) is EMPTY | [10,14) and [16,20) | false |
| queryRange(16,17) | [16,17) is tracked | [10,14) and [16,20) | true |

### 6.4 Final State and Output

The queries return true, false, and true, and leave the state unchanged.

## 7. Correctness Reasoning

For each tree segment, a uniform marker represents exactly one coverage state across that segment; a mixed node represents the concatenation of its two children and includes a gap. The constructor satisfies the invariant. A complete update applies the intended state to all of its segment; a partial update changes precisely the overlapping subsegments by induction on segment length. Collapsing equal uniform children preserves the represented set. At a uniform query node every queried point shares the marker state. A queried mixed node covering its entire segment must contain a gap. Otherwise coverage of the query intersection holds exactly when it holds in both nonempty child intersections. These rules prove all operations preserve or correctly read the coverage.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Empty module | query [1,2) | false | Initial state. |
| Touching add | add [2,4), add [4,7), query [2,7) | true | No gap at endpoint. |
| Boundary remove | add [1,5), remove [5,6), query [1,5) | true | Half-open ranges are disjoint. |
| Clear all | add [1,1000000000), remove the same, query [999999999,1000000000) | false | Root compression and extreme endpoints. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Look for repeated range overwrite, exact coverage queries, and sparse updates over a huge domain.

### 9.2 Problem-Solving Mental Model

Think in integer-bounded unit spans, then ask which segments can be represented as one lazy marker.

### 9.3 Key Insight to Remember

An interval fully assigned to one state can discard its old child structure.

### 9.4 Common Mistakes and Pitfalls

Use strict overlap tests at mid for half-open ranges. Never treat a mixed node as covered in its entirety.

### 9.5 Interviewer Expectations

Define the coverage invariant, explain marker propagation and merge, and analyze operations individually including old-subtree reclamation amortized over allocations.

### 9.6 Pattern Transfer

A sparse lazy segment tree also supports other overwrite operations on large discrete domains when uniform segments can summarize their children.

### 9.7 Memory Hook

Assign whole segments and split only at boundaries.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**O(log U) worst case per update or query.** For U=999999999 unit spans, the two endpoints touch at most two partial intervals per depth. Complete subranges are assigned via shared state or queried at a uniform node.

### 10.2 Space Complexity

**O(min(U, a log U)) retained nodes and O(log U) stack auxiliary.** a is the number of update calls. Each update can allocate O(log U) mixed nodes, and the current tree is bounded by the full binary partition. **O(1) per operation output.** Each query returns one boolean and updates return void.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
| --- | --- | --- |
| Time Complexity | O(log U) worst case per update or query | For U=999999999 unit spans, the two endpoints touch at most two partial intervals per depth. Complete subranges are assigned via shared state or queried at a uniform node. |
| Auxiliary Space | O(min(U, a log U)) retained nodes and O(log U) stack | a is the number of update calls. Each update can allocate O(log U) mixed nodes, and the current tree is bounded by the full binary partition. |
| Output Space | O(1) per operation | Each query returns one boolean and updates return void. |

## 11. Quick Revision Notes

- Pattern: sparse segment tree with shared FULL and EMPTY markers.
- Queries neither allocate nodes nor update coverage.
- At most two partial intersections occur per tree depth.
- O(log U) worst case per update or query time, O(min(U, a log U)) retained nodes and O(log U) stack auxiliary space.
- Assign whole segments and split only at boundaries.

## 12. References

- [LeetCode 715 — Range Module](https://leetcode.com/problems/range-module/description/)
