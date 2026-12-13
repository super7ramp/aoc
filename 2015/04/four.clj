(ns four
  (:require [clojure.string :as str])
  (:import [java.security MessageDigest]))

(def input (slurp "2015/04/input.txt"))

(defn md5-str [^String s]
  (let [md (MessageDigest/getInstance "MD5")
        digest (.digest md (.getBytes s "UTF-8"))]
    (format "%032x" (BigInteger. 1 digest))))

; part 1
(->> (range)
     (filter #(str/starts-with? (md5-str (str input %)) "00000"))
     (first))

; part 2
(->> (range)
     (filter #(str/starts-with? (md5-str (str input %)) "000000"))
     (first))
