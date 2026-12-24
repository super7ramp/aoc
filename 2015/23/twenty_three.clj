(ns twenty-three
  (:require [clojure.string :as str]))

(defn parse-instruction [instruction]
  (let [op (keyword (subs instruction 0 3))
        params (subs instruction 4)]
    (case op
      (:hlf :tpl :inc)
      [op params]

      :jmp
      [op (parse-long params)]

      (:jie :jio)
      (let [[register offset] (str/split params #", ")]
        [op register (parse-long offset)]))))

(defmulti interpret ffirst)

(defmethod interpret :hlf
  [[_op register] state]
  (-> state
      (update-in [:registers register] #(quot % 2))
      (update :pc inc)))

(defmethod interpret :tpl
  [[_op register] state]
  (-> state
      (update-in [:registers register] #(* % 3))
      (update :pc inc)))

(defmethod interpret :inc
  [[_op register] state]
  (-> state
      (update-in [:registers register] inc)
      (update :pc inc)))

(defmethod interpret :jmp
  [[_op offset] state]
  (update state :pc #(+ % offset)))

(defmethod interpret :jie
  [[_op register offset] state]
  (if (even? (get-in state [:registers register]))
    (update state :pc #(+ % offset))
    (update state :pc inc)))

(defmethod interpret :jio
  [[_op register offset] state]
  (if (= 1 (get-in state [:registers register]))
    (update state :pc #(+ % offset))
    (update state :pc inc)))

(defn execute [program initial-state]
  (loop [{:keys [pc] :as state} initial-state]
    (if (not (contains? program pc))
      state
      (recur (interpret (nth program pc) state)))))

(def example-program (->> (slurp "2015/23/input.txt")
                          (str/split-lines)
                          (mapv parse-instruction)))

; part 1
(let [initial-state {:registers {"a" 0 "b" 0} :pc 0}
      final-state (execute example-program initial-state)]
  (get-in final-state [:registers "b"]))

; part 2
(let [initial-state {:registers {"a" 1 "b" 0} :pc 0}
      final-state (execute example-program initial-state)]
  (get-in final-state [:registers "b"]))
