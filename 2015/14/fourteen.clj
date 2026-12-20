(ns fourteen
  (:require [clojure.string :as str]))

(def stat-pattern #"\w+ can fly (\d+) km/s for (\d+) seconds, but then must rest for (\d+) seconds.")

(defn parse-stat [stat]
  (let [[_ speed fly-duration rest-duration] (re-matches stat-pattern stat)]
    {:speed (parse-long speed)
     :fly-duration (parse-long fly-duration)
     :rest-duration (parse-long rest-duration)}))

(defn distance [{:keys [speed fly-duration rest-duration]} t]
  (let [cycle-duration (+ fly-duration rest-duration)
        distance-per-cycle (* speed fly-duration)
        cycle-count (quot t cycle-duration)
        remaining-fly-duration (min (mod t cycle-duration) fly-duration)]
    (+ (* distance-per-cycle cycle-count)
       (* speed remaining-fly-duration))))

(defn distances [stats duration]
  (map #(distance % duration) stats))

(defn points [stats duration]
  (let [initial-points (vec (repeat (count stats) 0))
        instants (range 1 (inc duration))]
    (reduce (fn [acc-points t]
              (let [distances (mapv #(distance % t) stats)
                    max-distance (reduce max distances)
                    max-indices (keep-indexed #(when (= %2 max-distance) %1) distances)]
                (reduce #(update %1 %2 inc) acc-points max-indices)))
            initial-points
            instants)))

(def reindeer-stats
  "
   ```
   [{:speed 14, :fly-duration 10, :rest-duration 127}
    {:speed 16, :fly-duration 11, :rest-duration 162}]
   ```
  "
  (->> (slurp "2015/14/input.txt")
       (str/split-lines)
       (mapv parse-stat)))

; part 1
(reduce max (distances reindeer-stats 2503))

; part 2
(reduce max (points reindeer-stats 2503))
