(ns two
  (:require [clojure.string :as str]))

(def present-dimensions
  (->> (slurp "2015/02/input.txt")
       (str/split-lines)
       (map #(mapv parse-long (str/split % #"x")))))

(defn required-wrapping-paper [[l w h]]
  (let [surface-area (+ (* 2 l w) (* 2 w h) (* 2 h l))
        slack (min (* l w) (* w h) (* h l))]
    (+ surface-area slack)))

(defn required-ribbon [[l w h]]
  (let  [wrapping (* 2 (min (+ l w) (+ w h) (+ h l)))
         bow (* l w h)]
    (+ wrapping bow)))

; part 1
(reduce + (map required-wrapping-paper present-dimensions))

; part 2
(reduce + (map required-ribbon present-dimensions))
