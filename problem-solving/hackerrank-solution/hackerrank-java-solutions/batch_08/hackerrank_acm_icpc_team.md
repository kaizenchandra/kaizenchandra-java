# Problem 185: ACM ICPC Team

## 1. Problem overview

| Attribute | Details |
|---|---|
| Problem number | 185 |
| Platform | HackerRank |
| Problem title | ACM ICPC Team |
| Difficulty | Easy |
| Category | Bit manipulation |
| Primary pattern | Packed OR and population count per pair |
| Secondary patterns | Pair enumeration, bitsets |
| Data structures | Long-word topic matrix |
| Programming language | Java |
| Java compatibility | Java 17 target, tested on Java 8, 17 and 21 |
| Optimal time complexity | O(nm+n²W) |
| Auxiliary space complexity | O(nW) |
| Problem URL | [Official challenge](https://www.hackerrank.com/challenges/acm-icpc-team/problem) |
| Verification status | Verified |

## 2. Problem statement

Every attendee has a binary string indicating which topics they know. A team consists of two distinct people. Return how many topics the best team knows, followed by the number of unordered teams that attain that maximum.

## 3. Constraints

There are 2–500 attendees and 1–500 topics. A single 64-bit value cannot hold every possible knowledge profile. The number of unordered pairs is at most 124,750.

## 4. Input and output format

### Input format

Read n and m, then one m-character binary string per attendee.

### Output format

Return a two-element list of maximum coverage and number of best teams. The starter prints the values on separate lines.

### Function signature

```java
public static List<Integer> acmTeam(List<String> topic)
```

### Sample input

Official sample.

```text
4 5
10101
11100
11010
00101
```

### Sample output

```text
5
2
```

### Sample explanation

Two different pairs cover all five topics in the official example, so the outputs are 5 and 2.

## 5. Interview explanation

One team knows a topic if either member knows it, so its coverage is the bitwise OR of their profiles. I pack each profile into as many sixty-four-bit words as it needs, then enumerate only unordered pairs. For each word I OR the pair's masks and use a population count, adding across words. As I see a new maximum I replace the best value and reset the team count to one. If a pair ties, I increment the count. Pair enumeration is practical with at most five hundred attendees, and word packing reduces the work of each pair to at most eight words. It also keeps repeated profiles as distinct people, as the pairing contract requires. The score counts shared topics only once, and the outer loop counts each team once by requiring the second ID to be larger.

## 6. Algorithmic intuition and pattern recognition

Set union is a bitwise operation on topic occupancy. Packing amortizes many column checks into each machine-word operation.

## 7. Approach 1 — Brute-force solution

### Intuition

For every pair compare every topic character explicitly.

### Algorithm

1. Visit every pair of attendee indices with i<j.
2. For each topic count one if either person knows it.
3. Update the best coverage and number of ties.

### Pseudocode

```text
for i<j:
    score = count t with topic[i][t]=='1' or topic[j][t]=='1'
    update maximum and tally
```

### Complexity

Time O(n²m). Auxiliary space O(1).

### Limitations

The raw comparison checks up to 500 characters per pair.

## 8. Approach 2 — Improved solution

Use a BitSet for each profile, OR temporary copies for each pair and call cardinality.

Time O(nm+n²W). Auxiliary space O(nW). This fits the same packed model but may allocate temporary pair masks. Primitive words permit OR and count without retaining unions.

## 9. Approach 3 — Optimal solution

### 9.1 Core insight

For every pair, sum the set bits in the OR of the corresponding words.

### 9.2 Algorithm

1. Pack each attendee's binary profile into little indexed groups of 64 topic bits.
2. Visit every unordered attendee pair.
3. Sum Long.bitCount of each pairwise OR word.
4. Reset the tally on a new best and increment it on ties.

### 9.3 Data structure selection

Each attendee stores W words. The last word's unfilled bits remain zero.

### 9.4 Pseudocode

```text
pack all knowledge strings
for i<j:
    coverage = sum popcount(word[i][k] OR word[j][k])
    if coverage > best: best=coverage; count=1
    else if equal best: count++
```

### 9.5 Algorithm visualization

Section 12 traces two equally strong teams discovered while enumerating pairs.

## 10. Optimal Java code solution

Replace the supplied `Result` class with the class below. Put its imports with the starter imports and retain the supplied driver.

```java
import java.util.*;

class Result {
    public static List<Integer> acmTeam(List<String> topic) {
        int people = topic.size();
        int width = topic.get(0).length();
        int words = (width + Long.SIZE - 1) / Long.SIZE;
        long[][] known = new long[people][words];
        int person = 0;
        for (String topics : topic) {
            for (int i = 0; i < width; i++) {
                if (topics.charAt(i) == '1') {
                    known[person][i / Long.SIZE] |= 1L << (i % Long.SIZE);
                }
            }
            person++;
        }

        int maximum = -1;
        int teams = 0;
        for (int i = 0; i < people; i++) {
            for (int j = i + 1; j < people; j++) {
                int covered = 0;
                for (int word = 0; word < words; word++) {
                    covered += Long.bitCount(known[i][word] | known[j][word]);
                }
                if (covered > maximum) {
                    maximum = covered;
                    teams = 1;
                } else if (covered == maximum) {
                    teams++;
                }
            }
        }
        return Arrays.asList(maximum, teams);
    }
}
```

## 11. Code walkthrough

- Use 1L when setting a bit so offsets above 31 work.
- Only i<j is visited, so person order does not duplicate teams.
- Initializing maximum below zero correctly counts all-zero pairs.

## 12. Detailed dry run

### Input

```text
4 4
1001
0110
0011
1100
```

### Initial state

Each four-character string fits one packed word. The team maximum starts below zero.

### Step-by-step execution

| Step | Current element/state | Operation | Updated state | Result |
|---:|---|---|---|---|
| 1 | Pair 1,2 | Union covers all four | Maximum 4, count 1 | Best set |
| 2 | Pairs 1,3 and 1,4 | Coverage 3 each | No tally update | 4,1 |
| 3 | Pairs 2,3 and 2,4 | Coverage 3 each | No tally update | 4,1 |
| 4 | Pair 3,4 | Union covers all four | Count rises to 2 | 4,2 |

### Final output

```text
4
2
```

## 13. Proof of correctness

Each set bit in a person's words identifies exactly one known topic. OR sets a bit precisely when at least one member knows that topic. Words represent disjoint ranges, so summing their popcounts equals the team's coverage. The loops visit each unordered pair exactly once. Maintaining the largest coverage and how many processed pairs equal it yields both requested results at termination.

## 14. Time and space complexity analysis

### Time complexity

n is the number of attendees, m the topics and W=ceil(m/64). Packing costs O(nm); all pairwise word unions cost O(n²W).

### Space complexity

Packed profiles take O(nW) auxiliary words and counters are scalar. The two-element result is separate.

### Approach comparison

| Approach | Time | Auxiliary space | Trade-off |
|---|---|---|---|
| Baseline | O(n²m) | O(1) | Straightforward pairwise definition |
| BitSet pair unions | O(nm+n²W) | O(nW) | Convenient library representation |
| Recommended | O(nm+n²W) | O(nW) | Evaluates each team without allocating a combined profile |

## 15. Edge cases and boundary conditions

- For n=2 there is exactly one team.
- All-zero profiles still produce a valid maximum and every pair ties.
- A topic can be at bit position 63 or in a later word.

## 16. Test cases and expected results

The fixtures below ran locally on all three Java runtimes. Input and output cells preserve line order.

| Test case | Input | Expected output | Purpose | Verification |
|---|---|---|---|---|
| TC01 | 4 5<br>10101<br>11100<br>11010<br>00101 | 5<br>2 | Official sample | TESTED |
| TC02 | 2 3<br>000<br>000 | 0<br>1 | Two people know nothing | TESTED |
| TC03 | 3 2<br>10<br>10<br>10 | 1<br>3 | Three identical attendees | TESTED |
| TC04 | 2 5<br>10001<br>01110 | 5<br>1 | Two complementary profiles | TESTED |
| TC05 | 4 4<br>1001<br>0110<br>0011<br>1100 | 4<br>2 | Detailed dry run | TESTED |
| TC06 | Maximum packed words and number of teams (generated) | 0<br>124750 | Maximum packed words and number of teams | TESTED |

## 17. Common mistakes and interview pitfalls

- Using XOR incorrectly discards topics known by both members.
- Breaking out at coverage m omits other teams that tie.
- Counting both (i,j) and (j,i) doubles the answer.

## 18. Interview follow-up questions and answers

- **Could repeated profile masks be grouped?** Yes, compute scores between distinct profiles and weight by the product of multiplicities or choose-two within a group.
- **Can you find all maximizing teams?** Store two indices for each tied best pair and clear the list when a new best appears.
- **What if teams require more than two people?** Pair enumeration no longer suffices; the selection becomes a coverage problem over larger subsets.

## 19. Key takeaways and revision notes

Use OR for known-topic union, popcount for coverage and an unordered-pair tally for ties.

- Time O(nm+n²W).
- Auxiliary space O(nW).

## 20. References and validation status

- Official specification and Java starter. [HackerRank — ACM ICPC Team](https://www.hackerrank.com/challenges/acm-icpc-team/problem)
- **VERIFIED**. The public statement and Java submission contract agree for the implemented behavior.
- **COMPILED**. JDK 17 compiled the code in Java 8 and Java 17 release modes.
- **TESTED**. 1 official sample or worked-example fixture(s), 3 additional fixture(s), the dry run and 1 stress or numeric-width fixture(s) passed on each of Java 8, 17 and 21.
- **DIFFERENTIAL_TESTED**. 100 generated comparisons passed on each JVM with seed 1729. The reference used character-by-character topic coverage for every unordered pair.
- HackerRank acceptance **UNVERIFIED**. No platform submission was made.
