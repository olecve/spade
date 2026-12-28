(ns spade.test-support
  "Helpers that let one test run on the JVM and in ClojureScript."
  (:require
   [clojure.string :as str]))

(defn squash
  "Returns `css` in a form that does not depend on how Garden formats it.

  Garden writes pretty CSS in a ClojureScript debug build and compact CSS on the
  JVM. This removes the whitespace around `{ } ; : , ( ) >`, turns other runs of
  whitespace into one space, and drops the `;` before a `}`."
  [css]
  (-> css
      (str/replace #"\s+" " ")
      (str/replace #"\s*([{};:,()>])\s*" "$1")
      (str/replace ";}" "}")
      str/trim))

(defn css-includes?
  "Returns true when `css` contains `expected`, both compared after [[squash]]."
  [css expected]
  (str/includes? (squash css) (squash expected)))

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
