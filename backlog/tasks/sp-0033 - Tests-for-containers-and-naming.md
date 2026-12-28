---
id: SP-0033
title: "Tests for containers and naming"
status: Idea
labels: ["tests"]
milestone: m-0
dependencies: ["SP-0027", "SP-0031", "SP-0032"]
created_date: "2026-12-28"
updated_date: "2026-12-28"
references: []
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->

### Problem

Nothing tests `AlternateStyleContainer`, a DOM container with a target, `spade.react`, or how param names are built.
`core_test.cljs` also has four redundant clj-kondo ignores, reported as infos.

### Fix

Tests for each container and for `build-style-name`, including the collision cases from SP-0027. Remove the redundant
ignores.

<!-- SECTION:DESCRIPTION:END -->
