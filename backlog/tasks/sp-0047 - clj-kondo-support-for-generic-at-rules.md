---
id: SP-0047
title: "clj-kondo support for generic at-rules"
status: Idea
labels: ["clj-kondo"]
milestone: m-3
dependencies: ["SP-0041", "SP-0042"]
created_date: "2026-12-28"
updated_date: "2026-12-28"
references: []
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->

### Problem

The exported hook resolves the auto-imported `at-*` symbols. With generic at-rules, a new rule is a string and needs
nothing, but the compatibility functions still need to resolve.

### Fix

Update the hook and the exported config for 3.0, and lint fixtures that use a string at-rule and each compatibility
function.

<!-- SECTION:DESCRIPTION:END -->
