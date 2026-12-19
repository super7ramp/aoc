(ns eleven)

(def a-code (int \a))

(defn next-letter [c]
  (let [c-int (- (int c) a-code)
        next-c-int (mod (inc c-int) 26)
        next-c (char (+ next-c-int a-code))]
    next-c))

(defn contains-increasing-straight? [s]
  (->> (partition 3 1 s)
       (some (fn [[a b c]]
               (and (= b (next-letter a))
                    (> (int b) (int a))
                    (= c (next-letter b))
                    (> (int c) (int b)))))
       (boolean)))

(defn contains-no-iol? [s]
  (nil? (re-find #"i|o|l" s)))

(defn contains-two-different-pairs? [s]
  (->> (partition 2 1 s)
       (filter #(= (first %) (last %)))
       (distinct)
       (drop 1)
       (seq)
       (boolean)))

(def valid-password? (every-pred contains-increasing-straight?
                                 contains-no-iol?
                                 contains-two-different-pairs?))

(defn next-candidate [s]
  (loop [password (vec s), i (- (count s) 1), carry true]
    (cond
      (not carry)
      (apply str password)

      (neg? i)
      (apply str \a password)

      :else
      (let [current-letter (nth password i)
            updated-letter (next-letter current-letter)]
        (recur (assoc password i updated-letter)
               (dec i)
               (< (int updated-letter) (int current-letter)))))))

(defn next-password [password]
  (loop [candidate (next-candidate password)]
    (if (valid-password? candidate)
      candidate
      (recur (next-candidate candidate)))))

(def input (slurp "2015/11/input.txt"))

; part 1
(def new-password (next-password input))
new-password

; part 2
(next-password new-password)
