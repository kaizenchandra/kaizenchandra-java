# LeetCode 735 — Asteroid Collision

## 1. Problem Statement

Asteroids appear in the array in spatial order. A positive value travels right and a negative value travels left. Magnitude gives size, and all move at the same speed. Two meeting asteroids destroy the smaller, or both disappear if their magnitudes tie. Return survivors in spatial order. This implementation overwrites the input's processed prefix.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 735 |
| Difficulty | Medium |
| Primary Pattern | Stack |
| Supporting Patterns | In-place prefix; ordered collision simulation |
| Data Structures | Input array reused as a stack |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/asteroid-collision/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `[5,10,-5]` | `[5,10]` | The incoming −5 is smaller than 10. |
| `[8,-8]` | `[]` | Equal magnitudes cancel. |
| `[10,2,-5]` | `[10]` | −5 destroys 2 and then loses to 10. |

### Constraints

- `2 <= asteroids.length <= 10,000`. Values lie in `[-1000,1000]` and are nonzero.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

Only a rightward survivor followed by an incoming leftward asteroid can collide. Its immediate surviving neighbor must be resolved first, possibly exposing another neighbor.

### 2.2 Pattern Recognition

Interactions involve the latest surviving element and can repeatedly remove it, which matches last-in, first-out behavior.

### 2.3 Optimal Strategy

Store survivors in the processed input prefix. When an incoming leftward asteroid meets a rightward stack top, pop smaller tops, cancel equals, or destroy the incoming asteroid when the top is larger.

### 2.4 Why This Approach?

The stack touches only the possible next opponent. Reusing the input prefix avoids allocating a separate stack, while the returned array contains exactly its live entries.

## 3. Interview Explanation

I’ll scan the asteroids from left to right and keep the survivors in a stack. When I see a new asteroid, the only possible collision is when it moves left and the last survivor moves right. If the survivor is smaller, I remove it and continue comparing the same incoming asteroid, since it could hit another one. If their sizes tie I remove both, while a larger top destroys the incoming asteroid. Any asteroid that’s still alive when the possible collisions are over gets appended. I can use the input prefix as my stack because I never write past the current read position. Each survivor gets pushed and popped at most once, so the scan is linear.

## 4. Step-by-Step Algorithm

1. Read the next asteroid before changing the prefix, with its alive flag true.
2. While it is alive, left-moving, and a right-moving survivor is on top, compare magnitudes.
3. Pop a smaller top. On equality pop the top and destroy the incoming asteroid. A larger top destroys only the incoming asteroid.
4. Append any surviving incoming asteroid to the processed prefix. Return a copy of that prefix at the end.

## 5. Optimal Java Solution

```java
import java.util.Arrays;

class Solution {
    public int[] asteroidCollision(int[] asteroids) {
        int size = 0;
        for (int read = 0; read < asteroids.length; read++) {
            int incoming = asteroids[read];
            boolean alive = true;
            while (alive && incoming < 0 && size > 0 && asteroids[size - 1] > 0) {
                int top = asteroids[size - 1];
                if (top < -incoming) {
                    size--;
                } else {
                    if (top == -incoming) {
                        size--;
                    }
                    alive = false;
                }
            }
            if (alive) {
                asteroids[size++] = incoming;
            }
        }
        return Arrays.copyOf(asteroids, size);
    }
}
```

### Code Explanation

The prefix length is at most the number of processed inputs. During comparison, negating the incoming value is safe under the verified magnitude bounds.

## 6. Detailed Dry Run

### 6.1 Input

`asteroids=[5,2,-3,-5,4]`.

### 6.2 Initial State

The stack prefix is empty.

### 6.3 Execution Trace

| Incoming | Collision decisions | Stack afterward |
| --- | --- | --- |
| 5 | Moving right, no collision. | [5] |
| 2 | Same direction as 5. | [5,2] |
| −3 | Destroy 2, then lose to 5. | [5] |
| −5 | Equal magnitude with 5, destroy both. | [] |
| 4 | No surviving opponent. | [4] |

### 6.4 Final State and Output

Return `[4]`, the sole surviving asteroid.

## 7. Correctness Reasoning

Before each read, the prefix contains exactly the stable survivors of the earlier asteroids in spatial order. The incoming asteroid can first collide only with the nearest survivor, and only if their directions point toward each other. Removing a smaller top makes the next earlier survivor its only possible opponent. A larger top or equal cancellation ends the incoming interaction. When no further collision is possible, appending any survivor creates the correct stable prefix. Processing the whole input therefore establishes the result.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Equal magnitude | `[8,-8]` | `[]` | Both disappear. |
| Moving apart | `[-2,1]` | `[-2,1]` | Negative before positive cannot meet. |
| Chain | `[2,3,-5]` | `[-5]` | One incoming asteroid removes several tops. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Nearest surviving neighbors interact, and removing one neighbor may immediately expose another.

### 9.2 Problem-Solving Mental Model

First identify the only pair whose directions collide, then resolve its three size outcomes.

### 9.3 Key Insight to Remember

Only positive then negative can collide in the original spatial order.

### 9.4 Common Mistakes and Pitfalls

Comparing signed values instead of magnitudes gives wrong winners. Forgetting to recheck after popping a smaller top misses chain collisions.

### 9.5 Interviewer Expectations

Explain direction checks, equal cancellation, and why writing into the input is safe.

### 9.6 Pattern Transfer

LeetCode 84 — Largest Rectangle in Histogram also removes a series of prior entries from a stack while processing one incoming item.

### 9.7 Memory Hook

Resolve the nearest collision before looking farther left.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**Θ(n) worst case.** Read n asteroids once. Every asteroid pushed can be popped at most once, so all collision-loop work is linear.

### 10.2 Space Complexity

**O(1) auxiliary.** Use a stack length and scalar values beyond the input array. **O(s) output.** Return a copy of the s surviving entries.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | Θ(n) worst case | Read n asteroids once. Every asteroid pushed can be popped at most once, so all collision-loop work is linear. |
| Auxiliary Space | O(1) | Use a stack length and scalar values beyond the input array. |
| Output Space | O(s) | Return a copy of the s surviving entries. |

## 11. Quick Revision Notes

- Pattern and state — processed prefix as a stack.
- Invariant — prefix survivors are ordered and stable.
- Boundary — equal sizes cancel both.
- Pitfall — a surviving incoming asteroid may hit multiple tops.
- Time Θ(n) worst case. Auxiliary space O(1).
- Resolve the nearest collision before looking farther left.

## 12. References

- [LeetCode 735 — Asteroid Collision](https://leetcode.com/problems/asteroid-collision/description/)
- [Oracle Java 21 Arrays documentation](https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/util/Arrays.html)
