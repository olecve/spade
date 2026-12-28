(ns spade.docstring-test
  (:require
   #?(:clj [clojure.test :refer [deftest is testing]]
      :cljs [cljs.test :refer-macros [deftest is testing]])
   [spade.container.atom :as atom-container]
   [spade.core :refer [defattrs defclass with-styles-container]]
   [spade.test-support :refer [squash style-name]]))

(def ^:private n (partial style-name "spade.docstring-test"))

(defclass documented-class
  "Colors the text."
  [color]
  {:color color})

(defattrs documented-attrs
  "Colors the text red."
  []
  {:color "red"})

(defclass documented-green
  "Colors the text green."
  []
  {:color "green"})

(deftest docstring-test
  (testing "Keep the docstring of a defclass"
    (is (= "Colors the text."
           (:doc (meta #'documented-class)))))

  (testing "Build the class name of a defclass with a docstring"
    (is (= (str (n "documented-class") "_" (hash ["red"]))
           (documented-class "red"))))

  (testing "Keep the docstring of a defattrs"
    (is (= "Colors the text red."
           (:doc (meta #'documented-attrs)))))

  (testing "Build the attributes of a defattrs with a docstring"
    (is (= {:class (n "documented-attrs")}
           (documented-attrs))))

  (testing "Keep the docstring of a defclass without params"
    (is (= "Colors the text green."
           (:doc (meta #'documented-green)))))

  (testing "Build the class of a defclass with a docstring"
    (let [styles (atom nil)
          container (atom-container/create-container styles)
          style-name (with-styles-container container
                       (documented-green))]
      (is (= (squash (str "." (n "documented-green") "{color:green}"))
             (squash (get @styles style-name)))))))
