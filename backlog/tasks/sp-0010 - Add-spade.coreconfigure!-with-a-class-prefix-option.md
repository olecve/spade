---
id: SP-0010
title: "Add spade.core/configure! with a :class-prefix option"
status: Done
labels: ["feature", "upstream-candidate"]
created_date: "2026-10-27"
updated_date: "2026-10-27"
references: ["https://github.com/olecve/spade/pull/11"]
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->

### Problem

Under `:advanced`, class names are short minified names, which can collide with CSS from another bundle or stylesheet
on the same page.

### Done

`(spade.core/configure! {:class-prefix "ui_"})` starts every generated class and animation name with the prefix. A
style now gets its name the first time it is used, so the prefix can be set at app start. The prefix is validated.

<!-- SECTION:DESCRIPTION:END -->
