---
id: SP-0041
title: "Generic at-rules from @ selector strings"
status: Idea
labels: ["feature"]
milestone: m-3
dependencies: ["SP-0040"]
created_date: "2026-12-28"
updated_date: "2026-12-28"
references: []
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->

### Problem

Each at-rule needs its own function in Garden and in spade's auto-import list, so a new CSS at-rule needs code changes
in two libraries.

### Fix

A selector string that starts with `@` is an at-rule. Inside a rule, its maps are declarations of the enclosing
selector and its vectors are nested rules, as in CSS nesting: this covers `@media`, `@supports`, `@container`,
`@starting-style`, `@layer` and `@scope` with no code for each. At the top level, its map holds descriptors, which
covers `@font-face`, `@property` and `@counter-style`. An at-rule with no body is a statement, such as `@import` or
`@layer a, b`.

<!-- SECTION:DESCRIPTION:END -->
