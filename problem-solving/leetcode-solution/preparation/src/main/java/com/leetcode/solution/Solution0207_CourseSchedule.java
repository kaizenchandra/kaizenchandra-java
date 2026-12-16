package com.leetcode.solution;

import java.util.Arrays;

public class Solution0207_CourseSchedule {

    class Solution {
        public boolean canFinish(int numCourses, int[][] prerequisites) {
            int[] head = new int[numCourses];
            Arrays.fill(head, -1);
            int[] next = new int[prerequisites.length];
            int[] destination = new int[prerequisites.length];
            int[] indegree = new int[numCourses];

            for (int edge = 0; edge < prerequisites.length; edge++) {
                int course = prerequisites[edge][0];
                int prerequisite = prerequisites[edge][1];
                destination[edge] = course;
                next[edge] = head[prerequisite];
                head[prerequisite] = edge;
                indegree[course]++;
            }

            int[] ready = new int[numCourses];
            int read = 0;
            int write = 0;
            for (int course = 0; course < numCourses; course++) {
                if (indegree[course] == 0) {
                    ready[write++] = course;
                }
            }

            while (read < write) {
                int course = ready[read++];
                for (int edge = head[course]; edge != -1; edge = next[edge]) {
                    int dependent = destination[edge];
                    if (--indegree[dependent] == 0) {
                        ready[write++] = dependent;
                    }
                }
            }
            return read == numCourses;
        }
    }

    record Solution2(){
        public  boolean canFinish(int numCourses, int[][] prerequisites) {
            int numEdges = prerequisites.length;
            if (numEdges == 0)
                return true;
            int[] head = new int[numCourses];
            int[] next = new int[numEdges];
            int[] to = new int[numEdges];
            Arrays.fill(head, -1);
            for (int i = 0; i < numEdges; i++) {
                int u = prerequisites[i][1];
                int v = prerequisites[i][0];

                to[i] = v;
                next[i] = head[u];
                head[u] = i;
            }
            boolean[] visited = new boolean[numCourses];
            boolean[] stack = new boolean[numCourses];
            for (int i = 0; i < numCourses; i++) {
                if (!visited[i]) {
                    if (hasCycle(i, head, next, to, visited, stack)) {
                        return false;
                    }
                }
            }
            return true;
        }

        private  boolean hasCycle(int curr, int[] head, int[] next, int[] to, boolean[] visited, boolean[] stack) {
            if (stack[curr])
                return true;
            if (visited[curr])
                return false;
            stack[curr] = true;
            for (int e = head[curr]; e != -1; e = next[e]) {
                int neighbor = to[e];
                if (hasCycle(neighbor, head, next, to, visited, stack)) {
                    return true;
                }
            }
            stack[curr] = false;
            visited[curr] = true;
            return false;
        }
    }
}
