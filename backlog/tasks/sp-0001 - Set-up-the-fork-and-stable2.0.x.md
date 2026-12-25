---
id: SP-0001
title: "Set up the fork and stable/2.0.x"
status: Done
labels: ["fork-only", "docs"]
created_date: "2026-10-27"
updated_date: "2026-10-27"
references: []
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->

### Problem

Upstream's last release is 2.0.0, and fixes are needed on top of it without waiting for upstream. There was no
place to make them and no branch to release from.

### Fix

- Forked dhleong/spade to olecve/spade. `main` mirrors upstream `main`.
- Created `stable/2.0.x` from the upstream `2.0.0` tag and made it the default branch.
- Ignored the clj-kondo, clojure-lsp and npm caches.
- Added a README note that describes the fork.

<!-- SECTION:DESCRIPTION:END -->
