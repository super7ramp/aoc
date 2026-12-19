(ns nine
  (:require [clojure.string :as str]))

(defn parse-distance [distance]
  (let [[from to dist] (str/split distance #" to | = ")]
    [from to (parse-long dist)]))

(def distance-map
  "
   Looks like this:

   ```
   {\"London\"  {\"Dublin\" 464, \"Belfast\" 518}
    \"Dublin\"  {\"London\" 464, \"Belfast\" 141}
    \"Belfast\" {\"London\" 518, \"Dublin\" 141}}
   ```
   "
  (->> (slurp "2015/09/input-example.txt")
       (str/split-lines)
       (map parse-distance)
       (reduce (fn [acc [from to dist]]
                 (-> acc
                     (assoc-in [from to] dist)
                     (assoc-in [to from] dist)))
               {})))

(def get-distance-between (partial get-in distance-map))

(defn total-distance [route]
  (->> (partition 2 1 route)
       (map get-distance-between)
       (reduce +)))

(defn permutations [coll]
  (if (next coll)
    (for [item coll, rest (permutations (disj coll item))]
      (cons item rest))
    (list coll)))

(def distances
  (let [routes (permutations (set (keys distance-map)))]
    (map total-distance routes)))

; part 1
(reduce min distances)

; part 2
(reduce max distances)
