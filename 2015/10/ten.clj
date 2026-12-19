(ns ten)

(def input (slurp "2015/10/input.txt"))

(defn say
  ([s]
   (->> (partition-by identity s)
        (map #(str (count %) (first %)))
        (apply str)))
  ([s times]
   (if (pos? times)
     (recur (say s) (dec times))
     s)))

; part 1
(count (say input 40))

; part 2
(count (say input 50))
