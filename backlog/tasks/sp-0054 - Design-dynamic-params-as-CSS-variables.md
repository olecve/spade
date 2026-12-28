---
id: SP-0054
title: "Design: dynamic params as CSS variables"
status: Idea
labels: ["feature"]
milestone: m-4
dependencies: []
created_date: "2026-12-28"
updated_date: "2026-12-28"
references: []
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->

### Problem

Each distinct param value makes a new class and a new `<style>` tag, compiled separately. A style with a continuous
param, such as a color or a width, grows without bound.

### Fix

Design an opt-in form, as Linaria and vanilla-extract do it: a param marked for example `^:var` compiles into
`var(--p)` once, and the `defattrs` result carries `:style {"--p" value}`. One class for all values. Decide the syntax,
the `defclass` story (which returns only a class name), and clj-kondo support.

<!-- SECTION:DESCRIPTION:END -->
