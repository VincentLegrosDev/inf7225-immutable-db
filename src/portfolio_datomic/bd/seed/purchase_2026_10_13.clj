(ns portfolio-datomic.bd.seed.purchase-2026-10-13
  (:require [datomic.api :as d]
            [portfolio-datomic.queries.assets :as assets])
  (:import [java.time LocalDate ZoneOffset]
           [java.util Date UUID]))

(defn today-at-utc
  []
  (-> (LocalDate/now ZoneOffset/UTC)
      (.atStartOfDay ZoneOffset/UTC)
      (.toInstant)
      (Date/from)))

(defn buy!
  "Enregistre un achat au dernier cours collecté pour le titre."
  [conn portfolio-id symbol quantity]
  (let [asset-id (assets/find-asset-id conn symbol)
        price (assets/find-price conn symbol)
        executed-at (today-at-utc)]
    (when-not asset-id
      (throw (ex-info "Actif introuvable." {:symbol symbol})))
    (when-not price
      (throw (ex-info "Aucun cours collecté pour cet actif."
                      {:symbol symbol})))
    (let [transaction-id (UUID/randomUUID)]
      @(d/transact
        conn
        [{:db/id (d/tempid :db.part/user)
          :transaction/id transaction-id
          :transaction/portfolio portfolio-id
          :transaction/asset asset-id
          :transaction/action :buy
          :transaction/quantity (bigdec quantity)
          :transaction/price (bigdec (str price))
          :transaction/executed-at executed-at}])
      {:symbol symbol
       :quantity quantity
       :price price
       :transaction-id transaction-id})))

(defn -main
  [& _]
  (let [db-uri "datomic:dev://localhost:4334/portfolio-datomic"
        conn (d/connect db-uri)
        portfolio-id
        (d/q '[:find ?portfolio .
               :where [?portfolio :portfolio/name "Long terme"]]
             (d/db conn))]
    (when-not portfolio-id
      (throw (ex-info "Portefeuille Long terme introuvable." {})))
    (doseq [[symbol quantity] [["AAPL" "5"]
                               ["MSFT" "3"]
                               ["NVDA" "2"]]]
      (println (buy! conn portfolio-id symbol quantity)))))
