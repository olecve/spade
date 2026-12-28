---
id: SP-0030
title: "CSS variables as plain var() strings"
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

A `::*name*` keyword in a style value becomes `(spade.runtime/->css-var ...)`, a Garden `CSSFunction` record. Garden
renders it only when it is the whole value or an item of a value vector. Anything that builds a string breaks with no
error:

| Style | CSS |
| --- | --- |
| `{:width (str "calc(100% - " ::*gap* ")")}` | `width:calc(100% - garden.types.CSSFunction@38ca89be)` |
| `{:padding (str ::*gap* " * 2")}` | `padding:garden.types.CSSFunction@38ca89be * 2` |
| `{:color [::*brand* "red"]}` | `color:var(--ns--brand),red`, not a fallback |
| `(def gap ::*gap*)` then `{:margin gap}` | `margin:*gap*` |

### Fix

The variable name is known when the macro expands, so emit the string `"var(--ns--name)"` instead of the record.
`str`, `calc` and concatenation then work, and plain uses give the same CSS. Tests for each row above. A keyword held
in a var stays out of scope here: SP-0050 gives a function for that.

<!-- SECTION:DESCRIPTION:END -->
