---
id: SP-0005
title: "Run CI on the fork and publish as org.clojars.olecve/spade"
status: Done
labels: ["build", "release", "fork-only"]
created_date: "2026-10-27"
updated_date: "2026-10-27"
references: ["https://github.com/olecve/spade/pull/6"]
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->

### Done

- GitHub Actions runs the tests and linters on PRs and on pushes to `stable/**`.
- `lein release` publishes `org.clojars.olecve/spade` from a local checkout, with versions such as `2.0.0-1`.

<!-- SECTION:DESCRIPTION:END -->
