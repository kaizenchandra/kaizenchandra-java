package com.kaizenchandra.hackerrank.top200;

import java.util.Iterator;
import java.util.List;

public class EqualStacks {
    public static int equalStacks(List<Integer> h1, List<Integer> h2, List<Integer> h3) {
        int first = total(h1);
        int second = total(h2);
        int third = total(h3);
        Iterator<Integer> top1 = h1.iterator();
        Iterator<Integer> top2 = h2.iterator();
        Iterator<Integer> top3 = h3.iterator();

        while (first != second || second != third) {
            if (first >= second && first >= third) {
                first -= top1.next();
            } else if (second >= third) {
                second -= top2.next();
            } else {
                third -= top3.next();
            }
        }
        return first;
    }

    private static int total(List<Integer> stack) {
        int sum = 0;
        for (int height : stack) {
            sum += height;
        }
        return sum;
    }
}
