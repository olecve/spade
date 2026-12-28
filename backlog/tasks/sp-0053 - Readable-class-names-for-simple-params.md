---
id: SP-0053
title: "Readable class names for simple params"
status: Idea
labels: ["feature"]
milestone: m-4
dependencies: ["SP-0027"]
created_date: "2026-12-28"
updated_date: "2026-12-28"
references: []
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->

### Problem

A param style's class name ends in a hash, so `(v :s)` gives `v_-1664949288`, which says nothing in the dev tools.

### Fix

Keyword, boolean and small integer params give names such as `v_s` and `sel_true`. Strings and other values keep the
hash. Class names change, so note it in the CHANGELOG.

<!-- SECTION:DESCRIPTION:END -->
