package com.kaizenchandra.hackerrank.top200;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class FrequencyQueries {
    static List<Integer> freqQuery(List<List<Integer>> queries) {
        Map<Integer, Integer> frequencies = new HashMap<>();
        int[] bucket = new int[queries.size() + 1];
        List<Integer> answers = new ArrayList<>();

        for (List<Integer> query : queries) {
            int operation = query.get(0);
            int value = query.get(1);
            if (operation == 3) {
                answers.add(value < bucket.length && bucket[value] > 0 ? 1 : 0);
                continue;
            }
            int old = frequencies.getOrDefault(value, 0);
            if (operation == 2 && old == 0) {
                continue;
            }
            int updated = old + (operation == 1 ? 1 : -1);
            if (old > 0) {
                bucket[old]--;
            }
            if (updated > 0) {
                frequencies.put(value, updated);
                bucket[updated]++;
            } else {
                frequencies.remove(value);
            }
        }
        return answers;
    }
}
