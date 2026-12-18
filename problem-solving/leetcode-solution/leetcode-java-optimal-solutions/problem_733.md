# LeetCode 733 — Flood Fill

## 1. Problem Statement

Given an image of integer colors, a source row and column, and a replacement color, recolor all pixels in the source pixel's original four-connected component. A path can step to a pixel above, below, left, or right while remaining on pixels of the original color. Mutate and return the image.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 733 |
| Difficulty | Easy |
| Primary Pattern | Breadth-First Search |
| Supporting Patterns | Connected components, in-place marking |
| Data Structures | Grid and primitive queue |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/flood-fill/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `image=[[1,1,1],[1,1,0],[1,0,1]], sr=1, sc=1, color=2` | `[[2,2,2],[2,2,0],[2,0,1]]` | The bottom-right 1 is connected only diagonally to a recolored pixel. |
| `image=[[0]], sr=0, sc=0, color=0` | `[[0]]` | The replacement matches the original. |

### Constraints

- `m == image.length`, `n == image[i].length`, and `1 ≤ m,n ≤ 50`.
- Colors, including the replacement, are integers from 0 through `2¹⁶−1`.
- `0 ≤ sr < m` and `0 ≤ sc < n`.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

The reachable equal-color pixels form a component. When the new color differs, painting at discovery records both the final value and that the pixel has already been queued.

### 2.2 Pattern Recognition

“Connected” and “same original color” give an implicit graph and an edge test. “Four directions” excludes diagonal edges.

### 2.3 Optimal Strategy

Read the original color. If it equals the replacement, return immediately. Otherwise paint the source, enqueue it, and expand through in-bounds neighbors that still have the original color.

### 2.4 Why This Approach?

The image doubles as visited state and an iterative queue avoids recursion on a long, narrow component.

## 3. Interview Explanation

I would view pixels of the source color as vertices, with edges between side neighbors. The job is to visit the source component. First I save the source's original color and return when it already equals the replacement. Otherwise I can use the replacement itself as the visited mark. I paint and enqueue the source, then repeatedly take a pixel and look at its four neighbors. If a neighbor is in bounds and still has the source color, I paint it and enqueue it immediately. This ensures a pixel shared by two paths enters the queue once. Because every enqueued pixel extends a valid path, and the search follows all such edges, the final image has exactly the right changes. Time and queue space are O(mn) in the worst case.

## 4. Step-by-Step Algorithm

1. Read the source's original color and handle the unchanged case.
2. Allocate an integer queue. Paint the source and enqueue its row-major index.
3. Dequeue one cell at a time and examine its four side neighbors.
4. For each valid neighbor holding the original color, paint it and enqueue it. Return the same image after the queue is empty.

## 5. Optimal Java Solution

```java
class Solution {
    public int[][] floodFill(int[][] image, int sr, int sc, int color) {
        int original = image[sr][sc];
        if (original == color) {
            return image;
        }

        int rows = image.length;
        int columns = image[0].length;
        int[] queue = new int[rows * columns];
        int read = 0;
        int write = 0;
        image[sr][sc] = color;
        queue[write++] = sr * columns + sc;

        int[] direction = {-1, 0, 1, 0, -1};
        while (read < write) {
            int cell = queue[read++];
            int row = cell / columns;
            int column = cell % columns;
            for (int step = 0; step < 4; step++) {
                int nextRow = row + direction[step];
                int nextColumn = column + direction[step + 1];
                if (nextRow >= 0 && nextRow < rows && nextColumn >= 0 && nextColumn < columns
                        && image[nextRow][nextColumn] == original) {
                    image[nextRow][nextColumn] = color;
                    queue[write++] = nextRow * columns + nextColumn;
                }
            }
        }
        return image;
    }
}
```

### Code Explanation

Directions are tested up, right, down, left. Recoloring precedes each enqueue, so a cell cannot be rediscovered by another neighbor. The single equality check at entry ensures a paint operation changes the discovery predicate.

## 6. Detailed Dry Run

### 6.1 Input

`image=[[1,1,0],[1,1,0],[0,0,1]], sr=1, sc=1, color=2`.

### 6.2 Initial State

Original color is 1. Paint (1,1) and queue it.

```mermaid
flowchart TD
    A["Paint (1,1) and enqueue"] --> B["Paint (0,1) and (1,0)"]
    B --> C["Processing (0,1) paints (0,0)"]
    C --> D["Queue drains. Diagonal (2,2) is untouched"]
```

### 6.3 Execution Trace

| Dequeued | Newly painted in traversal order | Queue afterward |
| --- | --- | --- |
| (1,1) | (0,1), (1,0) | [(0,1),(1,0)] |
| (0,1) | (0,0) | [(1,0),(0,0)] |
| (1,0) | None | [(0,0)] |
| (0,0) | None | [] |

### 6.4 Final State and Output

`[[2,2,0],[2,2,0],[0,0,1]]`. Only the four-cell component was recolored.

## 7. Correctness Reasoning

Every recolored pixel was the source or was originally of the source color and adjacent to a previously reached pixel. Therefore all recoloring is within the desired component. Every pixel in the component has a path from the source, and BFS discovers each successive step unless a prior step already discovered it. The unchanged-color case already satisfies the desired final values.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| One pixel | `[[0]], 0, 0, 65535` | `[[65535]]` | Both ends of the color range are valid. |
| Same color | `[[1,1]], 0, 0, 1` | `[[1,1]]` | Immediate return prevents cycling. |
| Diagonal only | `[[1,0],[0,1]], 0, 0, 2` | `[[2,0],[0,1]]` | Only side adjacency counts. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

A fill from one source propagates through side-adjacent cells satisfying a fixed color predicate.

### 9.2 Problem-Solving Mental Model

Ask whether the required write can also indicate discovery. Compare old and replacement colors before relying on that property.

### 9.3 Key Insight to Remember

Painting on enqueue gives each eligible cell exactly one visit.

### 9.4 Common Mistakes and Pitfalls

Reading the source color after painting loses the predicate. Painting only after dequeue permits duplicate queue entries.

### 9.5 Interviewer Expectations

Define connectivity, mutation, and the unchanged-color guard. Show why diagonals remain untouched.

### 9.6 Pattern Transfer

Surrounded Regions (130) starts its reachability search from all eligible boundary cells and uses a temporary marker.

### 9.7 Memory Hook

Paint a pixel as soon as it joins the queue.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**O(mn).** Queue initialization is O(mn) for an m × n image. Each source-component cell visits at most four neighbors. An unchanged color returns in O(1).

### 10.2 Space Complexity

**O(mn) auxiliary.** A primitive array queue can accommodate the whole component. **O(1) output.** The returned grid is the mutated input.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | O(mn) | Queue initialization is O(mn) for an m × n image. Each source-component cell visits at most four neighbors. An unchanged color returns in O(1). |
| Auxiliary Space | O(mn) | A primitive array queue can accommodate the whole component. |
| Output Space | O(1) | The returned grid is the mutated input. |

## 11. Quick Revision Notes

- Pattern: component BFS with in-place marking.
- Expand four sides using the saved source color.
- Early return when old and new colors match.
- Bounds: O(mn) time and auxiliary space in the worst case.
- Hook: paint on discovery.
- Time O(mn). Auxiliary space O(mn).
- Paint a pixel as soon as it joins the queue.

## 12. References

- [LeetCode 733 — Flood Fill](https://leetcode.com/problems/flood-fill/description/)
