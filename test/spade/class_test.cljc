(ns spade.class-test
  (:require
   #?(:clj [clojure.test :refer [deftest is testing]]
      :cljs [cljs.test :refer-macros [deftest is testing]])
   [clojure.string :as str]
   [spade.core :refer [defattrs defclass]]
   [spade.test-support :refer [css-includes? style-name]]))

; for the linter's sake:
(declare fixed-style-attrs-factory$)

(def ^:private n (partial style-name "spade.class-test"))

(defclass computed-key [color]
  ^{:key (str/upper-case color)}
  {:color color})

(defclass key-in-block [color]
  (let [k (str/upper-case color)]
    ^{:key k}
    {:color color}))

(defclass params [color]
  {:color color})

(deftest defclass-test
  (testing "computed-key test"
    (is (= (str (n "computed-key") "_BLUE")
           (computed-key "blue"))))

  (testing "param-hash-based key test"
    (is (= (str (n "params") "_" (hash ["blue"]))
           (params "blue"))))

  (testing "Fancy :key test"
    (is (= (str (n "key-in-block") "_BLUE")
           (key-in-block "blue")))))

(defattrs fixed-style-attrs []
  {:*my-var* "blue"
   :color :*my-var*})

(deftest defattrs-test
  (testing "Return map from defattrs"
    (is (= {:class (n "fixed-style-attrs")}
           (fixed-style-attrs))))

  (testing "CSS var declaration and usage"
    (let [generated (:css (fixed-style-attrs-factory$ "with-vars" []))]
      (is (css-includes?
           generated
           (str ".with-vars {"
                " --my-var: blue;"
                " color: var(--my-var);"
                " }"))))))

(defclass destructured [{:keys [c b]}]
  ^{:key (str c "_" b)}
  {:color c
   :background b})

(deftest function-meta-test
  (testing "Simple arglists"
    (is (= '([color])
           (:arglists (meta #'params))))
    (is (= '([])
           (:arglists (meta #'fixed-style-attrs)))))

  (testing "Destructuring arglists"
    (is (= '([{:keys [c b]}])
           (:arglists (meta #'destructured))))))

(defclass variadic [& others]
  ^{:key (str/join others)}
  {:content (str others)})

(deftest destructuring-factory-test
  (testing "Destructure args"
    (is (= (str (n "destructured") "_blue_red")
           (destructured {:c "blue"
                          :b "red"}))))

  (testing "Don't barf on Variadic args"
    (is (= (str (n "variadic") "_cyanmagentayellow")
           (variadic "cyan" "magenta" "yellow")))))
