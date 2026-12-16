# LeetCode 332 — Reconstruct Itinerary

## 1. Problem Statement

Each ticket is one directed flight from its departure airport to its arrival airport. Return an airport sequence starting at JFK that uses every ticket exactly once. If there are several valid routes, choose the lexicographically smallest. Repeated airport pairs still represent separate usable tickets. The input stays unchanged.

### Problem Information

| Attribute | Details |
| --- | --- |
| LeetCode Number | 332 |
| Difficulty | Hard |
| Primary Pattern | Hierholzer's Algorithm |
| Supporting Patterns | Radix sorting, directed multigraph, iterative DFS |
| Data Structures | Destination deques, traversal stack and reverse route |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/reconstruct-itinerary/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| [["JFK","KUL"],["JFK","NRT"],["NRT","JFK"]] | ["JFK","NRT","JFK","KUL"] | KUL is lexically smaller but must be visited last to use the other tickets. |
| [["JFK","SFO"],["SFO","ATL"]] | ["JFK","SFO","ATL"] | The path is forced. |

### Constraints

- 1 ≤ tickets.size ≤ 300 and every ticket has two three-letter uppercase airport codes.
- The departure and arrival differ. A valid itinerary starting at JFK is guaranteed. Fixed-width labels permit linear radix sorting by destination.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

Using each directed edge once asks for an Euler trail. An apparently attractive edge can reach the eventual endpoint too early, so commit vertices to the itinerary only when their remaining departures are exhausted. Reverse this completion order.

### 2.2 Pattern Recognition

The resource is each ticket rather than each airport, and airports may be revisited. This is an Euler-trail construction with lexicographic edge selection, not an ordinary visited-vertex path problem.

### 2.3 Optimal Strategy

Sort copied ticket rows by destination using three stable counting passes. Append all departures to per-airport destination deques in that order. From JFK, walk by taking the smallest remaining departure, pushing its destination. When a stack top has no departure, pop it to a reverse list. Reverse that list for the answer.

### 2.4 Why This Approach?

Hierholzer's postorder defers terminal segments until any required cycles have been spliced into the route. Fixed-length radix sorting avoids paying a comparison sort or heap cost per departure.

## 3. Interview Explanation

I would view airports as vertices and tickets as directed edges, including repeated edges. The itinerary is an Euler trail because every edge has to be used exactly once. I put each airport's departures in lexical destination order. Then I use Hierholzer's algorithm with a stack. When the top airport has an unused departure, I take the smallest one and push its destination. When it has none, I pop the top into a reverse route. That postorder construction is important because the smallest departure might enter a terminal portion that has to be placed later. After reversing, I get a valid itinerary with the smallest feasible choices. The airport codes are fixed-width, so three stable counting passes give the departure ordering in linear time.

## 4. Step-by-Step Algorithm

1. Copy the ticket references and stably sort them by destination from the last letter to the first.
2. In that order append each destination into the originating airport's deque.
3. Initialize a traversal stack with JFK.
4. If the current top has a remaining destination, remove its earliest entry and push it. Otherwise pop the airport to the reversed itinerary.
5. Reverse the completed itinerary and return it.

## 5. Optimal Java Solution

```java
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

class Solution {
    public List<String> findItinerary(List<List<String>> tickets) {
        String[][] flights = new String[tickets.size()][];
        int index = 0;
        for (List<String> ticket : tickets) {
            flights[index++] = new String[]{ticket.get(0), ticket.get(1)};
        }
        String[][] buffer = new String[flights.length][];
        for (int pos = 2; pos >= 0; pos--) {
            int[] starts = new int[27];
            for (String[] flight : flights) {
                starts[flight[1].charAt(pos) - 'A' + 1]++;
            }
            for (int letter = 1; letter < starts.length; letter++) {
                starts[letter] += starts[letter - 1];
            }
            for (String[] flight : flights) {
                buffer[starts[flight[1].charAt(pos) - 'A']++] = flight;
            }
            String[][] swap = flights;
            flights = buffer;
            buffer = swap;
        }
        Map<String, ArrayDeque<String>> departures = new HashMap<>();
        for (String[] flight : flights) {
            departures.computeIfAbsent(flight[0], ignored -> new ArrayDeque<>()).addLast(flight[1]);
        }

        ArrayDeque<String> stack = new ArrayDeque<>();
        List<String> reverse = new ArrayList<>(flights.length + 1);
        stack.push("JFK");
        while (!stack.isEmpty()) {
            ArrayDeque<String> choices = departures.get(stack.peek());
            if (choices != null && !choices.isEmpty()) {
                stack.push(choices.removeFirst());
            } else {
                reverse.add(stack.pop());
            }
        }
        Collections.reverse(reverse);
        return reverse;
    }
}
```

### Code Explanation

Each adjacency deque entry corresponds to a ticket, even when two entries are identical strings. The route stack tracks occurrences, not visited identities. The counting pass maps letters to offset slots and uses starting indices for stable placement.

## 6. Detailed Dry Run

### 6.1 Input

tickets = [["JFK","KUL"],["JFK","NRT"],["NRT","JFK"]].

### 6.2 Initial State

JFK deque is [KUL,NRT], NRT deque is [JFK]. The stack starts with JFK and the reverse route is empty.

```mermaid
flowchart LR
    A["JFK"] -->|first trial, finalized last| K["KUL"]
    A -->|route's first flight| N["NRT"]
    N -->|return flight| A
```

### 6.3 Execution Trace

| Top before operation | Action | Stack bottom first | Reverse route |
| --- | --- | --- | --- |
| JFK | Consume KUL | [JFK,KUL] | [] |
| KUL | No departure, pop | [JFK] | [KUL] |
| JFK | Consume NRT | [JFK,NRT] | [KUL] |
| NRT | Consume JFK | [JFK,NRT,JFK] | [KUL] |
| JFK | Pop | [JFK,NRT] | [KUL,JFK] |
| NRT | Pop | [JFK] | [KUL,JFK,NRT] |
| JFK | Pop | [] | [KUL,JFK,NRT,JFK] |

### 6.4 Final State and Output

Reverse to obtain ["JFK","NRT","JFK","KUL"]. Each ticket appears exactly once and taking KUL first cannot complete a route.

## 7. Correctness Reasoning

Consider the smallest available edge e=(u,v) in a residual graph that admits an Euler trail from u. If a complete trail can start with e, the remaining edges are reachable from v and the traversal started by that edge consumes all of them. The reversed route then starts with e and has an optimal suffix by induction. If e cannot start a complete trail, deleting it must separate a nonempty edge component on u's side from v's side. The residual degree conditions for a trail starting at v already follow from deleting e, so lack of weak connectivity is the only obstruction. Every valid route must first exhaust the u-side as a trail returning to u, then use e and finish the v-side. The algorithm visits and finalizes the v-side first into the reversed route, then handles the u-side. Induction gives a valid, lexicographically smallest trail in each part and hence in the full route. The stack emulates that postorder traversal and consumes each ticket entry once.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| One flight | [["JFK","AAA"]] | ["JFK","AAA"] | Minimum itinerary. |
| Lexical dead end | [["JFK","KUL"],["JFK","NRT"],["NRT","JFK"]] | ["JFK","NRT","JFK","KUL"] | Postorder postpones the dead end. |
| Duplicate flight | [["JFK","AAA"],["AAA","JFK"],["JFK","AAA"]] | ["JFK","AAA","JFK","AAA"] | Every duplicate is used. |
| Circuit | [["JFK","BBB"],["BBB","JFK"],["JFK","AAA"],["AAA","JFK"]] | ["JFK","AAA","JFK","BBB","JFK"] | Lexicographic order among feasible cycles. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Look for every edge exactly once, a fixed start, and lexical ordering among feasible routes.

### 9.2 Problem-Solving Mental Model

Build the smallest feasible Euler trail by consuming edges in order but committing vertices only on exhaustion.

### 9.3 Key Insight to Remember

The reverse route can record a dead end first and place it at the end of the final itinerary.

### 9.4 Common Mistakes and Pitfalls

Do not deduplicate tickets, do not mark airports permanently visited, and reverse the finishing order.

### 9.5 Interviewer Expectations

Discuss Euler feasibility, how postorder splices cycles, and why smallest available departures produce smallest feasible choices.

### 9.6 Pattern Transfer

Hierholzer applies to other tasks that arrange all directed pairs into a continuous chain, with a sorting step when a lexical order is required.

### 9.7 Memory Hook

Take the smallest ticket and record airports on exhaustion.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**O(E) expected and amortized.** Copy E tickets, perform three stable 26-letter counting passes, and consume each edge once. Hash map lookups use expected constant time and deque resizing is amortized.

### 10.2 Space Complexity

**O(E) auxiliary.** Store the copied ticket references, radix scratch space, adjacency entries, and traversal stack. Three-character airport codes have fixed size. **O(E) output.** The route contains E+1 airport references.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
| --- | --- | --- |
| Time Complexity | O(E) expected and amortized | Copy E tickets, perform three stable 26-letter counting passes, and consume each edge once. Hash map lookups use expected constant time and deque resizing is amortized. |
| Auxiliary Space | O(E) | Store the copied ticket references, radix scratch space, adjacency entries, and traversal stack. Three-character airport codes have fixed size. |
| Output Space | O(E) | The route contains E+1 airport references. |

## 11. Quick Revision Notes

- Pattern: order departures then run iterative Hierholzer.
- Maintain edge multiplicity, not a vertex visited set.
- Reverse pop order to obtain the route.
- O(E) expected and amortized time, O(E) auxiliary space.
- Take the smallest ticket and record airports on exhaustion.

## 12. References

- [LeetCode 332 — Reconstruct Itinerary](https://leetcode.com/problems/reconstruct-itinerary/description/)
