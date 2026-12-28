(ns spade.naming-test
  (:require
   #?(:clj [clojure.test :refer [deftest is testing]]
      :cljs [cljs.test :refer-macros [deftest is testing]])
   [spade.collision.a :as a]
   [spade.collision.b :as b]
   [spade.container.atom :as atom-container]
   [spade.core :as spade :refer [defclass with-styles-container]]
   [spade.test-support :refer [named-factory squash style-name]]
   [spade.util :refer [factory->name]]))

(deftest factory->name-test
  (testing "Never prefix with illegal characters"
    ; simulate a fn under advanced compilation having
    ; a name that starts with _
    (is (= "_advanced-compile"
           (factory->name (named-factory "_advanced_compile")))))

  (testing "Never prefix with illegal characters"
    ; simulate a fn under simple compilation not
    ; having *any* name
    (is (seq (factory->name (named-factory "")))))

  (testing "Keep the name of the first factory when names are the same"
    ; simulate two fns that end up with the same minified
    ; name, as can happen in a very large advanced build
    (let [first-name (factory->name (named-factory "sameName"))
          second-name (factory->name (named-factory "sameName"))]
      (is (= "sameName" first-name))
      (is (not= first-name second-name)))))

(defn- with-class-prefix
  "Calls `f` while `prefix` is the class prefix, then removes the prefix."
  [prefix f]
  (spade/configure! {:class-prefix prefix})
  (try
    (f)
    (finally
      (spade/configure! {:class-prefix ""}))))

(deftest class-prefix-test
  (testing "Start every name with the class prefix"
    (with-class-prefix "ui_"
      #(is (= "ui_prefixed-style"
              (factory->name (named-factory "prefixed_style"))))))

  (testing "Start a generated name with the class prefix too"
    (with-class-prefix "ui_"
      #(is (re-matches #"ui_SPD\d+"
                       (factory->name (named-factory ""))))))

  (testing "Reject a prefix that can't start a CSS class name"
    (is (thrown-with-msg? #?(:clj clojure.lang.ExceptionInfo :cljs js/Error) #"class prefix"
                          (spade/configure! {:class-prefix "1ui"})))))

(deftest configure!-test
  (testing "Reject an option Spade doesn't know"
    (is (thrown-with-msg? #?(:clj clojure.lang.ExceptionInfo :cljs js/Error) #"Unknown option"
                          (spade/configure! {:class-prefx "ui_"})))))

(defclass defined-before-prefix []
  {:color "red"})

(deftest class-prefix-set-after-load-test
  (testing "Use a class prefix that was set after the style was defined"
    (spade/configure! {:class-prefix "late_"})
    (try
      (is (= (str "late_" (style-name "spade.naming-test" "defined-before-prefix"))
             (defined-before-prefix)))
      (finally
        (spade/configure! {:class-prefix ""})))))

(deftest same-style-name-test
  (testing "Styles with the same name in different namespaces get different classes"
    (let [styles (atom nil)
          container (atom-container/create-container styles)
          [a-name b-name] (with-styles-container container
                            [(a/same-name) (b/same-name)])]
      (is (not= a-name b-name))
      (is (= (squash (str "." a-name "{color:red}"))
             (squash (get @styles a-name))))
      (is (= (squash (str "." b-name "{color:navy}"))
             (squash (get @styles b-name)))))))
