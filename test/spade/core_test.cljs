(ns spade.core-test
  (:require
   [cljs.test :refer-macros [deftest testing is]]
   [clojure.string :as str]
   [spade.core :as spade :refer [defattrs defclass defglobal defkeyframes]]))

; for the linter's sake:
(declare with-media-factory$
         with-supports-factory$
         class-with-vars-factory$
         fixed-style-attrs-factory$
         composed-factory$
         composed-list-factory$
         composed-attrs-factory$
         compose-ception-factory$
         composes-after-shared-map-factory$
         composes-in-two-maps-factory$
         composes-from-var-factory$
         composes-from-var-and-map-factory$
         parameterized-key-frames-factory$)

(defclass computed-key [color]
  ^{:key (str/upper-case color)}
  {:color color})

(defclass key-in-block [color]
  (let [k (str/upper-case color)]
    ^{:key k}
    {:color color}))

(defclass params [color]
  {:color color})

#_{:clj-kondo/ignore [:clojure-lsp/unused-public-var]}
(defclass with-media []
  (at-media {:max-width "50px"}
            {:background "blue"}
            [:.nested {:background "red"}]))

#_{:clj-kondo/ignore [:clojure-lsp/unused-public-var]}
(defclass with-supports []
  {:display :block}
  (at-supports {:display :grid}
               [:& {:display :grid}]))

#_{:clj-kondo/ignore [:clojure-lsp/unused-public-var]}
(defclass class-with-vars []
  {:*my-var* "42pt"
   ::*namespaced* "blue"
   :font-size :*my-var*
   :background ::*namespaced*
   :color [[:*my-var* :!important]]})

(deftest defclass-test
  (testing "computed-key test"
    (is (= "spade-core-test-computed-key_BLUE"
           (computed-key "blue"))))

  (testing "param-hash-based key test"
    (is (= (str "spade-core-test-params_" (hash ["blue"]))
           (params "blue"))))

  (testing "Fancy :key test"
    (is (= "spade-core-test-key-in-block_BLUE"
           (key-in-block "blue"))))

  (testing "@media generation"
    (let [generated (-> (with-media-factory$ "with-media" [])
                        :css
                        (str/replace #"\s+" " "))]
      (is (str/includes?
           generated
           (str "@media (max-width: 50px) { "
                ".with-media { background: blue; } "
                ".with-media .nested { background: red; }")))))

  (testing "@supports generation"
    (let [generated (-> (with-supports-factory$ "with-supports" [])
                        :css
                        (str/replace #"\s+" " "))]
      (is (str/includes?
           generated
           "@supports (display: grid) { .with-supports { display: grid; }"))))

  (testing "CSS var declaration and usage"
    (let [generated (-> (class-with-vars-factory$ "class-with-vars" [])
                        :css
                        (str/replace #"\s+" " "))]
      (is (str/includes?
           generated
           (str ".class-with-vars {"
                " --my-var: 42pt;"
                " --spade-core-test--namespaced: blue;"
                " font-size: var(--my-var);"
                " background: var(--spade-core-test--namespaced);"
                " color: var(--my-var) !important;"
                " }"))))))

(defattrs fixed-style-attrs []
  {:*my-var* "blue"
   :color :*my-var*})

(deftest defattrs-test
  (testing "Return map from defattrs"
    (is (= {:class "spade-core-test-fixed-style-attrs"}
           (fixed-style-attrs))))

  (testing "CSS var declaration and usage"
    (let [generated (-> (fixed-style-attrs-factory$ "with-vars" [])
                        :css
                        (str/replace #"\s+" " "))]
      (is (str/includes?
           generated
           (str ".with-vars {"
                " --my-var: blue;"
                " color: var(--my-var);"
                " }"))))))

(defglobal global-1
  [":root" {:*background* "blue"}]
  [:body {:background :*background*}])

(defglobal global-2
  (at-media {:min-width "42px"}
            [:body {:background "white"}]))

(deftest defglobal-test
  (testing "Declare const var with style from global"
    (is (string? global-1))
    (is (= (str ":root {\n  --background: blue;\n}\n\n"
                "body {\n  background: var(--background);\n}")
           global-1)))

  (testing "Support at-media automatically"
    (is (str/starts-with?
         global-2
         "@media (min-width: 42px) {"))))

(defkeyframes key-frames []
  [:from {:opacity 0}])

(defkeyframes parameterized-key-frames [from]
  [:from {::*from* from
          :opacity ::*from*}])

(deftest defkeyframes-test
  (testing "Return keyframes name from defkeyframes"
    (is (fn? key-frames))
    (is (= "spade-core-test-key-frames"
           (key-frames))))

  (testing "Return dynamic keyframes name from parameterized defkeyframes"
    (is (fn? parameterized-key-frames))
    (is (= (str "spade-core-test-parameterized-key-frames_" (hash [0]))
           (parameterized-key-frames 0))))

  (testing "CSS var declaration and usage"
    (let [generated (-> (parameterized-key-frames-factory$
                         "with-vars" [42])
                        :css
                        (str/replace #"\s+" " "))]
      (is (str/includes?
           generated
           (str "from {"
                " --spade-core-test--from: 42;"
                " opacity: var(--spade-core-test--from);"
                " }"))))))

(defclass composed [color]
  ^{:key color}
  {:composes (computed-key color)
   :background color})

(deftest defclass-compose-test
  (testing "Composing should not break :key naming"
    (let [generated (composed-factory$ "" ["blue"])]
      (is (= "blue"
             (:spade.core/key generated)))))

  (testing "computed-key test"
    (is (= "spade-core-test-computed-key_BLUE spade-core-test-composed_blue"
           (composed "blue")))

    (let [generated (:css (composed-factory$ "" ["blue"]))]
      (is (false? (str/includes? generated
                                 "color:")))
      (is (false? (str/includes? generated
                                 "composes:")))
      (is (true? (str/includes? generated
                                "background:"))))))

#_{:clj-kondo/ignore [:clojure-lsp/unused-public-var]}
(defclass composed-list [color]
  {:composes [(params color) (params "red")]
   :background color})

(deftest composed-list-test
  (testing "compose multiple styles in list"
    (is (= [(str "spade-core-test-params_" (hash ["blue"]))
            (str "spade-core-test-params_" (hash ["red"]))
            (str "spade-core-test-composed-list_" (hash ["blue"]))]
           (-> (composed-list "blue")
               (str/split #" "))))

    (let [generated (:css (composed-list-factory$ "" ["blue"]))]
      (is (false? (str/includes? generated
                                 "color:")))
      (is (false? (str/includes? generated
                                 "composes:")))
      (is (true? (str/includes? generated
                                "background:"))))))

(defattrs composed-attrs [color]
  ^{:key color}
  {:composes (computed-key color)
   :background color})

(defclass compose-ception []
  {:composes (composed-attrs "blue")
   :background "#333"})

(deftest defattrs-compose-test
  (testing "computed-key test"
    (is (= "spade-core-test-computed-key_BLUE spade-core-test-composed-attrs_blue"
           (:class (composed-attrs "blue"))))

    (let [generated (:css (composed-attrs-factory$ "" ["blue"]))]
      (is (false? (str/includes? generated
                                 "color:")))
      (is (false? (str/includes? generated
                                 "composes:")))
      (is (true? (str/includes? generated
                                "background:")))))

  (testing "compose a defattrs"
    (is (= ["spade-core-test-computed-key_BLUE"
            "spade-core-test-composed-attrs_blue"
            "spade-core-test-compose-ception"]
           (str/split (compose-ception) #" ")))

    (let [generated (:css (compose-ception-factory$ "" []))]
      (is (false? (str/includes? generated
                                 "composes:")))
      (is (false? (str/includes? generated
                                 "color:")))
      (is (false? (str/includes? generated
                                 "blue")))
      (is (true? (str/includes? generated
                                "background: #333"))))))

(def ^:private min-size
  {:min-height "24px"})

(defclass composes-after-shared-map []
  min-size
  {:composes [(params "red")]
   :background "blue"})

(defclass composes-in-two-maps []
  {:composes (params "red")}
  {:composes [(params "blue")]
   :background "blue"})

(deftest composes-in-a-later-map-test
  (testing "compose from a map that is not the first form"
    (is (= [(str "spade-core-test-params_" (hash ["red"]))
            "spade-core-test-composes-after-shared-map"]
           (str/split (composes-after-shared-map) #" ")))

    (let [generated (:css (composes-after-shared-map-factory$ "" []))]
      (is (false? (str/includes? generated "composes:")))
      (is (true? (str/includes? generated "min-height:")))
      (is (true? (str/includes? generated "background:")))))

  (testing "compose from every map that has :composes, in order"
    (is (= [(str "spade-core-test-params_" (hash ["red"]))
            (str "spade-core-test-params_" (hash ["blue"]))
            "spade-core-test-composes-in-two-maps"]
           (str/split (composes-in-two-maps) #" ")))

    (let [generated (:css (composes-in-two-maps-factory$ "" []))]
      (is (false? (str/includes? generated "composes:"))))))

(def ^:private shared-with-composes
  {:composes [(params "red")]})

(defclass composes-from-var []
  shared-with-composes
  {:color "red"})

(defclass composes-from-var-and-map []
  shared-with-composes
  {:composes [(params "blue")]
   :background "blue"})

(deftest composes-from-a-var-test
  (testing "compose from a map that comes from a var"
    (is (= [(str "spade-core-test-params_" (hash ["red"]))
            "spade-core-test-composes-from-var"]
           (str/split (composes-from-var) #" ")))

    (let [generated (:css (composes-from-var-factory$ "" []))]
      (is (false? (str/includes? generated "composes:")))
      (is (true? (str/includes? generated "color:")))))

  (testing "compose from a var and a map written in the style, in order"
    (is (= [(str "spade-core-test-params_" (hash ["red"]))
            (str "spade-core-test-params_" (hash ["blue"]))
            "spade-core-test-composes-from-var-and-map"]
           (str/split (composes-from-var-and-map) #" ")))

    (let [generated (:css (composes-from-var-and-map-factory$ "" []))]
      (is (false? (str/includes? generated "composes:")))
      (is (true? (str/includes? generated "background:"))))))

(defclass defined-before-prefix []
  {:color "red"})

(deftest class-prefix-set-after-load-test
  (testing "Use a class prefix that was set after the style was defined"
    (spade/configure! {:class-prefix "late_"})
    (try
      (is (= "late_spade-core-test-defined-before-prefix"
             (defined-before-prefix)))
      (finally
        (spade/configure! {:class-prefix ""})))))

(defclass documented-class
  "Colors the text."
  [color]
  {:color color})

(defattrs documented-attrs
  "Colors the text red."
  []
  {:color "red"})

(deftest docstring-test
  (testing "Keep the docstring of a defclass"
    (is (= "Colors the text."
           (:doc (meta #'documented-class)))))

  (testing "Build the class name of a defclass with a docstring"
    (is (= (str "spade-core-test-documented-class_" (hash ["red"]))
           (documented-class "red"))))

  (testing "Keep the docstring of a defattrs"
    (is (= "Colors the text red."
           (:doc (meta #'documented-attrs)))))

  (testing "Build the attributes of a defattrs with a docstring"
    (is (= {:class "spade-core-test-documented-attrs"}
           (documented-attrs)))))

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
    (is (= "spade-core-test-destructured_blue_red"
           (destructured {:c "blue"
                          :b "red"}))))

  (testing "Don't barf on Variadic args"
    (is (= "spade-core-test-variadic_cyanmagentayellow"
           (variadic "cyan" "magenta" "yellow")))))
