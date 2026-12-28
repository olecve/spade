---
id: SP-0057
title: "Design: static CSS export for parameterless styles"
status: Idea
labels: ["feature"]
milestone: m-4
dependencies: ["SP-0019"]
created_date: "2026-12-28"
updated_date: "2026-12-28"
references: []
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->

### Problem

Styles without params compile at runtime on first mount, although their CSS is fixed. Server-side rendering and first
paint would benefit from a stylesheet built ahead of time, as Ornament and shadow-css do.

### Fix

Register parameterless factories, and add a JVM function that renders them all to one file. Class names must match
between that file and the browser build, which needs stable names (SP-0019).

<!-- SECTION:DESCRIPTION:END -->
