package com.leetcode.solution;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.PriorityQueue;
import java.util.TreeMap;

public class Solution0239_SlidingWindowMax {
    record BruteForce() {
        public int[] maxSlidingWindow(int[] nums, int k) {
            int n = nums.length;
            int[] result = new int[n - k + 1];

            for (int i = 0; i <= n - k; i++) {
                int max = nums[i];

                for (int j = i + 1; j < i + k; j++) {
                    max = Math.max(max, nums[j]);
                }

                result[i] = max;
            }

            return result;
        }
    }

    record MaxHeapSolution() {
        public int[] maxSlidingWindow(int[] nums, int k) {
            int n = nums.length;
            int[] result = new int[n - k + 1];

            PriorityQueue<Integer> maxHeap =
                    new PriorityQueue<>(
                            (a, b) -> Integer.compare(nums[b], nums[a])
                    );

            for (int i = 0; i < n; i++) {

                maxHeap.offer(i);
                // Remove expired maximum candidates
                while (maxHeap.peek() != null && maxHeap.peek() <= i - k) {
                    maxHeap.poll();
                }

                // Record maximum for a complete window
                if (i >= k - 1) {
                    if (maxHeap.peek() != null) {
                        result[i - k + 1] = nums[maxHeap.peek()];
                    }
                }
            }

            return result;
        }
    }

    record BalancedBSTTreeMap() {

        public int[] maxSlidingWindow(int[] nums, int k) {
            int n = nums.length;
            int[] result = new int[n - k + 1];

            TreeMap<Integer, Integer> window = new TreeMap<>();

            for (int i = 0; i < n; i++) {

                window.merge(nums[i], 1, Integer::sum);

                if (i >= k) {
                    int outgoing = nums[i - k];

                    window.computeIfPresent(
                            outgoing,
                            (key, count) -> count == 1 ? null : count - 1
                    );
                }

                if (i >= k - 1) {
                    result[i - k + 1] = window.lastKey();
                }
            }

            return result;
        }
    }

    record MonotonicDeque() {
        public int[] maxSlidingWindow(int[] nums, int k) {
            Deque<Integer> d = new ArrayDeque<>();
            int[] r = new int[nums.length - k + 1];
            for (int i = 0; i < nums.length; i++) {
                while (!d.isEmpty() && d.peekFirst() < (i - k + 1)) d.pollFirst();
                while (!d.isEmpty() && nums[d.peekLast()] <= nums[i]) d.pollLast();
                d.addLast(i);
                if (i >= k - 1) r[i - k + 1] = nums[d.peekFirst()];
            }
            return r;

        }
    }

    record OptimalSolution() {
        public static int[] maxSlidingWindow(int[] nums, int k) {
            int l = nums.length;
            int[] ans = new int[l - k + 1];
            if (k == 1) {
                return nums;
            }
            int max = Integer.MIN_VALUE;
            int ind = 0;
            for (int i = 0; i < k; i++) {
                int n = nums[i];
                if (n >= max) {
                    ind = i;
                    max = n;
                }
            }
            ans[0] = max;
            int end = 0;
            for (int i = 1; i < ans.length; i++) {
                end = i + k - 1;
                if (i <= ind) {
                    if (nums[end] >= max) {
                        max = nums[end];
                        ind = end;
                    }
                } else {
                    if (nums[end] >= max - 1) {
                        max = nums[end];
                        ind = end;
                    } else if (nums[i] >= max - 1) {
                        max = nums[i];
                        ind = i;
                    } else {
                        max = Integer.MIN_VALUE;
                        for (int j = i; j < end + 1; j++) {
                            if (nums[j] >= max) {
                                max = nums[j];
                                ind = j;
                            }
                        }
                    }
                }
                ans[i] = max;
            }
            return ans;
        }
    }


}
