# DSA Patterns 2025 (Padho with Pratyush) — Plan & Interview Questions

Mapped to the playlist's own 20-pattern structure. For each pattern: **what it is**, the **flagship problems** to master, and **interview questions** an SDET/FAANG panel actually asks. Code (pseudocode + commented Python) for patterns 01–08 ships alongside this file in `solutions/`; the rest come in the next batch.

> Note on scope: YouTube doesn't publicly expose all 123 video titles, so this maps to the course's *pattern taxonomy* (which is visible) using the canonical problems each pattern teaches. It lines up with the course's pattern sheet and the standard FAANG pattern set.

## How to run it (4-week aggressive pass, or fold into the 60-day tracker)

Do patterns in order — each builds on the last. Per pattern: read the concept, solve the flagship problems cold (25-min cap), then re-implement from blank. Log every miss in the tracker's Failure Log. Rough pacing: **~1 pattern per day for the small ones, 2–3 days each for Graphs and DP.**

| Week | Patterns | Theme |
|------|----------|-------|
| 1 | 01–08 | Linear structures + search (code shipped now) |
| 2 | 09–15 | Linked lists, trees, graphs, heaps |
| 3 | 16–18 | Backtracking, DP, greedy (the crux) |
| 4 | 19–20 + mocks | Tries, bits, timed mixed practice |

---

## 01 · Arrays & Hashing
**Use when:** you need O(1) lookup, counting, or dedup to kill an O(n²) brute force.
**Flagship:** Two Sum · Group Anagrams · Top K Frequent Elements · Product of Array Except Self · Valid Sudoku · Longest Consecutive Sequence
**Interview questions:**
- Why does a hash map give O(1) average lookup, and when does it degrade to O(n)?
- Solve Two Sum — then do it in one pass. What's the space trade-off?
- How would you *test* a hash-based solution? (collisions, empty input, duplicate keys, huge input)

## 02 · Two Pointers
**Use when:** sorted array/string, converge from both ends or move two indices at different rates.
**Flagship:** Valid Palindrome · 3Sum · Container With Most Water · Two Sum II · Trapping Rain Water
**Interview questions:**
- In 3Sum, why sort first, and how do you avoid duplicate triplets?
- Container With Most Water: prove why moving the shorter wall is always correct.

## 03 · Sliding Window
**Use when:** longest/shortest/max contiguous subarray or substring under a constraint.
**Flagship:** Best Time to Buy & Sell Stock · Longest Substring Without Repeating Characters · Longest Repeating Character Replacement · Minimum Window Substring · Permutation in String
**Interview questions:**
- Fixed vs. variable window — how do you decide which you need?
- Why is the amortized cost O(n) even with the inner `while` shrink loop?

## 04 · Fast & Slow Pointers
**Use when:** cycle detection, list middle, or "find the duplicate" where values act as pointers.
**Flagship:** Linked List Cycle · Find the Duplicate Number · Happy Number · Middle of the Linked List
**Interview questions:**
- Explain Floyd's algorithm — why must the pointers meet if a cycle exists?
- Find the Duplicate without modifying the array or using extra space — walk me through the value-as-pointer trick.

## 05 · Merge Intervals
**Use when:** ranges — merge, insert, or remove overlaps; scheduling.
**Flagship:** Merge Intervals · Insert Interval · Non-overlapping Intervals · Meeting Rooms I/II
**Interview questions:**
- Why sort by start for merging but by end for the greedy "min removals" problem?
- Meeting Rooms II: how do you compute the max concurrent meetings?

## 06 · Stack
**Use when:** LIFO — bracket matching, expression eval, undo.
**Flagship:** Valid Parentheses · Min Stack · Evaluate Reverse Polish Notation · Generate Parentheses
**Interview questions:**
- Design a stack with O(1) getMin — what's the space cost?
- In RPN, why is operand order significant for `-` and `/`?

## 07 · Monotonic Stack
**Use when:** next/previous greater-or-smaller element, histogram areas, spans.
**Flagship:** Daily Temperatures · Next Greater Element I · Largest Rectangle in Histogram · Car Fleet
**Interview questions:**
- Why is Largest Rectangle O(n) when it looks like O(n²)?
- Increasing vs. decreasing monotonic stack — how do you pick?

## 08 · Binary Search
**Use when:** sorted input, OR "search on the answer" with a monotonic feasibility predicate.
**Flagship:** Binary Search · Search in Rotated Sorted Array · Koko Eating Bananas · Find Minimum in Rotated Sorted Array · Median of Two Sorted Arrays
**Interview questions:**
- Koko Eating Bananas doesn't look like binary search — what's the searchable space?
- How do you avoid the classic off-by-one / infinite-loop bugs? (`lo <= hi` vs `lo < hi`)

## 09 · Linked List
**Use when:** pointer manipulation, in-place reversal, list restructuring.
**Flagship:** Reverse Linked List · Merge Two Sorted Lists · Reorder List · Remove Nth Node From End · LRU Cache · Add Two Numbers
**Interview questions:**
- Reverse a list iteratively and recursively — compare space.
- Design an LRU cache with O(1) get/put. Which two structures and why?

## 10 · Trees — BFS
**Use when:** level-by-level processing, shortest path in an unweighted tree.
**Flagship:** Binary Tree Level Order Traversal · Right Side View · Zigzag Level Order · Average of Levels
**Interview questions:**
- How does a queue give you level order, and how do you know where one level ends?

## 11 · Trees — DFS
**Use when:** path problems, subtree computations, validation.
**Flagship:** Max Depth · Invert Binary Tree · Diameter · Validate BST · Lowest Common Ancestor · Binary Tree Max Path Sum
**Interview questions:**
- Validate a BST — why is checking `left < node < right` locally insufficient?
- Explain the return-value trick that makes Diameter a single O(n) pass.

## 12 · Graphs
**Use when:** nodes + edges, grids as implicit graphs, connectivity, reachability.
**Flagship:** Number of Islands · Clone Graph · Pacific Atlantic Water Flow · Rotting Oranges · Course Schedule
**Interview questions:**
- BFS vs. DFS for a grid — when does the choice matter (e.g., shortest path)?
- How do you avoid revisiting nodes, and what's the time complexity in terms of V and E?

## 13 · Topological Sort
**Use when:** ordering under prerequisites/dependencies on a DAG.
**Flagship:** Course Schedule · Course Schedule II · Alien Dictionary · Foreign Dictionary
**Interview questions:**
- Kahn's (BFS in-degree) vs. DFS post-order — how does each detect a cycle?

## 14 · Union Find (DSU)
**Use when:** connected components, cycle detection in undirected graphs, Kruskal's MST.
**Flagship:** Number of Connected Components · Redundant Connection · Graph Valid Tree · Accounts Merge
**Interview questions:**
- What do union-by-rank and path compression each buy you? What's the resulting complexity?

## 15 · Heaps / Top-K
**Use when:** "K largest/smallest/closest/most frequent", streaming median.
**Flagship:** Kth Largest Element · K Closest Points to Origin · Task Scheduler · Find Median from Data Stream · Merge K Sorted Lists
**Interview questions:**
- Top-K: heap O(n log k) vs. quickselect O(n) vs. bucket sort O(n) — trade-offs?
- Find Median from a stream — why two heaps, and how do you keep them balanced?

## 16 · Backtracking
**Use when:** enumerate all subsets/permutations/combinations, constraint satisfaction.
**Flagship:** Subsets · Combination Sum · Permutations · Word Search · Palindrome Partitioning · N-Queens
**Interview questions:**
- What's the choose → explore → un-choose skeleton, and where does pruning go?
- How do you handle duplicates in Subsets II / Combination Sum II?

## 17 · Dynamic Programming
**Use when:** overlapping subproblems + optimal substructure; count/optimize over choices.
**Flagship (in order):** Climbing Stairs · House Robber · Coin Change · Longest Increasing Subsequence · Longest Common Subsequence · Partition Equal Subset Sum (0/1 knapsack) · Unique Paths · Edit Distance · Word Break
**Interview questions:**
- Memoization (top-down) vs. tabulation (bottom-up) — how do you convert one to the other?
- Define the state and transition for Coin Change. How do you get from O(2ⁿ) to O(n·amount)?
- Which DP problems can drop from O(n²) to O(n log n)? (LIS with binary search)

## 18 · Greedy
**Use when:** a locally optimal choice provably yields the global optimum.
**Flagship:** Maximum Subarray (Kadane) · Jump Game · Jump Game II · Gas Station · Partition Labels
**Interview questions:**
- How do you *prove* a greedy choice is safe (exchange argument)?
- When does greedy fail and you must fall back to DP? Give an example (Coin Change with odd denominations).

## 19 · Tries
**Use when:** prefix search, autocomplete, dictionary/word lookups.
**Flagship:** Implement Trie · Design Add and Search Words · Word Search II
**Interview questions:**
- Trie vs. hash map for prefix queries — space/time trade-offs?
- How do you support wildcard `.` matching in search?

## 20 · Bit Manipulation
**Use when:** XOR tricks, counting bits, sets encoded as integers, no-extra-space math.
**Flagship:** Single Number · Number of 1 Bits · Counting Bits · Missing Number · Reverse Bits · Sum of Two Integers
**Interview questions:**
- Why does XOR isolate the unique element in Single Number?
- Explain `n & (n-1)` — what does it do and how does it speed up bit counting?

---

### Cross-cutting SDET / Apple angle
For **every** problem, be ready to answer: *"How would you test this?"* — enumerate edge cases (empty, single element, duplicates, negatives, overflow, max size), boundary conditions, and how you'd write parameterized/property-based tests. That testing-mindset framing is what separates a senior SDET answer from a generic candidate's.
