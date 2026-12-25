---
id: SP-0006
title: "Add cljfmt"
status: Done
labels: ["build", "fork-only"]
created_date: "2026-10-27"
updated_date: "2026-10-27"
references: ["https://github.com/olecve/spade/pull/7"]
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->

### Problem

The code had no formatter, so a change could also move unrelated whitespace, and a review had to check the layout
by hand.

### Fix

- cljfmt with `dev.weavejester/lein-cljfmt`, checked in CI.
- `ns` clauses on their own line.
- The reformat commits listed in `.git-blame-ignore-revs`.
- Tests linted in CI, and one test fixed so that it really asserts.
- The fork allows only merge commits.

<!-- SECTION:DESCRIPTION:END -->
