---
id: SP-0023
title: "Modernize the test setup"
status: Idea
labels: ["build", "tests"]
created_date: "2026-12-25"
updated_date: "2026-12-25"
references: []
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->

### Problem

Tests run through lein-doo, Karma 4 and figwheel-era tooling.

### Fix

Run the ClojureScript tests with shadow-cljs and Node, and drop Karma and lein-doo.

<!-- SECTION:DESCRIPTION:END -->
