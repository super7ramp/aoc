(ns three)

(def input (slurp "2015/03/input.txt"))

(defn follow-direction [[row col :as _current-pos] direction]
  (case direction
    \> [row (inc col)]
    \v [(inc row) col]
    \< [row (dec col)]
    \^ [(dec row) col]))

(defn visited-positions [directions]
  (reductions follow-direction [0 0] directions))

; part 1
(count (distinct (visited-positions input)))

; part 2
(->> [(keep-indexed #(when (even? %1) %2) input)
      (keep-indexed #(when (odd? %1) %2) input)]
     (mapcat visited-positions)
     (distinct)
     (count))
