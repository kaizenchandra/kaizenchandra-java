# Problem 137: Flatland Space Stations

## 1. Problem overview

| Attribute | Details |
|---|---|
| Problem number | 137 |
| Platform | HackerRank |
| Problem title | Flatland Space Stations |
| Difficulty | Easy |
| Category | Arrays |
| Primary pattern | Maximum distance between marked positions |
| Secondary patterns | Gap midpoint and boundary distances |
| Data structures | Boolean occupancy array |
| Programming language | Java |
| Java compatibility | Java 17 target, tested on Java 8, 17 and 21 |
| Optimal time complexity | O(n+m) |
| Auxiliary space complexity | O(n) |
| Problem URL | [Official challenge](https://www.hackerrank.com/challenges/flatland-space-stations/problem) |
| Verification status | Verified |

## 2. Problem statement

Cities occupy positions 0 through n−1 along a line, and some cities have space stations. Find the greatest over all cities of the distance to their nearest station.

## 3. Constraints

There are 1–100,000 cities and 1≤m≤n distinct station positions, supplied in arbitrary order. There is always at least one station.

## 4. Input and output format

### Input format

Read n and m, then m zero-based station coordinates.

### Output format

Return the greatest nearest-station distance as int.

### Function signature

```java
static int flatlandSpaceStations(int n, int[] c)
```

### Sample input

Official sample.

```text
5 2
0 4
```

### Sample output

```text
2
```

### Sample explanation

Stations at 0 and 4 leave city 2 farthest from a station, at distance 2.

## 5. Interview explanation

I look at the gaps between consecutive stations, plus the intervals before the first and after the last station. Inside a gap between stations at a and b, the nearest distance is the smaller of the distances to those endpoints. Its maximum over integer positions is floor of half the gap. Before the first station or after the last, the farthest city is the city at the edge of the map. The station list is unsorted, but the number of cities is bounded, so I mark stations in a Boolean array and scan city indices in order. That gives deterministic linear work in the number of cities plus stations, and I only need the last station index while scanning.

## 6. Algorithmic intuition and pattern recognition

Nearest distance changes predictably between consecutive marked points. Each gap reduces to its width, and the two boundary gaps are one-sided.

## 7. Approach 1 — Brute-force solution

### Intuition

For each city, scan all stations to find the nearest one.

### Algorithm

1. Enumerate all city indices.
2. Compute the distance to every station.
3. Track the maximum of those local minima.

### Pseudocode

```text
for city in 0..n-1:
    answer = max(answer, min(abs(city-station) for all stations))
```

### Complexity

Time O(nm). Auxiliary space O(1).

### Limitations

Even stations at every city would cause unnecessary comparisons.

## 8. Approach 2 — Improved solution

Sort a copy of the station positions and scan their gaps.

Time O(m log(m+1)). Auxiliary space O(m). Sorting is often faster for a sparse station list and a huge coordinate universe. The occupancy scan exploits the stated city bound.

## 9. Approach 3 — Optimal solution

### 9.1 Core insight

Internal gaps contribute floor(gap/2). An edge gap contributes its full distance from the nearest station to that boundary.

### 9.2 Algorithm

1. Mark each station index in a Boolean array.
2. Scan upward, comparing each station with its predecessor.
3. For the first station include its distance from index zero.
4. After the scan include the distance from the last station to n−1.

### 9.3 Data structure selection

Occupancy entries turn the unsorted positions into an ordered scan without changing the input array.

### 9.4 Pseudocode

```text
last = absent
for marked city in increasing order:
    candidate = city if last absent else (city-last) div 2
    update answer
    last = city
return max(answer,n-1-last)
```

### 9.5 Algorithm visualization

Section 12 traces the first uncovered interval, an interior gap and the trailing interval.

## 10. Optimal Java code solution

Paste the method into the supplied `Solution` class, retaining the input and output driver.

```java
static int flatlandSpaceStations(int n, int[] c) {
    boolean[] station = new boolean[n];
    for (int position : c) {
        station[position] = true;
    }
    int previous = -1;
    int answer = 0;
    for (int city = 0; city < n; city++) {
        if (station[city]) {
            int farthest = previous < 0 ? city : (city - previous) / 2;
            answer = Math.max(answer, farthest);
            previous = city;
        }
    }
    return Math.max(answer, n - 1 - previous);
}
```

## 11. Code walkthrough

- The predecessor sentinel distinguishes the first station from an ordinary gap.
- Integer division gives the best interior distance over integral cities.
- The last subtraction uses the zero-based final city.

## 12. Detailed dry run

### Input

```text
12 3
8 2 5
```

### Initial state

The occupied cities are 2, 5 and 8. The previous station is unset.

### Step-by-step execution

| Step | Current element/state | Operation | Updated state | Result |
|---:|---|---|---|---|
| 1 | Station 2 | Check gap from boundary at 0 | Candidate 2 | 2 |
| 2 | Station 5 | Check internal gap 5−2 | Candidate floor(3/2)=1 | 2 |
| 3 | Station 8 | Check internal gap 8−5 | Candidate 1 | 2 |
| 4 | End city 11 | Check tail after station 8 | Candidate 3 | 3 |

### Final output

```text
3
```

## 13. Proof of correctness

A city between consecutive stations cannot have a closer station outside their interval, because any outside station is beyond one endpoint. The nearest distance within the interval is maxed at one of the middle cities and equals floor(gap/2). Outside the extreme stations the nearest distance increases toward the corresponding city boundary. The scan checks all these disjoint cases, so its maximum is the required distance.

## 14. Time and space complexity analysis

### Time complexity

For n cities and m stations, marking costs O(m) and scanning costs O(n). Array initialization is O(n).

### Space complexity

The occupancy array uses O(n) auxiliary space, separate from the station array passed in.

### Approach comparison

| Approach | Time | Auxiliary space | Trade-off |
|---|---|---|---|
| Baseline | O(nm) | O(1) | Easy definition-based baseline |
| Sort station positions | O(m log(m+1)) | O(m) | Avoids scanning locations without stations |
| Recommended | O(n+m) | O(n) | Deterministic ordered traversal without sorting |

## 15. Edge cases and boundary conditions

- A station at every city gives zero.
- A single station needs both edge gaps checked.
- An odd internal gap has two equally good middle cities.

## 16. Test cases and expected results

The fixtures below ran locally on all three Java runtimes. Input and output cells preserve line order.

| Test case | Input | Expected output | Purpose | Verification |
|---|---|---|---|---|
| TC01 | 5 2<br>0 4 | 2 | Official sample | TESTED |
| TC02 | 6 6<br>0 1 2 4 3 5 | 0 | Official sample | TESTED |
| TC03 | 1 1<br>0 | 0 | Minimum count | TESTED |
| TC04 | 8 1<br>6 | 6 | One station near right edge | TESTED |
| TC05 | 6 2<br>0 5 | 2 | Odd distance between neighboring stations | TESTED |
| TC06 | 12 3<br>8 2 5 | 3 | Detailed dry run | TESTED |
| TC07 | Farthest city from a boundary station (generated) | 99999 | Farthest city from a boundary station | TESTED |

## 17. Common mistakes and interview pitfalls

- Dividing the boundary gaps by two underestimates the farthest city.
- Using n as the final city adds a nonexistent position.
- Taking gaps directly from the unsorted station list does not identify neighboring stations.

## 18. Interview follow-up questions and answers

- **What would you do for a billion cities and a few stations?** Sort the station indices and compare only their gaps.
- **Can you return a farthest city as well?** Record the boundary or a middle city when its candidate increases the maximum.
- **What if station locations change online?** Maintain ordered stations and a multiset of gap contributions, updating only adjacent gaps.

## 19. Key takeaways and revision notes

Find the widest nearest-station gap contribution, treating edge gaps and interior gaps differently.

- Time O(n+m).
- Auxiliary space O(n).

## 20. References and validation status

- Official specification and Java starter. [HackerRank — Flatland Space Stations](https://www.hackerrank.com/challenges/flatland-space-stations/problem)
- **VERIFIED**. The public statement and Java submission contract agree for the implemented behavior.
- **COMPILED**. JDK 17 compiled the code in Java 8 and Java 17 release modes.
- **TESTED**. 2 official sample or worked-example fixture(s), 3 additional fixture(s), the dry run and 1 stress or numeric-width fixture(s) passed on each of Java 8, 17 and 21.
- **DIFFERENTIAL_TESTED**. 100 generated comparisons passed on each JVM with seed 1729. The reference used explicit minimum distance from each city to every station.
- HackerRank acceptance **UNVERIFIED**. No platform submission was made.
