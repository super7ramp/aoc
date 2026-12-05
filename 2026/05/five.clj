(ns five
  (:require [clojure.set :as set]
            [clojure.string :as str]))

(defn capped [f]
  (fn [n]
    (let [res (f n)]
      (if (< res 10000)
        res
        n))))

(defn btn->fn [btn]
  (let [btn-content (subs btn 1 (- (count btn) 1))]
    (capped
     (cond
       (= \* (first btn-content))
       (let [operand (Integer/parseInt (subs btn-content 1))]
         (fn [n] (* n operand)))

       (= \/ (first btn-content))
       (let [operand (Integer/parseInt (subs btn-content 1))]
         (fn [n] (quot n operand)))

       (str/includes? btn-content "->")
       (let [match (first btn-content), replacement (nth btn-content 3)]
         (fn [n] (Integer/parseInt (str/replace (str n) match replacement))))

       (= "oct" btn-content)
       (fn [n] (Integer/parseInt (Integer/toOctalString n)))

       (= "bksp" btn-content)
       (fn [n] (quot n 10))

       :else
       (let [operand (Integer/parseInt btn-content)]
         (fn [n] (+ (* n 10) operand)))))))

(def input (slurp "2026/05/input.txt"))
(def buttons (mapv btn->fn (str/split input #" ")))

; part 1
(reduce + (loop [nums [0], count 3]
            (if (= 0 count)
              nums
              (recur (distinct (for [number nums, button buttons] (button number)))
                     (- count 1)))))

; part 2
(reduce + (loop [nums #{0}, all-nums #{0}]
            (let [next-nums (set (for [num nums, button buttons] (button num)))
                  new-nums (set/difference next-nums all-nums)]
              (if (empty? new-nums)
                all-nums
                (recur new-nums (set/union all-nums new-nums))))))
