package com.leetcode.solution.sum;

import java.util.*;

/**
 * Provides three implementations for finding unique quadruplets with a target sum.
 *
 * <h2>LeetCode 18 - 4Sum</h2>
 * <p><b>Difficulty:</b> Medium</p>
 * <p><a href="https://leetcode.com/problems/4sum/">Official LeetCode problem</a></p>
 *
 * <h3>Problem Statement</h3>
 * <p>
 * Return all distinct value quadruplets from {@code nums} whose sum is {@code target}. Each
 * quadruplet uses four different indices. Equal values may be used when enough occurrences
 * exist. Multiple index choices yielding the same four values count once. The resulting
 * quadruplets may be returned in any order.
 * </p>
 *
 * <h3>Example 1</h3>
 * <pre>
 * Input: nums = [1,0,-1,0,-2,2], target = 0
 * Output: [[-2,-1,1,2],[-2,0,0,2],[-1,0,0,1]]
 * </pre>
 * <p>
 * Official example. Each quadruplet sums to zero. The two zeroes may occur together because they
 * occupy separate indices.
 * </p>
 *
 * <h3>Example 2</h3>
 * <pre>
 * Input: nums = [2,2,2,2,2], target = 8
 * Output: [[2,2,2,2]]
 * </pre>
 * <p>
 * Official example. Every selection of four indices produces the same value quadruplet.
 * </p>
 *
 * <h3>Constraints</h3>
 * <ul>
 *   <li>{@code 1 <= nums.length <= 200}.</li>
 *   <li>Each array value and {@code target} are between {@code -1_000_000_000} and {@code
 *       1_000_000_000}, inclusive.</li>
 * </ul>
 *
 * <p>
 * The nested approaches use a lazily initialized two-pointer search, an eager search with sum
 * bounds, and recursive reduction to two-sum.
 * </p>
 */
public class Solution0018_4Sum {
    /**
     * Defers a sorted two-pointer search until the returned list is accessed.
     *
     * <h2>Approach: Lazy Two-Pointer Search With Hash-Set Deduplication</h2>
     *
     * <h3>Interview Explanation</h3>
     * <p>
     * I fix the first two positions of a sorted quadruplet and search the remaining suffix from both
     * ends. A small sum moves the left pointer, and a large sum moves the right pointer. On a match
     * I record the four values in a set and advance past repeated left values. The result is
     * computed when the returned list is read. That saves work if the caller discards it, but the
     * cache belongs to the solver instance, which makes the implementation unreliable for multiple
     * requests.
     * </p>
     *
     * <h3>Intuition</h3>
     * <p>
     * Sorted order makes the sum monotonic in either moving pointer. A list of the four sorted
     * values is a suitable set key because equal value quadruplets have identical representations.
     * </p>
     *
     * <h3>Algorithm</h3>
     * <ol>
     *   <li>Return an {@code AbstractList} whose {@code get()} and {@code size()} methods call
     *       {@code init()}.</li>
     *   <li>On the first initialization of the solver instance, sort the captured {@code nums} in
     *       place and create a {@code HashSet}.</li>
     *   <li>Fix {@code one} and {@code two}, skipping repeated values at each depth. Scan the suffix
     *       with {@code three} and {@code four}.</li>
     *   <li>Move the appropriate pointer on a mismatch. On equality, add the quadruplet and skip the
     *       run of the third value.</li>
     *   <li>Convert the set to a list and store it in the solver field. Future accesses return that
     *       field.</li>
     * </ol>
     *
     * <h3>Code Walkthrough</h3>
     * <ul>
     *   <li>{@code one < two < three < four} keeps the chosen indices distinct.</li>
     *   <li>The first term is cast to {@code long}, so all subsequent additions are wide enough.</li>
     *   <li>{@code list != null} is the initialization guard. The unqualified {@code list} in the
     *       anonymous class is the enclosing solver field.</li>
     *   <li>{@code four} stays in place after a hit. Once the third value increases, comparisons can
     *       bring the fourth pointer down again.</li>
     * </ul>
     *
     * <h3>Dry Run</h3>
     * <pre>
     * Call fourSum([2,2,2,2,2], 8) on a fresh solver.
     * Returns a view with list still null. Reading size() sorts the input.
     * one=0, two=1, three=2, four=4. Sum 8 adds [2,2,2,2] to the set.
     * Advance three to 3, then to 4 to skip a repeated 2. The scan stops.
     * Later one and two candidates with the same value are skipped.
     * Cache and first view: [[2,2,2,2]].
     *
     * Reuse the solver and read fourSum([1,0,-1,0,-2,2], 0).
     * init() sees the existing field and returns immediately.
     * Actual second result: [[2,2,2,2]]. Expected: the three rows in Example 1.
     * </pre>
     *
     * <h3>Why This Approach Works</h3>
     * <p>
     * For the request that initializes the cache, a sum below target rules out the current third
     * value with every remaining fourth value. A sum above target rules out the current fourth value
     * with every remaining third value. At a match, that third value can only match the same fourth
     * value. Skipping equal third values preserves distinct results, and the set removes any
     * repeated lists. This argument applies only to the initializing request.
     * </p>
     *
     * <h3>Complexity Analysis</h3>
     * <ul>
     *   <li>Let {@code n} be the input length and {@code q} the number of distinct quadruplets. The
     *       factory call is O(1). First materialization takes O(n log(n + 1) + n^3 + q) with
     *       amortized constant-time set insertion under well-distributed hashes. A later access to
     *       the cache is O(1).</li>
     *   <li>Auxiliary space at materialization is O(n + q) for possible JDK sorting workspace and
     *       the transient set. The cached output uses O(q) space. An untouched view captures the
     *       input reference using O(1) additional space.</li>
     * </ul>
     *
     * <h3>Edge Cases</h3>
     * <ul>
     *   <li>Fewer than four values produce an empty list after initialization. A fresh solver with a
     *       null array fails when the list is accessed.</li>
     *   <li>If the caller changes the captured array before first access, initialization sees the
     *       changed values.</li>
     * </ul>
     *
     * <h3>Advantages</h3>
     * <ul>
     *   <li>Defers sorting and scanning until the result is used. Hash-set iteration supplies a
     *       valid arbitrary output order for the initializing input.</li>
     * </ul>
     *
     * <h3>Limitations and Trade-offs</h3>
     * <ul>
     *   <li>Result views from one solver share the first materialized result even when created for
     *       different arguments. Reading views out of call order determines which request wins.
     *       Concurrent reads have no synchronization.</li>
     *   <li>The first read reorders the caller array. The eager bounded search isolates each call
     *       and avoids the deduplication set.</li>
     * </ul>
     */
    class Solution {
        private List<List<Integer>> list;

        public List<List<Integer>> fourSum(int[] nums, int target) {
            return new AbstractList<List<Integer>>() {
                public List<Integer> get(int index) {
                    init();
                    return list.get(index);
                }

                public int size() {
                    init();
                    return list.size();
                }

                private void init() {
                    if (list != null) return;
                    Arrays.sort(nums);
                    Set<List<Integer>> set = new HashSet<>();
                    for (int one = 0; one < nums.length - 3; one++) {
                        if (one > 0 && nums[one] == nums[one - 1]) continue;
                        for (int two = one + 1; two < nums.length - 2; two++) {
                            if (two > one + 1 && nums[two] == nums[two - 1]) continue;
                            int three = two + 1;
                            int four = nums.length - 1;
                            while (three < four) {
                                long sum = (long) nums[one] + nums[two] + nums[three] + nums[four];
                                if (sum < target) three++;
                                else if (sum > target) four--;
                                else {
                                    set.add(Arrays.asList(nums[one], nums[two], nums[three], nums[four]));
                                    three++;
                                    while (three < four && nums[three] == nums[three - 1]) three++;
                                }
                            }
                        }
                    }
                    list = new ArrayList<>(set);
                }
            };
        }
    }

    /**
     * Enumerates unique quadruplets by sorting, pruning impossible sums, and scanning with two pointers.
     *
     * <h2>Approach: Pruned Two-Pointer Search</h2>
     *
     * <h3>Interview Explanation</h3>
     * <p>
     * I sort the array so I can put a lower and upper bound on the sum each time I fix a value. If
     * even the smallest completion overshoots, later fixed values are also too large. If the largest
     * completion falls short, I can skip this choice. For every surviving pair of fixed values I
     * scan inward from both ends and skip equal neighbors after a hit. The bounds save work on many
     * inputs while the worst case remains cubic.
     * </p>
     *
     * <h3>Intuition</h3>
     * <p>
     * The smallest and largest completions of a sorted suffix use its lowest and highest available
     * values. These bounds decide whether a fixed prefix is worth exploring.
     * </p>
     *
     * <h3>Algorithm</h3>
     * <ol>
     *   <li>Return an empty list for null input or fewer than four values. Sort all other inputs in
     *       place.</li>
     *   <li>For each distinct {@code i} and then each distinct {@code j}, use the corresponding
     *       minimum and maximum sums to break or continue.</li>
     *   <li>Initialize {@code left = j + 1} and {@code right = n - 1}. Move inward according to the
     *       sign of the difference from {@code targetLong}.</li>
     *   <li>On a hit, append the quadruplet, move both pointers, and skip repeated values on both
     *       sides. Return the accumulated list.</li>
     * </ol>
     *
     * <h3>Code Walkthrough</h3>
     * <ul>
     *   <li>{@code minForI} and {@code minForJ} use the next three or two elements. Those bounds are
     *       nondecreasing as their fixed index moves.</li>
     *   <li>{@code maxForI} and {@code maxForJ} use the far end of the array and concern only the
     *       current prefix.</li>
     *   <li>Each sum starts with a {@code long} operand. Skipping repeated fixed values and repeated
     *       matches produces one entry per quadruplet.</li>
     * </ul>
     *
     * <h3>Dry Run</h3>
     * <pre>
     * Input: nums = [1,0,-1,0,-2,2], target = 0
     * Sorted: [-2,-1,0,0,1,2]. result = [].
     * i=0 passes bounds [-3,1].
     *   j=1: left=2, right=5, sum=-1. Advance left twice at sums -1.
     *        left=4, right=5, sum=0. Add [-2,-1,1,2].
     *   j=2: left=3, right=5, sum=0. Add [-2,0,0,2].
     *   j=3 repeats 0 and is skipped.
     * i=1 passes bounds [0,2].
     *   j=2: left=3, right=5, sum=1. Decrease right to 4.
     *        Sum=0. Add [-1,0,0,1]. j=3 repeats 0.
     * i=2 has minForI=3. Break.
     * Output: [[-2,-1,1,2],[-2,0,0,2],[-1,0,0,1]]
     * </pre>
     *
     * <h3>Why This Approach Works</h3>
     * <p>
     * A bound excludes a prefix only if every completion lies outside the target. After fixing the
     * first two values, moving a pointer on a mismatch discards only impossible pairs. After a hit,
     * reusing either matched value would require reusing the same partner value, so skipping repeats
     * preserves every distinct answer.
     * </p>
     *
     * <h3>Complexity Analysis</h3>
     * <ul>
     *   <li>Time is O(n log(n + 1) + n^3 + q) worst case, for input length {@code n} and {@code q}
     *       output rows. Pruning can leave just sorting and a constant number of bound checks.</li>
     *   <li>Auxiliary space is O(n) worst case for the active JDK primitive sort, with O(1) scan
     *       state. Returned rows and their list use O(q) space.</li>
     * </ul>
     *
     * <h3>Edge Cases</h3>
     * <ul>
     *   <li>For five copies of 2 and target 8, the hit advances through the duplicate run and
     *       produces one row.</li>
     *   <li>A target below the smallest possible sum ends the outer loop immediately after sorting.</li>
     * </ul>
     *
     * <h3>Advantages</h3>
     * <ul>
     *   <li>Returns an eager, request-local result. Bounds skip entire suffix searches and duplicate
     *       handling avoids a separate set.</li>
     * </ul>
     *
     * <h3>Limitations and Trade-offs</h3>
     * <ul>
     *   <li>Sorting changes the caller array. Inputs with broad feasible ranges can still require
     *       cubic scanning. Recursive reduction is useful for varying the requested tuple size,
     *       while these bounds are specialized to four values.</li>
     * </ul>
     */
    record Solution2() {
        public List<List<Integer>> fourSum(int[] nums, int target) {
            List<List<Integer>> result = new ArrayList<>();
            if (nums == null || nums.length < 4) {
                return result;
            }

            Arrays.sort(nums);
            int n = nums.length;
            long targetLong = target;

            for (int i = 0; i < n - 3; i++) {
                if (i > 0 && nums[i] == nums[i - 1]) {
                    continue;
                }

                long minForI = (long) nums[i] + nums[i + 1] + nums[i + 2] + nums[i + 3];
                if (minForI > targetLong) {
                    break;
                }
                long maxForI = (long) nums[i] + nums[n - 3] + nums[n - 2] + nums[n - 1];
                if (maxForI < targetLong) {
                    continue;
                }

                for (int j = i + 1; j < n - 2; j++) {
                    if (j > i + 1 && nums[j] == nums[j - 1]) {
                        continue;
                    }

                    long minForJ = (long) nums[i] + nums[j] + nums[j + 1] + nums[j + 2];
                    if (minForJ > targetLong) {
                        break;
                    }
                    long maxForJ = (long) nums[i] + nums[j] + nums[n - 2] + nums[n - 1];
                    if (maxForJ < targetLong) {
                        continue;
                    }

                    int left = j + 1;
                    int right = n - 1;

                    while (left < right) {
                        long sum = (long) nums[i] + nums[j] + nums[left] + nums[right];

                        if (sum == targetLong) {
                            result.add(Arrays.asList(nums[i], nums[j], nums[left], nums[right]));
                            left++;
                            right--;

                            while (left < right && nums[left] == nums[left - 1]) {
                                left++;
                            }
                            while (left < right && nums[right] == nums[right + 1]) {
                                right--;
                            }
                        } else if (sum < targetLong) {
                            left++;
                        } else {
                            right--;
                        }
                    }
                }
            }
            return result;
        }
    }

    /**
     * Reduces 4Sum to smaller target-sum searches and solves the final pair with two pointers.
     *
     * <h2>Approach: Recursive k-Sum With Average Pruning</h2>
     *
     * <h3>Interview Explanation</h3>
     * <p>
     * I sort the array and choose the next value from the available suffix. Each choice lowers the
     * remaining target and moves the start index forward, so any tuple constructed uses distinct
     * positions. Before recursing I use the target divided by the remaining count to rule out values
     * outside the suffix extrema. When only two values remain, I use a sorted two-pointer scan. I
     * prepend each chosen value while unwinding. This structure generalizes to fixed-size k-sum
     * searches, and it allocates intermediate lists at each returned level.
     * </p>
     *
     * <h3>Intuition</h3>
     * <p>
     * A valid suffix tuple has an average between the smallest and largest available values. A
     * sorted suffix also makes duplicate choices adjacent at each recursion depth.
     * </p>
     *
     * <h3>Algorithm</h3>
     * <ol>
     *   <li>Sort {@code nums} in place and call {@code kSum(nums, target, 0, 4)}.</li>
     *   <li>Return an empty list when the suffix is exhausted or the truncated average falls outside
     *       the suffix extrema.</li>
     *   <li>For {@code k == 2}, call {@code twoSum()}. Otherwise try each distinct value and recurse
     *       on the following suffix with the reduced target.</li>
     *   <li>At the two-sum level, move past sums that are too low or high and skip previously used
     *       boundary values. Record a hit and move both pointers.</li>
     *   <li>Build a new row from the current choice and append the suffix result using {@code
     *       res.getLast().addAll(subset)}.</li>
     * </ol>
     *
     * <h3>Code Walkthrough</h3>
     * <ul>
     *   <li>{@code target} in {@code kSum()} stays a {@code long} as chosen values are subtracted.
     *       The base sum {@code currSum} is an {@code int}.</li>
     *   <li>{@code i == start || nums[i - 1] != nums[i]} permits the first occurrence at each depth,
     *       even when the previous depth chose that same value.</li>
     *   <li>The right duplicate check compares {@code nums[hi]} with {@code nums[hi + 1]}. The left
     *       check compares against {@code nums[lo - 1]}. Bounds protect both reads.</li>
     * </ul>
     *
     * <h3>Dry Run</h3>
     * <pre>
     * Input: nums = [2,2,2,2,2], target = 8
     * Sorted input unchanged. kSum(start=0, k=4, target=8) has avgVal=2.
     * Choose i=0. kSum(start=1, k=3, target=6) has avgVal=2.
     * Choose i=1. kSum(start=2, k=2, target=4) calls twoSum.
     * lo=2, hi=4 gives sum 4. Add [2,2], then lo=3, hi=3. Stop.
     * Prepend the second 2 to form [2,2,2]. Skip repeated siblings.
     * Prepend the first 2 to form [2,2,2,2]. Skip repeated siblings.
     * Output: [[2,2,2,2]]
     *
     * Direct helper call outside the problem bounds:
     * twoSum([1500000000,1500000000], 3000000000L, 0)
     * lo=0, hi=1. currSum wraps to -1294967296 and lo advances.
     * Actual output: []. The mathematical pair sums to 3000000000.
     * </pre>
     *
     * <h3>Why This Approach Works</h3>
     * <p>
     * If a completion exists, its true average, and therefore its truncation toward zero, lies
     * between the integer suffix extrema. For each distinct prefix, recursion explores completions
     * in increasing index order. At the base, pointer moves discard impossible pairs, and duplicate
     * skips preserve one pair per value combination. Prepending each fixed value gives all distinct
     * quadruplets.
     * </p>
     *
     * <h3>Complexity Analysis</h3>
     * <ul>
     *   <li>Time is O(n log(n + 1) + n^3 + q) worst case for input length {@code n} and {@code q}
     *       quadruplets. Two prefix levels each have up to n choices, followed by a linear scan. At
     *       fixed k=4, copying each successful suffix row costs constant time per level.</li>
     *   <li>The stack has O(1) depth for 4Sum. JDK sorting can use O(n) workspace. Recursion also
     *       builds temporary result lists, with O(n) pairs for an active two-sum and O(n^2) triples
     *       for an active three-sum. For this fixed-depth entry point, retained successful suffix
     *       rows are bounded by O(q), giving O(n + q) auxiliary space beyond the O(q) final output.</li>
     * </ul>
     *
     * <h3>Edge Cases</h3>
     * <ul>
     *   <li>Fewer than four values produce an empty result. Equal values at different recursive
     *       depths can participate when enough copies exist.</li>
     *   <li>A sum of two allowed values has magnitude at most 2,000,000,000 and fits in {@code int}.
     *       Wider values passed directly to {@code twoSum()} can overflow.</li>
     * </ul>
     *
     * <h3>Advantages</h3>
     * <ul>
     *   <li>Uses one general recursive structure and a linear two-sum base case. It needs no global
     *       result set.</li>
     * </ul>
     *
     * <h3>Limitations and Trade-offs</h3>
     * <ul>
     *   <li>The average bound is weaker than checking the exact minimum and maximum tuples.
     *       Truncation can leave extra branches to explore. The helper assumes sorted input and
     *       valid arguments.</li>
     *   <li>The recursive approach sorts the caller array and copies partial rows. {@code
     *       List.getLast()} requires Java 21 or later.</li>
     * </ul>
     */
    class Solution3 {
        public List<List<Integer>> fourSum(int[] nums, int target) {
            Arrays.sort(nums);
            return kSum(nums, target, 0, 4);
        }

        public List<List<Integer>> kSum(int[] nums, long target, int start, int k) {
            List<List<Integer>> res = new ArrayList<>();

            // If we have run out of numbers to add, return res.
            if (start == nums.length) {
                return res;
            }

            // There are k remaining values to add to the sum. The
            // average of these values is at least target / k.
            long avgVal = target / k;

            // We cannot obtain a sum of target if the smallest value
            // in nums is greater than target / k or if the largest
            // value in nums is smaller than target / k.
            if (
                    nums[start] > avgVal || avgVal > nums[nums.length - 1]
            ) {
                return res;
            }

            if (k == 2) {
                return twoSum(nums, target, start);
            }

            for (int i = start; i < nums.length; ++i) {
                if (i == start || nums[i - 1] != nums[i]) {
                    for (List<Integer> subset : kSum(
                            nums,
                            target - nums[i],
                            i + 1,
                            k - 1
                    )) {
                        res.add(new ArrayList<>(List.of(nums[i])));
                        res.getLast().addAll(subset);
                    }
                }
            }

            return res;
        }

        public List<List<Integer>> twoSum(int[] nums, long target, int start) {
            List<List<Integer>> res = new ArrayList<>();
            int lo = start, hi = nums.length - 1;

            while (lo < hi) {
                int currSum = nums[lo] + nums[hi];
                if (currSum < target || (lo > start && nums[lo] == nums[lo - 1])) {
                    ++lo;
                } else if (
                        currSum > target ||
                                (hi < nums.length - 1 && nums[hi] == nums[hi + 1])
                ) {
                    --hi;
                } else {
                    res.add(Arrays.asList(nums[lo++], nums[hi--]));
                }
            }

            return res;
        }
    }
}
