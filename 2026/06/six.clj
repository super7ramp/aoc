(ns six
  (:require [clojure.set :as set]
            [clojure.string :as str]))

(def input (slurp "2026/06/input.txt"))
(def connections (->> (str/split-lines input)
                      (map #(str/split % #"-"))
                      (mapcat (fn [[from tos]] (map #(vector from %) (str/split tos #","))))
                      (reduce (fn [connections [from to]]
                                (-> connections
                                    (update from #(conj % to))
                                    (update to #(conj % from))))
                              {})))
(def light-ids (set (keys connections)))

(defn border? [light-id]
  (let [connection-count (count (get connections light-id))]
    (<= connection-count 3)))

; part 1
(loop [from-ids (set/select border? light-ids)
       visited-ids from-ids]
  (let [dest-ids (set (mapcat #(get connections %) from-ids))
        new-ids (set/difference dest-ids visited-ids)]
    (if (<= (count new-ids) 1)
      (first new-ids)
      (recur new-ids (set/union visited-ids new-ids)))))
