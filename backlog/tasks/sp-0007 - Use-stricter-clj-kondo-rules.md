---
id: SP-0007
title: "Use stricter clj-kondo rules"
status: Done
labels: ["build", "clj-kondo", "docs", "fork-only"]
created_date: "2026-10-27"
updated_date: "2026-10-27"
references: ["https://github.com/olecve/spade/pull/8"]
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->

### Problem

`.clj-kondo/config.edn` was mostly boilerplate: `lint-as` entries for libraries spade does not use, and no extra
linters. Upstream docstrings used a 3-space indent and multi-line summaries, and four of them were wrong.

### Fix

- Stricter linters, the docstring linters at `:error`, run by `lein clj-kondo`.
- Unused `lint-as` entries removed. clj-kondo updated to `2026.10.26`.
- Every docstring rewritten in plain English. Four wrong ones fixed.

### Left alone

cljs-patrol was tried and dropped from CI for now: its docstring checks repeat clj-kondo's.

<!-- SECTION:DESCRIPTION:END -->
