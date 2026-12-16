package com.kaizenchandra.hackerrank.top200;

import java.util.List;

public class ArrayManipulation {
    record BruteForce() {
        public static long arrayManipulation(int n, List<List<Integer>> queries) {
            long maxVal = 0;
            long[] arr = new long[n + 1];
            for (List<Integer> query : queries) {
                int a = query.getFirst();
                int b = query.get(1);
                int k = query.get(2);
                for (int i = a; i <= b; i++) {
                    arr[i] += k;
                    maxVal = Math.max(maxVal, arr[i]);
                }
            }
            return maxVal;
        }
    }

    record OptimalSolution() {
        public static long arrayManipulation(int n, List<List<Integer>> queries) {
            long[] delta = new long[n + 2];
            for (List<Integer> query : queries) {
                int a = query.get(0);
                int b = query.get(1);
                long k = query.get(2);
                delta[a] += k;
                delta[b + 1] -= k;
            }
            long running = 0;
            long best = 0;
            for (int i = 1; i <= n; i++) {
                running += delta[i];
                best = Math.max(best, running);
            }
            return best;
        }

    }
}
