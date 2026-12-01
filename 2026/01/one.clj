(ns one
  (:require [clojure.string :as str]))

(def input (slurp "input.txt"))

(def ids-sorted-by-freq (->> (str/split-lines input)
                             (frequencies)
                             (sort-by second)
                             (keys)
                             (map Integer/parseInt)))
; part 1
(reduce * (take-last 3 ids-sorted-by-freq))

; part 2
(reduce * (take 3 ids-sorted-by-freq))
