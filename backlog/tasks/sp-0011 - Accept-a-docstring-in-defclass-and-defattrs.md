---
id: SP-0011
title: "Accept a docstring in defclass and defattrs"
status: Done
labels: ["feature", "clj-kondo", "upstream-candidate"]
created_date: "2026-10-27"
updated_date: "2026-10-27"
references: ["https://github.com/olecve/spade/pull/12"]
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->

### Problem

The macros took `[name params & style]` and required `params` to be a vector, so a docstring failed at macro expansion,
while clj-kondo accepted it.

### Done

`defclass` and `defattrs` take an optional docstring before the params. It goes on the var as `:doc`, and clj-kondo
lints it as a docstring. `defkeyframes` and `defglobal` follow in SP-0014.

<!-- SECTION:DESCRIPTION:END -->
