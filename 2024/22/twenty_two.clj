(ns twenty-two
  (:require [clojure.string :as str]))

(defn mix [result secret]
  (bit-xor result secret))

(defn prune [secret]
  (mod secret 16777216))

(defn next-secret
  ([secret]
   (let [step1 (prune (mix (* secret 64) secret))
         step2 (prune (mix (quot step1 32) step1))
         step3 (prune (mix (* step2 2048) step2))]
     step3))
  ([secret n]
   (if (pos? n)
     (recur (next-secret secret) (dec n))
     secret)))

(defn secret->price [secret]
  (mod secret 10))

(defn price-seq [initial-secret n]
  (->> (iterate next-secret initial-secret)
       (map secret->price)
       (take (inc n))))

(defn change-seq [prices]
  (->> (partition 2 1 prices)
       (map #(- (second %) (first %)))
       (partition 4 1)))

(defn bananas-by-price-changes [prices]
  (->> (interleave (change-seq prices) (drop 4 prices))
       (partition 2)
       (reduce (fn [acc [change-seq price]]
                 ; only the first occurrence of a price change seq is used
                 (update acc change-seq (fnil identity price)))
               {})))

(def initial-secrets (->> (slurp "2024/22/input.txt")
                          (str/split-lines)
                          (mapv parse-long)))

; part 1
(->> initial-secrets
     (map #(next-secret % 2000))
     (reduce +))

; part 2, it takes a few seconds
(->> initial-secrets
     (map #(bananas-by-price-changes (price-seq % 2000)))
     (apply merge-with +)
     (apply max-key val))
