(ns nineteen
  (:require [clojure.string :as str]))

(def electron "e")
(defn electron? [x] (= electron x))

(defn transmutations [reagents replacement-map]
  (for [i (range (count reagents))
        replacement (get replacement-map (nth reagents i))]
    (assoc reagents i replacement)))

(defn split-reagents [electron-or-molecule]
  (if (electron? electron-or-molecule)
    [electron]
    (vec (re-seq #"[A-Z][a-z]?" electron-or-molecule))))

(defn moleculize [atoms]
  (apply str atoms))

(defn reaction [electron-or-molecule replacement-map]
  (let [reagents (split-reagents electron-or-molecule)]
    (map moleculize (transmutations reagents replacement-map))))

(defn reactions [molecules replacement-map]
  (set (mapcat #(reaction % replacement-map) molecules)))

(def input-sections (-> (slurp "2015/19/input.txt")
                        (str/split #"(\r?\n){2}")))

(def replacements (->> (first input-sections)
                       (str/split-lines)
                       (map #(str/split % #" => "))
                       (reduce (fn [acc [from to]]
                                 (update-in acc [from] conj to))
                               {})))

(def medicine-molecule (second input-sections))

; part 1
(count (reactions #{medicine-molecule} replacements))
