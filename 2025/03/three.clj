(ns three
  (:require [clojure.string :as str]))

(defn- parse-bank [line]
  (->> line
       (mapv #(parse-long (str %)))))

(defn parse-banks [input]
  (->> (str/split-lines input)
       (map parse-bank)))

(defrecord IndexedBattery [index joltage])

(defn- pow [base exp]
  (reduce * (repeat exp base)))

(defn- find-max-joltage [batteries turned-on-battery-count]
  (let [battery-count (count batteries)
        indexed-batteries (into [] (map-indexed ->IndexedBattery) batteries)]
    (loop [selected-count 0, joltage 0, search-start 0]
      (if (== selected-count turned-on-battery-count)
        joltage
        (let [search-end (- battery-count (- turned-on-battery-count selected-count 1))
              joltest-battery (->> (subvec indexed-batteries search-start search-end)
                                   (sort-by (juxt :joltage (comp - :index)))
                                   last)
              added-joltage (* (:joltage joltest-battery) (pow 10 (- turned-on-battery-count selected-count 1)))]
          (recur (inc selected-count)
                 (+ joltage added-joltage)
                 (inc (:index joltest-battery))))))))

(defn find-max-total-joltage
  ([banks]
   (find-max-total-joltage banks 2))
  ([banks turned-on-battery-count]
   (->> banks
        (map #(find-max-joltage % turned-on-battery-count))
        (reduce +))))

(def input (slurp "input.txt"))

(let [banks (parse-banks input)]
  (println "Part 1:")
  (println "Max total joltage (2 batteries turned on by bank):" (find-max-total-joltage banks))
  (println "Part 2:")
  (println "Max total joltage (12 batteries turned on by bank):" (find-max-total-joltage banks 12)))
