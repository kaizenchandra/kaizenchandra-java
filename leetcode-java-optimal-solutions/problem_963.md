# LeetCode 963 — Minimum Area Rectangle II

## 1. Problem Statement

Find the smallest positive area of a rectangle whose four vertices occur among the distinct input points. The rectangle can have any orientation. Return zero if no rectangle exists, and return the area within absolute error 10⁻⁵ otherwise. The implementation leaves the points unchanged.

### Problem Information

| Attribute | Details |
| --- | --- |
| LeetCode Number | 963 |
| Difficulty | Medium |
| Primary Pattern | Geometry |
| Supporting Patterns | Hashing, polar-angle sorting |
| Data Structures | Diagonal buckets and direction vectors |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/minimum-area-rectangle-ii/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| [[1,2],[2,1],[1,0],[0,1]] | 2.0 | The four points form a square rotated relative to the axes. |
| [[0,0],[1,1],[2,2]] | 0.0 | The points are collinear and too few. |

### Constraints

- 1 ≤ points.length ≤ 50, each point has two coordinates, and 0 ≤ x,y ≤ 40,000.
- All points are distinct. Differences fit int, but squared distances and cross products use long.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

The diagonals of a rectangle share a midpoint and have equal length. Among diagonals with the same midpoint and length, each pair forms a rectangle of area half the magnitude of their cross product. The smallest such area occurs at a smallest angle gap when diagonal directions are treated modulo π.

### 2.2 Pattern Recognition

Rotation rules out grouping only by x or y. Use invariants under rotation for diagonal matching, then exploit the angle dependence of the area inside each match group.

### 2.3 Optimal Strategy

Enumerate all point pairs and group direction vectors by doubled midpoint coordinates and squared length. Orient each vector in a fixed half-plane, sort each group by polar angle using integer cross products, then compare only adjacent directions, including the wraparound pair. Return half of the smallest nonzero cross product magnitude.

### 2.4 Why This Approach?

Integer keys avoid grouping errors from floating-point midpoints or lengths. Sorting a bucket replaces an all-pairs area scan with a cyclic closest-angle scan.

## 3. Interview Explanation

I would identify candidate rectangles by their diagonals. Two segments with the same midpoint and the same length form the diagonals of a rectangle, provided they are distinct directions. I can group every point pair by its doubled midpoint and squared length using exact integers. In one group each area is half the absolute cross product of its diagonals. Their lengths are equal, so minimizing that area means finding the smallest angle between two undirected diagonal lines. I orient each line in the same half-plane, sort by angle with a cross-product comparator, and compare adjacent entries including the wraparound. I use long arithmetic for squared distances and cross products. The grouping considers every diagonal and each bucket only needs a sort and a scan.

## 4. Step-by-Step Algorithm

1. Enumerate every unordered pair of points and compute its directional difference and squared length.
2. Build a key from doubled midpoint and squared length, and normalize the direction to the chosen half-plane.
3. Place the direction in its matching bucket.
4. For each bucket with two or more entries, sort by angle and compare neighboring cross product magnitudes, also comparing last to first.
5. Return half of the smallest positive magnitude, or zero when no pair is found.

## 5. Optimal Java Solution

```java
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

class Solution {
    private record Key(int sumX, int sumY, long lengthSquared) {}
    private record Direction(int x, int y) {}

    public double minAreaFreeRect(int[][] points) {
        Map<Key, List<Direction>> groups = new HashMap<>();
        for (int i = 0; i < points.length; i++) {
            for (int j = i + 1; j < points.length; j++) {
                int[] first = points[i];
                int[] second = points[j];
                int x = first[0] - second[0];
                int y = first[1] - second[1];
                long lengthSquared = (long) x * x + (long) y * y;
                Key key = new Key(first[0] + second[0], first[1] + second[1], lengthSquared);
                if (x < 0 || (x == 0 && y < 0)) {
                    x = -x;
                    y = -y;
                }
                groups.computeIfAbsent(key, ignored -> new ArrayList<>()).add(new Direction(x, y));
            }
        }
        long best = Long.MAX_VALUE;
        for (List<Direction> group : groups.values()) {
            if (group.size() < 2) {
                continue;
            }
            group.sort((first, second) -> Long.compare(0L, cross(first, second)));
            Direction previous = group.get(group.size() - 1);
            for (Direction current : group) {
                long twiceArea = Math.abs(cross(previous, current));
                if (twiceArea != 0) {
                    best = Math.min(best, twiceArea);
                }
                previous = current;
            }
        }
        return best == Long.MAX_VALUE ? 0.0 : best / 2.0;
    }

    private long cross(Direction first, Direction second) {
        return (long) first.x() * second.y() - (long) first.y() * second.x();
    }
}
```

### Code Explanation

The Direction record keeps an integer vector. Vectors are oriented into the angle interval (−π/2,π/2], so cross product sign orders any two different angles there. The final half-factor comes from the area formula for diagonals.

## 6. Detailed Dry Run

### 6.1 Input

A=(1,2), B=(2,1), C=(1,0), D=(0,1).

### 6.2 Initial State

No directions have been grouped and the best doubled area is unset.

### 6.3 Execution Trace

| Point pair or scan | Key (double midpoint x, y, length²) | Normalized direction | Result |
| --- | --- | --- | --- |
| AB | (3,3,2) | (1,−1) | Singleton bucket |
| AC | (2,2,4) | (0,2) | First diagonal in shared bucket |
| AD | (1,3,2) | (1,1) | Singleton bucket |
| BC | (3,1,2) | (1,1) | Singleton bucket |
| BD | (2,2,4) | (2,0) | Second diagonal in shared bucket |
| CD | (1,1,2) | (1,−1) | Singleton bucket |
| Shared bucket scan | (2,2,4) | Sorted [(2,0),(0,2)] | Both cyclic comparisons have magnitude 4 |

### 6.4 Final State and Output

Return 4/2 = 2.0. The common center is (1,1).

## 7. Correctness Reasoning

A rectangle's diagonals bisect each other and have equal length, so every rectangle appears in a bucket. Conversely, distinct segments with the same midpoint have no shared endpoint and form the diagonals of a parallelogram. If their lengths are equal, its adjacent sides are perpendicular, so it is a rectangle. The area is half the magnitude of the cross product of the diagonals. In a fixed bucket this magnitude equals the common squared length times the sine of the angular separation, folded into [0,π/2]. Sine increases over that interval. For angles sorted on a circle of circumference π, a minimum folded separation occurs between cyclic neighbors, as any arc between two directions is a sum of consecutive positive gaps. Thus the scan finds the bucket minimum and returning the smallest over the buckets gives the global result.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Insufficient points | [[0,0]] | 0.0 | No diagonal. |
| Diamond | [[1,2],[2,1],[1,0],[0,1]] | 2.0 | Rotation is supported. |
| Large square | [[0,0],[40000,0],[0,40000],[40000,40000]] | 1600000000.0 | Squared lengths exceed int. |
| Several candidates | [[0,1],[2,1],[1,1],[1,0],[2,0]] | 1.0 | Find the minimum valid bucket result. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Look for rotation-invariant rectangle properties and selection of a closest pair within equal diagonal signatures.

### 9.2 Problem-Solving Mental Model

Find a condition both necessary and sufficient for recognizing two diagonal segments. Once grouped, derive how area depends on their angle rather than comparing every pair.

### 9.3 Key Insight to Remember

A matched diagonal bucket turns minimum area into a closest-line-angle problem.

### 9.4 Common Mistakes and Pitfalls

Use doubled midpoints and long products, normalize the vector direction, and include the wraparound comparison.

### 9.5 Interviewer Expectations

Prove the diagonal characterization and justify cyclic neighbor comparisons with the folded angle.

### 9.6 Pattern Transfer

Grouping by midpoint detects parallelograms. Adding equal lengths restricts those candidates to rectangles, and angular properties can further distinguish special cases.

### 9.7 Memory Hook

Group equal diagonals and scan the nearest cyclic angles.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**O(n² + Σ k·log(k+1)) expected.** Group n(n−1)/2 diagonals with expected amortized hash operations. Sort each bucket of k directions and scan cyclic neighbors. The resulting upper bound is O(n² log(n+1)).

### 10.2 Space Complexity

**O(n²) auxiliary.** Store each diagonal once. Temporary sorting buffers are bounded by the largest bucket. **O(1) output.** Return the minimum area as a double.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
| --- | --- | --- |
| Time Complexity | O(n² + Σ k·log(k+1)) expected | Group n(n−1)/2 diagonals with expected amortized hash operations. Sort each bucket of k directions and scan cyclic neighbors. The resulting upper bound is O(n² log(n+1)). |
| Auxiliary Space | O(n²) | Store each diagonal once. Temporary sorting buffers are bounded by the largest bucket. |
| Output Space | O(1) | Return the minimum area as a double. |

## 11. Quick Revision Notes

- Pattern: hash diagonal signatures, then sort angular directions.
- Midpoint uses doubled integer coordinates and the length stays squared.
- Area equals half the magnitude of the diagonal cross product.
- O(n² + Σ k·log(k+1)) expected time, O(n²) auxiliary space.
- Group equal diagonals and scan the nearest cyclic angles.

## 12. References

- [LeetCode 963 — Minimum Area Rectangle II](https://leetcode.com/problems/minimum-area-rectangle-ii/description/)
