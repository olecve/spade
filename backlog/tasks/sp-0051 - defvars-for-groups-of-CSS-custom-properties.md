---
id: SP-0051
title: "defvars for groups of CSS custom properties"
status: Idea
labels: ["feature", "clj-kondo"]
milestone: m-4
dependencies: ["SP-0050"]
created_date: "2026-12-28"
updated_date: "2026-12-28"
references: []
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->

### Problem

A set of design tokens as CSS custom properties needs a declaration block with the defaults and one value per token
for use in styles. Both are written by hand today and drift apart.

### Fix

```clojure
(defvars color {:bg "#fff" :text "#000"})
;; defines color-bg and color-text as var() strings,
;; and a :root rule with the defaults
```

Overrides stay plain styles, for example `[":root[data-theme=dark]" {:color/*bg* "#000"}]`. A clj-kondo hook defines
one var per literal key.

<!-- SECTION:DESCRIPTION:END -->
