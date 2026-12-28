---
id: m-0
title: "Correct CSS output"
---

## Description

Every style produces the CSS it describes. Today some inputs give wrong CSS with no error: two param values can share
one class, `at-supports` inside a class loses its selector, a CSS variable inside `calc` or `str` prints a record
object, and an alternate container misses styles that another container mounted first.

### When it is ready

- Different params always give different classes, or the same class with the same CSS.
- Every auto-imported at-rule applies to the class it is written in, including `at-container` and `at-starting-style`.
- A CSS variable works anywhere a string works, including `calc(...)`.
- The JVM compiles styles with at-rules without extra requires, and clj-kondo resolves them in every macro.
- The containers and the naming rules have tests.

### Task order

1. SP-0015 and SP-0016: the two test fixes, so the tests check what they say (done).
2. SP-0058 tests by area on both platforms, then SP-0059 Garden's compiler tests, so later fixes land in the right
   file and the rendering is pinned.
3. SP-0027 param collisions, the only bug that changes CSS for existing styles.
4. SP-0013 at-rules and the `at-supports` wrap, with SP-0028 and SP-0029 for the JVM and clj-kondo.
5. SP-0030 CSS variables as plain strings.
6. SP-0031, SP-0032 and SP-0017 for the containers, then SP-0033 tests and SP-0018 clean-up.
