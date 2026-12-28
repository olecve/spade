---
id: SP-0058
title: "Reorganize the tests by area and run them on both platforms"
status: Done
labels: ["tests"]
milestone: m-0
dependencies: []
created_date: "2026-12-28"
updated_date: "2026-12-28"
references: ["https://github.com/olecve/spade/pull/16"]
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->

### Problem

Most tests are in `test/spade/core_test.cljs`, which runs only in ClojureScript. `jvm_test.clj` has a few JVM tests.
So a bug that shows only on the JVM goes unnoticed: a style with `at-media` throws `ClassNotFoundException` there
(SP-0028), and no test caught it. One large file also makes it hard to see what is covered.

### Fix

Split the tests into `.cljc` files by area, so each runs on the JVM and in ClojureScript: classes and attrs, naming,
composition, CSS variables, at-rules, keyframes, global styles, docstrings. Browser-only tests stay in `.cljs`. A
shared helper renders a style to CSS with fixed compile flags, so expected strings are the same on both platforms.

The change moves tests and makes them run on both platforms. It adds no new cases, so the number of assertions stays
the same on ClojureScript and grows on the JVM. New tests from later tasks go into these files.

<!-- SECTION:DESCRIPTION:END -->
