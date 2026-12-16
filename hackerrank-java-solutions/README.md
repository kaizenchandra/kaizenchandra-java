# HackerRank Java Solutions

Interview preparation for the supplied Top 200 inventory. The guides build each solution from a baseline, explain the invariant or recurrence, and include a trace, proof, and tested Java code.

## Learning objectives

- Recognize data structure and algorithm patterns from the constraints.
- Explain how a baseline improves, prove the resulting algorithm, and account for time and memory.
- Practice tracing state transitions and testing numerical and structural edge cases.

## Java and local testing

The snippets use Java 8-compatible syntax and the HackerRank Java starter identified in each guide for the submission contract. Local validation compiled for Java 8 and Java 17, then ran on JDK 8, JDK 17 and JDK 21. Use the Java 8 tab when the guide specifies it, since Java tabs can expose different signatures. [HackerRank execution environment](https://support.hackerrank.com/articles/6693750503-Execution-Environment)

1. For a function-based guide, open the specified starter on HackerRank. Copy it to `Solution.java` and paste the class or method from section 10. For a complete program, use the code block as `Solution.java`. Guides with hidden node stubs describe their local fixture format and supplied fields.
2. Save the published sample input from the guide to `sample.in`. Compile and run from that directory.

   ```sh
   javac --release 17 Solution.java
   OUTPUT_PATH=sample.out java Solution < sample.in
   ```

3. Compare `sample.out` to the expected output. Read standard output for guides whose driver prints there.

Local validation used official Java drivers where available, the complete submission programs for stdin/stdout challenges, and temporary fixtures for hidden node stubs. Specification verification and local execution are tracked separately from HackerRank acceptance.

## Batch navigation

| Batch | Problems | Solutions |
|---|---:|---|
| 01 | 1–25 | [Batch 01](batch_01/) · 25 |
| 02 | 26–50 | [Batch 02](batch_02/) · 25 |
| 03 | 51–75 | [Batch 03](batch_03/) · 25 |
| 04 | 76–100 | Pending |
| 05 | 101–125 | Pending |
| 06 | 126–150 | Pending |
| 07 | 151–175 | Pending |
| 08 | 176–200 | Pending |

## Repository layout

```text
hackerrank-java-solutions/
├── README.md
├── PROGRESS.md
├── batch_01/
│   └── 25 problem guides
├── batch_02/
│   └── 25 problem guides
└── batch_03/
    └── 25 problem guides
```

The [execution ledger](PROGRESS.md) records completed work and the next problem.

## Algorithm category index

- **Stacks** — [Balanced Brackets](batch_01/hackerrank_balanced_brackets.md), [Largest Rectangle](batch_01/hackerrank_largest_rectangle.md), [Poisonous Plants](batch_02/hackerrank_poisonous_plants.md), [Queues: A Tale of Two Stacks](batch_02/hackerrank_queues_a_tale_of_two_stacks.md), [Min Max Riddle](batch_02/hackerrank_min_max_riddle.md)
- **Arrays** — [Minimum Swaps 2](batch_01/hackerrank_minimum_swaps_2.md), [New Year Chaos](batch_01/hackerrank_new_year_chaos.md), [Climbing the Leaderboard](batch_03/hackerrank_climbing_the_leaderboard.md), [2D Array - DS](batch_03/hackerrank_2d_array_ds.md), [Arrays: Left Rotation](batch_03/hackerrank_arrays_left_rotation.md), [Sales by Match](batch_03/hackerrank_sales_by_match.md)
- **Prefix sums** — [Sherlock and Array](batch_01/hackerrank_sherlock_and_array.md), [Array Manipulation](batch_01/hackerrank_array_manipulation.md), [Maximum Subarray Sum](batch_01/hackerrank_maximum_subarray_sum.md)
- **Trees** — [Tree : Top View](batch_01/hackerrank_tree_top_view.md), [Tree: Height of a Binary Tree](batch_02/hackerrank_tree_height_of_a_binary_tree.md), [Binary Search Tree : Lowest Common Ancestor](batch_02/hackerrank_binary_search_tree_lowest_common_ancestor.md), [Trees: Is This a Binary Search Tree?](batch_02/hackerrank_trees_is_this_a_binary_search_tree.md), [Swap Nodes [Algo]](batch_03/hackerrank_swap_nodes_algo.md), [Matrix](batch_03/hackerrank_matrix.md), [Tree: Huffman Decoding](batch_03/hackerrank_tree_huffman_decoding.md), [Balanced Forest](batch_03/hackerrank_balanced_forest.md)
- **Greedy** — [Equal Stacks](batch_01/hackerrank_equal_stacks.md), [Greedy Florist](batch_01/hackerrank_greedy_florist.md), [Mark and Toys](batch_02/hackerrank_mark_and_toys.md), [Candies](batch_02/hackerrank_candies.md), [Luck Balance](batch_02/hackerrank_luck_balance.md), [Jesse and Cookies](batch_02/hackerrank_jesse_and_cookies.md), [Making Candies](batch_03/hackerrank_making_candies.md), [Jumping on the Clouds](batch_03/hackerrank_jumping_on_the_clouds.md)
- **Strings** — [Game of Thrones - I](batch_01/hackerrank_game_of_thrones_i.md), [Strings: Making Anagrams](batch_01/hackerrank_strings_making_anagrams.md), [Sherlock and the Valid String](batch_01/hackerrank_sherlock_and_the_valid_string.md), [Two Strings](batch_03/hackerrank_two_strings.md), [Repeated String](batch_03/hackerrank_repeated_string.md), [Alternating Characters](batch_03/hackerrank_alternating_characters.md), [Special String Again](batch_03/hackerrank_special_string_again.md)
- **Bit manipulation** — [Flipping bits](batch_01/hackerrank_flipping_bits.md)
- **Hashing** — [Hash Tables: Ransom Note](batch_01/hackerrank_hash_tables_ransom_note.md), [Sherlock and Anagrams](batch_01/hackerrank_sherlock_and_anagrams.md), [Count Triplets](batch_01/hackerrank_count_triplets.md), [Frequency Queries](batch_01/hackerrank_frequency_queries.md), [Hash Tables: Ice Cream Parlor](batch_01/hackerrank_hash_tables_ice_cream_parlor.md), [Pairs](batch_01/hackerrank_pairs.md)
- **Dynamic programming** — [Common Child](batch_01/hackerrank_common_child.md), [Max Array Sum](batch_01/hackerrank_max_array_sum.md), [Abbreviation](batch_02/hackerrank_abbreviation.md), [Recursion: Davis' Staircase](batch_02/hackerrank_recursion_davis_staircase.md), [The Coin Change Problem](batch_03/hackerrank_the_coin_change_problem.md), [Decibinary Numbers](batch_03/hackerrank_decibinary_numbers.md)
- **Sorting and scanning** — [Triple sum](batch_01/hackerrank_triple_sum.md), [Max Min](batch_01/hackerrank_max_min.md)
- **Binary search** — [Minimum Time Required](batch_01/hackerrank_minimum_time_required.md)
- **Graphs** — [Castle on the Grid](batch_02/hackerrank_castle_on_the_grid.md), [Roads and Libraries](batch_02/hackerrank_roads_and_libraries.md), [Find the nearest clone](batch_02/hackerrank_find_the_nearest_clone.md), [BFS: Shortest Reach in a Graph](batch_02/hackerrank_bfs_shortest_reach_in_a_graph.md), [DFS: Connected Cell in a Grid](batch_02/hackerrank_dfs_connected_cell_in_a_grid.md), [Friend Circle Queries](batch_03/hackerrank_friend_circle_queries.md)
- **Sliding window** — [Fraudulent Activity Notifications](batch_02/hackerrank_fraudulent_activity_notifications.md)
- **Sorting** — [Merge Sort: Counting Inversions](batch_02/hackerrank_merge_sort_counting_inversions.md), [Minimum Absolute Difference in an Array](batch_02/hackerrank_minimum_absolute_difference_in_an_array.md), [Sorting: Bubble Sort](batch_03/hackerrank_sorting_bubble_sort.md), [Sorting: Comparator](batch_03/hackerrank_sorting_comparator.md)
- **Linked lists** — [Find Merge Point of Two Lists](batch_02/hackerrank_find_merge_point_of_two_lists.md), [Linked Lists: Detect a Cycle](batch_02/hackerrank_linked_lists_detect_a_cycle.md), [Reverse a doubly linked list](batch_02/hackerrank_reverse_a_doubly_linked_list.md), [Insert a node at a specific position in a linked list](batch_03/hackerrank_insert_a_node_at_a_specific_position_in_a_linked_list.md), [Inserting a Node Into a Sorted Doubly Linked List](batch_03/hackerrank_inserting_a_node_into_a_sorted_doubly_linked_list.md), [Merge two sorted linked lists](batch_03/hackerrank_merge_two_sorted_linked_lists.md)
- **Backtracking** — [Crossword Puzzle](batch_02/hackerrank_crossword_puzzle.md)
- **Heaps** — [Find the Running Median](batch_02/hackerrank_find_the_running_median.md)
- **Mathematics** — [Recursive Digit Sum](batch_03/hackerrank_recursive_digit_sum.md), [Time Complexity: Primality](batch_03/hackerrank_time_complexity_primality.md)
- **Tries** — [Maximum Xor](batch_03/hackerrank_maximum_xor.md)

## Completed problem inventory

| No. | Problem | Algorithm | Time | Space | Solution | Status |
|---:|---|---|---|---|---|---|
| 1 | Balanced Brackets | Stack matching | O(n) | O(n) | [Solution](batch_01/hackerrank_balanced_brackets.md) | VERIFIED · COMPILED · TESTED · DIFFERENTIAL_TESTED |
| 2 | Minimum Swaps 2 | Permutation cycles | O(n) | O(n) | [Solution](batch_01/hackerrank_minimum_swaps_2.md) | VERIFIED · COMPILED · TESTED · DIFFERENTIAL_TESTED |
| 3 | Sherlock and Array | Rolling prefix and suffix sums | O(n) | O(1) | [Solution](batch_01/hackerrank_sherlock_and_array.md) | PARTIAL · COMPILED · TESTED · DIFFERENTIAL_TESTED |
| 4 | Tree : Top View | Breadth-first search by column | O(n) expected | O(n) | [Solution](batch_01/hackerrank_tree_top_view.md) | VERIFIED · COMPILED · TESTED · DIFFERENTIAL_TESTED |
| 5 | Equal Stacks | Remove from the tallest stack | O(N) | O(1) | [Solution](batch_01/hackerrank_equal_stacks.md) | VERIFIED · COMPILED · TESTED · DIFFERENTIAL_TESTED |
| 6 | Game of Thrones - I | Frequency parity | O(n) | O(1) | [Solution](batch_01/hackerrank_game_of_thrones_i.md) | VERIFIED · COMPILED · TESTED · DIFFERENTIAL_TESTED |
| 7 | Flipping bits | XOR with a fixed-width mask | O(1) | O(1) | [Solution](batch_01/hackerrank_flipping_bits.md) | VERIFIED · COMPILED · TESTED · DIFFERENTIAL_TESTED |
| 8 | New Year Chaos | Reverse simulation | O(n) | O(n) | [Solution](batch_01/hackerrank_new_year_chaos.md) | VERIFIED · COMPILED · TESTED · DIFFERENTIAL_TESTED |
| 9 | Array Manipulation | Difference array | O(n + m) | O(n) | [Solution](batch_01/hackerrank_array_manipulation.md) | VERIFIED · COMPILED · TESTED · DIFFERENTIAL_TESTED |
| 10 | Hash Tables: Ransom Note | Multiset containment | O(L) expected | O(u) | [Solution](batch_01/hackerrank_hash_tables_ransom_note.md) | PARTIAL · COMPILED · TESTED · DIFFERENTIAL_TESTED |
| 11 | Sherlock and Anagrams | Frequency signatures | O(σn²) expected | O(σn) | [Solution](batch_01/hackerrank_sherlock_and_anagrams.md) | VERIFIED · COMPILED · TESTED · DIFFERENTIAL_TESTED |
| 12 | Count Triplets | Pending subsequence counts | O(n) expected | O(n) | [Solution](batch_01/hackerrank_count_triplets.md) | VERIFIED · COMPILED · TESTED · DIFFERENTIAL_TESTED |
| 13 | Frequency Queries | Frequency-of-frequency index | O(q) expected | O(q) | [Solution](batch_01/hackerrank_frequency_queries.md) | VERIFIED · COMPILED · TESTED · DIFFERENTIAL_TESTED |
| 14 | Strings: Making Anagrams | Frequency difference | O(n + m) | O(1) | [Solution](batch_01/hackerrank_strings_making_anagrams.md) | VERIFIED · COMPILED · TESTED · DIFFERENTIAL_TESTED |
| 15 | Sherlock and the Valid String | Frequency classes | O(n) | O(1) | [Solution](batch_01/hackerrank_sherlock_and_the_valid_string.md) | VERIFIED · COMPILED · TESTED · DIFFERENTIAL_TESTED |
| 16 | Common Child | Longest common subsequence | O(nm) | O(min(n,m)) | [Solution](batch_01/hackerrank_common_child.md) | VERIFIED · COMPILED · TESTED · DIFFERENTIAL_TESTED |
| 17 | Triple sum | Sorted deduplication and monotone pointers | O(a log a + b log b + c log c) | O(a + b + c) | [Solution](batch_01/hackerrank_triple_sum.md) | VERIFIED · COMPILED · TESTED · DIFFERENTIAL_TESTED |
| 18 | Maximum Subarray Sum | Ordered prefix residues | O(n log n) | O(n) | [Solution](batch_01/hackerrank_maximum_subarray_sum.md) | VERIFIED · COMPILED · TESTED · DIFFERENTIAL_TESTED |
| 19 | Max Array Sum | Take-or-skip recurrence | O(n) | O(1) | [Solution](batch_01/hackerrank_max_array_sum.md) | VERIFIED · COMPILED · TESTED · DIFFERENTIAL_TESTED |
| 20 | Hash Tables: Ice Cream Parlor | One-pass complement lookup | O(n) expected | O(n) | [Solution](batch_01/hackerrank_hash_tables_ice_cream_parlor.md) | VERIFIED · COMPILED · TESTED · DIFFERENTIAL_TESTED |
| 21 | Pairs | Difference-pair lookup | O(n) expected | O(n) | [Solution](batch_01/hackerrank_pairs.md) | VERIFIED · COMPILED · TESTED · DIFFERENTIAL_TESTED |
| 22 | Minimum Time Required | Binary search on the answer | O(n log U) | O(1) | [Solution](batch_01/hackerrank_minimum_time_required.md) | VERIFIED · COMPILED · TESTED · DIFFERENTIAL_TESTED |
| 23 | Greedy Florist | Rearrangement by price and multiplier | O(n log n) | O(n) | [Solution](batch_01/hackerrank_greedy_florist.md) | VERIFIED · COMPILED · TESTED · DIFFERENTIAL_TESTED |
| 24 | Max Min | Fixed-size window after sorting | O(n log n) | O(n) | [Solution](batch_01/hackerrank_max_min.md) | VERIFIED · COMPILED · TESTED · DIFFERENTIAL_TESTED |
| 25 | Largest Rectangle | Monotone stack | O(n) | O(n) | [Solution](batch_01/hackerrank_largest_rectangle.md) | VERIFIED · COMPILED · TESTED · DIFFERENTIAL_TESTED |
| 26 | Poisonous Plants | Monotone stack with death days | O(n) | O(n) | [Solution](batch_02/hackerrank_poisonous_plants.md) | VERIFIED · COMPILED · TESTED · DIFFERENTIAL_TESTED |
| 27 | Castle on the Grid | BFS with one scan per segment | O(n²) | O(n²) | [Solution](batch_02/hackerrank_castle_on_the_grid.md) | VERIFIED · COMPILED · TESTED · DIFFERENTIAL_TESTED |
| 28 | Fraudulent Activity Notifications | Bounded histogram median | O(n + (n − d)U) | O(U) | [Solution](batch_02/hackerrank_fraudulent_activity_notifications.md) | VERIFIED · COMPILED · TESTED · DIFFERENTIAL_TESTED |
| 29 | Merge Sort: Counting Inversions | Merge-sort inversion counting | O(n log n) | O(n) | [Solution](batch_02/hackerrank_merge_sort_counting_inversions.md) | VERIFIED · COMPILED · TESTED · DIFFERENTIAL_TESTED |
| 30 | Mark and Toys | Cheapest-first purchasing | O(n log n) | O(n) | [Solution](batch_02/hackerrank_mark_and_toys.md) | VERIFIED · COMPILED · TESTED · DIFFERENTIAL_TESTED |
| 31 | Abbreviation | Prefix reachability | O(nm) | O(m) | [Solution](batch_02/hackerrank_abbreviation.md) | VERIFIED · COMPILED · TESTED · DIFFERENTIAL_TESTED |
| 32 | Candies | Rising and falling run lengths | O(n) | O(1) | [Solution](batch_02/hackerrank_candies.md) | VERIFIED · COMPILED · TESTED · DIFFERENTIAL_TESTED |
| 33 | Queues: A Tale of Two Stacks | Queue via two stacks | O(q) amortized total | O(q) | [Solution](batch_02/hackerrank_queues_a_tale_of_two_stacks.md) | VERIFIED · COMPILED · TESTED · DIFFERENTIAL_TESTED |
| 34 | Min Max Riddle | Monotone spans by minimum | O(n) | O(n) | [Solution](batch_02/hackerrank_min_max_riddle.md) | VERIFIED · COMPILED · TESTED · DIFFERENTIAL_TESTED |
| 35 | Roads and Libraries | Connected components via disjoint-set union | O(n + m α(n)) | O(n) | [Solution](batch_02/hackerrank_roads_and_libraries.md) | VERIFIED · COMPILED · TESTED · DIFFERENTIAL_TESTED |
| 36 | Find the nearest clone | Multi-source BFS with owner labels | O(n + m) | O(n + m) | [Solution](batch_02/hackerrank_find_the_nearest_clone.md) | VERIFIED · COMPILED · TESTED · DIFFERENTIAL_TESTED |
| 37 | BFS: Shortest Reach in a Graph | Breadth-first shortest paths | O(n + m) | O(n + m) | [Solution](batch_02/hackerrank_bfs_shortest_reach_in_a_graph.md) | VERIFIED · COMPILED · TESTED · DIFFERENTIAL_TESTED |
| 38 | DFS: Connected Cell in a Grid | Iterative flood fill | O(nm) | O(nm) | [Solution](batch_02/hackerrank_dfs_connected_cell_in_a_grid.md) | VERIFIED · COMPILED · TESTED · DIFFERENTIAL_TESTED |
| 39 | Tree: Height of a Binary Tree | Postorder height recurrence | O(n) | O(h + 1) | [Solution](batch_02/hackerrank_tree_height_of_a_binary_tree.md) | VERIFIED · COMPILED · TESTED · DIFFERENTIAL_TESTED |
| 40 | Binary Search Tree : Lowest Common Ancestor | BST split-point search | O(h + 1) | O(1) | [Solution](batch_02/hackerrank_binary_search_tree_lowest_common_ancestor.md) | VERIFIED · COMPILED · TESTED · DIFFERENTIAL_TESTED |
| 41 | Trees: Is This a Binary Search Tree? | Strictly increasing inorder traversal | O(n) | O(h + 1) | [Solution](batch_02/hackerrank_trees_is_this_a_binary_search_tree.md) | VERIFIED · COMPILED · TESTED · DIFFERENTIAL_TESTED |
| 42 | Find Merge Point of Two Lists | Two-pointer head switching | O(n + m) | O(1) | [Solution](batch_02/hackerrank_find_merge_point_of_two_lists.md) | VERIFIED · COMPILED · TESTED · DIFFERENTIAL_TESTED |
| 43 | Linked Lists: Detect a Cycle | Floyd slow and fast pointers | O(n) | O(1) | [Solution](batch_02/hackerrank_linked_lists_detect_a_cycle.md) | VERIFIED · COMPILED · TESTED · DIFFERENTIAL_TESTED |
| 44 | Reverse a doubly linked list | In-place link reversal | O(n) | O(1) | [Solution](batch_02/hackerrank_reverse_a_doubly_linked_list.md) | VERIFIED · COMPILED · TESTED · DIFFERENTIAL_TESTED |
| 45 | Recursion: Davis' Staircase | Memoized composition counting | O(n) | O(n) | [Solution](batch_02/hackerrank_recursion_davis_staircase.md) | VERIFIED · COMPILED · TESTED · DIFFERENTIAL_TESTED |
| 46 | Crossword Puzzle | Slot constraint search | O(RC + w! · w²L) upper bound | O(RC + wL + w) | [Solution](batch_02/hackerrank_crossword_puzzle.md) | VERIFIED · COMPILED · TESTED · DIFFERENTIAL_TESTED |
| 47 | Minimum Absolute Difference in an Array | Adjacent-pair scan | O(n log n) | O(n) | [Solution](batch_02/hackerrank_minimum_absolute_difference_in_an_array.md) | VERIFIED · COMPILED · TESTED · DIFFERENTIAL_TESTED |
| 48 | Luck Balance | Pick largest important losses | O(n + m log(m + 1)) | O(n) | [Solution](batch_02/hackerrank_luck_balance.md) | VERIFIED · COMPILED · TESTED · DIFFERENTIAL_TESTED |
| 49 | Jesse and Cookies | Two sorted streams of cookie minima | O(n + U) | O(n + U) | [Solution](batch_02/hackerrank_jesse_and_cookies.md) | VERIFIED · COMPILED · TESTED · DIFFERENTIAL_TESTED |
| 50 | Find the Running Median | Two-heap running median | O(n log(n + 1)) | O(n) | [Solution](batch_02/hackerrank_find_the_running_median.md) | VERIFIED · COMPILED · TESTED · DIFFERENTIAL_TESTED |
| 51 | Climbing the Leaderboard | Monotone sweep | O(n + m) | O(n) | [Solution](batch_03/hackerrank_climbing_the_leaderboard.md) | VERIFIED · COMPILED · TESTED · DIFFERENTIAL_TESTED |
| 52 | Making Candies | Event-driven investment and production | O(√n) upper bound | O(1) | [Solution](batch_03/hackerrank_making_candies.md) | VERIFIED · COMPILED · TESTED · DIFFERENTIAL_TESTED |
| 53 | The Coin Change Problem | Unbounded knapsack counting | O(mn) | O(n) | [Solution](batch_03/hackerrank_the_coin_change_problem.md) | VERIFIED · COMPILED · TESTED · DIFFERENTIAL_TESTED |
| 54 | 2D Array - DS | Fixed stencil scan | O(RC) | O(1) | [Solution](batch_03/hackerrank_2d_array_ds.md) | VERIFIED · COMPILED · TESTED · DIFFERENTIAL_TESTED |
| 55 | Arrays: Left Rotation | Rotation as a split | O(n) | O(1) excluding output | [Solution](batch_03/hackerrank_arrays_left_rotation.md) | VERIFIED · COMPILED · TESTED · DIFFERENTIAL_TESTED |
| 56 | Two Strings | Alphabet intersection | O(n + m) | O(1) | [Solution](batch_03/hackerrank_two_strings.md) | VERIFIED · COMPILED · TESTED · DIFFERENTIAL_TESTED |
| 57 | Repeated String | Period decomposition | O(L) | O(1) | [Solution](batch_03/hackerrank_repeated_string.md) | VERIFIED · COMPILED · TESTED · DIFFERENTIAL_TESTED |
| 58 | Jumping on the Clouds | Farthest safe jump | O(n) | O(1) | [Solution](batch_03/hackerrank_jumping_on_the_clouds.md) | VERIFIED · COMPILED · TESTED · DIFFERENTIAL_TESTED |
| 59 | Sales by Match | Parity per color | O(n) | O(1) | [Solution](batch_03/hackerrank_sales_by_match.md) | VERIFIED · COMPILED · TESTED · DIFFERENTIAL_TESTED |
| 60 | Sorting: Bubble Sort | Bubble-sort pass invariant | O(n²) | O(n) | [Solution](batch_03/hackerrank_sorting_bubble_sort.md) | VERIFIED · COMPILED · TESTED · DIFFERENTIAL_TESTED |
| 61 | Sorting: Comparator | Two-key comparator | O(n L log n) worst case | O(1) comparator, O(n) sort workspace | [Solution](batch_03/hackerrank_sorting_comparator.md) | VERIFIED · COMPILED · TESTED · DIFFERENTIAL_TESTED |
| 62 | Alternating Characters | Count equal adjacent pairs | O(n) | O(1) | [Solution](batch_03/hackerrank_alternating_characters.md) | VERIFIED · COMPILED · TESTED · DIFFERENTIAL_TESTED |
| 63 | Special String Again | Run-length counting | O(n) | O(1) | [Solution](batch_03/hackerrank_special_string_again.md) | VERIFIED · COMPILED · TESTED · DIFFERENTIAL_TESTED |
| 64 | Swap Nodes [Algo] | Depth-parity flips and inorder traversal | O(nt) | O(n) excluding output | [Solution](batch_03/hackerrank_swap_nodes_algo.md) | VERIFIED · COMPILED · TESTED · DIFFERENTIAL_TESTED |
| 65 | Decibinary Numbers | Weighted digit counts and unranking | O(DV + q(log V + 10D)) | O(DV) | [Solution](batch_03/hackerrank_decibinary_numbers.md) | VERIFIED · COMPILED · TESTED · DIFFERENTIAL_TESTED |
| 66 | Matrix | Two-state tree dynamic programming | O(n) | O(n) | [Solution](batch_03/hackerrank_matrix.md) | PARTIAL · COMPILED · TESTED · DIFFERENTIAL_TESTED |
| 67 | Tree: Huffman Decoding | Prefix-free tree traversal | O(B + M) | O(M) for buffered output | [Solution](batch_03/hackerrank_tree_huffman_decoding.md) | VERIFIED · COMPILED · TESTED · DIFFERENTIAL_TESTED |
| 68 | Balanced Forest | Subtree sums with disjoint and ancestor lookups | O(n) expected | O(n) | [Solution](batch_03/hackerrank_balanced_forest.md) | PARTIAL · COMPILED · TESTED · DIFFERENTIAL_TESTED |
| 69 | Insert a node at a specific position in a linked list | Predecessor splice | O(position + 1) | O(1) | [Solution](batch_03/hackerrank_insert_a_node_at_a_specific_position_in_a_linked_list.md) | VERIFIED · COMPILED · TESTED · DIFFERENTIAL_TESTED |
| 70 | Inserting a Node Into a Sorted Doubly Linked List | Ordered doubly linked splice | O(n) | O(1) | [Solution](batch_03/hackerrank_inserting_a_node_into_a_sorted_doubly_linked_list.md) | VERIFIED · COMPILED · TESTED · DIFFERENTIAL_TESTED |
| 71 | Recursive Digit Sum | Digital root modulo nine | O(L) | O(1) | [Solution](batch_03/hackerrank_recursive_digit_sum.md) | VERIFIED · COMPILED · TESTED · DIFFERENTIAL_TESTED |
| 72 | Time Complexity: Primality | Square-root trial division | O(√n) | O(1) | [Solution](batch_03/hackerrank_time_complexity_primality.md) | VERIFIED · COMPILED · TESTED · DIFFERENTIAL_TESTED |
| 73 | Friend Circle Queries | Online disjoint-set union | O(q α(q)) expected | O(q) | [Solution](batch_03/hackerrank_friend_circle_queries.md) | VERIFIED · COMPILED · TESTED · DIFFERENTIAL_TESTED |
| 74 | Maximum Xor | Greedy bitwise maximum XOR | O(B(n + m)) | O(Bn) | [Solution](batch_03/hackerrank_maximum_xor.md) | VERIFIED · COMPILED · TESTED · DIFFERENTIAL_TESTED |
| 75 | Merge two sorted linked lists | Two-pointer stable merge | O(n + m) | O(1) | [Solution](batch_03/hackerrank_merge_two_sorted_linked_lists.md) | VERIFIED · COMPILED · TESTED · DIFFERENTIAL_TESTED |

## Pending inventory

These titles come from the supplied list. Each title and URL will be checked when its batch is processed.

<details>
<summary>Batch 04 · Problems 76–100</summary>

| No. | Supplied title |
|---:|---|
| 76 | Sparse Arrays |
| 77 | Lonely Integer |
| 78 | Counting Sort 1 |
| 79 | Counting Valleys |
| 80 | Pangrams |
| 81 | Permuting Two Arrays |
| 82 | Subarray Division 2 |
| 83 | Migratory Birds |
| 84 | Maximum Perimeter Triangle |
| 85 | Picking Numbers |
| 86 | Separate the Numbers |
| 87 | Closest Numbers |
| 88 | Caesar Cipher |
| 89 | Strong Password |
| 90 | Dynamic Array |
| 91 | Missing Numbers |
| 92 | The Full Counting Sort |
| 93 | Grid Challenge |
| 94 | Sansa and XOR |
| 95 | Forming a Magic Square |
| 96 | Sum vs XOR |
| 97 | Counter game |
| 98 | The Bomberman Game |
| 99 | Goodland Electricity |
| 100 | Reverse a linked list |

</details>

<details>
<summary>Batch 05 · Problems 101–125</summary>

| No. | Supplied title |
|---:|---|
| 101 | Waiter |
| 102 | Stock Maximize |
| 103 | Simple Text Editor |
| 104 | Two Characters |
| 105 | The Maximum Subarray |
| 106 | Chief Hopper |
| 107 | Lego Blocks |
| 108 | Weighted Uniform Strings |
| 109 | Permutation game |
| 110 | QHEAP1 |
| 111 | Hackerland Radio Transmitters |
| 112 | Queries with Fixed Length |
| 113 | Highest Value Palindrome |
| 114 | Lily's Homework |
| 115 | Tree: Postorder Traversal |
| 116 | Tree: Preorder Traversal |
| 117 | Prim's (MST) : Special Subtree |
| 118 | Bead Ornaments |
| 119 | Floyd : City of Blinding Lights |
| 120 | No Prefix Set |
| 121 | Merging Communities |
| 122 | Contacts |
| 123 | Journey to the Moon |
| 124 | Gena Playing Hanoi |
| 125 | Cube Summation |

</details>

<details>
<summary>Batch 06 · Problems 126–150</summary>

| No. | Supplied title |
|---:|---|
| 126 | Jack goes to Rapture |
| 127 | Minimum Loss |
| 128 | Short Palindrome |
| 129 | Divisible Sum Pairs |
| 130 | Mars Exploration |
| 131 | Gaming Array 1 |
| 132 | Misère Nim |
| 133 | Tower Breakers |
| 134 | Non-Divisible Subset |
| 135 | Queen's Attack II |
| 136 | Bigger is Greater |
| 137 | Flatland Space Stations |
| 138 | Absolute Permutation |
| 139 | Larry's Array |
| 140 | Almost Sorted |
| 141 | Matrix Layer Rotation |
| 142 | 3D Surface Area |
| 143 | Organizing Containers of Balls |
| 144 | Encryption |
| 145 | The Grid Search |
| 146 | Gridland Metro |
| 147 | Equal |
| 148 | Sherlock and Cost |
| 149 | Construct the Array |
| 150 | Sam and substrings |

</details>

<details>
<summary>Batch 07 · Problems 151–175</summary>

| No. | Supplied title |
|---:|---|
| 151 | Super Reduced String |
| 152 |  in a String! |
| 153 | Beautiful Pairs |
| 154 | Sherlock and The Beast |
| 155 | Priyanka and Toys |
| 156 | Largest Permutation |
| 157 | Xor-sequence |
| 158 | AND Product |
| 159 | Maximum Element |
| 160 | Game of Two Stacks |
| 161 | Dijkstra: Shortest Reach 2 |
| 162 | Even Tree |
| 163 | Snakes and Ladders: The Quickest Way Up |
| 164 | Subset Component |
| 165 | Synchronous Shopping |
| 166 | Minimum Average Waiting Time |
| 167 | Password Cracker |
| 168 | The Power Sum |
| 169 | Fibonacci Modified |
| 170 | Prime XOR |
| 171 | Kingdom Division |
| 172 | KnightL on a Chessboard |
| 173 | AND xor OR |
| 174 | Maximizing XOR |
| 175 | The Great XOR |

</details>

<details>
<summary>Batch 08 · Problems 176–200</summary>

| No. | Supplied title |
|---:|---|
| 176 | Palindrome Index |
| 177 | Anagram |
| 178 | Bear and Steady Gene |
| 179 | String Construction |
| 180 | Gemstones |
| 181 | Funny String |
| 182 | The Love-Letter Mystery |
| 183 | Equalize the Array |
| 184 | Cut the sticks |
| 185 | ACM ICPC Team |
| 186 | Ema's Supercomputer |
| 187 | Truck Tour |
| 188 | Down to Zero II |
| 189 | Components in a graph |
| 190 | Count Luck |
| 191 | The Indian Job |
| 192 | Red John is Back |
| 193 | Mandragora Forest |
| 194 | Xor and Sum |
| 195 | Knapsack |
| 196 | The Longest Increasing Subsequence |
| 197 | The Longest Common Subsequence |
| 198 | Jim and the Orders |
| 199 | Cloudy Day |
| 200 | Minimum Penalty Path |

</details>
