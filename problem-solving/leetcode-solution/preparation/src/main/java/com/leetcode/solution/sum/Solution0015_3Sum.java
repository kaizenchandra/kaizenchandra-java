package com.leetcode.solution.sum;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * LeetCode 15. 3Sum. Returns unique triplets of values from distinct indices that sum to zero.
 *
 * <p><a href="https://leetcode.com/problems/3sum/">LeetCode problem</a></p>
 */
public class Solution0015_3Sum {

    private static List<List<Integer>> threeSumWithTwoPointers(int[] nums) {
        Arrays.sort(nums);
        List<List<Integer>> triplets = new ArrayList<>();
        for (int first = 0; first < nums.length - 2 && nums[first] <= 0; first++) {
            if (first > 0 && nums[first] == nums[first - 1]) {
                continue;
            }

            int left = first + 1;
            int right = nums.length - 1;
            while (left < right) {
                long sum = (long) nums[first] + nums[left] + nums[right];
                if (sum < 0) {
                    left++;
                } else if (sum > 0) {
                    right--;
                } else {
                    triplets.add(List.of(nums[first], nums[left], nums[right]));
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
        }
        return Collections.unmodifiableList(triplets);
    }

    private static List<Integer> sortedTriplet(int first, int second, int third) {
        int[] values = {first, second, third};
        Arrays.sort(values);
        return List.of(values[0], values[1], values[2]);
    }

    private static boolean fitsInInt(long value) {
        return value >= Integer.MIN_VALUE && value <= Integer.MAX_VALUE;
    }

    /**
     * Preserves the original entry point for the shared sorted two-pointer implementation.
     *
     * <h2>Approach: Shared Sorting and Two-Pointer Scan</h2>
     *
     * <h3>Interview Explanation</h3>
     * <p>
     * I sort the input, fix one value, and look for two later values whose sum cancels it. With the
     * suffix sorted, a negative total tells me to move the left index up and a positive total tells
     * me to move the right index down. When I find zero, I record the triplet and skip the
     * duplicates at that anchor and pointer values. The record delegates all this work to the
     * shared helper, so it has the same mutation and result behavior as the nested class entry
     * point.
     * </p>
     *
     * <h3>Intuition</h3>
     * <p>
     * Sorting makes each pointer movement monotone and groups duplicate values so equal value
     * triples can be suppressed.
     * </p>
     *
     * <h3>Algorithm</h3>
     * <ol>
     *   <li>Forward {@code nums} to {@code threeSumWithTwoPointers}, which sorts it in place.</li>
     *   <li>The helper fixes each distinct nonpositive {@code first} and moves {@code left} and
     *       {@code right} inward.</li>
     *   <li>For a zero sum it records a triple, advances both pointers, and skips adjacent equal
     *       values.</li>
     * </ol>
     *
     * <h3>Code Walkthrough</h3>
     * <ul>
     *   <li>{@code Solution1.threeSum} holds no search state. The helper uses {@code long sum} for
     *       exact int-triplet arithmetic.</li>
     *   <li>The delegate returns a read-only outer list of immutable triplets.</li>
     * </ul>
     *
     * <h3>Dry Run</h3>
     * <pre>
     * Input [1,-1,0,0]. Sorted [-1,0,0,1], output initially empty.
     * Anchor -1 with endpoints 0 and 1 gives zero; record [-1,0,1].
     * The remaining anchor 0 finds sum 1 and moves its right pointer inward.
     * Output [[-1,0,1]].
     * </pre>
     *
     * <h3>Why This Approach Works</h3>
     * <p>
     * If an extreme pair is too small or too large, all pairs on the discarded boundary fail in the
     * same direction. Skipping equal-valued matches preserves each possible value triple exactly
     * once.
     * </p>
     *
     * <h3>Complexity Analysis</h3>
     * <ul>
     *   <li><b>Time complexity</b> is O(n^2) worst case for n values, including sorting. Early
     *       termination can leave only sorting work.</li>
     *   <li><b>Auxiliary space complexity</b> is O(1) search state. Primitive sorting may use O(n)
     *       work storage, and k returned triples use O(k).</li>
     * </ul>
     *
     * <h3>Edge Cases</h3>
     * <ul>
     *   <li>Fewer than three values produce an empty result. An all-zero input with at least three
     *       values produces one triple.</li>
     * </ul>
     *
     * <h3>Advantages</h3>
     * <ul>
     *   <li>Shares the scan and duplicate handling across both entry points.</li>
     * </ul>
     *
     * <h3>Limitations and Trade-offs</h3>
     * <ul>
     *   <li>Mutates the input order. The hashing and frequency variants preserve it.</li>
     * </ul>
     */
    public record Solution1() {
        public List<List<Integer>> threeSum(int[] nums) {
            return threeSumWithTwoPointers(nums);
        }
    }

    /**
     * Tests every increasing triple of indices and deduplicates value triples in a linked hash set.
     *
     * <h2>Approach: Exhaustive Index Triplets With Canonical Deduplication</h2>
     *
     * <h3>Interview Explanation</h3>
     * <p>
     * I visit each triple of distinct indices in increasing order. I compute the first two values'
     * sum once so the innermost loop just adds the third. When that sum is zero, I sort the three
     * values into a canonical list and put it into a set. That removes duplicates caused by
     * different index choices without sorting the full input. It is a simple baseline with cubic
     * time, while the set and output scale with the number of distinct results.
     * </p>
     *
     * <h3>Intuition</h3>
     * <p>
     * Ordering the indices avoids permutations of the same positions. Canonicalizing the values
     * also merges equivalent triples from different positions.
     * </p>
     *
     * <h3>Algorithm</h3>
     * <ol>
     *   <li>Initialize a {@code LinkedHashSet} of triplets.</li>
     *   <li>Visit each {@code first < second < third}, caching {@code pairSum} for the inner
     *       loop.</li>
     *   <li>For each zero sum, add {@code sortedTriplet} and return {@code List.copyOf(triplets)}
     *       after the scan.</li>
     * </ol>
     *
     * <h3>Code Walkthrough</h3>
     * <ul>
     *   <li>{@code pairSum} uses long arithmetic before adding the third value.</li>
     *   <li>{@code sortedTriplet} sorts a three-element array. The linked set preserves the first
     *       occurrence of each successful value triple.</li>
     * </ul>
     *
     * <h3>Dry Run</h3>
     * <pre>
     * Input [2,-1,-1,0,-1], set initially empty.
     * For indices (0,1), pairSum = 1; third 2 yields [-1,-1,2].
     * third 3 gives 1 and third 4 yields the same triple. The set keeps one.
     * Later indices (0,2,4) repeat that triple. Others miss.
     * Output [[-1,-1,2]].
     * </pre>
     *
     * <h3>Why This Approach Works</h3>
     * <p>
     * Every legal index triple appears once. The set uses ordered values as its identity, so equal
     * value multisets are returned only once.
     * </p>
     *
     * <h3>Complexity Analysis</h3>
     * <ul>
     *   <li><b>Time complexity</b> is Theta(n^3) triple checks for n values, with expected
     *       constant-time set operations per match.</li>
     *   <li><b>Auxiliary space complexity</b> is O(k + 1) for the set's structure and constant-size
     *       candidate work, beyond O(k) returned storage for k unique triples.</li>
     * </ul>
     *
     * <h3>Edge Cases</h3>
     * <ul>
     *   <li>Fewer than three values give an empty list. Repeated zero triples collapse to one set
     *       entry.</li>
     * </ul>
     *
     * <h3>Advantages</h3>
     * <ul>
     *   <li>Keeps the original input order and gives an easy correctness reference.</li>
     * </ul>
     *
     * <h3>Limitations and Trade-offs</h3>
     * <ul>
     *   <li>Even arrays with no matches take cubic time. Successful duplicate index triples also
     *       allocate temporary canonical lists.</li>
     * </ul>
     */
    public record BruteForce() {
        public List<List<Integer>> threeSum(int[] nums) {
            Set<List<Integer>> triplets = new LinkedHashSet<>();
            for (int first = 0; first < nums.length - 2; first++) {
                for (int second = first + 1; second < nums.length - 1; second++) {
                    long pairSum = (long) nums[first] + nums[second];
                    for (int third = second + 1; third < nums.length; third++) {
                        if (pairSum + nums[third] == 0) {
                            triplets.add(sortedTriplet(nums[first], nums[second], nums[third]));
                        }
                    }
                }
            }
            return List.copyOf(triplets);
        }
    }

    /**
     * Looks for each two-value complement among indices already visited for the current anchor.
     *
     * <h2>Approach: Fixed Anchor and Prior-Value Hash Set</h2>
     *
     * <h3>Interview Explanation</h3>
     * <p>
     * I fix an anchor and scan the remainder while keeping a set of values seen since that anchor.
     * For each current value I compute the complement and check the set before inserting the
     * current value. This guarantees the match comes from a different earlier suffix index. I store
     * successful triples in a second set after ordering their values, because different anchors and
     * duplicate values can reach the same result. The approach takes expected quadratic time
     * without modifying the input.
     * </p>
     *
     * <h3>Intuition</h3>
     * <p>
     * For a fixed anchor and current value, exactly one complement can complete a zero sum.
     * </p>
     *
     * <h3>Algorithm</h3>
     * <ol>
     *   <li>For every {@code first}, start a fresh {@code seen} set.</li>
     *   <li>For each {@code second} in the suffix, compute the long {@code complement}. Check
     *       representability and membership before adding the current value.</li>
     *   <li>Canonicalize successful triples in the linked set and return a copy.</li>
     * </ol>
     *
     * <h3>Code Walkthrough</h3>
     * <ul>
     *   <li>{@code fitsInInt} guards the cast when the wanted value cannot occur in the input.</li>
     *   <li>{@code seen} is per anchor; {@code triplets} accumulates unique results across
     *       anchors.</li>
     * </ul>
     *
     * <h3>Dry Run</h3>
     * <pre>
     * Input [0,-2,2,0,0], anchor 0, seen initially empty.
     * Read -2: need 2, miss. Insert -2.
     * Read 2: need -2, hit [-2,0,2]. Insert 2.
     * Read first suffix 0: need 0, miss. Insert 0.
     * Read last 0: hit [0,0,0]. Later duplicate hits are deduplicated.
     * Output [[-2,0,2],[0,0,0]].
     * </pre>
     *
     * <h3>Why This Approach Works</h3>
     * <p>
     * Each legal triple is reachable when the outer index is the anchor and the largest index is
     * queried. Its middle index is already in the set, and query-before-insert ensures it cannot
     * reuse the queried index.
     * </p>
     *
     * <h3>Complexity Analysis</h3>
     * <ul>
     *   <li><b>Time complexity</b> is O(n^2) expected for n values, with constant-time expected
     *       membership, insertion, and canonical deduplication.</li>
     *   <li><b>Auxiliary space complexity</b> is O(n + k) beyond O(k) output for k triples. One
     *       per-anchor set and the global deduplication structure are live.</li>
     * </ul>
     *
     * <h3>Edge Cases</h3>
     * <ul>
     *   <li>A zero complement requires a previously seen zero. Out-of-range complements cannot
     *       match an int.</li>
     * </ul>
     *
     * <h3>Advantages</h3>
     * <ul>
     *   <li>Avoids mutating the input and reduces cubic enumeration to pair scanning.</li>
     * </ul>
     *
     * <h3>Limitations and Trade-offs</h3>
     * <ul>
     *   <li>Rebuilds a hash set for every anchor and uses boxed keys and a second set for output
     *       uniqueness.</li>
     * </ul>
     */
    public record Hashing() {
        public List<List<Integer>> threeSum(int[] nums) {
            Set<List<Integer>> triplets = new LinkedHashSet<>();
            for (int first = 0; first < nums.length - 2; first++) {
                Set<Integer> seen = new HashSet<>();
                for (int second = first + 1; second < nums.length; second++) {
                    long complement = -(long) nums[first] - nums[second];
                    if (fitsInInt(complement) && seen.contains((int) complement)) {
                        triplets.add(sortedTriplet(nums[first], nums[second], (int) complement));
                    }
                    seen.add(nums[second]);
                }
            }
            return List.copyOf(triplets);
        }
    }

    /**
     * For each distinct sorted pair, binary-searches the eligible suffix for its exact complement.
     *
     * <h2>Approach: Sorted Pair Enumeration and Suffix Binary Search</h2>
     *
     * <h3>Interview Explanation</h3>
     * <p>
     * I sort the array so all positions after a chosen pair form a searchable suffix. I fix the
     * first and second values, compute the value needed for zero, and search only beyond the second
     * index. I skip duplicate choices of both fixed positions so I can directly append unique
     * ordered triples. This avoids a deduplication set, but has a logarithmic search for each pair
     * where a two-pointer scan can share its work.
     * </p>
     *
     * <h3>Intuition</h3>
     * <p>
     * Fixing an ordered pair reduces the third-value problem to an exact lookup in a sorted suffix.
     * </p>
     *
     * <h3>Algorithm</h3>
     * <ol>
     *   <li>Sort in place. For each distinct nonpositive anchor, enumerate distinct second
     *       values.</li>
     *   <li>Compute {@code complement} as a long and skip search if it cannot fit in an int.</li>
     *   <li>Use {@code Arrays.binarySearch(nums, second + 1, nums.length, (int) complement)} to
     *       determine whether to append a triple.</li>
     * </ol>
     *
     * <h3>Code Walkthrough</h3>
     * <ul>
     *   <li>Starting the suffix beyond {@code second} enforces distinct indices.</li>
     *   <li>The first allowed occurrence of the second value is kept, leaving the largest remaining
     *       suffix for that value.</li>
     * </ul>
     *
     * <h3>Dry Run</h3>
     * <pre>
     * Input [-2,-2,0,2,2], already sorted. Result initially empty.
     * At first 0, second 1 needs 4 and misses. Second 2 needs 2 and finds it.
     * Second 3 needs 0 in suffix [2] and misses.
     * First 1 is skipped as a repeated anchor. First 2 cannot find its complement.
     * Output [[-2,0,2]].
     * </pre>
     *
     * <h3>Why This Approach Works</h3>
     * <p>
     * The earliest usable occurrences of fixed values leave every possible matching third value at
     * or after its legal suffix start. Distinct fixed value pairs identify unique zero-sum triples.
     * </p>
     *
     * <h3>Complexity Analysis</h3>
     * <ul>
     *   <li><b>Time complexity</b> is O(n^2 log(n + 1)) worst case for n values. Positive-only
     *       anchors can leave just sorting work.</li>
     *   <li><b>Auxiliary space complexity</b> is O(1) during the scan and O(n) possible
     *       primitive-sort workspace, beyond O(k) output for k triples.</li>
     * </ul>
     *
     * <h3>Edge Cases</h3>
     * <ul>
     *   <li>All-positive input has no anchor. An out-of-range complement is ignored.</li>
     * </ul>
     *
     * <h3>Advantages</h3>
     * <ul>
     *   <li>Uses standard binary search and no hash structure for output uniqueness.</li>
     * </ul>
     *
     * <h3>Limitations and Trade-offs</h3>
     * <ul>
     *   <li>Modifies the input and repeats logarithmic lookups that the two-pointer approach
     *       avoids.</li>
     * </ul>
     */
    public record BinarySearch() {
        public List<List<Integer>> threeSum(int[] nums) {
            Arrays.sort(nums);
            List<List<Integer>> triplets = new ArrayList<>();
            for (int first = 0; first < nums.length - 2 && nums[first] <= 0; first++) {
                if (first > 0 && nums[first] == nums[first - 1]) {
                    continue;
                }
                for (int second = first + 1; second < nums.length - 1; second++) {
                    if (second > first + 1 && nums[second] == nums[second - 1]) {
                        continue;
                    }
                    long complement = -(long) nums[first] - nums[second];
                    if (fitsInInt(complement)
                            && Arrays.binarySearch(nums, second + 1, nums.length, (int) complement) >= 0) {
                        triplets.add(List.of(nums[first], nums[second], (int) complement));
                    }
                }
            }
            return Collections.unmodifiableList(triplets);
        }
    }

    /**
     * Enumerates ordered value pairs and validates the occurrence counts of their required third
     * value.
     *
     * <h2>Approach: Sorted Distinct Values With Frequency Checks</h2>
     *
     * <h3>Interview Explanation</h3>
     * <p>
     * I count occurrences, sort the distinct keys, and search triples in nondecreasing value order.
     * For each first and second value, the third is determined. I stop the inner scan if the
     * required third value falls below the second, since later second values only make that
     * inequality worse. Equal first and second values need two copies before the search begins.
     * Equal second and third values are checked for two or three copies as appropriate. This
     * narrows the work to distinct values and preserves input order.
     * </p>
     *
     * <h3>Intuition</h3>
     * <p>
     * Each value multiset has one nondecreasing representation. A frequency map checks whether that
     * representation can use distinct indices.
     * </p>
     *
     * <h3>Algorithm</h3>
     * <ol>
     *   <li>Populate {@code counts} and sort the distinct {@code values}.</li>
     *   <li>Try each nonpositive {@code first}, starting {@code secondIndex} at it only if at least
     *       two copies exist.</li>
     *   <li>Calculate long {@code third}. Break if it is below {@code second}, or continue if it
     *       exceeds the int maximum.</li>
     *   <li>Check {@code requiredCount} for the third and emit the triple when enough copies
     *       exist.</li>
     * </ol>
     *
     * <h3>Code Walkthrough</h3>
     * <ul>
     *   <li>{@code third >= second} also ensures the candidate is at least the int minimum.</li>
     *   <li>If all values are equal, {@code requiredCount} is three. If only the last two match, it
     *       is two.</li>
     * </ul>
     *
     * <h3>Dry Run</h3>
     * <pre>
     * Input [-4,-2,-2,0,2,4]; counts has two -2s, one of each other key.
     * First -4, second 0 emits [-4,0,4]. Second 2 needs two copies of 2 and fails.
     * First -2, second -2 emits [-2,-2,4]; second 0 emits [-2,0,2].
     * A required third below the second stops that inner scan.
     * Output [[-4,0,4],[-2,-2,4],[-2,0,2]].
     * </pre>
     *
     * <h3>Why This Approach Works</h3>
     * <p>
     * Every legal triple has one ordered pair of first and second values and a uniquely determined
     * third. Multiplicity checks enforce distinct source indices.
     * </p>
     *
     * <h3>Complexity Analysis</h3>
     * <ul>
     *   <li><b>Time complexity</b> is O(n + u^2) expected for n input values and u distinct keys,
     *       including O(u log(u + 1)) key sorting.</li>
     *   <li><b>Auxiliary space complexity</b> is O(u + 1) for counts and sorted keys, plus O(k)
     *       output for k triples.</li>
     * </ul>
     *
     * <h3>Edge Cases</h3>
     * <ul>
     *   <li>Three zeroes are required for [0,0,0]. Empty input has no key pairs.</li>
     * </ul>
     *
     * <h3>Advantages</h3>
     * <ul>
     *   <li>Work can be much smaller than a full index scan on duplicate-heavy arrays.</li>
     * </ul>
     *
     * <h3>Limitations and Trade-offs</h3>
     * <ul>
     *   <li>Adds hashing and key sorting even when all values are distinct.</li>
     * </ul>
     */
    public record FrequencyCounting() {
        public List<List<Integer>> threeSum(int[] nums) {
            Map<Integer, Integer> counts = new HashMap<>();
            for (int value : nums) {
                counts.merge(value, 1, Integer::sum);
            }

            int[] values = counts.keySet().stream().mapToInt(Integer::intValue).sorted().toArray();
            List<List<Integer>> triplets = new ArrayList<>();
            for (int firstIndex = 0; firstIndex < values.length && values[firstIndex] <= 0; firstIndex++) {
                int first = values[firstIndex];
                int secondStart = counts.get(first) > 1 ? firstIndex : firstIndex + 1;
                for (int secondIndex = secondStart; secondIndex < values.length; secondIndex++) {
                    int second = values[secondIndex];
                    long third = -(long) first - second;
                    if (third < second) {
                        break;
                    }
                    if (third > Integer.MAX_VALUE) {
                        continue;
                    }

                    int requiredCount = 1;
                    if (third == second) {
                        requiredCount = first == second ? 3 : 2;
                    }
                    if (counts.getOrDefault((int) third, 0) >= requiredCount) {
                        triplets.add(List.of(first, second, (int) third));
                    }
                }
            }
            return Collections.unmodifiableList(triplets);
        }
    }

    /**
     * Returns unique zero-sum triples using a sorted anchor and monotone pointer movement.
     *
     * <h2>Approach: Sort and Sweep Inward Around Each Anchor</h2>
     *
     * <h3>Interview Explanation</h3>
     * <p>
     * I sort the numbers and fix each distinct nonpositive value as the first element of a triple.
     * I start the other two pointers at the edges of the remaining suffix. A low sum means the left
     * value cannot work with any smaller right value, so I advance left. A high sum means I should
     * reduce right. After a match I move both pointers and skip equal values to prevent duplicates.
     * This uses quadratic search time and constant scan state, with in-place input sorting.
     * </p>
     *
     * <h3>Intuition</h3>
     * <p>
     * Once the first value is fixed, the sorted suffix lets a comparison discard an entire boundary
     * of candidate pairs.
     * </p>
     *
     * <h3>Algorithm</h3>
     * <ol>
     *   <li>Call {@code threeSumWithTwoPointers} from {@code threeSum}. Sort {@code nums} and
     *       initialize the result list.</li>
     *   <li>Skip duplicate anchors and stop before a positive anchor. Scan from {@code first + 1}
     *       and the final index.</li>
     *   <li>Move the appropriate boundary by the sign of {@code sum}; after a match emit a triple
     *       and skip duplicate pointer values.</li>
     * </ol>
     *
     * <h3>Code Walkthrough</h3>
     * <ul>
     *   <li>{@code long sum} avoids int overflow when computing the sign.</li>
     *   <li>The result wrapper makes the outer list read-only and {@code List.of} makes each triple
     *       immutable.</li>
     * </ul>
     *
     * <h3>Dry Run</h3>
     * <pre>
     * Input [-2,0,2,-1,1,-1]. Sorted [-2,-1,-1,0,1,2].
     * Anchor -2: with -1 and 2 the sum is negative. Move left through both -1s.
     * Then 0 and 2 give zero. Emit [-2,0,2].
     * Anchor -1: emit [-1,-1,2], then [-1,0,1]. Skip the duplicate anchor.
     * Output [[-2,0,2],[-1,-1,2],[-1,0,1]].
     * </pre>
     *
     * <h3>Why This Approach Works</h3>
     * <p>
     * A sign comparison rules out one boundary for the current anchor by sortedness. A matched left
     * value has only one matching right value, so skipping identical values after emission loses no
     * distinct triple.
     * </p>
     *
     * <h3>Complexity Analysis</h3>
     * <ul>
     *   <li><b>Time complexity</b> is O(n^2) worst case for n values, including sorting.</li>
     *   <li><b>Auxiliary space complexity</b> is O(1) scan state. Primitive sorting can use O(n)
     *       auxiliary space, plus O(k) returned storage for k triples.</li>
     * </ul>
     *
     * <h3>Edge Cases</h3>
     * <ul>
     *   <li>A positive smallest value leaves no possible zero sum. Three equal zeroes yield one
     *       triple.</li>
     * </ul>
     *
     * <h3>Advantages</h3>
     * <ul>
     *   <li>Avoids hash-based deduplication and traverses the suffix in one sweep per anchor.</li>
     * </ul>
     *
     * <h3>Limitations and Trade-offs</h3>
     * <ul>
     *   <li>Sorts the original array. The frequency approach can scan fewer values on
     *       duplicate-heavy inputs.</li>
     * </ul>
     */
    public static class Solution {
        public List<List<Integer>> threeSum(int[] nums) {
            return threeSumWithTwoPointers(nums);
        }
    }
}
