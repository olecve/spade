# CSS emitter spec

Status: draft, for milestone m-3 (Spade 3.0 without Garden). Task SP-0038.

Spade 3.0 renders CSS with its own emitter, `spade.css`, instead of Garden. This spec says which style data the
emitter accepts and which CSS it produces. The goal is that every style that works with spade 2.0 gives the same CSS,
apart from whitespace and the differences listed under [Changes from Garden](#changes-from-garden).

## Reference output

The examples marked **Garden** show the compact output of Garden 1.3.10 for the same data, recorded on the JVM. Garden's
compact output runs a compressor that changes more than whitespace: it removes spaces around `,`, `(` and `>`, and
leading zeros, so `["a" "b"]` gives `a,b`, `".a > .b"` gives `.a>.b`, and `0.5` gives `.5`. Garden's pretty output
keeps them: `a, b`, `.a > .b`, `0.5`.

So the golden tests (SP-0044) and the differential check (SP-0045) compare the emitter with Garden's **pretty**
output, after normalizing whitespace. The compact strings below are only shorter to read.

## Goals

- Render every style form that spade documents: rule vectors, declaration maps, `&`, value lists, CSS variables,
  `:composes` (handled by spade before the emitter), keyframes, and the at-rules spade auto-imports.
- Support at-rules without code for each rule: `@container`, `@starting-style`, `@layer`, `@property`,
  `@counter-style`, and rules that do not exist yet.
- Run on the JVM and in ClojureScript from one `.cljc` source, with the same output on both.
- Be faster than Garden's pretty output and much faster than its compact output. Garden takes 12-64 µs to compile a
  small to medium style in an `:advanced` build with pretty output, and 72-373 µs with compact output.
- Add less to a bundle than Garden does. Garden and spade 2.0 together add about 27 KB gzip to an `:advanced` build.

## Non-goals

- No CSS parsing or validation. The emitter writes what the data says.
- No units, color or arithmetic helpers (`garden.units`, `garden.color`, `garden.arithmetic`). Values are strings,
  keywords, symbols, numbers and booleans. See [Custom values](#custom-values) for existing users of these records.
- No vendor prefixing. Garden's `:vendors` and `:auto-prefix` options are not used by spade.
- No native CSS nesting in the output. The emitter flattens nested rules, so the CSS works in every browser. A
  nesting output mode can come later.
- No minification beyond whitespace.

## Data model

Spade passes the emitter a **seq of top-level forms**. For `defclass` and `defattrs` that is one rule for the class,
for example `[[".card" form1 form2 ...]]`. For `defglobal` it is the forms of the body, as written. For `defkeyframes`
it is one `@keyframes` at-rule.

Inside a rule, each form is one of these:

| Form | Meaning |
| --- | --- |
| map | Declarations of the enclosing selector |
| vector whose first item is a string that starts with `@` | An at-rule |
| other vector | A rule: selectors first, then forms |
| seq (`list`, lazy seq, the result of `for`) | Its items are forms, as if written in place |
| `nil` | Nothing |

Anything else in form position is an error (see [Errors](#errors)).

Spade 2.0 wraps every `at-media` in `[:& ...]` before Garden sees it (`prefix-at-media`). 3.0 drops that wrapping:
the at-rule rules below make it unnecessary.

## Rules and selectors

A rule vector holds one or more selectors, then forms: `[sel1 sel2 ... form1 form2 ...]`. The selectors end at the
first map, vector, seq or `nil`.

A selector is a keyword, a symbol or a string:

- A keyword or symbol is written as its full text without the leading `:`, so `(keyword ".w-1/2")` gives `.w-1/2`.
  Garden uses only the name and gives `2`.
- A string is written as is. It is the way to write selectors with characters that keywords cannot hold, such as
  `".md\\:flex"`.
- A string with commas outside `()` and `[]` holds several selectors, and is split before nesting. Garden does not
  split it.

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

[:.a :.b [".c, .d" {:a 1}]]
;; .a .c, .a .d, .b .c, .b .d{a:1}
;; Garden: .a .c,.d,.b .c,.d{a:1}
```

**`&`** in a nested selector stands for the parent selector, and then no space is added. Every `&` in the selector is
replaced, wherever it stands. Garden replaces only one `&` at the start of the selector.

```clojure
[:.x [:&:hover {:a 1}] [:&.on {:b 2}] [:&>p {:c 3}] ["&::before" {:d 4}]]
;; Garden: .x:hover{a:1}.x.on{b:2}.x>p{c:3}.x::before{d:4}

[:.x ["&+&" {:a 1}] [".p &" {:b 1}]]
;; .x+.x{a:1}.p .x{b:1}
;; Garden: .x+&{a:1}.x .p &{b:1}
```

`&` in a rule with no parent is replaced by nothing, as in Garden: a top-level `[:&:hover {:a 1}]` gives
`:hover{a:1}`.

**Order.** A rule's declarations come first, from all its maps in order. Then its nested rules and at-rules follow,
in the order they are written. This matches Garden. A rule with no declarations writes no block of its own:
`.x` in `[:.x [:.y {:a 1}]]` gives no `.x{}`, and neither does `[:.x {}]`.

## Declarations

A map's entries are written in the map's order. A key is a keyword or a symbol, written as its name, or a string,
written as is. A namespaced keyword key uses only its name, as in Garden. CSS-variable keys are renamed by the macros
before the emitter sees them (see [CSS variables](#css-variables)).

**Several maps** in one rule are written one after the other. A property that appears twice is written twice, and
CSS keeps the last one.

```clojure
[:.x {:a 1} {:b 2}]
;; Garden: .x{a:1;b:2}

[:.x {:a 1} {:a 2}]
;; Garden: .x{a:1;a:2}
```

**A nested map** prefixes its keys with the outer key and `-`.

```clojure
[:.x {:font {:size "1px" :weight 600}}]
;; Garden: .x{font-size:1px;font-weight:600}
```

**A value that renders to nothing** (`nil`, `""`, `[]`) omits the declaration. Garden writes `a:`, which is invalid
CSS.

## Values

| Value | Written as | Example |
| --- | --- | --- |
| string | as is | `"1px solid red"` gives `1px solid red` |
| keyword | its name | `:flex` gives `flex`, `:!important` gives `!important`, `:foo/bar` gives `bar` |
| symbol | its name | `'ease-in` gives `ease-in` |
| boolean | `true` or `false` | `false` gives `false` |
| integer | as is | `3` gives `3`, `100M` gives `100` |
| other number | shortest decimal, no trailing zeros | `1.5` gives `1.5`, `1.0` gives `1`, `1/2` gives `0.5` |
| vector or seq | its items joined with `, ` | `["a" "b"]` gives `a, b` |
| vector or seq inside a vector or seq | its items joined with a space | `[[1 2]]` gives `1 2` |

A `nil` item inside a list is skipped. Garden writes `[1 nil 2]` as `1,,2`.

A number that needs an exponent, such as `1e21`, is an error: write it as a string. Garden writes `1.0E21` on the JVM,
and ClojureScript would write `1e+21`.

A map inside a value is an error. Garden writes `{:a [{:b 1}]}` as `a:b:1`.

```clojure
[:.x {:margin [[1 2]]
      :transition [[:opacity "1s"] [:color "2s"]]
      :font-family ["a" "b"]
      :color [[:red :!important]]}]
;; .x{margin:1 2;transition:opacity 1s, color 2s;font-family:a, b;color:red !important}
;; Garden: .x{margin:1 2;transition:opacity 1s,color 2s;font-family:a,b;color:red !important}
```

`!important` goes in a nested vector, so it is joined with a space: `[:red :!important]` gives `red, !important`.

Strings are never quoted. A font name with spaces is written with its quotes inside the string, for example
`"\"Open Sans\""`.

## CSS variables

The macros turn a keyword with earmuffs into a custom property, as spade 2.0 does:

- As a key, `:ns/*gap*` declares `--ns--gap`, `::*gap*` declares `--<current-ns>--gap`, and `:*gap*` declares `--gap`.
- As a value, it becomes the **string** `"var(--ns--gap)"`. So it also works inside `str` and `calc(...)`.

The renaming happens when the macro expands, so it applies only to keywords written in the style body. A key or value
in a map that comes from a var or a function call is not renamed: there `:theme/*bg*` is written as `*bg*`. Code
outside a style body uses `css-var` (SP-0050).

This needs SP-0030 first: today the value becomes a Garden `CSSFunction` record, so `(str "calc(" ::*n* ")")` gives
`calc(garden.types.CSSFunction@44bc5689)`. In 3.0, `spade.runtime/->css-var` returns a string.

The emitter itself has no variable syntax: it only sees strings.

## `:composes`

Spade reads `:composes` from the maps at the top level of a class style, removes it, and joins the class names, before
the emitter sees the style. `:composes` anywhere else, inside an at-rule, a nested rule or a global style, is an error
in 3.0. Garden writes it as a property, such as `composes:foo`, and with a map value as `composes-class:foo`.

## At-rules

An at-rule is a vector whose first item is a string that starts with `@`: `["@media (max-width: 600px)" form ...]`.
The string is the rule's name and prelude, written as is. The emitter has no list of known at-rules, except for the
two special cases below, `@keyframes` and `@scope`. What any other at-rule does depends only on where it is written.

Today Garden treats such a vector as an ordinary rule, so `["@media print" [:body ...]]` gives `@media print body{...}`,
and `["@layer a, b"]` gives nothing. No style can rely on that output, so the new meaning breaks nothing.

**Inside a rule** (a class style, or a nested rule in a global style), an at-rule follows CSS nesting. Its maps are
declarations of the enclosing selector, and its vectors are rules nested in the enclosing selector. The output is the
at-rule around the flattened rules.

```clojure
[".x" {:a 1}
 ["@media (max-width: 600px)" {:a 2} [:&:hover {:a 3}]]]
;; .x{a:1}
;; @media (max-width: 600px){.x{a:2}.x:hover{a:3}}
```

This covers `@media`, `@supports`, `@container`, `@starting-style` and `@layer name` with no code for each one.
At-rules nest in each other the same way, and both keep their preludes:

```clojure
[".x" ["@supports (display: grid)" ["@media (min-width: 1px)" {:display "grid"}]]]
;; @supports (display: grid){@media (min-width: 1px){.x{display:grid}}}

[".x" ["@media (min-width: 1px)" ["@media (max-width: 2px)" {:a 1}]]]
;; @media (min-width: 1px){@media (max-width: 2px){.x{a:1}}}
;; Garden (at-media in at-media): @media(max-width:2px){.x{a:1}}
```

**At the top level** of a global style, an at-rule's maps hold its descriptors, and its vectors are rules.

```clojure
["@font-face" {:font-family "I" :src "url(a)"}]
;; Garden (at-font-face): @font-face{font-family:I;src:url(a)}

["@property --gap" {:syntax "'<length>'" :inherits false :initial-value "4px"}]
;; @property --gap{syntax:'<length>';inherits:false;initial-value:4px}

["@media print" [:body {:color "black"}]]
;; @media print{body{color:black}}
```

**Statements.** An at-rule vector written with no forms is a statement and ends with `;`.

```clojure
["@import \"a.css\""]
;; @import "a.css";

["@layer base, components"]
;; @layer base, components;
```

**Empty bodies.** An at-rule that has forms, but whose forms render nothing, is left out. So is a compatibility
function called with no body, such as `(at-media {:max-width "1px"})`. Garden leaves both out too, except
`(at-media q [:& {}])`, which it writes as `@media(...){}`.

### Keyframes

`@keyframes` is an at-rule whose vectors are frames, not rules. A string that starts with `@keyframes` or
`@-webkit-keyframes` renders its vectors as frames, each with its own selector, such as `:from`, `"50%"` or
`"0%, 50%"`. `defkeyframes` builds this form, so users rarely write it.

```clojure
["@keyframes k" [:from {:a 0}] ["50%" {:a 1}] [:to {:a 2}]]
;; Garden (at-keyframes): @keyframes k{from{a:0}50%{a:1}to{a:2}}
```

- A `@keyframes` inside a rule is written at the top level, unchanged. Its frames never get the parent selector.
  Garden prefixes them: `[:.x (at-keyframes "k" [:from ...])]` gives `@keyframes k{.x from{a:0}}`.
- An at-rule inside `@keyframes` is an error, because CSS does not allow one there. Garden writes
  `@keyframes k{@media(...){from{a:0}}}`.
- Upstream spade after 2.0.0 works around newer Garden versions, which keep `[:& ...]` inside keyframes
  (`unpack-keyframes-nesting`). The emitter does not need that work-around.

### `@scope`

A nested `@scope` changes what its selectors mean: its prelude is resolved against the parent, and declarations
directly inside it apply to `:scope`. Flattening it like the other at-rules would change the CSS. So `@scope` is
allowed only at the top level of a global style, and an error inside a rule. Nested `@scope` can come with the
native nesting output mode.

## Compatibility functions

Spade 2.0 auto-imports `at-media`, `at-supports`, `at-font-face` and `at-import`, and `defkeyframes` uses
`at-keyframes`. In 3.0 these are small functions in `spade.css` that return at-rule data, so existing styles keep
working (SP-0042). Spade 2.0 wraps only `at-media` in `[:& ...]`. With the generic at-rules, every compatibility
function applies to the class it is written in, which also fixes `at-supports` inside a class: spade 2.0 gives
`@supports(display:grid){display:grid}` there, with no selector.

`at-media` takes a query map, or a vector of query maps for a comma-separated list. Garden's pretty output:

| Query | Prelude |
| --- | --- |
| `{:max-width "600px"}` | `(max-width: 600px)` |
| `{:min-width 100}` | `(min-width: 100)` |
| `{:prefers-color-scheme 'dark}` | `(prefers-color-scheme: dark)` |
| `{:screen true :min-width "1px" :orientation :landscape}` | `screen and (min-width: 1px) and (orientation: landscape)` |
| `{:color true}` | `color` |
| `{:screen false}` | `not screen` |
| `{:screen false :min-width "1px"}` | `not screen and (min-width: 1px)` |
| `{:screen :only}` | `only screen` |
| `[{:screen true} {:print true :max-width "1px"}]` | `screen, print and (max-width: 1px)` |

Two Garden results are bugs, and the emitter differs: `{:only true :screen true}` gives `only and screen`, and `{}`
gives an empty query (`@media  {`). The emitter writes `only screen` for the first, and treats `{}` as an error.

The parts of a query come in the map's order. A Clojure map with more than 8 keys loses its order, so a long query
should be a string.

`at-supports` takes a map, a vector of maps, or a string:

| Condition | Prelude |
| --- | --- |
| `{:display :grid :gap "1px"}` | `(display: grid) and (gap: 1px)` |
| `[{:display :grid} {:display :flex}]` | `(display: grid), (display: flex)` |
| `"(display: grid)"` | `(display: grid)`. Garden throws. |

`at-font-face` takes descriptor maps. `at-import` takes a URL string and writes it in quotes, as Garden does:
`(at-import "a.css")` gives `@import "a.css";`.

## Output

**Compact** output has no whitespace between tokens: `sel{prop:value;prop:value}`. The last declaration has no `;`.
Values, selectors and preludes are written as they are, so compact output keeps `a, b`, `.a > .b`, `0.5` and
`@media (max-width: 600px)`. Garden's compressor removes those spaces and leading zeros.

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
  keywords, symbols, numbers, booleans and collections. Users extend it to their own types, and a small optional
  namespace extends it to Garden's records when Garden is on the classpath.
- **Option B:** no extension point. Values must be the types in [Values](#values), and the migration guide says how to
  replace each Garden record.

## Errors

The emitter throws `ex-info` with the style name and the path to the bad form. Garden drops most of these silently or
writes invalid CSS.

- A form that is not a map, vector, seq or `nil`.
- A rule vector with no selector, or with a selector that is not a keyword, symbol or string, such as `[1 {...}]` or
  `[[:.a :.b] {...}]`.
- A map key that is not a keyword, symbol or string.
- A map inside a value, or a number that needs an exponent.
- A value whose type it cannot render (under option B).
- `:composes` outside the top-level maps of a class style.
- An at-rule inside `@keyframes`, or `@scope` inside a rule.
- `at-media` with an empty query map.

## Changes from Garden

These differences are intended. The golden tests mark each one, and the differential check (SP-0045) reports
everything else.

| Data | Garden 1.3.10 | Emitter |
| --- | --- | --- |
| A vector whose first item is a string that starts with `@` | an ordinary rule: `.x @container(min-width:1px){a:1}` nested, `@media print body{...}` at the top, nothing for `["@layer a, b"]` | an at-rule, as in [At-rules](#at-rules) |
| `(at-supports {...} {...})` inside a class, through spade | `@supports(...){...}` with no selector | `@supports (...){.x{...}}` |
| `at-media` inside `at-media` | the outer query is dropped | both queries, nested |
| `@keyframes` inside a rule | frames get the parent selector | written at the top level |
| `&` that is not at the start, or used twice | left as a literal `&` | every `&` is the parent |
| A string selector with commas, nested | not split: `.a .c,.d` | split: `.a .c, .a .d` |
| A keyword selector with `/` | the name only: `2` | the full text: `.w-1/2` |
| `nil`, `""` or `[]` as a value | `a:` | declaration omitted |
| `nil` inside a value list | `1,,2` | skipped |
| A whole double such as `1.0`, or a ratio | `1.0`, `0.5` on the JVM | `1`, `0.5` on both platforms |
| `:composes` outside the top-level class maps | a `composes` property | error |
| `at-media` with `{:only true ...}` or `{}` | `only and screen`, empty query | `only screen`, error |
| `at-supports` with a string | throws | the string is the condition |
| Compact output | the compressor removes spaces around `,` `(` `>` and leading zeros | only whitespace between tokens is removed |
| Pretty output | Garden's blank lines and indents | the format in [Output](#output) |

## Test plan

1. **Golden tests** (SP-0044): one test per rule in this spec, with the exact pretty and compact CSS, on the JVM and
   in ClojureScript. Each case that matches Garden also records Garden's pretty output.
2. **Spade's existing tests** pass unchanged, apart from whitespace in expected strings.
3. **Differential check** (SP-0045): a dev-only tool renders a set of style namespaces with Garden's pretty output and
   with the emitter, normalizes whitespace, and reports each difference with the style name. Known differences from
   the table above are reported apart from unknown ones. It runs on spade's tests in CI, and users can run it on their
   own code before they upgrade.
4. **Benchmarks:** the per-call and first-compile cases from SP-0026, and the bundle size of a build with 500 styles,
   compared with Garden.

## Open questions

- Version and branch: 3.0.0 on `stable/3.0.x`, because users who pass Garden records break.
- Custom values: option A or B above.
- Native CSS nesting output as an option, once its browser support is enough for the users who ask for it. It would
  also allow nested `@scope`.
