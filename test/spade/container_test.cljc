(ns spade.container-test
  (:require
   #?(:clj [clojure.test :refer [deftest is testing]]
      :cljs [cljs.test :refer-macros [deftest is testing]])
   [spade.container.atom :as atom-container]
   [spade.core :refer [defclass with-styles-container]]
   [spade.test-support :refer [css= style-name]]))

(def ^:private n (partial style-name "spade.container-test"))

(defclass blue-class []
  {:color "blue"})

(deftest with-styles-container-test
  (testing "Render styles to dynamically-provided Atom container"
    (let [styles (atom nil)
          container (atom-container/create-container styles)
          class-name (with-styles-container container
                       (blue-class))]
      (is (= (n "blue-class") class-name))
      (is (css= (str "." (n "blue-class") "{color:blue}")
                (get @styles class-name))))))
