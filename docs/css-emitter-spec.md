# CSS emitter spec

Status: draft, for milestone m-3 (Spade 3.0 without Garden). Task SP-0038.

Spade 3.0 renders CSS with its own emitter, `spade.css`, instead of Garden. This spec says which style data the
emitter accepts and which CSS it produces. The goal is that every style that works with spade 2.0 gives the same CSS,
apart from whitespace and the differences listed under [Changes from Garden](#changes-from-garden).

The examples marked **Garden** show the output of Garden 1.3.10 for the same data, recorded on the JVM. They are the
reference for the golden tests (SP-0044).

## Goals

- Render every style form that spade documents: rule vectors, declaration maps, `&`, value lists, CSS variables,
  `:composes` (handled by spade before the emitter), keyframes, and the at-rules spade auto-imports.
- Support any CSS at-rule without code for each rule: `@container`, `@starting-style`, `@layer`, `@scope`,
  `@property`, `@counter-style`, and rules that do not exist yet.
- Run on the JVM and in ClojureScript from one `.cljc` source.
- Be faster than Garden's pretty output and much faster than its compact output. Garden takes 12-64 µs to compile a
  small to medium style in an `:advanced` build with pretty output, and 72-373 µs with compact output.
- Add less to a bundle than Garden does. Garden and spade 2.0 together add about 27 KB gzip to an `:advanced` build.

## Non-goals

- No CSS parsing or validation. The emitter writes what the data says.
- No units, color or arithmetic helpers (`garden.units`, `garden.color`, `garden.arithmetic`). Values are strings,
  keywords and numbers. See [Custom values](#custom-values) for existing users of these records.
- No vendor prefixing. Garden's `:vendors` and `:auto-prefix` options are not used by spade.
- No native CSS nesting in the output. The emitter flattens nested rules, so the CSS works in every browser. A
  nesting output mode can come later.
- No minification beyond whitespace.

## Data model

A **style** is a sequence of forms, as written in the body of `defclass`, `defattrs`, `defglobal` or `defkeyframes`.
Spade passes the emitter a rule for the class, for example `[".card" form1 form2 ...]`, or the global forms as they
are.

| Form | Meaning |
| --- | --- |
| map | Declarations of the enclosing selector |
| vector | A rule: selectors first, then forms |
| vector whose first item is a string that starts with `@` | An at-rule |
| seq (`list`, lazy seq) | Its items are forms, as if written in place |
| `nil` | Nothing |

Anything else in form position is an error (see [Errors](#errors)).

## Rules and selectors

A rule vector holds one or more selectors, then forms: `[sel1 sel2 ... form1 form2 ...]`. A selector is a keyword,
a symbol or a string. The selectors end at the first map, vector or seq.

**Several selectors** are joined with `, `.

```clojure
[:h1 :h2 {:a 1}]
;; Garden: h1,h2{a:1}
```

**A nested rule** joins each of its selectors with each parent selector, with a space between them.

```clojure
[:.x [:.y {:a 1}]]
;; Garden: .x .y{a:1}

[:.a :.b [:.c :.d {:a 1}]]
;; Garden: .a .c,.a .d,.b .c,.b .d{a:1}
```

**`&`** in a nested selector stands for the parent selector, and then no space is added. `&` can appear anywhere in
the selector and more than once.

```clojure
[:.x [:&:hover {:a 1}] [:&.on {:b 2}] [:&>p {:c 3}] ["&::before" {:d 4}]]
;; Garden: .x:hover{a:1}.x.on{b:2}.x>p{c:3}.x::before{d:4}
```

**Order.** A rule's declarations come first, from all its maps in order, then its nested rules and at-rules, in the
order they are written. A rule with no declarations writes no block of its own: `.x` in `[:.x [:.y {:a 1}]]` gives
no `.x{}`.

## Declarations

A map's entries are written in the map's order. A key is a keyword (written as its name), a string (as is) or a
symbol (as its name).

**Several maps** in one rule are written one after the other. A property that appears twice is written twice, and
CSS keeps the last one.

```clojure
[:.x {:a 1} {:b 2}]
;; Garden: .x{a:1;b:2}
```

**A nested map** prefixes its keys with the outer key and `-`.

```clojure
[:.x {:font {:size "1px" :weight 600}}]
;; Garden: .x{font-size:1px;font-weight:600}
```

**A `nil` value** omits the declaration. Garden writes `a:;`, which is invalid CSS.

## Values

| Value | Written as | Example |
| --- | --- | --- |
| string | as is | `"1px solid red"` gives `1px solid red` |
| keyword | its name | `:flex` gives `flex`, `:!important` gives `!important` |
| symbol | its name | `'ease-in` gives `ease-in` |
| number | as Clojure prints it, without a trailing `.0` for whole doubles | `1.5` gives `1.5` |
| vector | its items joined with `, ` | `["a" "b"]` gives `a, b` |
| vector inside a vector | its items joined with a space | `[[1 2]]` gives `1 2` |
| seq | like a vector | |

```clojure
[:.x {:margin [[1 2]]
      :transition [[:opacity "1s"] [:color "2s"]]
      :font-family ["a" "b"]
      :a [[1 :!important]]}]
;; Garden: .x{margin:1 2;transition:opacity 1s,color 2s;font-family:a,b;a:1 !important}
```

Strings are never quoted. A font name with spaces is written with its quotes inside the string, for example
`"\"Open Sans\""`.

## CSS variables

The macros turn a keyword with earmuffs into a custom property, as spade 2.0 does:

- As a key, `:ns/*gap*` or `::*gap*` declares `--ns--gap`.
- As a value, it becomes the **string** `"var(--ns--gap)"`, emitted when the macro expands (SP-0030). So it also works
  inside `str` and `calc(...)`.

The emitter itself has no variable syntax: it only sees strings.

## At-rules

An at-rule is a vector whose first item is a string that starts with `@`: `["@media (max-width: 600px)" form ...]`.
The string is the rule's name and prelude, written as is. The emitter has no list of known at-rules: what an at-rule
does depends only on where it is written.

**Inside a rule** (a class style, or a nested rule in a global style), an at-rule follows CSS nesting. Its maps are
declarations of the enclosing selector, and its vectors are rules nested in the enclosing selector. The output is the
at-rule around the flattened rules.

```clojure
[".x" {:a 1}
 ["@media (max-width: 600px)" {:a 2} [:&:hover {:a 3}]]]
;; .x{a:1}
;; @media (max-width: 600px){.x{a:2}.x:hover{a:3}}
```

This covers `@media`, `@supports`, `@container`, `@starting-style`, `@layer name` and `@scope` with no code for each
one. At-rules nest in each other the same way:

```clojure
[".x" ["@supports (display: grid)" ["@media (min-width: 1px)" {:display "grid"}]]]
;; @supports (display: grid){@media (min-width: 1px){.x{display:grid}}}
```

**At the top level** of a global style, an at-rule's maps hold its descriptors, and its vectors are rules.

```clojure
["@font-face" {:font-family "I" :src "url(a)"}]
;; Garden: @font-face{font-family:I;src:url(a)}

["@property --gap" {:syntax "'<length>'" :inherits false :initial-value "4px"}]
;; @property --gap{syntax:'<length>';inherits:false;initial-value:4px}

["@media print" [:body {:color "black"}]]
;; @media print{body{color:black}}
```

**With no forms**, an at-rule is a statement and ends with `;`.

```clojure
["@import \"a.css\""]
;; Garden (at-import): @import "a.css";

["@layer base, components"]
;; @layer base, components;
```

### Keyframes

`@keyframes` is the one at-rule whose vectors are frames, not rules of the enclosing selector. A string that starts
with `@keyframes` or `@-webkit-keyframes` renders its vectors as frames, at any level. `defkeyframes` builds this
form, so users rarely write it.

```clojure
["@keyframes k" [:from {:a 0}] ["50%" {:a 1}] [:to {:a 2}]]
;; Garden (at-keyframes): @keyframes k{from{a:0}50%{a:1}to{a:2}}
```

A frame keeps its own selector. `&` in a frame is not needed. Spade 2.0 works around newer Garden versions that keep
`[:& ...]` inside keyframes. The emitter does not need that work-around.

## Compatibility functions

Spade 2.0 auto-imports `at-media`, `at-supports`, `at-font-face` and `at-import`, and `defkeyframes` uses
`at-keyframes`. In 3.0 these are small functions in `spade.css` that return at-rule data, so existing styles keep
working (SP-0042). Spade 2.0 wraps only `at-media` in `[:& ...]`. With the generic at-rules, every compatibility
function applies to the class it is written in, which also fixes `at-supports` (see
[Changes from Garden](#changes-from-garden)).

`at-media` keeps Garden's rules for a query map:

| Query | Prelude |
| --- | --- |
| `{:max-width "600px"}` | `(max-width: 600px)` |
| `{:screen true :min-width "1px" :orientation :landscape}` | `screen and (min-width: 1px) and (orientation: landscape)` |

Garden has more rules for media maps: `false` values, `:only`, and a vector of maps for a comma-separated list. The
golden tests record each of them from Garden before the function is written.

`at-supports` takes a map of conditions in the same way: `{:display "grid"}` gives `(display: grid)`.

## Output

**Compact** output has no whitespace except inside values and preludes: `sel{prop:value;prop:value}`. The last
declaration has no `;`. Garden's compact output also removes spaces in at-rule preludes, such as
`@media(max-width:600px)`. The emitter keeps the prelude as written.

**Pretty** output puts each declaration on its own line, indented by two spaces, and a blank line between rules. Rules
inside an at-rule are indented by two more spaces.

```css
.x:hover {
  color: red;
}

@media (max-width: 600px) {
  .x {
    padding: 4px;
  }
}
```

Both outputs are built by string joins in one pass. There is no compressor, so compact output costs no more than
pretty output.

## Custom values

Some users put Garden records in styles: `garden.units` sizes, `garden.color` colors, or `garden.types/CSSFunction`.
Open question, decided in SP-0046:

- **Option A:** a `spade.css/Render` protocol that turns a value into a string. Spade extends it to strings,
  keywords, symbols, numbers and collections. Users extend it to their own types, and a small optional namespace
  extends it to Garden's records when Garden is on the classpath.
- **Option B:** no extension point. Values must be strings, keywords, symbols, numbers or collections, and the
  migration guide says how to replace each Garden record.

## Errors

The emitter throws `ex-info` with the style name and the path to the bad form:

- a form that is not a map, vector, seq, string at-rule or `nil`
- a rule vector with no selector
- a map key that is not a keyword, string or symbol
- a value whose type it cannot render (under option B)

## Changes from Garden

These differences are intended. The golden tests mark each one, and the differential check (SP-0045) reports
everything else.

| Data | Garden 1.3.10 | Emitter |
| --- | --- | --- |
| `{:a nil}` | `a:;` | omitted |
| `["@container (min-width: 1px)" ...]` inside `.x` | `.x @container(min-width:1px){...}`, which is invalid | `@container (min-width: 1px){.x{...}}` |
| `(at-supports {...} {...})` inside a class, through spade | `@supports(...){...}` with no selector | `@supports (...){.x{...}}` |
| compact at-rule prelude | spaces removed | as written |
| pretty output | Garden's blank lines and indents | the format above |

## Test plan

1. **Golden tests** (SP-0044): one test per rule in this spec, with the exact pretty and compact CSS, on the JVM and
   in ClojureScript.
2. **Spade's existing tests** pass unchanged, apart from whitespace in expected strings.
3. **Differential check** (SP-0045): a dev-only tool renders a set of style namespaces with Garden and with the
   emitter, normalizes whitespace, and reports each difference with the style name. It runs on spade's tests in CI,
   and users can run it on their own code before they upgrade.
4. **Benchmarks:** the per-call and first-compile cases from SP-0026, and the bundle size of a build with 500 styles,
   compared with Garden.

## Open questions

- Version and branch: 3.0.0 on `stable/3.0.x`, because users who pass Garden records break.
- Custom values: option A or B above.
- Native CSS nesting output as an option, once its browser support is enough for the users who ask for it.
