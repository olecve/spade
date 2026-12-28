(ns spade.global-test
  "Tests for `defglobal`.

  On the JVM, `spade.core` does not load `garden.stylesheet`, which `at-media`
  expands to, so this namespace requires it."
  (:require
   #?(:clj [clojure.test :refer [deftest is testing]]
      :cljs [cljs.test :refer-macros [deftest is testing]])
   #?(:clj [garden.stylesheet])
   [clojure.string :as str]
   [spade.core :refer [defglobal]]
   [spade.test-support :refer [squash]]))

(defglobal global-1
  [":root" {:*background* "blue"}]
  [:body {:background :*background*}])

(defglobal global-2
  (at-media {:min-width "42px"}
            [:body {:background "white"}]))

(deftest defglobal-test
  (testing "Declare const var with style from global"
    (is (string? global-1))
    (let [pretty (str ":root {\n  --background: blue;\n}\n\n"
                      "body {\n  background: var(--background);\n}")]
      #?(:cljs (is (= pretty global-1))
         :clj (is (= (squash pretty) (squash global-1))))))

  (testing "Support at-media automatically"
    (is (str/starts-with?
         (squash global-2)
         (squash "@media (min-width: 42px) {")))))
