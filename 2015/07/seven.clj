(ns seven
  (:require [clojure.string :as str]))

(defn parse-operand [operand]
  (if (re-matches #"[0-9]+" operand)
    [:lit (parse-long operand)]
    [:ref operand]))

(defn parse-instruction [instruction]
  (let [[operation wire] (str/split instruction #" -> ")]
    [wire (cond
            (str/starts-with? operation "NOT")
            [:not (parse-operand (subs operation 4))]

            (str/includes? operation "AND")
            [:and (mapv parse-operand (str/split operation #" AND "))]

            (str/includes? operation "OR")
            [:or (mapv parse-operand (str/split operation #" OR "))]

            (str/includes? operation "LSHIFT")
            [:lshift (mapv parse-operand (str/split operation #" LSHIFT "))]

            (str/includes? operation "RSHIFT")
            [:rshift (mapv parse-operand (str/split operation #" RSHIFT "))]

            :else
            (parse-operand operation))]))

(defmulti evaluate
  (fn [[kind :as _expression] _instruction-map] kind))

(def evaluate-with-memo (memoize evaluate))

(defmethod evaluate :not
  [[_ wire] instruction-map]
  (bit-not (evaluate-with-memo wire instruction-map)))

(defmethod evaluate :or
  [[_ [wire-a wire-b]] instruction-map]
  (bit-or (evaluate-with-memo wire-a instruction-map)
          (evaluate-with-memo wire-b instruction-map)))

(defmethod evaluate :and
  [[_ [wire-a wire-b]] instruction-map]
  (bit-and (evaluate-with-memo wire-a instruction-map)
           (evaluate-with-memo wire-b instruction-map)))

(defmethod evaluate :lshift
  [[_ [wire shift]] instruction-map]
  (bit-shift-left (evaluate-with-memo wire instruction-map)
                  (evaluate-with-memo shift instruction-map)))

(defmethod evaluate :rshift
  [[_ [wire shift]] instruction-map]
  (bit-shift-right (evaluate-with-memo wire instruction-map)
                   (evaluate-with-memo shift instruction-map)))

(defmethod evaluate :ref
  [[_ ref] instruction-map]
  (evaluate-with-memo (get instruction-map ref) instruction-map))

(defmethod evaluate :lit
  [[_ lit] _instruction-map]
  lit)

(def instructions (->> (slurp "2015/07/input.txt")
                       (str/split-lines)
                       (map parse-instruction)
                       (into {})))

; part 1
(def a-signal (evaluate-with-memo (get instructions "a") instructions))
a-signal

; part 2
(let [overridden-instructions (assoc instructions "b" [:lit a-signal])]
  (evaluate-with-memo (get instructions "a") overridden-instructions))
