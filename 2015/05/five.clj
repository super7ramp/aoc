(ns five
  (:require [clojure.string :as str]))

(defn is-vowel? [c]
  (case c
    (\a \e \i \o \u) true
    false))

(defn vowel-count [s]
  (count (filter is-vowel? s)))

(defn is-nice? [s]
  (and (>= (vowel-count s) 3)
       (< (count (dedupe s)) (count s))
       (nil? (re-find #"ab|cd|pq|xy" s))))

(defn has-pair-repeating-without-overlap? [s]
  (let [pairs (partition 2 1 s)
        pairs-without-overlap-repeat (mapcat dedupe (partition 2 pairs))]
    (< (count (distinct pairs-without-overlap-repeat))
       (count pairs-without-overlap-repeat))))

(defn has-letter-repeating-with-exactly-one-letter-between? [s]
  (boolean (some #(= (first %) (last %)) (partition 3 1 s))))

(defn is-really-nice? [s]
  (and (has-pair-repeating-without-overlap? s)
       (has-letter-repeating-with-exactly-one-letter-between? s)))

(def strings (str/split-lines (slurp "2015/05/input.txt")))

; part 1
(count (filter is-nice? strings))

; part 2
(count (filter is-really-nice? strings))