package com.kaizenchandra.hackerrank.top200;

import java.util.ArrayDeque;
import java.util.Deque;

public class BlancedBrackets {
    record BruteForceSolution() {
        public static String isBalanced(String s) {
            if (s.length() % 2 != 0) return "NO";
            int prevLen = 0;
            do {
                prevLen = s.length();
                s = s.replace("()", "")
                        .replace("[]", "")
                        .replace("{}", "");

            } while (s.length() != prevLen);
            return s.isEmpty() ? "YES" : "NO";
        }
    }

    record OptimalSolution() {
        public static String isBalanced(String s) {
            return isBalanced(s.toCharArray(), new char[][]{{}}) ? "YES" : "NO";
        }

        public static boolean isBalanced(char[] charArr, char[][] TOKENS) {
            Deque<Character> openings = new ArrayDeque<>();
            for (char bracket : charArr) {
                    if(isOpenTerm(bracket, TOKENS)) openings.push(bracket);
                    else if (openings.isEmpty() || !matches(openings.pop(), bracket, TOKENS)) return false;
            }
            return openings.isEmpty();
        }

        public static boolean isOpenTerm(char c, char[][] TOKENS) {
            for (char[] token : TOKENS) {
                if (token[0] == c) return true;
            }
            return false;
        }

        public static boolean matches(char openTerm, char closeTerm, char [][] TOKENS) {
            for (char[] token : TOKENS) {
                if(openTerm == token[0]) return  closeTerm == token[1];
            }
            return false;
        }

    }
}
