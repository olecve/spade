---
id: SP-0008
title: "Read :composes from every top-level map of a style"
status: Done
labels: ["bug", "upstream-candidate"]
created_date: "2026-10-27"
updated_date: "2026-10-27"
references: ["https://github.com/olecve/spade/pull/9"]
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->

### Problem

Spade read `:composes` only from the first form, and only when that form was a map written in the style. A style that
started with a shared map, for example `(defclass x [] shared {:composes [(base)] ...})`, silently dropped the
composition.

### Done

`:composes` works in any top-level map, also in a map from a var or a function call.

<!-- SECTION:DESCRIPTION:END -->
