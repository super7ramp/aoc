(ns thirteen
  (:require [clojure.string :as str]))

(def gain-pattern #"(\w+) would (gain|lose) (\d+) happiness units by sitting next to (\w+).")

(defn parse-gain [gain]
  (let [[_ p1 kind val p2] (re-matches gain-pattern gain)
        sign (if (= "lose" kind) -1 1)]
    [p1 (* sign (parse-long val)) p2]))

(def gain-map
  "
   Looks like this:
   ```
   {\"Alice\" {\"Bob\" 54, \"Carol\" -79, \"David\" -2},
    \"Bob\" {\"Alice\" 83, \"Carol\" -7, \"David\" -63},
    \"Carol\" {\"Alice\" -62, \"Bob\" 60, \"David\" 55},
    \"David\" {\"Alice\" 46, \"Bob\" -7, \"Carol\" 41}}
   ```                                                                                                                                                                                                                                                                                                               
  "
  (->> (slurp "2015/13/input.txt")
       (str/split-lines)
       (map parse-gain)
       (reduce (fn [m [p1 val p2]] (assoc-in m [p1 p2] val)) {})))

(def get-gain #(get-in gain-map % 0))

(defn permutations [coll]
  (if (next coll)
    (for [head coll, tail (permutations (disj coll head))]
      (cons head tail))
    (list coll)))

(defn happiness [sitting]
  (let [person-count (count sitting)
        left-person (fn [idx] (nth sitting (mod (dec idx) person-count)))
        right-person (fn [idx] (nth sitting (mod (inc idx) person-count)))]
    (->> sitting
         (map-indexed (fn [idx person]
                        (+ (get-gain [person (left-person idx)])
                           (get-gain [person (right-person idx)]))))
         (reduce +))))

; part 1
(let [sittings (permutations (set (keys gain-map)))]
  (reduce max (map happiness sittings)))

; part 2, or why I'd better not go
(let [they-forgot-me (assoc gain-map "Antoine" {})
      sittings (permutations (set (keys they-forgot-me)))]
  (reduce max (map happiness sittings)))
