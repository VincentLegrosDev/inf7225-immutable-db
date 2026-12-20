(ns portfolio-datomic.queries.system
  (:require [datomic.api :as d]))


(defn extract-txs [conn transactions]
  (for [{:keys [data]} transactions
        [e a v tx op] data]
    [e (d/ident (d/db conn) a) v tx op]) )

(defn get-transactions-range [conn instant1 instant2]
  (d/tx-range (d/log conn) instant1 instant2))


(defn find-entity-changes-between
  [conn debut fin]
  (d/q '[:find [(pull ?e [*]) ...]
         :in $ ?log ?t1 ?t2
         :where [(tx-ids ?log ?t1 ?t2) [?tx ...]]
         [(tx-data ?log ?tx) [[?e _ _ _ _]]]]
       (d/db conn)
       (d/log conn)
       debut
       fin))

(defn transaction-count [conn date-debut date-fin]
 (d/q '[:find (count ?tx) .
       :in $ ?log ?start ?end
       :where [(tx-ids ?log ?start ?end) [?tx ...]]]
     (d/db conn)
     (d/log conn)
     date-debut
     date-fin))


(defn find-change [db target-tx-id]
  (d/q '[:find ?e ?attribut-name ?v
         :keys id attribut value
         :in $ ?tx
         :where
         [?e ?a ?v ?tx true]
         [?a :db/ident ?attribut-name]]
       (d/history db) target-tx-id))


(defn describe-entite [conn nom]
  (d/q '[:find ?attr
         :in $ ?entite
         :where [?id ?entite]
         [?id ?a]
         [?a :db/ident ?attr]] (d/db conn) nom))

(defn transact-time [conn attr]
  (d/q
   '[:find ?inst
    :where [_ ?entite _ ?tx]
    [?tx :db/txInstant ?inst]] (d/db conn) attr))