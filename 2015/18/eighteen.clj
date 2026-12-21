(ns eighteen
  (:require [clojure.string :as str]))

(defn up [[row col]] [(dec row) col])
(defn up-right [[row col]] [(dec row) (inc col)])
(defn right [[row col]] [row (inc col)])
(defn down-right [[row col]] [(inc row) (inc col)])
(defn down [[row col]] [(inc row) col])
(defn down-left [[row col]] [(inc row) (dec col)])
(defn left [[row col]] [row (dec col)])
(defn up-left [[row col]] [(dec row) (dec col)])
(def neighbors (juxt up up-right right down-right down down-left left up-left))

(def on \#)
(def off \.)
(defn is-on? [light] (= on light))

(defn on-count [grid]
  (->> (flatten grid)
       (filter is-on?)
       (count)))

(defn neighbor-on-count [grid pos]
  (->> (neighbors pos)
       (map #(get-in grid %))
       (filter is-on?)
       (count)))

(defn next-state [light neighbor-ons]
  (if (is-on? light)
    (if (<= 2 neighbor-ons 3) on off)
    (if (= 3 neighbor-ons) on off)))

(defn update-light-using-previous [previous-lights lights pos]
  (update-in lights pos next-state (neighbor-on-count previous-lights pos)))

(defn animate
  ([lights]
   (let [update-light (partial update-light-using-previous lights)]
     (reduce update-light
             lights
             (for [row (range (count lights))
                   col (range (count (first lights)))]
               [row col]))))
  ([lights times]
   (if (pos? times)
     (recur (animate lights) (dec times))
     lights)))

(defn switch-on-corners [lights]
  (let [rows (count lights), cols (count (first lights))]
    (-> lights
        (assoc-in [0 0] on)
        (assoc-in [(dec rows) 0] on)
        (assoc-in [(dec rows) (dec cols)] on)
        (assoc-in [0 (dec cols)] on))))

(defn animate-with-stuck-corners
  ([lights]
   (-> (switch-on-corners lights)
       (animate)
       (switch-on-corners)))
  ([lights times]
   (if (pos? times)
     (recur (animate-with-stuck-corners lights) (dec times))
     lights)))

(def initial-lights (->> (slurp "2015/18/input.txt")
                         (str/split-lines)
                         (mapv vec)))

; part 1
(on-count (animate initial-lights 100))

; part 2
(on-count (animate-with-stuck-corners initial-lights 100))
