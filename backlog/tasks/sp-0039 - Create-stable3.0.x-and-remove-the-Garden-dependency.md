---
id: SP-0039
title: "Create stable/3.0.x and remove the Garden dependency"
status: Idea
labels: ["build", "fork-only"]
milestone: m-3
dependencies: ["SP-0038"]
created_date: "2026-12-28"
updated_date: "2026-12-28"
references: []
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->

### Problem

Removing Garden changes a dependency and can change output whitespace, so it does not belong in the 2.0.x line.

### Fix

Create `stable/3.0.x` from `stable/2.0.x` after m-2. Remove `garden` from `project.clj` once the emitter covers every
style form, and set the version to `3.0.0-SNAPSHOT`. CI runs on `stable/**`, so it covers the new branch.

<!-- SECTION:DESCRIPTION:END -->
