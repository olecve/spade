---
id: SP-0046
title: "Custom value types in the emitter"
status: Idea
labels: ["feature"]
milestone: m-3
dependencies: ["SP-0040"]
created_date: "2026-12-28"
updated_date: "2026-12-28"
references: []
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->

### Problem

Some users pass Garden records, such as `garden.units` or `garden.color` values, inside styles. Without Garden, the
emitter does not know how to render them.

### Open question

Support them through a `spade.css/Render` protocol that users can extend, with ready-made extensions when Garden is
on the classpath, or drop them and document it as a breaking change.

### Fix

Decide, then implement the protocol or the migration note.

<!-- SECTION:DESCRIPTION:END -->
