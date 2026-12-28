---
id: SP-0036
title: "Pretty CSS output by default"
status: Next
labels: ["feature"]
milestone: m-1
dependencies: []
created_date: "2026-12-28"
updated_date: "2026-12-28"
references: []
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->

### Problem

With `:pretty-print? false`, Garden runs its ClojureScript compressor, which scans the CSS one character at a time with
up to 12 regexes per character. Compact output is 5-8x slower than pretty output: a first mount takes 72-373 µs instead
of 12-64 µs. Release builds use compact output for every first mount and every new param value. The CSS goes into a
`<style>` tag, so compact output saves nothing that matters.

### Fix

Default `:pretty-print?` to true on every platform. Whitespace in the generated CSS changes, nothing else. Not needed
in 3.0, whose emitter has no compressor (m-3).

<!-- SECTION:DESCRIPTION:END -->
