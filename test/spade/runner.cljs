(ns spade.runner
  (:require
   [doo.runner :refer-macros [doo-all-tests]]
   [spade.at-rules-test]
   [spade.class-test]
   [spade.compose-test]
   [spade.container-test]
   [spade.css-vars-test]
   [spade.docstring-test]
   [spade.garden.compiler-test]
   [spade.global-test]
   [spade.keyframes-test]
   [spade.naming-test]))

(doo-all-tests #"spade\..*-test")
