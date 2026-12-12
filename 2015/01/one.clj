(ns one)

(def input (slurp "2015/01/input.txt"))

(defn arrival-floor [floor parens]
  (if (= \( parens)
    (inc floor)
    (dec floor)))

; part 1
(reduce arrival-floor 0 input)

; part 2
(->> (reductions arrival-floor 0 input)
     (take-while #(>= % 0))
     (count))
