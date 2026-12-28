---
id: SP-0045
title: "Differential check against Garden"
status: Idea
labels: ["tests", "build"]
milestone: m-3
dependencies: ["SP-0040", "SP-0041", "SP-0042", "SP-0043"]
created_date: "2026-12-28"
updated_date: "2026-12-28"
references: []
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->

### Problem

Golden tests cover the cases someone thought of. Real style code uses combinations that no test lists.

### Fix

A dev-only tool that loads a set of style namespaces, renders every style with Garden and with the emitter, normalizes
whitespace, and reports each difference with the style name. It runs on spade's own tests in CI, and anyone can run it
on their own codebase before upgrading.

<!-- SECTION:DESCRIPTION:END -->
