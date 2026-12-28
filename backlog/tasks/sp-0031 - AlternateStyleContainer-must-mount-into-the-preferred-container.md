---
id: SP-0031
title: "AlternateStyleContainer must mount into the preferred container"
status: Idea
labels: ["bug", "upstream-candidate"]
milestone: m-0
dependencies: []
created_date: "2026-12-28"
updated_date: "2026-12-28"
references: []
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->

### Problem

`AlternateStyleContainer.mounted-info` (`src/spade/container/alternate.cljc`) falls back to the fallback container's
info. When the fallback already has a style, `ensure-style!` sees it as mounted and never mounts it into the preferred
container. So a Shadow DOM or an iframe that uses `spade.react/with-dom` misses every style the main document rendered
first.

`mount-style!` also uses `or` on the preferred container's return value, so a custom container whose `mount-style!`
returns nil mounts into both. The protocol docstring says nothing about the return value.

### Fix

Look up only the preferred container when there is one, mount into exactly one container, and document the return
value in `spade.container`. Tests with two atom containers.

<!-- SECTION:DESCRIPTION:END -->
