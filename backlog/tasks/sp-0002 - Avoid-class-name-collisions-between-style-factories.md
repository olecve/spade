---
id: SP-0002
title: "Avoid class name collisions between style factories"
status: Done
labels: ["bug", "tests", "upstream-candidate"]
created_date: "2026-10-27"
updated_date: "2026-10-27"
references: ["https://github.com/olecve/spade/pull/3"]
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->

### Problem

Under `:advanced` optimizations, names local to a closure are minified per scope, so two factories could both get the
class `a`, and one style overwrote the other. On the JVM, styles with the same name in different namespaces collided
the same way.

### Done

The second factory with a taken name gets a generated suffix, for example `a-SPD1234`. ClojureScript and JVM tests.
Not sent upstream yet.

<!-- SECTION:DESCRIPTION:END -->
