package com.kaizenchandra.hackerrank.top200;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class CountTriplets {
    static long countTriplets(List<Long> arr, long r) {
        Map<Long, Long> needSecond = new HashMap<>();
        Map<Long, Long> needThird = new HashMap<>();
        long total = 0;
        for (long value : arr) {
            total += needThird.getOrDefault(value, 0L);
            long next = value * r;
            long singles = needSecond.getOrDefault(value, 0L);
            if (singles > 0) {
                needThird.merge(next, singles, Long::sum);
            }
            needSecond.merge(next, 1L, Long::sum);
        }
        return total;
    }
}
