(ns spade.test-support
  "Helpers that let one test run on the JVM and in ClojureScript."
  (:require
   [clojure.string :as str]))

(defn squash
  "Returns `css` in a form that does not depend on how Garden formats it.

  Garden writes pretty CSS in a ClojureScript debug build and compact CSS on the
  JVM. This turns runs of whitespace into one space, removes the space around
  `{ } ; , >`, after `:` and `(`, before `)`, and between an at-rule name and
  `(`, and drops the `;` before a `}`. It keeps the space before `:` and before
  other `(`, so `.a :hover` and `.a:hover` stay different.

  It does not handle every difference. Compact output writes `calc(1px + 2px)`
  as `calc(1px+2px)`, and `squash` leaves the pretty form as it is. It also
  changes text inside quoted strings, so `\"a , b\"` and `\"a,b\"` squash equal."
  [css]
  (-> css
      (str/replace #"\s+" " ")
      (str/replace #"\s*([{};,>])\s*" "$1")
      (str/replace #"([:(])\s" "$1")
      (str/replace #"\s\)" ")")
      (str/replace #"(@[\w-]+)\s\(" "$1(")
      (str/replace ";}" "}")
      str/trim))

(defn css-includes?
  "Returns true when `css` contains `expected`, both compared after [[squash]]."
  [css expected]
  (str/includes? (squash css) (squash expected)))

(defn css=
  "Returns true when `actual` is the CSS `expected`, written in compact form.

  On the JVM Garden writes compact CSS, so this compares the strings as they
  are. In ClojureScript it compares them after [[squash]]."
  [expected actual]
  #?(:clj (= expected actual)
     :cljs (= (squash expected) (squash actual))))

(defn style-name
  "Returns the class name Spade gives a style named `style` in the namespace `ns-name`.

  In ClojureScript the name of a style function includes its namespace, so the
  class of `params` in `spade.class-test` is `spade-class-test-params`. On the
  JVM it is only `params`."
  #_{:clj-kondo/ignore [:unused-binding]}
  [ns-name style]
  #?(:cljs (str (str/replace ns-name "." "-") "-" style)
     :clj style))

(defn named-factory
  "Returns a stand-in for a style factory whose function name is `fn-name`.

  [[spade.util/factory->name]] reads `.-name` in ClojureScript and the `:name`
  metadata on the JVM."
  [fn-name]
  #?(:cljs #js {:name fn-name}
     :clj (with-meta (fn []) {:name fn-name})))
