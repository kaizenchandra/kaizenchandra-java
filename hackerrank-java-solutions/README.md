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
| 04 | 76–100 | [Batch 04](batch_04/) · 25 |
| 05 | 101–125 | [Batch 05](batch_05/) · 25 |
| 06 | 126–150 | [Batch 06](batch_06/) · 25 |
| 07 | 151–175 | [Batch 07](batch_07/) · 25 |
| 08 | 176–200 | [Batch 08](batch_08/) · 25 |

## Repository layout

```text
hackerrank-java-solutions/
├── README.md
├── PROGRESS.md
├── batch_01/
│   └── 25 problem guides
├── batch_02/
│   └── 25 problem guides
├── batch_03/
│   └── 25 problem guides
├── batch_04/
│   └── 25 problem guides
├── batch_05/
│   └── 25 problem guides
├── batch_06/
│   └── 25 problem guides
├── batch_07/
│   └── 25 problem guides
└── batch_08/
    └── 25 problem guides
```

The [execution ledger](PROGRESS.md) records completed work and the next problem.

## Algorithm category index

- **Stacks** — [Balanced Brackets](batch_01/hackerrank_balanced_brackets.md), [Largest Rectangle](batch_01/hackerrank_largest_rectangle.md), [Poisonous Plants](batch_02/hackerrank_poisonous_plants.md), [Queues: A Tale of Two Stacks](batch_02/hackerrank_queues_a_tale_of_two_stacks.md), [Min Max Riddle](batch_02/hackerrank_min_max_riddle.md), [Simple Text Editor](batch_05/hackerrank_simple_text_editor.md), [Queries with Fixed Length](batch_05/hackerrank_queries_with_fixed_length.md), [Super Reduced String](batch_07/hackerrank_super_reduced_string.md), [Maximum Element](batch_07/hackerrank_maximum_element.md), [AND xor OR](batch_07/hackerrank_and_xor_or.md)
- **Arrays** — [Minimum Swaps 2](batch_01/hackerrank_minimum_swaps_2.md), [New Year Chaos](batch_01/hackerrank_new_year_chaos.md), [Climbing the Leaderboard](batch_03/hackerrank_climbing_the_leaderboard.md), [2D Array - DS](batch_03/hackerrank_2d_array_ds.md), [Arrays: Left Rotation](batch_03/hackerrank_arrays_left_rotation.md), [Sales by Match](batch_03/hackerrank_sales_by_match.md), [Counting Sort 1](batch_04/hackerrank_counting_sort_1.md), [Migratory Birds](batch_04/hackerrank_migratory_birds.md), [Picking Numbers](batch_04/hackerrank_picking_numbers.md), [Missing Numbers](batch_04/hackerrank_missing_numbers.md), [Gaming Array 1](batch_06/hackerrank_gaming_array_1.md), [Flatland Space Stations](batch_06/hackerrank_flatland_space_stations.md), [Almost Sorted](batch_06/hackerrank_almost_sorted.md), [Matrix Layer Rotation](batch_06/hackerrank_matrix_layer_rotation.md), [Organizing Containers of Balls](batch_06/hackerrank_organizing_containers_of_balls.md)
- **Prefix sums** — [Sherlock and Array](batch_01/hackerrank_sherlock_and_array.md), [Array Manipulation](batch_01/hackerrank_array_manipulation.md), [Maximum Subarray Sum](batch_01/hackerrank_maximum_subarray_sum.md)
- **Trees** — [Tree : Top View](batch_01/hackerrank_tree_top_view.md), [Tree: Height of a Binary Tree](batch_02/hackerrank_tree_height_of_a_binary_tree.md), [Binary Search Tree : Lowest Common Ancestor](batch_02/hackerrank_binary_search_tree_lowest_common_ancestor.md), [Trees: Is This a Binary Search Tree?](batch_02/hackerrank_trees_is_this_a_binary_search_tree.md), [Swap Nodes [Algo]](batch_03/hackerrank_swap_nodes_algo.md), [Matrix](batch_03/hackerrank_matrix.md), [Tree: Huffman Decoding](batch_03/hackerrank_tree_huffman_decoding.md), [Balanced Forest](batch_03/hackerrank_balanced_forest.md), [Tree: Postorder Traversal](batch_05/hackerrank_tree_postorder_traversal.md), [Tree: Preorder Traversal](batch_05/hackerrank_tree_preorder_traversal.md), [Even Tree](batch_07/hackerrank_even_tree.md), [Kingdom Division](batch_07/hackerrank_kingdom_division.md)
- **Greedy** — [Equal Stacks](batch_01/hackerrank_equal_stacks.md), [Greedy Florist](batch_01/hackerrank_greedy_florist.md), [Mark and Toys](batch_02/hackerrank_mark_and_toys.md), [Candies](batch_02/hackerrank_candies.md), [Luck Balance](batch_02/hackerrank_luck_balance.md), [Jesse and Cookies](batch_02/hackerrank_jesse_and_cookies.md), [Making Candies](batch_03/hackerrank_making_candies.md), [Jumping on the Clouds](batch_03/hackerrank_jumping_on_the_clouds.md), [Permuting Two Arrays](batch_04/hackerrank_permuting_two_arrays.md), [Maximum Perimeter Triangle](batch_04/hackerrank_maximum_perimeter_triangle.md), [Goodland Electricity](batch_04/hackerrank_goodland_electricity.md), [Stock Maximize](batch_05/hackerrank_stock_maximize.md), [Chief Hopper](batch_05/hackerrank_chief_hopper.md), [Hackerland Radio Transmitters](batch_05/hackerrank_hackerland_radio_transmitters.md), [Highest Value Palindrome](batch_05/hackerrank_highest_value_palindrome.md), [Non-Divisible Subset](batch_06/hackerrank_non_divisible_subset.md), [Queen's Attack II](batch_06/hackerrank_queens_attack_ii.md), [Absolute Permutation](batch_06/hackerrank_absolute_permutation.md), [Equal](batch_06/hackerrank_equal.md), [Priyanka and Toys](batch_07/hackerrank_priyanka_and_toys.md), [Largest Permutation](batch_07/hackerrank_largest_permutation.md), [Game of Two Stacks](batch_07/hackerrank_game_of_two_stacks.md), [Truck Tour](batch_08/hackerrank_truck_tour.md), [Mandragora Forest](batch_08/hackerrank_mandragora_forest.md)
- **Strings** — [Game of Thrones - I](batch_01/hackerrank_game_of_thrones_i.md), [Strings: Making Anagrams](batch_01/hackerrank_strings_making_anagrams.md), [Sherlock and the Valid String](batch_01/hackerrank_sherlock_and_the_valid_string.md), [Two Strings](batch_03/hackerrank_two_strings.md), [Repeated String](batch_03/hackerrank_repeated_string.md), [Alternating Characters](batch_03/hackerrank_alternating_characters.md), [Special String Again](batch_03/hackerrank_special_string_again.md), [Pangrams](batch_04/hackerrank_pangrams.md), [Separate the Numbers](batch_04/hackerrank_separate_the_numbers.md), [Caesar Cipher](batch_04/hackerrank_caesar_cipher.md), [Strong Password](batch_04/hackerrank_strong_password.md), [Two Characters](batch_05/hackerrank_two_characters.md), [Weighted Uniform Strings](batch_05/hackerrank_weighted_uniform_strings.md), [Mars Exploration](batch_06/hackerrank_mars_exploration.md), [Bigger is Greater](batch_06/hackerrank_bigger_is_greater.md), [Encryption](batch_06/hackerrank_encryption.md), [The Grid Search](batch_06/hackerrank_the_grid_search.md), [HackerRank in a String!](batch_07/hackerrank_hackerrank_in_a_string.md), [Palindrome Index](batch_08/hackerrank_palindrome_index.md), [String Construction](batch_08/hackerrank_string_construction.md), [Funny String](batch_08/hackerrank_funny_string.md), [The Love-Letter Mystery](batch_08/hackerrank_the_love_letter_mystery.md)
- **Bit manipulation** — [Flipping bits](batch_01/hackerrank_flipping_bits.md), [Lonely Integer](batch_04/hackerrank_lonely_integer.md), [Sansa and XOR](batch_04/hackerrank_sansa_and_xor.md), [Sum vs XOR](batch_04/hackerrank_sum_vs_xor.md), [Counter game](batch_04/hackerrank_counter_game.md), [Xor-sequence](batch_07/hackerrank_xor_sequence.md), [AND Product](batch_07/hackerrank_and_product.md), [Maximizing XOR](batch_07/hackerrank_maximizing_xor.md), [The Great XOR](batch_07/hackerrank_the_great_xor.md), [Gemstones](batch_08/hackerrank_gemstones.md), [ACM ICPC Team](batch_08/hackerrank_acm_icpc_team.md), [Xor and Sum](batch_08/hackerrank_xor_and_sum.md)
- **Hashing** — [Hash Tables: Ransom Note](batch_01/hackerrank_hash_tables_ransom_note.md), [Sherlock and Anagrams](batch_01/hackerrank_sherlock_and_anagrams.md), [Count Triplets](batch_01/hackerrank_count_triplets.md), [Frequency Queries](batch_01/hackerrank_frequency_queries.md), [Hash Tables: Ice Cream Parlor](batch_01/hackerrank_hash_tables_ice_cream_parlor.md), [Pairs](batch_01/hackerrank_pairs.md), [Sparse Arrays](batch_04/hackerrank_sparse_arrays.md), [Divisible Sum Pairs](batch_06/hackerrank_divisible_sum_pairs.md), [Beautiful Pairs](batch_07/hackerrank_beautiful_pairs.md), [Anagram](batch_08/hackerrank_anagram.md), [Equalize the Array](batch_08/hackerrank_equalize_the_array.md)
- **Dynamic programming** — [Common Child](batch_01/hackerrank_common_child.md), [Max Array Sum](batch_01/hackerrank_max_array_sum.md), [Abbreviation](batch_02/hackerrank_abbreviation.md), [Recursion: Davis' Staircase](batch_02/hackerrank_recursion_davis_staircase.md), [The Coin Change Problem](batch_03/hackerrank_the_coin_change_problem.md), [Decibinary Numbers](batch_03/hackerrank_decibinary_numbers.md), [The Maximum Subarray](batch_05/hackerrank_the_maximum_subarray.md), [Lego Blocks](batch_05/hackerrank_lego_blocks.md), [Permutation game](batch_05/hackerrank_permutation_game.md), [Short Palindrome](batch_06/hackerrank_short_palindrome.md), [Sherlock and Cost](batch_06/hackerrank_sherlock_and_cost.md), [Construct the Array](batch_06/hackerrank_construct_the_array.md), [Sam and substrings](batch_06/hackerrank_sam_and_substrings.md), [Password Cracker](batch_07/hackerrank_password_cracker.md), [The Power Sum](batch_07/hackerrank_the_power_sum.md), [Fibonacci Modified](batch_07/hackerrank_fibonacci_modified.md), [Prime XOR](batch_07/hackerrank_prime_xor.md), [Down to Zero II](batch_08/hackerrank_down_to_zero_ii.md), [The Indian Job](batch_08/hackerrank_the_indian_job.md), [Red John is Back](batch_08/hackerrank_red_john_is_back.md), [Knapsack](batch_08/hackerrank_knapsack.md), [The Longest Increasing Subsequence](batch_08/hackerrank_the_longest_increasing_subsequence.md), [The Longest Common Subsequence](batch_08/hackerrank_the_longest_common_subsequence.md)
- **Sorting and scanning** — [Triple sum](batch_01/hackerrank_triple_sum.md), [Max Min](batch_01/hackerrank_max_min.md), [Cloudy Day](batch_08/hackerrank_cloudy_day.md)
- **Binary search** — [Minimum Time Required](batch_01/hackerrank_minimum_time_required.md)
- **Graphs** — [Castle on the Grid](batch_02/hackerrank_castle_on_the_grid.md), [Roads and Libraries](batch_02/hackerrank_roads_and_libraries.md), [Find the nearest clone](batch_02/hackerrank_find_the_nearest_clone.md), [BFS: Shortest Reach in a Graph](batch_02/hackerrank_bfs_shortest_reach_in_a_graph.md), [DFS: Connected Cell in a Grid](batch_02/hackerrank_dfs_connected_cell_in_a_grid.md), [Friend Circle Queries](batch_03/hackerrank_friend_circle_queries.md), [Prim's (MST) : Special Subtree](batch_05/hackerrank_prims_mst_special_subtree.md), [Floyd : City of Blinding Lights](batch_05/hackerrank_floyd_city_of_blinding_lights.md), [Merging Communities](batch_05/hackerrank_merging_communities.md), [Journey to the Moon](batch_05/hackerrank_journey_to_the_moon.md), [Gena Playing Hanoi](batch_05/hackerrank_gena_playing_hanoi.md), [Jack goes to Rapture](batch_06/hackerrank_jack_goes_to_rapture.md), [Dijkstra: Shortest Reach 2](batch_07/hackerrank_dijkstra_shortest_reach_2.md), [Snakes and Ladders: The Quickest Way Up](batch_07/hackerrank_snakes_and_ladders_the_quickest_way_up.md), [Subset Component](batch_07/hackerrank_subset_component.md), [Synchronous Shopping](batch_07/hackerrank_synchronous_shopping.md), [KnightL on a Chessboard](batch_07/hackerrank_knightl_on_a_chessboard.md), [Components in a graph](batch_08/hackerrank_components_in_a_graph.md), [Count Luck](batch_08/hackerrank_count_luck.md), [Minimum Penalty Path](batch_08/hackerrank_minimum_penalty_path.md)
- **Sliding window** — [Fraudulent Activity Notifications](batch_02/hackerrank_fraudulent_activity_notifications.md), [Subarray Division 2](batch_04/hackerrank_subarray_division_2.md), [Bear and Steady Gene](batch_08/hackerrank_bear_and_steady_gene.md)
- **Sorting** — [Merge Sort: Counting Inversions](batch_02/hackerrank_merge_sort_counting_inversions.md), [Minimum Absolute Difference in an Array](batch_02/hackerrank_minimum_absolute_difference_in_an_array.md), [Sorting: Bubble Sort](batch_03/hackerrank_sorting_bubble_sort.md), [Sorting: Comparator](batch_03/hackerrank_sorting_comparator.md), [Closest Numbers](batch_04/hackerrank_closest_numbers.md), [The Full Counting Sort](batch_04/hackerrank_the_full_counting_sort.md), [Grid Challenge](batch_04/hackerrank_grid_challenge.md), [Lily's Homework](batch_05/hackerrank_lilys_homework.md), [Minimum Loss](batch_06/hackerrank_minimum_loss.md), [Gridland Metro](batch_06/hackerrank_gridland_metro.md), [Cut the sticks](batch_08/hackerrank_cut_the_sticks.md), [Jim and the Orders](batch_08/hackerrank_jim_and_the_orders.md)
- **Linked lists** — [Find Merge Point of Two Lists](batch_02/hackerrank_find_merge_point_of_two_lists.md), [Linked Lists: Detect a Cycle](batch_02/hackerrank_linked_lists_detect_a_cycle.md), [Reverse a doubly linked list](batch_02/hackerrank_reverse_a_doubly_linked_list.md), [Insert a node at a specific position in a linked list](batch_03/hackerrank_insert_a_node_at_a_specific_position_in_a_linked_list.md), [Inserting a Node Into a Sorted Doubly Linked List](batch_03/hackerrank_inserting_a_node_into_a_sorted_doubly_linked_list.md), [Merge two sorted linked lists](batch_03/hackerrank_merge_two_sorted_linked_lists.md), [Reverse a linked list](batch_04/hackerrank_reverse_a_linked_list.md)
- **Backtracking** — [Crossword Puzzle](batch_02/hackerrank_crossword_puzzle.md)
- **Heaps** — [Find the Running Median](batch_02/hackerrank_find_the_running_median.md), [QHEAP1](batch_05/hackerrank_qheap1.md), [Minimum Average Waiting Time](batch_07/hackerrank_minimum_average_waiting_time.md)
- **Mathematics** — [Recursive Digit Sum](batch_03/hackerrank_recursive_digit_sum.md), [Time Complexity: Primality](batch_03/hackerrank_time_complexity_primality.md), [Forming a Magic Square](batch_04/hackerrank_forming_a_magic_square.md), [Waiter](batch_05/hackerrank_waiter.md), [Bead Ornaments](batch_05/hackerrank_bead_ornaments.md), [Misère Nim](batch_06/hackerrank_misere_nim.md), [Tower Breakers](batch_06/hackerrank_tower_breakers.md), [Larry's Array](batch_06/hackerrank_larrys_array.md), [Sherlock and The Beast](batch_07/hackerrank_sherlock_and_the_beast.md)
- **Tries** — [Maximum Xor](batch_03/hackerrank_maximum_xor.md), [No Prefix Set](batch_05/hackerrank_no_prefix_set.md), [Contacts](batch_05/hackerrank_contacts.md)
- **Simulation** — [Counting Valleys](batch_04/hackerrank_counting_valleys.md), [Dynamic Array](batch_04/hackerrank_dynamic_array.md)
- **Grids** — [The Bomberman Game](batch_04/hackerrank_the_bomberman_game.md), [3D Surface Area](batch_06/hackerrank_3d_surface_area.md), [Ema's Supercomputer](batch_08/hackerrank_emas_supercomputer.md)
- **Range queries** — [Cube Summation](batch_05/hackerrank_cube_summation.md)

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
| 76 | Sparse Arrays | Frequency map | O((n + q)L) expected | O(u) excluding output | [Solution](batch_04/hackerrank_sparse_arrays.md) | VERIFIED · COMPILED · TESTED · DIFFERENTIAL_TESTED |
| 77 | Lonely Integer | XOR cancellation | O(n) | O(1) | [Solution](batch_04/hackerrank_lonely_integer.md) | VERIFIED · COMPILED · TESTED · DIFFERENTIAL_TESTED |
| 78 | Counting Sort 1 | Direct frequency indexing | O(n + U) | O(U) | [Solution](batch_04/hackerrank_counting_sort_1.md) | VERIFIED · COMPILED · TESTED · DIFFERENTIAL_TESTED |
| 79 | Counting Valleys | Prefix altitude and crossings | O(n) | O(1) | [Solution](batch_04/hackerrank_counting_valleys.md) | VERIFIED · COMPILED · TESTED · DIFFERENTIAL_TESTED |
| 80 | Pangrams | Alphabet bit mask | O(n) | O(1) | [Solution](batch_04/hackerrank_pangrams.md) | VERIFIED · COMPILED · TESTED · DIFFERENTIAL_TESTED |
| 81 | Permuting Two Arrays | Opposite sorted pairing | O(n log n) | O(n) | [Solution](batch_04/hackerrank_permuting_two_arrays.md) | VERIFIED · COMPILED · TESTED · DIFFERENTIAL_TESTED |
| 82 | Subarray Division 2 | Fixed-length rolling sum | O(n) | O(1) | [Solution](batch_04/hackerrank_subarray_division_2.md) | VERIFIED · COMPILED · TESTED · DIFFERENTIAL_TESTED |
| 83 | Migratory Birds | Bounded histogram | O(n) | O(1) | [Solution](batch_04/hackerrank_migratory_birds.md) | VERIFIED · COMPILED · TESTED · DIFFERENTIAL_TESTED |
| 84 | Maximum Perimeter Triangle | Descending scan of sorted triples | O(n log n) | O(n) | [Solution](batch_04/hackerrank_maximum_perimeter_triangle.md) | VERIFIED · COMPILED · TESTED · DIFFERENTIAL_TESTED |
| 85 | Picking Numbers | Adjacent histogram bins | O(n) | O(1) | [Solution](batch_04/hackerrank_picking_numbers.md) | VERIFIED · COMPILED · TESTED · DIFFERENTIAL_TESTED |
| 86 | Separate the Numbers | First-prefix enumeration | O(n²) | O(n) | [Solution](batch_04/hackerrank_separate_the_numbers.md) | VERIFIED · COMPILED · TESTED · DIFFERENTIAL_TESTED |
| 87 | Closest Numbers | Minimum adjacent gaps | O(n log n) | O(n) | [Solution](batch_04/hackerrank_closest_numbers.md) | VERIFIED · COMPILED · TESTED · DIFFERENTIAL_TESTED |
| 88 | Caesar Cipher | Modular alphabet rotation | O(n) | O(n) including output buffer | [Solution](batch_04/hackerrank_caesar_cipher.md) | VERIFIED · COMPILED · TESTED · DIFFERENTIAL_TESTED |
| 89 | Strong Password | Category coverage and length lower bound | O(n) | O(1) | [Solution](batch_04/hackerrank_strong_password.md) | VERIFIED · COMPILED · TESTED · DIFFERENTIAL_TESTED |
| 90 | Dynamic Array | Sequential query state | O(n + q) amortized | O(n + q) excluding output | [Solution](batch_04/hackerrank_dynamic_array.md) | VERIFIED · COMPILED · TESTED · DIFFERENTIAL_TESTED |
| 91 | Missing Numbers | Offset frequency differences | O(n + m + W) | O(W) | [Solution](batch_04/hackerrank_missing_numbers.md) | VERIFIED · COMPILED · TESTED · DIFFERENTIAL_TESTED |
| 92 | The Full Counting Sort | Stable counting sort | O(n + U + P) | O(n + U) | [Solution](batch_04/hackerrank_the_full_counting_sort.md) | VERIFIED · COMPILED · TESTED · DIFFERENTIAL_TESTED |
| 93 | Grid Challenge | Row histogram and column monotonicity | O(N + R U) | O(C + U) | [Solution](batch_04/hackerrank_grid_challenge.md) | VERIFIED · COMPILED · TESTED · DIFFERENTIAL_TESTED |
| 94 | Sansa and XOR | Contribution parity by index | O(n) | O(1) | [Solution](batch_04/hackerrank_sansa_and_xor.md) | VERIFIED · COMPILED · TESTED · DIFFERENTIAL_TESTED |
| 95 | Forming a Magic Square | Symmetry enumeration | O(1) | O(1) | [Solution](batch_04/hackerrank_forming_a_magic_square.md) | VERIFIED · COMPILED · TESTED · DIFFERENTIAL_TESTED |
| 96 | Sum vs XOR | Carry-free addition | O(1) on 64-bit words | O(1) | [Solution](batch_04/hackerrank_sum_vs_xor.md) | VERIFIED · COMPILED · TESTED · DIFFERENTIAL_TESTED |
| 97 | Counter game | Move parity via population count | O(1) | O(1) | [Solution](batch_04/hackerrank_counter_game.md) | VERIFIED · COMPILED · TESTED · DIFFERENTIAL_TESTED |
| 98 | The Bomberman Game | Period-four state reduction | O(RC) | O(RC) | [Solution](batch_04/hackerrank_the_bomberman_game.md) | VERIFIED · COMPILED · TESTED · DIFFERENTIAL_TESTED |
| 99 | Goodland Electricity | Rightmost eligible site | O(n) | O(1) | [Solution](batch_04/hackerrank_goodland_electricity.md) | VERIFIED · COMPILED · TESTED · DIFFERENTIAL_TESTED |
| 100 | Reverse a linked list | Iterative in-place reversal | O(n) | O(1) | [Solution](batch_04/hackerrank_reverse_a_linked_list.md) | VERIFIED · COMPILED · TESTED · DIFFERENTIAL_TESTED |
| 101 | Waiter | Smallest-prime-factor sieve and parity | O(n + V log log V) | O(n + V) | [Solution](batch_05/hackerrank_waiter.md) | VERIFIED · COMPILED · TESTED · DIFFERENTIAL_TESTED |
| 102 | Stock Maximize | Suffix maximum | O(n) | O(1) | [Solution](batch_05/hackerrank_stock_maximize.md) | VERIFIED · COMPILED · TESTED · DIFFERENTIAL_TESTED |
| 103 | Simple Text Editor | Undo stack of inverse edits | O(Q + A + D) | O(Q + A + D) | [Solution](batch_05/hackerrank_simple_text_editor.md) | VERIFIED · COMPILED · TESTED · DIFFERENTIAL_TESTED |
| 104 | Two Characters | Enumerate letter pairs and scan | O(U²n) | O(U) | [Solution](batch_05/hackerrank_two_characters.md) | VERIFIED · COMPILED · TESTED · DIFFERENTIAL_TESTED |
| 105 | The Maximum Subarray | Kadane's recurrence and positive summation | O(n) | O(1) | [Solution](batch_05/hackerrank_the_maximum_subarray.md) | VERIFIED · COMPILED · TESTED · DIFFERENTIAL_TESTED |
| 106 | Chief Hopper | Backward minimum-energy recurrence | O(n) | O(1) | [Solution](batch_05/hackerrank_chief_hopper.md) | VERIFIED · COMPILED · TESTED · DIFFERENTIAL_TESTED |
| 107 | Lego Blocks | First-crack convolution | O(m² + m log(n+1)) | O(m) | [Solution](batch_05/hackerrank_lego_blocks.md) | VERIFIED · COMPILED · TESTED · DIFFERENTIAL_TESTED |
| 108 | Weighted Uniform Strings | Run-length accumulation and membership | O(n + q) | O(26n) bits | [Solution](batch_05/hackerrank_weighted_uniform_strings.md) | VERIFIED · COMPILED · TESTED · DIFFERENTIAL_TESTED |
| 109 | Permutation game | Subset minimax | O(n² + n·2ⁿ) | O(2ⁿ) | [Solution](batch_05/hackerrank_permutation_game.md) | VERIFIED · COMPILED · TESTED · DIFFERENTIAL_TESTED |
| 110 | QHEAP1 | Ordered-set minimum and arbitrary deletion | O(Q log(M+1)) | O(M) | [Solution](batch_05/hackerrank_qheap1.md) | VERIFIED · COMPILED · TESTED · DIFFERENTIAL_TESTED |
| 111 | Hackerland Radio Transmitters | Rightmost feasible transmitter | O(n + R) | O(R) | [Solution](batch_05/hackerrank_hackerland_radio_transmitters.md) | VERIFIED · COMPILED · TESTED · DIFFERENTIAL_TESTED |
| 112 | Queries with Fixed Length | Monotonic maximum spans | O(n + q) | O(n) | [Solution](batch_05/hackerrank_queries_with_fixed_length.md) | VERIFIED · COMPILED · TESTED · DIFFERENTIAL_TESTED |
| 113 | Highest Value Palindrome | Minimum repair then lexicographic upgrades | O(n) | O(n) | [Solution](batch_05/hackerrank_highest_value_palindrome.md) | VERIFIED · COMPILED · TESTED · DIFFERENTIAL_TESTED |
| 114 | Lily's Homework | Minimum swaps via permutation cycles | O(n log n) expected | O(n) | [Solution](batch_05/hackerrank_lilys_homework.md) | VERIFIED · COMPILED · TESTED · DIFFERENTIAL_TESTED |
| 115 | Tree: Postorder Traversal | Iterative postorder traversal | O(n) | O(h) | [Solution](batch_05/hackerrank_tree_postorder_traversal.md) | VERIFIED · COMPILED · TESTED · DIFFERENTIAL_TESTED |
| 116 | Tree: Preorder Traversal | Iterative preorder traversal | O(n) | O(h) | [Solution](batch_05/hackerrank_tree_preorder_traversal.md) | VERIFIED · COMPILED · TESTED · DIFFERENTIAL_TESTED |
| 117 | Prim's (MST) : Special Subtree | Prim's minimum spanning tree | O(n² + m) | O(n²) | [Solution](batch_05/hackerrank_prims_mst_special_subtree.md) | VERIFIED · COMPILED · TESTED · DIFFERENTIAL_TESTED |
| 118 | Bead Ornaments | Weighted Cayley counting with Prüfer sequences | O(k log(B+1) + log(k+1)) | O(1) | [Solution](batch_05/hackerrank_bead_ornaments.md) | VERIFIED · COMPILED · TESTED · DIFFERENTIAL_TESTED |
| 119 | Floyd : City of Blinding Lights | Floyd–Warshall all-pairs shortest paths | O(n³ + m + q) | O(n²) | [Solution](batch_05/hackerrank_floyd_city_of_blinding_lights.md) | VERIFIED · COMPILED · TESTED · DIFFERENTIAL_TESTED |
| 120 | No Prefix Set | Online bidirectional prefix detection | O(L) | O(L) | [Solution](batch_05/hackerrank_no_prefix_set.md) | VERIFIED · COMPILED · TESTED · DIFFERENTIAL_TESTED |
| 121 | Merging Communities | Disjoint set union with component sizes | O(n + q·α(n)) | O(n) | [Solution](batch_05/hackerrank_merging_communities.md) | VERIFIED · COMPILED · TESTED · DIFFERENTIAL_TESTED |
| 122 | Contacts | Prefix counts on trie nodes | O(L) | O(A) | [Solution](batch_05/hackerrank_contacts.md) | VERIFIED · COMPILED · TESTED · DIFFERENTIAL_TESTED |
| 123 | Journey to the Moon | DSU and cross-component pair counting | O(n + p·α(n)) | O(n) | [Solution](batch_05/hackerrank_journey_to_the_moon.md) | PARTIAL · COMPILED · TESTED · DIFFERENTIAL_TESTED |
| 124 | Gena Playing Hanoi | Breadth-first search over packed configurations | O(n·4ⁿ) | O(4ⁿ) | [Solution](batch_05/hackerrank_gena_playing_hanoi.md) | VERIFIED · COMPILED · TESTED · DIFFERENTIAL_TESTED |
| 125 | Cube Summation | Three-dimensional Fenwick tree | O(n³ + m·(1+log n)³) | O(n³) | [Solution](batch_05/hackerrank_cube_summation.md) | PARTIAL · COMPILED · TESTED · DIFFERENTIAL_TESTED |
| 126 | Jack goes to Rapture | Sorted connectivity sweep | O(V + E log(E+1)) | O(V + E) | [Solution](batch_06/hackerrank_jack_goes_to_rapture.md) | VERIFIED · COMPILED · TESTED · DIFFERENTIAL_TESTED |
| 127 | Minimum Loss | Online ordered successor | O(n log n) | O(n) | [Solution](batch_06/hackerrank_minimum_loss.md) | PARTIAL · COMPILED · TESTED · DIFFERENTIAL_TESTED |
| 128 | Short Palindrome | Streaming subsequence counts by phase | O(nU + U²) | O(U²) | [Solution](batch_06/hackerrank_short_palindrome.md) | VERIFIED · COMPILED · TESTED · DIFFERENTIAL_TESTED |
| 129 | Divisible Sum Pairs | Complement remainder frequencies | O(n+k) | O(k) | [Solution](batch_06/hackerrank_divisible_sum_pairs.md) | VERIFIED · COMPILED · TESTED · DIFFERENTIAL_TESTED |
| 130 | Mars Exploration | Periodic template scan | O(n) | O(1) | [Solution](batch_06/hackerrank_mars_exploration.md) | VERIFIED · COMPILED · TESTED · DIFFERENTIAL_TESTED |
| 131 | Gaming Array 1 | Prefix record parity | O(n) | O(1) | [Solution](batch_06/hackerrank_gaming_array_1.md) | VERIFIED · COMPILED · TESTED · DIFFERENTIAL_TESTED |
| 132 | Misère Nim | Misère Nim xor and parity | O(n) | O(1) | [Solution](batch_06/hackerrank_misere_nim.md) | VERIFIED · COMPILED · TESTED · DIFFERENTIAL_TESTED |
| 133 | Tower Breakers | Symmetry and parity | O(1) | O(1) | [Solution](batch_06/hackerrank_tower_breakers.md) | VERIFIED · COMPILED · TESTED · DIFFERENTIAL_TESTED |
| 134 | Non-Divisible Subset | Independent complementary remainder choices | O(n+k) | O(k) | [Solution](batch_06/hackerrank_non_divisible_subset.md) | VERIFIED · COMPILED · TESTED · DIFFERENTIAL_TESTED |
| 135 | Queen's Attack II | Nearest blocker on each queen ray | O(k+1) | O(1) | [Solution](batch_06/hackerrank_queens_attack_ii.md) | VERIFIED · COMPILED · TESTED · DIFFERENTIAL_TESTED |
| 136 | Bigger is Greater | Next lexicographic permutation | O(n) | O(n) | [Solution](batch_06/hackerrank_bigger_is_greater.md) | VERIFIED · COMPILED · TESTED · DIFFERENTIAL_TESTED |
| 137 | Flatland Space Stations | Maximum distance between marked positions | O(n+m) | O(n) | [Solution](batch_06/hackerrank_flatland_space_stations.md) | VERIFIED · COMPILED · TESTED · DIFFERENTIAL_TESTED |
| 138 | Absolute Permutation | Forced adjacent block swaps | O(n) | O(1) | [Solution](batch_06/hackerrank_absolute_permutation.md) | VERIFIED · COMPILED · TESTED · DIFFERENTIAL_TESTED |
| 139 | Larry's Array | Permutation parity via cycles | O(n) | O(n) | [Solution](batch_06/hackerrank_larrys_array.md) | VERIFIED · COMPILED · TESTED · DIFFERENTIAL_TESTED |
| 140 | Almost Sorted | First and last descent | O(n) | O(n) | [Solution](batch_06/hackerrank_almost_sorted.md) | VERIFIED · COMPILED · TESTED · DIFFERENTIAL_TESTED |
| 141 | Matrix Layer Rotation | Cyclic ring indexing | O(RC) | O(RC) | [Solution](batch_06/hackerrank_matrix_layer_rotation.md) | VERIFIED · COMPILED · TESTED · DIFFERENTIAL_TESTED |
| 142 | 3D Surface Area | Surface contribution by height differences | O(HW) | O(W) | [Solution](batch_06/hackerrank_3d_surface_area.md) | VERIFIED · COMPILED · TESTED · DIFFERENTIAL_TESTED |
| 143 | Organizing Containers of Balls | Invariant row and column margins | O(n²) | O(n) | [Solution](batch_06/hackerrank_organizing_containers_of_balls.md) | VERIFIED · COMPILED · TESTED · DIFFERENTIAL_TESTED |
| 144 | Encryption | Implicit row-major grid and column scan | O(n) | O(n) | [Solution](batch_06/hackerrank_encryption.md) | VERIFIED · COMPILED · TESTED · DIFFERENTIAL_TESTED |
| 145 | The Grid Search | Aho–Corasick row matching and vertical KMP | O(RC + rc) | O(rc + C) | [Solution](batch_06/hackerrank_the_grid_search.md) | VERIFIED · COMPILED · TESTED · DIFFERENTIAL_TESTED |
| 146 | Gridland Metro | Union of inclusive row intervals | O(k log(k+1)+1) | O(k) | [Solution](batch_06/hackerrank_gridland_metro.md) | PARTIAL · COMPILED · TESTED · DIFFERENTIAL_TESTED |
| 147 | Equal | Equalization by fixed denominations | O(n) | O(1) | [Solution](batch_06/hackerrank_equal.md) | VERIFIED · COMPILED · TESTED · DIFFERENTIAL_TESTED |
| 148 | Sherlock and Cost | Endpoint-state maximization | O(n) | O(1) | [Solution](batch_06/hackerrank_sherlock_and_cost.md) | VERIFIED · COMPILED · TESTED · DIFFERENTIAL_TESTED |
| 149 | Construct the Array | Two-state matrix exponentiation | O(log n) | O(1) | [Solution](batch_06/hackerrank_construct_the_array.md) | VERIFIED · COMPILED · TESTED · DIFFERENTIAL_TESTED |
| 150 | Sam and substrings | Sum of substrings ending at each index | O(L) | O(1) | [Solution](batch_06/hackerrank_sam_and_substrings.md) | VERIFIED · COMPILED · TESTED · DIFFERENTIAL_TESTED |
| 151 | Super Reduced String | Adjacent pair cancellation | O(n) | O(n) | [Solution](batch_07/hackerrank_super_reduced_string.md) | VERIFIED · COMPILED · TESTED · DIFFERENTIAL_TESTED |
| 152 | HackerRank in a String! | Greedy subsequence scan | O(n) | O(1) | [Solution](batch_07/hackerrank_hackerrank_in_a_string.md) | VERIFIED · COMPILED · TESTED · DIFFERENTIAL_TESTED |
| 153 | Beautiful Pairs | Frequency matching and forced replacement | O(n+U) | O(U) | [Solution](batch_07/hackerrank_beautiful_pairs.md) | VERIFIED · COMPILED · TESTED · DIFFERENTIAL_TESTED |
| 154 | Sherlock and The Beast | Digit-count congruences | O(n) | O(n) | [Solution](batch_07/hackerrank_sherlock_and_the_beast.md) | VERIFIED · COMPILED · TESTED · DIFFERENTIAL_TESTED |
| 155 | Priyanka and Toys | Cover from the lightest uncovered weight | O(n+W) | O(W) | [Solution](batch_07/hackerrank_priyanka_and_toys.md) | VERIFIED · COMPILED · TESTED · DIFFERENTIAL_TESTED |
| 156 | Largest Permutation | Leftmost lexicographic maximization | O(n) | O(n) | [Solution](batch_07/hackerrank_largest_permutation.md) | VERIFIED · COMPILED · TESTED · DIFFERENTIAL_TESTED |
| 157 | Xor-sequence | XOR-of-prefixes via period eight | O(1) per query | O(1) | [Solution](batch_07/hackerrank_xor_sequence.md) | VERIFIED · COMPILED · TESTED · DIFFERENTIAL_TESTED |
| 158 | AND Product | Shared binary prefix | O(log(b+1)+1) | O(1) | [Solution](batch_07/hackerrank_and_product.md) | VERIFIED · COMPILED · TESTED · DIFFERENTIAL_TESTED |
| 159 | Maximum Element | Per-depth maximum cache | O(q) | O(q) | [Solution](batch_07/hackerrank_maximum_element.md) | VERIFIED · COMPILED · TESTED · DIFFERENTIAL_TESTED |
| 160 | Game of Two Stacks | Two monotone prefix pointers | O(n+m) | O(1) | [Solution](batch_07/hackerrank_game_of_two_stacks.md) | VERIFIED · COMPILED · TESTED · DIFFERENTIAL_TESTED |
| 161 | Dijkstra: Shortest Reach 2 | Dense Dijkstra | O(V²+E) | O(V²) | [Solution](batch_07/hackerrank_dijkstra_shortest_reach_2.md) | VERIFIED · COMPILED · TESTED · DIFFERENTIAL_TESTED |
| 162 | Even Tree | Even-subtree edge cuts | O(n) | O(n) | [Solution](batch_07/hackerrank_even_tree.md) | VERIFIED · COMPILED · TESTED · DIFFERENTIAL_TESTED |
| 163 | Snakes and Ladders: The Quickest Way Up | Breadth-first search over board squares | O(BD+J) | O(B) | [Solution](batch_07/hackerrank_snakes_and_ladders_the_quickest_way_up.md) | VERIFIED · COMPILED · TESTED · DIFFERENTIAL_TESTED |
| 164 | Subset Component | Subset DFS with rollback DSU | O(2ⁿ·B log B) | O(n+B) | [Solution](batch_07/hackerrank_subset_component.md) | VERIFIED · COMPILED · TESTED · DIFFERENTIAL_TESTED |
| 165 | Synchronous Shopping | Dijkstra over center and inventory mask | O((V+E)S log((V+E)S)+kS) | O((V+E)S) | [Solution](batch_07/hackerrank_synchronous_shopping.md) | VERIFIED · COMPILED · TESTED · DIFFERENTIAL_TESTED |
| 166 | Minimum Average Waiting Time | Shortest available job dispatch | O(n log n) | O(n) | [Solution](batch_07/hackerrank_minimum_average_waiting_time.md) | PARTIAL · COMPILED · TESTED · DIFFERENTIAL_TESTED |
| 167 | Password Cracker | Suffix word break with reconstruction | O(L·n·W) | O(L) | [Solution](batch_07/hackerrank_password_cracker.md) | VERIFIED · COMPILED · TESTED · DIFFERENTIAL_TESTED |
| 168 | The Power Sum | Zero-one subset-sum counting | O(K(X+N)) | O(X) | [Solution](batch_07/hackerrank_the_power_sum.md) | VERIFIED · COMPILED · TESTED · DIFFERENTIAL_TESTED |
| 169 | Fibonacci Modified | Rolling arbitrary-precision recurrence | O(n·(M(B)+B)) before formatting | O(B) term storage, plus multiplication workspace | [Solution](batch_07/hackerrank_fibonacci_modified.md) | PARTIAL · COMPILED · TESTED · DIFFERENTIAL_TESTED |
| 170 | Prime XOR | XOR distribution by multiplicity parity | O(n+U+DS+S log log S) | O(U+S) | [Solution](batch_07/hackerrank_prime_xor.md) | VERIFIED · COMPILED · TESTED · DIFFERENTIAL_TESTED |
| 171 | Kingdom Division | Two-state tree coloring DP | O(n) | O(n) | [Solution](batch_07/hackerrank_kingdom_division.md) | VERIFIED · COMPILED · TESTED · DIFFERENTIAL_TESTED |
| 172 | KnightL on a Chessboard | BFS for each knight move pair | O(n⁴) | O(n²) | [Solution](batch_07/hackerrank_knightl_on_a_chessboard.md) | VERIFIED · COMPILED · TESTED · DIFFERENTIAL_TESTED |
| 173 | AND xor OR | Monotonic nearest-smaller candidates | O(n) | O(n) | [Solution](batch_07/hackerrank_and_xor_or.md) | VERIFIED · COMPILED · TESTED · DIFFERENTIAL_TESTED |
| 174 | Maximizing XOR | Highest differing endpoint bit | O(1) | O(1) | [Solution](batch_07/hackerrank_maximizing_xor.md) | VERIFIED · COMPILED · TESTED · DIFFERENTIAL_TESTED |
| 175 | The Great XOR | Count by the highest flipped bit | O(1) | O(1) | [Solution](batch_07/hackerrank_the_great_xor.md) | VERIFIED · COMPILED · TESTED · DIFFERENTIAL_TESTED |
| 176 | Palindrome Index | Two pointers at the first mismatch | O(n) | O(1) | [Solution](batch_08/hackerrank_palindrome_index.md) | VERIFIED · COMPILED · TESTED · DIFFERENTIAL_TESTED |
| 177 | Anagram | Frequency surplus | O(n) | O(1) | [Solution](batch_08/hackerrank_anagram.md) | VERIFIED · COMPILED · TESTED · DIFFERENTIAL_TESTED |
| 178 | Bear and Steady Gene | Shortest feasible replacement window | O(n) | O(1) | [Solution](batch_08/hackerrank_bear_and_steady_gene.md) | VERIFIED · COMPILED · TESTED · DIFFERENTIAL_TESTED |
| 179 | String Construction | First occurrence lower bound | O(n) | O(1) | [Solution](batch_08/hackerrank_string_construction.md) | VERIFIED · COMPILED · TESTED · DIFFERENTIAL_TESTED |
| 180 | Gemstones | Set intersection across compositions | O(L) | O(1) | [Solution](batch_08/hackerrank_gemstones.md) | VERIFIED · COMPILED · TESTED · DIFFERENTIAL_TESTED |
| 181 | Funny String | Mirrored adjacent differences | O(n) | O(1) | [Solution](batch_08/hackerrank_funny_string.md) | VERIFIED · COMPILED · TESTED · DIFFERENTIAL_TESTED |
| 182 | The Love-Letter Mystery | Independent mirrored-pair reductions | O(n) | O(1) | [Solution](batch_08/hackerrank_the_love_letter_mystery.md) | VERIFIED · COMPILED · TESTED · DIFFERENTIAL_TESTED |
| 183 | Equalize the Array | Maximum frequency | O(n+U) | O(U) | [Solution](batch_08/hackerrank_equalize_the_array.md) | VERIFIED · COMPILED · TESTED · DIFFERENTIAL_TESTED |
| 184 | Cut the sticks | Frequency buckets by original length | O(n+U) | O(U) | [Solution](batch_08/hackerrank_cut_the_sticks.md) | VERIFIED · COMPILED · TESTED · DIFFERENTIAL_TESTED |
| 185 | ACM ICPC Team | Packed OR and population count per pair | O(nm+n²W) | O(nW) | [Solution](batch_08/hackerrank_acm_icpc_team.md) | VERIFIED · COMPILED · TESTED · DIFFERENTIAL_TESTED |
| 186 | Ema's Supercomputer | Enumerate plus shapes and test disjoint masks | O(RC + PW + P log(P+1) + P²W) | O(RC + PW) | [Solution](batch_08/hackerrank_emas_supercomputer.md) | VERIFIED · COMPILED · TESTED · DIFFERENTIAL_TESTED |
| 187 | Truck Tour | Earliest minimum cumulative surplus | O(n) | O(1) | [Solution](batch_08/hackerrank_truck_tour.md) | VERIFIED · COMPILED · TESTED · DIFFERENTIAL_TESTED |
| 188 | Down to Zero II | Reverse relaxation of decreasing moves | O(N log(N+1)+Q) | O(N) | [Solution](batch_08/hackerrank_down_to_zero_ii.md) | VERIFIED · COMPILED · TESTED · DIFFERENTIAL_TESTED |
| 189 | Components in a graph | Disjoint set union with component sizes | O(V+E·α(V)) | O(V) | [Solution](batch_08/hackerrank_components_in_a_graph.md) | VERIFIED · COMPILED · TESTED · DIFFERENTIAL_TESTED |
| 190 | Count Luck | Recover the unique route and count branch points | O(RC) | O(RC) | [Solution](batch_08/hackerrank_count_luck.md) | VERIFIED · COMPILED · TESTED · DIFFERENTIAL_TESTED |
| 191 | The Indian Job | Two-lane subset partition | O(n·min(G,T)+n) | O(min(G,T)) | [Solution](batch_08/hackerrank_the_indian_job.md) | VERIFIED · COMPILED · TESTED · DIFFERENTIAL_TESTED |
| 192 | Red John is Back | Tiling recurrence and prime-count preprocessing | O(N+M log log M+Q) | O(N+M) | [Solution](batch_08/hackerrank_red_john_is_back.md) | VERIFIED · COMPILED · TESTED · DIFFERENTIAL_TESTED |
| 193 | Mandragora Forest | Sort by health and try each eaten prefix | O(n log(n+1)) | O(n) | [Solution](batch_08/hackerrank_mandragora_forest.md) | VERIFIED · COMPILED · TESTED · DIFFERENTIAL_TESTED |
| 194 | Xor and Sum | Per-bit XOR counts over a sliding shift range | O(P) | O(1) | [Solution](batch_08/hackerrank_xor_and_sum.md) | VERIFIED · COMPILED · TESTED · DIFFERENTIAL_TESTED |
| 195 | Knapsack | Unbounded subset-sum reachability | O(n+k+Uk) | O(k) | [Solution](batch_08/hackerrank_knapsack.md) | VERIFIED · COMPILED · TESTED · DIFFERENTIAL_TESTED |
| 196 | The Longest Increasing Subsequence | Minimum tails with lower bound | O(n log(L+1)) | O(min(n,U)) | [Solution](batch_08/hackerrank_the_longest_increasing_subsequence.md) | VERIFIED · COMPILED · TESTED · DIFFERENTIAL_TESTED |
| 197 | The Longest Common Subsequence | Suffix LCS table and traceback | O(nm) | O(nm) | [Solution](batch_08/hackerrank_the_longest_common_subsequence.md) | VERIFIED · COMPILED · TESTED · DIFFERENTIAL_TESTED |
| 198 | Jim and the Orders | Composite sort by completion time and ID | O(n log(n+1)) | O(n) | [Solution](batch_08/hackerrank_jim_and_the_orders.md) | VERIFIED · COMPILED · TESTED · DIFFERENTIAL_TESTED |
| 199 | Cloudy Day | Event sweep with exclusive cloud attribution | O((n+m) log(n+m+1)) | O(n+m) | [Solution](batch_08/hackerrank_cloudy_day.md) | VERIFIED · COMPILED · TESTED · DIFFERENTIAL_TESTED |
| 200 | Minimum Penalty Path | Greedy bit elimination using filtered reachability | O(B(V+E)) | O(V+E) | [Solution](batch_08/hackerrank_minimum_penalty_path.md) | VERIFIED · COMPILED · TESTED · DIFFERENTIAL_TESTED |
