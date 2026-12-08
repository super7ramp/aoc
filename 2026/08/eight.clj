(ns eight
  (:require [clojure.string :as str]))

(def input (->> (slurp "2026/08/input.txt")
                (str/split-lines)
                (map #(second (str/split % #": ")))))

(def seed (first input))
(def password-start (- (Integer/parseInt (second input)) 1))
(def password-length (Integer/parseInt (last input)))
(def password-end (+ password-start password-length))

; part 1
(loop [extended-seed seed, n 1]
  (if (>= (count extended-seed) password-end)
    (subs extended-seed password-start password-end)
    (recur (str extended-seed (str/reverse (subs extended-seed (- n 1) (+ n n -1))))
           (+ n 1))))
