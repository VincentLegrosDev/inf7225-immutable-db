(ns portfolio-datomic.bd.validation)

(defn positive-quantity?
  [quantity]
  (and (number? quantity)
       (pos? quantity)))