---
id: SP-0049
title: "Clear errors when a macro expands"
status: Idea
labels: ["feature", "upstream-candidate"]
milestone: m-4
dependencies: []
created_date: "2026-12-28"
updated_date: "2026-12-28"
references: []
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->

### Problem

`(defclass bad {:color "red"})` fails with `Assert failed: (or (vector? params) (nil? params))`. A bad `:composes` item
fails only at runtime, as `Invalid argument to :composes key::not-a-class`, with no space after the colon. A `nil` in
`:composes`, for example from `(when x (s))`, throws.

### Fix

Name the macro and the style and say what was expected: "defclass `bad`: expected a params vector after the name or
docstring, got a map". Check literal `:composes` items when the macro expands. Ignore `nil` and `false` in
`:composes`. The clj-kondo hook reports the same params error.

<!-- SECTION:DESCRIPTION:END -->
