---
id: SP-0012
title: "Publish the first release, 2.0.0-1"
status: Next
labels: ["release", "fork-only"]
milestone: m-2
created_date: "2026-12-25"
updated_date: "2026-12-28"
references: []
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->

### Problem

`project.clj` is at `2.0.0-1-SNAPSHOT` and there is no `v2.0.0-1` tag. The fixes in the Unreleased part of
`CHANGELOG.md` (#3, #9, #10, #11, #12) reach no one until a release is out. The README still says "Nothing from this fork
is published yet".

### Fix

- Run `lein release` on an up-to-date `stable/2.0.x`. It publishes `2.0.0-1`, tags `v2.0.0-1`, and moves to
  `2.0.0-2-SNAPSHOT`.
- Move the Unreleased entries in `CHANGELOG.md` under `2.0.0-1`.
- Update the README note and the Clojars badge to `org.clojars.olecve/spade`.

<!-- SECTION:DESCRIPTION:END -->
