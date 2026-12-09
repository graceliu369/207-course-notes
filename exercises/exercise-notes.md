# Notes on the course exercises

## Reading the repository

The Maven `exercises` profile includes the exercise modules in the build. At the repository root, `mvn -P exercises test` runs their tests. The ordinary build covers the examples under `code/`. The cleanup exercise also has a style check, which can be run on its own with `mvn -P exercises -pl exercises/ex05-cleanup checkstyle:check`.

In Git, `git diff` shows unstaged changes and `git diff --staged` shows what the next commit will contain. A commit records that snapshot locally. Pushing the branch publishes its commits together, with their individual messages and file changes.

## Java fundamentals

- **ex01 · Odd-index sum.** Start at index 1 and move two positions per iteration. In `[5, 8, 3, 4]` the selected values are 8 and 4, giving 12. A one-element array has no selected index.
- **ex02 · First letters.** A word starts at index zero or just after a space. Reading a Unicode code point at each such position preserves an initial that occupies two Java `char` values.
- **ex03 · Aliasing.** If two variables refer to the same array, adding 10 to an element through one variable changes what the other reads. `addCopy` first allocates an independent array and runs the same addition on that copy.
- **ex04 · Digit sum.** For −123, successive remainders are −3, −2 and −1. Their absolute values sum to 6. Taking the absolute value of each small remainder also handles `Integer.MIN_VALUE`, whose positive magnitude cannot fit in an `int`.
- **ex05 · Rectangle cleanup.** Scaling a 3-by-4 rectangle by 2 gives a 6-by-8 rectangle, so its area grows from 12 to 48. This checks that cleanup preserves both dimensions. Checkstyle separately checks the code and Javadoc conventions.

## Classes and user interfaces

- **ex06 · Overloading.** Starting with seed 3, `hash('A')` returns 26 and stores 65. The next `hash(9)` returns that previous seed, 65. The argument type determines which overload runs.
- **ex07 · Point equality.** Two separately constructed points at (3, 4) compare equal and must have equal hash codes so either can look up the same key in a hash map. A hash collision alone cannot establish equality.
- **ex08 · Comparing words.** `"cat"` and `"owl"` compare as zero because both have length three. Sorting by this comparison groups by length and imposes no alphabetical tie-breaker.
- **ex09 · Robot IDs.** The constructor captures the class-wide count as the new robot's ID, then increments the count. Creating the next robot changes the shared count while the first robot keeps its original ID.
- **ex10 · Swing.** A button click increments the counter once and refreshes its label. The registration form uses three stacked rows with one labelled field in each of the first two and both buttons centred in the third. The chapter's separate Cancel listener clears both text fields.

## Files, types and collections

- **ex11 · Number triangle.** Build each new row once. Adjacent parents receive references to the same middle child, so going left then right reaches the very same node as going right then left. An empty path selects the root.
- **ex12 · Java gotchas.** `this.name = name` selects the field on the left. Cloning each non-null row makes a two-dimensional copy independent. Boxed integers are compared by value so equality holds outside the small-integer cache.
- **ex13 · Generics.** A `Box<String>` can store a string without a cast on retrieval. The generic maximum uses `compareTo` and returns the first argument on a tie, including when two distinct objects compare equally.
- **ex14 · Iterators.** Each call to `iterator()` creates its own position. Advancing one iterator to Monday leaves a second at Sunday. After Saturday, `hasNext()` is false and `next()` throws `NoSuchElementException`.

## Design, refactoring and regular expressions

- **ex15 · Dependency inversion.** `Manager` stores the supplied `IWorker` and delegates to its `work()` method. A test can supply a worker with a distinctive return value to verify that the manager used that exact dependency.
- **ex16 · Strategy.** A navigator can first give driving directions and then transit directions for the same destination. Changing its `DirectionGenerator` selects the algorithm while keeping the same navigator instance.
- **ex17 · Refactoring.** The temperature factories put the input unit in the call site. For example, `fromFahrenheit(32)` stores 0 °C. In the order summary, a single $200 item counts as premium and gets no discount. The thresholds for “premium” and “discount” are separate rules, and the report must preserve both.
- **ex18 · Regex.** A validator matches the whole input. Extraction uses `find()` repeatedly within a passage. For `CSC207H1F`, group 0 is the entire code and group 1 is `207`. Email masking replaces matched addresses and preserves the surrounding text.

The [design answers](design-answers.md) cover the written tasks and link to both UML diagrams.

## Connecting the readings

In the library example, the frontend handles a member's request, the use-case interactor decides whether a hold can be placed, and a data adapter persists the queue. An integrator wires the three pieces together. This division lets a test exercise the hold rule without requiring a window or a live database.

The registration form illustrates the embedded ethics reading. A label drawn next to a text field gives a visual cue. Associating the label with the field also exposes that relationship to assistive software. A similar issue arises when a room-booking form communicates unavailability only through colour. A text explanation can help a student understand why a booking failed and select another slot.
