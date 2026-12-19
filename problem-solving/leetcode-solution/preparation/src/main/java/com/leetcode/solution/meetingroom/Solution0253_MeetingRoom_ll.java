package com.leetcode.solution.meetingroom;

import java.util.Arrays;
import java.util.Comparator;
import java.util.PriorityQueue;

public class Solution0253_MeetingRoom_ll {
    record BruteForce(){
        public int minMeetingRooms(int [][]  intervals){
            int maxRooms = 0;

            for (int[] current : intervals) {
                int rooms = 0;
                int time = current[0];

                for (int[] meeting : intervals) {
                    if (meeting[0] <= time && time < meeting[1]) {
                        rooms++;
                    }
                }

                maxRooms = Math.max(maxRooms, rooms);
            }

            return maxRooms;
        }
    }


    class SortingMinHeap {

        public int minMeetingRooms(int[][] intervals) {
            if (intervals.length == 0) {
                return 0;
            }

            // Sort meetings by start time.
            Arrays.sort(intervals, Comparator.comparingInt(a -> a[0]));

            // Maintain the earliest room availability.
            PriorityQueue<Integer> minHeap = new PriorityQueue<>();

            for (int[] meeting : intervals) {
                int start = meeting[0];
                int end = meeting[1];

                // Reuse an available room.
                if (!minHeap.isEmpty() && minHeap.peek() <= start) {
                    minHeap.poll();
                }

                // Update the room's availability.
                minHeap.offer(end);
            }

            return minHeap.size();
        }
    }
}
