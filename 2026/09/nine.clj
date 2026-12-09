(ns nine
  (:require [clojure.string :as str]))

(def input (slurp "2026/09/input.txt"))

(defn damaged? [tile]
  (= \. tile))

(def initial-board
  (let [lines (str/split-lines input)
        row-count (count lines)
        col-count (count (first lines))]
    {:tiles (mapv vec lines)
     :damaged (into #{} (for [row (range row-count), col (range col-count)
                              :let [tile (get-in lines [row col])]
                              :when (damaged? tile)]
                          [row col]))
     :row-count row-count
     :col-count col-count}))

(defn up [[row col]] [(- row 1) col])
(defn right [[row col]] [row (+ col 1)])
(defn down [[row col]] [(+ row 1) col])
(defn left [[row col]] [row (- col 1)])
(def neighbors (juxt up right down left))

(defn connected-up? [{:keys [tiles]} pos]
  (let [up-tile (get-in tiles (up pos))]
    (or (= \| up-tile) (= \7 up-tile) (= \F up-tile))))

(defn connected-right? [{:keys [tiles]} pos]
  (let [right-tile (get-in tiles (right pos))]
    (or (= \- right-tile) (= \J right-tile) (= \7 right-tile))))

(defn connected-down? [{:keys [tiles]} pos]
  (let [down-tile (get-in tiles (down pos))]
    (or (= \| down-tile) (= \J down-tile) (= \L down-tile))))

(defn connected-left? [{:keys [tiles]} pos]
  (let [left-tile (get-in tiles (left pos))]
    (or (= \- left-tile) (= \L left-tile) (= \F left-tile))))

(defn obstructed-up? [{:keys [tiles] :as board} pos]
  (and (not (damaged? (get-in tiles (up pos))))
       (not (connected-up? board pos))))

(defn obstructed-right? [{:keys [tiles] :as board} pos]
  (and (not (damaged? (get-in tiles (right pos))))
       (not (connected-right? board pos))))

(defn obstructed-down? [{:keys [tiles] :as board} pos]
  (and (not (damaged? (get-in tiles (down pos))))
       (not (connected-down? board pos))))

(defn obstructed-left? [{:keys [tiles] :as board} pos]
  (and (not (damaged? (get-in tiles (left pos))))
       (not (connected-left? board pos))))

(defn must-be-F? [board pos]
  (or (and (obstructed-left? board pos)
           (obstructed-up? board pos))
      (and (connected-right? board pos)
           (connected-down? board pos))))

(defn must-be-7? [board pos]
  (or (and (obstructed-right? board pos)
           (obstructed-up? board pos))
      (and (connected-left? board pos)
           (connected-down? board pos))))

(defn must-be-L? [board pos]
  (or (and (obstructed-left? board pos)
           (obstructed-down? board pos))
      (and (connected-up? board pos)
           (connected-right? board pos))))

(defn must-be-J? [board pos]
  (or (and (obstructed-right? board pos)
           (obstructed-down? board pos))
      (and (connected-up? board pos)
           (connected-left? board pos))))

(defn must-be--? [board pos]
  (or (and (obstructed-up? board pos)
           (obstructed-down? board pos))
      (and (connected-left? board pos)
           (connected-right? board pos))))

(defn must-be-|? [board pos]
  (or (and (obstructed-left? board pos)
           (obstructed-right? board pos))
      (and (connected-up? board pos)
           (connected-down? board pos))))

(defn analyze [board pos]
  (cond
    (must-be-F? board pos) \F
    (must-be-7? board pos) \7
    (must-be-L? board pos) \L
    (must-be-J? board pos) \J
    (must-be-|? board pos) \|
    (must-be--? board pos) \-))

(defn fill [board [pos tile]]
  (-> board
      (update :damaged disj pos)
      (update :tiles assoc-in pos tile)))

(defn get-print-time [tile]
  (case tile
    (\# \.) 0
    \| 2
    \- 3
    \F 5
    \7 7
    \L 11
    \J 13))

(defn total-print-time [{:keys [tiles row-count col-count]}]
  (reduce + (for [row (range row-count)
                  col (range col-count)
                  :let [tile (get-in tiles [row col])
                        pos-factor (+ 1 row (* 1000 col))]]
              (* pos-factor (get-print-time tile)))))

; part 1
(loop [board initial-board
       pos-to-analyze (:damaged board)]
  (if (empty? pos-to-analyze)
    (total-print-time board)
    (let [deduced-tiles (->> pos-to-analyze
                             (map #(analyze board %))
                             (zipmap pos-to-analyze)
                             (filter #(some? (second %))))
          updated-board (reduce fill board deduced-tiles)
          still-damaged-pos (:damaged updated-board)
          new-pos-to-analyze (->> (keys deduced-tiles)
                                  (mapcat neighbors)
                                  (distinct)
                                  (filter #(contains? still-damaged-pos %)))]
      (recur updated-board new-pos-to-analyze))))
