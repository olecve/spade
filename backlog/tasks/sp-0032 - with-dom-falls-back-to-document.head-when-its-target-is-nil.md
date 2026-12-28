---
id: SP-0032
title: "with-dom falls back to document.head when its target is nil"
status: Idea
labels: ["bug", "upstream-candidate"]
milestone: m-0
dependencies: []
created_date: "2026-12-28"
updated_date: "2026-12-28"
references: []
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->

### Problem

`DomStyleContainer.mount-style!` (`src/spade/container/dom.cljs`) resolves the target as
`(or (when (ifn? t) (t)) t (.-head js/document))`. When `t` is a function that returns nil, for example a ref that is
not set yet, it falls through to `t` itself and calls `.appendChild` on the function.

### Fix

Call the function once and fall back to `document.head` when it returns nil. A test with a target function that
returns nil.

<!-- SECTION:DESCRIPTION:END -->
