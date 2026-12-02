(ns two
  (:require [clojure.string :as str]))

(def input (slurp "2026/02/input.txt"))
(def order "roygbv")
(def cycle-length (count order))

(defn compute-distance [waypoints]
  (reduce (fn [distance-so-far next-waypoint]
            (let [curr-cycle-index (mod distance-so-far cycle-length)
                  next-cycle-index (str/index-of order next-waypoint)
                  distance (if (> next-cycle-index curr-cycle-index)
                             (- next-cycle-index curr-cycle-index)
                             (- (+ next-cycle-index cycle-length) curr-cycle-index))]
              (+ distance-so-far distance)))
          0
          waypoints))

; part 1
(compute-distance input)

; part 2
(let [freqs (frequencies input)
      reordered-waypoints (mapcat #(repeat (get freqs % 0) %) [\r \v \b \g \y \o])]
  (compute-distance reordered-waypoints))