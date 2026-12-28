---
id: SP-0027
title: "Different params must never share a class name"
status: Next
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

`build-style-name` (`src/spade/util.cljc`) names a parameterized style `<name>_<(hash params)>`. Two different params
with the same hash share one class and one `<style>` tag:

- `(colored "Aa")` and `(colored "BB")` both give `colored_-1252221139`. Strings hash like Java's `String.hashCode`, on
  the JVM and in ClojureScript.
- ClojureScript before 1.11 hashes a fractional number as `floor(x)`, so `0.5` and `0.7` collide.

In a release build the first value wins, so the second call gets the wrong CSS. In a debug build the shared tag flips
between the two values. A JS object param hashes by identity, so each new object makes a new `<style>` tag.

### Fix

Keep the params in the mounted `info` and compare them with `=` in `ensure-style!`. On a mismatch, give the style a
suffixed name, the same way #3 handles a taken factory name. Regression tests for `"Aa"`/`"BB"` and `0.5`/`0.7`.

<!-- SECTION:DESCRIPTION:END -->
