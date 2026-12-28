---
id: m-4
title: "Richer syntax"
---

## Description

New syntax for the patterns that styles repeat by hand today: picking a style by an enum or boolean param, CSS custom
properties used outside a style, and unclear errors from the macros. Each item is additive, so existing styles keep
working. Built after m-3, so new forms target the new emitter only.

### When it is ready

- The macros report a wrong form at expansion time, naming the style and what was expected.
- `css-var` and `defvars` make CSS custom properties first-class values, with fallbacks.
- `defvariants` replaces hand-written `case` over sizes, tones and states.
- Each new form has clj-kondo support.

### Task order

1. SP-0049 errors, SP-0014 docstrings.
2. SP-0050 `css-var`, then SP-0051 `defvars`.
3. SP-0052 `defvariants`, SP-0053 readable param names.
4. Design tasks: SP-0054 params as CSS variables, SP-0057 static CSS export. Small options: SP-0055 nonce, SP-0056
   `@layer`.
