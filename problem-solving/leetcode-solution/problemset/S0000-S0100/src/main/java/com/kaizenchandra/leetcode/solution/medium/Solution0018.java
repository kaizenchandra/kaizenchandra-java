package com.kaizenchandra.leetcode.solution.medium;

import java.util.*;

/**
 * LeetCode 18. 4Sum.
 * Finds unique quadruplets of values at distinct indices that sum to a target.
 *
 * @see <a href="https://leetcode.com/problems/4sum/description/">LeetCode problem</a>
 */
public class Solution0018 {

    private static List<List<Integer>> findKSum(int[] nums, long target, int start, int k, PairFinder pairFinder) {
        if (k < 2) {
            throw new IllegalArgumentException("k must be at least 2");
        }

        // Exact bounds use k distinct indices at each end of the sorted suffix.
        if (nums.length - start < k || outsideSumBounds(nums, target, start, k)) {
            return new ArrayList<>();
        }
        if (k == 2) {
            return pairFinder.find(nums, target, start);
        }

        List<List<Integer>> matches = new ArrayList<>();
        for (int index = start; index <= nums.length - k; index++) {
            if (index > start && nums[index] == nums[index - 1]) {
                continue;
            }
            for (List<Integer> suffix : findKSum(nums, target - nums[index], index + 1, k - 1, pairFinder)) {
                List<Integer> match = new ArrayList<>(k);
                match.add(nums[index]);
                match.addAll(suffix);
                matches.add(match);
            }
        }
        return matches;
    }

    private static boolean outsideSumBounds(int[] nums, long target, int start, int k) {
        long minSum = 0;
        long maxSum = 0;
        for (int offset = 0; offset < k; offset++) {
            minSum += nums[start + offset];
            maxSum += nums[nums.length - 1 - offset];
        }
        return target < minSum || target > maxSum;
    }

    private static boolean fitsInInt(long value) {
        return value >= Integer.MIN_VALUE && value <= Integer.MAX_VALUE;
    }

    /**
     * Finds unique value pairs in the eligible suffix of a sorted array.
     */
    @FunctionalInterface
    private interface PairFinder {
        List<List<Integer>> find(int[] nums, long target, int start);
    }

    /**
     * <h2>Approach: Sorted k-Sum Recursion with Two-Pointer Pairs</h2>
     *
     * <h3>Interview Explanation</h3>
     * <p>
     * I sort the array, then reduce four-sum to three-sum and finally to finding pairs. At each recursive
     * level I fix a value, subtract it from the remaining target, and recurse on the suffix so indices
     * stay distinct. Bounds from the smallest and largest possible sums let me skip impossible branches.
     * At the pair stage I use opposing pointers and skip duplicate matched values. This gives cubic
     * worst-case time, with constant recursive depth for four-sum and additional space for the returned
     * lists. The recursive branch returns lists from the suffix and each caller prepends its fixed value.
     * That makes sorted triplets and quadruplets by construction. The pair scan sums endpoints in long
     * arithmetic, and the bounds use distinct indices so duplicates never imply extra available positions.
     * </p>
     *
     * <h3>Intuition</h3>
     * <p>
     * Sorting provides an order for endpoint moves, duplicate skipping, and exact lower and upper bounds
     * from distinct indices.
     * </p>
     *
     * <h3>Algorithm</h3>
     * <ol>
     *   <li>Sort the input and call {@code kSum()} for four values.</li>
     *   <li>In {@code findKSum()} , check remaining length and sum bounds before choosing a distinct
     *       anchor value or invoking {@code twoSum()} .</li>
     *   <li>In {@code twoSum()} , move the lower endpoint on a small sum and the upper endpoint on a large
     *       sum. On equality, record the pair and skip repeated values.</li>
     *   <li>Prepend fixed values as recursive results return.</li>
     * </ol>
     *
     * <h3>Code Walkthrough</h3>
     * <ul>
     *   <li>{@code start} begins the eligible sorted suffix.</li>
     *   <li>{@code outsideSumBounds()} adds k distinct entries at either extreme using a long accumulator.</li>
     *   <li>{@code left} and {@code right} preserve separate indices. {@code matches} accumulates the
     *       prefixed lists.</li>
     * </ul>
     *
     * <h3>Dry Run</h3>
     * <pre>
     * Input: nums = [-2, -1, 0, 0, 1, 2], target = 0
     * Sort leaves the order unchanged. Start with k = 4 and start = 0.
     * Fix -2 then -1: pair target is 3. Advance past both zeros, then save [1,2].
     * Fix -2 then 0: pair target is 2. Save [0,2]. Skip repeated second 0.
     * Fix -1 then 0: pair target is 1. Drop right value 2, then save [0,1].
     * Output: [[-2,-1,1,2], [-2,0,0,2], [-1,0,0,1]].
     * </pre>
     *
     * <h3>Why This Approach Works</h3>
     * <p>
     * The bounds exclude only unreachable targets. The recursion covers every distinct sorted prefix, and
     * the pair scan eliminates only endpoint values that cannot match within the remaining suffix.
     * Duplicate skips preserve one result per value sequence.
     * </p>
     *
     * <h3>Complexity Analysis</h3>
     * <ul>
     *   <li><b>Time.</b> O(1 + n³) worst case for n input values and fixed k = 4, including sorting and
     *       result construction.</li>
     *   <li><b>Auxiliary space.</b> O(1 + q) for fixed-depth recursion and temporary child lists with q
     *       output quadruplets, plus up to O(n) sorting workspace on JDK 25. Returned output uses O(1 +
     *       q).</li>
     * </ul>
     *
     * <h3>Edge Cases</h3>
     * <ul>
     *   <li>Fewer than four elements returns an empty list after sorting. Wide sums handle extreme int
     *       values.</li>
     *   <li>Public {@code kSum()} and {@code twoSum()} helpers assume sorted input and a valid suffix
     *       start. {@code kSum()} rejects k below two.</li>
     * </ul>
     *
     * <h3>Advantages</h3>
     * <ul>
     *   <li>Prunes entire branches using exact sorted bounds and scans the last two values without a hash
     *       table.</li>
     * </ul>
     *
     * <h3>Limitations and Trade-offs</h3>
     * <ul>
     *   <li>Sorts in place. The public general k-sum helper has search and recursion costs that grow with
     *       k.</li>
     * </ul>
     */
    public record TwoPointer() {
        public List<List<Integer>> fourSum(int[] nums, int target) {
            Arrays.sort(nums);
            return kSum(nums, target, 0, 4);
        }

        /**
         * Finds k values in the sorted suffix starting at start. Requires k >= 2.
         */
        public List<List<Integer>> kSum(int[] nums, long target, int start, int k) {
            return findKSum(nums, target, start, k, this::twoSum);
        }

        /**
         * Finds unique pairs in the sorted suffix using O(1) auxiliary space.
         */
        public List<List<Integer>> twoSum(int[] nums, long target, int start) {
            List<List<Integer>> pairs = new ArrayList<>();
            int left = start;
            int right = nums.length - 1;
            while (left < right) {
                long sum = (long) nums[left] + nums[right];
                if (sum < target) {
                    left++;
                } else if (sum > target) {
                    right--;
                } else {
                    pairs.add(Arrays.asList(nums[left], nums[right]));
                    left++;
                    right--;
                    while (left < right && nums[left] == nums[left - 1]) {
                        left++;
                    }
                    while (left < right && nums[right] == nums[right + 1]) {
                        right--;
                    }
                }
            }
            return pairs;
        }
    }

    /**
     * <h2>Approach: Sorted k-Sum Recursion with Hashed Pair Complements</h2>
     *
     * <h3>Interview Explanation</h3>
     * <p>
     * I sort the array and use bounded k-sum recursion to choose two leading values. For the last two
     * positions I walk the sorted suffix and keep the values already seen in a set. Looking for the
     * complement before inserting the current value enforces distinct indices. Once a pair is emitted I
     * skip all repeated copies of its larger endpoint, which prevents duplicate results. The total time is
     * expected cubic for four-sum, with extra set storage at the pair stage. I keep a separate set for
     * each pair search, so an earlier branch cannot supply one of the current branch's values. When an
     * endpoint needs another copy of itself, the first copy can enter the set without being skipped, so
     * the second copy can complete the pair.
     * </p>
     *
     * <h3>Intuition</h3>
     * <p>
     * Each pair is discovered at its later endpoint. Sorting puts equal later endpoints together so
     * successful matches can be emitted only once.
     * </p>
     *
     * <h3>Algorithm</h3>
     * <ol>
     *   <li>Sort and invoke {@code kSum()} with k equal to four.</li>
     *   <li>Prune unreachable suffixes and fix distinct leading values until two remain.</li>
     *   <li>Start an empty {@code seen} set and scan for each value's complement.</li>
     *   <li>On a valid hit, emit the pair and skip duplicate copies before inserting the value. Prepend
     *       choices as recursion returns.</li>
     * </ol>
     *
     * <h3>Code Walkthrough</h3>
     * <ul>
     *   <li>{@code fitsInInt(complement)} protects the narrowed lookup.</li>
     *   <li>{@code seen.contains((int) complement)} runs before {@code seen.add(value)} .</li>
     *   <li>The run skip happens only after a hit, preserving the first two copies needed for an
     *       equal-value pair.</li>
     * </ul>
     *
     * <h3>Dry Run</h3>
     * <pre>
     * Input: nums = [0, 0, 0, 0, 0], target = 0
     * Sort leaves the values as is. Fix the first two zeros at indices 0 and 1.
     * Pair search starts at index 2. seen is empty, so add 0.
     * At index 3, complement 0 is already seen. Save [0,0] and skip index 4.
     * Prefix recursion skips remaining repeated anchors.
     * Output: [[0,0,0,0]].
     * </pre>
     *
     * <h3>Why This Approach Works</h3>
     * <p>
     * Each suffix pair becomes eligible at the later index. If it needs two copies of one value, the first
     * is recorded before the second is checked. Once a hit occurs, further copies of the same later value
     * would produce the same pair.
     * </p>
     *
     * <h3>Complexity Analysis</h3>
     * <ul>
     *   <li><b>Time.</b> Expected O(1 + n³) for n values and fixed k = 4, assuming constant-time hash-set
     *       operations.</li>
     *   <li><b>Auxiliary space.</b> O(1 + n + q) for the seen set, fixed recursion, and temporary child
     *       results, including up to O(n) JDK 25 sorting workspace. Returned q quadruplets take O(1 + q).</li>
     * </ul>
     *
     * <h3>Edge Cases</h3>
     * <ul>
     *   <li>Short suffixes and out-of-bound targets prune before pair search.</li>
     *   <li>The public helpers assume a sorted suffix and valid start. {@code kSum()} rejects k below two.</li>
     * </ul>
     *
     * <h3>Advantages</h3>
     * <ul>
     *   <li>Pairs are found in a single forward scan and repeated larger endpoints are handled locally.</li>
     * </ul>
     *
     * <h3>Limitations and Trade-offs</h3>
     * <ul>
     *   <li>Mutates the input and allocates a set for each pair subproblem. Two pointers use less space
     *       after sorting.</li>
     * </ul>
     */
    public record HashSetSolution() {
        public List<List<Integer>> fourSum(int[] nums, int target) {
            Arrays.sort(nums);
            return kSum(nums, target, 0, 4);
        }

        /**
         * Finds k values in the sorted suffix starting at start. Requires k >= 2.
         */
        public List<List<Integer>> kSum(int[] nums, long target, int start, int k) {
            return findKSum(nums, target, start, k, this::twoSum);
        }

        /**
         * Finds unique pairs in the sorted suffix in O(n) expected time and O(n) auxiliary space.
         */
        public List<List<Integer>> twoSum(int[] nums, long target, int start) {
            List<List<Integer>> pairs = new ArrayList<>();
            Set<Integer> seen = new HashSet<>();
            for (int index = start; index < nums.length; index++) {
                int value = nums[index];
                long complement = target - value;
                if (fitsInInt(complement) && seen.contains((int) complement)) {
                    pairs.add(Arrays.asList((int) complement, value));
                    while (index + 1 < nums.length && nums[index + 1] == value) {
                        index++;
                    }
                }
                seen.add(value);
            }
            return pairs;
        }
    }

    /**
     * <h2>Approach: Exhaustive Quadruplets with Canonical Deduplication</h2>
     *
     * <h3>Interview Explanation</h3>
     * <p>
     * I visit every quadruple of increasing indices and check its sum. I compute the sum of the first
     * three positions once for the innermost scan and use long arithmetic to avoid int wraparound. If the
     * fourth value completes the target, I sort just those four values and insert them into a linked set.
     * This removes duplicate value quadruplets and keeps discovery order. The input remains untouched, but
     * the number of candidates grows quartically.
     * </p>
     *
     * <h3>Intuition</h3>
     * <p>
     * Enumeration handles distinct indices, while a sorted list of the four chosen values gives a
     * canonical deduplication key.
     * </p>
     *
     * <h3>Algorithm</h3>
     * <ol>
     *   <li>Start with an empty {@code LinkedHashSet} .</li>
     *   <li>Choose three increasing indices and compute {@code prefixSum} .</li>
     *   <li>Test every later {@code fourth} , sorting the four selected values only on a match.</li>
     *   <li>Construct the result list from the set.</li>
     * </ol>
     *
     * <h3>Code Walkthrough</h3>
     * <ul>
     *   <li>{@code prefixSum} is a long, so an int target can be compared against an exact total.</li>
     *   <li>Sorting the temporary {@code values} array leaves {@code nums} alone.</li>
     *   <li>The linked set preserves first discovery order.</li>
     * </ul>
     *
     * <h3>Dry Run</h3>
     * <pre>
     * Input: nums = [1, 0, 1, 0, 1], target = 2
     * Start: quadruplets empty.
     * (0,1,2,3) sums to 2. Sort and save [0,0,1,1].
     * (0,1,2,4) sums to 3. (0,1,3,4) gives the saved key again.
     * (0,2,3,4) sums to 3. (1,2,3,4) repeats the saved key.
     * Output: [[0,0,1,1]].
     * </pre>
     *
     * <h3>Why This Approach Works</h3>
     * <p>
     * Each increasing index quadruple is tested exactly once. A sorted value key uniquely identifies its
     * multiset, so equal results are collapsed without losing distinct ones.
     * </p>
     *
     * <h3>Complexity Analysis</h3>
     * <ul>
     *   <li><b>Time.</b> Expected O(1 + n⁴) for n values under constant-time hash operations on fixed-size
     *       match keys.</li>
     *   <li><b>Auxiliary space.</b> O(1 + q) for deduplication with q unique quadruplets. Output takes O(1
     *       + q).</li>
     * </ul>
     *
     * <h3>Edge Cases</h3>
     * <ul>
     *   <li>Arrays shorter than four find no matches. Duplicates at separate indices are legal candidates.</li>
     * </ul>
     *
     * <h3>Advantages</h3>
     * <ul>
     *   <li>Avoids input mutation and provides an exhaustive baseline.</li>
     * </ul>
     *
     * <h3>Limitations and Trade-offs</h3>
     * <ul>
     *   <li>Always visits all quadruples. Sorted k-sum approaches use bounds and a faster base case.</li>
     * </ul>
     */
    public record BruteForce() {
        public List<List<Integer>> fourSum(int[] nums, int target) {
            Set<List<Integer>> quadruplets = new LinkedHashSet<>();
            for (int first = 0; first < nums.length - 3; first++) {
                for (int second = first + 1; second < nums.length - 2; second++) {
                    for (int third = second + 1; third < nums.length - 1; third++) {
                        long prefixSum = (long) nums[first] + nums[second] + nums[third];
                        for (int fourth = third + 1; fourth < nums.length; fourth++) {
                            if (prefixSum + nums[fourth] == target) {
                                int[] values = {nums[first], nums[second], nums[third], nums[fourth]};
                                Arrays.sort(values);
                                quadruplets.add(List.of(values[0], values[1], values[2], values[3]));
                            }
                        }
                    }
                }
            }
            return new ArrayList<>(quadruplets);
        }
    }

    /**
     * <h2>Approach: Sorted k-Sum Recursion with Binary-Search Pairs</h2>
     *
     * <h3>Interview Explanation</h3>
     * <p>
     * I reduce four-sum to choosing two leading values and then finding a pair in the sorted suffix. Once
     * I pick a value from the pair, there is one possible complement. I binary-search the remaining suffix
     * for it and skip duplicate first pair values before each search. The recursive bounds can prune
     * impossible targets. This avoids a hash set and keeps the pair logic simple, though it takes an extra
     * logarithmic factor compared with a linear pair scan. I search strictly after the chosen index so the
     * same value may fill both remaining slots only when it occurs twice. The first occurrence of a
     * repeated value leaves the largest suffix, so checking it once is enough. I compute the complement in
     * long arithmetic and avoid searching if it cannot appear in the array.
     * </p>
     *
     * <h3>Intuition</h3>
     * <p>
     * Sorted suffixes support exact complement queries, and every distinct first value determines at most
     * one matching pair.
     * </p>
     *
     * <h3>Algorithm</h3>
     * <ol>
     *   <li>Sort {@code nums} and invoke {@code findKSum()} with {@code BinarySearch::findPairs} .</li>
     *   <li>Check bounds and recursively choose distinct prefix values.</li>
     *   <li>In the pair finder, skip repeated first values, range-check the complement, and search only
     *       later indices.</li>
     *   <li>Prepend fixed values to found pairs as recursion unwinds.</li>
     * </ol>
     *
     * <h3>Code Walkthrough</h3>
     * <ul>
     *   <li>{@code index + 1} is the first eligible complement position.</li>
     *   <li>{@code fitsInInt()} precedes the cast in {@code Arrays.binarySearch()} .</li>
     *   <li>A first occurrence leaves the largest suffix for its value.</li>
     * </ul>
     *
     * <h3>Dry Run</h3>
     * <pre>
     * Input: nums = [2, -1, 0, -2, 1], target = 0
     * Sort to [-2, -1, 0, 1, 2].
     * Fix -2 then -1. Pair target is 3.
     * Pair first 0 needs 3 and misses in [1,2]. Pair first 1 finds 2 in [2].
     * Fix -2 then 0: target 2 falls below pair minimum 3, so prune. Other branches produce no hits.
     * Output: [[-2,-1,1,2]].
     * </pre>
     *
     * <h3>Why This Approach Works</h3>
     * <p>
     * The k-sum recursion visits every feasible ordered prefix. At the last two slots, the earliest
     * occurrence of each first value can find every available complement on a later index. Repeated copies
     * of that first value would produce the same pair.
     * </p>
     *
     * <h3>Complexity Analysis</h3>
     * <ul>
     *   <li><b>Time.</b> O(1 + n³ log(n + 1)) worst case for n values and fixed k = 4.</li>
     *   <li><b>Auxiliary space.</b> O(1 + q) for recursion and temporary child results, plus up to O(n)
     *       JDK 25 sort workspace. Output takes O(1 + q) for q quadruplets.</li>
     * </ul>
     *
     * <h3>Edge Cases</h3>
     * <ul>
     *   <li>An out-of-range complement is ignored. A pair of equal values requires a second occurrence in
     *       the search range.</li>
     * </ul>
     *
     * <h3>Advantages</h3>
     * <ul>
     *   <li>Uses deterministic search work and avoids allocating a per-suffix set.</li>
     * </ul>
     *
     * <h3>Limitations and Trade-offs</h3>
     * <ul>
     *   <li>Mutates the input. Repeated binary searches cost more in the worst case than the sorted
     *       two-pointer base case.</li>
     * </ul>
     */
    public record BinarySearch() {
        private static List<List<Integer>> findPairs(int[] nums, long target, int start) {
            List<List<Integer>> pairs = new ArrayList<>();
            for (int index = start; index < nums.length - 1; index++) {
                if (index > start && nums[index] == nums[index - 1]) {
                    continue;
                }

                long complement = target - nums[index];
                if (fitsInInt(complement)
                        && Arrays.binarySearch(nums, index + 1, nums.length, (int) complement) >= 0) {
                    pairs.add(List.of(nums[index], (int) complement));
                }
            }
            return pairs;
        }

        public List<List<Integer>> fourSum(int[] nums, int target) {
            Arrays.sort(nums);
            return findKSum(nums, target, 0, 4, BinarySearch::findPairs);
        }
    }

    /**
     * <h2>Approach: Incremental Join of Disjoint Pair Sums</h2>
     *
     * <h3>Interview Explanation</h3>
     * <p>
     * I sort the values and sweep the third index from left to right. Before querying it, I insert every
     * left pair whose second index has just become eligible. The table holds distinct value pairs grouped
     * by their sums, so every match I find uses two indices strictly before the chosen third index. For
     * each right value pair I query only at the latest usable occurrence of its third value. By then every
     * possible left pair is available, and scanning each distinct fourth value once makes the outputs
     * unique. This trades quadratic storage for expected quadratic work plus the cost of emitting answers.
     * The equal-value case uses the penultimate occurrence, since it still needs one copy to its right.
     * For different values, the final occurrence leaves the largest eligible left prefix. This lets me
     * deduplicate each half of the join without maintaining a global set of quadruplets.
     * </p>
     *
     * <h3>Intuition</h3>
     * <p>
     * Joining complementary sums is useful only if the two pairs use separate indices. Growing the table
     * with the sweep enforces that separation by construction.
     * </p>
     *
     * <h3>Algorithm</h3>
     * <ol>
     *   <li>Sort the array, initialize {@code leftPairsBySum} , and start {@code third} at two.</li>
     *   <li>Add all pairs with {@code second = third - 1} to the map's value-pair sets.</li>
     *   <li>For different third and fourth values, process the last third occurrence and query each
     *       distinct later fourth value. For equal values, query at the penultimate occurrence of the run.</li>
     *   <li>For each complementary left pair, append one quadruplet.</li>
     * </ol>
     *
     * <h3>Code Walkthrough</h3>
     * <ul>
     *   <li>{@code ValuePair} gives value-based set equality inside each sum bucket.</li>
     *   <li>{@code addMatches()} computes the complementary left sum in {@code long} .</li>
     *   <li>The {@code nums[next] != nums[next + 1]} test, with the end guard, finds the last position
     *       that still leaves an equal fourth value.</li>
     * </ul>
     *
     * <h3>Dry Run</h3>
     * <pre>
     * Input: nums = [-2, -1, 0, 0, 1, 2], target = 0
     * Sorted order unchanged. Start with an empty map.
     * third = 2: insert (-2,-1) under -3. Right pair (0,0) finds no sum 0.
     * third = 3: add (-2,0) under -2 and (-1,0) under -1. Right pairs (0,1) and (0,2) yield [-1,0,0,1] and [-2,0,0,2].
     * third = 4: insert pairs ending at index 3, then right pair (1,2) finds (-2,-1) under -3.
     * Output: [[-1,0,0,1], [-2,0,0,2], [-2,-1,1,2]].
     * </pre>
     *
     * <h3>Why This Approach Works</h3>
     * <p>
     * Every stored pair has an occurrence strictly before the active third index. The latest permissible
     * third occurrence has all left pairs eligible for any earlier occurrence of the same right values.
     * Each right value pair is queried once, and its bucket contains each left value pair once.
     * </p>
     *
     * <h3>Complexity Analysis</h3>
     * <ul>
     *   <li><b>Time.</b> Expected O(1 + n² + q) for n values and q output quadruplets. Left insertions and
     *       right scans together take O(n²) expected hash work, and traversed bucket entries are emitted.</li>
     *   <li><b>Auxiliary space.</b> O(1 + n²) for the pair table, including sorting workspace. Output
     *       takes O(1 + q).</li>
     * </ul>
     *
     * <h3>Edge Cases</h3>
     * <ul>
     *   <li>Fewer than four values skips the sweep. A run of equal values uses the penultimate third index
     *       to retain as many eligible left pairs as possible.</li>
     *   <li>Wide sums handle extreme inputs.</li>
     * </ul>
     *
     * <h3>Advantages</h3>
     * <ul>
     *   <li>Avoids scanning every possible complete quadruple and enforces disjoint indices without
     *       storing index pairs.</li>
     * </ul>
     *
     * <h3>Limitations and Trade-offs</h3>
     * <ul>
     *   <li>Can allocate quadratically many pair records and depends on expected hash performance. The
     *       two-pointer approach uses much less auxiliary storage after sorting.</li>
     * </ul>
     */
    public record PairSums() {
        private static void addMatches(int third, int fourth, int target, Map<Long, Set<ValuePair>> leftPairsBySum,
                                       List<List<Integer>> quadruplets) {
            long complement = (long) target - third - fourth;
            Set<ValuePair> matches = leftPairsBySum.get(complement);
            if (matches != null) {
                for (ValuePair pair : matches) {
                    quadruplets.add(List.of(pair.first(), pair.second(), third, fourth));
                }
            }
        }

        public List<List<Integer>> fourSum(int[] nums, int target) {
            Arrays.sort(nums);
            Map<Long, Set<ValuePair>> leftPairsBySum = new HashMap<>();
            List<List<Integer>> quadruplets = new ArrayList<>();
            for (int third = 2; third < nums.length - 1; third++) {
                // Both indices of every stored pair precede third.
                int second = third - 1;
                for (int first = 0; first < second; first++) {
                    long sum = (long) nums[first] + nums[second];
                    leftPairsBySum.computeIfAbsent(sum, key -> new HashSet<>())
                            .add(new ValuePair(nums[first], nums[second]));
                }

                // Check each right pair at its latest possible third index to include every left pair.
                int next = third + 1;
                if (nums[third] != nums[next]) {
                    for (int fourth = next; fourth < nums.length; fourth++) {
                        if (fourth == next || nums[fourth] != nums[fourth - 1]) {
                            addMatches(nums[third], nums[fourth], target, leftPairsBySum, quadruplets);
                        }
                    }
                } else if (next == nums.length - 1 || nums[next] != nums[next + 1]) {
                    addMatches(nums[third], nums[next], target, leftPairsBySum, quadruplets);
                }
            }
            return quadruplets;
        }

        /**
         * Deduplicates left pairs by their ordered values within a sum bucket.
         *
         * @param first the first value
         * @param second the second value
         */
        private record ValuePair(int first, int second) {
        }
    }
}
