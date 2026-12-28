(ns spade.garden.compiler-test
  "Characterization tests for how spade renders CSS today.

  Ported from Garden 1.3.10, `test/garden/compiler_test.cljc`.
  Copyright © 2013-2019 Joel Holdbrooks. Garden is distributed under the
  Eclipse Public License, as spade is.

  Each test renders through `spade.runtime/compile-css` with compact output,
  so it checks the same function that styles use. On 2.0.x that function
  calls Garden. In 3.0 it calls spade's own emitter, and a test whose
  expected output changes names the row in the \"Changes from Garden\" table
  of `docs/css-emitter-spec.md`. Garden's compact output also removes the
  spaces around `,` and before `(`, which the emitter keeps (the \"Compact
  output\" row), so many expected strings here change in 3.0.

  Not ported:
  - `:vendors`, `:auto-prefix` and `:media-expressions`, which the spec lists
    as non-goals or which spade never passes to Garden.
  - The two checks that a map with more than 8 keys loses its order, which
    depend on hash-map order.
  - Garden's `stylesheet_test`, which tests only `garden.stylesheet/rule`."
  (:require
   #?(:clj [clojure.test :refer [deftest is testing]]
      :cljs [cljs.test :refer-macros [deftest is testing]])
   [garden.color :as color]
   [garden.stylesheet :refer [at-import at-keyframes at-media at-supports]]
   [garden.types :refer [->CSSFunction ->CSSUnit]]
   [spade.runtime :as runtime]))

(defn- compile-compact
  "Returns `x` rendered by `spade.runtime/compile-css` as compact CSS."
  [x]
  (binding [runtime/*css-compile-flags* (assoc runtime/*css-compile-flags*
                                               :pretty-print? false)]
    (runtime/compile-css x)))

(deftest declarations-test
  (testing "values"
    (is (= "a{a:1}" (compile-compact [:a {:a 1}])))
    (is (= "a{a:b}" (compile-compact [:a {:a "b"}])))
    (is (= "a{a:b}" (compile-compact [:a {:a :b}])))
    (is (= "a{a-b-c:1}" (compile-compact [:a {:a {:b {:c 1}}}])))
    (is (= "a{a:1;a:2;a:3}" (compile-compact [:a {:a (sorted-set 1 2 3)}])))
    (is (= "a{a:1,2,3}" (compile-compact [:a {:a [1 2 3]}])))
    (is (= "a{a:1 2,3,4 5}" (compile-compact [:a {:a [[1 2] 3 [4 5]]}]))))

  (testing "ordering"
    (is (= "a{a:1;b:2;c:3;d:4;e:5;f:6;g:7;h:8}"
           (compile-compact [:a {:a 1
                                 :b 2
                                 :c 3
                                 :d 4
                                 :e 5
                                 :f 6
                                 :g 7
                                 :h 8}])))
    (is (= "a{a:1;b:2;c:3;d:4;e:5;f:6;g:7;h:8;i:9;j:10;k:11}"
           (compile-compact
            [:a (sorted-map :a 1 :k 11 :b 2 :j 10 :c 3 :i 9 :d 4 :h 8 :e 5 :g 7 :f 6)])))
    (is (= "a{k:11;j:10;i:9;h:8;g:7;f:6;e:5;d:4;c:3;b:2;a:1}"
           (compile-compact
            [:a (sorted-map-by #(compare %2 %1)
                               :a 1 :b 2 :c 3 :d 4 :e 5 :f 6 :g 7 :h 8 :i 9 :j 10 :k 11)])))))

(deftest rules-test
  (is (= "a{x:1;y:2}" (compile-compact [:a {:x 1} {:y 2}])))
  (is (= "a{x:1}a b{y:2}" (compile-compact [:a {:x 1} [:b {:y 2}]])))
  (is (= "a,b{x:1}a c,a d,b c,b d{y:2}" (compile-compact [:a :b {:x 1} [:c :d {:y 2}]])))
  (is (= "a,b{x:1}a c,a d,b c,b d{y:2}" (compile-compact [:a :b '({:x 1}) '([:c :d {:y 2}])])))
  (is (= "a{x:1}b{y:2}" (compile-compact [[:a {:x 1}] [:b {:y 2}]])))
  (is (= "a b{y:1}" (compile-compact [:a [{:x 1} [:b {:y 1}]]])))
  (is (= "a{x:1}a b{y:1}" (compile-compact [:a {:x 1} [[:b {:y 1}]]]))))

(deftest at-media-test
  (is (= "@media screen{h1{a:b}}"
         (compile-compact (at-media {:screen true} [:h1 {:a :b}]))))
  (is (= "@media screen{h1{a:b}}h2{c:d}"
         (compile-compact (list (at-media {:screen true} [:h1 {:a :b}])
                                [:h2 {:c :d}]))))
  (is (= "a{a:b}@media screen{a:hover{c:d}}"
         (compile-compact (list [:a {:a "b"}
                                 (at-media {:screen true} [:&:hover {:c "d"}])]))))
  (is (= "@media toast{h1{a:b}}"
         (compile-compact (at-media {:toast true} [:h1 {:a "b"}]))))
  (is (= "@media only bacon{h1{a:b}}"
         (compile-compact (at-media {:bacon :only} [:h1 {:a "b"}]))))
  (is (= "@media not sad{h1{a:b}}"
         (compile-compact (at-media {:sad false} [:h1 {:a "b"}]))))
  (is (= "@media(-vendor-prefix-x:2){h1{a:b}}"
         (compile-compact (at-media {:-vendor-prefix-x "2"} [:h1 {:a "b"}]))))
  (is (re-find #"@media (?:happy and not sad|not sad and happy)"
               (compile-compact (at-media {:happy true
                                           :sad false} [:h1 {:a "b"}])))))

(deftest at-supports-test
  (is (= "@supports(display:grid){h1{a:b}}"
         (compile-compact (at-supports {:display :grid} [:h1 {:a :b}]))))
  (is (= "@supports(display:grid){h1{a:b}}h2{c:d}"
         (compile-compact (list (at-supports {:display :grid} [:h1 {:a :b}])
                                [:h2 {:c :d}]))))
  (is (= "a{a:b}@supports(display:grid){a:hover{c:d}}"
         (compile-compact (list [:a {:a "b"}
                                 (at-supports {:display :grid} [:&:hover {:c "d"}])]))))
  (is (= "@supports(-vendor-prefix-x:2){h1{a:b}}"
         (compile-compact (at-supports {:-vendor-prefix-x "2"} [:h1 {:a "b"}]))))
  (is (re-find #"@supports(?:\(-vendor-prefix-x:2\) and \(display:grid\)|\(display:grid\) and \(-vendor-prefix-x:2\))"
               (compile-compact (at-supports {:-vendor-prefix-x "2"
                                              :display :grid}
                                             [:h1 {:a "b"}])))))

(deftest parent-selector-test
  (is (= "a:hover{x:y}" (compile-compact [:a [:&:hover {:x :y}]])))
  (is (= "a{x:y}" (compile-compact [:a [:& {:x :y}]])))
  (is (= "a:b{x:y}" (compile-compact [:a [:&:b {:x :y}]])))
  (is (= "a:b,a:c{x:y}" (compile-compact [:a [:&:b :&:c {:x :y}]])))
  (is (= "@media(max-width:1em){a:hover{x:y}}"
         (compile-compact [:a (at-media {:max-width "1em"} [:&:hover {:x :y}])])))
  (is (= "@supports(display:grid){a:hover{x:y}}"
         (compile-compact [:a (at-supports {:display :grid} [:&:hover {:x :y}])])))
  ;; Garden drops the outer query of a nested at-media. The spec keeps both
  ;; queries in 3.0: see "Changes from Garden" in docs/css-emitter-spec.md.
  (is (= "@media screen{a{f:bar}}@media print{a{g:foo}}"
         (compile-compact (at-media {:screen true}
                                    [:a {:f "bar"}
                                     (at-media {:print true} [:& {:g "foo"}])])))))

(deftest at-rule-test
  (testing "@import"
    (let [url "http://example.com/foo.css"]
      (is (= "@import \"http://example.com/foo.css\";"
             (compile-compact (at-import url))))
      (is (= "@import \"http://example.com/foo.css\" screen;"
             (compile-compact (at-import url {:screen true}))))))

  (testing "@keyframes"
    (is (= "@keyframes id{from{x:0}to{x:1}}"
           (compile-compact (at-keyframes :id [:from {:x 0}] [:to {:x 1}]))))
    ;; Garden writes keyframes used as a value as their name. The spec does
    ;; not cover this case yet.
    (is (= "a{d:id}"
           (compile-compact [:a {:d (at-keyframes :id [:from {:x 0}] [:to {:x 1}])}])))
    ;; there was a bug which incorrectly changed "0%" to "0", see https://github.com/noprompt/garden/issues/120
    (is (= "@keyframes id{0%{x:0}100%{x:1}}"
           (compile-compact (at-keyframes :id [:0% {:x 0}] [:100% {:x 1}]))))
    (is (= "@keyframes id{0%{x:0}100%{x:1}}"
           (compile-compact (at-keyframes :id ["0%" {:x 0}] ["100%" {:x 1}]))))))

(deftest custom-values-test
  ;; Garden records used as values. SP-0046 decides whether 3.0 keeps them:
  ;; see "Custom values" in docs/css-emitter-spec.md.
  (testing "CSSUnit"
    (is (= "@media(min-width:1em){h1{a:b}}"
           (compile-compact (at-media {:min-width (->CSSUnit :em 1)} [:h1 {:a "b"}]))))
    (is (= "@supports(min-width:1em){h1{a:b}}"
           (compile-compact (at-supports {:min-width (->CSSUnit :em 1)} [:h1 {:a "b"}])))))

  (testing "CSSFunction"
    (is (= "a{b:url(background.jpg)}"
           (compile-compact [:a {:b (->CSSFunction :url "background.jpg")}])))
    (is (= "a{b:daughter(alice,bob)}"
           (compile-compact [:a {:b (->CSSFunction :daughter [:alice :bob])}])))
    (is (= "a{b:x(y(1),z(2))}"
           (compile-compact [:a {:b (->CSSFunction :x [(->CSSFunction :y 1)
                                                       (->CSSFunction :z 2)])}]))))

  (testing "colors"
    ;; there was a bug which incorrectly changed "0%" to "0", see https://github.com/noprompt/garden/issues/120
    ;; JavaScript has no 0.0, so ClojureScript writes the alpha as 0.
    (is (= #?(:clj "a{color:hsla(0,0%,0%,0.0)}"
              :cljs "a{color:hsla(0,0%,0%,0)}")
           (compile-compact [:a {:color (color/hsla 0 0 0 0.0)}])))))
