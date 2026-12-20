(ns fifteen
  (:require [clojure.string :as str]))

(def ingredient-pattern
  #"\w+: capacity (-?\d+), durability (-?\d+), flavor (-?\d+), texture (-?\d+), calories (-?\d+)")

(defn parse-ingredient [ingredient]
  (let [[_ capacity durability flavor texture calories] (re-matches ingredient-pattern ingredient)]
    {:capacity (parse-long capacity)
     :durability (parse-long durability)
     :flavor (parse-long flavor)
     :texture (parse-long texture)
     :calories (parse-long calories)}))

(defn recipes [spoon-count ingredient-count]
  (cond
    (zero? ingredient-count) '()
    (= 1 ingredient-count) (list (list spoon-count))
    :else (for [head (range (inc spoon-count))
                tail (recipes (- spoon-count head) (dec ingredient-count))]
            (cons head tail))))

(defn mix [ingredient-a ingredient-b]
  (merge-with + ingredient-a ingredient-b))

(defn add-spoons [ingredient n]
  (update-vals ingredient #(* n %)))

(defn make-cookie [recipe-proportions ingredients]
  (let [cookie (->> recipe-proportions
                    (map-indexed #(add-spoons (nth ingredients %1) %2))
                    (reduce mix))]
    (update-vals cookie #(max 0 %))))

(defn score-without-calories [cookie]
  (reduce * (vals (dissoc cookie :calories))))

(defn most-delicious-cookie-score [cookies]
  (reduce max (map score-without-calories cookies)))

(def ingredients
  (->> (slurp "2015/15/input.txt")
       (str/split-lines)
       (mapv parse-ingredient)))

(def cookies
  (->> (recipes 100 (count ingredients))
       (map #(make-cookie % ingredients))))

; part 1
(most-delicious-cookie-score cookies)

; part 2
(most-delicious-cookie-score (filter #(= 500 (:calories %)) cookies))
