(ns sixteen
  (:require [clojure.set :as set]
            [clojure.string :as str]))

(defn parse-sue [sue]
  (->> (re-seq #"\w+|\d+" sue)
       (partition 2)
       (mapv (fn [[k v]] [(keyword (str/lower-case k)) (parse-long v)]))
       (into {})))

(def sues
  (->> (slurp "2015/16/input.txt")
       (str/split-lines)
       (mapv parse-sue)))

(def mfcsam-output
  {:children 3
   :cats 7
   :samoyeds 2
   :pomeranians 3
   :akitas 0
   :vizslas 0
   :goldfish 5
   :trees 3
   :cars 2
   :perfumes 1})

(def mfcsam-compounds (set (keys mfcsam-output)))

(defn match-mfcsam? [sue]
  (= mfcsam-output (merge mfcsam-output (dissoc sue :sue))))

(defn compound->compare-fn [compound]
  (case compound
    (:cats :trees) >
    (:pomeranians :goldfish) <
    =))

(defn really-match-mfcsam? [sue]
  (let [sue-compounds (set (keys sue))
        comparison-compounds (set/intersection mfcsam-compounds sue-compounds)]
    (every? #((compound->compare-fn %) (get sue %) (get mfcsam-output %))
            comparison-compounds)))

; part 1
(:sue (first (filter match-mfcsam? sues)))

; part 2
(:sue (first (filter really-match-mfcsam? sues)))
