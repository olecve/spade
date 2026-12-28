(ns spade.at-rules-test
  "Tests for the at-rules that spade imports into styles.

  On the JVM, `spade.core` does not load `garden.stylesheet`, which the at-rules
  expand to, so this namespace requires it."
  (:require
   #?(:clj [clojure.test :refer [deftest is testing]]
      :cljs [cljs.test :refer-macros [deftest is testing]])
   #?(:clj [garden.stylesheet])
   [spade.core :refer [defclass]]
   [spade.test-support :refer [css-includes?]]))

; for the linter's sake:
(declare with-media-factory$
         with-supports-factory$)

(defclass with-media []
  (at-media {:max-width "50px"}
            {:background "blue"}
            [:.nested {:background "red"}]))

(defclass with-supports []
  {:display :block}
  (at-supports {:display :grid}
               [:& {:display :grid}]))

(deftest at-rules-test
  (testing "@media generation"
    (let [generated (:css (with-media-factory$ "with-media" []))]
      (is (css-includes?
           generated
           (str "@media (max-width: 50px) { "
                ".with-media { background: blue; } "
                ".with-media .nested { background: red; }")))))

  (testing "@supports generation"
    (let [generated (:css (with-supports-factory$ "with-supports" []))]
      (is (css-includes?
           generated
           "@supports (display: grid) { .with-supports { display: grid; }")))))
