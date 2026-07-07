# DSA Mastery Bundle

Everything for a pattern-first, 60-day run at senior SDET / Apple interviews — aligned to the **DSA Patterns 2025** playlist (Padho with Pratyush). Four artifacts, one system.

```
DSA-Mastery-Bundle/
├── README.md                     ← you are here
├── 01_Master_Guide.pdf           ← the graphical playbook (start here)
├── 02_60_Day_Tracker.xlsx        ← the tracker (open daily)
├── 03_Plan_and_Questions.md      ← all 20 patterns: problems + interview questions
├── 04_Code_Python/               ← tested Python (20 pattern files + _debug.py trace helper)
│   ├── 01_arrays_and_hashing.py … 20_bit_manipulation.py
│   └── _debug.py
├── 05_Code_Java/                 ← tested Java (20 pattern files + Debug.java trace helper)
│   ├── Pattern01ArraysAndHashing.java … Pattern20BitManipulation.java
│   └── Debug.java
├── 06_Code_Reference_Python.pdf  ← Python edition: per-program design pattern, approach,
│                                    TC/SC, step-flow chart & debug mode
├── 07_Code_Reference_Java.pdf    ← Java edition: same, Java-flavored
├── 08_Annotated_Walkthrough_Python.pdf  ← full Python source, line-numbered, line-by-line comments
└── 09_Annotated_Walkthrough_Java.pdf    ← full Java source, line-numbered, line-by-line comments
```

## What each file is for

**01 · Master Guide (PDF)** — the strategy, the practice loop, the mistakes to avoid, the 60-day plan, all 20 patterns, the recognition cheat sheet, and code templates. Read it once end-to-end, then keep it as reference.

**02 · 60-Day Tracker (Excel)** — four tabs:
- *Dashboard* — auto-updating progress + a "due for review today" counter (your daily signal)
- *60-Day Plan* — every day's pattern and problems, with Status dropdowns
- *Failure Log* — the spaced-repetition engine; enter a miss and it auto-schedules re-solves at +2 / +7 / +21 days, turning red when overdue
- *Pattern Cheat Sheet* — 19 patterns → tell-tale signal → complexity

**03 · Plan & Questions (Markdown)** — the full 20-pattern map with flagship problems and the interview questions a panel actually asks, plus the SDET "how would you test this?" lens.

**04 · Code (Python & Java)** — one file per pattern, in both languages, same problems. Each has a pattern header + generic template, per-problem pseudocode, line-by-line comments, complexity notes, and passing tests. Run any file to see its tests:
```bash
python 04_Code_Python/03_sliding_window.py          # Python
java   05_Code_Java/Pattern03SlidingWindow.java     # Java 11+ single-file mode (no javac needed)
```
Java files use a `check(...)` helper that throws on failure, so tests run without the `-ea` flag. For SDET interviews (Selenium/TestNG being Java-heavy), the Java set is likely your primary — pick one language and do every problem in it.

**Debug / trace mode** — `_debug.py` and `Debug.java` are drop-in trace helpers. Flip `DEBUG = True`, then place `trace(...)` calls at each numbered step from the step-flow charts to watch state evolve. Output is indented by call depth, so recursion (backtracking, DFS, DP) reads as a tree. Run the helper files directly to see a worked Two Sum trace.

**06 / 07 · Code Reference editions (PDF)** — one graphical edition per language. Every one of the ~86 programs gets a card with its **design pattern**, a one-line **approach**, **time & space complexity** badges, a visual **execution-flow chart** (numbered steps, first to last), and a **debug** line telling you what to trace at those steps. This is the "see the whole algorithm at a glance" companion to the code files.

**08 / 09 · Annotated Walkthrough editions (PDF)** — one per language. The complete, verified source for all 20 pattern files, rendered line-numbered and syntax-highlighted with the detailed inline comments and docstrings shown for every line. This is the "read the program line by line" companion — and it's the exact code that runs and passes the self-tests, not a paraphrase.

## The daily loop (≈3 hrs)

1. **15 min — review:** re-solve anything the tracker marks "due today".
2. **~2 hrs — new problems:** 4–5 in today's pattern. Cold, 25-min cap, narrate out loud.
3. **15 min — log:** every miss → Failure Log; update the spaced queue; mark the day Done.

## The one lever

It's not doing more problems — it's **abstracting each to its pattern**, **re-implementing from a blank editor**, and **revisiting failures on schedule**. Everything here is built to force those three habits.

---

### Status & notes
- Code covers **all 20 patterns** (~65 problems) in **both Python and Java**, every file self-tested and passing. Patterns run: Arrays/Hashing, Two Pointers, Sliding Window, Fast/Slow Pointers, Merge Intervals, Stack, Monotonic Stack, Binary Search, Linked List, Trees-BFS, Trees-DFS, Graphs, Topological Sort, Union-Find, Heaps/Top-K, Backtracking, Dynamic Programming, Greedy, Tries, Bit Manipulation.
- Playlist mapping uses the course's visible 20-pattern taxonomy + canonical problems, since YouTube doesn't publicly expose all 123 video titles.
- Aligned to *DSA Patterns 2025* by Padho with Pratyush. Built for personal interview prep.
