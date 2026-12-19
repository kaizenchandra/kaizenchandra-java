package com.leetcode.solution.meetingroom;

import java.util.Arrays;
import java.util.Comparator;
import java.util.PriorityQueue;

public class Soluton2402_MeetingRooms_lll {

    class BruteForce {

        public int mostBooked(int n, int[][] meetings) {

            Arrays.sort(meetings, Comparator.comparingInt(a -> a[0]));

            long[] availableAt = new long[n];
            int[] meetingCount = new int[n];

            for (int[] meeting : meetings) {
                long start = meeting[0];
                long end = meeting[1];
                long duration = end - start;

                int availableRoom = -1;
                int earliestRoom = 0;

                for (int room = 0; room < n; room++) {

                    // Select the smallest-index available room.
                    if (availableAt[room] <= start) {
                        availableRoom = room;
                        break;
                    }

                    // Find the room becoming available earliest.
                    if (availableAt[room] < availableAt[earliestRoom]) {
                        earliestRoom = room;
                    }
                }

                if (availableRoom != -1) {
                    availableAt[availableRoom] = end;
                    meetingCount[availableRoom]++;
                } else {
                    // Delay the meeting while preserving its duration.
                    availableAt[earliestRoom] += duration;
                    meetingCount[earliestRoom]++;
                }
            }

            int mostBookedRoom = 0;

            for (int room = 1; room < n; room++) {
                if (meetingCount[room] > meetingCount[mostBookedRoom]) {
                    mostBookedRoom = room;
                }
            }

            return mostBookedRoom;
        }
    }


    record SortedTwoMinHeap() {

        private record Room(int number, long endTime) {}

        public int mostBooked(int n, int[][] meetings) {

            // Sort meetings by their original start times.
            Arrays.sort(meetings, Comparator.comparingInt(a -> a[0]));

            // Available rooms ordered by room number.
            PriorityQueue<Integer> availableRooms =
                    new PriorityQueue<>();

            // Occupied rooms ordered by end time, then room number.
            PriorityQueue<Room> occupiedRooms =
                    new PriorityQueue<>(
                            Comparator.comparingLong(Room::endTime)
                                    .thenComparingInt(Room::number)
                    );

            int[] meetingCount = new int[n];

            // Initially, all rooms are available.
            for (int room = 0; room < n; room++) {
                availableRooms.offer(room);
            }

            for (int[] meeting : meetings) {

                long start = meeting[0];
                long end = meeting[1];
                long duration = end - start;

                // Release all rooms available by this meeting's start.
                while (!occupiedRooms.isEmpty()
                        && occupiedRooms.peek().endTime() <= start) {

                    availableRooms.offer(
                            occupiedRooms.poll().number()
                    );
                }

                int room;
                long actualEnd;

                if (!availableRooms.isEmpty()) {

                    // Schedule without delay.
                    room = availableRooms.poll();
                    actualEnd = end;

                } else {

                    // Delay until the earliest room becomes available.
                    Room earliestRoom = occupiedRooms.poll();

                    room = earliestRoom.number();
                    actualEnd = earliestRoom.endTime() + duration;
                }

                // Mark the selected room as occupied.
                occupiedRooms.offer(new Room(room, actualEnd));

                meetingCount[room]++;
            }

            // Find the most-booked room.
            int mostBookedRoom = 0;

            for (int room = 1; room < n; room++) {
                if (meetingCount[room] > meetingCount[mostBookedRoom]) {
                    mostBookedRoom = room;
                }
            }

            return mostBookedRoom;
        }
    }
}
