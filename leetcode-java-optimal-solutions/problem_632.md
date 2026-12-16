# LeetCode 632 — Smallest Range Covering Elements from K Lists

## 1. Problem Statement

Find an inclusive range containing at least one element from every sorted input list. Minimize its width. Among ranges of the same width, return the one with the smaller left endpoint.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 632 |
| Difficulty | Hard |
| Primary Pattern | Sliding Window |
| Supporting Patterns | Bounded integer sweep, list coverage |
| Data Structures | Occurrence buckets and list counts |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/smallest-range-covering-elements-from-k-lists/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `[[1,5],[2,5],[4,6]]` | `[4,5]` | [5,6] also has width one but starts later. |
| `[[1,2,3],[1,2,3]]` | `[1,1]` | Both lists contain one. |

### Constraints

- There are 1 through 3500 nonempty lists with 1 through 50 values each.
- Each value is from −100,000 through 100,000, and the lists are nondecreasing.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

A valid range is a window over value coordinates whose contents include every list label. Counts track which labels remain represented.

### 2.2 Pattern Recognition

The objective is minimum interval coverage of required categories. Bounded integer coordinates provide a sorted sweep with no comparison sorting.

### 2.3 Optimal Strategy

Bucket each occurrence by its value and record the list it came from. Sweep the right endpoint upward, counting list labels. While all lists are covered, compare the current range and remove the left bucket.

### 2.4 Why This Approach?

An occurrence is added and removed at most once, and sweeping numeric positions in order handles the tie rule deterministically.

## 3. Interview Explanation

I would think of every number as a value tagged with its source list. The goal is a small interval that sees all of those tags. Since values lie in a bounded integer range, I put each occurrence into a bucket for its coordinate. Then I sweep the right endpoint across the buckets. Adding a bucket updates per-list counts and tells me when the interval covers every list. Whenever it does, I record its width and move the left boundary forward, removing the occurrences I pass. I stop shrinking just when coverage fails, then continue expanding. Every occurrence is processed at most twice. I explicitly compare left endpoints on equal widths, and I allocate buckets only between the smallest and largest values present.

## 4. Step-by-Step Algorithm

1. Find the overall minimum, maximum, and number of occurrences.
2. Build linked buckets of occurrences for the coordinate span, retaining each occurrence's source list ID.
3. Add each right bucket to the coverage counts. While every list is covered, compare width and tie-left with the best, remove the left bucket, and advance left.
4. Translate the best bucket offsets back into values.

## 5. Optimal Java Solution

```java
import java.util.List;

class Solution {
    public int[] smallestRange(List<List<Integer>> nums) {
        int minimum = Integer.MAX_VALUE;
        int maximum = Integer.MIN_VALUE;
        int occurrences = 0;
        for (List<Integer> list : nums) {
            minimum = Math.min(minimum, list.get(0));
            maximum = Math.max(maximum, list.get(list.size() - 1));
            occurrences += list.size();
        }

        int[] head = new int[maximum - minimum + 1];
        int[] owner = new int[occurrences + 1];
        int[] next = new int[occurrences + 1];
        int entry = 1;
        int listIndex = 0;
        for (List<Integer> list : nums) {
            for (int value : list) {
                int coordinate = value - minimum;
                owner[entry] = listIndex;
                next[entry] = head[coordinate];
                head[coordinate] = entry++;
            }
            listIndex++;
        }

        int[] frequency = new int[nums.size()];
        int covered = 0;
        int left = 0;
        int bestLeft = 0;
        int bestRight = head.length - 1;
        for (int right = 0; right < head.length; right++) {
            for (int index = head[right]; index != 0; index = next[index]) {
                if (frequency[owner[index]]++ == 0) {
                    covered++;
                }
            }
            while (covered == frequency.length) {
                int width = right - left;
                int bestWidth = bestRight - bestLeft;
                if (width < bestWidth || (width == bestWidth && left < bestLeft)) {
                    bestLeft = left;
                    bestRight = right;
                }
                for (int index = head[left]; index != 0; index = next[index]) {
                    if (--frequency[owner[index]] == 0) {
                        covered--;
                    }
                }
                left++;
            }
        }
        return new int[]{minimum + bestLeft, minimum + bestRight};
    }
}
```

### Code Explanation

Slot zero in the occurrence arrays is an empty-link sentinel. Each coordinate may contain multiple occurrences of one list, so counts drop coverage only on the last removal.

## 6. Detailed Dry Run

### 6.1 Input

`nums=[[1,5],[2,5],[4,6]]`.

### 6.2 Initial State

Coordinates 1 through 6 are represented, list counts empty. The full range [1,6] is the initial feasible answer.

```mermaid
flowchart LR
    A["Expand right to cover every list"] --> B["Record width and left endpoint"]
    B --> C["Remove the left coordinate"]
    C -->|"Still covers all lists"| B
    C -->|"A list disappeared"| A
```

### 6.3 Execution Trace

| Right | Successful covering ranges tried | Best afterward |
| --- | --- | --- |
| 4 | [1,4] | [1,4] |
| 5 | [2,5], [3,5], [4,5] | [4,5] |
| 6 | [5,6] | [4,5] by left tie |

### 6.4 Final State and Output

Return `[4,5]`.

## 7. Correctness Reasoning

For each right position, coverage counts equal the occurrences within the current range. The left boundary advances while coverage holds, evaluating every newly feasible shrink. Once removing a left coordinate drops coverage, removing more cannot restore it before right grows. Left coordinates already discarded had a feasible interval ending no later than the current right, so using them again could not improve width. Thus a minimum-width interval is tested, and the explicit tie rule selects its smallest left endpoint.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| One list | `[[−3,5]]` | `[-3,-3]` | Width zero at earliest coordinate. |
| Equal labels across lists | `[[1,1],[1]]` | `[1,1]` | Occurrences from distinct lists. |
| Tie between disjoint windows | `[[1,5],[2,6]]` | `[1,2]` | Smaller left endpoint wins. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

“Cover one from every list” can be tracked with distinct-owner counts.

### 9.2 Problem-Solving Mental Model

Flatten to tagged occurrences and move interval boundaries in order of value.

### 9.3 Key Insight to Remember

The only changes that matter for covered-list count are frequency crossings at zero.

### 9.4 Common Mistakes and Pitfalls

Do not confuse repeated occurrences with coverage of different lists. Compare width before the left tie-break.

### 9.5 Interviewer Expectations

Prove that previously discarded left coordinates cannot produce a better interval later.

### 9.6 Pattern Transfer

Minimum Window Substring (76) shrinks an interval under a different category coverage condition.

### 9.7 Memory Hook

Add coordinates until every list appears, then shrink.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**O(N+U).** N is the total number of occurrences and U is the span from the minimum through maximum coordinate, at most 200,001. Every occurrence enters and leaves the sliding range at most once.

### 10.2 Space Complexity

**O(N+U+k) auxiliary.** Store bucket links for occurrences, bucket heads, and one count per source list. **O(1) output.** Return two endpoints.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | O(N+U) | N is the total number of occurrences and U is the span from the minimum through maximum coordinate, at most 200,001. Every occurrence enters and leaves the sliding range at most once. |
| Auxiliary Space | O(N+U+k) | Store bucket links for occurrences, bucket heads, and one count per source list. |
| Output Space | O(1) | Return two endpoints. |

## 11. Quick Revision Notes

- Pattern is a bounded-coordinate coverage window. Bucket each occurrence with its original list label.
- Time O(N+U). Auxiliary space O(N+U+k).
- Add coordinates until every list appears, then shrink.

## 12. References

- [LeetCode 632 — Smallest Range Covering Elements from K Lists](https://leetcode.com/problems/smallest-range-covering-elements-from-k-lists/description/)
