(ns seven
  (:require [clojure.string :as str]))

(defn parse-position [position]
  (mapv parse-long (str/split (subs position 3) #",")))

(defn parse-between [between]
  (str/split (subs between 8) #" and "))

(defn parse-distance-from [distance-from]
  (let [[distance from] (str/split distance-from #" from ")
        distance (mapv parse-long (str/split distance #","))]
    [distance from]))

(defn parse-instruction [instruction]
  (let [[name location] (str/split instruction #" is ")]
    [name (cond
            (str/starts-with? location "at ")
            [:position (parse-position location)]

            (str/starts-with? location "between ")
            [:between (parse-between location)]

            :else
            [:distance-from (parse-distance-from location)])]))

(def instructions
  "
   Once parsed, instructions look like this:
   ```
    {\"A\" [:position [10606 13707]],
     \"B\" [:distance-from [[17 -161] \"A\"]],
     \"C\" [:distance-from [[-91 60] \"D\"]],
     \"D\" [:between [\"E\" \"B\"]],
     \"E\" [:position [10379 13888]],
     \"F\" [:position [9960 13817]],
     \"G\" [:distance-from [[0 0] \"H\"]],
     \"SHOVEL\" [:between [\"F\" \"C\"]]}
   ```
   "
  (->> (slurp "2026/07/input.txt")
       (str/split-lines)
       (map parse-instruction)
       (into {})))

(defmulti evaluate
  (fn [[kind :as _instruction] _instruction-map] kind))

(defmethod evaluate :position
  [[_ pos] _]
  pos)

(defmethod evaluate :distance-from
  [[_ [[d-row d-col] from]] instruction-map]
  (let [[from-row from-col] (evaluate (get instruction-map from) instruction-map)]
    [(+ from-row d-row) (+ from-col d-col)]))

(defmethod evaluate :between
  [[_ [a b]] instruction-map]
  (let [[row-a col-a] (evaluate (get instruction-map a) instruction-map)
        [row-b col-b] (evaluate (get instruction-map b) instruction-map)]
    [(quot (+ row-a row-b) 2)
     (quot (+ col-a col-b) 2)]))

(defn find-position [location-name instruction-map]
  (str/join "," (evaluate (get instruction-map location-name) instruction-map)))

; part 1
(find-position "SHOVEL" instructions)
