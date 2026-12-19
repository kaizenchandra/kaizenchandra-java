package com.leetcode.solution.meetingroom;

import java.util.Arrays;
import java.util.Comparator;

public class Solution0252_MeetingRoom {
    record BruteForce() {
        public boolean canAttendMeetings(int[][] intervals) {
            int n = intervals.length;

            for (int i = 0; i < n; i++) {
                for (int j = i + 1; j < n; j++) {

                    if (intervals[i][0] < intervals[j][1]
                            && intervals[j][0] < intervals[i][1]) {
                        return false;
                    }
                }
            }

            return true;
        }
    }

    record SortingLinearTraversal() {

        public boolean canAttendMeetings(int[][] intervals) {
            Arrays.sort(intervals, Comparator.comparingInt(a -> a[0]));

            for (int i = 1; i < intervals.length; i++) {
                if (intervals[i][0] < intervals[i - 1][1]) {
                    return false;
                }
            }

            return true;
        }
    }
}
