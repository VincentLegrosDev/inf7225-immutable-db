(ns portfolio-datomic.prices
  (:require [datomic.api :as d]
            [portfolio-datomic.queries.assets :as queries
             ])
  (:import [java.time LocalDate ZoneOffset]
           [java.util Date]))

(defn create-price
  "Crée ou met à jour le cours directement sur l'actif."
  [conn {:keys [symbol date close]}]
  (let [asset-id (queries/find-asset-id conn symbol)]
    (when-not asset-id
      (throw (ex-info "Actif introuvable dans Datomic."
                      {:symbol symbol})))

    (let [date-str (if (keyword? date) (name date) (str date))
          market-date (LocalDate/parse date-str)
          date-instant (-> market-date
                           (.atStartOfDay ZoneOffset/UTC)
                           (.toInstant)
                           (Date/from))
          price-amount (bigdec close)]
      (queries/insert-price conn asset-id price-amount date-instant)

      

      (queries/find-price conn symbol))))

(defn find-price-history
  [conn symbol]
  (let [asset-id (queries/find-asset-id conn symbol)]
    (when-not asset-id
      (throw (ex-info "Actif introuvable dans Datomic."
                      {:symbol symbol})))
    (let [history-db (d/history (d/db conn))]
      (queries/find-price-data history-db asset-id)
      )
    ))


