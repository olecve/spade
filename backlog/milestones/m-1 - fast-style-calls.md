---
id: m-1
title: "Fast style calls"
---

## Description

A style call costs a map lookup, not a CSS compile. In builds where `goog.DEBUG` is true, which includes dev and test
builds, every call compiles the style again with Garden. In a benchmark that takes 12-790 µs per call, against 0.08 µs
when the compiled CSS is reused. Every call also allocates a `Var` and an 8-entry metadata map, which also adds about
460 bytes per style to an `:advanced` bundle. Compact output goes through Garden's compressor, which is 5-8x slower
than pretty output.

### When it is ready

- A style compiles once, and again only when its factory is redefined, so hot reload keeps working.
- Calls allocate no `Var`, and `:advanced` bundles drop the per-style metadata.
- First mounts skip Garden's compressor.
- Dev names stay stable across reloads (SP-0019), now that reuse is safe.

### Task order

1. SP-0034 read the per-style flag when the macro expands. Small, and it removes the per-call `Var`.
2. SP-0035 compile once unless the factory changed, with a redefinition test.
3. SP-0036 pretty output by default, and SP-0037 the README note on compile flags.
4. SP-0019 stable names on reload.
