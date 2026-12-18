# LeetCode 278 — First Bad Version

## 1. Problem Statement

Given versions 1 through n and an inherited `isBadVersion(version)` API, return the first bad version. Every version from the first bad onward is bad. A bad version is guaranteed to exist. Minimize calls to the API.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 278 |
| Difficulty | Easy |
| Primary Pattern | Binary Search |
| Supporting Patterns | Monotone predicate, lower bound |
| Data Structures | Version bounds |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/first-bad-version/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `n=5, first bad=4` | `4` | Versions 1–3 pass and 4–5 fail. |
| `n=1, first bad=1` | `1` | The only possible answer is already known. |

### Constraints

- `1 ≤ first bad ≤ n ≤ 2³¹−1`. Computing midpoint from the difference avoids integer overflow.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

The predicate has a single false-to-true transition. The first true index can be located with a lower-bound search.

### 2.2 Pattern Recognition

The problem explicitly describes a monotone predicate and prices each evaluation. Searching the transition minimizes worst-case calls asymptotically.

### 2.3 Optimal Strategy

Keep the first bad version in inclusive bounds. Test the lower midpoint. A bad midpoint remains a possible first bad, while a good one rules out itself and all earlier versions.

### 2.4 Why This Approach?

One query determines an entire half of the search. The final singleton requires no extra query given the existence guarantee.

## 3. Interview Explanation

I would treat isBadVersion as a monotone predicate: once it becomes true, every higher version also returns true. The goal is to find the first true version, so I initialize an inclusive search range from one through n. I query the lower midpoint. If it is bad, the answer may be that midpoint or an earlier version, so I keep it as the upper bound. If it is good, every version up through that midpoint is good, and I move the lower bound one past it. The range always contains the first bad version. When only one candidate remains, the guarantee that some bad version exists makes that candidate the answer without another call. This uses logarithmically many predicate calls and constant extra space.

## 4. Step-by-Step Algorithm

1. Set low to 1 and high to n.
2. While low is smaller than high, query the safe midpoint.
3. If the API returns true, set high to mid. Otherwise set low to mid+1.
4. Return the final low.

## 5. Optimal Java Solution

```java
class Solution extends VersionControl {
    public int firstBadVersion(int n) {
        int low = 1;
        int high = n;
        while (low < high) {
            int mid = low + (high - low) / 2;
            if (isBadVersion(mid)) {
                high = mid;
            } else {
                low = mid + 1;
            }
        }
        return low;
    }
}
```

### Code Explanation

The expression `low + (high - low) / 2` stays within range. mid is smaller than high during each iteration, so incrementing it on a good result cannot overflow.

## 6. Detailed Dry Run

### 6.1 Input

`n=8, first bad=6`.

### 6.2 Initial State

The first bad version is inside `[1,8]`.

### 6.3 Execution Trace

| Low | High | Mid | API result | Next range |
| --- | --- | --- | --- | --- |
| 1 | 8 | 4 | false | [5,8] |
| 5 | 8 | 6 | true | [5,6] |
| 5 | 6 | 5 | false | [6,6] |

### 6.4 Final State and Output

Return 6.

## 7. Correctness Reasoning

A good midpoint implies the first bad is strictly greater than it. A bad midpoint implies the first bad is no later than it. Thus either branch preserves the answer. Both branches shrink the interval; existence ensures its final singleton is precisely the first bad version.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| One version | `n=1, bad=1` | `1` | No query needed. |
| All bad | `n=7, bad=1` | `1` | Keep lower candidate on true. |
| Maximum n | `n=2147483647, bad=2147483647` | `2147483647` | Arithmetic stays in range. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

A false-to-true predicate and a request for the earliest occurrence imply a lower bound.

### 9.2 Problem-Solving Mental Model

Ask whether true eliminates the midpoint or only versions to its right.

### 9.3 Key Insight to Remember

A true result is still a candidate and must be retained.

### 9.4 Common Mistakes and Pitfalls

Use an inclusive high boundary and do not exclude a bad midpoint. Avoid computing `(low+high)/2`.

### 9.5 Interviewer Expectations

Show the transition invariant and why n near the signed int maximum remains safe.

### 9.6 Pattern Transfer

Search Insert Position (35) finds the analogous first index meeting an ordered predicate.

### 9.7 Memory Hook

Keep a bad midpoint; skip a good one.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**O(log(n+1)).** Each predicate query shrinks the candidate range by about half. Distinguishing among n possible thresholds requires Ω(log n) yes/no queries in the worst case.

### 10.2 Space Complexity

**O(1) auxiliary.** Store only bounds and a midpoint. **O(1) output.** Return a version number.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | O(log(n+1)) | Each predicate query shrinks the candidate range by about half. Distinguishing among n possible thresholds requires Ω(log n) yes/no queries in the worst case. |
| Auxiliary Space | O(1) | Store only bounds and a midpoint. |
| Output Space | O(1) | Return a version number. |

## 11. Quick Revision Notes

- Pattern: first true binary search.
- Invariant: inclusive bounds hold the first bad version.
- Stop at one candidate without another API call.
- Bounds: O(log(n+1)) calls and O(1) space.
- Hook: true stays, false goes.
- Time O(log(n+1)). Auxiliary space O(1).
- Keep a bad midpoint; skip a good one.

## 12. References

- [LeetCode 278 — First Bad Version](https://leetcode.com/problems/first-bad-version/description/)
