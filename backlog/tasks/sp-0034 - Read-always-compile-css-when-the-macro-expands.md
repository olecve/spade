---
id: SP-0034
title: "Read always-compile-css when the macro expands"
status: Next
labels: ["feature", "upstream-candidate"]
milestone: m-1
dependencies: []
created_date: "2026-12-28"
updated_date: "2026-12-28"
references: []
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->

### Problem

Each generated style function calls `(meta (var ~class-name))` on every call, only to read `:always-compile-css`. In
ClojureScript that allocates a `cljs.core.Var`, a closure and an 8-entry map (`:ns :doc :file :line :column :name
:test :arglists`) on every call, also under `:advanced`. The map literal also stays in the bundle: 500 generated
styles measured 87.5 KB gzip with it and 61.9 KB without it, about 51 bytes gzip per style.

### Fix

Read the flag from `(meta class-name)` when the macro expands and emit a boolean. Five call sites in `core.cljc`.

<!-- SECTION:DESCRIPTION:END -->
