package com.kaizenchandra.leetcode.daily;

import java.util.ArrayList;
import java.util.List;

public class S1291SequentialDigit09122026 {
    record Solution() {
        public List<Integer> sequentialDigits(int low, int high) {
            String digits = "123456789";
            List<Integer> result = new ArrayList<>();
            int minLen = String.valueOf(low).length();
            int maxLen = String.valueOf(high).length();
            for (int len = minLen; len <= maxLen; len++) {
                for (int start = 0; start <= 9 - len; start++) {
                    int num = Integer.parseInt(digits.substring(start, start + len));
                    if (num >= low && num <= high) {
                        result.add(num);
                    }
                }
            }
            return result;
        }
    }
}
