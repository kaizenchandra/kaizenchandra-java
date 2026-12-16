# LeetCode 339 — Nested List Weight Sum

## 1. Problem Statement

The outer list holds integers and nested lists. For each integer occurrence, multiply its value by the number of lists enclosing it, including the outer list. Return the sum of all contributions. An empty inner list contributes zero and uses no integer depth. Use the supplied NestedInteger interface without modifying any list.

### Problem Information

| Attribute | Details |
| --- | --- |
| LeetCode Number | 339 |
| Difficulty | Medium |
| Primary Pattern | Depth-First Search |
| Supporting Patterns | Nested iterator frames, depth weighting |
| Data Structures | Stack of active list iterators |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/nested-list-weight-sum/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| [1,[2,[3]]] | 14 | The three contributions are 1·1, 2·2, and 3·3. |
| [[-3],4,[]] | −2 | Negative values contribute with their sign, and the empty inner list adds zero. |

### Constraints

The official contract is premium-restricted. The bounds below are reported by the public technical reference and could not be checked directly on LeetCode. [LeetCode Wiki #339](https://leetcode.doocs.org/en/lc/339/)

- The public contract reference reports 1 to 50 entries in the outer list, integer values in [−100,100], and maximum integer depth 50.
- The public Java signature returns int. Contributions are accumulated in long before converting to the required return type.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

At any point in depth-first traversal, one active iterator corresponds to one enclosing list. The stack depth therefore is exactly the weight of the next integer.

### 2.2 Pattern Recognition

The data is a recursive hierarchy but the output aggregates independent contributions. Traversal only needs to carry current depth and enough state to resume a suspended list.

### 2.3 Optimal Strategy

Push the outer iterator. While the stack has an iterator, pop it if exhausted. Otherwise read its next entry, add value times active stack size for an integer, or push a fresh iterator for an inner list.

### 2.4 Why This Approach?

The method keeps only the active path and streams each element. It does not assume random-access lists or require JVM recursion.

## 3. Interview Explanation

I would treat the nested structure as a tree of lists and traverse it depth first. Each active list has its own iterator on a stack. The outer iterator starts at depth one. If the next entry is a number, the current stack size is exactly the number of lists that enclose it, so I multiply its value by that size and add the contribution. If the entry is a list, I push its iterator and process its contents before returning to the parent. An exhausted iterator is popped, which also reduces the effective depth. Empty lists disappear naturally. Every nested entry is processed once, and the auxiliary space depends on nesting depth rather than total list width.

## 4. Step-by-Step Algorithm

1. Create a stack with the iterator of nestedList and initialize the sum to zero.
2. While the stack is nonempty, inspect its top iterator.
3. Pop an exhausted iterator and continue.
4. Read the next element. For a number, add its weighted value. For a list, push its iterator.
5. Return the accumulated total in the required Java return type.

## 5. Optimal Java Solution

```java
import java.util.ArrayDeque;
import java.util.Iterator;
import java.util.List;

class Solution {
    public int depthSum(List<NestedInteger> nestedList) {
        ArrayDeque<Iterator<NestedInteger>> stack = new ArrayDeque<>();
        stack.push(nestedList.iterator());
        long sum = 0;
        while (!stack.isEmpty()) {
            Iterator<NestedInteger> current = stack.peek();
            if (!current.hasNext()) {
                stack.pop();
                continue;
            }
            NestedInteger entry = current.next();
            if (entry.isInteger()) {
                sum += (long) entry.getInteger() * stack.size();
            } else {
                stack.push(entry.getList().iterator());
            }
        }
        return (int) sum;
    }
}
```

### Code Explanation

Each iterator remains positioned just after the child entry that caused a descent. Stack size counts enclosing lists even when some nearby lists contain no numbers. Widening happens before multiplication.

## 6. Detailed Dry Run

### 6.1 Input

nestedList=[1,[2,[-3]],4].

### 6.2 Initial State

The outer iterator is on the stack at depth one, and sum=0.

```mermaid
flowchart TD
    R["Outer list: depth 1"] --> A["1 × 1"]
    R --> B["Inner list: depth 2"]
    R --> C["4 × 1"]
    B --> D["2 × 2"]
    B --> E["Inner list: depth 3"]
    E --> F["−3 × 3"]
```

### 6.3 Execution Trace

| Next entry | Depth | Operation | Running sum |
| --- | --- | --- | --- |
| 1 | 1 | Add 1 | 1 |
| [2,[-3]] | 1 | Descend | 1 |
| 2 | 2 | Add 4 | 5 |
| [-3] | 2 | Descend | 5 |
| −3 | 3 | Add −9 | −4 |
| Exhaust two inner iterators | 3→1 | Resume outer list | −4 |
| 4 | 1 | Add 4 | 0 |

### 6.4 Final State and Output

Return 0. Exhausting the final iterator adds no further contribution.

## 7. Correctness Reasoning

The stack records the path of enclosing lists for its next readable entry. This holds at initialization and remains true when pushing a child iterator or popping an exhausted one. Thus each integer is multiplied by its exact depth. Each lookup advances its own list iterator, and every sublist is visited once before its parent resumes. Consequently every integer occurrence contributes exactly once, with its value and depth as required.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Single zero | [0] | 0 | Outer depth is one. |
| One inner list | [[7]] | 14 | The inner list increases weight. |
| Negative entries | [[-3],4,[]] | −2 | Preserve signs and ignore empty branches. |
| Mixed depth | [1,[2,[-3]],4] | 0 | Outer depth is restored after descent. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Look for an aggregate over recursive containers whose contribution changes with nesting depth.

### 9.2 Problem-Solving Mental Model

Represent the depth directly by the active stack and resume parent iterators after children are complete.

### 9.3 Key Insight to Remember

One active iterator represents one enclosing list.

### 9.4 Common Mistakes and Pitfalls

Start at depth one, never count a list as an integer, and finish all nested entries after popping an empty branch.

### 9.5 Interviewer Expectations

Define the weight convention, justify depth accounting, and count list entries in the time bound.

### 9.6 Pattern Transfer

The same iterative DFS can aggregate any value weighted by nesting level or path-local state.

### 9.7 Memory Hook

Stack size is the integer's weight.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**Θ(n).** Each of n nested entries, counting integers and list entries, is inspected once.

### 10.2 Space Complexity

**O(d) auxiliary.** Keep one iterator for each active nesting level, with d the maximum nested-list depth. **O(1) output.** Return a single weighted sum.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
| --- | --- | --- |
| Time Complexity | Θ(n) | Each of n nested entries, counting integers and list entries, is inspected once. |
| Auxiliary Space | O(d) | Keep one iterator for each active nesting level, with d the maximum nested-list depth. |
| Output Space | O(1) | Return a single weighted sum. |

## 11. Quick Revision Notes

- Pattern: iterator-stack DFS.
- Push on lists and pop when exhausted.
- Multiply each integer by the active nesting depth.
- Θ(n) time, O(d) auxiliary space.
- Stack size is the integer's weight.

## 12. References

- [LeetCode 339 — Nested List Weight Sum (premium)](https://leetcode.com/problems/nested-list-weight-sum/description/)
- [LeetCode Wiki #339 — public contract and Java signature](https://leetcode.doocs.org/en/lc/339/)
- [AlgoMonster #339 — nested depth contract](https://algo.monster/liteproblems/339)
