# LeetCode 1854 — Maximum Population Year

## 1. Problem Statement

A log [birth,death] means the person contributes to population from birth through death−1, inclusive. Return the earliest year when population is highest. The logs remain unchanged.

### Problem Information

| Attribute | Details |
| --- | --- |
| LeetCode Number | 1854 |
| Difficulty | Easy |
| Primary Pattern | Difference Array |
| Supporting Patterns | Prefix sum, sweep line |
| Data Structures | Bounded year-event array |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/maximum-population-year/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| [[1950,1961],[1960,1971],[1970,1981]] | 1960 | Population reaches two first in 1960 and again in 1970. |
| [[1993,1999],[2000,2010]] | 1993 | Two separate intervals have population one and the earlier year wins. |

### Constraints

- 1 ≤ logs.length ≤ 100, and every log satisfies 1950 ≤ birth < death ≤ 2050.
- The fixed year span permits a direct difference array. No person contributes in 2050.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

A person's contribution changes only at birth and death. Apply a +1 event at birth and −1 at death, then reconstruct the population using cumulative sums.

### 2.2 Pattern Recognition

The input consists of overlapping half-open ranges and asks for the largest number of covering ranges. A sweep of boundary changes avoids updating every year in each lifespan.

### 2.3 Optimal Strategy

Accumulate births and deaths in year buckets shifted by 1950. Scan in ascending year order, adding each year's delta to the running population. Update the saved year only when population exceeds the previous maximum.

### 2.4 Why This Approach?

Both event creation and the scan are linear in their input sizes, and keeping the earliest tied year requires no second pass.

## 3. Interview Explanation

I would treat every person's years alive as a half-open interval from birth to death. The running population increases by one at the birth year and decreases by one at the death year. I put those changes into a difference array indexed by the year minus nineteen fifty. Then I scan the years chronologically and add the current delta before evaluating that year's population. That correctly includes people born in the year and excludes people who die in it. I update the answer only on a strictly larger population, so the first year at any maximum remains selected. The work is linear in the number of logs plus the small fixed span of years, and the difference array uses only that span.

## 4. Step-by-Step Algorithm

1. Allocate one delta slot for each year from 1950 through 2050.
2. For each log, increment the birth slot and decrement the death slot.
3. Start the running population and best population at zero.
4. Scan year slots in increasing order, update the population by the delta, and replace the best year only for a larger count.
5. Return the saved year.

## 5. Optimal Java Solution

```java
class Solution {
    public int maximumPopulation(int[][] logs) {
        final int firstYear = 1950;
        int[] delta = new int[101];
        for (int[] log : logs) {
            delta[log[0] - firstYear]++;
            delta[log[1] - firstYear]--;
        }
        int population = 0;
        int maximum = 0;
        int bestYear = firstYear;
        for (int i = 0; i < delta.length; i++) {
            population += delta[i];
            if (population > maximum) {
                maximum = population;
                bestYear = firstYear + i;
            }
        }
        return bestYear;
    }
}
```

### Code Explanation

Both endpoints map with the same 1950 offset. The negative event occurs at death itself, making the contribution half-open. Positive lifespans guarantee some year improves on the initial zero.

## 6. Detailed Dry Run

### 6.1 Input

logs = [[1950,1961],[1960,1971],[1970,1981]].

### 6.2 Initial State

The event array has +1 at 1950,1960,1970 and −1 at 1961,1971,1981.

### 6.3 Execution Trace

| Year with an event | Delta | Population after | Earliest best |
| --- | --- | --- | --- |
| 1950 | +1 | 1 | 1950 |
| 1960 | +1 | 2 | 1960 |
| 1961 | −1 | 1 | 1960 |
| 1970 | +1 | 2 | 1960 |
| 1971 | −1 | 1 | 1960 |
| 1981 | −1 | 0 | 1960 |

### 6.4 Final State and Output

Return 1960. Years between events have unchanged population.

## 7. Correctness Reasoning

A log's +1 and −1 events sum to one in each prefix at years birth through death−1, and to zero in all other prefixes. Summing all deltas cumulatively therefore yields the exact population of each year. The increasing scan visits the earliest occurrence of any population first, and strict replacement prevents a later tie from replacing it. Thus the saved year is the requested one.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| One year alive | [[2049,2050]] | 2049 | Maximum endpoint excluded. |
| Touching lifespans | [[1950,1951],[1951,1952]] | 1950 | Death year is not counted. |
| Same birth | [[2000,2002],[2000,2001]] | 2000 | Deltas combine at a shared year. |
| Separated peaks | [[1993,1999],[2000,2010]] | 1993 | Earliest tie wins. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Look for interval overlap counts, small discrete years, and an earliest maximum tie rule.

### 9.2 Problem-Solving Mental Model

Represent each contribution by when it begins and stops rather than by enumerating its internal years.

### 9.3 Key Insight to Remember

Apply the death subtraction before considering population in that same year.

### 9.4 Common Mistakes and Pitfalls

Use death instead of death−1 for the removal event and update saved year only on strict improvement.

### 9.5 Interviewer Expectations

Explain half-open range semantics and why a chronological scan resolves ties.

### 9.6 Pattern Transfer

Difference arrays count overlapping bookings, policy periods, and other intervals over bounded discrete timelines.

### 9.7 Memory Hook

Birth adds, death removes, and the first peak wins.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**Θ(p+Y).** Add two events per person across p logs and scan the Y=101 year buckets.

### 10.2 Space Complexity

**O(Y) auxiliary.** One signed counter per year including the final death-only boundary. **O(1) output.** Return the earliest maximum-population year.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
| --- | --- | --- |
| Time Complexity | Θ(p+Y) | Add two events per person across p logs and scan the Y=101 year buckets. |
| Auxiliary Space | O(Y) | One signed counter per year including the final death-only boundary. |
| Output Space | O(1) | Return the earliest maximum-population year. |

## 11. Quick Revision Notes

- Pattern: year events plus cumulative population.
- Use half-open intervals [birth,death).
- Strict updates preserve the earliest maximum.
- Θ(p+Y) time, O(Y) auxiliary space.
- Birth adds, death removes, and the first peak wins.

## 12. References

- [LeetCode 1854 — Maximum Population Year](https://leetcode.com/problems/maximum-population-year/description/)
