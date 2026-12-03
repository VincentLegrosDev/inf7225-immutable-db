
(ns portfolio-datomic.trading
  (:require [datomic.api :as d]
            [portfolio-datomic.queries.assets :as assetsQueries]
            [portfolio-datomic.queries.portfolios :as portfolioQueries]
            [portfolio-datomic.queries.asset-transactions :as trxQueries])
  (:import [java.time Instant LocalDate ZoneOffset]
           [java.util Date]))


(defn validate-transaction [action quantity price symbol portfolio-id conn]
  (when-not (#{:buy :sell} action)
    (throw (ex-info "Invalid transaction action"
                    {:action action})))

  (when-not (and (number? price) (pos? price))
    (throw (ex-info "Price must be positive"
                    {:price price})))
  
    (when-not (d/entid (d/db conn) portfolio-id)
      (throw (ex-info "Portfolio not found"
                      {:portfolio-id portfolio-id})))

  (let [asset-id (assetsQueries/find-asset-id conn symbol)]
    (when-not asset-id
      (throw (ex-info "Asset not found"
                      {:symbol symbol})))
    
    (when (and (= action :sell)
               (> quantity (trxQueries/find-position-quantity conn portfolio-id asset-id)))
      (throw (ex-info "Insufficient quantity for sale"
                      {:symbol symbol
                       :quantity quantity
                       :available (trxQueries/find-position-quantity conn portfolio-id asset-id)})))
  (println "kaiss")
    asset-id))

(defn create-date [executed-at]
  (cond
    (instance? Date executed-at) executed-at
    (instance? Instant executed-at) (Date/from executed-at)
    (nil? executed-at) (Date/from (Instant/now))
    :else
    (throw (ex-info "executed-at must be a Date or Instant"
                    {:executed-at executed-at}))))

(defn convert-to-bigdecimal [number]
  (if (instance? java.math.BigDecimal number)
    number
    (bigdec (str number))))


(defn today-at-utc []
  (-> (LocalDate/now ZoneOffset/UTC)
      (.atStartOfDay ZoneOffset/UTC)
      (.toInstant)
      (Date/from)))

(defn create-transaction!
  [conn {:keys [portfolio-id symbol action quantity price]}]
  (let [asset-id (validate-transaction action quantity price symbol portfolio-id conn)
        quantity (convert-to-bigdecimal quantity)
        price (convert-to-bigdecimal price)
        tempid (d/tempid :db.part/user)
        result (trxQueries/insert-transaction-data!
                conn 
                tempid 
                portfolio-id 
                asset-id 
                action 
                quantity 
                price
                (today-at-utc))]
    (first (vals (:tempids result)))))

(defn trade-asset! [conn email portfolio-name quantity symbole action]
  (let [portfolio-id (portfolioQueries/find-portfolio-id conn email portfolio-name)
        price (assetsQueries/find-price conn symbole)]
    
    (println (str "portfolio-id " portfolio-id " price " price )) 
    (create-transaction!
     conn 
     {
      :portfolio-id portfolio-id, 
      :symbol symbole
      :action action
      :quantity quantity
      :price  price
      })
    ))

(defn buy-asset! [conn email portfolio-name quantity symbole]
  (trade-asset! conn email portfolio-name quantity symbole :buy))

(defn sell-asset! [conn email portfolio-name quantity symbole]
  (trade-asset! conn email portfolio-name quantity symbole :sell))