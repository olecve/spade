---
id: SP-0017
title: "spade.react wraps the style container again on every reload"
status: Idea
labels: ["bug", "upstream-candidate"]
milestone: m-0
created_date: "2026-12-25"
updated_date: "2026-12-28"
references: []
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->

### Problem

`src/spade/react.cljs` does `(set! *style-container* (->AlternateStyleContainer provided-container *style-container*))`
at the top level. Each hot reload of the namespace wraps the current container once more, so the chain grows in
development.

### Fix

Wrap only once, for example guard with a `defonce`, or check whether the current container is already the wrapper.
Add a test that loads the wrapping twice.

<!-- SECTION:DESCRIPTION:END -->
