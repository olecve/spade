---
id: SP-0038
title: "Write the CSS emitter spec"
status: Done
labels: ["docs"]
milestone: m-3
dependencies: []
created_date: "2026-12-28"
updated_date: "2026-12-28"
references: ["https://github.com/olecve/spade/pull/15"]
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->

### Problem

Dropping Garden needs a written contract before code: which style forms the emitter accepts, how each one renders,
how at-rules work without code for each rule, and how compatibility is checked.

### Fix

`docs/css-emitter-spec.md`: data model, selectors, declarations and values, generic at-rules, keyframes, CSS variables,
output formats, compatibility functions, errors, and the test plan. Garden 1.3.10 output for each core case is recorded
in it as the reference.

<!-- SECTION:DESCRIPTION:END -->
