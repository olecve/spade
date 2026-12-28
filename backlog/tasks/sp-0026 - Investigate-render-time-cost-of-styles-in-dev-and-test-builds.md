---
id: SP-0026
title: "Investigate render-time cost of styles in dev and test builds"
status: Done
labels: ["feature", "upstream-candidate"]
created_date: "2026-12-25"
updated_date: "2026-12-28"
references: []
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->

### Problem

`spade.runtime/ensure-style!` runs every time a style function is called, so on every render. In ClojureScript,
`*css-compile-flags*` sets `:always-compile-css?` and `:pretty-print?` to `goog.DEBUG`. Every dev or test build has
`goog.DEBUG` true, so each render compiles the style with Garden again, pretty-printed, even when nothing changed. The DOM
container then compares the new CSS with the old and skips the write, so the compile is the only cost, and it is paid in
full.

A large ClojureScript test suite that renders many styled components can spend a big share of its CPU time in Garden
because of this. Setting `*css-compile-flags*` to `{:pretty-print? false :always-compile-css? false}` before the tests
removes that cost, but each project has to find this out on its own.

### Why

The flag exists for hot reload: after a namespace is evaluated again, the style must show the new CSS. Since #3 a
re-evaluated style factory gets a new name (with a `-SPD…` suffix), so it is not mounted yet and compiles anyway. The flag
may now only matter when a style reads a value that changes without its own namespace being evaluated again.

### To investigate

- Measure the cost per call of `ensure-style!` cached, always compiled, and always compiled and pretty-printed, in the
  browser and on the JVM, with a small benchmark in `dev/`.
- Compile again only when the factory changed: keep the factory in the mounted `info` and compare it with `identical?`.
  A reload gives a new factory, so this keeps hot reload working and compiles each style once otherwise. Check how this
  fits SP-0019, which would keep names stable on reload.
- Decide the default of `:always-compile-css?`, and whether `:pretty-print?` should stay on for `goog.DEBUG`. Keep the
  `:always-compile-css` metadata for a style that reads changing values.
- Check whether `(meta (var ~class-name))` in the generated style function allocates a `Var` and its metadata map on every
  call in ClojureScript. The `:always-compile-css` metadata is known when the macro expands, so it can be read there.
- `compose-names` builds the class string on every call for a style with `:composes`. It could be computed once and kept
  in `info`.
- The `memoize` around each style name function grows without limit for styles called with many different params.

### Notes

Document the test-build setting in the README in any case, so users find it before they profile.

### Result

Investigated with benchmarks on the JVM and in ClojureScript (Node, `:none` and `:advanced`). The findings became
tasks in m-1:

- SP-0034: each call allocates a `Var` and an 8-entry metadata map, which also costs about 51 bytes gzip per style in
  an `:advanced` bundle.
- SP-0035: always-compile costs 12-790 µs per call against 0.15-0.82 µs when the CSS is reused. Compiling again only
  when the factory changed brings every case to about 0.08 µs and keeps hot reload.
- SP-0036: Garden's compact output is 5-8x slower than pretty output.
- SP-0037: until then, the README should document the compile flags for test builds.

`memoize` around the name functions stays: without it a param call costs 0.73 µs instead of 0.48 µs, and it grows at
the same rate as the mounted styles.

<!-- SECTION:DESCRIPTION:END -->
