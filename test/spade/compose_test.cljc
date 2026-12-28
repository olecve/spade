(ns spade.compose-test
  (:require
   #?(:clj [clojure.test :refer [deftest is testing]]
      :cljs [cljs.test :refer-macros [deftest is testing]])
   [clojure.string :as str]
   [spade.container.atom :as atom-container]
   [spade.core :refer [defattrs defclass with-styles-container]]
   [spade.test-support :refer [css-includes? squash style-name]]))

; for the linter's sake:
(declare composed-factory$
         composed-list-factory$
         composed-attrs-factory$
         compose-ception-factory$
         composes-after-shared-map-factory$
         composes-in-two-maps-factory$
         composes-from-var-factory$
         composes-from-var-and-map-factory$)

(def ^:private n (partial style-name "spade.compose-test"))

(defclass keyed-color [color]
  ^{:key (str/upper-case color)}
  {:color color})

(defclass colored [color]
  {:color color})

(defn- colored-name
  "Returns the class name of `(colored color)`."
  [color]
  (str (n "colored") "_" (hash [color])))

(defclass composed [color]
  ^{:key color}
  {:composes (keyed-color color)
   :background color})

(deftest defclass-compose-test
  (testing "Composing should not break :key naming"
    (let [generated (composed-factory$ "" ["blue"])]
      (is (= "blue"
             (:spade.core/key generated)))))

  (testing "computed-key test"
    (is (= (str (n "keyed-color") "_BLUE " (n "composed") "_blue")
           (composed "blue")))

    (let [generated (:css (composed-factory$ "" ["blue"]))]
      (is (not (css-includes? generated "color:")))
      (is (not (css-includes? generated "composes:")))
      (is (css-includes? generated "background:")))))

(defclass composed-list [color]
  {:composes [(colored color) (colored "red")]
   :background color})

(deftest composed-list-test
  (testing "compose multiple styles in list"
    (is (= [(colored-name "blue")
            (colored-name "red")
            (str (n "composed-list") "_" (hash ["blue"]))]
           (-> (composed-list "blue")
               (str/split #" "))))

    (let [generated (:css (composed-list-factory$ "" ["blue"]))]
      (is (not (css-includes? generated "color:")))
      (is (not (css-includes? generated "composes:")))
      (is (css-includes? generated "background:")))))

(defattrs composed-attrs [color]
  ^{:key color}
  {:composes (keyed-color color)
   :background color})

(defclass compose-ception []
  {:composes (composed-attrs "blue")
   :background "#333"})

(deftest defattrs-compose-test
  (testing "computed-key test"
    (is (= (str (n "keyed-color") "_BLUE " (n "composed-attrs") "_blue")
           (:class (composed-attrs "blue"))))

    (let [generated (:css (composed-attrs-factory$ "" ["blue"]))]
      (is (not (css-includes? generated "color:")))
      (is (not (css-includes? generated "composes:")))
      (is (css-includes? generated "background:"))))

  (testing "compose a defattrs"
    (is (= [(str (n "keyed-color") "_BLUE")
            (str (n "composed-attrs") "_blue")
            (n "compose-ception")]
           (str/split (compose-ception) #" ")))

    (let [generated (:css (compose-ception-factory$ "" []))]
      (is (not (css-includes? generated "composes:")))
      (is (not (css-includes? generated "color:")))
      (is (not (css-includes? generated "blue")))
      (is (css-includes? generated "background: #333")))))

(def ^:private min-size
  {:min-height "24px"})

(defclass composes-after-shared-map []
  min-size
  {:composes [(colored "red")]
   :background "blue"})

(defclass composes-in-two-maps []
  {:composes (colored "red")}
  {:composes [(colored "blue")]
   :background "blue"})

(deftest composes-in-a-later-map-test
  (testing "compose from a map that is not the first form"
    (is (= [(colored-name "red")
            (n "composes-after-shared-map")]
           (str/split (composes-after-shared-map) #" ")))

    (let [generated (:css (composes-after-shared-map-factory$ "" []))]
      (is (not (css-includes? generated "composes:")))
      (is (css-includes? generated "min-height:"))
      (is (css-includes? generated "background:"))))

  (testing "compose from every map that has :composes, in order"
    (is (= [(colored-name "red")
            (colored-name "blue")
            (n "composes-in-two-maps")]
           (str/split (composes-in-two-maps) #" ")))

    (let [generated (:css (composes-in-two-maps-factory$ "" []))]
      (is (not (css-includes? generated "composes:"))))))

(def ^:private shared-with-composes
  {:composes [(colored "red")]})

(defclass composes-from-var []
  shared-with-composes
  {:color "red"})

(defclass composes-from-var-and-map []
  shared-with-composes
  {:composes [(colored "blue")]
   :background "blue"})

(deftest composes-from-a-var-test
  (testing "compose from a map that comes from a var"
    (is (= [(colored-name "red")
            (n "composes-from-var")]
           (str/split (composes-from-var) #" ")))

    (let [generated (:css (composes-from-var-factory$ "" []))]
      (is (not (css-includes? generated "composes:")))
      (is (css-includes? generated "color:"))))

  (testing "compose from a var and a map written in the style, in order"
    (is (= [(colored-name "red")
            (colored-name "blue")
            (n "composes-from-var-and-map")]
           (str/split (composes-from-var-and-map) #" ")))

    (let [generated (:css (composes-from-var-and-map-factory$ "" []))]
      (is (not (css-includes? generated "composes:")))
      (is (css-includes? generated "background:")))))

(defclass red-class []
  {:color "red"})

(defn- shared-from-call []
  {:composes [(red-class)]})

(defclass composes-from-call []
  (shared-from-call)
  {:background "blue"})

(deftest composes-from-a-function-call-test
  (testing "Compose from a map that a function call returns"
    (let [styles (atom nil)
          container (atom-container/create-container styles)
          style-name (with-styles-container container
                       (composes-from-call))]
      (is (= (str (n "red-class") " " (n "composes-from-call"))
             style-name))
      (is (= (squash (str "." (n "composes-from-call") "{background:blue}"))
             (squash (get @styles (n "composes-from-call"))))))))
