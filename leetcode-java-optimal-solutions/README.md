# LeetCode Java Optimal Solutions

An interview-preparation repository with one Java 21 solution per problem, along with pattern recognition, a worked trace, correctness reasoning, and complexity analysis.

The [supplied inventory](../problem-solving/leetcode-solution/leetcode-problems.md) contains 500 unique problems. The index follows its order in batches of 25. The [processing manifest](MANIFEST.md) records source and local verification.

**Completed problems** 468 of 500

Public LeetCode statements have 462 completed guides. The next premium entry awaiting a guide is position 73, LeetCode 253 — Meeting Rooms II. Premium guides cite the public references used for the contract.

## Batch 1 (1–25)

| Position | LeetCode ID | Problem Title | Difficulty | Primary Pattern | Time Complexity | Auxiliary Space | Solution |
|---:|---:|---|---|---|---|---|---|
| 1 | 1 | Two Sum | Easy | Hashing | Expected O(n) | O(n) | [problem_1.md](problem_1.md) |
| 2 | 121 | Best Time to Buy and Sell Stock | Easy | Greedy Algorithms | O(n) worst case | O(1) | [problem_121.md](problem_121.md) |
| 3 | 14 | Longest Common Prefix | Easy | Arrays and Strings | O(m · (p + 1)) worst case | O(1) | [problem_14.md](problem_14.md) |
| 4 | 20 | Valid Parentheses | Easy | Stack | O(n) worst case | O(n) | [problem_20.md](problem_20.md) |
| 5 | 15 | 3Sum | Medium | Two Pointers | O(n²) worst case | O(n) worst case | [problem_15.md](problem_15.md) |
| 6 | 3 | Longest Substring Without Repeating Characters | Medium | Sliding Window | O(n + A) worst case | O(A) | [problem_3.md](problem_3.md) |
| 7 | 2 | Add Two Numbers | Medium | Linked List Manipulation | O(max(m, n)) worst case | O(1) | [problem_2.md](problem_2.md) |
| 8 | 4 | Median of Two Sorted Arrays | Hard | Binary Search | O(log(min(m, n) + 2)) worst case | O(1) | [problem_4.md](problem_4.md) |
| 9 | 56 | Merge Intervals | Medium | Sweep Line | O(n + U) worst case | O(U) | [problem_56.md](problem_56.md) |
| 10 | 42 | Trapping Rain Water | Hard | Two Pointers | O(n) worst case | O(1) | [problem_42.md](problem_42.md) |
| 11 | 88 | Merge Sorted Array | Easy | Two Pointers | O(m + n) worst case | O(1) | [problem_88.md](problem_88.md) |
| 12 | 53 | Maximum Subarray | Medium | Dynamic Programming | O(n) worst case | O(1) | [problem_53.md](problem_53.md) |
| 13 | 23 | Merge k Sorted Lists | Hard | Divide and Conquer | O(k + N log(r + 1)) worst case | O(1) | [problem_23.md](problem_23.md) |
| 14 | 5 | Longest Palindromic Substring | Medium | Manacher's Algorithm | O(n) worst case | O(n) | [problem_5.md](problem_5.md) |
| 15 | 9 | Palindrome Number | Easy | Mathematics and Number Theory | O(d) worst case | O(1) | [problem_9.md](problem_9.md) |
| 16 | 146 | LRU Cache | Medium | Data Structure Design | Constructor O(1); get O(1) average; put O(1) average amortized | O(c) | [problem_146.md](problem_146.md) |
| 17 | 200 | Number of Islands | Medium | Depth-First Search | O(mn) worst case | O(mn) | [problem_200.md](problem_200.md) |
| 18 | 11 | Container With Most Water | Medium | Two Pointers | O(n) worst case | O(1) | [problem_11.md](problem_11.md) |
| 19 | 49 | Group Anagrams | Medium | Hashing and Frequency Counting | Expected O(L + wA) | O(gA) | [problem_49.md](problem_49.md) |
| 20 | 33 | Search in Rotated Sorted Array | Medium | Binary Search | O(log n) worst case | O(1) | [problem_33.md](problem_33.md) |
| 21 | 7 | Reverse Integer | Medium | Mathematics and Number Theory | O(d) worst case | O(1) | [problem_7.md](problem_7.md) |
| 22 | 22 | Generate Parentheses | Medium | Backtracking | Θ(n · Cₙ) worst case and output-sensitive | O(n) | [problem_22.md](problem_22.md) |
| 23 | 560 | Subarray Sum Equals K | Medium | Prefix Sum | Expected O(n) | O(n) | [problem_560.md](problem_560.md) |
| 24 | 21 | Merge Two Sorted Lists | Easy | Linked List Manipulation | O(m + n) worst case | O(1) | [problem_21.md](problem_21.md) |
| 25 | 125 | Valid Palindrome | Easy | Two Pointers | O(n) worst case | O(1) | [problem_125.md](problem_125.md) |

## Batch 2 (26–50)

| Position | LeetCode ID | Problem Title | Difficulty | Primary Pattern | Time Complexity | Auxiliary Space | Solution |
|---:|---:|---|---|---|---|---|---|
| 26 | 13 | Roman to Integer | Easy | Mathematics and Number Theory | O(n) worst case | O(1) | [problem_13.md](problem_13.md) |
| 27 | 215 | Kth Largest Element in an Array | Medium | Frequency Counting | O(n + U) worst case | O(U) | [problem_215.md](problem_215.md) |
| 28 | 26 | Remove Duplicates from Sorted Array | Easy | Two Pointers | O(n) worst case | O(1) | [problem_26.md](problem_26.md) |
| 29 | 128 | Longest Consecutive Sequence | Medium | Hashing | Expected O(n) | O(u) | [problem_128.md](problem_128.md) |
| 30 | 207 | Course Schedule | Medium | Topological Sorting | O(V + E) worst case | O(V + E) | [problem_207.md](problem_207.md) |
| 31 | 236 | Lowest Common Ancestor of a Binary Tree | Medium | Depth-First Search | O(n) worst case | O(h) | [problem_236.md](problem_236.md) |
| 32 | 17 | Letter Combinations of a Phone Number | Medium | Backtracking | Θ(n · P) output-sensitive | O(n) | [problem_17.md](problem_17.md) |
| 33 | 347 | Top K Frequent Elements | Medium | Frequency Counting | O(n + U + F) worst case | O(U + F) | [problem_347.md](problem_347.md) |
| 34 | 31 | Next Permutation | Medium | Two Pointers | O(n) worst case | O(1) | [problem_31.md](problem_31.md) |
| 35 | 27 | Remove Element | Easy | Two Pointers | O(n) worst case | O(1) | [problem_27.md](problem_27.md) |
| 36 | 34 | Find First and Last Position of Element in Sorted Array | Medium | Binary Search | O(log(n + 2)) worst case | O(1) | [problem_34.md](problem_34.md) |
| 37 | 408 | Valid Word Abbreviation | Easy | Two Pointers | O(a) worst case | O(1) | [problem_408.md](problem_408.md) |
| 38 | 680 | Valid Palindrome II | Easy | Two Pointers | O(n) worst case | O(1) | [problem_680.md](problem_680.md) |
| 39 | 1249 | Minimum Remove to Make Valid Parentheses | Medium | Greedy Algorithms | O(n) worst case | O(n) | [problem_1249.md](problem_1249.md) |
| 40 | 50 | Pow(x, n) | Medium | Mathematics and Number Theory | O(log(m + 1)) for m > 0, O(1) for zero | O(1) | [problem_50.md](problem_50.md) |
| 41 | 71 | Simplify Path | Medium | Stack | O(n) worst case | O(n) | [problem_71.md](problem_71.md) |
| 42 | 36 | Valid Sudoku | Medium | Bit Manipulation | O(N²), O(1) for the fixed board | O(N), O(1) for the fixed board | [problem_36.md](problem_36.md) |
| 43 | 48 | Rotate Image | Medium | Arrays and Strings | O(n²) worst case | O(1) | [problem_48.md](problem_48.md) |
| 44 | 162 | Find Peak Element | Medium | Binary Search | O(log n) worst case | O(1) | [problem_162.md](problem_162.md) |
| 45 | 199 | Binary Tree Right Side View | Medium | Depth-First Search | O(n) worst case | O(h) | [problem_199.md](problem_199.md) |
| 46 | 151 | Reverse Words in a String | Medium | Two Pointers | O(n) worst case | O(p) | [problem_151.md](problem_151.md) |
| 47 | 1768 | Merge Strings Alternately | Easy | Two Pointers | O(m + n) worst case | O(m + n) | [problem_1768.md](problem_1768.md) |
| 48 | 189 | Rotate Array | Medium | Two Pointers | O(n) worst case | O(1) | [problem_189.md](problem_189.md) |
| 49 | 227 | Basic Calculator II | Medium | Arrays and Strings | O(n) worst case | O(1) | [problem_227.md](problem_227.md) |
| 50 | 206 | Reverse Linked List | Easy | Linked List Manipulation | O(n) worst case | O(1) | [problem_206.md](problem_206.md) |

## Batch 3 (51–75)

| Position | LeetCode ID | Problem Title | Difficulty | Primary Pattern | Time Complexity | Auxiliary Space | Solution |
|---:|---:|---|---|---|---|---|---|
| 51 | 314 | Binary Tree Vertical Order Traversal | Medium | Breadth-First Search | Θ(n) | O(w+c) | [problem_314.md](problem_314.md) |
| 52 | 210 | Course Schedule II | Medium | Topological Sorting | O(V + E) worst case | O(V + E) | [problem_210.md](problem_210.md) |
| 53 | 339 | Nested List Weight Sum | Medium | Depth-First Search | Θ(n) | O(d) | [problem_339.md](problem_339.md) |
| 54 | 528 | Random Pick with Weight | Medium | Randomized Algorithms | Constructor O(n); pickIndex expected O(1) | O(n) | [problem_528.md](problem_528.md) |
| 55 | 18 | 4Sum | Medium | Two Pointers | O(n³) worst case | O(n) worst case | [problem_18.md](problem_18.md) |
| 56 | 238 | Product of Array Except Self | Medium | Prefix Sum | Θ(n) worst case | O(1) | [problem_238.md](problem_238.md) |
| 57 | 543 | Diameter of Binary Tree | Easy | Depth-First Search | Θ(n) worst case | O(h) | [problem_543.md](problem_543.md) |
| 58 | 169 | Majority Element | Easy | Greedy Algorithms | Θ(n) worst case | O(1) | [problem_169.md](problem_169.md) |
| 59 | 362 | Design Hit Counter | Medium | Data Structure Design | O(1) amortized per hit or getHits | O(W) | [problem_362.md](problem_362.md) |
| 60 | 1650 | Lowest Common Ancestor of a Binary Tree III | Medium | Two Pointers | O(dₚ+d_q+1) | O(1) | [problem_1650.md](problem_1650.md) |
| 61 | 127 | Word Ladder | Hard | Bidirectional Breadth-First Search | Expected O(N L A) | O(N) | [problem_127.md](problem_127.md) |
| 62 | 1762 | Buildings With an Ocean View | Medium | Arrays and Strings | Θ(n) | O(1) | [problem_1762.md](problem_1762.md) |
| 63 | 138 | Copy List with Random Pointer | Medium | Linked List Manipulation | Θ(n) worst case | O(1) | [problem_138.md](problem_138.md) |
| 64 | 28 | Find the Index of the First Occurrence in a String | Easy | KMP Algorithm | O(m + n) worst case | O(n) | [problem_28.md](problem_28.md) |
| 65 | 51 | N-Queens | Hard | Backtracking | O(n! + S · n²) upper bound | O(n) | [problem_51.md](problem_51.md) |
| 66 | 25 | Reverse Nodes in k-Group | Hard | Linked List Manipulation | Θ(n) worst case | O(1) | [problem_25.md](problem_25.md) |
| 67 | 54 | Spiral Matrix | Medium | Arrays and Strings | Θ(mn) worst case | O(1) | [problem_54.md](problem_54.md) |
| 68 | 767 | Reorganize String | Medium | Greedy Algorithms | Θ(n + A) worst case | O(n + A) | [problem_767.md](problem_767.md) |
| 69 | 55 | Jump Game | Medium | Greedy Algorithms | O(n) worst case | O(1) | [problem_55.md](problem_55.md) |
| 70 | 76 | Minimum Window Substring | Hard | Sliding Window | Θ(m + n) worst case | O(1) | [problem_76.md](problem_76.md) |
| 71 | 875 | Koko Eating Bananas | Medium | Binary Search on Answer | O(n log(M + 1)) worst case | O(1) | [problem_875.md](problem_875.md) |
| 72 | 283 | Move Zeroes | Easy | Two Pointers | Θ(n) worst case | O(1) | [problem_283.md](problem_283.md) |
| 73 | 253 | Meeting Rooms II | Medium | — | — | — | — |
| 74 | 70 | Climbing Stairs | Easy | Dynamic Programming | O(log(n + 1)) worst case | O(1) | [problem_70.md](problem_70.md) |
| 75 | 242 | Valid Anagram | Easy | Hashing and Frequency Counting | O(n) worst case for equal lengths | O(1) | [problem_242.md](problem_242.md) |

## Batch 4 (76–100)

| Position | LeetCode ID | Problem Title | Difficulty | Primary Pattern | Time Complexity | Auxiliary Space | Solution |
|---:|---:|---|---|---|---|---|---|
| 76 | 198 | House Robber | Medium | Dynamic Programming | Θ(n) worst case | O(1) | [problem_198.md](problem_198.md) |
| 77 | 75 | Sort Colors | Medium | Two Pointers | Θ(n) worst case | O(1) | [problem_75.md](problem_75.md) |
| 78 | 239 | Sliding Window Maximum | Hard | Monotonic Queue | Θ(n) worst case | O(k) | [problem_239.md](problem_239.md) |
| 79 | 78 | Subsets | Medium | Arrays and Strings | Θ(n · 2ⁿ) output-sensitive | O(1) | [problem_78.md](problem_78.md) |
| 80 | 424 | Longest Repeating Character Replacement | Medium | Sliding Window | Θ(n) worst case | O(1) | [problem_424.md](problem_424.md) |
| 81 | 217 | Contains Duplicate | Easy | Hashing | Expected O(n) | O(n) | [problem_217.md](problem_217.md) |
| 82 | 540 | Single Element in a Sorted Array | Medium | Binary Search | O(log n) worst case | O(1) | [problem_540.md](problem_540.md) |
| 83 | 69 | Sqrt(x) | Easy | Binary Search on Answer | O(log(x + 1)) worst case | O(1) | [problem_69.md](problem_69.md) |
| 84 | 79 | Word Search | Medium | Backtracking | O(RC · 3ᴸ + L) worst case | O(L) | [problem_79.md](problem_79.md) |
| 85 | 380 | Insert Delete GetRandom O(1) | Medium | Data Structure Design | Insert expected amortized O(1); remove expected O(1); getRandom expected O(1) | O(P) | [problem_380.md](problem_380.md) |
| 86 | 139 | Word Break | Medium | Dynamic Programming | O(W + nL) worst case | O(W + n) | [problem_139.md](problem_139.md) |
| 87 | 122 | Best Time to Buy and Sell Stock II | Medium | Greedy Algorithms | Θ(n) worst case | O(1) | [problem_122.md](problem_122.md) |
| 88 | 295 | Find Median from Data Stream | Hard | Heap and Priority Queue | Constructor O(1); addNum O(log n) amortized; findMedian O(1) | O(n) | [problem_295.md](problem_295.md) |
| 89 | 84 | Largest Rectangle in Histogram | Hard | Monotonic Stack | Θ(n) worst case | O(n) | [problem_84.md](problem_84.md) |
| 90 | 297 | Serialize and Deserialize Binary Tree | Hard | Breadth-First Search | O(n + B) per operation | Serialize O(W + B); deserialize O(W) | [problem_297.md](problem_297.md) |
| 91 | 155 | Min Stack | Medium | Data Structure Design | O(1) worst case per operation | O(n) | [problem_155.md](problem_155.md) |
| 92 | 994 | Rotting Oranges | Medium | Multi-source BFS | Θ(mn) worst case | O(mn) | [problem_994.md](problem_994.md) |
| 93 | 19 | Remove Nth Node From End of List | Medium | Fast and Slow Pointers | Θ(s) worst case | O(1) | [problem_19.md](problem_19.md) |
| 94 | 45 | Jump Game II | Medium | Greedy Algorithms | O(n) worst case | O(1) | [problem_45.md](problem_45.md) |
| 95 | 35 | Search Insert Position | Easy | Binary Search | O(log n) worst case | O(1) | [problem_35.md](problem_35.md) |
| 96 | 118 | Pascal's Triangle | Easy | Dynamic Programming | Θ(r²) worst case | O(1) | [problem_118.md](problem_118.md) |
| 97 | 202 | Happy Number | Easy | Fast and Slow Pointers | O(d) for d decimal digits under the verified int domain | O(1) | [problem_202.md](problem_202.md) |
| 98 | 300 | Longest Increasing Subsequence | Medium | Binary Search | O(n log(n + 1)) worst case | O(n) | [problem_300.md](problem_300.md) |
| 99 | 73 | Set Matrix Zeroes | Medium | Arrays and Strings | Θ(mn) worst case | O(1) | [problem_73.md](problem_73.md) |
| 100 | 102 | Binary Tree Level Order Traversal | Medium | Breadth-First Search | Θ(n) worst case | O(W) | [problem_102.md](problem_102.md) |

## Batch 5 (101–125)

| Position | LeetCode ID | Problem Title | Difficulty | Primary Pattern | Time Complexity | Auxiliary Space | Solution |
|---:|---:|---|---|---|---|---|---|
| 101 | 10 | Regular Expression Matching | Hard | Dynamic Programming | O(mn) worst case | O(n) | [problem_10.md](problem_10.md) |
| 102 | 1004 | Max Consecutive Ones III | Medium | Sliding Window | Θ(n) worst case | O(1) | [problem_1004.md](problem_1004.md) |
| 103 | 986 | Interval List Intersections | Medium | Two Pointers | O(m+n) worst case | O(q) temporary references | [problem_986.md](problem_986.md) |
| 104 | 346 | Moving Average from Data Stream | Easy | — | — | — | — |
| 105 | 791 | Custom Sort String | Medium | Frequency Counting | Θ(n+r+A) worst case | O(n+A) | [problem_791.md](problem_791.md) |
| 106 | 827 | Making A Large Island | Hard | Depth-First Search | Θ(n²) worst case | O(n²) | [problem_827.md](problem_827.md) |
| 107 | 921 | Minimum Add to Make Parentheses Valid | Medium | Greedy Algorithms | Θ(n) worst case | O(1) | [problem_921.md](problem_921.md) |
| 108 | 670 | Maximum Swap | Medium | Greedy Algorithms | O(d) worst case | O(d) | [problem_670.md](problem_670.md) |
| 109 | 133 | Clone Graph | Medium | Breadth-First Search | Θ(V+E+B) worst case | O(V+B) | [problem_133.md](problem_133.md) |
| 110 | 987 | Vertical Order Traversal of a Binary Tree | Hard | Sorting | O(V+B) worst case | O(V+B+C) | [problem_987.md](problem_987.md) |
| 111 | 713 | Subarray Product Less Than K | Medium | Sliding Window | Θ(n) worst case | O(1) | [problem_713.md](problem_713.md) |
| 112 | 904 | Fruit Into Baskets | Medium | Sliding Window | Θ(n) worst case | O(1) | [problem_904.md](problem_904.md) |
| 113 | 190 | Reverse Bits | Easy | Bit Manipulation | O(1) worst case for Java int | O(1) | [problem_190.md](problem_190.md) |
| 114 | 622 | Design Circular Queue | Medium | Data Structure Design | O(k) constructor, O(1) worst case per operation | O(k) | [problem_622.md](problem_622.md) |
| 115 | 1146 | Snapshot Array | Medium | Data Structure Design | O(L) constructor; amortized O(1) set; O(1) snap; O(log(h+1)) get | O(L+C) | [problem_1146.md](problem_1146.md) |
| 116 | 41 | First Missing Positive | Hard | Arrays and Strings | Θ(n) worst case | O(1) | [problem_41.md](problem_41.md) |
| 117 | 62 | Unique Paths | Medium | Mathematics and Number Theory | O(min(m,n)) worst case | O(1) | [problem_62.md](problem_62.md) |
| 118 | 735 | Asteroid Collision | Medium | Stack | Θ(n) worst case | O(1) | [problem_735.md](problem_735.md) |
| 119 | 124 | Binary Tree Maximum Path Sum | Hard | Depth-First Search | Θ(n) worst case | O(h) | [problem_124.md](problem_124.md) |
| 120 | 1011 | Capacity To Ship Packages Within D Days | Medium | Binary Search on Answer | O(n log(S−M+1) + n) worst case | O(1) | [problem_1011.md](problem_1011.md) |
| 121 | 394 | Decode String | Medium | Stack | Θ(n+L) worst case | O(n+L) | [problem_394.md](problem_394.md) |
| 122 | 322 | Coin Change | Medium | Dynamic Programming | O(Ac) worst case | O(A) | [problem_322.md](problem_322.md) |
| 123 | 136 | Single Number | Easy | Bit Manipulation | Θ(n) worst case | O(1) | [problem_136.md](problem_136.md) |
| 124 | 8 | String to Integer (atoi) | Medium | Arrays and Strings | O(n) worst case | O(1) | [problem_8.md](problem_8.md) |
| 125 | 234 | Palindrome Linked List | Easy | Fast and Slow Pointers | Θ(n) worst case | O(1) | [problem_234.md](problem_234.md) |

## Batch 6 (126–150)

| Position | LeetCode ID | Problem Title | Difficulty | Primary Pattern | Time Complexity | Auxiliary Space | Solution |
|---:|---:|---|---|---|---|---|---|
| 126 | 739 | Daily Temperatures | Medium | Monotonic Stack | Θ(n) worst case | O(1) | [problem_739.md](problem_739.md) |
| 127 | 6 | Zigzag Conversion | Medium | Arrays and Strings | Θ(n) worst case | O(n) | [problem_6.md](problem_6.md) |
| 128 | 66 | Plus One | Easy | Arrays and Strings | O(n) worst case | O(1) | [problem_66.md](problem_66.md) |
| 129 | 410 | Split Array Largest Sum | Hard | Binary Search on Answer | O(n log(S−M+1)+n) worst case | O(1) | [problem_410.md](problem_410.md) |
| 130 | 141 | Linked List Cycle | Easy | Fast and Slow Pointers | O(n) worst case | O(1) | [problem_141.md](problem_141.md) |
| 131 | 621 | Task Scheduler | Medium | Greedy Algorithms | Θ(N+A) worst case | O(A) | [problem_621.md](problem_621.md) |
| 132 | 74 | Search a 2D Matrix | Medium | Binary Search | O(log(mn+1)) worst case | O(1) | [problem_74.md](problem_74.md) |
| 133 | 46 | Permutations | Medium | Backtracking | Θ(n·n!) worst case and output-sensitive | O(n) | [problem_46.md](problem_46.md) |
| 134 | 67 | Add Binary | Medium | Arrays and Strings | Θ(m+n) worst case | O(max(m,n)) | [problem_67.md](problem_67.md) |
| 135 | 32 | Longest Valid Parentheses | Hard | Two Pointers | Θ(n) worst case | O(1) | [problem_32.md](problem_32.md) |
| 136 | 167 | Two Sum II - Input Array Is Sorted | Medium | Two Pointers | O(n) worst case | O(1) | [problem_167.md](problem_167.md) |
| 137 | 496 | Next Greater Element I | Easy | Monotonic Stack | O(m+n+U) worst case | O(n+U) | [problem_496.md](problem_496.md) |
| 138 | 287 | Find the Duplicate Number | Medium | Fast and Slow Pointers | O(n) worst case | O(1) | [problem_287.md](problem_287.md) |
| 139 | 268 | Missing Number | Easy | Bit Manipulation | Θ(n) worst case | O(1) | [problem_268.md](problem_268.md) |
| 140 | 152 | Maximum Product Subarray | Medium | Dynamic Programming | Θ(n) worst case | O(1) | [problem_152.md](problem_152.md) |
| 141 | 224 | Basic Calculator | Hard | Stack | Θ(n) worst case | O(h) | [problem_224.md](problem_224.md) |
| 142 | 387 | First Unique Character in a String | Easy | Frequency Counting | Θ(n) worst case | O(1) | [problem_387.md](problem_387.md) |
| 143 | 39 | Combination Sum | Medium | Backtracking | O(n log n + P + L) output-sensitive | O(D+n) worst case | [problem_39.md](problem_39.md) |
| 144 | 503 | Next Greater Element II | Medium | Monotonic Stack | Θ(n) worst case | O(n) | [problem_503.md](problem_503.md) |
| 145 | 16 | 3Sum Closest | Medium | Two Pointers | O(n²) worst case | O(n) worst case | [problem_16.md](problem_16.md) |
| 146 | 443 | String Compression | Medium | Two Pointers | Θ(n) worst case | O(1) | [problem_443.md](problem_443.md) |
| 147 | 72 | Edit Distance | Medium | Dynamic Programming | O(mn+m+n) worst case | O(min(m,n)) | [problem_72.md](problem_72.md) |
| 148 | 135 | Candy | Hard | Greedy Algorithms | Θ(n) worst case | O(1) | [problem_135.md](problem_135.md) |
| 149 | 876 | Middle of the Linked List | Easy | Fast and Slow Pointers | Θ(n) worst case | O(1) | [problem_876.md](problem_876.md) |
| 150 | 134 | Gas Station | Medium | Greedy Algorithms | Θ(n) worst case | O(1) | [problem_134.md](problem_134.md) |

## Batch 7 (151–175)

| Position | LeetCode ID | Problem Title | Difficulty | Primary Pattern | Time Complexity | Auxiliary Space | Solution |
|---:|---:|---|---|---|---|---|---|
| 151 | 209 | Minimum Size Subarray Sum | Medium | Sliding Window | Θ(n) worst case | O(1) | [problem_209.md](problem_209.md) |
| 152 | 485 | Max Consecutive Ones | Easy | Arrays and Strings | Θ(n) worst case | O(1) | [problem_485.md](problem_485.md) |
| 153 | 567 | Permutation in String | Medium | Sliding Window | O(m+n) worst case | O(1) | [problem_567.md](problem_567.md) |
| 154 | 12 | Integer to Roman | Medium | Mathematics and Number Theory | O(L) for output length L, O(1) under the verified domain | O(1) | [problem_12.md](problem_12.md) |
| 155 | 416 | Partition Equal Subset Sum | Medium | Dynamic Programming | O(n·ceil((T+1)/64)) worst case | O(ceil((T+1)/64)) | [problem_416.md](problem_416.md) |
| 156 | 98 | Validate Binary Search Tree | Medium | Binary Search Tree | O(n) worst case | O(h) | [problem_98.md](problem_98.md) |
| 157 | 100 | Same Tree | Easy | Depth-First Search | O(n) worst case | O(h) | [problem_100.md](problem_100.md) |
| 158 | 61 | Rotate List | Medium | Linked List Manipulation | O(n) worst case | O(1) | [problem_61.md](problem_61.md) |
| 159 | 29 | Divide Two Integers | Medium | Bit Manipulation | O(w) worst case, O(1) for 32-bit operands | O(1) | [problem_29.md](problem_29.md) |
| 160 | 110 | Balanced Binary Tree | Easy | Depth-First Search | O(n) worst case | O(h) | [problem_110.md](problem_110.md) |
| 161 | 92 | Reverse Linked List II | Medium | Linked List Manipulation | O(n) worst case | O(1) | [problem_92.md](problem_92.md) |
| 162 | 796 | Rotate String | Easy | KMP Algorithm | O(n) worst case | O(n) | [problem_796.md](problem_796.md) |
| 163 | 312 | Burst Balloons | Hard | Dynamic Programming | Θ(n³) worst case | O(n²) | [problem_312.md](problem_312.md) |
| 164 | 104 | Maximum Depth of Binary Tree | Easy | Tree Traversal | Θ(n) worst case | O(1) | [problem_104.md](problem_104.md) |
| 165 | 344 | Reverse String | Easy | Two Pointers | Θ(n) worst case | O(1) | [problem_344.md](problem_344.md) |
| 166 | 130 | Surrounded Regions | Medium | Multi-source BFS | O(mn) | O(mn) | [problem_130.md](problem_130.md) |
| 167 | 383 | Ransom Note | Easy | Frequency Counting | O(r + m) | O(1) | [problem_383.md](problem_383.md) |
| 168 | 863 | All Nodes Distance K in Binary Tree | Medium | Breadth-First Search | O(n + U) | O(n + U) | [problem_863.md](problem_863.md) |
| 169 | 97 | Interleaving String | Medium | Dynamic Programming | O((m + 1)(n + 1)) | O(min(m,n) + 1) | [problem_97.md](problem_97.md) |
| 170 | 516 | Longest Palindromic Subsequence | Medium | Dynamic Programming | O(n²) | O(n) | [problem_516.md](problem_516.md) |
| 171 | 733 | Flood Fill | Easy | Breadth-First Search | O(mn) | O(mn) | [problem_733.md](problem_733.md) |
| 172 | 493 | Reverse Pairs | Hard | Divide and Conquer | O(n log n) | O(n) | [problem_493.md](problem_493.md) |
| 173 | 518 | Coin Change II | Medium | Dynamic Programming | O(c(A + 1)) | O(A + 1) | [problem_518.md](problem_518.md) |
| 174 | 402 | Remove K Digits | Medium | Monotonic Stack | O(n) | O(n) | [problem_402.md](problem_402.md) |
| 175 | 101 | Symmetric Tree | Easy | Depth-First Search | O(n) | O(h) | [problem_101.md](problem_101.md) |

## Batch 8 (176–200)

| Position | LeetCode ID | Problem Title | Difficulty | Primary Pattern | Time Complexity | Auxiliary Space | Solution |
|---:|---:|---|---|---|---|---|---|
| 176 | 150 | Evaluate Reverse Polish Notation | Medium | Stack | O(n) | O(n) | [problem_150.md](problem_150.md) |
| 177 | 451 | Sort Characters By Frequency | Medium | Frequency Counting | O(n) | O(n) | [problem_451.md](problem_451.md) |
| 178 | 912 | Sort an Array | Medium | Heap Sort | O(n log n) | O(1) | [problem_912.md](problem_912.md) |
| 179 | 392 | Is Subsequence | Easy | Two Pointers | O(n + 1) | O(1) | [problem_392.md](problem_392.md) |
| 180 | 115 | Distinct Subsequences | Hard | Dynamic Programming | O(mn) | O(n) | [problem_115.md](problem_115.md) |
| 181 | 237 | Delete Node in a Linked List | Medium | Linked List Manipulation | O(1) | O(1) | [problem_237.md](problem_237.md) |
| 182 | 1091 | Shortest Path in Binary Matrix | Medium | Breadth-First Search | O(n²) | O(n²) | [problem_1091.md](problem_1091.md) |
| 183 | 129 | Sum Root to Leaf Numbers | Medium | Depth-First Search | O(n) | O(h) | [problem_129.md](problem_129.md) |
| 184 | 1570 | Dot Product of Two Sparse Vectors | Medium | — | — | — | — |
| 185 | 938 | Range Sum of BST | Easy | Binary Search Tree | O(v) | O(h) | [problem_938.md](problem_938.md) |
| 186 | 973 | K Closest Points to Origin | Medium | Binary Search on Answer | O(n log(D + 2) + k) | O(1) | [problem_973.md](problem_973.md) |
| 187 | 426 | Convert Binary Search Tree to Sorted Doubly Linked List | Medium | — | — | — | — |
| 188 | 270 | Closest Binary Search Tree Value | Easy | — | — | — | — |
| 189 | 721 | Accounts Merge | Medium | Union-Find | O(E L + E α(A) + U L log(U+1)) expected | O(A + U) | [problem_721.md](problem_721.md) |
| 190 | 173 | Binary Search Tree Iterator | Medium | Data Structure Design | Constructor O(h), hasNext O(1), next amortized O(1) | O(h) | [problem_173.md](problem_173.md) |
| 191 | 249 | Group Shifted Strings | Medium | — | — | — | — |
| 192 | 824 | Goat Latin | Easy | String Processing | O(n + w²) | O(n + w²) | [problem_824.md](problem_824.md) |
| 193 | 219 | Contains Duplicate II | Easy | Sliding Window | O(n) expected | O(min(n,k+1)) | [problem_219.md](problem_219.md) |
| 194 | 523 | Continuous Subarray Sum | Medium | Prefix Sum | O(n) expected | O(min(n+1,k)) | [problem_523.md](problem_523.md) |
| 195 | 282 | Expression Add Operators | Hard | Backtracking | O(4^(n−1) + nR) | O(n) | [problem_282.md](problem_282.md) |
| 196 | 1216 | Valid Palindrome III | Hard | — | — | — | — |
| 197 | 398 | Random Pick Index | Medium | Randomized Algorithms | Constructor expected O(n); pick expected O(1) | O(n) | [problem_398.md](problem_398.md) |
| 198 | 480 | Sliding Window Median | Hard | Sliding Window | O(n log(k+1)) | O(k) | [problem_480.md](problem_480.md) |
| 199 | 378 | Kth Smallest Element in a Sorted Matrix | Medium | Binary Search on Answer | O(n log(W + 1)) | O(1) | [problem_378.md](problem_378.md) |
| 200 | 958 | Check Completeness of a Binary Tree | Medium | Depth-First Search | O(n) | O(h) | [problem_958.md](problem_958.md) |

## Batch 9 (201–225)

| Position | LeetCode ID | Problem Title | Difficulty | Primary Pattern | Time Complexity | Auxiliary Space | Solution |
|---:|---:|---|---|---|---|---|---|
| 201 | 977 | Squares of a Sorted Array | Easy | Two Pointers | O(n) | O(1) | [problem_977.md](problem_977.md) |
| 202 | 163 | Missing Ranges | Easy | — | — | — | — |
| 203 | 2265 | Count Nodes Equal to Average of Subtree | Medium | Depth-First Search | O(n) | O(h) | [problem_2265.md](problem_2265.md) |
| 204 | 269 | Alien Dictionary | Hard | — | — | — | — |
| 205 | 907 | Sum of Subarray Minimums | Medium | Monotonic Stack | O(n) | O(n) | [problem_907.md](problem_907.md) |
| 206 | 131 | Palindrome Partitioning | Medium | Backtracking | O(n²+nP) | O(n²) | [problem_131.md](problem_131.md) |
| 207 | 509 | Fibonacci Number | Easy | Mathematics and Number Theory | O(log(n+1) + 1) | O(1) | [problem_509.md](problem_509.md) |
| 208 | 204 | Count Primes | Medium | Mathematics and Number Theory | O(n log log n) | O(n) | [problem_204.md](problem_204.md) |
| 209 | 205 | Isomorphic Strings | Easy | Hashing and Frequency Counting | O(n) | O(1) | [problem_205.md](problem_205.md) |
| 210 | 37 | Sudoku Solver | Hard | Backtracking | O(81 + e·9^e) | O(e+1) | [problem_37.md](problem_37.md) |
| 211 | 240 | Search a 2D Matrix II | Medium | Two Pointers | O(m+n) | O(1) | [problem_240.md](problem_240.md) |
| 212 | 85 | Maximal Rectangle | Hard | Monotonic Stack | O(mn) | O(n) | [problem_85.md](problem_85.md) |
| 213 | 852 | Peak Index in a Mountain Array | Medium | Binary Search | O(log n) | O(1) | [problem_852.md](problem_852.md) |
| 214 | 148 | Sort List | Medium | Linked List Manipulation | O(n log(n+1)) | O(1) | [problem_148.md](problem_148.md) |
| 215 | 704 | Binary Search | Easy | Binary Search | O(log(n+1)) | O(1) | [problem_704.md](problem_704.md) |
| 216 | 417 | Pacific Atlantic Water Flow | Medium | Multi-source BFS | O(mn) | O(mn) | [problem_417.md](problem_417.md) |
| 217 | 658 | Find K Closest Elements | Medium | Binary Search | O(log(n−k+1) + k) | O(1) | [problem_658.md](problem_658.md) |
| 218 | 643 | Maximum Average Subarray I | Easy | Sliding Window | O(n) | O(1) | [problem_643.md](problem_643.md) |
| 219 | 105 | Construct Binary Tree from Preorder and Inorder Traversal | Medium | Tree Traversal | O(n) | O(h) | [problem_105.md](problem_105.md) |
| 220 | 116 | Populating Next Right Pointers in Each Node | Medium | Tree Traversal | O(n) | O(1) | [problem_116.md](problem_116.md) |
| 221 | 419 | Battleships in a Board | Medium | Arrays and Strings | O(mn) | O(1) | [problem_419.md](problem_419.md) |
| 222 | 235 | Lowest Common Ancestor of a Binary Search Tree | Medium | Binary Search Tree | O(h) | O(1) | [problem_235.md](problem_235.md) |
| 223 | 44 | Wildcard Matching | Hard | Greedy Algorithms | O(mn+m+n+1) | O(1) | [problem_44.md](problem_44.md) |
| 224 | 494 | Target Sum | Medium | Dynamic Programming | O(n(g+1)) | O(g+1) | [problem_494.md](problem_494.md) |
| 225 | 83 | Remove Duplicates from Sorted List | Easy | Linked List Manipulation | O(n) | O(1) | [problem_83.md](problem_83.md) |

## Batch 10 (226–250)

| Position | LeetCode ID | Problem Title | Difficulty | Primary Pattern | Time Complexity | Auxiliary Space | Solution |
|---:|---:|---|---|---|---|---|---|
| 226 | 143 | Reorder List | Medium | Linked List Manipulation | O(n) | O(1) | [problem_143.md](problem_143.md) |
| 227 | 278 | First Bad Version | Easy | Binary Search | O(log(n+1)) | O(1) | [problem_278.md](problem_278.md) |
| 228 | 230 | Kth Smallest Element in a BST | Medium | Binary Search Tree | O(h+k) | O(h) | [problem_230.md](problem_230.md) |
| 229 | 349 | Intersection of Two Arrays | Easy | Hashing and Frequency Counting | O(n+m+U) | O(U) | [problem_349.md](problem_349.md) |
| 230 | 981 | Time Based Key-Value Store | Medium | Data Structure Design | Constructor O(1), set expected amortized O(L+1), get expected O(L+log(r+1)) | O(S) | [problem_981.md](problem_981.md) |
| 231 | 153 | Find Minimum in Rotated Sorted Array | Medium | Binary Search | O(log(n+1)) | O(1) | [problem_153.md](problem_153.md) |
| 232 | 273 | Integer to English Words | Hard | Mathematics and Number Theory | O(d+B) | O(B+1) | [problem_273.md](problem_273.md) |
| 233 | 160 | Intersection of Two Linked Lists | Easy | Linked List Manipulation | O(m+n) | O(1) | [problem_160.md](problem_160.md) |
| 234 | 438 | Find All Anagrams in a String | Medium | Sliding Window | O(n+m) | O(1) | [problem_438.md](problem_438.md) |
| 235 | 525 | Contiguous Array | Medium | Prefix Sum | O(n) | O(n) | [problem_525.md](problem_525.md) |
| 236 | 329 | Longest Increasing Path in a Matrix | Hard | Topological Sorting | O(mn) | O(mn) | [problem_329.md](problem_329.md) |
| 237 | 695 | Max Area of Island | Medium | Depth-First Search | O(mn) | O(mn) | [problem_695.md](problem_695.md) |
| 238 | 992 | Subarrays with K Different Integers | Hard | Sliding Window | O(n) | O(n) | [problem_992.md](problem_992.md) |
| 239 | 231 | Power of Two | Easy | Bit Manipulation | O(1) | O(1) | [problem_231.md](problem_231.md) |
| 240 | 142 | Linked List Cycle II | Medium | Fast and Slow Pointers | O(n) | O(1) | [problem_142.md](problem_142.md) |
| 241 | 91 | Decode Ways | Medium | Dynamic Programming | O(n) | O(1) | [problem_91.md](problem_91.md) |
| 242 | 348 | Design Tic-Tac-Toe | Medium | — | — | — | — |
| 243 | 43 | Multiply Strings | Medium | Mathematics and Number Theory | O(mn + m + n) | O(m+n) | [problem_43.md](problem_43.md) |
| 244 | 58 | Length of Last Word | Easy | Arrays and Strings | O(n) worst case | O(1) | [problem_58.md](problem_58.md) |
| 245 | 328 | Odd Even Linked List | Medium | Linked List Manipulation | O(n) | O(1) | [problem_328.md](problem_328.md) |
| 246 | 547 | Number of Provinces | Medium | Breadth-First Search | O(n²) | O(n) | [problem_547.md](problem_547.md) |
| 247 | 605 | Can Place Flowers | Easy | Greedy Algorithms | O(m) | O(1) | [problem_605.md](problem_605.md) |
| 248 | 545 | Boundary of Binary Tree | Medium | — | — | — | — |
| 249 | 246 | Strobogrammatic Number | Easy | — | — | — | — |
| 250 | 536 | Construct Binary Tree from String | Medium | — | — | — | — |

## Batch 11 (251–275)

| Position | LeetCode ID | Problem Title | Difficulty | Primary Pattern | Time Complexity | Auxiliary Space | Solution |
|---:|---:|---|---|---|---|---|---|
| 251 | 1868 | Product of Two Run-Length Encoded Arrays | Medium | — | — | — | — |
| 252 | 303 | Range Sum Query - Immutable | Easy | Prefix Sum | Constructor O(n), sumRange O(1) | O(n) | [problem_303.md](problem_303.md) |
| 253 | 529 | Minesweeper | Medium | Breadth-First Search | O(mn) worst case | O(mn) | [problem_529.md](problem_529.md) |
| 254 | 1060 | Missing Element in Sorted Array | Medium | — | — | — | — |
| 255 | 901 | Online Stock Span | Medium | Monotonic Stack | Constructor O(1), next amortized O(1) | O(t) | [problem_901.md](problem_901.md) |
| 256 | 2055 | Plates Between Candles | Medium | Prefix Sum | O(n+q) | O(n) | [problem_2055.md](problem_2055.md) |
| 257 | 2357 | Make Array Zero by Subtracting Equal Amounts | Easy | Frequency Counting | O(n+U) | O(U) | [problem_2357.md](problem_2357.md) |
| 258 | 2149 | Rearrange Array Elements by Sign | Medium | Two Pointers | O(n) | O(1) | [problem_2149.md](problem_2149.md) |
| 259 | 787 | Cheapest Flights Within K Stops | Medium | Bellman-Ford Algorithm | O((k+1)(n+E)) | O(n) | [problem_787.md](problem_787.md) |
| 260 | 337 | House Robber III | Medium | Dynamic Programming | O(n) | O(h) | [problem_337.md](problem_337.md) |
| 261 | 435 | Non-overlapping Intervals | Medium | Greedy Algorithms | O(n+U) | O(U) | [problem_435.md](problem_435.md) |
| 262 | 662 | Maximum Width of Binary Tree | Medium | Breadth-First Search | O(n) | O(w) | [problem_662.md](problem_662.md) |
| 263 | 47 | Permutations II | Medium | Backtracking | O(nP+U) for the fixed domain | O(n+U) | [problem_47.md](problem_47.md) |
| 264 | 212 | Word Search II | Hard | Trie | O(S+mn·3^(L−1)) worst case | O(S+L) | [problem_212.md](problem_212.md) |
| 265 | 345 | Reverse Vowels of a String | Easy | Two Pointers | O(n) | O(n) | [problem_345.md](problem_345.md) |
| 266 | 645 | Set Mismatch | Easy | Bit Manipulation | O(n) | O(1) | [problem_645.md](problem_645.md) |
| 267 | 1470 | Shuffle the Array | Easy | Arrays and Strings | O(n) | O(1) | [problem_1470.md](problem_1470.md) |
| 268 | 258 | Add Digits | Easy | Mathematics and Number Theory | O(1) | O(1) | [problem_258.md](problem_258.md) |
| 269 | 460 | LFU Cache | Hard | Data Structure Design | Constructor O(1), get/put expected amortized O(1) | O(C) | [problem_460.md](problem_460.md) |
| 270 | 57 | Insert Interval | Medium | Intervals | O(n) | O(1) | [problem_57.md](problem_57.md) |
| 271 | 114 | Flatten Binary Tree to Linked List | Medium | Tree Traversal | O(n) | O(1) | [problem_114.md](problem_114.md) |
| 272 | 123 | Best Time to Buy and Sell Stock III | Hard | Dynamic Programming | O(n) | O(1) | [problem_123.md](problem_123.md) |
| 273 | 455 | Assign Cookies | Easy | Greedy Algorithms | O(g+s) | O(max(g,s)) | [problem_455.md](problem_455.md) |
| 274 | 636 | Exclusive Time of Functions | Medium | Stack | O(T+n) | O(L) | [problem_636.md](problem_636.md) |
| 275 | 108 | Convert Sorted Array to Binary Search Tree | Easy | Divide and Conquer | O(n) | O(log n) | [problem_108.md](problem_108.md) |

## Batch 12 (276–300)

| Position | LeetCode ID | Problem Title | Difficulty | Primary Pattern | Time Complexity | Auxiliary Space | Solution |
|---:|---:|---|---|---|---|---|---|
| 276 | 542 | 01 Matrix | Medium | Dynamic Programming | O(mn) | O(1) | [problem_542.md](problem_542.md) |
| 277 | 1423 | Maximum Points You Can Obtain from Cards | Medium | Sliding Window | O(k) | O(1) | [problem_1423.md](problem_1423.md) |
| 278 | 1492 | The kth Factor of n | Medium | Mathematics and Number Theory | O(√n) | O(1) | [problem_1492.md](problem_1492.md) |
| 279 | 1642 | Furthest Building You Can Reach | Medium | Heap and Priority Queue | O(n log(L+2)) | O(min(n,L+1)) | [problem_1642.md](problem_1642.md) |
| 280 | 2221 | Find Triangular Sum of an Array | Medium | Mathematics and Number Theory | O(n) | O(1) | [problem_2221.md](problem_2221.md) |
| 281 | 38 | Count and Say | Medium | Arrays and Strings | O(Σ Lᵢ) | O(max Lᵢ) | [problem_38.md](problem_38.md) |
| 282 | 63 | Unique Paths II | Medium | Dynamic Programming | O(mn) | O(min(m,n)) | [problem_63.md](problem_63.md) |
| 283 | 94 | Binary Tree Inorder Traversal | Easy | Tree Traversal | O(n) | O(1) | [problem_94.md](problem_94.md) |
| 284 | 647 | Palindromic Substrings | Medium | Manacher's Algorithm | O(n) | O(n) | [problem_647.md](problem_647.md) |
| 285 | 752 | Open the Lock | Medium | Breadth-First Search | O(D+Vd) | O(V) | [problem_752.md](problem_752.md) |
| 286 | 703 | Kth Largest Element in a Stream | Easy | Heap and Priority Queue | Constructor O(1+p+(n−p) log(k+1)), add O(log(k+1)) worst case | O(k) | [problem_703.md](problem_703.md) |
| 287 | 909 | Snakes and Ladders | Medium | Breadth-First Search | O(n²) | O(n²) | [problem_909.md](problem_909.md) |
| 288 | 1192 | Critical Connections in a Network | Hard | Tarjan's Algorithm | O(n+E) | O(n+E) | [problem_1192.md](problem_1192.md) |
| 289 | 1539 | Kth Missing Positive Number | Easy | Binary Search | O(log(n+1)) | O(1) | [problem_1539.md](problem_1539.md) |
| 290 | 2104 | Sum of Subarray Ranges | Medium | Monotonic Stack | O(n) | O(n) | [problem_2104.md](problem_2104.md) |
| 291 | 354 | Russian Doll Envelopes | Hard | Binary Search | O(n log n) | O(n) | [problem_354.md](problem_354.md) |
| 292 | 355 | Design Twitter | Medium | Data Structure Design | Post O(1), follow/unfollow expected amortized O(1), feed O(f+K log(f+2)) expected | O(U+F+UK) persistent, O(f+1) feed working space | [problem_355.md](problem_355.md) |
| 293 | 815 | Bus Routes | Hard | Breadth-First Search | O(S) expected | O(S+R) | [problem_815.md](problem_815.md) |
| 294 | 2385 | Amount of Time for Binary Tree to Be Infected | Medium | Depth-First Search | O(n) | O(h) | [problem_2385.md](problem_2385.md) |
| 295 | 2461 | Maximum Sum of Distinct Subarrays With Length K | Medium | Sliding Window | O(n+U) | O(U) | [problem_2461.md](problem_2461.md) |
| 296 | 24 | Swap Nodes in Pairs | Medium | Linked List Manipulation | O(n) | O(1) | [problem_24.md](problem_24.md) |
| 297 | 86 | Partition List | Medium | Linked List Manipulation | O(n) | O(1) | [problem_86.md](problem_86.md) |
| 298 | 99 | Recover Binary Search Tree | Medium | Binary Search Tree | O(n) | O(1) | [problem_99.md](problem_99.md) |
| 299 | 213 | House Robber II | Medium | Dynamic Programming | O(n) | O(1) | [problem_213.md](problem_213.md) |
| 300 | 371 | Sum of Two Integers | Medium | Bit Manipulation | O(w) | O(1) | [problem_371.md](problem_371.md) |

## Batch 13 (301–325)

| Position | LeetCode ID | Problem Title | Difficulty | Primary Pattern | Time Complexity | Auxiliary Space | Solution |
|---:|---:|---|---|---|---|---|---|
| 301 | 64 | Minimum Path Sum | Medium | Dynamic Programming | O(mn) | O(1) | [problem_64.md](problem_64.md) |
| 302 | 81 | Search in Rotated Sorted Array II | Medium | Binary Search | O(n) worst case | O(1) | [problem_81.md](problem_81.md) |
| 303 | 126 | Word Ladder II | Hard | Breadth-First Search | O(NL+RLA+P) expected | O(N+E+D) | [problem_126.md](problem_126.md) |
| 304 | 407 | Trapping Rain Water II | Hard | Heap and Priority Queue | O(mn+H) | O(mn+H) | [problem_407.md](problem_407.md) |
| 305 | 40 | Combination Sum II | Medium | Backtracking | O(n+TB+Z) | O(T) | [problem_40.md](problem_40.md) |
| 306 | 334 | Increasing Triplet Subsequence | Medium | Greedy Algorithms | O(n) | O(1) | [problem_334.md](problem_334.md) |
| 307 | 103 | Binary Tree Zigzag Level Order Traversal | Medium | Breadth-First Search | O(n) | O(w) | [problem_103.md](problem_103.md) |
| 308 | 1752 | Check if Array Is Sorted and Rotated | Easy | Arrays and Strings | O(n) | O(1) | [problem_1752.md](problem_1752.md) |
| 309 | 90 | Subsets II | Medium | Backtracking | O(n+UP+Z) | O(n+U) | [problem_90.md](problem_90.md) |
| 310 | 226 | Invert Binary Tree | Easy | Depth-First Search | O(n) | O(h) | [problem_226.md](problem_226.md) |
| 311 | 279 | Perfect Squares | Medium | Mathematics and Number Theory | O(√n) | O(1) | [problem_279.md](problem_279.md) |
| 312 | 137 | Single Number II | Medium | Bit Manipulation | O(n) | O(1) | [problem_137.md](problem_137.md) |
| 313 | 218 | The Skyline Problem | Hard | Sweep Line | O(n log(n+1)) | O(n) | [problem_218.md](problem_218.md) |
| 314 | 1092 | Shortest Common Supersequence | Hard | Dynamic Programming | O(mn+m+n) | O(m+n) including builder, O(min(m,n)+log(max(m,n))) algorithmic workspace | [problem_1092.md](problem_1092.md) |
| 315 | 696 | Count Binary Substrings | Easy | Arrays and Strings | O(n) | O(1) | [problem_696.md](problem_696.md) |
| 316 | 1353 | Maximum Number of Events That Can Be Attended | Medium | Greedy Algorithms | O((n+U)α(U)) amortized | O(n+U) | [problem_1353.md](problem_1353.md) |
| 317 | 59 | Spiral Matrix II | Medium | Arrays and Strings | O(n²) | O(1) | [problem_59.md](problem_59.md) |
| 318 | 445 | Add Two Numbers II | Medium | Linked List Manipulation | O(m+n) | O(1) | [problem_445.md](problem_445.md) |
| 319 | 1071 | Greatest Common Divisor of Strings | Easy | Mathematics and Number Theory | O(m+n) | O(1) | [problem_1071.md](problem_1071.md) |
| 320 | 1466 | Reorder Routes to Make All Paths Lead to the City Zero | Medium | Breadth-First Search | O(n) | O(n) | [problem_1466.md](problem_1466.md) |
| 321 | 498 | Diagonal Traverse | Medium | Arrays and Strings | O(mn) | O(1) | [problem_498.md](problem_498.md) |
| 322 | 106 | Construct Binary Tree from Inorder and Postorder Traversal | Medium | Tree Traversal | O(n) | O(h) | [problem_106.md](problem_106.md) |
| 323 | 165 | Compare Version Numbers | Medium | Two Pointers | O(m+n) | O(1) | [problem_165.md](problem_165.md) |
| 324 | 274 | H-Index | Medium | Frequency Counting | O(n) | O(min(n,U)) | [problem_274.md](problem_274.md) |
| 325 | 368 | Largest Divisible Subset | Medium | Dynamic Programming | O(n²) | O(n) | [problem_368.md](problem_368.md) |

## Batch 14 (326–350)

| Position | LeetCode ID | Problem Title | Difficulty | Primary Pattern | Time Complexity | Auxiliary Space | Solution |
|---:|---:|---|---|---|---|---|---|
| 326 | 415 | Add Strings | Easy | Two Pointers | O(m+n) | O(max(m,n)) | [problem_415.md](problem_415.md) |
| 327 | 1631 | Path With Minimum Effort | Medium | Dijkstra's Algorithm | O(mn log(mn+1)) | O(mn) | [problem_1631.md](problem_1631.md) |
| 328 | 225 | Implement Stack using Queues | Easy | Data Structure Design | Constructor O(1), push O(n+1) amortized, pop/top/empty O(1) | O(n) | [problem_225.md](problem_225.md) |
| 329 | 743 | Network Delay Time | Medium | Dijkstra's Algorithm | O(E+nW+n) | O(E+nW+n) | [problem_743.md](problem_743.md) |
| 330 | 442 | Find All Duplicates in an Array | Medium | Arrays and Strings | O(n) | O(1) | [problem_442.md](problem_442.md) |
| 331 | 930 | Binary Subarrays With Sum | Medium | Sliding Window | O(n) | O(1) | [problem_930.md](problem_930.md) |
| 332 | 301 | Remove Invalid Parentheses | Hard | Backtracking | O(n·2^p+nR) worst case | O(n(p+1)) | [problem_301.md](problem_301.md) |
| 333 | 1838 | Frequency of the Most Frequent Element | Medium | Sliding Window | O(n+U) | O(U) | [problem_1838.md](problem_1838.md) |
| 334 | 229 | Majority Element II | Medium | Greedy Algorithms | O(n) | O(1) | [problem_229.md](problem_229.md) |
| 335 | 1480 | Running Sum of 1d Array | Easy | Prefix Sum | O(n) | O(1) | [problem_1480.md](problem_1480.md) |
| 336 | 1268 | Search Suggestions System | Medium | Trie | O(S+q) | O(S) | [problem_1268.md](problem_1268.md) |
| 337 | 881 | Boats to Save People | Medium | Two Pointers | O(n+W) | O(W) | [problem_881.md](problem_881.md) |
| 338 | 763 | Partition Labels | Medium | Greedy Algorithms | O(n) | O(1) | [problem_763.md](problem_763.md) |
| 339 | 746 | Min Cost Climbing Stairs | Easy | Dynamic Programming | O(n) | O(1) | [problem_746.md](problem_746.md) |
| 340 | 1482 | Minimum Number of Days to Make m Bouquets | Medium | Binary Search on Answer | O(n log(D+2)) | O(1) | [problem_1482.md](problem_1482.md) |
| 341 | 1143 | Longest Common Subsequence | Medium | Dynamic Programming | O((L+1)⌈S/64⌉+S) | O(⌈S/64⌉) machine words | [problem_1143.md](problem_1143.md) |
| 342 | 2965 | Find Missing and Repeated Values | Easy | Mathematics and Number Theory | O(n²) | O(1) | [problem_2965.md](problem_2965.md) |
| 343 | 112 | Path Sum | Easy | Depth-First Search | O(n) worst case | O(h) | [problem_112.md](problem_112.md) |
| 344 | 1922 | Count Good Numbers | Medium | Mathematics and Number Theory | O(log(n+1)) | O(1) | [problem_1922.md](problem_1922.md) |
| 345 | 316 | Remove Duplicate Letters | Medium | Monotonic Stack | O(n) | O(1) | [problem_316.md](problem_316.md) |
| 346 | 678 | Valid Parenthesis String | Medium | Greedy Algorithms | O(n) | O(1) | [problem_678.md](problem_678.md) |
| 347 | 80 | Remove Duplicates from Sorted Array II | Medium | Two Pointers | O(n) | O(1) | [problem_80.md](problem_80.md) |
| 348 | 724 | Find Pivot Index | Easy | Prefix Sum | O(n) | O(1) | [problem_724.md](problem_724.md) |
| 349 | 286 | Walls and Gates | Medium | — | — | — | — |
| 350 | 317 | Shortest Distance from All Buildings | Hard | — | — | — | — |

## Batch 15 (351–375)

| Position | LeetCode ID | Problem Title | Difficulty | Primary Pattern | Time Complexity | Auxiliary Space | Solution |
|---:|---:|---|---|---|---|---|---|
| 351 | 1094 | Car Pooling | Medium | Difference Array | O(t+U) | O(U) | [problem_1094.md](problem_1094.md) |
| 352 | 77 | Combinations | Medium | Backtracking | O(1+kP) | O(k) | [problem_77.md](problem_77.md) |
| 353 | 311 | Sparse Matrix Multiplication | Medium | — | — | — | — |
| 354 | 934 | Shortest Bridge | Medium | Multi-source BFS | O(n²) | O(n²) | [problem_934.md](problem_934.md) |
| 355 | 117 | Populating Next Right Pointers in Each Node II | Medium | Tree Traversal | O(n) | O(1) | [problem_117.md](problem_117.md) |
| 356 | 1456 | Maximum Number of Vowels in a Substring of Given Length | Medium | Sliding Window | O(n) | O(1) | [problem_1456.md](problem_1456.md) |
| 357 | 373 | Find K Pairs with Smallest Sums | Medium | Heap and Priority Queue | O(k log(h+1)) | O(h) | [problem_373.md](problem_373.md) |
| 358 | 706 | Design HashMap | Easy | Data Structure Design | Constructor O(U), put/get/remove O(1) worst case | O(U) | [problem_706.md](problem_706.md) |
| 359 | 1207 | Unique Number of Occurrences | Easy | Frequency Counting | O(n+U) | O(U+n) | [problem_1207.md](problem_1207.md) |
| 360 | 632 | Smallest Range Covering Elements from K Lists | Hard | Sliding Window | O(N+U) | O(N+U+k) | [problem_632.md](problem_632.md) |
| 361 | 399 | Evaluate Division | Medium | Union-Find / Disjoint Set Union | Expected O((e+q)ℓ+(e+q)α(v)) | O(v) | [problem_399.md](problem_399.md) |
| 362 | 412 | Fizz Buzz | Easy | Divisibility | O(n+B) | O(1) | [problem_412.md](problem_412.md) |
| 363 | 221 | Maximal Square | Medium | Dynamic Programming | Θ(mn) | O(min(m,n)) | [problem_221.md](problem_221.md) |
| 364 | 1209 | Remove All Adjacent Duplicates in String II | Medium | Stack | Θ(n) | O(n) | [problem_1209.md](problem_1209.md) |
| 365 | 486 | Predict the Winner | Medium | Interval Dynamic Programming | Θ(n²) | O(n) | [problem_486.md](problem_486.md) |
| 366 | 60 | Permutation Sequence | Hard | Combinatorics | O(n) within the official 9-digit bound | O(1) fixed-width bookkeeping | [problem_60.md](problem_60.md) |
| 367 | 1152 | Analyze User Website Visit Pattern | Medium | — | — | — | — |
| 368 | 3413 | Maximum Coins From K Consecutive Bags | Medium | Two Pointers | O(n log(n+1)) | O(n) | [problem_3413.md](problem_3413.md) |
| 369 | 3371 | Identify the Largest Outlier in an Array | Medium | Frequency Counting | Θ(n+U) worst case | O(U) | [problem_3371.md](problem_3371.md) |
| 370 | 1944 | Number of Visible People in a Queue | Hard | Monotonic Stack | Θ(n) amortized across stack operations | O(n) | [problem_1944.md](problem_1944.md) |
| 371 | 766 | Toeplitz Matrix | Easy | Arrays and Strings | O(mn) worst case | O(1) | [problem_766.md](problem_766.md) |
| 372 | 825 | Friends Of Appropriate Ages | Medium | Frequency Counting | Θ(n+A) | O(A) | [problem_825.md](problem_825.md) |
| 373 | 359 | Logger Rate Limiter | Easy | — | — | — | — |
| 374 | 692 | Top K Frequent Words | Medium | Trie | O(S+n) worst case | O(S+n) | [problem_692.md](problem_692.md) |
| 375 | 2402 | Meeting Rooms III | Hard | Heap and Priority Queue | O(m log(m+1)+(m+n) log(n+1)) | O(m+n) | [problem_2402.md](problem_2402.md) |

## Batch 16 (376–400)

| Position | LeetCode ID | Problem Title | Difficulty | Primary Pattern | Time Complexity | Auxiliary Space | Solution |
|---:|---:|---|---|---|---|---|---|
| 376 | 778 | Swim in Rising Water | Hard | Breadth-First Search | Θ(n²) worst case | O(n²) | [problem_778.md](problem_778.md) |
| 377 | 777 | Swap Adjacent in LR String | Medium | Two Pointers | O(n) worst case | O(1) | [problem_777.md](problem_777.md) |
| 378 | 179 | Largest Number | Medium | Sorting | O(S+n log(n+1)·L) | O(n+S) | [problem_179.md](problem_179.md) |
| 379 | 715 | Range Module | Hard | Segment Tree | O(log U) worst case per update or query | O(min(U, a log U)) retained nodes and O(log U) stack | [problem_715.md](problem_715.md) |
| 380 | 939 | Minimum Area Rectangle | Medium | Geometry | O(n log n+n√n+U) expected | O(n√n+U) | [problem_939.md](problem_939.md) |
| 381 | 3356 | Zero Array Transformation II | Medium | Difference Array | O(n+q) worst case | O(n) | [problem_3356.md](problem_3356.md) |
| 382 | 679 | 24 Game | Hard | Backtracking | O(1) under the four-card contract | O(1) under the four-card contract | [problem_679.md](problem_679.md) |
| 383 | 785 | Is Graph Bipartite? | Medium | Breadth-First Search | O(V+E) | O(V) | [problem_785.md](problem_785.md) |
| 384 | 968 | Binary Tree Cameras | Hard | Greedy Algorithms | Θ(n) | O(h) | [problem_968.md](problem_968.md) |
| 385 | 1008 | Construct Binary Search Tree from Preorder Traversal | Medium | Monotonic Stack | Θ(n) | O(h) | [problem_1008.md](problem_1008.md) |
| 386 | 1710 | Maximum Units on a Truck | Easy | Greedy Algorithms | Θ(n+U) | O(U) | [problem_1710.md](problem_1710.md) |
| 387 | 120 | Triangle | Medium | Dynamic Programming | Θ(r²) | O(r) | [problem_120.md](problem_120.md) |
| 388 | 694 | Number of Distinct Islands | Medium | — | — | — | — |
| 389 | 1429 | First Unique Number | Medium | — | — | — | — |
| 390 | 1438 | Longest Continuous Subarray With Absolute Diff Less Than or Equal to Limit | Medium | Sliding Window | Θ(n) | O(n) | [problem_1438.md](problem_1438.md) |
| 391 | 68 | Text Justification | Hard | Greedy Algorithms | Θ(N+L·W) | O(W) | [problem_68.md](problem_68.md) |
| 392 | 962 | Maximum Width Ramp | Medium | Monotonic Stack | Θ(n) | O(n) | [problem_962.md](problem_962.md) |
| 393 | 305 | Number of Islands II | Hard | — | — | — | — |
| 394 | 208 | Implement Trie (Prefix Tree) | Medium | Trie | O(1) construction, O(L) per operation | O(P) retained, O(1) workspace per operation | [problem_208.md](problem_208.md) |
| 395 | 228 | Summary Ranges | Easy | Arrays and Strings | O(n+B) | O(1) | [problem_228.md](problem_228.md) |
| 396 | 963 | Minimum Area Rectangle II | Medium | Geometry | O(n² + Σ k·log(k+1)) expected | O(n²) | [problem_963.md](problem_963.md) |
| 397 | 214 | Shortest Palindrome | Hard | KMP Algorithm | Θ(n) | O(n) | [problem_214.md](problem_214.md) |
| 398 | 2035 | Partition Array Into Two Arrays to Minimize Sum Difference | Hard | Meet in the Middle | Θ(2^n) | O(2^n) | [problem_2035.md](problem_2035.md) |
| 399 | 421 | Maximum XOR of Two Numbers in an Array | Medium | Trie | Θ(nW) | O(Σ min(2^d,n)) | [problem_421.md](problem_421.md) |
| 400 | 684 | Redundant Connection | Medium | Union-Find / Disjoint Set Union | O(n·α(n)) amortized | O(n) | [problem_684.md](problem_684.md) |

## Batch 17 (401–425)

| Position | LeetCode ID | Problem Title | Difficulty | Primary Pattern | Time Complexity | Auxiliary Space | Solution |
|---:|---:|---|---|---|---|---|---|
| 401 | 792 | Number of Matching Subsequences | Medium | Bucketed Queues | O(n+m+P) | O(m) | [problem_792.md](problem_792.md) |
| 402 | 1672 | Richest Customer Wealth | Easy | Arrays and Strings | Θ(mn) | O(1) | [problem_1672.md](problem_1672.md) |
| 403 | 790 | Domino and Tromino Tiling | Medium | Dynamic Programming | O(log(n+1)) | O(1) | [problem_790.md](problem_790.md) |
| 404 | 1021 | Remove Outermost Parentheses | Easy | Arrays and Strings | Θ(n) | O(n) including the builder | [problem_1021.md](problem_1021.md) |
| 405 | 30 | Substring with Concatenation of All Words | Hard | Sliding Window | O(n+T) worst case | O(n+T) | [problem_30.md](problem_30.md) |
| 406 | 232 | Implement Queue using Stacks | Easy | Data Structure Design | O(1) amortized per operation | O(q) live values | [problem_232.md](problem_232.md) |
| 407 | 332 | Reconstruct Itinerary | Hard | Hierholzer's Algorithm | O(E) expected and amortized | O(E) | [problem_332.md](problem_332.md) |
| 408 | 2281 | Sum of Total Strength of Wizards | Hard | Monotonic Stack | Θ(n) | O(n) | [problem_2281.md](problem_2281.md) |
| 409 | 642 | Design Search Autocomplete System | Hard | — | — | — | — |
| 410 | 1027 | Longest Arithmetic Subsequence | Medium | Dynamic Programming | O(nD+UD) | O(UD) | [problem_1027.md](problem_1027.md) |
| 411 | 1304 | Find N Unique Integers Sum up to Zero | Easy | Mathematics and Number Theory | Θ(n) | O(1) | [problem_1304.md](problem_1304.md) |
| 412 | 1394 | Find Lucky Integer in an Array | Easy | Frequency Counting | Θ(n) | O(n) | [problem_1394.md](problem_1394.md) |
| 413 | 1523 | Count Odd Numbers in an Interval Range | Easy | Mathematics and Number Theory | Θ(1) | O(1) | [problem_1523.md](problem_1523.md) |
| 414 | 1653 | Minimum Deletions to Make String Balanced | Medium | Dynamic Programming | Θ(n) | O(1) | [problem_1653.md](problem_1653.md) |
| 415 | 2246 | Longest Path With Different Adjacent Characters | Hard | Tree Dynamic Programming | Θ(n) | O(n) | [problem_2246.md](problem_2246.md) |
| 416 | 2333 | Minimum Sum of Squared Difference | Medium | Greedy Algorithms | O(n+U) | O(U) | [problem_2333.md](problem_2333.md) |
| 417 | 2484 | Count Palindromic Subsequences | Hard | Dynamic Programming | Θ(nD²) | O(D²) | [problem_2484.md](problem_2484.md) |
| 418 | 829 | Consecutive Numbers Sum | Hard | Mathematics and Number Theory | O(√m) worst case | O(1) | [problem_829.md](problem_829.md) |
| 419 | 191 | Number of 1 Bits | Easy | Bit Manipulation | Θ(1) | O(1) | [problem_191.md](problem_191.md) |
| 420 | 452 | Minimum Number of Arrows to Burst Balloons | Medium | Greedy Algorithms | Θ(n) for fixed 32-bit coordinates | O(n) | [problem_452.md](problem_452.md) |
| 421 | 653 | Two Sum IV - Input is a BST | Easy | Two Pointers | O(n) worst case | O(h) | [problem_653.md](problem_653.md) |
| 422 | 1431 | Kids With the Greatest Number of Candies | Easy | Arrays and Strings | Θ(n) | O(1) | [problem_1431.md](problem_1431.md) |
| 423 | 844 | Backspace String Compare | Easy | Two Pointers | O(n+m) worst case | O(1) | [problem_844.md](problem_844.md) |
| 424 | 974 | Subarray Sums Divisible by K | Medium | Prefix Sum | Θ(n+k) | O(k) | [problem_974.md](problem_974.md) |
| 425 | 96 | Unique Binary Search Trees | Medium | Combinatorics | Θ(n) | O(1) | [problem_96.md](problem_96.md) |

## Batch 18 (426–450)

| Position | LeetCode ID | Problem Title | Difficulty | Primary Pattern | Time Complexity | Auxiliary Space | Solution |
|---:|---:|---|---|---|---|---|---|
| 426 | 689 | Maximum Sum of 3 Non-Overlapping Subarrays | Hard | Sliding Window | Θ(n) | O(1) | [problem_689.md](problem_689.md) |
| 427 | 1110 | Delete Nodes And Return Forest | Medium | Depth-First Search | Θ(n+d+U) | O(h+U) | [problem_1110.md](problem_1110.md) |
| 428 | 1277 | Count Square Submatrices with All Ones | Medium | Dynamic Programming | Θ(mn) | O(1) | [problem_1277.md](problem_1277.md) |
| 429 | 450 | Delete Node in a BST | Medium | Binary Search Tree | O(h) worst case | O(1) | [problem_450.md](problem_450.md) |
| 430 | 168 | Excel Sheet Column Title | Easy | Mathematics and Number Theory | Θ(log₂₆(N+1)) | O(log₂₆(N+1)) | [problem_168.md](problem_168.md) |
| 431 | 211 | Design Add and Search Words Data Structure | Medium | Trie | O(L) addWord, O(L·26^w) worst-case search | O(P) retained and O(L) query stack | [problem_211.md](problem_211.md) |
| 432 | 456 | 132 Pattern | Medium | Monotonic Stack | Θ(n) | O(n) | [problem_456.md](problem_456.md) |
| 433 | 771 | Jewels and Stones | Easy | Bit Manipulation | Θ(j+s) | O(1) | [problem_771.md](problem_771.md) |
| 434 | 1283 | Find the Smallest Divisor Given a Threshold | Medium | Binary Search on Answer | O(n log(M+1)) | O(1) | [problem_1283.md](problem_1283.md) |
| 435 | 174 | Dungeon Game | Hard | Dynamic Programming | Θ(mn) | O(min(m,n)) | [problem_174.md](problem_174.md) |
| 436 | 581 | Shortest Unsorted Continuous Subarray | Medium | Arrays and Strings | Θ(n) | O(1) | [problem_581.md](problem_581.md) |
| 437 | 975 | Odd Even Jump | Hard | Dynamic Programming | Θ(n+U) | O(n+U) | [problem_975.md](problem_975.md) |
| 438 | 459 | Repeated Substring Pattern | Easy | KMP Algorithm | Θ(n) | O(n) | [problem_459.md](problem_459.md) |
| 439 | 1293 | Shortest Path in a Grid with Obstacles Elimination | Hard | Breadth-First Search | O(mn·K) worst case | O(mn·K) worst case | [problem_1293.md](problem_1293.md) |
| 440 | 315 | Count of Smaller Numbers After Self | Hard | Fenwick Tree | O(U+n log U) | O(U) | [problem_315.md](problem_315.md) |
| 441 | 841 | Keys and Rooms | Medium | Breadth-First Search | Θ(V+E) worst case | O(V) | [problem_841.md](problem_841.md) |
| 442 | 802 | Find Eventual Safe States | Medium | Topological Sorting | Θ(V+E) | O(V+E) | [problem_802.md](problem_802.md) |
| 443 | 1448 | Count Good Nodes in Binary Tree | Medium | Depth-First Search | Θ(n) | O(h) | [problem_1448.md](problem_1448.md) |
| 444 | 1518 | Water Bottles | Easy | Mathematics and Number Theory | Θ(1) | O(1) | [problem_1518.md](problem_1518.md) |
| 445 | 1763 | Longest Nice Substring | Easy | Sliding Window | O(A·n) | O(A) | [problem_1763.md](problem_1763.md) |
| 446 | 1791 | Find Center of Star Graph | Easy | Graph Theory | Θ(1) | O(1) | [problem_1791.md](problem_1791.md) |
| 447 | 1854 | Maximum Population Year | Easy | Difference Array | Θ(p+Y) | O(Y) | [problem_1854.md](problem_1854.md) |
| 448 | 2181 | Merge Nodes in Between Zeros | Medium | Linked List Manipulation | Θ(n) | O(1) | [problem_2181.md](problem_2181.md) |
| 449 | 113 | Path Sum II | Medium | Backtracking | Θ(n+B) | O(h) | [problem_113.md](problem_113.md) |
| 450 | 140 | Word Break II | Hard | Backtracking | O(T+nL+B) | O(T+nL+n) | [problem_140.md](problem_140.md) |

## Batch 19 (451–475)

| Position | LeetCode ID | Problem Title | Difficulty | Primary Pattern | Time Complexity | Auxiliary Space | Solution |
|---:|---:|---|---|---|---|---|---|
| 451 | 1891 | Cutting Ribbons | Medium | — | — | — | — |
| 452 | 865 | Smallest Subtree with all the Deepest Nodes | Medium | Tree Dynamic Programming | Θ(n) | O(h) | [problem_865.md](problem_865.md) |
| 453 | 1778 | Shortest Path in a Hidden Grid | Medium | — | — | — | — |
| 454 | 341 | Flatten Nested List Iterator | Medium | Depth-First Search | O(1) constructor and O(M+Q) total for Q calls | O(D) | [problem_341.md](problem_341.md) |
| 455 | 784 | Letter Case Permutation | Medium | Backtracking | Θ(n·2^L) | O(n) | [problem_784.md](problem_784.md) |
| 456 | 896 | Monotonic Array | Easy | Arrays and Strings | O(n) worst case | O(1) | [problem_896.md](problem_896.md) |
| 457 | 905 | Sort Array By Parity | Easy | Two Pointers | Θ(n) | O(1) | [problem_905.md](problem_905.md) |
| 458 | 389 | Find the Difference | Easy | Bit Manipulation | Θ(n+1) | O(1) | [problem_389.md](problem_389.md) |
| 459 | 1047 | Remove All Adjacent Duplicates In String | Easy | Stack | Θ(n) | O(n) | [problem_1047.md](problem_1047.md) |
| 460 | 1373 | Maximum Sum BST in Binary Tree | Hard | Tree Dynamic Programming | Θ(n) | O(h) | [problem_1373.md](problem_1373.md) |
| 461 | 1552 | Magnetic Force Between Two Balls | Medium | Binary Search on Answer | O(n log(D+1)) | O(n) | [problem_1552.md](problem_1552.md) |
| 462 | 247 | Strobogrammatic Number II | Medium | — | — | — | — |
| 463 | 323 | Number of Connected Components in an Undirected Graph | Medium | — | — | — | — |
| 464 | 403 | Frog Jump | Hard | Dynamic Programming | O(n²) worst case | O(n²) | [problem_403.md](problem_403.md) |
| 465 | 257 | Binary Tree Paths | Easy | Backtracking | Θ(n+B) | O(h) | [problem_257.md](problem_257.md) |
| 466 | 572 | Subtree of Another Tree | Easy | KMP Algorithm | Θ(n+m) | O(m+h) | [problem_572.md](problem_572.md) |
| 467 | 983 | Minimum Cost For Tickets | Medium | Dynamic Programming | Θ(n) | O(1) relative to n | [problem_983.md](problem_983.md) |
| 468 | 933 | Number of Recent Calls | Easy | Sliding Window | O(W) construction, O(1) amortized per ping | O(W) | [problem_933.md](problem_933.md) |
| 469 | 377 | Combination Sum IV | Medium | Dynamic Programming | O(nT) worst case | O(T) | [problem_377.md](problem_377.md) |
| 470 | 541 | Reverse String II | Easy | Two Pointers | Θ(n) | O(n) | [problem_541.md](problem_541.md) |
| 471 | 1254 | Number of Closed Islands | Medium | Breadth-First Search | Θ(mn) | O(mn) | [problem_1254.md](problem_1254.md) |
| 472 | 2115 | Find All Possible Recipes from Given Supplies | Medium | Topological Sorting | O((R+I+S)·L) expected | O(R+I+S) | [problem_2115.md](problem_2115.md) |
| 473 | 2812 | Find the Safest Path in a Grid | Medium | Multi-source BFS | Θ(n²) | O(n²) | [problem_2812.md](problem_2812.md) |
| 474 | 310 | Minimum Height Trees | Medium | Topological Sorting | Θ(n) | O(n) | [problem_310.md](problem_310.md) |
| 475 | 853 | Car Fleet | Medium | Greedy Algorithms | Θ(n) for the fixed coordinate width | O(n) | [problem_853.md](problem_853.md) |

## Batch 20 (476–500)

| Position | LeetCode ID | Problem Title | Difficulty | Primary Pattern | Time Complexity | Auxiliary Space | Solution |
|---:|---:|---|---|---|---|---|---|
| 476 | 1834 | Single-Threaded CPU | Medium | Heap and Priority Queue | O(n log(n+1)) | O(n) | [problem_1834.md](problem_1834.md) |
| 477 | 309 | Best Time to Buy and Sell Stock with Cooldown | Medium | Dynamic Programming | Θ(n) | O(1) | [problem_309.md](problem_309.md) |
| 478 | 252 | Meeting Rooms | Easy | — | — | — | — |
| 479 | 490 | The Maze | Medium | — | — | — | — |
| 480 | 556 | Next Greater Element III | Medium | Two Pointers | Θ(d) | O(d) | [problem_556.md](problem_556.md) |
| 481 | 95 | Unique Binary Search Trees II | Medium | Combinatorics | Θ(n·Cₙ) | O(Cₙ) | [problem_95.md](problem_95.md) |
| 482 | 1443 | Minimum Time to Collect All Apples in a Tree | Medium | Tree Dynamic Programming | Θ(n) | O(n) | [problem_1443.md](problem_1443.md) |
| 483 | 953 | Verifying an Alien Dictionary | Easy | Arrays and Strings | O(T+A) | O(A) | [problem_953.md](problem_953.md) |
| 484 | 1235 | Maximum Profit in Job Scheduling | Hard | Dynamic Programming | O(n log(n+1)) | O(n) | [problem_1235.md](problem_1235.md) |
| 485 | 871 | Minimum Number of Refueling Stops | Hard | Greedy Algorithms | O(s log(s+1)) | O(s) | [problem_871.md](problem_871.md) |
| 486 | 1929 | Concatenation of Array | Easy | Arrays and Strings | Θ(n) | O(1) | [problem_1929.md](problem_1929.md) |
| 487 | 1424 | Diagonal Traverse II | Medium | Counting Sort | Θ(N) | O(D) | [problem_1424.md](problem_1424.md) |
| 488 | 325 | Maximum Size Subarray Sum Equals k | Medium | — | — | — | — |
| 489 | 1644 | Lowest Common Ancestor of a Binary Tree II | Medium | — | — | — | — |
| 490 | 2206 | Divide Array Into Equal Pairs | Easy | Bit Manipulation | Θ(n+U/64) | O(U/64) | [problem_2206.md](problem_2206.md) |
| 491 | 203 | Remove Linked List Elements | Easy | Linked List Manipulation | Θ(n) | O(1) | [problem_203.md](problem_203.md) |
| 492 | 365 | Water and Jug Problem | Medium | Mathematics and Number Theory | O(log(min(x,y)+1)) | O(1) | [problem_365.md](problem_365.md) |
| 493 | 722 | Remove Comments | Medium | Arrays and Strings | Θ(N+L) | O(B) | [problem_722.md](problem_722.md) |
| 494 | 794 | Valid Tic-Tac-Toe State | Medium | Bit Manipulation | Θ(1) | O(1) | [problem_794.md](problem_794.md) |
| 495 | 886 | Possible Bipartition | Medium | Breadth-First Search | Θ(n+m) | O(n+m) | [problem_886.md](problem_886.md) |
| 496 | 1306 | Jump Game III | Medium | Breadth-First Search | O(n) worst case | O(n) | [problem_1306.md](problem_1306.md) |
| 497 | 1971 | Find if Path Exists in Graph | Easy | Breadth-First Search | O(n+e) worst case | O(n+e) | [problem_1971.md](problem_1971.md) |
| 498 | 448 | Find All Numbers Disappeared in an Array | Easy | Arrays and Strings | Θ(n) | O(1) | [problem_448.md](problem_448.md) |
| 499 | 338 | Counting Bits | Easy | Dynamic Programming | Θ(n+1) | O(1) | [problem_338.md](problem_338.md) |
| 500 | 441 | Arranging Coins | Easy | Mathematics and Number Theory | Θ(1) | O(1) | [problem_441.md](problem_441.md) |
