(ns spade.container-test
  (:require
   #?(:clj [clojure.test :refer [deftest is testing]]
      :cljs [cljs.test :refer-macros [deftest is testing]])
   [spade.container.atom :as atom-container]
   [spade.core :refer [defclass with-styles-container]]
   [spade.test-support :refer [squash style-name]]))

(def ^:private n (partial style-name "spade.container-test"))

(defclass blue-class []
  {:color "blue"})

(deftest with-styles-container-test
  (testing "Render styles to dynamically-provided Atom container"
    (let [styles (atom nil)
          container (atom-container/create-container styles)
          style-name (with-styles-container container
                       (blue-class))]
      (is (= (n "blue-class") style-name))
      (is (= (squash (str "." (n "blue-class") "{color:blue}"))
             (squash (get @styles style-name)))))))
