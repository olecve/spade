---
id: SP-0040
title: "CSS emitter core: rules, selectors and declarations"
status: Idea
labels: ["feature"]
milestone: m-3
dependencies: ["SP-0038", "SP-0039", "SP-0059"]
created_date: "2026-12-28"
updated_date: "2026-12-28"
references: []
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->

### Problem

Spade needs to turn style data into CSS without Garden.

### Fix

`spade.css`, following the spec:

- Rule vectors: several selectors in one vector, nesting as a cartesian product, and `&` in keywords and strings.
- Declaration maps: nested maps become prefixed properties, seqs and several maps flatten, `nil` values are omitted.
- Values: keywords and numbers as written, a vector as a comma list, a nested vector as a space list.
- Output: pretty and compact, both by string joins.

<!-- SECTION:DESCRIPTION:END -->
