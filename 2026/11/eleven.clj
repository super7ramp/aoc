(ns eleven
  (:require [clojure.string :as str]))

(def input (slurp "2026/11/input.txt"))

(def instruction-pattern
  #"acc = (-?[0-9]+|acc) ([+-]) (-?[0-9]+|acc)(?: if acc ([<>]) (-?[0-9]+))?")

(def instructions (->> (str/split-lines input)
                       (map #(re-matches instruction-pattern %))
                       (map #(subvec % 1))))

(defn condition->fn [comparator compared]
  (if (nil? comparator)
    (constantly true)
    (let [comparator-fn (if (= comparator "<") < >)
          compared-value (Long/parseLong compared)]
      (fn [acc] (comparator-fn acc compared-value)))))

(defn operation->fn [operand1 operator operand2]
  (let [operator-fn (if (= "+" operator) + -)
        acc-first (= "acc" operand1)
        operand (Long/parseLong (if acc-first operand2 operand1))]
    (if acc-first
      (fn [acc] (operator-fn acc operand))
      (fn [acc] (operator-fn operand acc)))))

(defn instruction->fn [[operand1 operator operand2 condition condition-operand]]
  (let [condition-fn (condition->fn condition condition-operand)
        operation-fn (operation->fn operand1 operator operand2)]
    (fn [acc]
      (if (condition-fn acc)
        (operation-fn acc)
        acc))))

; part 1
(->> instructions
     (map instruction->fn)
     (reduce (fn [acc f] (f acc)) 2026))
