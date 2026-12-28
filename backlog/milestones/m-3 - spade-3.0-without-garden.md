---
id: m-3
title: "Spade 3.0 without Garden"
---

## Description

Spade renders CSS with its own small emitter instead of Garden. Garden's original repository has had no release since
1.3.10, and its maintained continuation is slow to take new at-rules, so each new CSS at-rule needs a fork or a patch.
Spade uses a small part of Garden: rule vectors, declaration maps, `&`, value lists and a few at-rules. The spec is
`docs/css-emitter-spec.md`.

### When it is ready

- Spade has no Garden dependency. The emitter covers every style form spade documents.
- Any at-rule works without code changes: a selector string that starts with `@` is an at-rule, and inside a class it
  follows CSS nesting rules.
- `at-media`, `at-supports`, `at-font-face`, `at-import` and `at-keyframes` keep working as small functions that
  return the new data.
- Golden tests fix the output, and a differential tool shows any difference from Garden for a given set of styles.
- 3.0.0 is released from `stable/3.0.x` with a migration guide.

### Task order

1. SP-0038 the spec, reviewed before any code.
2. SP-0039 the `stable/3.0.x` branch, and SP-0024 the upstream commits worth porting.
3. SP-0040 the emitter core, with SP-0044 golden tests written alongside.
4. SP-0041 generic at-rules, SP-0043 keyframes, SP-0042 compatibility functions.
5. SP-0045 the differential tool, run on as many real styles as possible before the release.
6. SP-0046 custom value types, SP-0047 clj-kondo, SP-0048 the migration guide, then the release.
