(ns spade.css-vars-test
  (:require
   #?(:clj [clojure.test :refer [deftest is testing]]
      :cljs [cljs.test :refer-macros [deftest is testing]])
   [spade.core :refer [defclass]]
   [spade.test-support :refer [css-includes?]]))

; for the linter's sake:
(declare class-with-vars-factory$)

(defclass class-with-vars []
  {:*my-var* "42pt"
   ::*namespaced* "blue"
   :font-size :*my-var*
   :background ::*namespaced*
   :color [[:*my-var* :!important]]})

(deftest css-vars-test
  (testing "CSS var declaration and usage"
    (let [generated (:css (class-with-vars-factory$ "class-with-vars" []))]
      (is (css-includes?
           generated
           (str ".class-with-vars {"
                " --my-var: 42pt;"
                " --spade-css-vars-test--namespaced: blue;"
                " font-size: var(--my-var);"
                " background: var(--spade-css-vars-test--namespaced);"
                " color: var(--my-var) !important;"
                " }"))))))
