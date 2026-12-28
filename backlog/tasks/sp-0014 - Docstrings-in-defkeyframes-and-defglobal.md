---
id: SP-0014
title: "Docstrings in defkeyframes and defglobal"
status: Idea
labels: ["feature", "clj-kondo", "upstream-candidate"]
milestone: m-4
created_date: "2026-12-25"
updated_date: "2026-12-28"
references: []
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->

### Problem

#12 added an optional docstring to `defclass` and `defattrs`. `defkeyframes` and `defglobal` still reject one.

### Fix

- `defkeyframes`: accept a docstring before `params`, with `with-docstring`, as `defclass` does.
- `defglobal` takes no params. A leading string is the docstring, because style forms are maps and vectors, never
  strings.
- Teach the exported clj-kondo hook both forms, so the docstring linters check them.

<!-- SECTION:DESCRIPTION:END -->
