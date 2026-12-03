(ns portfolio-datomic.valuation
  (:require [datomic.api :as d] 
            [portfolio-datomic.time-utility :as time]
            [portfolio-datomic.queries.asset-transactions :as trx]
            [portfolio-datomic.format :as format]))

(defn average-cost [{:keys [quantity total-cost]}]
  (if (== quantity 0M) 0M (with-precision 36 (/ total-cost quantity))))

(defn sum-bigdecimal-by [key positions]
  (reduce + 0M (map key positions)))

(defn reduce-transactions [transactions]
  (reduce
   (fn [acc tsx]
     (case (:action tsx)
       :buy {:quantity (+ (:quantity acc) (:quantity tsx))
             :total-cost (+ (:total-cost acc) (:total-price tsx))
             :realized-sell (:realized-sell acc)
             :sell-price (:sell-price tsx)}
       ;; calcule de la moyenne mobile. 
       :sell (let [cost-of-sold (* (:quantity tsx) (average-cost acc))]
               {:quantity (- (:quantity acc) (:quantity tsx))
                :total-cost (- (:total-cost acc) cost-of-sold)
                :realized-sell (+ (:realized-sell acc) (:total-price tsx))
                :sell-price (:sell-price tsx)})))
   {:quantity 0M
    :total-cost 0M
    :realized-sell 0M
    :sell-price 0M}
   (sort-by :executed-at transactions)))

(defn process [symbol valuation]
  (let [quantity (:quantity valuation)
        sell-price (:sell-price valuation)]
    (-> valuation
        (assoc :symbol symbol)
        (assoc :market-value (* quantity sell-price))
        (assoc :average-cost (average-cost valuation)))))

(defn calculate-assets-valuations [grouped-transactions]
  (keep (fn [[symbol, transactions]]
          (->> transactions
               (reduce-transactions)
               (process symbol))) grouped-transactions))

(defn calculate-total-valuation [valuation-by-asset]
  (let [total-market-value (sum-bigdecimal-by :market-value valuation-by-asset)
        total-cost (sum-bigdecimal-by :total-cost valuation-by-asset)]
    {:positions valuation-by-asset
     :total-market-value  total-market-value
     :total-cost total-cost
     :total-unrealized-gain (- total-market-value total-cost)}))


;Pour une comptabilité exacte (coût moyen mobile / FIFO) : Votre fichier valuation.clj actuel (requête Datalog pour lire les faits + reduce-transactions en Clojure) est la seule vraie façon de faire en Datomic — c'est d'ailleurs pour cette raison que Datomic est conçu pour tourner directement dans le processus Clojure
(defn valuation
  [conn portfolio-id]
  (let [transactions (trx/fetch-portfolio-transactions-as-of portfolio-id (d/db conn) (d/db conn))]
    (->> transactions
         (group-by :symbol)
         calculate-assets-valuations
         calculate-total-valuation)))

(defn valuation-as-of
  [conn portfolio-id portfolio-date price-date]
  (let [price-db (d/as-of (d/db conn) (time/str-inst price-date))
        portfolio-db (d/as-of (d/db conn) (time/str-inst portfolio-date))
        transactions (trx/fetch-portfolio-transactions-as-of portfolio-id portfolio-db price-db)]
    (->> transactions
         (group-by :symbol)
         calculate-assets-valuations
         calculate-total-valuation)))

(defn print-report
  ([conn portfolio-id]
   (->> portfolio-id
        (valuation conn)
        format/print-portfolio-report))
  ([conn portfolio-id date]
   (->> date
        (valuation-as-of conn portfolio-id date)
        format/print-portfolio-report))
  ([conn portfolio-id portfolio-date price-date]
   (->> price-date 
        (valuation-as-of conn portfolio-id portfolio-date)
        format/print-portfolio-report)))




