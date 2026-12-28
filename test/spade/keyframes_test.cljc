(ns spade.keyframes-test
  (:require
   #?(:clj [clojure.test :refer [deftest is testing]]
      :cljs [cljs.test :refer-macros [deftest is testing]])
   [spade.core :refer [defkeyframes]]
   [spade.test-support :refer [css-includes? style-name]]))

; for the linter's sake:
(declare parameterized-key-frames-factory$)

(def ^:private n (partial style-name "spade.keyframes-test"))

(defkeyframes key-frames []
  [:from {:opacity 0}])

(defkeyframes parameterized-key-frames [from]
  [:from {::*from* from
          :opacity ::*from*}])

(deftest defkeyframes-test
  (testing "Return keyframes name from defkeyframes"
    (is (fn? key-frames))
    (is (= (n "key-frames")
           (key-frames))))

  (testing "Return dynamic keyframes name from parameterized defkeyframes"
    (is (fn? parameterized-key-frames))
    (is (= (str (n "parameterized-key-frames") "_" (hash [0]))
           (parameterized-key-frames 0))))

  (testing "CSS var declaration and usage"
    (let [generated (:css (parameterized-key-frames-factory$ "with-vars" [42]))]
      (is (css-includes?
           generated
           (str "from {"
                " --spade-keyframes-test--from: 42;"
                " opacity: var(--spade-keyframes-test--from);"
                " }"))))))
