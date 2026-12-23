package com.leetcode.solution;

import java.util.Arrays;
import java.util.Comparator;

/**
 * Finds the maximum coins in exactly {@code k} consecutive bags. Each disjoint interval
 * gives the coin count per bag at every position between its inclusive endpoints.
 * Bags outside these intervals contain zero coins.
 */
public class Solution3413_MaxCoinsFromKConsecutiveBags {

    record TwoPointerSolution(){
        private static final int START = 0;
        private static final int END = 1;
        private static final int COINS_PER_BAG = 2;

        /**
         * Returns the maximum and sorts the input intervals in place.
         */
        public long maximumCoins(int[][] coins, int k) {
            return sortAndFindMaximum(coins, k);

        }

        private long sortAndFindMaximum(int[][] intervals, int k) {
            Arrays.sort(intervals, Comparator.comparingInt(interval -> interval[START]));

            // A one-bag shift gains the entering bag's coins and loses the departing bag's coins.
            // At the leftmost maximum, that gain drops from positive to nonpositive. Either the
            // departing bag's value rises at an interval start or the entering bag's value drops
            // just after an interval end. Checking both alignments therefore covers a maximum.
            // Sorting takes O(n log n) time and O(n) auxiliary space. Each sweep is O(n) time.
            return Math.max(maxCoinsWithAlignedStart(intervals, k), maxCoinsWithAlignedEnd(intervals, k));
        }

        private static long maxCoinsWithAlignedStart(int[][] intervals, int k) {
            long maxCoins = 0;
            long fullIntervalCoins = 0;
            int firstNotFullyCovered = 0;

            for (int left = 0; left < intervals.length; left++) {
                int[] firstInterval = intervals[left];
                long windowEnd = firstInterval[START] + (long) k - 1;

                // The window starts at intervals[left]. Add whole intervals as its end moves right.
                while (firstNotFullyCovered < intervals.length && intervals[firstNotFullyCovered][END] <= windowEnd) {
                    fullIntervalCoins += totalCoins(intervals[firstNotFullyCovered]);
                    firstNotFullyCovered++;
                }

                long windowCoins = fullIntervalCoins;
                if (firstNotFullyCovered < intervals.length) {
                    // Disjoint intervals allow at most one to cross the window's right edge.
                    int[] nextInterval = intervals[firstNotFullyCovered];
                    long coveredBags = Math.max(0L, windowEnd - nextInterval[START] + 1);
                    windowCoins += coveredBags * nextInterval[COINS_PER_BAG];
                }
                maxCoins = Math.max(maxCoins, windowCoins);

                if (left < firstNotFullyCovered) {
                    fullIntervalCoins -= totalCoins(firstInterval);
                } else {
                    // The first interval was only partly covered and never entered the running sum.
                    firstNotFullyCovered++;
                }
            }

            return maxCoins;
        }

        private static long maxCoinsWithAlignedEnd(int[][] intervals, int k) {
            long maxCoins = 0;
            long overlappingIntervalCoins = 0;
            int left = 0;

            for (int[] lastInterval : intervals) {
                long windowStart = lastInterval[END] - (long) k + 1;
                overlappingIntervalCoins += totalCoins(lastInterval);

                // Keep the full totals of all overlapping intervals, including a possible partial one.
                while (intervals[left][END] < windowStart) {
                    overlappingIntervalCoins -= totalCoins(intervals[left]);
                    left++;
                }

                // Only the first overlapping interval can have bags before the window starts.
                int[] firstInterval = intervals[left];
                long excludedBags = Math.max(0L, windowStart - firstInterval[START]);
                long windowCoins = overlappingIntervalCoins - excludedBags * firstInterval[COINS_PER_BAG];
                maxCoins = Math.max(maxCoins, windowCoins);
            }

            return maxCoins;
        }

        private static long totalCoins(int[] interval) {
            long bagCount = interval[END] - (long) interval[START] + 1;
            return bagCount * interval[COINS_PER_BAG];
        }
    }

    class Solution {
        public long maximumCoins(int[][] coins, int k) {
            Arrays.sort(coins, Comparator.comparingInt(a -> a[0]));
            int n = coins.length;

            // Start at A[i][0]
            long res = 0;
            long cur = 0;

            for (int i = 0, j = 0; i < n; i++) {
                int first = coins[i][0];
                int last = first + k - 1;

                while (j < n && coins[j][1] <= last) {
                    cur += (long) coins[j][2] * (coins[j][1] - coins[j][0] + 1);
                    j++;
                }

                long part = 0;
                if (j < n && coins[j][0] <= last) {
                    int remainingBags = last - coins[j][0] + 1;
                    part += ((long) coins[j][2] * remainingBags);
                }

                res = Math.max(res, cur + part);

                if (j > i) cur -= (long) (coins[i][1] - coins[i][0] + 1) * coins[i][2];
                else j++;
            }

            // End at A[i][1]
            cur = 0;
            for (int i = 0, j = 0; i < n; ++i) {
                cur += (long) (coins[i][1] - coins[i][0] + 1) * coins[i][2];
                while (coins[j][1] < coins[i][1] - k + 1) {
                    cur -= (long) (coins[j][1] - coins[j][0] + 1) * coins[j][2];
                    j++;
                }
                long part = (long) Math.max(0, coins[i][1] - k - coins[j][0] + 1) * coins[j][2];
                res = Math.max(res, cur - part);
            }

            return res;
        }
    }
}
