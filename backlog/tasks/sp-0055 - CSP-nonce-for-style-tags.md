---
id: SP-0055
title: "CSP nonce for style tags"
status: Idea
labels: ["feature", "upstream-candidate"]
milestone: m-4
dependencies: []
created_date: "2026-12-28"
updated_date: "2026-12-28"
references: []
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->

### Problem

A page with a strict Content Security Policy blocks `<style>` tags without a matching nonce, so spade cannot inject
styles there.

### Fix

A `:nonce` option on `dom/create-container`, or in `configure!`, that sets the attribute on each `<style>` tag, as
emotion's `createCache({nonce})` does.

<!-- SECTION:DESCRIPTION:END -->
