---
id: SP-0018
title: "Remove the declare-style :no-args method that never runs"
status: Idea
labels: ["bug", "upstream-candidate"]
milestone: m-0
created_date: "2026-12-25"
updated_date: "2026-12-28"
references: []
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->

### Problem

The dispatch function of `declare-style` in `src/spade/core.cljc` returns `:static`, `:variadic`, `:default` or
`:destructured`, never `:no-args`. The `:no-args` method is dead code.

### Fix

Remove the method, or make the dispatch return `:no-args` for empty params if that path is still wanted. Check with
the existing tests that empty-params styles go through `:default`.

<!-- SECTION:DESCRIPTION:END -->
