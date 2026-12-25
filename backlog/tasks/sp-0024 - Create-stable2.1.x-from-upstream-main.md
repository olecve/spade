---
id: SP-0024
title: "Create stable/2.1.x from upstream main"
status: Idea
labels: ["release", "fork-only"]
created_date: "2026-12-25"
updated_date: "2026-12-25"
references: []
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->

### Problem

Upstream `main` has unreleased commits after 2.0.0, including the switch to `com.lambdaisland/garden`.

### Fix

Once the garden switch is tested, create `stable/2.1.x` from `main` (a new branch, not a rebase) and carry the fork's
fixes over, one PR each.

<!-- SECTION:DESCRIPTION:END -->
