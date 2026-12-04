(ns three
  (:require [clojure.string :as str]))

(def input (slurp "2026/03/input.txt"))

(def grid (str/split-lines input))
(def grid-size (count grid))

(reduce + (for [row (range grid-size)
                col (range grid-size)
                :when (= \# (get-in grid [row col]))]
            (->> (range 1 (- grid-size (max row col)))
                 (filter #(= \#
                             (get-in grid [(+ row %) col])
                             (get-in grid [row (+ col %)])
                             (get-in grid [(+ row %) (+ col %)])))
                 (count))))
