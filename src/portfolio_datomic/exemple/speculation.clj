(ns portfolio-datomic.exemple.speculation
  (:require [datomic.api :as d]
            [portfolio-datomic.bd.portfolio-connection :as portfolio-conn]
            [portfolio-datomic.bd.schema.portfolio :as portfolio-schema]
            [portfolio-datomic.bd.setup-connection :as c]
            [portfolio-datomic.queries.asset-transactions :as trx]
            [portfolio-datomic.queries :as q]
            [portfolio-datomic.valuation :as v]
            [portfolio-datomic.format :as format]) 
  (:import
   [java.util UUID]))

(defn valuation
  [portfolio-id portfolio-db price-db]
  (let [transactions 
        (trx/fetch-portfolio-transactions-as-of portfolio-id portfolio-db price-db)]
    (->> transactions
         (group-by :symbol)
         v/calculate-assets-valuations
         v/calculate-total-valuation
         format/print-portfolio-report)))

(def date #inst "2026-12-15")
(def user-email "test.investor@example.com")

(defn -main []
  (let [conn (c/setup-connection 
              portfolio-conn/db-uri 
              portfolio-schema/schema)
        portfolio-id (ffirst (q/find-portfolio-by-email conn user-email))
        nvda-asset-price (ffirst (q/price-history-as-of conn "NVDA" date))
        v-asset-price (ffirst (q/price-history-as-of conn "V" date))
        nvda-asset-id (q/find-asset-id conn "NVDA")
        v-asset-id (q/find-asset-id conn "V")
        speculative-bd (d/with 
                        (d/db conn) 
                        [{:db/id "temp-tx-nvda" 
                          :transaction/id (UUID/randomUUID) 
                          :transaction/portfolio portfolio-id 
                          :transaction/asset nvda-asset-id 
                          :transaction/action :buy 
                          :transaction/quantity 10M 
                          :transaction/price nvda-asset-price 
                          :transaction/executed-at date} 
                         {:db/id "temp-tx-v" 
                          :transaction/id (UUID/randomUUID) 
                          :transaction/portfolio portfolio-id 
                          :transaction/asset v-asset-id 
                          :transaction/action :sell 
                          :transaction/quantity 8M 
                          :transaction/price v-asset-price 
                          :transaction/executed-at date}
                         ])]
    (println "Valuation avant la transaction")
    (valuation portfolio-id (:db-before speculative-bd) (:db-before speculative-bd))
    (println "Valuation après la transaction")
    (valuation portfolio-id (:db-after speculative-bd) (:db-after speculative-bd))

    (d/shutdown true)
    (System/exit 0)))