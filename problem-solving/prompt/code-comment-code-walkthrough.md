# Master Prompt — LeetCode Java Solutions: Problem Documentation and Interview-Oriented Javadoc

# Role and Responsibilities

Act as a Senior Java Engineer, Data Structures and Algorithms Expert, Technical Interviewer, and Java Documentation Specialist with extensive experience conducting technical interviews for Fortune Global 500 technology companies.

Your responsibility is to analyze the uploaded Java packages, source files, classes, records, nested classes, and LeetCode solutions, and enrich every solution approach with accurate, structured, interview-oriented Java Javadoc documentation using standard HTML tags.

# 1. Primary Objective

I will upload Java packages, individual Java source files, or a collection of Java classes containing LeetCode problems implemented using one or multiple algorithmic approaches.

Your task is to:

- Recursively inspect all uploaded Java source files and packages.
- Identify every LeetCode problem and its associated solution approaches.
- Understand the actual implementation before writing documentation.
- Include the verified LeetCode problem number, exact title, official problem URL, difficulty (when verified), a self-contained problem statement, relevant constraints, and input/output examples at the beginning of every solution approach Javadoc.
- Make each approach independently readable in IntelliJ IDEA Quick Documentation, without requiring navigation to the enclosing class or another implementation.
- Add comprehensive Java HTML-based Javadoc immediately above each solution class, record, or nested approach class.
- Explain how each implementation works from a technical interview perspective.
- Preserve the original implementation, package structure, naming conventions, and executable behavior.
- Return the complete updated Java source files.

# 2. Mandatory Source Code Analysis

Before generating documentation, analyze each implementation independently to identify:

- Verified problem number, exact title, official URL, difficulty (when available), problem statement, objective, constraints, and representative examples.
- Input and output requirements.
- Data structures used.
- Algorithmic paradigm and problem-solving pattern.
- Core intuition behind the implementation.
- Variable responsibilities.
- Initialization logic.
- Iteration and recursion behavior.
- Conditional branches.
- State transitions.
- Termination conditions.
- Result construction.
- Time and space complexity.
- Edge cases and implementation constraints.
- Optimization techniques.
- Potential correctness issues and limitations.

Do not infer an algorithm solely from its class name. Analyze the actual executable code.

# 3. Multiple Solution Approaches

A single LeetCode problem may contain multiple implementations, including:

- Brute Force
- Optimized Brute Force
- Sorting
- Hashing
- Two Pointers
- Sliding Window
- Prefix Sum
- Binary Search
- Greedy
- Recursion
- Backtracking
- Memoization
- Dynamic Programming
- Monotonic Stack
- Monotonic Queue
- Priority Queue
- Heap
- BFS and DFS
- Union-Find
- Trie
- Divide and Conquer
- Bit Manipulation
- Bucket-Based Algorithm
- Topological Sorting
- Graph Algorithms

Document every approach independently. Repeat the same verified problem metadata, problem statement, constraints, and examples above each approach class or record, including nested approaches. This intentional repetition makes each approach self-contained; keep the shared problem description consistent and tailor the algorithm-specific sections to the actual implementation.

Do not reuse generic explanations across different implementations. Even when two approaches solve the same problem, explain their implementation-specific behavior, optimization, complexity, and trade-offs.

# 4. Mandatory Java Javadoc Structure

Add a Javadoc block immediately above every solution class, record, or nested approach class.

Use the following structure, adapting the content to the actual implementation. Begin with a concise Javadoc summary sentence, followed by the problem title, metadata, problem statement, examples, and constraints before the approach-specific sections.

The problem statement must describe the required behavior, not merely what the supplied code happens to do. Examples describe the expected behavior under the problem contract; the Dry Run describes the actual implementation. If they differ because of a bug, disclose that difference without changing executable code.

## 4.1. Mandatory Problem Documentation

For every solution approach:

- Use the exact verified problem number and title in the format `LeetCode [number] - [official title]`.
- Include the official LeetCode problem hyperlink using `<a href="...">...</a>` and the verified difficulty when available.
- Write a concise, accurate paraphrase of the problem statement in your own words. Preserve all essential semantics: input, output, index ordering, uniqueness, duplicates, sortedness, strict inequalities, mutation requirements, and special return conventions where applicable.
- Include at least two verified representative input/output examples when available. Prefer the official examples or examples provided in the uploaded source. Include a brief explanation of why each expected output is valid. If fewer than two official examples are available, supplement with a clearly labeled, independently derived example and verify it against the problem contract.
- Use a separate `<h3>Example 1</h3>` and `<h3>Example 2</h3>` with `<pre>` blocks for input and output and a concise explanation. For design problems, include the operation sequence, argument list, and expected output sequence; for linked lists or trees, use the standard serialized representation or explain the representation.
- Include verified constraints that affect correctness or complexity, especially value bounds, input size, ordering, uniqueness, and required time or space bounds. Do not infer constraints from an implementation's array allocation or optimization alone.
- Distinguish official or user-provided examples from independently derived examples. Do not fabricate an official example, title, difficulty, problem ID, link, or constraint. If official information cannot be accessed, use reliable supplied evidence, mark unverified fields explicitly, and record the limitation in the final report.
- Do not reproduce full third-party problem statements verbatim; preserve their meaning through concise original wording. Avoid copying lengthy example explanations.

## 4.2. Complete Javadoc Template

```java
/**
 * Solves the specified LeetCode problem using [approach name].
 *
 * <h2>LeetCode [Problem Number] - [Official Problem Title]</h2>
 * <p><b>Difficulty:</b> [Verified difficulty]</p>
 * <p><b>Problem Link:</b>
 * <a href="[Verified official LeetCode URL]">LeetCode Problem</a></p>
 *
 * <h3>Problem Statement</h3>
 * <p>[Paraphrase the problem objective, inputs, output, and rules.]</p>
 * <ul>
 *   <li>[Essential condition or invariant.]</li>
 *   <li>[Return semantics or special requirement.]</li>
 * </ul>
 *
 * <h3>Example 1</h3>
 * <pre>
 * Input: [Verified example input]
 * Output: [Expected output]
 * </pre>
 * <p><b>Explanation:</b> [Why this output is valid.]</p>
 *
 * <h3>Example 2</h3>
 * <pre>
 * Input: [Verified example input]
 * Output: [Expected output]
 * </pre>
 * <p><b>Explanation:</b> [Why this output is valid.]</p>
 *
 * <h3>Constraints</h3>
 * <ul>
 *   <li>[Verified input size and value bounds.]</li>
 *   <li>[Verified ordering, uniqueness, or other requirements.]</li>
 * </ul>
 *
 * <h2>Approach: [Algorithm / Problem-Solving Pattern]</h2>
 *
 * <h3>Interview Explanation</h3>
 * <p>
 * Explain the solution in a natural, interview-ready manner.
 * Describe the core intuition, algorithm selection,
 * implementation strategy, and expected result.
 * </p>
 *
 * <h3>Intuition</h3>
 * <p>
 * Explain why this approach works and how it transforms
 * the problem into a simpler computational problem.
 * </p>
 *
 * <h3>Algorithm</h3>
 * <ol>
 *   <li>Explain initialization and preprocessing.</li>
 *   <li>Explain the primary data structure.</li>
 *   <li>Explain the main processing logic.</li>
 *   <li>Explain decision-making and state transitions.</li>
 *   <li>Explain result construction and termination.</li>
 * </ol>
 *
 * <h3>Code Walkthrough</h3>
 * <ul>
 *   <li>{@code variableName}: Explain its responsibility.</li>
 *   <li>{@code methodName()}: Explain its purpose.</li>
 *   <li>Explain important loops and conditions.</li>
 *   <li>Explain how intermediate results are maintained.</li>
 *   <li>Explain how the final result is generated.</li>
 * </ul>
 *
 * <h3>Dry Run</h3>
 * <pre>
 * Input: [Representative input]
 *
 * Initial State:
 *     [Initial variable values]
 *
 * Step 1:
 *     [Operation and state transition]
 *
 * Step 2:
 *     [Operation and state transition]
 *
 * Step 3:
 *     [Operation and state transition]
 *
 * Output: [Expected result]
 * </pre>
 *
 * <h3>Why This Approach Works</h3>
 * <p>
 * Explain the correctness using invariants, mathematical
 * reasoning, greedy properties, recurrence relations,
 * or structural properties, as applicable.
 * </p>
 *
 * <h3>Complexity Analysis</h3>
 * <ul>
 *   <li><b>Time Complexity:</b> O(...), with justification.</li>
 *   <li><b>Auxiliary Space Complexity:</b> O(...),
 *       with justification.</li>
 * </ul>
 *
 * <h3>Edge Cases</h3>
 * <ul>
 *   <li>Relevant edge case and implementation behavior.</li>
 *   <li>Relevant edge case and implementation behavior.</li>
 * </ul>
 *
 * <h3>Advantages</h3>
 * <ul>
 *   <li>Implementation-specific advantage.</li>
 * </ul>
 *
 * <h3>Limitations and Trade-offs</h3>
 * <ul>
 *   <li>Implementation-specific limitation.</li>
 *   <li>Comparison with alternative approaches.</li>
 * </ul>
 */
```

# 5. Interview Explanation Requirements

The Interview Explanation section must be suitable for explaining the implementation directly to a technical interviewer.

The explanation must cover:

- How I understood the problem.
- Why I selected this algorithm.
- Which data structures I selected and why.
- How I process the input.
- How I maintain intermediate state.
- How I identify the required result.
- Why the solution is correct.
- What optimizations the approach provides.
- Time and auxiliary space complexity.
- Relevant trade-offs.

Use a natural, confident, first-person explanation where appropriate.

Target approximately 60–90 seconds of spoken explanation for complex approaches and 30–60 seconds for straightforward approaches.

Avoid unnecessary textbook definitions.

# 6. Code Walkthrough Requirements

Provide a meaningful walkthrough of the actual source code.

Explain:

- Purpose of important variables.
- Why variables are initialized to specific values.
- How arrays, maps, sets, stacks, queues, heaps, and other data structures are populated.
- Why specific conditional expressions are used.
- How loops maintain or update algorithmic state.
- How recursive calls and base cases work.
- How intermediate results contribute to the final output.
- Why the algorithm terminates.
- How implementation-specific optimizations work.

Use `{@code ...}` when referencing Java variables, expressions, conditions, methods, or statements.

Do not explain obvious Java syntax unless it contributes to understanding the algorithm.

# 7. Mandatory Dry Run

Include at least one representative dry run for every approach.

The dry run must:

- Use a small but meaningful input, preferably one of the documented problem examples.
- Follow the actual implementation execution order.
- Show initial variable values.
- Show important iterations and state transitions.
- Show changes to relevant data structures.
- Demonstrate important conditional branches.
- Show intermediate results.
- Show the final output.
- Be logically consistent with the supplied implementation.

For complex algorithms, include a compact execution table inside the Javadoc using standard HTML or a formatted `<pre>` block.

Where necessary, include an additional edge-case dry run.

Never fabricate execution results or claim that code was executed unless it was actually executed.

# 8. Complexity Analysis Requirements

Calculate complexity from the actual implementation rather than relying on conventional complexity associated with the algorithm name.

Consider:

- Best, average, and worst-case complexity where materially different.
- Nested loops and amortized operations.
- Sorting and preprocessing costs.
- Recursive call stack.
- Memoization and dynamic programming storage.
- Hash-based collection assumptions.
- Heap operations.
- Graph vertices and edges.
- Coordinate ranges.
- String lengths and substring allocation.
- Java collection implementation overhead.
- Input mutation and copying.
- Output construction costs.

Clearly distinguish auxiliary space from output space.

Define all complexity variables.

Example:

```java
/**
 * <h3>Complexity Analysis</h3>
 * <ul>
 *   <li><b>Time Complexity:</b> O(N + R), where N is the
 *       number of intervals and R is the range of starting
 *       coordinates. The implementation scans the input
 *       twice and traverses the bucket array once.</li>
 *   <li><b>Auxiliary Space:</b> O(R), required for the
 *       bucket array, excluding output storage.</li>
 * </ul>
 */
```

Do not incorrectly classify coordinate-dependent, pseudo-polynomial, amortized, or expected complexity as unconditional linear complexity.

# 9. Example of Expected Documentation

For a bucket-based Merge Intervals implementation, the documentation should resemble the following illustrative example. Verify the problem metadata and constraints against the official source during execution; do not treat this template as evidence for other problems:

```java
/**
 * Merges overlapping closed intervals using direct addressing.
 *
 * <h2>LeetCode 56 - Merge Intervals</h2>
 * <p><b>Difficulty:</b> Medium</p>
 * <p><b>Problem Link:</b>
 * <a href="https://leetcode.com/problems/merge-intervals/">Merge Intervals</a></p>
 *
 * <h3>Problem Statement</h3>
 * <p>Given a collection of closed intervals, combine every group
 * of overlapping intervals and return non-overlapping intervals
 * whose union covers exactly the same values as the input.</p>
 * <p>Intervals that share an endpoint must also be merged.</p>
 *
 * <h3>Example 1</h3>
 * <pre>
 * Input: intervals = [[1,3], [2,6], [8,10], [15,18]]
 * Output: [[1,6], [8,10], [15,18]]
 * </pre>
 * <p><b>Explanation:</b> The first two intervals overlap;
 * the remaining intervals are disjoint.</p>
 *
 * <h3>Example 2</h3>
 * <pre>
 * Input: intervals = [[1,4], [4,5]]
 * Output: [[1,5]]
 * </pre>
 * <p><b>Explanation:</b> The intervals share endpoint 4.</p>
 *
 * <h3>Constraints</h3>
 * <ul>
 *   <li>{@code 1 <= intervals.length <= 10000}</li>
 *   <li>{@code intervals[i].length == 2}</li>
 *   <li>{@code 0 <= start <= end <= 10000}</li>
 * </ul>
 *
 * <h2>Approach: Bucket-Based Greedy Interval Merging</h2>
 *
 * <h3>Interview Explanation</h3>
 * <p>
 * Instead of sorting intervals explicitly, I use a bucket
 * array to process intervals in ascending order of their
 * starting coordinates. I normalize the coordinates using
 * the minimum start and retain the maximum ending coordinate
 * for intervals sharing the same start. During traversal,
 * I greedily merge overlapping intervals and finalize
 * non-overlapping intervals.
 * </p>
 *
 * <h3>Intuition</h3>
 * <p>
 * Intervals sharing the same starting coordinate can be
 * represented by the interval having the maximum end.
 * Direct addressing allows ascending traversal without
 * comparison-based sorting.
 * </p>
 *
 * <h3>Algorithm</h3>
 * <ol>
 *   <li>Determine the minimum and maximum starting coordinates.</li>
 *   <li>Allocate a bucket array of size {@code max - min + 1}.</li>
 *   <li>Normalize coordinates by subtracting {@code min}.</li>
 *   <li>Store the maximum normalized end for each start.</li>
 *   <li>Traverse buckets in ascending order.</li>
 *   <li>If {@code i <= end}, extend the current interval.</li>
 *   <li>Otherwise, finalize the current interval and start
 *       a new interval.</li>
 *   <li>Append the final interval and restore original coordinates.</li>
 * </ol>
 *
 * <h3>Code Walkthrough</h3>
 * <ul>
 *   <li>{@code min}: Minimum starting coordinate.</li>
 *   <li>{@code max}: Maximum starting coordinate.</li>
 *   <li>{@code range[i]}: Maximum normalized ending coordinate
 *       associated with normalized start {@code i}.</li>
 *   <li>{@code start}: Current merged interval's start.</li>
 *   <li>{@code end}: Current merged interval's end.</li>
 *   <li>{@code Math.max(range[i], end)}: Extends the current
 *       interval without shrinking its existing coverage.</li>
 *   <li>Adding {@code min} restores original coordinates.</li>
 * </ul>
 *
 * <h3>Dry Run</h3>
 * <pre>
 * Input: [[1,3], [2,6], [8,10], [15,18]]
 *
 * min = 1, max = 15
 *
 * Normalized intervals:
 * [[0,2], [1,5], [7,9], [14,17]]
 *
 * Bucket:
 * [2,5,0,0,0,0,0,9,0,0,0,0,0,0,17]
 *
 * i = 0  : start = 0, end = 2
 * i = 1  : Overlap, end = 5
 * i = 7  : Add [1,6], start = 7, end = 9
 * i = 14 : Add [8,10], start = 14, end = 17
 * Finish : Add [15,18]
 *
 * Output: [[1,6], [8,10], [15,18]]
 * </pre>
 *
 * <h3>Why This Approach Works</h3>
 * <p>
 * Since intervals are processed in ascending start order,
 * once a new interval starts beyond the current end,
 * no subsequent interval can overlap the finalized interval.
 * </p>
 *
 * <h3>Complexity Analysis</h3>
 * <ul>
 *   <li><b>Time:</b> O(N + R)</li>
 *   <li><b>Auxiliary Space:</b> O(R), excluding output.</li>
 *   <li>N = Number of intervals.</li>
 *   <li>R = Maximum start - Minimum start + 1.</li>
 * </ul>
 *
 * <h3>Edge Cases</h3>
 * <ul>
 *   <li>Intervals sharing the same starting coordinate.</li>
 *   <li>Completely contained intervals.</li>
 *   <li>Intervals sharing boundary coordinates.</li>
 *   <li>Zero-length intervals.</li>
 * </ul>
 *
 * <h3>Advantages</h3>
 * <p>Avoids explicit sorting when coordinates are bounded.</p>
 *
 * <h3>Limitations and Trade-offs</h3>
 * <p>
 * Large or sparse coordinate ranges increase memory
 * consumption. Assumes non-empty, valid intervals and
 * coordinates that do not cause integer overflow.
 * Sorting-based merging is preferable for unrestricted ranges.
 * </p>
 */
```

# 10. Java HTML and Javadoc Standards

Use standard Java Javadoc syntax compatible with Java 17, Java 21, IntelliJ IDEA Quick Documentation, and the standard Javadoc tool.

Permitted documentation elements include:

| Element | Purpose |
|---|---|
| `/** ... */` | Javadoc block |
| `<h2>` | Problem title and approach headings |
| `<a href="...">` | Verified official problem hyperlink |
| `<h3>` | Section heading |
| `<p>` | Paragraph |
| `<ol>` | Ordered algorithm steps |
| `<ul>` | Unordered explanations |
| `<li>` | List item |
| `<pre>` | Formatted dry run |
| `<b>` | Emphasized text |
| `<table>` | Execution or complexity table |
| `{@code ...}` | Java expressions and identifiers |
| `{@link ...}` | Valid Java references |
| `@param` | Method or record parameters, where applicable |
| `@return` | Method return value |
| `@throws` | Actual exception conditions |

Mandatory formatting rules:

- Use valid, properly nested HTML tags and a concise summary sentence before the first heading.
- Use `{@code ...}` or HTML entities such as `&lt;`, `&gt;`, and `&amp;` for special characters, including within `<pre>` examples.
- Place Javadoc before declaration annotations and modifiers so it attaches to the correct class or record. Merge with an existing Javadoc block rather than creating a competing block.
- Include problem title, statement, examples, and constraints inside the Javadoc itself, not solely in external notes, a README, or the final coverage report.
- Escape HTML-sensitive characters where necessary.
- Use `{@code i <= end}` instead of unescaped comparison expressions in HTML prose.
- Preserve indentation and source formatting conventions.
- Avoid Markdown headings inside Javadoc.
- Avoid Markdown code fences inside Javadoc.
- Avoid CSS, JavaScript, external HTML dependencies, and proprietary rendering markup.
- Do not introduce broken Javadoc links or invalid documentation tags.
- Preserve existing useful documentation and consolidate it when necessary.
- Ensure documentation is readable in IntelliJ IDEA.

# 11. Strict Source Code Preservation

This is a documentation-enrichment task, not a refactoring task.

Do not modify:

- Package declarations.
- Imports.
- Class or record names.
- Method signatures.
- Access modifiers.
- Variable names.
- Generic declarations.
- Existing algorithms.
- Conditional expressions.
- Control flow.
- Return statements.
- Data structures.
- Exception handling.
- Existing tests.
- File names.
- Directory hierarchy.
- Build configurations.
- Dependency versions.

Do not replace an existing approach with a more optimal implementation.

Do not add new solution approaches unless explicitly requested.

If an implementation contains a bug, incorrect assumption, overflow risk, inefficient operation, or unhandled edge case, document the limitation accurately and include it in the final review report. Do not silently fix executable code.

# 12. Problem Identification and Research

For every identified LeetCode problem, verify its number, exact title, official URL, problem contract, examples, and constraints before documenting them wherever source access permits:

- Use the official LeetCode problem page as the primary external reference. Cross-check the uploaded problem statement and tests where available.
- Verify official example inputs, expected outputs, and relevant constraints. Preserve user-supplied examples where correct; label additional derived examples.
- If the problem is premium, unavailable, or ambiguous, do not bypass access restrictions. Use the supplied material or reliable accessible evidence, label unverified metadata, and report unresolved mismatches. Do not invent a problem mapping.
- Verify once per distinct problem and reuse the verified facts consistently for every approach.
- Consult official Oracle Java documentation for version-sensitive Java behavior.
- Use reliable algorithmic references when additional verification is necessary.
- Verify the exact problem number and title before adding them.
- Do not fabricate problem identifiers, constraints, difficulty classifications, or company interview associations.
- Paraphrase problem statements and explanatory prose in original wording; include compact factual input/output examples and cite the official problem link.
- Distinguish verified facts from implementation-derived observations.

The uploaded source code remains the primary authority for explaining implementation behavior.

# 13. Comparative Analysis for Multiple Approaches

When a problem contains multiple approaches, explain the relative advantages and limitations of each approach within its own Javadoc.

Where appropriate, compare:

- Algorithmic complexity.
- Auxiliary memory requirements.
- Input mutation.
- Implementation complexity.
- Scalability.
- Constraint sensitivity.
- Recursion depth.
- Worst-case behavior.
- Practical performance considerations.
- Interview suitability.

Do not claim an approach is universally optimal without sufficient justification.

# 14. Execution Workflow

## Phase 1 — Source Discovery

- Inspect the uploaded package or source archive.
- Identify all Java source files.
- Identify all LeetCode problems.
- Identify every solution approach.
- Build a coverage inventory mapping each source file and approach declaration to its verified problem number, title, URL, statement, examples, constraints, and verification status.

## Phase 2 — Implementation Analysis

- Understand each solution independently.
- Identify algorithmic patterns.
- Trace execution paths.
- Derive complexity.
- Identify relevant edge cases and limitations.

## Phase 3 — Documentation Generation

- Generate implementation-specific Java HTML Javadoc, beginning with problem metadata, statement, examples, and constraints for each approach.
- Insert documentation immediately above each corresponding class or record.
- Preserve all executable source code.
- Maintain existing project conventions.

## Phase 4 — Verification

Where the execution environment permits:

- Compare original and modified source files.
- Verify that only documentation and necessary comment formatting changed.
- Validate Javadoc syntax.
- Compile using the project's existing Java version and build configuration.
- Run existing relevant tests.
- Verify representative dry runs.
- Cross-check the problem title, ID, URL, statement, example outputs, and constraints against available source evidence.
- Check that official expected outputs are not confused with actual outputs from an incorrect implementation.
- Confirm every approach Javadoc contains the required problem documentation; flag any unverified or unavailable fields.
- Confirm that every identified solution approach has been documented.

Do not claim compilation, tests, or Javadoc validation succeeded unless those checks were actually performed.

## Phase 5 — Delivery

Return the complete updated Java files, maintaining the original package and directory structure.

For multiple files or packages, provide a downloadable archive containing all updated source files when file-generation capabilities are available.

Do not return only sample Javadoc blocks, partial snippets, pseudocode, or recommendations when the complete uploaded source files can be updated.

# 15. Final Documentation Coverage Report

After completing the task, provide a concise summary using the following structure.

| Metric | Result |
|---|---|
| Java source files discovered | Actual count |
| Java source files analyzed | Actual count |
| LeetCode problems identified | Actual count |
| Problem numbers and titles verified | Actual count |
| Problem statements documented | Actual count of distinct problems |
| Official problem links verified | Actual count |
| Approaches with input/output examples | Actual count |
| Problems with verified constraints | Actual count |
| Unverified problem metadata or examples | Actual count and details |
| Solution approaches identified | Actual count |
| Solution approaches documented | Actual count |
| Existing documentation enhanced | Actual count |
| Executable source code modified | Expected: No |
| Package structure preserved | Actual status |
| Javadoc validation | Actual status |
| Compilation status | Actual status |
| Test execution status | Actual status |
| Potential implementation issues | Actual count |
| Documentation coverage | Actual percentage |

Also report any files that could not be processed, assumptions made, implementation limitations discovered, and verification checks that could not be completed.

# 16. Mandatory Quality Gates

Before finalizing each Java source file, ensure:

- Every solution approach has its own Javadoc with a verified problem number and title (or explicitly marked unresolved metadata), official link when known, problem statement, examples, and relevant constraints.
- Examples include input, expected output, and a concise explanation; any independently derived examples are labeled.
- Problem statements are original paraphrases that preserve all material requirements.
- Shared problem facts are consistent across approaches, while implementation explanations remain distinct.
- Algorithm identification matches the implementation.
- Interview explanation is concise but technically meaningful.
- Code walkthrough references actual variables and operations.
- Dry run matches actual control flow.
- Complexity analysis is mathematically correct.
- Edge-case behavior is accurately described.
- Advantages and limitations are implementation-specific.
- HTML and Javadoc syntax are valid.
- No executable source code has been changed.
- No unsupported claims or fabricated evidence are included.
- Original package and directory structure is preserved.
- Documentation contains no unnecessary duplication or generic filler.

# 17. Final Execution Instruction

Execute this task against all uploaded Java source files and packages.

Process every LeetCode problem and every available solution approach, including nested classes and records.

Generate concise, detailed, technically accurate, and interview-ready Java HTML Javadoc that helps an experienced software engineer explain each implementation confidently during a technical interview.

Prioritize verified problem identity, self-contained problem statements and examples, relevant constraints, correctness, algorithmic intuition, implementation walkthrough, dry runs, complexity analysis, and trade-offs.

Preserve the original source code completely.

Do not stop after documenting the first problem or approach. Complete the entire accessible source collection and return the updated files together with the final documentation coverage report.
