package com.kaizenchandra.hackerrank.top200;

public class CommonChild {
    record OptimalSolution(){
        public static int commonChild(String s1, String s2) {
            if (s1.length() < s2.length()) {
                String temporary = s1;
                s1 = s2;
                s2 = temporary;
            }
            int[] dp = new int[s2.length() + 1];
            for (int i = 0; i < s1.length(); i++) {
                int diagonal = 0;
                char rowLetter = s1.charAt(i);
                for (int j = 1; j < dp.length; j++) {
                    int above = dp[j];
                    if (rowLetter == s2.charAt(j - 1)) {
                        dp[j] = diagonal + 1;
                    } else {
                        dp[j] = Math.max(above, dp[j - 1]);
                    }
                    diagonal = above;
                }
            }
            return dp[s2.length()];
        }
    }
}
