(ns portfolio-datomic.market-data-collector
  (:require [datomic.api :as d]
            [portfolio-datomic.market-data :as market]
            [portfolio-datomic.queries.assets :as queries]
            [portfolio-datomic.bd.schema :as schema]
            [portfolio-datomic.bd.seed.assets :as seed])
  (:import  [java.util.concurrent Executors TimeUnit]))

(def symbols
  ["AAPL" "MSFT" "NVDA" "AMZN" "GOOGL" "META" "TSLA" "AMD" "ORCL" "NFLX" "INTC" "IBM" "CSCO" "CRM" "ADBE" "QCOM" "AVGO"  "COST" "JPM" "V"])

(defn to-date [date-str]
  (-> (java.time.LocalDate/parse date-str)
      (.atStartOfDay java.time.ZoneOffset/UTC)
      (.toInstant)
      (java.util.Date/from)))

(defn format-data [conn responses]
  (map (fn [{:keys [symbol close date]}] 
         {:asset-id (queries/find-asset-id conn symbol) 
          :symbol symbol
          :price-amount (bigdec close)
          :date-instant (to-date (name date))}) responses))

(defn collect! [conn]
  (->> symbols
   (market/fetch-all-daily-close-price)
   (format-data conn) 
   (queries/insert-prices conn)))

(defn run-collection!
  [conn]
  (try 
    (collect! conn)
    (catch Exception e 
      (println "Erreur pendant la collecte :" (.getMessage e)))))

(def db-uri "datomic:dev://localhost:4334/portfolio-datomic")

(defn -main
  [& _args]
  (d/create-database db-uri)
  (let [conn (d/connect db-uri)]
    (schema/install-schema! conn)
    (seed/seed-assets conn)
    (run-collection! conn)))