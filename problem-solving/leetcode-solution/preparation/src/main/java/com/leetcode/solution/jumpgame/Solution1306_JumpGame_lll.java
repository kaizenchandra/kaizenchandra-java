package com.leetcode.solution.jumpgame;

import java.util.ArrayDeque;
import java.util.Queue;

/**
 * Contains recursive depth-first and iterative breadth-first searches for a reachable zero.
 *
 * <h2>LeetCode 1306 - Jump Game III</h2>
 * <p><b>Difficulty:</b> Medium</p>
 * <p><b>Problem link:</b> <a href="https://leetcode.com/problems/jump-game-iii/">Jump Game III</a></p>
 *
 * <h3>Problem Statement</h3>
 * <p>Begin at index {@code start} in the nonnegative integer array {@code arr}.
 * At index {@code i}, the only permitted destinations are {@code i + arr[i]}
 * and {@code i - arr[i]}, provided they lie inside the array. Return
 * {@code true} if any index containing zero can be reached, including the
 * starting index. Return {@code false} when no reachable index contains zero.</p>
 *
 * <h3>Example 1</h3>
 * <pre>
 * Input: arr = [4,2,3,0,3,1,2], start = 5
 * Output: true
 * </pre>
 * <p><b>Official example.</b> The route {@code 5 -> 6 -> 4 -> 1 -> 3}
 * lands on the zero at index {@code 3}.</p>
 *
 * <h3>Example 2</h3>
 * <pre>
 * Input: arr = [4,2,3,0,3,1,2], start = 0
 * Output: true
 * </pre>
 * <p><b>Official example.</b> Jumps of lengths {@code 4}, {@code 3},
 * and {@code 2} follow {@code 0 -> 4 -> 1 -> 3}.</p>
 *
 * <h3>Example 3</h3>
 * <pre>
 * Input: arr = [3,0,2,1,2], start = 2
 * Output: false
 * </pre>
 * <p><b>Official example.</b> The reachable indices are {@code 0},
 * {@code 2}, {@code 3}, and {@code 4}. The only zero is at index {@code 1}.</p>
 *
 * <h3>Constraints</h3>
 * <ul>
 *   <li>{@code 1 <= arr.length <= 50000}</li>
 *   <li>{@code 0 <= arr[i] < arr.length}</li>
 *   <li>{@code 0 <= start < arr.length}</li>
 * </ul>
 *
 * <p>{@link RecursiveSolution} marks the input in place. {@link Solution}
 * uses a queue and tracks visited indices separately.</p>
 */
public class Solution1306_JumpGame_lll {
    /**
     * Searches for a reachable zero with recursive depth-first search and in-place visit marks.
     *
     * <h2>LeetCode 1306 - Jump Game III</h2>
     * <p><b>Difficulty:</b> Medium</p>
     * <p><b>Problem link:</b> <a href="https://leetcode.com/problems/jump-game-iii/">Jump Game III</a></p>
     *
     * <h3>Problem Statement</h3>
     * <p>Begin at index {@code start} in the nonnegative integer array {@code arr}.
     * At index {@code i}, the only permitted destinations are {@code i + arr[i]}
     * and {@code i - arr[i]}, provided they lie inside the array. Return
     * {@code true} if any index containing zero can be reached, including the
     * starting index. Return {@code false} when no reachable index contains zero.</p>
     *
     * <h3>Example 1</h3>
     * <pre>
     * Input: arr = [4,2,3,0,3,1,2], start = 5
     * Output: true
     * </pre>
     * <p><b>Official example.</b> The route {@code 5 -> 6 -> 4 -> 1 -> 3}
     * lands on the zero at index {@code 3}.</p>
     *
     * <h3>Example 2</h3>
     * <pre>
     * Input: arr = [4,2,3,0,3,1,2], start = 0
     * Output: true
     * </pre>
     * <p><b>Official example.</b> Jumps of lengths {@code 4}, {@code 3},
     * and {@code 2} follow {@code 0 -> 4 -> 1 -> 3}.</p>
     *
     * <h3>Example 3</h3>
     * <pre>
     * Input: arr = [3,0,2,1,2], start = 2
     * Output: false
     * </pre>
     * <p><b>Official example.</b> The reachable indices are {@code 0},
     * {@code 2}, {@code 3}, and {@code 4}. The only zero is at index {@code 1}.</p>
     *
     * <h3>Constraints</h3>
     * <ul>
     *   <li>{@code 1 <= arr.length <= 50000}</li>
     *   <li>{@code 0 <= arr[i] < arr.length}</li>
     *   <li>{@code 0 <= start < arr.length}</li>
     * </ul>
     *
     * <h2>Approach: Recursive Depth-First Search with In-Place Marking</h2>
     *
     * <h3>Interview Explanation</h3>
     * <p>I model each index as a vertex with up to two outgoing jumps. Since
     * jumps can move in either direction, I mark every positive index before
     * exploring its neighbors to break cycles. The original values are
     * nonnegative, so I can use the sign as my visit flag after saving the jump
     * length. I try the right branch first, and Java's short-circuit OR skips
     * the left branch when the right one finds a zero. Each discovered index
     * is expanded once. This saves a separate visited array, while changing the
     * input and using a call stack that can grow linearly.</p>
     *
     * <h3>Intuition</h3>
     * <p>After an index is first discovered, the search accounts for its
     * outgoing jumps. Any later arrival at that index is redundant. A positive
     * value becomes recognizably visited when negated, and a zero terminates
     * the search before marking is needed.</p>
     *
     * <h3>Algorithm</h3>
     * <ol>
     *   <li>Reject an out-of-bounds index or a negative value at the current index.</li>
     *   <li>Return {@code true} if the current value is zero.</li>
     *   <li>Save the jump length, then negate the current array element.</li>
     *   <li>Recursively try the forward destination and, if that fails, the backward one.</li>
     *   <li>Return {@code false} if both calls fail.</li>
     * </ol>
     *
     * <h3>Code Walkthrough</h3>
     * <ul>
     *   <li>{@code start} is the current index for each invocation. The bounds
     *       checks precede {@code arr[start] < 0}, so invalid positions are
     *       rejected before dereferencing the array.</li>
     *   <li>{@code jump = arr[start]} saves the original length before
     *       {@code arr[start] = -arr[start]} records discovery.</li>
     *   <li>{@code canReach(arr, start + jump) || canReach(arr, start - jump)}
     *       visits the forward neighbor first and omits the second call after success.</li>
     *   <li>The method never restores marked elements as it unwinds.</li>
     * </ul>
     *
     * <h3>Dry Run</h3>
     * <pre>
     * Input: arr = [4,2,3,0,3,1,2], start = 5
     * Initial: all entries are nonnegative.
     * At 5: Save 1, mark -1, and try index 6.
     * At 6: Save 2, mark -2. Index 8 is out of bounds, so try index 4.
     * At 4: Save 3, mark -3. Index 7 is out of bounds, so try index 1.
     * At 1: Save 2, mark -2. Index 3 contains zero, so this branch succeeds.
     * Unwind: Index 1 skips its backward call, and index 5 skips its own.
     * Final arr = [4,-2,3,0,-3,-1,-2]
     * Output: true
     * </pre>
     *
     * <h3>Why This Approach Works</h3>
     * <p>Every recursive expansion follows a legal jump from a discovered
     * index. A mark is set before exploring its children, so cycles cannot
     * trigger repeated expansions. If all calls return false, both directions
     * from every discovered positive index have been examined, and no reachable
     * zero exists. With enough stack space, the finite set of unmarked
     * indices bounds the search.</p>
     *
     * <h3>Complexity Analysis</h3>
     * <ul>
     *   <li><b>Time:</b> Θ(v), where {@code v} is the number of distinct in-bounds
     *       indices discovered before the search ends. Each expansion produces
     *       at most two calls. For {@code n = arr.length}, the worst case is
     *       Θ(n) and finding a zero at {@code start} takes Θ(1).</li>
     *   <li><b>Auxiliary space:</b> O(d) for the maximum recursion depth {@code d},
     *       which is O(n). Visited marks occupy cells in the input array.</li>
     * </ul>
     *
     * <h3>Edge Cases</h3>
     * <ul>
     *   <li>A zero at {@code start} returns immediately without marking anything.</li>
     *   <li>A cycle among positive entries ends when a branch encounters an
     *       already negative entry.</li>
     *   <li>A positive index whose two destinations are out of bounds is marked,
     *       and both recursive calls return {@code false}.</li>
     * </ul>
     *
     * <h3>Advantages</h3>
     * <p>Sign marking keeps visitation checks constant time without allocating a
     * second array. Short-circuit evaluation stops the search at the first zero.</p>
     *
     * <h3>Limitations and Trade-offs</h3>
     * <ul>
     *   <li>The input is permanently changed. Reusing a previously marked start
     *       can immediately return {@code false} even after an earlier success.</li>
     *   <li>A long path can trigger {@link StackOverflowError} within the allowed
     *       input size. The breadth-first implementation uses a heap-allocated
     *       queue and separate visited array.</li>
     * </ul>
     */
    record RecursiveSolution() {
        public boolean canReach(int[] arr, int start) {
            // Base case: If out of bounds or we have already visited this index, return false
            if (start < 0 || start >= arr.length || arr[start] < 0) {
                return false;
            }

            // Success case: If the current index has a value of 0, we found it!
            if (arr[start] == 0) {
                return true;
            }

            // Store the original jump value before marking it as visited
            int jump = arr[start];

            // Mark this index as visited by making its value negative
            arr[start] = -arr[start];

            // Recursively check moving right (start + jump) OR moving left (start - jump)
            return canReach(arr, start + jump) || canReach(arr, start - jump);
        }
    }

    /**
     * Searches for a reachable zero with breadth-first search and a visited array.
     *
     * <h2>LeetCode 1306 - Jump Game III</h2>
     * <p><b>Difficulty:</b> Medium</p>
     * <p><b>Problem link:</b> <a href="https://leetcode.com/problems/jump-game-iii/">Jump Game III</a></p>
     *
     * <h3>Problem Statement</h3>
     * <p>Begin at index {@code start} in the nonnegative integer array {@code arr}.
     * At index {@code i}, the only permitted destinations are {@code i + arr[i]}
     * and {@code i - arr[i]}, provided they lie inside the array. Return
     * {@code true} if any index containing zero can be reached, including the
     * starting index. Return {@code false} when no reachable index contains zero.</p>
     *
     * <h3>Example 1</h3>
     * <pre>
     * Input: arr = [4,2,3,0,3,1,2], start = 5
     * Output: true
     * </pre>
     * <p><b>Official example.</b> The route {@code 5 -> 6 -> 4 -> 1 -> 3}
     * lands on the zero at index {@code 3}.</p>
     *
     * <h3>Example 2</h3>
     * <pre>
     * Input: arr = [4,2,3,0,3,1,2], start = 0
     * Output: true
     * </pre>
     * <p><b>Official example.</b> Jumps of lengths {@code 4}, {@code 3},
     * and {@code 2} follow {@code 0 -> 4 -> 1 -> 3}.</p>
     *
     * <h3>Example 3</h3>
     * <pre>
     * Input: arr = [3,0,2,1,2], start = 2
     * Output: false
     * </pre>
     * <p><b>Official example.</b> The reachable indices are {@code 0},
     * {@code 2}, {@code 3}, and {@code 4}. The only zero is at index {@code 1}.</p>
     *
     * <h3>Constraints</h3>
     * <ul>
     *   <li>{@code 1 <= arr.length <= 50000}</li>
     *   <li>{@code 0 <= arr[i] < arr.length}</li>
     *   <li>{@code 0 <= start < arr.length}</li>
     * </ul>
     *
     * <h2>Approach: Queue-Based Breadth-First Search</h2>
     *
     * <h3>Interview Explanation</h3>
     * <p>I treat indices as vertices and take their two exact jumps as edges.
     * I put the start in a FIFO queue, mark it when I enqueue it, and do the
     * same for each eligible neighbor. Marking on insertion keeps converging
     * paths and cycles from adding duplicate work. I check for zero as I
     * remove a position. Finding one proves reachability, and exhausting the
     * queue proves that every reachable option was explored. The visited array
     * and queue take linear space, and this iterative search avoids recursion
     * while preserving the input.</p>
     *
     * <h3>Intuition</h3>
     * <p>Once a reachable position is queued, processing any second copy of it
     * would examine the same two neighbors. A shared visited array lets the
     * queue carry only positions awaiting their first expansion.</p>
     *
     * <h3>Algorithm</h3>
     * <ol>
     *   <li>Allocate {@code visited}, mark {@code start}, and enqueue it.</li>
     *   <li>Poll the next position. Return {@code true} if its value is zero.</li>
     *   <li>Compute the forward and backward destinations in that order.
     *       For each in-bounds, unvisited destination, mark and enqueue it.</li>
     *   <li>Return {@code false} when the queue empties.</li>
     * </ol>
     *
     * <h3>Code Walkthrough</h3>
     * <ul>
     *   <li>{@code n} is the input length. {@code queue} is an
     *       {@link ArrayDeque} storing discovered indices awaiting a poll.</li>
     *   <li>{@code curr} is the dequeued index. The zero check occurs before
     *       calculating its two destinations.</li>
     *   <li>{@code forward = curr + arr[curr]} is nonnegative and only needs
     *       the upper-bound check. {@code backward = curr - arr[curr]} cannot
     *       exceed {@code curr} and only needs the lower-bound check.</li>
     *   <li>Marking {@code visited[forward]} or {@code visited[backward]}
     *       before calling {@code queue.offer} prevents duplicate entries.</li>
     * </ul>
     *
     * <h3>Dry Run</h3>
     * <pre>
     * Input: arr = [4,2,3,0,3,1,2], start = 5
     * Initial queue = [5], visited = {5}
     * Poll 5: Enqueue 6 and 4. Queue = [6,4], visited = {4,5,6}.
     * Poll 6: Destination 8 is outside the array and 4 is already visited.
     *         Queue = [4].
     * Poll 4: Destination 7 is outside the array. Enqueue 1. Queue = [1].
     * Poll 1: Enqueue 3. Destination -1 is outside the array. Queue = [3].
     * Poll 3: Its value is zero. Return immediately.
     * Output: true
     * </pre>
     *
     * <h3>Why This Approach Works</h3>
     * <p>Every queued index is reachable because it is either the start or was
     * discovered by a legal jump from a reachable index. Each reachable
     * vertex along a path will be discovered when its predecessor is polled,
     * unless it was discovered earlier. Marking on discovery bounds the total
     * polls by the array length, so queue exhaustion rules out any reachable zero.</p>
     *
     * <h3>Complexity Analysis</h3>
     * <ul>
     *   <li><b>Time:</b> Θ(n) for {@code n = arr.length}, including initialization
     *       of the visited array even when {@code start} contains zero. There are
     *       at most {@code n} polls and two neighbor checks per poll. Deque insertions
     *       take amortized constant time.</li>
     *   <li><b>Auxiliary space:</b> Θ(n) for the visited array and a queue with
     *       up to O(n) boxed indices.</li>
     * </ul>
     *
     * <h3>Edge Cases</h3>
     * <ul>
     *   <li>Starting at a zero succeeds on the first poll.</li>
     *   <li>Cycles and converging paths are deduplicated on enqueue.</li>
     *   <li>A reachable component containing only positive values eventually
     *       empties the queue and returns {@code false}.</li>
     * </ul>
     *
     * <h3>Advantages</h3>
     * <p>The traversal has no recursive stack limit, preserves {@code arr}, and
     * needs no explicit adjacency list.</p>
     *
     * <h3>Limitations and Trade-offs</h3>
     * <p>It allocates a full visited array before checking the start and boxes
     * queued indices. The recursive approach can return before any such
     * allocation, at the cost of mutation and recursive stack usage.</p>
     */
    class Solution {
        public boolean canReach(int[] arr, int start) {
            int n = arr.length;
            boolean[] visited = new boolean[n];
            Queue<Integer> queue = new ArrayDeque<>();

            visited[start] = true;
            queue.offer(start);

            while (!queue.isEmpty()) {
                int curr = queue.poll();
                if (arr[curr] == 0) {
                    return true;
                }

                int forward = curr + arr[curr];
                int backward = curr - arr[curr];

                if (forward < n && !visited[forward]) {
                    visited[forward] = true;
                    queue.offer(forward);
                }
                if (backward >= 0 && !visited[backward]) {
                    visited[backward] = true;
                    queue.offer(backward);
                }
            }

            return false;
        }
    }
}
