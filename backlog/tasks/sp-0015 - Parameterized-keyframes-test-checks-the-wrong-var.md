---
id: SP-0015
title: "Parameterized keyframes test checks the wrong var"
status: Done
labels: ["bug", "tests"]
milestone: m-0
created_date: "2026-12-25"
updated_date: "2026-12-28"
references: ["https://github.com/olecve/spade/pull/13"]
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->

### Problem

In `test/spade/core_test.cljs`, the parameterized `defkeyframes` test asserts `(fn? key-frames)` where it means
`(fn? parameterized-key-frames)`. The check passes whatever `parameterized-key-frames` is.

### Fix

Assert on `parameterized-key-frames`.

<!-- SECTION:DESCRIPTION:END -->
