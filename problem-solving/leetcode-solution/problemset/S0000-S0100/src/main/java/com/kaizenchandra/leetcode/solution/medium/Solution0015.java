package com.kaizenchandra.leetcode.solution.medium;

import java.util.*;

/**
 * LeetCode 15. 3Sum.
 * Finds unique value triplets at distinct indices that sum to zero.
 *
 * @see <a href="https://leetcode.com/problems/3sum/description/">LeetCode problem</a>
 */
public class Solution0015 {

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
     * <h2>Approach: Shared Sorted Two-Pointer Scan via Record Entry Point</h2>
     *
     * <h3>Interview Explanation</h3>
     * <p>
     * I preserve this record's entry point by delegating to the shared sorted scan. The helper sorts the
     * caller's array, fixes each distinct nonpositive value as the first element, and uses two pointers to
     * find matching values in the suffix. It skips duplicate candidates at the first position and after
     * each match. The scan is quadratic in the worst case and uses constant pointer state after sorting.
     * The record adds no search state and exposes the helper's read-only result.
     * </p>
     *
     * <h3>Intuition</h3>
     * <p>
     * With the first value fixed, sorted endpoints let the helper eliminate all pairs involving one
     * endpoint at a time.
     * </p>
     *
     * <h3>Algorithm</h3>
     * <ol>
     *   <li>Forward {@code nums} to {@code threeSumWithTwoPointers()} .</li>
     *   <li>In the helper, sort in place, fix a distinct first value, and scan with opposing endpoints.</li>
     *   <li>Skip repeated values as candidates are consumed and return the helper's unmodifiable list.</li>
     * </ol>
     *
     * <h3>Code Walkthrough</h3>
     * <ul>
     *   <li>{@code Optimize.threeSum()} passes the original array reference to the helper.</li>
     *   <li>The helper uses a {@code long sum} and the sign of that sum to move {@code left} or
     *       {@code right} .</li>
     * </ul>
     *
     * <h3>Dry Run</h3>
     * <pre>
     * Input: nums = [0, -1, 1, 0, 0]
     * Delegate sorts to [-1, 0, 0, 0, 1].
     * first = 0: endpoints 1 and 4 give [-1,0,1]. Skip repeated left zeros.
     * first = 1: endpoints 2 and 4 give sum 1. Decrement right, then save [0,0,0].
     * first = 2: skip the repeated first zero.
     * Output: [[-1,0,1], [0,0,0]].
     * </pre>
     *
     * <h3>Why This Approach Works</h3>
     * <p>
     * The helper scans all distinct nonpositive first values. For each, moving the left pointer on a
     * negative sum or the right pointer on a positive sum eliminates only impossible pairs. Skipping equal
     * values eliminates duplicate triplets.
     * </p>
     *
     * <h3>Complexity Analysis</h3>
     * <ul>
     *   <li><b>Time.</b> O(1 + n²) worst case for n values, including the O(n log n) sort.</li>
     *   <li><b>Auxiliary space.</b> O(1) for the wrapper and scan, plus up to O(n) sorting workspace on
     *       JDK 25. Returned triplets use O(1 + k) for k matches.</li>
     * </ul>
     *
     * <h3>Edge Cases</h3>
     * <ul>
     *   <li>All-positive arrays stop after sorting. Arrays with fewer than three entries yield an empty
     *       list.</li>
     * </ul>
     *
     * <h3>Advantages</h3>
     * <ul>
     *   <li>Keeps a stateless record entry point and reuses the same canonical triplet logic as
     *       {@link Solution} .</li>
     * </ul>
     *
     * <h3>Limitations and Trade-offs</h3>
     * <ul>
     *   <li>Mutates the input by sorting and shares the helper's scan and sorting costs. Use the hashing
     *       approach when retaining input order matters.</li>
     * </ul>
     */
    public record Optimize() {
        public List<List<Integer>> threeSum(int[] nums) {
            return threeSumWithTwoPointers(nums);
        }
    }

    /**
     * <h2>Approach: Exhaustive Triplet Search with Canonical Deduplication</h2>
     *
     * <h3>Interview Explanation</h3>
     * <p>
     * I enumerate every combination of three indices. I compute the first two values' sum once per inner
     * scan, and check each later index for a zero total. A successful triplet is sorted into a canonical
     * value order before I insert it into a linked hash set. That removes duplicates caused by different
     * index triples and keeps discovery order. This is straightforward and leaves the input untouched, at
     * the cost of a cubic search and extra space proportional to the unique answers.
     * </p>
     *
     * <h3>Intuition</h3>
     * <p>
     * Distinct index triples can produce the same triplet of values. Sorting the three values yields a
     * common key for every such triple.
     * </p>
     *
     * <h3>Algorithm</h3>
     * <ol>
     *   <li>Initialize {@code triplets} as a {@code LinkedHashSet} .</li>
     *   <li>Enumerate {@code first < second < third} , computing {@code pairSum} before the innermost
     *       loop.</li>
     *   <li>Canonicalize and insert each match with {@code sortedTriplet()} .</li>
     *   <li>Copy the set into an unmodifiable list.</li>
     * </ol>
     *
     * <h3>Code Walkthrough</h3>
     * <ul>
     *   <li>The first operand of {@code pairSum} is widened to {@code long} .</li>
     *   <li>{@code sortedTriplet()} sorts just three values in a new array, preserving {@code nums} .</li>
     * </ul>
     *
     * <h3>Dry Run</h3>
     * <pre>
     * Input: nums = [1, 0, -1, 0]
     * Start: triplets empty.
     * Indices (0,1,2) give zero. Save [-1,0,1].
     * (0,1,3) sums to 1. (0,2,3) gives the same sorted triplet and is deduplicated.
     * (1,2,3) sums to -1.
     * Output: [[-1,0,1]].
     * </pre>
     *
     * <h3>Why This Approach Works</h3>
     * <p>
     * The loops cover every distinct index triple, and the wide sum checks its value exactly. Sorting and
     * set equality retain one entry for each unique value triplet.
     * </p>
     *
     * <h3>Complexity Analysis</h3>
     * <ul>
     *   <li><b>Time.</b> O(1 + n³) expected for n values, with constant-size sorting and expected
     *       constant-time set operations on hits.</li>
     *   <li><b>Auxiliary space.</b> O(1 + k) for the set of k unique matches and copying references.
     *       Output takes O(1 + k).</li>
     * </ul>
     *
     * <h3>Edge Cases</h3>
     * <ul>
     *   <li>Fewer than three inputs find no triplets. Repeated zeros produce one value triplet when there
     *       are at least three copies.</li>
     * </ul>
     *
     * <h3>Advantages</h3>
     * <ul>
     *   <li>Works on an unsorted input without modifying its order.</li>
     * </ul>
     *
     * <h3>Limitations and Trade-offs</h3>
     * <ul>
     *   <li>Always tests all index triples. The two-pointer scan discards many candidates after sorting.</li>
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
     * <h2>Approach: Per-Anchor Hash Set with Canonical Deduplication</h2>
     *
     * <h3>Interview Explanation</h3>
     * <p>
     * I fix one value and walk the suffix while remembering values already seen for that anchor. For each
     * new value, I compute the third value needed to reach zero and look for it in the set. I query before
     * inserting, so a matched complement always uses an earlier suffix index. Since different anchors and
     * pairs can still generate the same triplet, I canonicalize successful triplets in a second set. The
     * input stays untouched, with expected quadratic time and space for both kinds of sets.
     * </p>
     *
     * <h3>Intuition</h3>
     * <p>
     * Fixing one index turns the remaining search into a two-sum complement lookup over the suffix.
     * </p>
     *
     * <h3>Algorithm</h3>
     * <ol>
     *   <li>Initialize the linked set of triplets.</li>
     *   <li>For each anchor, start a new {@code seen} set for its suffix.</li>
     *   <li>Compute the complement, check its range and membership, and add the sorted triplet on a hit.</li>
     *   <li>Add the current suffix value and eventually copy the unique results.</li>
     * </ol>
     *
     * <h3>Code Walkthrough</h3>
     * <ul>
     *   <li>{@code fitsInInt(complement)} prevents a narrowed long from matching an unrelated value.</li>
     *   <li>{@code seen.add(nums[second])} follows the membership check to enforce distinct indices.</li>
     * </ul>
     *
     * <h3>Dry Run</h3>
     * <pre>
     * Input: nums = [1, 0, -1, 0]
     * Start: triplets empty. For first = 0, seen starts empty.
     * second = 1: need -1, miss, store 0.
     * second = 2: need 0, hit. Save [-1,0,1], then store -1.
     * second = 3: need -1, hit the same canonical triplet. Later anchors give no new matches.
     * Output: [[-1,0,1]].
     * </pre>
     *
     * <h3>Why This Approach Works</h3>
     * <p>
     * Any valid index triple has an earliest anchor and two later indices. At the later suffix index, the
     * earlier one's value is in {@code seen} . Canonical value order prevents repeated outputs.
     * </p>
     *
     * <h3>Complexity Analysis</h3>
     * <ul>
     *   <li><b>Time.</b> O(1 + n²) expected for n values with expected constant-time set operations.</li>
     *   <li><b>Auxiliary space.</b> O(1 + n + k) for the active suffix set and global deduplication of k
     *       matches. Output takes O(1 + k).</li>
     * </ul>
     *
     * <h3>Edge Cases</h3>
     * <ul>
     *   <li>A duplicate value is usable only after an occurrence has been seen. An out-of-range complement
     *       is ignored.</li>
     * </ul>
     *
     * <h3>Advantages</h3>
     * <ul>
     *   <li>Avoids sorting and preserves the input order while improving on exhaustive enumeration.</li>
     * </ul>
     *
     * <h3>Limitations and Trade-offs</h3>
     * <ul>
     *   <li>Allocates a fresh set per anchor and boxes values. Sorted two pointers avoid hash storage
     *       after sorting.</li>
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
     * <h2>Approach: Sorted Anchors with Binary-Search Complements</h2>
     *
     * <h3>Interview Explanation</h3>
     * <p>
     * I sort the array, choose the first two values, and binary-search only the suffix after them for the
     * third value. Sorting lets me skip duplicate first and second values before searching, and the suffix
     * enforces distinct indices. I compute the complement in long arithmetic and only narrow if it fits.
     * This approach gives an expected-value-free bound, but it performs an extra logarithmic search per
     * pair compared with a two-pointer scan.
     * </p>
     *
     * <h3>Intuition</h3>
     * <p>
     * Once two values are fixed, only one third value can satisfy the equation.
     * </p>
     *
     * <h3>Algorithm</h3>
     * <ol>
     *   <li>Sort {@code nums} in place.</li>
     *   <li>Visit unique first values until the first positive value, and unique second values after each
     *       first.</li>
     *   <li>Compute and range-check the complement, then binary-search the suffix.</li>
     *   <li>Append one triplet on success and return the unmodifiable view.</li>
     * </ol>
     *
     * <h3>Code Walkthrough</h3>
     * <ul>
     *   <li>{@code first > 0 && nums[first] == nums[first - 1]} skips matching first values.</li>
     *   <li>The search range starts at {@code second + 1} and ends before {@code nums.length} .</li>
     *   <li>The second-value skip permits a first attempt even when its value equals the first value.</li>
     * </ul>
     *
     * <h3>Dry Run</h3>
     * <pre>
     * Input: nums = [1, -1, 0, 0, 2]
     * Sort to [-1, 0, 0, 1, 2]. Start with an empty result.
     * first = 0, second = 1: find 1 in the suffix and append [-1,0,1].
     * second = 2 repeats 0, so skip. second = 3 needs 0 and misses in suffix [2].
     * first = 1: later 0 needs another 0, which the suffix lacks. No further hits.
     * Output: [[-1,0,1]].
     * </pre>
     *
     * <h3>Why This Approach Works</h3>
     * <p>
     * Every sorted triplet is determined by its first two values and unique complement. Testing the
     * earliest available occurrences of the first two distinct choices leaves the largest valid suffix and
     * preserves enough duplicates for repeated-value triplets.
     * </p>
     *
     * <h3>Complexity Analysis</h3>
     * <ul>
     *   <li><b>Time.</b> O(1 + n² log(n + 1)) worst case for n values, including sorting.</li>
     *   <li><b>Auxiliary space.</b> O(1) for searching, plus up to O(n) sorting workspace on JDK 25.
     *       Output takes O(1 + k) for k matches.</li>
     * </ul>
     *
     * <h3>Edge Cases</h3>
     * <ul>
     *   <li>All-positive arrays stop after sorting. For an all-zero array, three occurrences yield one
     *       result.</li>
     * </ul>
     *
     * <h3>Advantages</h3>
     * <ul>
     *   <li>Avoids a global deduplication set and uses bounded binary searches on the suffix.</li>
     * </ul>
     *
     * <h3>Limitations and Trade-offs</h3>
     * <ul>
     *   <li>Mutates the input and repeats a search for every eligible pair. The two-pointer method shares
     *       work across those pairs.</li>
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
     * <h2>Approach: Frequency Map over Distinct Values</h2>
     *
     * <h3>Interview Explanation</h3>
     * <p>
     * I count occurrences, sort just the distinct values, and enumerate the first and second values in
     * nondecreasing order. The third follows from the target zero. If the implied third falls below the
     * second, increasing the second only makes the ordering worse, so I can stop that inner scan. The
     * counts ensure that repeated values correspond to enough original indices. This is useful on
     * duplicate-heavy inputs because the quadratic part depends on the distinct count rather than the
     * input length.
     * </p>
     *
     * <h3>Intuition</h3>
     * <p>
     * Choosing ordered values removes permutation duplicates, and their frequencies carry just enough
     * information to enforce distinct indices.
     * </p>
     *
     * <h3>Algorithm</h3>
     * <ol>
     *   <li>Populate {@code counts} and sort its keys into {@code values} .</li>
     *   <li>For each nonpositive first value, allow the same second value only if the first has multiple
     *       copies.</li>
     *   <li>Compute {@code third} in wide arithmetic and handle ordering and range, then test its required
     *       count.</li>
     *   <li>Append a triplet for each successful count check.</li>
     * </ol>
     *
     * <h3>Code Walkthrough</h3>
     * <ul>
     *   <li>{@code secondStart} enforces the first value's multiplicity before the inner scan.</li>
     *   <li>{@code requiredCount} is three if all values coincide, two if only the second and third
     *       coincide, and one otherwise.</li>
     * </ul>
     *
     * <h3>Dry Run</h3>
     * <pre>
     * Input: nums = [-2, 0, 1, 1, 1]
     * Counts: {-2=1, 0=1, 1=3}. Sorted values = [-2,0,1].
     * first = -2, second = 0: inferred 2 is absent.
     * first = -2, second = 1: need two copies of 1, so append [-2,1,1].
     * first = 0, second = 1: inferred -1 is below 1, so break.
     * Output: [[-2,1,1]].
     * </pre>
     *
     * <h3>Why This Approach Works</h3>
     * <p>
     * Each valid triplet has a unique nondecreasing order. Complement arithmetic gives the only possible
     * third value, and the frequency checks are equivalent to having enough different positions for every
     * repeated value.
     * </p>
     *
     * <h3>Complexity Analysis</h3>
     * <ul>
     *   <li><b>Time.</b> Expected O(1 + n + u²), where n is input length and u is the number of distinct
     *       values, including sorting the u keys.</li>
     *   <li><b>Auxiliary space.</b> O(1 + u) for the map, key array, and sort workspace. Output takes O(1
     *       + k) for k triplets.</li>
     * </ul>
     *
     * <h3>Edge Cases</h3>
     * <ul>
     *   <li>Three zeros are output only if the count is at least three. A computed third above
     *       {@code Integer.MAX_VALUE} is skipped.</li>
     * </ul>
     *
     * <h3>Advantages</h3>
     * <ul>
     *   <li>Keeps the input array in its original order and reduces the scan when many values repeat.</li>
     * </ul>
     *
     * <h3>Limitations and Trade-offs</h3>
     * <ul>
     *   <li>Hashing and key sorting add overhead on mostly distinct input. The sorted-pointer approach
     *       avoids a frequency map after sorting.</li>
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
     * <h2>Approach: Shared Sorted Two-Pointer Scan via Instance Class</h2>
     *
     * <h3>Interview Explanation</h3>
     * <p>
     * I fix a first value and search for the remaining pair in the sorted suffix. This instance class uses
     * a shared helper that stops selecting first values once they are positive. The two endpoints move
     * inward according to whether the sum is too high or too low. After a match, the helper skips runs of
     * the matched endpoint values so that each output is unique. The method gives a quadratic worst-case
     * scan and returns the helper's unmodifiable result.
     * </p>
     *
     * <h3>Intuition</h3>
     * <p>
     * For a fixed first value, the smallest and largest suffix candidates bound all sums using one of
     * those endpoints.
     * </p>
     *
     * <h3>Algorithm</h3>
     * <ol>
     *   <li>Call {@code threeSumWithTwoPointers(nums)} .</li>
     *   <li>In the helper, sort, scan each distinct first value, and move endpoints by the sign of the
     *       long sum.</li>
     *   <li>On equality, emit the triplet and advance past duplicate endpoints before continuing.</li>
     *   <li>Return the unmodifiable list.</li>
     * </ol>
     *
     * <h3>Code Walkthrough</h3>
     * <ul>
     *   <li>{@code Solution} is an inner instance class with the same helper as {@link Optimize} .</li>
     *   <li>The helper's strict {@code left < right} guard guarantees distinct suffix indices.</li>
     * </ul>
     *
     * <h3>Dry Run</h3>
     * <pre>
     * Input: nums = [-4, 2, -1, 0, 3]
     * Sort to [-4, -1, 0, 2, 3].
     * first = 0: endpoints -1 and 3 give -2, then 0 and 3 give -1, then 2 and 3 give 1. No hit.
     * first = 1: endpoints 0 and 3 give 2, then 0 and 2 give 1. No hit.
     * first = 2: 0 + 2 + 3 is positive.
     * Output: [].
     * </pre>
     *
     * <h3>Why This Approach Works</h3>
     * <p>
     * A negative sum makes the current left value too small even with the largest remaining right value. A
     * positive sum makes the current right value too large even with the smallest remaining left value.
     * This rules out exactly the values each move drops.
     * </p>
     *
     * <h3>Complexity Analysis</h3>
     * <ul>
     *   <li><b>Time.</b> O(1 + n²) worst case for n values, including sorting.</li>
     *   <li><b>Auxiliary space.</b> O(1) for the scan plus up to O(n) sorting workspace on JDK 25. Output
     *       takes O(1 + k) for k matches.</li>
     * </ul>
     *
     * <h3>Edge Cases</h3>
     * <ul>
     *   <li>All-positive values stop anchor selection after sorting. Three equal zeros are represented
     *       once when present.</li>
     * </ul>
     *
     * <h3>Advantages</h3>
     * <ul>
     *   <li>Reuses the tested shared search and enforces uniqueness within the scan.</li>
     * </ul>
     *
     * <h3>Limitations and Trade-offs</h3>
     * <ul>
     *   <li>The shared sort mutates the input. The inner class entry point needs an enclosing instance,
     *       whereas the record entry point can be constructed directly.</li>
     * </ul>
     */
    public class Solution {
        public List<List<Integer>> threeSum(int[] nums) {
            return threeSumWithTwoPointers(nums);
        }
    }
}
