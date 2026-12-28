---
id: SP-0021
title: "Make Clojure and ClojureScript provided dependencies"
status: Idea
labels: ["build", "upstream-candidate"]
milestone: m-2
created_date: "2026-12-25"
updated_date: "2026-12-28"
references: []
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->

### Problem

`project.clj` lists `org.clojure/clojure 1.10.0` and `org.clojure/clojurescript 1.10.520` as normal dependencies, so
they reach every consumer of the jar.

### Fix

Mark both `:scope "provided"`.

<!-- SECTION:DESCRIPTION:END -->
