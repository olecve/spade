---
id: SP-0013
title: "Support at-container and at-starting-style"
status: Next
labels: ["feature", "clj-kondo", "upstream-candidate"]
created_date: "2026-12-25"
updated_date: "2026-12-25"
references: []
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->

### Problem

Spade auto-imports only `at-font-face`, `at-import`, `at-media` and `at-supports`, and wraps only `at-media` so that it
applies to the class itself. Container queries (`@container`) and `@starting-style` need the same treatment.

### Fix

- Add `at-container` and `at-starting-style` to `auto-imported-at-form?` in `src/spade/core.cljc`, and wrap them like
  `at-media`.
- Add both to `auto-imported-at-rules` in the exported clj-kondo hook
  (`resources/clj-kondo.exports/net.dhleong/spade/hooks/styles.clj`).
- Tests for both at-rules, in a class and in a global style.

<!-- SECTION:DESCRIPTION:END -->
