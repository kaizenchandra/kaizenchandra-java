# LeetCode 355 — Design Twitter

## 1. Problem Statement

Implement Twitter with `postTweet(userId,tweetId)`, `getNewsFeed(userId)`, `follow(followerId,followeeId)`, and `unfollow(followerId,followeeId)`. The feed returns up to ten most recent tweets posted by that user or current followees, newest first. Follow relationships affect visibility of posts made before or after the relationship was created.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 355 |
| Difficulty | Medium |
| Primary Pattern | Data Structure Design |
| Supporting Patterns | K-way merge, bounded feeds |
| Data Structures | Direct user table, hash sets, ring buffers, priority queue |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/design-twitter/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `post(1,5), follow(1,2), post(2,6), feed(1), unfollow(1,2), feed(1)` | Feeds `[6,5], [5]` | Current follows determine visibility. |
| `feed(7)` on a new instance | `[]` | No visible posts. |

### Constraints

- User IDs are from 1 through 500. Tweet IDs are unique and lie from 0 through 10,000. At most 30,000 calls are made.
- Users cannot follow themselves. News feeds always include the user's own tweets when recent enough.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

Each author's tweets are already newest-to-oldest. Merge the visible authors' timelines using the global publication sequence.

### 2.2 Pattern Recognition

A feed is a top-k merge of several ordered streams, with mutable selection of the streams through follow sets.

### 2.3 Optimal Strategy

Store the latest ten posts per user in a circular history. For a feed heapify a cursor to the newest tweet of each visible nonempty history. Poll the latest cursor, emit its ID, and enqueue its predecessor from the same author until ten results or exhaustion.

### 2.4 Why This Approach?

No author's eleventh most recent tweet can be part of a global ten-item feed containing that author. Bounded histories therefore safely limit storage without losing answers.

## 3. Interview Explanation

I would record a globally increasing sequence number on every post so feeds can compare publication order across users. Each author's timeline is ordered already, and a feed needs only the ten most recent visible tweets. I can keep just ten per author, because an older tweet from that author would always have ten newer visible tweets ahead of it. On a feed request I make one cursor per visible author with posts, including the requesting user. I heapify those cursors by descending sequence number. I repeatedly take the newest cursor, append its tweet, and move that author's cursor to its previous post if one exists. The merge stops at ten tweets. Posting is constant time, follow changes are expected constant time, and a feed does linear initial work in the followed accounts plus at most ten logarithmic heap steps.

## 4. Step-by-Step Algorithm

1. Post by writing tweet ID and global order to the next slot of the author's ten-element ring, advancing the slot and retained count.
2. Manage directed follow relations with a per-user set. Unfollow removes only an existing relation when present.
3. On feed, put each visible nonempty timeline's latest slot into a list and build a priority queue from it.
4. Pop the globally latest tweet, append its ID, and advance that author's cursor backward through its ring when older retained posts remain.
5. Return after ten results or heap exhaustion.

## 5. Optimal Java Solution

```java
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.PriorityQueue;
import java.util.Set;

class Twitter {
    private static final int LIMIT = 10;
    private final User[] users = new User[501];
    private int sequence;

    private static class User {
        final int[] tweet = new int[LIMIT];
        final int[] time = new int[LIMIT];
        final Set<Integer> follows = new HashSet<>();
        int next;
        int count;
    }

    private record Cursor(User user, int index, int remaining) implements Comparable<Cursor> {
        @Override
        public int compareTo(Cursor other) {
            return Integer.compare(other.user.time[other.index], user.time[index]);
        }
    }

    public void postTweet(int userId, int tweetId) {
        User user = getOrCreate(userId);
        user.tweet[user.next] = tweetId;
        user.time[user.next] = sequence++;
        user.next = (user.next + 1) % LIMIT;
        user.count = Math.min(LIMIT, user.count + 1);
    }

    public List<Integer> getNewsFeed(int userId) {
        List<Integer> feed = new ArrayList<>(LIMIT);
        User user = users[userId];
        if (user == null) {
            return feed;
        }
        List<Cursor> heads = new ArrayList<>();
        addHead(user, heads);
        for (int id : user.follows) {
            addHead(users[id], heads);
        }

        PriorityQueue<Cursor> newest = new PriorityQueue<>(heads);
        while (!newest.isEmpty() && feed.size() < LIMIT) {
            Cursor cursor = newest.remove();
            feed.add(cursor.user.tweet[cursor.index]);
            if (cursor.remaining > 1 && feed.size() < LIMIT) {
                int previous = (cursor.index + LIMIT - 1) % LIMIT;
                newest.add(new Cursor(cursor.user, previous, cursor.remaining - 1));
            }
        }
        return feed;
    }

    public void follow(int followerId, int followeeId) {
        getOrCreate(followerId).follows.add(followeeId);
    }

    public void unfollow(int followerId, int followeeId) {
        User user = users[followerId];
        if (user != null) {
            user.follows.remove(followeeId);
        }
    }

    private User getOrCreate(int id) {
        if (users[id] == null) {
            users[id] = new User();
        }
        return users[id];
    }

    private void addHead(User user, List<Cursor> heads) {
        if (user != null && user.count > 0) {
            heads.add(new Cursor(user, (user.next + LIMIT - 1) % LIMIT, user.count));
        }
    }
}
```

### Code Explanation

A cursor records its index and remaining count, so ring wrap does not expose overwritten older rows. The global sequence is unique within one Twitter instance.

## 6. Detailed Dry Run

### 6.1 Input

`post(1,5), post(2,6), follow(1,2), post(1,7), feed(1), unfollow(1,2), feed(1)`.

### 6.2 Initial State

The histories are empty before posting. At the first feed, visible heads are tweet 7 of user 1 and tweet 6 of user 2.

```mermaid
flowchart LR
    A["User 1 newest → older"] --> C["Heap of visible stream heads"]
    B["User 2 newest → older"] --> C
    C --> D["Emit newest; advance its author only"]
```

### 6.3 Execution Trace

| Feed | Tweet emitted | Refilled author cursor | Feed prefix |
| --- | --- | --- | --- |
| First | 7 | User 1 moves to 5 | [7] |
| First | 6 | User 2 exhausted | [7,6] |
| First | 5 | User 1 exhausted | [7,6,5] |
| After unfollow | 7 then 5 | Only user 1 is visible | [7,5] |

### 6.4 Final State and Output

The feeds are `[7,6,5]` and `[7,5]`.

## 7. Correctness Reasoning

Each retained author history has its newest min(10,posts) items in timestamp order. An omitted older tweet has ten newer tweets of its own author, so it cannot win a top-ten position for any feed including that author. During the merge the priority queue contains the newest not-yet-emitted tweet of each remaining visible author. The newest among those heads is the newest overall remaining tweet. Polling, then advancing its own cursor, preserves the invariant and returns precisely the requested order and count.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Unknown user | `getNewsFeed(500)` | `[]` | No history or follows. |
| Unfollow absent | `unfollow(3,4), getNewsFeed(3)` | `[]` | Safe no-op. |
| Ring rollover | Post IDs 1 through 12 as user 1 | `[12,11,10,9,8,7,6,5,4,3]` | Older two entries omitted. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Multiple ordered author streams and a fixed visible output limit point to a bounded k-way merge.

### 9.2 Problem-Solving Mental Model

Determine whose streams are visible, then pick the newest head and advance only that stream.

### 9.3 Key Insight to Remember

An author's eleventh tweet can never rank among a visible feed's newest ten.

### 9.4 Common Mistakes and Pitfalls

Order by posting sequence rather than tweet ID, and include your own stream regardless of follows.

### 9.5 Interviewer Expectations

Explain why trimming is safe and why heapifying the initial heads costs linear time.

### 9.6 Pattern Transfer

Merge k Sorted Lists (23) uses the same head-per-stream heap invariant.

### 9.7 Memory Hook

Merge the newest visible stream heads and stop at ten.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**Post O(1), follow/unfollow expected amortized O(1), feed O(f+K log(f+2)) expected.** f is number of followed accounts and K≤10 is the number of returned tweets. Heapify at most f+1 stream heads in linear time and consume K results. Iterating a Java HashSet also depends on its capacity; after many removals use the allocated bucket count as an additional term.

### 10.2 Space Complexity

**O(U+F+UK) persistent, O(f+1) feed working space auxiliary.** With U possible users and F stored follow relations, retain at most ten recent tweets per initialized user. Hash tables may retain capacity from earlier peaks in following counts. **O(K) per feed output.** Return at most ten tweet IDs.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | Post O(1), follow/unfollow expected amortized O(1), feed O(f+K log(f+2)) expected | f is number of followed accounts and K≤10 is the number of returned tweets. Heapify at most f+1 stream heads in linear time and consume K results. Iterating a Java HashSet also depends on its capacity; after many removals use the allocated bucket count as an additional term. |
| Auxiliary Space | O(U+F+UK) persistent, O(f+1) feed working space | With U possible users and F stored follow relations, retain at most ten recent tweets per initialized user. Hash tables may retain capacity from earlier peaks in following counts. |
| Output Space | O(K) per feed | Return at most ten tweet IDs. |

## 11. Quick Revision Notes

- Pattern is bounded author histories plus k-way merge.
- Follows filter authors, while a global sequence orders tweets.
- Time Post O(1), follow/unfollow expected amortized O(1), feed O(f+K log(f+2)) expected. Auxiliary space O(U+F+UK) persistent, O(f+1) feed working space.
- Merge the newest visible stream heads and stop at ten.

## 12. References

- [LeetCode 355 — Design Twitter](https://leetcode.com/problems/design-twitter/description/)
