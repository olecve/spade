---
id: SP-0024
title: "Port upstream changes after 2.0.0 that do not depend on Garden"
status: Idea
labels: ["release", "fork-only"]
milestone: m-3
created_date: "2026-12-25"
updated_date: "2026-12-28"
references: []
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->

### Problem

Upstream `main` has unreleased commits after 2.0.0. Most of them move spade to `com.lambdaisland/garden` (`22d87ce`) and
work around its keyframes output. With m-3 dropping Garden, a `stable/2.1.x` built on upstream main is no longer
planned. Some commits still matter on their own, such as `ee9a434`, which requires `garden.stylesheet` on the JVM
(ported to 2.0.x in SP-0028).

### Fix

Go through `git log 2.0.0..upstream/main`. Port each change that does not depend on the Garden version to
`stable/3.0.x`, one PR each, and list the ones left out with the reason.

<!-- SECTION:DESCRIPTION:END -->
