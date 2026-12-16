# LeetCode 138 — Copy List with Random Pointer

## 1. Problem Statement

Return a deep copy of a singly linked list whose nodes each have a value and an extra random pointer. A random pointer names any node in the same list or null. The cloned chain must contain one new node per original node. Its next and random links must target the corresponding copies or null. The solution temporarily rewires next links and restores the original chain before returning.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 138 |
| Difficulty | Medium |
| Primary Pattern | Linked List Manipulation |
| Supporting Patterns | Interleaved mapping; deep copy |
| Data Structures | Original and copied linked lists |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/copy-list-with-random-pointer/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `[[1,1],[2,1]]` | `[[1,1],[2,1]]` on new nodes | Both clone random links target the second clone. |
| `[]` | `[]` | An empty original has no copy nodes. |

### Constraints

- The list has 0 through 1000 nodes.
- `-10^4 <= Node.val <= 10^4`. Every random target is null or belongs to the same list.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

If each copy sits directly after its original node, locating the copy of any original random target is a single `next` lookup.

### 2.2 Pattern Recognition

The random edges require a way to locate copies before linking them. Temporary interleaving can encode that mapping in the existing topology with no separate map.

### 2.3 Optimal Strategy

Allocate and interleave a copy after each original. Assign all cloned random edges while the mapping is still available, then unzip the chains while restoring the original links.

### 2.4 Why This Approach?

Three linear passes get constant auxiliary storage beyond the required clones. The transformation works with repeated values and arbitrary cycles among random edges.

## 3. Interview Explanation

I need to create a copy of each node and translate its random target to the corresponding copy. I'll temporarily put each clone directly after its original in the next chain. After that pass, whenever an original random pointer names a target, the target's clone is immediately after it. So I can fill all clone random links with a single extra next hop. Then I make one more pass to separate the two chains. For each original I restore its next to the next original, and I set the clone's next to the next clone. This restores the input and yields exactly n new nodes with no edges into the original list. It uses linear time and constant extra space apart from the result.

## 4. Step-by-Step Algorithm

1. Return null on an empty head.
2. For each original, allocate a copy, point it at the original successor, and link the original to the copy. Advance to the next original.
3. While pairs remain interleaved, set each copy's random link to null or to `original.random.next`.
4. Save the first clone. In a final pass restore every original-next link and set each clone-next to the next original's clone, when present.
5. Return the saved copy head.

## 5. Optimal Java Solution

```java
class Solution {
    public Node copyRandomList(Node head) {
        if (head == null) {
            return null;
        }

        Node current = head;
        while (current != null) {
            Node clone = new Node(current.val);
            clone.next = current.next;
            current.next = clone;
            current = clone.next;
        }

        for (current = head; current != null; current = current.next.next) {
            if (current.random != null) {
                current.next.random = current.random.next;
            }
        }

        Node copyHead = head.next;
        current = head;
        while (current != null) {
            Node clone = current.next;
            Node nextOriginal = clone.next;
            current.next = nextOriginal;
            clone.next = nextOriginal == null ? null : nextOriginal.next;
            current = nextOriginal;
        }
        return copyHead;
    }
}
```

### Code Explanation

Unzipping restores one original next pointer at a time. The next original still has its clone attached when its predecessor calculates the copy link, so the lookup remains valid.

## 6. Detailed Dry Run

### 6.1 Input

`head = [[7,2],[7,0],[9,2]]`. Name originals A, B, C and clones A′, B′, C′.

### 6.2 Initial State

Next chain A → B → C. Original random edges A→C, B→A, C→C.

```mermaid
flowchart LR
    A["A"] --> a["A clone"] --> B["B"] --> b["B clone"] --> C["C"] --> c["C clone"]
    A -. random .-> C
    a -. copied random .-> c
```

### 6.3 Execution Trace

| Pass | Node pair | Link updates |
| --- | --- | --- |
| Interleave | A/A′ | A → A′ → B. |
| Interleave | B/B′ | B → B′ → C. |
| Interleave | C/C′ | C → C′ → null. |
| Random | A/A′ | A′.random = C′. |
| Random | B/B′ | B′.random = A′. |
| Random | C/C′ | C′.random = C′. |
| Unzip | A/A′ | Restore A → B; set A′ → B′. |
| Unzip | B/B′ | Restore B → C; set B′ → C′. |
| Unzip | C/C′ | End both chains at null. |

### 6.4 Final State and Output

Return A′. The cloned serialization is `[[7,2],[7,0],[9,2]]` with all-new nodes, and the input next and random links are restored.

## 7. Correctness Reasoning

After the first pass, each original x has one unique adjacent copy x′. The second pass therefore translates every original random edge x→y to x′→y′ and preserves nulls. The last pass restores x's original successor y, which occupies x′'s temporary next field, then sets x′.next to y′ when y exists. This lookup occurs before y's link is restored. Therefore both original and copied next chains are correct and random edges in the copy point entirely within the copy.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Empty | `[]` | `[]` | No allocation. |
| Self pointer | `[[5,0]]` | A single new node pointing randomly to itself | Tests lookup in the same pair. |
| Equal values and null | `[[5,null],[5,0]]` | Equivalent topology on new nodes | Identity matters regardless of value. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Each random target belongs to the next chain and the input can be restored after temporary mutation.

### 9.2 Problem-Solving Mental Model

Create one identity mapping before translating random edges, and decide where that mapping can live.

### 9.3 Key Insight to Remember

An original's immediate successor temporarily is its clone.

### 9.4 Common Mistakes and Pitfalls

Unzipping before random assignment destroys the mapping. Looking up clones by value fails when values repeat.

### 9.5 Interviewer Expectations

Explain why each copied link targets a new node and demonstrate that the input is restored.

### 9.6 Pattern Transfer

LeetCode 206 — Reverse Linked List also changes next links in place, with the same need to save the unread successor before overwriting.

### 9.7 Memory Hook

Interleave, translate random links, then separate.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**Θ(n) worst case.** Three passes visit each of n node pairs with constant work.

### 10.2 Space Complexity

**O(1) auxiliary.** Only traversal references are stored, apart from the n copied nodes that form the result. **Θ(n) output.** The output contains exactly n new nodes.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | Θ(n) worst case | Three passes visit each of n node pairs with constant work. |
| Auxiliary Space | O(1) | Only traversal references are stored, apart from the n copied nodes that form the result. |
| Output Space | Θ(n) | The output contains exactly n new nodes. |

## 11. Quick Revision Notes

- Pattern and state — original-to-clone adjacency in the next chain.
- Invariant — every random lookup during pass two lands on the target clone.
- Boundary — null and self random links are valid.
- Pitfall — restore both chains only after the random pass.
- Time Θ(n) worst case. Auxiliary space O(1).
- Interleave, translate random links, then separate.

## 12. References

- [LeetCode 138 — Copy List with Random Pointer](https://leetcode.com/problems/copy-list-with-random-pointer/description/)
