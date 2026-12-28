---
id: SP-0043
title: "Keyframes in the emitter"
status: Idea
labels: ["feature"]
milestone: m-3
dependencies: ["SP-0041"]
created_date: "2026-12-28"
updated_date: "2026-12-28"
references: []
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->

### Problem

`@keyframes` is the one at-rule whose children are frames, not rules of the enclosing selector. `defkeyframes` builds
it today with `garden.stylesheet/at-keyframes`.

### Fix

Render `@keyframes` frames directly, and drop the work-around for `[:& ...]` inside keyframes that newer Garden needs.

<!-- SECTION:DESCRIPTION:END -->
