---
id: SP-0009
title: "Tell clj-kondo what Spade's style functions return"
status: Done
labels: ["bug", "clj-kondo", "upstream-candidate"]
created_date: "2026-10-27"
updated_date: "2026-10-27"
references: ["https://github.com/olecve/spade/pull/10"]
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->

### Problem

The exported config linted `defclass`, `defattrs` and `defkeyframes` as `defn`. clj-kondo 2026.10.20 and newer read the
style map as the return value, so `(:class (my-attrs))` got a false "Unknown key :class" warning.

### Done

- A hook defines each function with its real return value: a class name, an attribute map, an animation name.
- `at-supports`, `at-font-face` and `at-import` no longer show as unresolved symbols.
- A `defglobal` hook that clj-kondo never ran is removed.

<!-- SECTION:DESCRIPTION:END -->
