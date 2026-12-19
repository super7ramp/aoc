(ns twelve)

(def input (slurp "2015/12/input.txt"))

; part 1
(reduce + (map parse-long (re-seq #"-?\d+" input)))

; part 2
(require '[clojure.repl.deps :as deps])
(deps/add-lib 'org.clojure/data.json {:mvn/version "2.5.2"})
(require '[clojure.data.json :as json]
         '[clojure.walk :as w])

(defn double-counted? [entry]
  (and (map? entry) (some #{"red"} (vals entry))))

(->> (json/read-str input)
     (w/prewalk #(when-not (double-counted? %) %))
     (tree-seq coll? identity)
     (filter number?)
     (reduce +))
