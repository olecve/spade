---
id: SP-0059
title: "Port Garden's compiler tests as characterization tests"
status: Done
labels: ["tests"]
milestone: m-0
dependencies: ["SP-0058"]
created_date: "2026-12-28"
updated_date: "2026-12-28"
references: ["https://github.com/olecve/spade/pull/17"]
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->

### Problem

Spade 3.0 replaces Garden with its own emitter (m-3). Spade's tests cover only the style forms spade adds. The rules,
values, `&` and at-rules come from Garden, and nothing in spade pins how they render today. Without that, the emitter
can change output with no failing test.

### Fix

Port the relevant parts of Garden's `compiler_test.cljc` (render-css, at-media, at-supports, parent selectors,
at-rules, at-container, flags) and `stylesheet_test.cljc` into `test/spade/garden/`. Leave out colors, units,
arithmetic, selector helpers and `garden.def`, which the emitter spec lists as non-goals. On 2.0.x the tests run
through `spade.runtime/compile-css` and pass against Garden. In 3.0 the same tests run against the emitter, and each
intended difference from `docs/css-emitter-spec.md` changes its expected output with a reference to the spec's table.

Garden is distributed under the Eclipse Public License, like spade. The ported files keep a header that credits
Garden's authors.

<!-- SECTION:DESCRIPTION:END -->
