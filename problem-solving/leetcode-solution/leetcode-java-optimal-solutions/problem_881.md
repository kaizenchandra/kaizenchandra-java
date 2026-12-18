# LeetCode 881 — Boats to Save People

## 1. Problem Statement

Each boat holds at most two people with combined weight at most limit. Each person's own weight is within limit. Return the fewest boats needed for everyone. The array is preserved.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 881 |
| Difficulty | Medium |
| Primary Pattern | Two Pointers |
| Supporting Patterns | Greedy pairing, bounded frequency sweep |
| Data Structures | Weight counts |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/boats-to-save-people/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `people=[3,2,2,1], limit=3` | `3` | Pair 1 and 2, then seat the other 2 and the 3 alone. |
| `people=[1,2], limit=3` | `1` | They can share. |

### Constraints

- There are 1 through 50,000 people. Each weight is at least one and at most limit, and `limit ≤ 30,000`.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

The heaviest person must use a seat in some boat. If even the lightest cannot fit with them, nobody can. Otherwise pairing those two is safe by exchange.

### 2.2 Pattern Recognition

Two-person capacity and a one-dimensional weight limit suggest pairing opposite extremes. The bounded weights can be consumed from direct-address counts.

### 2.3 Optimal Strategy

Count each weight, track the lightest and heaviest remaining weight, and always allocate one boat to the heaviest. Also consume the lightest when they fit together and a second person remains.

### 2.4 Why This Approach?

The frequency boundaries act like sorted two pointers without sorting or overwriting the input. Every iteration finalizes one boat that can be part of an optimum.

## 3. Interview Explanation

I would focus on the heaviest person who has not boarded, because they are the hardest to pair. I compare their weight with the lightest remaining person. If they cannot fit together, the heaviest person has to ride alone. If they do fit, I can pair them without losing optimality. For example, if the two were paired separately in another optimal solution, I can combine the heaviest and lightest and pair their former partners, which also fit because neither former partner is heavier than the heaviest. I keep counts of all possible weights and move two pointers through the nonempty buckets. Each person is consumed exactly once. The time is linear in the people plus the weight range, and the count table uses that range in space.

## 4. Step-by-Step Algorithm

1. Count people by weight. Initialize weight boundaries to one and limit.
2. Advance both boundaries over empty weight buckets as needed.
3. Remove one heaviest person and allocate a boat.
4. If another person remains and the lightest fits with the removed heaviest, remove the lightest too.
5. Continue until no people remain.

## 5. Optimal Java Solution

```java
class Solution {
    public int numRescueBoats(int[] people, int limit) {
        int[] count = new int[limit + 1];
        for (int weight : people) {
            count[weight]++;
        }

        int light = 1;
        int heavy = limit;
        int remaining = people.length;
        int boats = 0;
        while (remaining > 0) {
            while (count[light] == 0) {
                light++;
            }
            while (count[heavy] == 0) {
                heavy--;
            }
            count[heavy]--;
            remaining--;
            if (remaining > 0 && light + heavy <= limit) {
                count[light]--;
                remaining--;
            }
            boats++;
        }
        return boats;
    }
}
```

### Code Explanation

If both pointers are at the same weight, checking the remaining count after the first removal prevents seating the same person twice. When two people remain at that weight, both removals are valid.

## 6. Detailed Dry Run

### 6.1 Input

`people=[3,2,2,1], limit=3`.

### 6.2 Initial State

Counts are 1→1, 2→2, 3→1; four people remain.

### 6.3 Execution Trace

| Heaviest | Lightest candidate | Pair? | Remaining weights | Boats |
| --- | --- | --- | --- | --- |
| 3 | 1 | No, total 4 | [1,2,2] | 1 |
| 2 | 1 | Yes, total 3 | [2] | 2 |
| 2 | None after removing heaviest | No | [] | 3 |

### 6.4 Final State and Output

Return 3.

## 7. Correctness Reasoning

If the heaviest and lightest do not fit, the heaviest cannot share any boat. Otherwise take an optimum. If they are not already paired, replacing the two boats containing them by their shared boat and a boat for any former partners is feasible: when there are two partners, the former partner of the lightest weighs no more than the heaviest, so the two partners fit because the other originally fit with the heaviest. With only one partner it can ride alone, and if both rode alone the pairing improves the schedule. Hence every greedy boat is consistent with a minimum solution.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Singleton | `[3],3` | `1` | No double use. |
| All equal fit | `[2,2,2],4` | `2` | One pair and one single. |
| No pairs fit | `[3,3],5` | `2` | Heaviest must ride alone. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

At most two riders and each person's feasibility depends only on combined weight.

### 9.2 Problem-Solving Mental Model

Find the hardest remaining person and test them against the easiest partner.

### 9.3 Key Insight to Remember

Failure with the lightest makes every other partner impossible.

### 9.4 Common Mistakes and Pitfalls

Do not pair more than two people and consume the heaviest before checking availability of a second rider.

### 9.5 Interviewer Expectations

Prove the matching exchange and account for the bounded weight sweep.

### 9.6 Pattern Transfer

Assign Cookies (455) also uses an exchange to match sorted thresholds.

### 9.7 Memory Hook

Seat the heaviest and add the lightest if they fit.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**O(n+W).** Count n people, move both weight pointers through at most W=limit labels, and consume each person once.

### 10.2 Space Complexity

**O(W) auxiliary.** Store one count per possible weight. **O(1) output.** Return the boat count.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | O(n+W) | Count n people, move both weight pointers through at most W=limit labels, and consume each person once. |
| Auxiliary Space | O(W) | Store one count per possible weight. |
| Output Space | O(1) | Return the boat count. |

## 11. Quick Revision Notes

- Pattern is two-pointer greedy pairing.
- Frequency buckets provide the ordered endpoints.
- Time O(n+W). Auxiliary space O(W).
- Seat the heaviest and add the lightest if they fit.

## 12. References

- [LeetCode 881 — Boats to Save People](https://leetcode.com/problems/boats-to-save-people/description/)
