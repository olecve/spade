---
id: SP-0004
title: "Ignore clj-kondo imports and the Clojure CLI cache"
status: Done
labels: ["build", "fork-only"]
created_date: "2026-10-27"
updated_date: "2026-10-27"
references: ["https://github.com/olecve/spade/pull/5"]
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->

### Problem

`.clj-kondo/imports/` and `.cpcache/` are made by the tools on every run, and showed up as untracked files.

### Fix

`.gitignore` covers `.clj-kondo/imports/` and `.cpcache/`.

<!-- SECTION:DESCRIPTION:END -->
