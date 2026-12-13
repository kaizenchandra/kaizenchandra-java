package com.leetcode.solution;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.Deque;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * Provides five implementations for merging closed intervals.
 *
 * <h2>LeetCode 56 - Merge Intervals</h2>
 * <p><b>Difficulty:</b> Medium</p>
 * <p><a href="https://leetcode.com/problems/merge-intervals/">Official LeetCode problem</a></p>
 *
 * <h3>Problem Statement</h3>
 * <p>
 * Each row {@code [start, end]} represents a closed interval. Replace overlapping intervals with
 * disjoint intervals whose union equals the input union. A shared endpoint counts as an overlap.
 * </p>
 *
 * <h3>Example 1</h3>
 * <pre>
 * Input: intervals = [[1,3],[2,6],[8,10],[15,18]]
 * Output: [[1,6],[8,10],[15,18]]
 * </pre>
 * <p>
 * Official example. The first two rows form one continuous interval. The other two are separated
 * by gaps.
 * </p>
 *
 * <h3>Example 2</h3>
 * <pre>
 * Input: intervals = [[1,4],[4,5]]
 * Output: [[1,5]]
 * </pre>
 * <p>
 * Official example. Both rows include 4, so their union is a single interval.
 * </p>
 *
 * <h3>Constraints</h3>
 * <ul>
 *   <li>{@code 1 <= intervals.length <= 10_000}.</li>
 *   <li>Each row has two endpoints with {@code 0 <= start <= end <= 10_000}.</li>
 * </ul>
 *
 * <p>
 * The nested approaches use direct addressing with a sorting fallback, sorting and greedy
 * merging, graph traversal, a sweep line, and incremental merging.
 * </p>
 */
public class Solution0056_MergeIntervals {

    private static final Comparator<int[]> BY_START = Comparator.comparingInt(interval -> interval[0]);

    /**
     * Merges closed intervals by direct-addressing dense starts and sorting cloned rows for sparse
     * starts.
     *
     * <h2>Approach: Bucketed Greedy Merge With a Sparse-Range Fallback</h2>
     *
     * <h3>Interview Explanation</h3>
     * <p>
     * I first measure the span of starting coordinates. If it is small enough, I map each start to
     * an array slot and keep the farthest end for that start. Traversing buckets in ascending order
     * gives the same ordering a comparison sort would provide. I extend the active interval when
     * the next start meets its end, and emit it once a gap appears. If the span is too large, I
     * switch to sorting a deep copy. That keeps dense cases fast, bounds bucket allocation, and
     * preserves the caller's rows on either path.
     * </p>
     *
     * <h3>Intuition</h3>
     * <p>
     * At a shared start, the largest end covers all smaller ends. Once a later start lies beyond
     * the active end, sorted order guarantees the gap.
     * </p>
     *
     * <h3>Algorithm</h3>
     * <ol>
     *   <li>Return an empty result for an empty input. Compute {@code minStart}, {@code maxStart},
     *       and long {@code range}.</li>
     *   <li>If {@code range} exceeds {@code Integer.MAX_VALUE} or
     *       {@code Math.max(1_024L, 4L * intervals.length)}, clone all rows and delegate to
     *       {@link Sorting}.</li>
     *   <li>Otherwise fill {@code endsByStart} with {@code Long.MIN_VALUE} and store the largest
     *       original end at each normalized start.</li>
     *   <li>Skip unused buckets, merge touching or overlapping intervals, and emit the last
     *       interval.</li>
     * </ol>
     *
     * <h3>Code Walkthrough</h3>
     * <ul>
     *   <li>{@code (int) ((long) interval[0] - minStart)} maps a start to a safe offset after the
     *       size check.</li>
     *   <li>{@code Long.MIN_VALUE} distinguishes an unused slot from any legitimate int
     *       endpoint.</li>
     *   <li>{@code nextStart <= end} merges closed intervals that share a boundary.</li>
     * </ul>
     *
     * <h3>Dry Run</h3>
     * <pre>
     * Input [[3,5],[1,2],[1,3],[7,8]]
     * minStart = 1, maxStart = 7, range = 7.
     * Bucket ends: [3, unused, 5, unused, unused, unused, 8].
     * Active [1,3] absorbs [3,5]. Start 7 triggers output [1,5].
     * Flush [7,8]. Output [[1,5],[7,8]].
     * </pre>
     *
     * <h3>Why This Approach Works</h3>
     * <p>
     * Compression at each start preserves the union. The active interval covers the open component,
     * and a gap finishes it before the next start is processed.
     * </p>
     *
     * <h3>Complexity Analysis</h3>
     * <ul>
     *   <li><b>Time complexity</b> is Theta(n + r) on the bucket path for n intervals and start
     *       span r. Switching at the configured threshold bounds that path by O(1 + n). The
     *       fallback is O(n log(n + 1)) worst case.</li>
     *   <li><b>Auxiliary space complexity</b> is O(r) on the bucket path or O(n) for cloned rows,
     *       sorting and the list on fallback, beyond O(k) output for k merged intervals.</li>
     * </ul>
     *
     * <h3>Edge Cases</h3>
     * <ul>
     *   <li>Equal starts collapse into a single bucket. The long sentinel also allows negative
     *       starts and integer-minimum ends outside the official bounds.</li>
     *   <li>For {@code [[0,0],[2048,2048]]}, the range of 2049 exceeds the threshold of 1024.
     *       Sorting the cloned rows returns both point intervals.</li>
     * </ul>
     *
     * <h3>Advantages</h3>
     * <ul>
     *   <li>Uses direct indexing when dense and retains input independence when sparse.</li>
     * </ul>
     *
     * <h3>Limitations and Trade-offs</h3>
     * <ul>
     *   <li>Needs valid two-endpoint rows and a Java 21 or later runtime for the fallback's
     *       {@code List.getLast()}. The threshold is a practical allocation choice.</li>
     * </ul>
     */
    public record Solution() {
        public int[][] merge(int[][] intervals) {
            if (intervals.length == 0) {
                return new int[0][];
            }

            int minStart = intervals[0][0];
            int maxStart = minStart;
            for (int[] interval : intervals) {
                minStart = Math.min(minStart, interval[0]);
                maxStart = Math.max(maxStart, interval[0]);
            }

            long range = (long) maxStart - minStart + 1;
            if (range > Integer.MAX_VALUE || range > Math.max(1_024L, 4L * intervals.length)) {
                int[][] copy = Arrays.stream(intervals).map(int[]::clone).toArray(int[][]::new);
                return new Sorting().merge(copy);
            }

            long[] endsByStart = new long[(int) range];
            Arrays.fill(endsByStart, Long.MIN_VALUE);
            for (int[] interval : intervals) {
                int bucket = (int) ((long) interval[0] - minStart);
                endsByStart[bucket] = Math.max(endsByStart[bucket], interval[1]);
            }

            int start = minStart;
            int end = (int) endsByStart[0];
            List<int[]> merged = new ArrayList<>();
            for (int bucket = 1; bucket < endsByStart.length; bucket++) {
                if (endsByStart[bucket] == Long.MIN_VALUE) {
                    continue;
                }
                int nextStart = minStart + bucket;
                int nextEnd = (int) endsByStart[bucket];
                if (nextStart <= end) {
                    end = Math.max(end, nextEnd);
                } else {
                    merged.add(new int[]{start, end});
                    start = nextStart;
                    end = nextEnd;
                }
            }
            merged.add(new int[]{start, end});
            return merged.toArray(int[][]::new);
        }
    }

    /**
     * Sorts the input in place and merges into selected original rows.
     *
     * <h2>Approach: Sort by Start, Then Greedy Merge</h2>
     *
     * <h3>Interview Explanation</h3>
     * <p>
     * I sort the intervals by starting coordinate so a gap is permanent once I encounter it. I keep
     * the last merged interval in a list. If the next interval starts beyond that end, I append it.
     * Otherwise I extend the last end to cover both. This gives a linear scan after sorting. The
     * implementation reuses input rows, so callers should expect the array to be reordered and some
     * original endpoints to be updated.
     * </p>
     *
     * <h3>Intuition</h3>
     * <p>
     * Sorted starts reduce each merge decision to a comparison against the last merged end.
     * </p>
     *
     * <h3>Algorithm</h3>
     * <ol>
     *   <li>Sort {@code intervals} with {@code BY_START}. Start an empty list.</li>
     *   <li>Append the current row if the list is empty or the last end is strictly before its
     *       start.</li>
     *   <li>Otherwise set the last row's end to the maximum of the two ends. Return the list as an
     *       array.</li>
     * </ol>
     *
     * <h3>Code Walkthrough</h3>
     * <ul>
     *   <li>{@code merged.getLast()[1] < interval[0]} identifies a strict gap.</li>
     *   <li>{@code previous} is an original input row, so assigning {@code previous[1]} mutates it
     *       and the result aliases it.</li>
     * </ul>
     *
     * <h3>Dry Run</h3>
     * <pre>
     * Input [[5,7],[1,2],[2,4]]
     * After sorting: [[1,2],[2,4],[5,7]].
     * Append the first row. [2,4] touches it, changing that row to [1,4].
     * Append [5,7] because 5 exceeds 4.
     * Output [[1,4],[5,7]].
     * </pre>
     *
     * <h3>Why This Approach Works</h3>
     * <p>
     * Once the next start is beyond the active end, later starts cannot overlap that interval.
     * Within a component the maximum endpoint maintains its coverage.
     * </p>
     *
     * <h3>Complexity Analysis</h3>
     * <ul>
     *   <li><b>Time complexity</b> is O(n log(n + 1)) worst case for n intervals, including the
     *       O(n) scan. Already sorted input can take O(n).</li>
     *   <li><b>Auxiliary space complexity</b> is O(n) worst case for reference sorting and the
     *       list, plus O(k) returned row references for k merged intervals.</li>
     * </ul>
     *
     * <h3>Edge Cases</h3>
     * <ul>
     *   <li>Empty input returns an empty array. Contained intervals cannot shorten the active
     *       row.</li>
     * </ul>
     *
     * <h3>Advantages</h3>
     * <ul>
     *   <li>Works independently of coordinate spread and reuses interval rows.</li>
     * </ul>
     *
     * <h3>Limitations and Trade-offs</h3>
     * <ul>
     *   <li>Reorders the input and changes selected endpoints. Returned rows remain aliased to the
     *       input. {@code List.getLast()} requires Java 21 or later.</li>
     * </ul>
     */
    public record Sorting() {
        public int[][] merge(int[][] intervals) {
            Arrays.sort(intervals, BY_START);
            List<int[]> merged = new ArrayList<>();
            for (int[] interval : intervals) {
                if (merged.isEmpty() || merged.getLast()[1] < interval[0]) {
                    merged.add(interval);
                } else {
                    int[] previous = merged.getLast();
                    previous[1] = Math.max(previous[1], interval[1]);
                }
            }
            return merged.toArray(int[][]::new);
        }
    }

    /**
     * Treats interval indices as vertices and collapses each overlap component to its extreme
     * endpoints.
     *
     * <h2>Approach: Depth-First Search on an Implicit Overlap Graph</h2>
     *
     * <h3>Interview Explanation</h3>
     * <p>
     * I connect intervals conceptually whenever their closed ranges overlap. A chain of overlaps
     * forms a connected block, so I find each component with a stack and track its smallest start
     * and largest end. I mark a neighbor when I push it so no interval enters the stack twice. To
     * avoid a separate adjacency graph, I scan all rows for neighbors of each popped interval. This
     * keeps storage linear but makes the search quadratic even when there are few overlaps.
     * </p>
     *
     * <h3>Intuition</h3>
     * <p>
     * A chain of overlapping closed intervals has no gap in its union, which is fully described by
     * its endpoint extremes.
     * </p>
     *
     * <h3>Algorithm</h3>
     * <ol>
     *   <li>Initialize {@code seen}, a {@code pending} stack, and an output list.</li>
     *   <li>For each unseen index, mark and push it and initialize the component endpoints.</li>
     *   <li>Pop and update the endpoints, then mark and push every unseen overlapping
     *       neighbor.</li>
     *   <li>Emit one row per exhausted component and sort the rows by start.</li>
     * </ol>
     *
     * <h3>Code Walkthrough</h3>
     * <ul>
     *   <li>{@code overlaps} checks each closed start against the other's end.</li>
     *   <li>{@code pending.push(neighbor)} follows discovery marking, so overlapping paths cannot
     *       enqueue duplicate work.</li>
     * </ul>
     *
     * <h3>Dry Run</h3>
     * <pre>
     * Input [[6,8],[1,3],[3,6],[10,11]]
     * Start index 0 with [6,8], push index 2 ([3,6]).
     * Pop 2 and extend to [3,8]. Discover and push index 1.
     * Pop 1, reach [1,8]. Emit it, then emit [10,11] from index 3.
     * Output [[1,8],[10,11]].
     * </pre>
     *
     * <h3>Why This Approach Works</h3>
     * <p>
     * Depth-first search reaches exactly the overlap-connected component. Its intervals have a
     * gapless union, and a different component cannot overlap it.
     * </p>
     *
     * <h3>Complexity Analysis</h3>
     * <ul>
     *   <li><b>Time complexity</b> is Theta(n^2) for n intervals, plus O(k log(k + 1)) to sort k
     *       component results.</li>
     *   <li><b>Auxiliary space complexity</b> is O(n) beyond O(k) output for visited flags, stack,
     *       and list/sort references.</li>
     * </ul>
     *
     * <h3>Edge Cases</h3>
     * <ul>
     *   <li>Empty input returns no components. Duplicate intervals join the same component.</li>
     * </ul>
     *
     * <h3>Advantages</h3>
     * <ul>
     *   <li>Handles transitive overlap directly and leaves original rows intact.</li>
     * </ul>
     *
     * <h3>Limitations and Trade-offs</h3>
     * <ul>
     *   <li>Rechecks all neighbor positions for each popped interval. A sorted sweep is faster for
     *       one-dimensional intervals.</li>
     * </ul>
     */
    public class ConnectedComponents {
        public int[][] merge(int[][] intervals) {
            boolean[] seen = new boolean[intervals.length];
            Deque<Integer> pending = new ArrayDeque<>();
            List<int[]> merged = new ArrayList<>();
            for (int index = 0; index < intervals.length; index++) {
                if (seen[index]) {
                    continue;
                }

                seen[index] = true;
                pending.push(index);
                int start = intervals[index][0];
                int end = intervals[index][1];
                while (!pending.isEmpty()) {
                    int[] current = intervals[pending.pop()];
                    start = Math.min(start, current[0]);
                    end = Math.max(end, current[1]);
                    for (int neighbor = 0; neighbor < intervals.length; neighbor++) {
                        if (!seen[neighbor] && overlaps(current, intervals[neighbor])) {
                            seen[neighbor] = true;
                            pending.push(neighbor);
                        }
                    }
                }
                merged.add(new int[]{start, end});
            }
            merged.sort(BY_START);
            return merged.toArray(int[][]::new);
        }
    }

    /**
     * Accumulates start and end events in a tree and emits each region that returns to zero active
     * intervals.
     *
     * <h2>Approach: Ordered Endpoint Sweep With Active Counts</h2>
     *
     * <h3>Interview Explanation</h3>
     * <p>
     * I convert each interval into a start event and an end event. A tree map aggregates all
     * changes at the same coordinate and gives me their sorted order. When the active count is
     * zero, the next key begins a new component. I apply all changes at that coordinate together,
     * and when the count returns to zero I close the component. This correctly joins intervals that
     * touch at a shared coordinate and also keeps isolated point intervals.
     * </p>
     *
     * <h3>Intuition</h3>
     * <p>
     * Between consecutive events the count of intervals covering the open segment is constant.
     * Combining changes at a coordinate preserves closed-endpoint continuity there.
     * </p>
     *
     * <h3>Algorithm</h3>
     * <ol>
     *   <li>Merge {@code +1} at every start and {@code -1} at every end into {@code changes}.</li>
     *   <li>Walk the keys in ascending order. When {@code active == 0} before an event, record its
     *       coordinate as {@code start}.</li>
     *   <li>Apply the net change and append {@code [start, coordinate]} when the count is zero
     *       afterward.</li>
     * </ol>
     *
     * <h3>Code Walkthrough</h3>
     * <ul>
     *   <li>A zero net change stays in the map, allowing isolated zero-length intervals to be
     *       emitted.</li>
     *   <li>A positive count just before and just after a shared endpoint represents a continuing
     *       component.</li>
     * </ul>
     *
     * <h3>Dry Run</h3>
     * <pre>
     * Input [[1,2],[2,4],[6,6]]
     * changes = {1:+1, 2:0, 4:-1, 6:0}, active = 0.
     * 1 starts a component, active = 1. At 2 active stays 1.
     * 4 reduces active to 0 and emits [1,4].
     * 6 starts and ends a point. Output [[1,4],[6,6]].
     * </pre>
     *
     * <h3>Why This Approach Works</h3>
     * <p>
     * For valid intervals, a positive post-event count carries coverage toward the next event. A
     * return to zero ends continuous coverage there, with start and end both included.
     * </p>
     *
     * <h3>Complexity Analysis</h3>
     * <ul>
     *   <li><b>Time complexity</b> is O(n log(e + 1) + e) for n intervals and e distinct endpoint
     *       coordinates.</li>
     *   <li><b>Auxiliary space complexity</b> is O(e + k) for the map and result assembly, beyond
     *       O(k) returned coverage for k merged intervals.</li>
     * </ul>
     *
     * <h3>Edge Cases</h3>
     * <ul>
     *   <li>Repeated endpoints share a map entry. Empty input has no events.</li>
     * </ul>
     *
     * <h3>Advantages</h3>
     * <ul>
     *   <li>Uses ordered distinct coordinates without scanning gaps or mutating intervals.</li>
     * </ul>
     *
     * <h3>Limitations and Trade-offs</h3>
     * <ul>
     *   <li>Tree entries and boxed counts add overhead. It requires valid closed intervals to
     *       maintain a meaningful active count.</li>
     * </ul>
     */
    public record SweepLine() {
        public int[][] merge(int[][] intervals) {
            Map<Integer, Integer> changes = new TreeMap<>();
            for (int[] interval : intervals) {
                changes.merge(interval[0], 1, Integer::sum);
                changes.merge(interval[1], -1, Integer::sum);
            }

            int active = 0;
            int start = 0;
            List<int[]> merged = new ArrayList<>();
            for (var event : changes.entrySet()) {
                int coordinate = event.getKey();
                if (active == 0) {
                    start = coordinate;
                }
                // Process starts and ends at the same coordinate together to join touching intervals.
                active += event.getValue();
                if (active == 0) {
                    merged.add(new int[]{start, coordinate});
                }
            }
            return merged.toArray(int[][]::new);
        }
    }

    /**
     * Combines each new interval with all overlapping intervals already in the result list.
     *
     * <h2>Approach: Incremental Merge Against Disjoint Components</h2>
     *
     * <h3>Interview Explanation</h3>
     * <p>
     * I maintain a list of disjoint coverage components for the rows processed so far. For each new
     * row I clone it and scan the list. If a component overlaps it, I expand the clone to the union
     * and remove that component. After the scan I add the accumulated interval. I sort the final
     * list by start for consistent output. This avoids reordering the input but can repeatedly scan
     * a large list when the intervals are disjoint.
     * </p>
     *
     * <h3>Intuition</h3>
     * <p>
     * Every absorption joins two overlapping ranges, so the expanded interval adds only points
     * already in their union.
     * </p>
     *
     * <h3>Algorithm</h3>
     * <ol>
     *   <li>Start with an empty {@code merged} list. Clone each input row into
     *       {@code current}.</li>
     *   <li>Scan the list using its iterator. If {@code overlaps(current, previous)}, update both
     *       ends of {@code current} and remove {@code previous}.</li>
     *   <li>Append the combined row. Sort the final list and convert it to an array.</li>
     * </ol>
     *
     * <h3>Code Walkthrough</h3>
     * <ul>
     *   <li>{@code existing.remove()} keeps iterator state valid. On the underlying
     *       {@code ArrayList}, removal shifts later references.</li>
     *   <li>{@code current} is a clone so its endpoint updates leave the source row alone.</li>
     * </ul>
     *
     * <h3>Dry Run</h3>
     * <pre>
     * Input [[1,2],[5,6],[2,5],[9,9]]
     * First two rows leave [1,2] and [5,6] disjoint.
     * [2,5] absorbs [1,2] to become [1,5], then absorbs [5,6].
     * Append [9,9]. Output [[1,6],[9,9]].
     * </pre>
     *
     * <h3>Why This Approach Works</h3>
     * <p>
     * A skipped component is disjoint from the current range and from every absorbed component.
     * Because absorption is a true union, a previously skipped component cannot become overlapping
     * later in that scan.
     * </p>
     *
     * <h3>Complexity Analysis</h3>
     * <ul>
     *   <li><b>Time complexity</b> is O(n^2) worst case for n intervals. Scans can total O(n^2),
     *       and at most n removed references can each cause an O(n) shift. If every row overlaps
     *       the single accumulated component, time is Theta(n).</li>
     *   <li><b>Auxiliary space complexity</b> is O(n) worst case for live cloned rows, list, and
     *       sorting, beyond O(k) output for k merged intervals.</li>
     * </ul>
     *
     * <h3>Edge Cases</h3>
     * <ul>
     *   <li>Touching closed intervals merge. Empty input returns an empty array.</li>
     * </ul>
     *
     * <h3>Advantages</h3>
     * <ul>
     *   <li>Maintains disjoint coverage after each insertion and preserves input rows.</li>
     * </ul>
     *
     * <h3>Limitations and Trade-offs</h3>
     * <ul>
     *   <li>List scanning and shifting can be quadratic. Sorting once then scanning is more
     *       scalable.</li>
     * </ul>
     */
    public record BruteForce() {
        public int[][] merge(int[][] intervals) {
            List<int[]> merged = new ArrayList<>();
            for (int[] interval : intervals) {
                int[] current = interval.clone();
                var existing = merged.iterator();
                while (existing.hasNext()) {
                    int[] previous = existing.next();
                    if (overlaps(current, previous)) {
                        current[0] = Math.min(current[0], previous[0]);
                        current[1] = Math.max(current[1], previous[1]);
                        existing.remove();
                    }
                }
                merged.add(current);
            }
            merged.sort(BY_START);
            return merged.toArray(int[][]::new);
        }
    }

    private static boolean overlaps(int[] first, int[] second) {
        return first[0] <= second[1] && second[0] <= first[1];
    }
}
