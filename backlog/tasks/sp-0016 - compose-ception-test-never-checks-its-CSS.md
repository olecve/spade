---
id: SP-0016
title: "compose-ception test never checks its CSS"
status: Done
labels: ["bug", "tests"]
milestone: m-0
created_date: "2026-12-25"
updated_date: "2026-12-28"
references: ["https://github.com/olecve/spade/pull/14"]
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->

### Problem

In `test/spade/core_test.cljs`, the "compose a defattrs" test reads the CSS of `composed-attrs-factory$`, the factory of
the previous test, instead of `compose-ception-factory$`. So the CSS of `compose-ception` is never checked.

### Fix

Call `compose-ception-factory$` and check that its CSS holds `background:` and no `composes:`.

<!-- SECTION:DESCRIPTION:END -->
