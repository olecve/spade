---
id: SP-0042
title: "Keep the at-* functions as compatibility helpers"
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

Existing styles call `at-media` with map queries, `at-supports`, `at-font-face`, `at-import` and `at-keyframes`.

### Fix

Small functions with the same arguments that return the generic at-rule data of SP-0041. `at-media` keeps Garden's
map-to-query rules, for example `{:screen true :min-width "1px"}` gives `screen and (min-width: 1px)`.

<!-- SECTION:DESCRIPTION:END -->
