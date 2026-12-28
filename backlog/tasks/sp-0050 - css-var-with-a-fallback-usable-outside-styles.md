---
id: SP-0050
title: "css-var with a fallback, usable outside styles"
status: Idea
labels: ["feature", "upstream-candidate"]
milestone: m-4
dependencies: ["SP-0030"]
created_date: "2026-12-28"
updated_date: "2026-12-28"
references: []
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->

### Problem

The `::*name*` syntax works only inside a macro body and has no fallback. Code that needs a variable reference as a
plain value, such as a helper function or a value passed to another library, has to write `"var(--ns--name)"` by hand,
and the name rule (`--ns--name`) is easy to get wrong.

### Fix

```clojure
(css-var :theme/*bg*)    ;=> "var(--theme--bg)"
(css-var :*gap* "4px")   ;=> "var(--gap, 4px)"
```

It reuses the macro's naming, so both always agree.

<!-- SECTION:DESCRIPTION:END -->
