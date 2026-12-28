---
id: SP-0022
title: "Remove the upstream release.py"
status: Idea
labels: ["build", "fork-only"]
milestone: m-2
created_date: "2026-12-25"
updated_date: "2026-12-28"
references: []
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->

### Problem

`release.py` releases `net.dhleong/spade` from `main`. The fork releases with `lein release` (#6), so the script does not
apply and can mislead.

### Fix

Delete `release.py`.

<!-- SECTION:DESCRIPTION:END -->
