---
id: SP-0028
title: "Require garden.stylesheet on the JVM"
status: Next
labels: ["bug"]
milestone: m-0
dependencies: []
created_date: "2026-12-28"
updated_date: "2026-12-28"
references: []
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->

### Problem

On the JVM, `spade.core` does not require `garden.stylesheet`, so a style with `at-media` or another auto-imported
at-rule throws `ClassNotFoundException: garden.stylesheet` unless the caller requires it first. The JVM tests use no
at-rules, so they never caught it.

### Fix

Port upstream commit `ee9a434`, and add a JVM test that defines a style with an at-rule.

<!-- SECTION:DESCRIPTION:END -->
