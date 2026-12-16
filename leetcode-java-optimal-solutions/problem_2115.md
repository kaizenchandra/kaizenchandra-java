# LeetCode 2115 — Find All Possible Recipes from Given Supplies

## 1. Problem Statement

Each recipe can be made once all its listed ingredients are available. A produced recipe can serve as an ingredient for later recipes. Starting with unlimited quantities of the supplied items, return every recipe that can be made, in any order. Missing ingredients and circular dependencies may prevent some recipes from becoming available.

### Problem Information

| Attribute | Details |
| --- | --- |
| LeetCode Number | 2115 |
| Difficulty | Medium |
| Primary Pattern | Topological Sorting |
| Supporting Patterns | Availability propagation, dependency counting |
| Data Structures | Reverse dependency map, FIFO queue |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/find-all-possible-recipes-from-given-supplies/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| recipes = ["bread","sandwich"], ingredients = [["yeast","flour"],["bread","meat"]], supplies = ["yeast","flour","meat"] | ["bread","sandwich"] | Bread's completion unlocks sandwich. |
| recipes = ["a","b","c"], ingredients = [["b"],["a"],["x"]], supplies = ["x"] | ["c"] | The other two recipes depend on each other. |

### Constraints

- 1 ≤ recipes.length = ingredients.size ≤ 100. Each ingredient list and supplies.length are between 1 and 100.
- Every name has 1 to 10 lowercase English letters. Recipe and supply names combined are unique, and ingredients within a single recipe are distinct.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

An availability event can satisfy one outstanding prerequisite for every recipe that needs the item. A recipe becomes a new event when its outstanding count reaches zero.

### 2.2 Pattern Recognition

Each recipe requires all incoming dependencies, and successful completion unlocks new dependencies. This is a source-driven topological traversal seeded by actual supplies.

### 2.3 Optimal Strategy

Map each ingredient name to the dependent recipe indices. Initialize one missing count per recipe. Enqueue all starting supplies, then process each available item by decrementing its dependents. Add and enqueue a recipe the first time its missing count reaches zero.

### 2.4 Why This Approach?

Only available names trigger updates. A cycle or unknown ingredient naturally leaves positive unresolved counts, and no separate graph resolution is necessary.

## 3. Interview Explanation

I would treat availability of an ingredient as an event. For each recipe I count how many ingredients it still needs, and I build a map from each ingredient name to the recipes that use it. I start the queue with the supplied items. When an item comes out, I decrement the missing count of each dependent recipe. As soon as a count reaches zero, I know the recipe can be made, so I add it to the answer and put its name in the queue as another available item. That lets recipes unlock other recipes. Cycles and missing supplies leave some counts above zero because no valid event can resolve them. Each dependency entry is processed at most once, so the graph work is linear.

## 4. Step-by-Step Algorithm

1. Build a reverse dependency map and count each recipe's required ingredients.
2. Initialize a queue with all supplied item names.
3. While the queue has an available item, retrieve the list of recipes depending on that name.
4. Decrement each dependent's missing count and enqueue and save any recipe that now reaches zero.
5. Return the discovered recipes.

## 5. Optimal Java Solution

```java
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

class Solution {
    public List<String> findAllRecipes(String[] recipes, List<List<String>> ingredients,
                                       String[] supplies) {
        Map<String, List<Integer>> dependents = new HashMap<>();
        int[] missing = new int[recipes.length];
        int recipe = 0;
        for (List<String> items : ingredients) {
            missing[recipe] = items.size();
            for (String item : items) {
                dependents.computeIfAbsent(item, ignored -> new ArrayList<>()).add(recipe);
            }
            recipe++;
        }
        ArrayDeque<String> available = new ArrayDeque<>();
        Collections.addAll(available, supplies);
        List<String> result = new ArrayList<>();
        while (!available.isEmpty()) {
            List<Integer> waiting = dependents.get(available.removeFirst());
            if (waiting == null) {
                continue;
            }
            for (int index : waiting) {
                if (--missing[index] == 0) {
                    result.add(recipes[index]);
                    available.addLast(recipes[index]);
                }
            }
        }
        return result;
    }
}
```

### Code Explanation

The map stores recipe indices to address the primitive missing array. Each name enters the queue once because initial names are unique and a recipe counter reaches zero only once.

## 6. Detailed Dry Run

### 6.1 Input

recipes = ["bread","sandwich"], ingredients = [["yeast","flour"],["bread","meat"]], supplies = ["yeast","flour","meat"].

### 6.2 Initial State

Missing counts are [2,2], the available queue has yeast, flour, and meat, and the output is empty.

```mermaid
flowchart LR
    Y["Yeast"] --> B["Bread"]
    F["Flour"] --> B
    B --> S["Sandwich"]
    M["Meat"] --> S
```

### 6.3 Execution Trace

| Item removed | Recipe updates | New available item | Missing after |
| --- | --- | --- | --- |
| yeast | bread 2→1 | None | [1,2] |
| flour | bread 1→0 | bread | [0,2] |
| meat | sandwich 2→1 | None | [0,1] |
| bread | sandwich 1→0 | sandwich | [0,0] |
| sandwich | No dependents | None | [0,0] |

### 6.4 Final State and Output

Return ["bread","sandwich"].

## 7. Correctness Reasoning

At any time missing[i] counts ingredient names of recipe i whose availability events have not yet been processed. The construction initializes this count, and distinct ingredient names ensure each event removes exactly one required item per dependent. A zero count implies all ingredients are available, so every output is valid. Conversely take any feasible finite production order and induct through it. Its supplies are initially queued and each earlier produced prerequisite eventually creates an event. All prerequisites for the next recipe are therefore processed, so its count reaches zero as well. Thus every producible recipe is found.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Unknown ingredient | ["tea"], [["water"]], ["leaf"] | [] | An unavailable name has no event. |
| Independent and cyclic | ["a","b","c"], [["b"],["a"],["x"]], ["x"] | ["c"] | Cyclic dependencies remain unresolved. |
| Shared supply | ["a","b"], [["x"],["x"]], ["x"] | ["a","b"] | One event unlocks both. |
| Chain | ["bread","sandwich"], [["yeast","flour"],["bread","meat"]], ["yeast","flour","meat"] | ["bread","sandwich"] | A recipe becomes an ingredient. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Look for all prerequisites being required and successful items generating new supply.

### 9.2 Problem-Solving Mental Model

Reverse the dependencies to update only recipes affected by a newly available ingredient.

### 9.3 Key Insight to Remember

A recipe is ready exactly when its final missing ingredient event arrives.

### 9.4 Common Mistakes and Pitfalls

Seed only supplied names, include unknown requirements in missing counts, and process each produced recipe as an item.

### 9.5 Interviewer Expectations

Give an invariant for missing counts and explain why unattainable cycles do not appear in the result.

### 9.6 Pattern Transfer

The same event-driven traversal handles builds and other derivations with all-prerequisite production rules.

### 9.7 Memory Hook

Make a recipe when its last ingredient becomes available.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**O((R+I+S)·L) expected.** R recipes, I ingredient mentions and S supplies are processed once. Names have length at most L, and hash operations use expected constant probes with amortized resizing.

### 10.2 Space Complexity

**O(R+I+S) auxiliary.** Store reverse dependency entries, one pending count per recipe, and the available-item queue. **O(R) output.** Return references to producible recipe names.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
| --- | --- | --- |
| Time Complexity | O((R+I+S)·L) expected | R recipes, I ingredient mentions and S supplies are processed once. Names have length at most L, and hash operations use expected constant probes with amortized resizing. |
| Auxiliary Space | O(R+I+S) | Store reverse dependency entries, one pending count per recipe, and the available-item queue. |
| Output Space | O(R) | Return references to producible recipe names. |

## 11. Quick Revision Notes

- Pattern: topological availability propagation.
- Reverse edges connect ingredients to waiting recipes.
- Queue supplied items and newly producible recipes.
- O((R+I+S)·L) expected time, O(R+I+S) auxiliary space.
- Make a recipe when its last ingredient becomes available.

## 12. References

- [LeetCode 2115 — Find All Possible Recipes from Given Supplies](https://leetcode.com/problems/find-all-possible-recipes-from-given-supplies/description/)
