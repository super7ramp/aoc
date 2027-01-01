(ns nineteen
  (:require [clojure.string :as str]))

(defn parse-category [category]
  (case category
    "x" :coolness
    "m" :musicality
    "a" :aerodynamism
    "s" :shininess))

(defn parse-rule [rule]
  (cond
    (= rule "A") [:accepted]
    (= rule "R") [:rejected]
    (not (str/includes? rule ":")) [rule]
    :else (let [[_ category comparator number workflow] (re-matches #"([xmas])(<|>)(\d+):([a-z]+|A|R)" rule)
                comparator (keyword comparator)
                category (parse-category category)
                number (parse-long number)
                workflow (case workflow "A" :accepted, "R" :rejected, workflow)]
            [comparator category number workflow])))

(defn parse-workflow [workflow]
  (let [[_ name rules] (re-matches #"(\w+)\{(.+)\}" workflow)
        rules (mapv parse-rule (str/split rules #","))]
    {name rules}))

(defn parse-rating [rating]
  (->> (re-seq #"[xmas]|\d+" rating)
       (partition 2)
       (map (fn [[category score]] [(parse-category category) (parse-long score)]))
       (into {})))

(defn rule-applicable? [rating rule]
  (or (= 1 (count rule))
      (let [[comparator category compared] rule]
        (if (= :< comparator)
          (< (get rating category) compared)
          (> (get rating category) compared)))))

(defn evaluate [rating rules]
  (->> rules
       (filter #(rule-applicable? rating %))
       (first)
       (last))) ; result of a rule is its last element

(defn accepted? [rating workflows]
  (loop [workflow (get workflows "in")]
    (let [result (evaluate rating workflow)]
      (case result
        :accepted true
        :rejected false
        (recur (get workflows result))))))

(def input-sections (str/split (slurp "2023/19/input.txt") #"(\r?\n){2}"))

(def workflows
  "
   Looks like this:

   ```
   {\"px\" [[:< :aerodynamism 2006 \"qkq\"] [:> :musicality 2090 :accepted] [\"rfg\"]],
    \"lnx\" [[:> :musicality 1548 :accepted] [:accepted]],
    \"hdj\" [[:> :musicality 838 :accepted] [\"pv\"]],
    ; ...
    \"in\" [[:< :shininess 1351 \"px\"] [\"qqz\"]]}
   ```
   "
  (->> (first input-sections)
       (str/split-lines)
       (map parse-workflow)
       (into {})))

(def ratings (->> (second input-sections)
                  (str/split-lines)
                  (mapv parse-rating)))

; part 1
(->> ratings
     (filter #(accepted? % workflows))
     (mapcat vals)
     (reduce +))
