# LeetCode 721 — Accounts Merge

## 1. Problem Statement

Each account row begins with a person's name followed by email addresses. Merge rows sharing any address, including rows linked through a chain of shared addresses. Equal names alone do not imply a merge. Return each group as the common name followed by its distinct emails in lexicographic order. Group order is arbitrary and inputs remain unchanged.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 721 |
| Difficulty | Medium |
| Primary Pattern | Union-Find |
| Supporting Patterns | Hashing, lexicographic sorting |
| Data Structures | Disjoint sets, email owner map, grouped lists |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/accounts-merge/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `[["Ana","a@x.com","b@x.com"],["Ana","b@x.com","c@x.com"],["Ana","z@x.com"]]` | `[["Ana","a@x.com","b@x.com","c@x.com"],["Ana","z@x.com"]]` | The first two rows share an email; the third shares only a name. |
| `[["Bo","p@x.com","p@x.com"]]` | `[["Bo","p@x.com"]]` | A repeated address appears once in the merged row. |

### Constraints

- There are 1 through 1000 accounts. Each row has 2 through 10 strings, each of length 1 through 30.
- Names consist of English letters and the other strings are valid emails. Accounts belonging to the same person use the same name.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

Shared emails define connected components of accounts. One stored owner per email is enough to union all of its appearances.

### 2.2 Pattern Recognition

“Merge if any common email” creates a transitive equivalence relation. A hash lookup identifies a neighbor while a disjoint-set structure tracks all links implied by repeated matches.

### 2.3 Optimal Strategy

Give each account a DSU element. For every email, record its first owner and union any later owner with it. After all unions, move each distinct email to the list of its owner's final root, sort each email list, then place the name first.

### 2.4 Why This Approach?

Indexing owners avoids comparing every pair of rows and avoids duplicate output emails. Union by size and path halving make bookkeeping near-linear apart from sorting.

## 3. Interview Explanation

I would model each account as a vertex and merge accounts connected by shared emails. The connection is transitive, so a union-find structure is a good fit. I map each email to the first row that contains it. When I encounter it again, I union the current row with that recorded owner. That captures every direct match and indirect chains without storing a graph. After all merges I visit each distinct email once, find its owner's final root, and group it under that root. All accounts in the same group have the same name, so I can use the root row's name. I sort each group's emails before adding the name at the front. The dominant costs are hashing the email entries, near-constant amortized union-find operations, and sorting the unique emails. The map and disjoint sets use linear space in the distinct emails and accounts.

## 4. Step-by-Step Algorithm

1. Allocate a parent and size array and initialize each account as a singleton component.
2. For each email occurrence, record the row as first owner or union it with the stored owner.
3. On union, find both roots with path halving and attach the smaller component to the larger.
4. For every unique map entry, find the final owner root and append the email to its group.
5. Sort each existing group, insert the root row's name first, and return the groups.

## 5. Optimal Java Solution

```java
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

class Solution {
    public List<List<String>> accountsMerge(List<List<String>> accounts) {
        int count = accounts.size();
        int[] parent = new int[count];
        int[] size = new int[count];
        for (int i = 0; i < count; i++) {
            parent[i] = i;
            size[i] = 1;
        }
        String[] names = new String[count];
        Map<String, Integer> firstOwner = new HashMap<>();
        int row = 0;
        for (List<String> account : accounts) {
            names[row] = account.get(0);
            for (int column = 1; column < account.size(); column++) {
                Integer owner = firstOwner.putIfAbsent(account.get(column), row);
                if (owner != null) {
                    union(parent, size, row, owner);
                }
            }
            row++;
        }

        List<List<String>> grouped = new ArrayList<>(count);
        for (int i = 0; i < count; i++) {
            grouped.add(null);
        }
        for (Map.Entry<String, Integer> entry : firstOwner.entrySet()) {
            int root = find(parent, entry.getValue());
            List<String> emails = grouped.get(root);
            if (emails == null) {
                emails = new ArrayList<>();
                grouped.set(root, emails);
            }
            emails.add(entry.getKey());
        }
        List<List<String>> result = new ArrayList<>();
        for (int root = 0; root < count; root++) {
            List<String> emails = grouped.get(root);
            if (emails != null) {
                emails.sort(null);
                emails.add(0, names[root]);
                result.add(emails);
            }
        }
        return result;
    }

    private int find(int[] parent, int node) {
        while (parent[node] != node) {
            parent[node] = parent[parent[node]];
            node = parent[node];
        }
        return node;
    }

    private void union(int[] parent, int[] size, int first, int second) {
        int a = find(parent, first);
        int b = find(parent, second);
        if (a == b) {
            return;
        }
        if (size[a] < size[b]) {
            int smaller = a;
            a = b;
            b = smaller;
        }
        parent[b] = a;
        size[a] += size[b];
    }
}
```

### Code Explanation

Path halving changes a traversed node's parent to its grandparent. `putIfAbsent` retains a stable representative occurrence for each email even after its row has been merged. Grouping waits until all roots are final.

## 6. Detailed Dry Run

### 6.1 Input

`[["Ana","a@x.com","b@x.com"],["Ana","b@x.com","c@x.com"],["Ana","c@x.com","d@x.com"],["Ana","z@x.com"]]`.

### 6.2 Initial State

Four singleton roots `[0,1,2,3]` and an empty email map.

```mermaid
flowchart LR
    A["Account 0"] -->|"b@x.com"| B["Account 1, final root"]
    C["Account 2"] -->|"c@x.com"| B
    D["Account 3, separate root"]
```

### 6.3 Execution Trace

| Row | Owner-map additions | Union caused by shared email | Components |
| --- | --- | --- | --- |
| 0 | a, b → 0 | None | {0}, {1}, {2}, {3} |
| 1 | c → 1 | b merges 1 and 0, root 1 | {0,1}, {2}, {3} |
| 2 | d → 2 | c merges 2 and 1, root 1 | {0,1,2}, {3} |
| 3 | z → 3 | None | {0,1,2}, {3} |
| Grouping | a,b,c,d resolve to 1; z resolves to 3 | Sort emails and add names | Two rows |

### 6.4 Final State and Output

Return `[["Ana","a@x.com","b@x.com","c@x.com","d@x.com"],["Ana","z@x.com"]]`.

## 7. Correctness Reasoning

For each email, unioning every occurrence with its first owner connects exactly the accounts that share that email, and introduces no unrelated edges. Union-find roots therefore encode exactly the transitive components after all entries. Each unique email belongs to one such component, because all of its owners are now connected. Sorting only the component's emails and using its common name yields the required format.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Transitive bridge | Trace input | Two merged rows shown above | Links through b and c. |
| Same name only | `[["Ana","a@x.com"],["Ana","b@x.com"]]` | Two original rows | Names are not identity keys. |
| Repeated email | `[["Bo","p@x.com","p@x.com"]]` | `[["Bo","p@x.com"]]` | One distinct map entry. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Shared identifiers imply equivalence classes and may connect records indirectly.

### 9.2 Problem-Solving Mental Model

Separate identity evidence from output labels. Ask what is sufficient to connect every owner of the same identifier.

### 9.3 Key Insight to Remember

One anchor per email replaces all pairwise comparisons among account rows.

### 9.4 Common Mistakes and Pitfalls

Do not merge by name, group under transient roots, or sort the name alongside emails.

### 9.5 Interviewer Expectations

Explain transitivity, duplicate handling, and the distinction between union-find and sorting costs.

### 9.6 Pattern Transfer

Redundant Connection (684) uses the same component maintenance, with a different meaning for an edge within one component.

### 9.7 Memory Hook

Map email to first owner, union the rest, then collect by final root.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**O(E L + E α(A) + U L log(U+1)) expected.** A is accounts, E email entries, U distinct emails, and L maximum email length. Expected time includes hashing, amortized DSU work, and sorting grouped emails. Without assumptions on hashing, a conservative map upper bound is O(E U L).

### 10.2 Space Complexity

**O(A + U) auxiliary.** The parent and size arrays and group index need O(A) entries. The email map and temporary space during list sorting use O(U) references. **O(A + U) output.** Output has one name per component and one reference per distinct email.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | O(E L + E α(A) + U L log(U+1)) expected | A is accounts, E email entries, U distinct emails, and L maximum email length. Expected time includes hashing, amortized DSU work, and sorting grouped emails. Without assumptions on hashing, a conservative map upper bound is O(E U L). |
| Auxiliary Space | O(A + U) | The parent and size arrays and group index need O(A) entries. The email map and temporary space during list sorting use O(U) references. |
| Output Space | O(A + U) | Output has one name per component and one reference per distinct email. |

## 11. Quick Revision Notes

- Pattern: DSU on account indices.
- Email is the identity key. Name is the group label.
- Sort distinct emails only after all unions.
- Expected time includes hashing and output sorting; O(A+U) auxiliary space.
- Hook: one anchor per email.
- Time O(E L + E α(A) + U L log(U+1)) expected. Auxiliary space O(A + U).
- Map email to first owner, union the rest, then collect by final root.

## 12. References

- [LeetCode 721 — Accounts Merge](https://leetcode.com/problems/accounts-merge/description/)
- [Oracle Java 21 HashMap documentation](https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/util/HashMap.html)
