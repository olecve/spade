---
id: SP-0044
title: "Golden output tests for the emitter"
status: Idea
labels: ["tests"]
milestone: m-3
dependencies: ["SP-0040"]
created_date: "2026-12-28"
updated_date: "2026-12-28"
references: []
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->

### Problem

The emitter replaces a library whose output users depend on. Without exact expected strings, a difference shows up
only in a browser.

### Fix

One test per rule of the spec, each with the exact pretty and compact CSS. Build on the Garden tests ported in SP-0059, and start from the Garden 1.3.10 output recorded
in the spec, and mark every intended difference, such as omitted `nil` values.

<!-- SECTION:DESCRIPTION:END -->
