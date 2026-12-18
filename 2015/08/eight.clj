(ns eight
  (:require [clojure.string :as str]))

(def literals (str/split-lines (slurp "2015/08/input.txt")))

(defn hex-str->char [hex-str]
  (char (Integer/parseInt hex-str 16)))

; clojure.core's "read-string" doesn't support \x.. escape, hence this custom read
(defn read-str [s]
  (-> s
      (str/replace #"\\x([0-9a-f]{2})" (fn [[_ match]] (str (hex-str->char match))))
      (str/replace #"\\(\")" "$1")
      (str/replace #"\\(\\)" "$1")
      (str/replace #"^\"|\"$" "")))

; part 1
(->> literals
     (map #(- (count %) (count (read-str %))))
     (reduce +))

; part 2
(->> literals
     (map #(- (count (pr-str %)) (count %)))
     (reduce +))
