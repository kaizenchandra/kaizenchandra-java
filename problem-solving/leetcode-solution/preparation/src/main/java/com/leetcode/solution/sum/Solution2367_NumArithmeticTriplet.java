package com.leetcode.solution.sum;

import java.util.HashSet;
import java.util.Set;

/**
 * Provides four implementations for counting arithmetic triplets.
 *
 * <h2>LeetCode 2367 - Number of Arithmetic Triplets</h2>
 * <p><b>Difficulty:</b> Easy</p>
 * <p><a href="https://leetcode.com/problems/number-of-arithmetic-triplets/">Official LeetCode problem</a></p>
 *
 * <h3>Problem Statement</h3>
 * <p>
 * Count triples of distinct indices {@code i < j < k} in the zero-indexed array {@code nums}
 * whose two consecutive value differences both equal {@code diff}. The array is strictly
 * increasing, so each qualifying sequence of values corresponds to exactly one index triple.
 * </p>
 *
 * <h3>Example 1</h3>
 * <pre>
 * Input: nums = [0,1,4,6,7,10], diff = 3
 * Output: 2
 * </pre>
 * <p>
 * Official example. The triples by value are {@code (1,4,7)} and {@code (4,7,10)}.
 * </p>
 *
 * <h3>Example 2</h3>
 * <pre>
 * Input: nums = [4,5,6,7,8,9], diff = 2
 * Output: 2
 * </pre>
 * <p>
 * Official example. The triples by value are {@code (4,6,8)} and {@code (5,7,9)}.
 * </p>
 *
 * <h3>Constraints</h3>
 * <ul>
 *   <li>{@code 3 <= nums.length <= 200} and {@code 0 <= nums[i] <= 200}.</li>
 *   <li>{@code nums} is strictly increasing and {@code 1 <= diff <= 50}.</li>
 * </ul>
 *
 * <p>
 * The nested approaches enumerate triples, look up complements in a set or boolean array, or
 * advance three ordered cursors.
 * </p>
 */
public class Solution2367_NumArithmeticTriplet {
    /**
     * Counts arithmetic triplets by enumerating all ordered triples of indices.
     *
     * <h2>Approach: Exhaustive Triplet Enumeration</h2>
     *
     * <h3>Interview Explanation</h3>
     * <p>
     * I use three nested loops with each index starting after the preceding one. Each loop boundary
     * leaves room for the later indices, so every legal triple is examined once. I compare the first
     * gap to the required difference and check the second gap only on a first match. I return the
     * counter after all triples have been visited. This is a cubic baseline with constant space and
     * no extra data structure.
     * </p>
     *
     * <h3>Intuition</h3>
     * <p>
     * The loop bounds enforce index ordering, leaving only the two adjacent difference checks.
     * </p>
     *
     * <h3>Algorithm</h3>
     * <ol>
     *   <li>Set {@code count = 0} and cache {@code n = nums.length}.</li>
     *   <li>Choose {@code i} through {@code n - 3}, {@code j} from {@code i + 1} through {@code n -
     *       2}, and {@code k} from {@code j + 1} through {@code n - 1}.</li>
     *   <li>Increment the count when both gaps equal {@code diff}. Return after the loops finish.</li>
     * </ol>
     *
     * <h3>Code Walkthrough</h3>
     * <ul>
     *   <li>The expression {@code nums[j] - nums[i] == diff} runs first. Java short-circuits the
     *       second subtraction on failure.</li>
     *   <li>A failed check never breaks a loop, even if strict ordering would permit pruning.</li>
     * </ul>
     *
     * <h3>Dry Run</h3>
     * <pre>
     * Input: nums = [0,1,4,6,7,10], diff = 3
     * count = 0. For i=0, no j gives a first gap of 3.
     * With i=1 and j=2, k=3 gives gap 2 and k=4 gives gap 3.
     *   Count (1,2,4). With k=5 the second gap is 6, so count stays 1.
     * With i=2 and j=4, k=5 gives gap 3. Count (2,4,5).
     * All other triples fail at least one check. Output: 2
     * </pre>
     *
     * <h3>Why This Approach Works</h3>
     * <p>
     * Every legal ordered triple appears once in the iteration space. A counted triple passes both
     * required equality tests, which are exactly the value conditions.
     * </p>
     *
     * <h3>Complexity Analysis</h3>
     * <ul>
     *   <li>Time is Θ(n^3) for length {@code n}. The loops visit all {@code n * (n - 1) * (n - 2) /
     *       6} triples.</li>
     *   <li>Auxiliary space and scalar output space are both O(1).</li>
     * </ul>
     *
     * <h3>Edge Cases</h3>
     * <ul>
     *   <li>At length three the method checks exactly one triple.</li>
     *   <li>If no triple satisfies both tests, {@code count} stays zero.</li>
     * </ul>
     *
     * <h3>Advantages</h3>
     * <ul>
     *   <li>Makes the contract directly visible in the loop bounds and predicates. Useful as a
     *       reference when checking the faster implementations.</li>
     * </ul>
     *
     * <h3>Limitations and Trade-offs</h3>
     * <ul>
     *   <li>The implementation never benefits from sortedness to skip failed candidates. The
     *       monotone pointer approach keeps the same space bound and removes the cubic scan.</li>
     * </ul>
     */
    record BruteForce() {

        public int arithmeticTriplets(int[] nums, int diff) {
            int count = 0;
            int n = nums.length;

            for (int i = 0; i < n - 2; i++) {
                for (int j = i + 1; j < n - 1; j++) {
                    for (int k = j + 1; k < n; k++) {
                        if (nums[j] - nums[i] == diff
                                && nums[k] - nums[j] == diff) {
                            count++;
                        }
                    }
                }
            }

            return count;
        }
    }



    /**
     * Counts arithmetic triplets by finding both predecessors in a set of previously seen values.
     *
     * <h2>Approach: One-Pass Hash-Set Complement Lookup</h2>
     *
     * <h3>Interview Explanation</h3>
     * <p>
     * I process each value as the last element of a potential triplet. The other two are determined
     * by subtracting the difference once and twice, so two membership checks tell me whether the
     * triplet exists. I insert the current value after checking it. Strictly increasing order makes
     * the predecessors earlier and unique. The scan takes expected linear time and the set can grow
     * with the input.
     * </p>
     *
     * <h3>Intuition</h3>
     * <p>
     * Fixing the last value determines both earlier values. Membership is sufficient because the
     * input contains each value at most once.
     * </p>
     *
     * <h3>Algorithm</h3>
     * <ol>
     *   <li>Initialize an empty {@code HashSet<Integer>} and set {@code count = 0}.</li>
     *   <li>For each {@code num}, check for {@code num - diff} and {@code num - 2 * diff} in {@code
     *       seen}.</li>
     *   <li>Increment the count if both checks succeed. Add {@code num} for the remaining
     *       iterations.</li>
     * </ol>
     *
     * <h3>Code Walkthrough</h3>
     * <ul>
     *   <li>{@code seen} holds exactly the previously processed values. The second lookup is skipped
     *       when the first misses.</li>
     *   <li>The code inserts {@code num} after checking, so the current iteration sees only prior
     *       indices.</li>
     * </ul>
     *
     * <h3>Dry Run</h3>
     * <pre>
     * Input: nums = [0,1,4,6,7,10], diff = 3
     * Initially seen = {}, count = 0.
     * 0 and 1 miss their first lookup. seen becomes {0,1}.
     * 4 finds 1 but misses -2. Add 4.
     * 6 misses 3. Add 6.
     * 7 finds 4 and 1. Increment to 1 and add 7.
     * 10 finds 7 and 4. Increment to 2 and add 10.
     * Output: 2
     * </pre>
     *
     * <h3>Why This Approach Works</h3>
     * <p>
     * For an ending value, the first predecessor is smaller and the second is smaller still because
     * the difference is positive. Strict increase places them in the correct index order. Every
     * valid triplet is counted exactly when its last value is processed.
     * </p>
     *
     * <h3>Complexity Analysis</h3>
     * <ul>
     *   <li>Time is expected O(n) for length {@code n}, assuming well-dispersed hashes and amortized
     *       insertion costs.</li>
     *   <li>Auxiliary space is O(n) for the set, with O(1) scalar output space.</li>
     * </ul>
     *
     * <h3>Edge Cases</h3>
     * <ul>
     *   <li>Negative candidate values are harmless set misses under the official value bounds.</li>
     *   <li>An unsuccessful lookup still inserts the current value for use by later triplets.</li>
     * </ul>
     *
     * <h3>Advantages</h3>
     * <ul>
     *   <li>Uses one pass and avoids tying memory allocation to the largest numeric value.</li>
     * </ul>
     *
     * <h3>Limitations and Trade-offs</h3>
     * <ul>
     *   <li>Hash lookups and boxed integers add overhead. Direct addressing gives predictable
     *       indexing for the official bounded range, and the monotone pointer approach removes
     *       per-value storage.</li>
     * </ul>
     */
    record CompLookup() {

        public int arithmeticTriplets(int[] nums, int diff) {
            Set<Integer> seen = new HashSet<>();
            int count = 0;

            for (int num : nums) {
                if (seen.contains(num - diff)
                        && seen.contains(num - 2 * diff)) {
                    count++;
                }

                seen.add(num);
            }

            return count;
        }
    }

    /**
     * Counts arithmetic triplets with a boolean presence table for earlier values.
     *
     * <h2>Approach: Direct Addressing Over the Bounded Value Domain</h2>
     *
     * <h3>Interview Explanation</h3>
     * <p>
     * I interpret the current value as the end of a triplet. Since allowed values range from 0
     * through 200, I use each as an array index. If the earliest predecessor would be negative, I
     * skip the lookup. Otherwise I test both positions, count a match, and mark the current value.
     * This replaces hashing with fixed-cost indexing and a fixed-size table.
     * </p>
     *
     * <h3>Intuition</h3>
     * <p>
     * A boolean slot represents existence of its value among earlier indices. Strict increase and a
     * positive difference make at most one triplet possible per ending value.
     * </p>
     *
     * <h3>Algorithm</h3>
     * <ol>
     *   <li>Allocate 201 false entries and set {@code count = 0}.</li>
     *   <li>For each {@code num}, use {@code num >= 2 * diff} to make both predecessor indices
     *       nonnegative.</li>
     *   <li>When both slots are true, increment the count. Set {@code seen[num] = true} on every
     *       iteration.</li>
     * </ol>
     *
     * <h3>Code Walkthrough</h3>
     * <ul>
     *   <li>The guard precedes the array reads in a short-circuit condition. Each valid predecessor
     *       is also no larger than {@code num}.</li>
     *   <li>Slot zero is meaningful. The value {@code false} identifies an unseen predecessor
     *       independently of its index.</li>
     * </ul>
     *
     * <h3>Dry Run</h3>
     * <pre>
     * Input: nums = [0,1,4,6,7,10], diff = 3
     * All 201 entries are false. count = 0. Minimum usable ending value is 6.
     * 0, 1, and 4 fail the guard but mark slots 0, 1, and 4.
     * 6 checks slot 3, finds false, and marks slot 6.
     * 7 finds slots 4 and 1, sets count to 1, and marks slot 7.
     * 10 finds slots 7 and 4, sets count to 2, and marks slot 10.
     * Output: 2
     * </pre>
     *
     * <h3>Why This Approach Works</h3>
     * <p>
     * Before each iteration, the table marks precisely the values at earlier indices. A valid ending
     * value must have both desired predecessors, and strict ordering puts those two occurrences in
     * the required order. The guard excludes impossible negative predecessors.
     * </p>
     *
     * <h3>Complexity Analysis</h3>
     * <ul>
     *   <li>Time is Θ(n + U) for input length {@code n} and table length {@code U = 201}, including
     *       array initialization. With U fixed this is Θ(n).</li>
     *   <li>Auxiliary space is Θ(U), constant under the official bounds. The scalar output uses O(1)
     *       space.</li>
     * </ul>
     *
     * <h3>Edge Cases</h3>
     * <ul>
     *   <li>An ending value exactly equal to {@code 2 * diff} can use index zero as the earliest
     *       predecessor value.</li>
     *   <li>Value 200 fits in the last slot. An input value outside 0 through 200 can cause an index
     *       exception when marked.</li>
     * </ul>
     *
     * <h3>Advantages</h3>
     * <ul>
     *   <li>Membership tests use primitive indexing with no hashing or boxing.</li>
     * </ul>
     *
     * <h3>Limitations and Trade-offs</h3>
     * <ul>
     *   <li>The fixed allocation depends on the problem range. The set-based approach scales its
     *       storage with observed values for other domains.</li>
     * </ul>
     */
    record DirectAddressingBooleanArray() {

        public int arithmeticTriplets(int[] nums, int diff) {
            boolean[] seen = new boolean[201];
            int count = 0;

            for (int num : nums) {
                if (num >= 2 * diff
                        && seen[num - diff]
                        && seen[num - 2 * diff]) {
                    count++;
                }

                seen[num] = true;
            }

            return count;
        }
    }

    /**
     * Counts arithmetic triplets by maintaining two monotone cursors around each middle index.
     *
     * <h2>Approach: Monotone Three-Pointer Scan</h2>
     *
     * <h3>Interview Explanation</h3>
     * <p>
     * I move the middle index through the array. To its left I advance past values that are too far
     * below it. To its right I advance past values that are too close. Both desired values increase
     * with the middle value, so neither cursor needs to move backward. When both differences match,
     * I count one triplet. If the right cursor runs out, every later middle would need an even
     * larger right value, so I stop.
     * </p>
     *
     * <h3>Intuition</h3>
     * <p>
     * The wanted left and right values are {@code nums[j] - diff} and {@code nums[j] + diff}. Both
     * increase strictly as the middle moves, allowing the two lower-bound searches to share their
     * progress across iterations.
     * </p>
     *
     * <h3>Algorithm</h3>
     * <ol>
     *   <li>Start {@code i = 0}, {@code k = 2}, and {@code count = 0}. Visit each interior {@code j}
     *       in order.</li>
     *   <li>Advance {@code i} while it is left of {@code j} and the left gap exceeds {@code diff}.</li>
     *   <li>Raise {@code k} to at least {@code j + 1}, then advance it while the right gap is too
     *       small.</li>
     *   <li>Break if {@code k == n}. Otherwise count a triple when {@code i < j} and both gaps equal
     *       {@code diff}.</li>
     * </ol>
     *
     * <h3>Code Walkthrough</h3>
     * <ul>
     *   <li>The first surviving {@code i} holds the earliest possible left value. If its gap is
     *       already smaller than {@code diff}, later left indices make the gap smaller still.</li>
     *   <li>The first surviving {@code k} is the earliest right value meeting the lower bound.
     *       Equality must still be tested.</li>
     * </ul>
     *
     * <h3>Dry Run</h3>
     * <pre>
     * Input: nums = [0,1,4,6,7,10], diff = 3
     * Initially i=0, k=2, count=0.
     * j=1 (value 1): i=0, k=2. Left gap is 1. No match.
     * j=2 (value 4): i moves to 1. k is raised to 3, then moves to 4.
     *   Both gaps are 3. count=1.
     * j=3 (value 6): i moves to 2, k moves to 5. Gaps are 2 and 4.
     * j=4 (value 7): i=2 and k=5 give two gaps of 3. count=2.
     * Output: 2
     * </pre>
     *
     * <h3>Why This Approach Works</h3>
     * <p>
     * At each middle, both cursors skip values strictly below the sought value or outside the
     * required index side. Since sought values increase, skipped candidates cannot later become
     * matches. Each surviving pair is counted only on equality and is unique for its middle.
     * </p>
     *
     * <h3>Complexity Analysis</h3>
     * <ul>
     *   <li>Time is Θ(n) for length {@code n}. Each cursor advances at most n times. The loop
     *       processes every middle or advances the right cursor to n; either outcome requires linear
     *       total cursor movement.</li>
     *   <li>Auxiliary space and scalar output space are O(1).</li>
     * </ul>
     *
     * <h3>Edge Cases</h3>
     * <ul>
     *   <li>For {@code nums = [1,2,3]} and {@code diff = 3}, the right cursor reaches the end on the
     *       first middle and the method returns zero.</li>
     *   <li>If the left cursor reaches the middle, the {@code i < j} guard excludes it.</li>
     * </ul>
     *
     * <h3>Advantages</h3>
     * <ul>
     *   <li>Avoids set overhead and table sizing while retaining linear time.</li>
     * </ul>
     *
     * <h3>Limitations and Trade-offs</h3>
     * <ul>
     *   <li>Correctness relies on strictly increasing input and positive difference. A
     *       set-membership solution has a simpler invariant when introducing the problem.</li>
     * </ul>
     */
    record TwoPointer() {

        public int arithmeticTriplets(int[] nums, int diff) {
            int n = nums.length;
            int count = 0;
            int i = 0;
            int k = 2;

            for (int j = 1; j < n - 1; j++) {

                while (i < j && nums[j] - nums[i] > diff) {
                    i++;
                }

                k = Math.max(k, j + 1);

                while (k < n && nums[k] - nums[j] < diff) {
                    k++;
                }

                if (k == n) {
                    break;
                }

                if (i < j
                        && nums[j] - nums[i] == diff
                        && nums[k] - nums[j] == diff) {
                    count++;
                }
            }

            return count;
        }
    }
}
