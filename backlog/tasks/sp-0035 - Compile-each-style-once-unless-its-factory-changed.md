---
id: SP-0035
title: "Compile each style once unless its factory changed"
status: Next
labels: ["feature", "upstream-candidate"]
milestone: m-1
dependencies: ["SP-0034"]
created_date: "2026-12-28"
updated_date: "2026-12-28"
references: []
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->

### Problem

`*css-compile-flags*` sets `:always-compile-css?` to `goog.DEBUG`, so every call in a debug build runs the factory and
a full Garden compile. Measured per call in ClojureScript `:advanced`:

| Case | µs per call |
| --- | --- |
| Reused CSS, no params | 0.15 |
| Reused CSS, with `:composes` | 0.82 |
| Always compile, pretty, small or medium style | 12 or 64 |
| Always compile, compact, small or medium style | 72 or 373 |

The flag exists for hot reload. A style with `:composes` also rebuilds its class string on every call.

### Fix

Keep the factory, the composed class string and the attrs map in the mounted `info`. `ensure-style!` reuses the info
unless the style has `^:always-compile-css`, or the flag is on and the stored factory is not `identical?` to the
current one. A reload redefines the factory, so hot reload keeps working. A prototype gives 0.08 µs per call in every
case above and passes `lein test`.

### Tests

A redefinition test: redefine a style's factory and check that the next call compiles again.

<!-- SECTION:DESCRIPTION:END -->
