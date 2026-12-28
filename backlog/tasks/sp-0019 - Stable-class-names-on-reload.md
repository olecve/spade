---
id: SP-0019
title: "Stable class names on reload"
status: Idea
labels: ["feature", "upstream-candidate"]
milestone: m-1
created_date: "2026-12-25"
updated_date: "2026-12-28"
references: []
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->

### Problem

Since #3, re-evaluating a namespace in development gives its styles a new `-SPD…` suffix, and the old style tags stay
on the page.

### Fix

Dev builds have namespace-qualified names that never collide, so skip the suffix when `goog.DEBUG` is set. On the JVM,
namespace-qualified var names would avoid the collision without a suffix.

<!-- SECTION:DESCRIPTION:END -->
