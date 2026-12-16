# LeetCode 983 — Minimum Cost For Tickets

## 1. Problem Statement

Cover every travel day in the sorted list days. You may purchase 1-day, 7-day, or 30-day passes with their corresponding prices in costs. A pass starting on day d covers days d through d+duration−1 inclusive. Return the least total price. Inputs remain unchanged.

### Problem Information

| Attribute | Details |
| --- | --- |
| LeetCode Number | 983 |
| Difficulty | Medium |
| Primary Pattern | Dynamic Programming |
| Supporting Patterns | Rolling pass candidates, FIFO expiry |
| Data Structures | Two queues of pass offers |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/minimum-cost-for-tickets/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| days = [1,4,6,7,8,20], costs = [2,7,15] | 11 | One 7-day pass covers days 4 through 8, with one-day passes on 1 and 20. |
| days = [365], costs = [10,3,20] | 3 | A longer pass can cost less even for one travel day. |

### Constraints

- 1 ≤ days.length ≤ 365 and days contains strictly increasing dates in [1,365].
- costs has three entries in [1,1000], in duration order 1,7,30.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

A pass covering the current travel day can be combined with an optimal earlier prefix ending before that pass starts. Longer pass offers remain eligible across several travel dates, so keep them until expiration.

### 2.2 Pattern Recognition

The decisions cover prefixes of a sorted date list and each option expires after its fixed duration. FIFO queues track candidate costs for passes of the same duration because their start dates and prefix costs are nondecreasing.

### 2.3 Optimal Strategy

For each date, expire old weekly and monthly offers. Add a new offer to each queue using the previous best cost plus that pass's price. Update the best by comparing a one-day purchase with the cheapest active weekly and monthly offers, which are each at the queue front.

### 2.4 Why This Approach?

The scan works on travel days rather than every calendar day, and fixed durations bound the number of simultaneously active offers.

## 3. Interview Explanation

I would process the travel dates in order and let best be the minimum cost of covering all dates before the current one. Buying a pass today creates a candidate equal to best plus its price. A one-day pass only needs to be considered immediately. A seven-day or thirty-day pass remains a candidate until its exclusive expiration date, so I store those options in two queues. The prefix optimum never decreases and each queue uses one fixed price, so its offers are added in nondecreasing cost order. After removing expired entries, the front is the cheapest option of its type. I take the minimum of the two fronts and a one-day purchase. Each offer enters and leaves once, giving linear time over the travel dates.

## 4. Step-by-Step Algorithm

1. Initialize the covered-prefix cost to zero and two empty offer queues.
2. For each date, remove weekly or monthly offers whose exclusive expiry is at most that date.
3. Insert a new offer in each longer-duration queue using the prior prefix cost.
4. Set the prefix cost to the minimum of the cheapest two active offers and the one-day option.
5. Return the prefix cost after all travel days.

## 5. Optimal Java Solution

```java
import java.util.ArrayDeque;

class Solution {
    private record Offer(int expires, int cost) {}

    public int mincostTickets(int[] days, int[] costs) {
        ArrayDeque<Offer> weekly = new ArrayDeque<>();
        ArrayDeque<Offer> monthly = new ArrayDeque<>();
        int best = 0;
        for (int day : days) {
            expire(weekly, day);
            expire(monthly, day);
            weekly.addLast(new Offer(day + 7, best + costs[1]));
            monthly.addLast(new Offer(day + 30, best + costs[2]));
            best = Math.min(best + costs[0],
                    Math.min(weekly.peekFirst().cost(), monthly.peekFirst().cost()));
        }
        return best;
    }

    private void expire(ArrayDeque<Offer> offers, int day) {
        while (!offers.isEmpty() && offers.peekFirst().expires() <= day) {
            offers.removeFirst();
        }
    }
}
```

### Code Explanation

An offer stores the total prefix cost including its pass, not only the pass price. Queue heads are valid and cheapest after expiry removals and today's additions.

## 6. Detailed Dry Run

### 6.1 Input

days = [1,4,6,7,8,20], costs = [2,7,15].

### 6.2 Initial State

Both queues are empty and best = 0.

### 6.3 Execution Trace

| Travel day | One-day candidate | Cheapest active 7-day offer | Cheapest active 30-day offer | New best |
| --- | --- | --- | --- | --- |
| 1 | 2 | 7 | 15 | 2 |
| 4 | 4 | 7 | 15 | 4 |
| 6 | 6 | 7 | 15 | 6 |
| 7 | 8 | 7 | 15 | 7 |
| 8 | 9 | 9, day-1 offer expired | 15 | 9 |
| 20 | 11 | 16, only today's offer | 15 | 11 |

### 6.4 Final State and Output

Return 11.

## 7. Correctness Reasoning

For the prefix through date t, choose an optimal cover and one pass that covers t. Its purchase day can move forward to the first travel day it covers, preserving earlier coverage and its coverage of t. Replacing all purchases needed for dates before that start by their optimal prefix cost and using the pass gives a candidate no more expensive than the cover. Conversely every such candidate covers the prefix. The scan generates these offers on their start date and keeps them until the exclusive end. Prefix optima are nondecreasing as adding travel obligations cannot lower the minimum. Fixed prices thus keep each queue ordered by cost, and its active head is cheapest. Induction establishes the selected minimum at every date.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| One date | [365], [10,3,20] | 3 | A longer pass can be cheapest. |
| Week boundary | [1,7,8], [5,6,30] | 11 | A day-one weekly pass excludes day eight. |
| Sparse travel | [1,31,365], [2,7,15] | 6 | Expired offers never apply to later dates. |
| Mixed passes | [1,4,6,7,8,20], [2,7,15] | 11 | Rolling prefix costs affect new offers. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Look for sorted event dates and fixed-duration coverage options.

### 9.2 Problem-Solving Mental Model

Create each pass offer from the cost before its start and track when it ceases to cover.

### 9.3 Key Insight to Remember

Within one duration, the earliest active offer is cheapest because prior prefix cost cannot fall.

### 9.4 Common Mistakes and Pitfalls

Expire at day+duration, use the old best for today's offers, and avoid assuming costs increase with duration.

### 9.5 Interviewer Expectations

Justify the pass-start normalization and both the queue minimum and window-size bounds.

### 9.6 Pattern Transfer

Rolling offer queues work for other time-window coverage DPs whose candidate costs and expiry dates arrive in order.

### 9.7 Memory Hook

Offer passes today and discard them at exclusive expiry.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**Θ(n).** Process n travel days. Each 7-day and 30-day offer is enqueued once and removed at most once.

### 10.2 Space Complexity

**O(1) relative to n auxiliary.** The queues hold at most 7 and 30 live offers respectively because days are distinct integers and pass durations are fixed. **O(1) output.** Return the minimum total ticket cost.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
| --- | --- | --- |
| Time Complexity | Θ(n) | Process n travel days. Each 7-day and 30-day offer is enqueued once and removed at most once. |
| Auxiliary Space | O(1) relative to n | The queues hold at most 7 and 30 live offers respectively because days are distinct integers and pass durations are fixed. |
| Output Space | O(1) | Return the minimum total ticket cost. |

## 11. Quick Revision Notes

- Pattern: prefix cost DP with duration queues.
- An offer combines the previous prefix cost and one pass.
- Active heads are cheapest in their duration class.
- Θ(n) time, O(1) relative to n auxiliary space.
- Offer passes today and discard them at exclusive expiry.

## 12. References

- [LeetCode 983 — Minimum Cost For Tickets](https://leetcode.com/problems/minimum-cost-for-tickets/description/)
