(ns seventeen
  (:require [clojure.string :as str]))

(defn repartitions [quantity buckets]
  (let [buckets (filterv #(>= quantity %) buckets)]
    (cond
      (or (neg? quantity)
          (and (empty? buckets) (not= 0 quantity)))
      '()

      (empty? buckets)
      (list '())

      :else
      (for [i (range (count buckets))
            :let [head (nth buckets i)
                  others (subvec buckets (inc i))]
            tail (repartitions (- quantity head) others)]
        (cons head tail)))))

(def containers
  (->> (slurp "2015/17/input.txt")
       (str/split-lines)
       (mapv parse-long)))

(def eggnog 150)

(def combinations (repartitions eggnog containers))

; part 1
(count combinations)

; part 2
(let [combination-lengths (map count combinations)
      min-length (reduce min combination-lengths)]
  (count (filter #(= min-length %) combination-lengths)))
