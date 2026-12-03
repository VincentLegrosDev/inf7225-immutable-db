(ns portfolio-datomic.queries.system-transaction
  (:require [datomic.api :as d]))

;
(defn find-all-tx-info [db]
  (->> (d/q '[:find ?tx ?date
              :where [?tx :db/txInstant ?date]]
            db)
       (sort-by second)))

(defn find-change [db target-tx-id]
  (d/q '[:find ?e ?aname ?v
         :keys id attribut value
         :in $ ?tx
         :where
         [?e ?a ?v ?tx true]
         [?a :db/ident ?aname]]
       (d/history db) target-tx-id))
;
(defn tx-at-or-before [db instant] 
  (d/q '[:find (min ?tx) .
         :in $ ?instant
         :where
         [?tx :db/txInstant ?tx-instant]
         [(<= ?tx-instant ?instant)]]
       db instant))
;
(defn tx-at-or-after [db instant] 
  (d/q '[:find (max ?tx) .
         :in $ ?instant
         :where
         [?tx :db/txInstant ?tx-instant]
         [(>= ?tx-instant ?instant)]]
       db instant))