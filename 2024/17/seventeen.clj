(ns seventeen
  (:require [clojure.string :as str]))

(defn parse-initial-register [initial-register]
  (let [[_ register value] (re-matches #"Register (\w): (\d+)" initial-register)]
    [register (parse-long value)]))

(defn parse-opcode [opcode]
  (case (parse-long opcode)
    0 :adv
    1 :bxl
    2 :bst
    3 :jnz
    4 :bxc
    5 :out
    6 :bdv
    7 :cdv))

(defn parse-instruction [[opcode operand]]
  [(parse-opcode opcode) (parse-long operand)])

(defn combo-operand [operand registers]
  (case operand
    (0 1 2 3) operand
    4 (get registers "A")
    5 (get registers "B")
    6 (get registers "C")
    (throw (ex-info "Illegal operand" {:operand operand}))))

(defmulti interpret
  (fn [[op _operand] _state] op))

(defmethod interpret :adv
  [[_op operand] {:keys [registers] :as state}]
  (let [denominator (bit-shift-left 1 (combo-operand operand registers))]
    (-> state
        (update-in [:registers "A"] quot denominator)
        (update :instruction-pointer inc))))

(defmethod interpret :bxl
  [[_op operand] state]
  (-> state
      (update-in [:registers "B"] bit-xor operand)
      (update :instruction-pointer inc)))

(defmethod interpret :bst
  [[_op operand] {:keys [registers] :as state}]
  (-> state
      (assoc-in [:registers "B"] (mod (combo-operand operand registers) 8))
      (update :instruction-pointer inc)))

(defmethod interpret :jnz
  [[_op operand] state]
  (if-not (zero? (get-in state [:registers "A"]))
    (assoc state :instruction-pointer (quot operand 2))
    (update state :instruction-pointer inc)))

(defmethod interpret :bxc
  [[_op _operand] state]
  (let [register-c (get-in state [:registers "C"])]
    (-> state
        (update-in [:registers "B"] bit-xor register-c)
        (update :instruction-pointer inc))))

(defmethod interpret :out
  [[_op operand] {:keys [registers] :as state}]
  (-> state
      (update :out conj (mod (combo-operand operand registers) 8))
      (update :instruction-pointer inc)))

(defmethod interpret :cdv
  [[_op operand] {:keys [registers] :as state}]
  (let [numerator (get registers "A")
        denominator (bit-shift-left 1 (combo-operand operand registers))]
    (-> state
        (assoc-in [:registers "C"] (quot numerator denominator))
        (update :instruction-pointer inc))))

(defn run [program initial-state]
  (loop [{:keys [instruction-pointer] :as state} initial-state]
    (if-not (contains? program instruction-pointer)
      state
      (let [instruction (get program instruction-pointer)
            next-state (interpret instruction state)]
        (if (= state next-state)
          (throw (ex-info "Infinite loop detected!" state))
          (recur next-state))))))

(def input-sections (-> (slurp "2024/17/input.txt")
                        (str/split #"(\r?\n){2}")))

(def initial-registers (->> (first input-sections)
                            (str/split-lines)
                            (mapv parse-initial-register)
                            (into {})))

(def program (->> (second input-sections)
                  (re-seq #"\d+")
                  (partition 2)
                  (mapv parse-instruction)))

; part 1
(let [initial-state {:registers initial-registers
                     :instruction-pointer 0
                     :out []}]
  (->> (run program initial-state)
       :out
       (str/join ",")))
