# LeetCode 341 — Flatten Nested List Iterator

## 1. Problem Statement

Implement NestedIterator for a list whose elements are integers or nested lists. The constructor takes the outer list, hasNext reports whether a remaining integer exists, and next returns the next integer in left-to-right flattening order. Empty nested lists contribute no entries. The input is unchanged.

### Problem Information

| Attribute | Details |
| --- | --- |
| LeetCode Number | 341 |
| Difficulty | Medium |
| Primary Pattern | Depth-First Search |
| Supporting Patterns | Lazy iterator, data structure design |
| Data Structures | Stack of list iterators and one cached integer |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/flatten-nested-list-iterator/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| [[1,1],2,[1,1]] | [1,1,2,1,1] | Finish each nested list before continuing its parent. |
| [[],[1,[2]],3] | [1,2,3] | Empty lists are skipped and depth does not affect order. |

### Constraints

- The outer nestedList holds 1 to 500 entries. Integer values lie in [−1,000,000,1,000,000].
- NestedInteger provides isInteger, getInteger, and getList. Use its platform definition.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

Flattening is a depth-first traversal, but an iterator only needs to advance as far as the next integer. Each active list iterator saves exactly where to resume after finishing one child.

### 2.2 Pattern Recognition

A recursive input with repeated next and hasNext calls calls for a resumable traversal. An explicit stack stores the suspended state without flattening everything at construction.

### 2.3 Optimal Strategy

Push the outer list iterator. In hasNext, return immediately when an integer is already cached. Otherwise pop exhausted list iterators and advance the top list. Push the iterator of a nested list or cache an encountered integer. next delegates to hasNext, returns the cache, and clears it.

### 2.4 Why This Approach?

Caching makes repeated hasNext calls idempotent. Using Iterator avoids repeated positional indexing on linked list implementations.

## 3. Interview Explanation

I would flatten the data lazily using a stack of iterators. The top iterator represents the list I am currently reading. If it is exhausted, I pop it and resume its parent. Otherwise I read its next entry. If that entry is another list, I push the child iterator so it is fully processed before returning to the parent. If it is an integer, I cache it and stop. That cache is important because callers may invoke hasNext more than once before consuming anything. The next method ensures a value is available, returns it, and clears the cache. Each nested entry is examined only once across the full traversal, and the stack takes space proportional to nesting depth.

## 4. Step-by-Step Algorithm

1. Push the outer list's iterator and initialize the cache to null.
2. In hasNext, return true if a value is already cached.
3. Otherwise advance the top iterator or pop it when exhausted. Push a child-list iterator for each encountered list.
4. Cache and report an encountered integer, or report false after exhausting all iterators.
5. In next, use hasNext to prepare the cache, throw NoSuchElementException on exhaustion, otherwise return and clear the value.

## 5. Optimal Java Solution

```java
import java.util.ArrayDeque;
import java.util.Iterator;
import java.util.List;
import java.util.NoSuchElementException;

class NestedIterator implements Iterator<Integer> {
    private final ArrayDeque<Iterator<NestedInteger>> stack = new ArrayDeque<>();
    private Integer ready;

    public NestedIterator(List<NestedInteger> nestedList) {
        stack.push(nestedList.iterator());
    }

    @Override
    public boolean hasNext() {
        if (ready != null) {
            return true;
        }
        while (!stack.isEmpty()) {
            Iterator<NestedInteger> list = stack.peek();
            if (!list.hasNext()) {
                stack.pop();
                continue;
            }
            NestedInteger entry = list.next();
            if (entry.isInteger()) {
                ready = entry.getInteger();
                return true;
            }
            stack.push(entry.getList().iterator());
        }
        return false;
    }

    @Override
    public Integer next() {
        if (!hasNext()) {
            throw new NoSuchElementException();
        }
        Integer value = ready;
        ready = null;
        return value;
    }
}
```

### Code Explanation

Using null as the cache sentinel is safe because an integer NestedInteger yields a nonnull Integer. Every list advances only through its own iterator, and a nested list is entered immediately.

## 6. Detailed Dry Run

### 6.1 Input

nestedList = [[],[1,[2]],3].

### 6.2 Initial State

The stack holds the outer iterator and the cache is empty.

```mermaid
flowchart TD
    R["Outer list"] --> E["Empty list: skip"]
    R --> L["Nested list"]
    L --> A["Return 1"]
    L --> N["Nested again"]
    N --> B["Return 2"]
    R --> C["Return 3 after nested list"]
```

### 6.3 Execution Trace

| Call | Work performed | Cache or return |
| --- | --- | --- |
| hasNext | Consume empty list and pop its iterator, enter [1,[2]], advance to 1 | Cache 1, true |
| hasNext | Read existing cache | true |
| next | Consume cached 1 | 1 |
| next | Enter [2] and cache its first entry | 2 |
| hasNext | Pop exhausted child and parent, advance outer to 3 | Cache 3, true |
| next | Consume cached 3 | 3 |
| hasNext | Pop exhausted outer iterator | false |

### 6.4 Final State and Output

The returned integers are [1,2,3] in order. Repeated hasNext did not consume 1.

## 7. Correctness Reasoning

The stack represents the current nested path, with each underlying iterator positioned after the child whose traversal it suspended. Descending at a list entry and finishing it before returning therefore follows left-to-right depth-first order. Popping exhausted iterators omits no integers. The cache holds the first remaining integer whenever populated. hasNext preserves that integer on repeated reads, and next releases it exactly once. When both stack and cache are empty, there is no remaining list entry.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Only empty sublist | [[]] | [] | A valid outer structure can flatten to no numbers. |
| Direct integers | [1,-2] | [1,-2] | No child iterator needed. |
| Repeated hasNext | [[],[1,[2]],3] | [1,2,3] | A cached value is not consumed by another probe. |
| Single deeply nested value | [[[[7]]]] | [7] | Resume and exhaust each ancestor. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Look for an iterator over recursive containers and repeated probing before consumption.

### 9.2 Problem-Solving Mental Model

Suspend parent traversal at each nested list and cache the next observable item.

### 9.3 Key Insight to Remember

One iterator per active list is sufficient to resume the exact flattening order.

### 9.4 Common Mistakes and Pitfalls

Skip empty sublists, clear the cache only in next, and do not assume hasNext is called immediately before every next.

### 9.5 Interviewer Expectations

Explain amortized traversal across calls and the O(depth) live state.

### 9.6 Pattern Transfer

Lazy traversal stacks apply to nested documents and tree iterators when consumers may only request a prefix of the output.

### 9.7 Memory Hook

Descend into lists and cache the first integer you find.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**O(1) constructor and O(M+Q) total for Q calls.** Across calls, scan at most M nested entries (integers and list containers). A hasNext or direct next may scan several entries, but cached reads are constant time and each entry advances one iterator once.

### 10.2 Space Complexity

**O(D) auxiliary.** Each live iterator belongs to one active list at nesting depth at most D. **O(1) per next output.** Return the next boxed integer without materializing the full sequence.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
| --- | --- | --- |
| Time Complexity | O(1) constructor and O(M+Q) total for Q calls | Across calls, scan at most M nested entries (integers and list containers). A hasNext or direct next may scan several entries, but cached reads are constant time and each entry advances one iterator once. |
| Auxiliary Space | O(D) | Each live iterator belongs to one active list at nesting depth at most D. |
| Output Space | O(1) per next | Return the next boxed integer without materializing the full sequence. |

## 11. Quick Revision Notes

- Pattern: explicit stack implements a lazy DFS.
- A cached integer makes repeated hasNext calls safe.
- The stack holds only the active nesting path.
- O(1) constructor and O(M+Q) total for Q calls time, O(D) auxiliary space.
- Descend into lists and cache the first integer you find.

## 12. References

- [LeetCode 341 — Flatten Nested List Iterator](https://leetcode.com/problems/flatten-nested-list-iterator/description/)
