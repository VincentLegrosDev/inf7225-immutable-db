(ns portfolio-datomic.queries.assets
  (:require [clojure.pprint :as pprint]
            [datomic.api :as d]))

(defn find-asset-id
  [conn symbol]
  (d/q '[:find ?asset .
         :in $ ?symbol
         :where [?asset :asset/symbol ?symbol]]
       (d/db conn)
       symbol))

(defn create-asset
  "Créer un actif seulement si il n'existe pas déjà.
   Retourne son ID"
  [conn {:keys [symbol name currency]}]
  (if-let [existing (find-asset-id conn symbol)]
    existing
    (do 
      @(d/transact conn
                   [{:db/id (d/tempid :db.part/user)
                     :asset/symbol symbol
                     :asset/name name
                     :asset/currency currency}])
      (find-asset-id conn symbol))))

(defn prices-history 
  [conn symbol]
  (d/q '[:find ?price  ?date
         :in $ ?symbol
         :where 
         [?asset :asset/symbol ?symbol]
         [?asset :asset/price ?price]
         [?asset :asset/price-date ?date]]
       (d/history (d/db conn))
       symbol))


(defn price-history-as-of
  [conn symbol instant]
  (d/q '[:find ?price  ?date
         :in $ ?symbol
         :where 
         [?asset :asset/symbol ?symbol]
         [?asset :asset/price ?price]
         [?asset :asset/price-date ?date]]
       (d/as-of (d/db conn) instant)
       symbol))

(defn find-price
  "Retourne le cours courant d'un actif."
  [conn symbol]
  (println "price find...")
  (d/q '[:find ?price .
         :in $ ?symbol
         :where
         [?asset :asset/symbol ?symbol]
         [?asset :asset/price ?price]]
       (d/db conn)
       symbol))

(defn find-price-data
  [db symbol]
  (d/q '[:find ?tx-time ?price ?op-symbole ?op-price
         :keys time price op1 op2
         :in $ ?symbol
         :where 
         [?asset-id :asset/symbol ?symbol _ ?op-symbole]
         [?asset-id :asset/price ?price ?tx ?op-price]
         [?tx :db/txInstant ?tx-time]]
       db
       symbol))

(defn insert-price
  [conn asset-id price-amount date-instant]
  @(d/transact conn
               [{:db/id asset-id
                 :asset/price price-amount
                 :asset/price-date date-instant}]))

(defn insert-prices
  "Inserts multiple prices for assets in a single transaction.
   `prices` should be a collection of maps, e.g.,
   [{:asset-id 17592186045418, :price-amount 100.0, :date-instant #inst \"2026-10-16\"}]"
  [conn prices]
  @(d/transact conn
               (mapv (fn [{:keys [asset-id price-amount date-instant]}]
                       {:db/id asset-id
                        :asset/price price-amount
                        :asset/price-date date-instant})
                     prices)))


(defn get-assets-prices-list
  "Retourne la liste des symboles avec leurs prix"
  [conn] (d/q '[:find  ?symbol ?name ?price ?price-date ?currency
                :where
                [?asset :asset/symbol ?symbol]
                [?asset :asset/name ?name]
                [?asset :asset/price ?price]
                [?asset :asset/price-date ?price-date]
                [?asset :asset/currency ?currency]]
              (d/db conn)))


;




