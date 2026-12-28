---
id: SP-0037
title: "Document compile flags for test builds"
status: Idea
labels: ["docs"]
milestone: m-1
dependencies: []
created_date: "2026-12-28"
updated_date: "2026-12-28"
references: []
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->

### Problem

Until SP-0035 ships, a test suite that renders many styled components spends much of its time compiling CSS on every
render. The README does not mention `*css-compile-flags*`. The per-style metadata is `:always-compile-css`, without the
`?` the flag has.

### Fix

Document `*css-compile-flags*`, the recommended setting for test builds (`{:pretty-print? true :always-compile-css?
false}`), and the `^:always-compile-css` metadata.

<!-- SECTION:DESCRIPTION:END -->
