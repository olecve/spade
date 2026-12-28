---
id: SP-0052
title: "defvariants for styles picked by named options"
status: Idea
labels: ["feature", "clj-kondo"]
milestone: m-4
dependencies: []
created_date: "2026-12-28"
updated_date: "2026-12-28"
references: []
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->

### Problem

Styles often depend on an enum or boolean: a size, a tone, a selected state. Today that is either one `defclass` per
value chosen with `case`, or a param whose class name is a hash, such as `v_-1664949288`.

### Fix

```clojure
(defvariants button
  {:display :inline-flex}
  {:size {:s {:padding "2px"} :m {:padding "4px"}}
   :tone {:brand {:color "blue"} :danger {:color "red"}}}
  {:defaults {:size :m}})

(button {:size :s :tone :brand}) ;=> "button button--size-s button--tone-brand"
```

One factory and one mounted style. Each variant compiles to a nested `[:&.button--size-s ...]` rule, so it always
follows the base and wins on specificity. Names go through `factory->name`, so the class prefix and collision handling
apply. A clj-kondo hook lints it as a one-argument function. Compound variants can come later.

<!-- SECTION:DESCRIPTION:END -->
