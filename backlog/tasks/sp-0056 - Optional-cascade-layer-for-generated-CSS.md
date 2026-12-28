---
id: SP-0056
title: "Optional cascade layer for generated CSS"
status: Idea
labels: ["feature"]
milestone: m-4
dependencies: ["SP-0041"]
created_date: "2026-12-28"
updated_date: "2026-12-28"
references: []
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->

### Problem

Generated styles and static stylesheets compete by specificity and order, which depends on when a style mounts.

### Fix

`configure! {:layer "spade"}` wraps all generated CSS in `@layer spade { ... }`, so a page can order it against its
other CSS with one `@layer` statement. Cheap with generic at-rules (m-3).

<!-- SECTION:DESCRIPTION:END -->
