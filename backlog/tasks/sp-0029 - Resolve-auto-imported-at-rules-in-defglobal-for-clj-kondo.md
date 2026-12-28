---
id: SP-0029
title: "Resolve auto-imported at-rules in defglobal for clj-kondo"
status: Idea
labels: ["bug", "clj-kondo"]
milestone: m-0
dependencies: []
created_date: "2026-12-28"
updated_date: "2026-12-28"
references: []
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->

### Problem

The exported clj-kondo config excludes only `at-media` for `defglobal`. `(defglobal g (at-supports ...))` and
`(defglobal g (at-font-face ...))` lint as "Unresolved symbol". #10 fixed this only for the macros with a hook.

### Fix

Exclude every auto-imported at-rule for `defglobal`, from the same list the hook uses, and lint a fixture with each.

<!-- SECTION:DESCRIPTION:END -->
