(ns portfolio-datomic.queries.portfolios
  (:require [datomic.api :as d])
  (:import [java.util UUID]))

(defn find-portfolio-id-by-name
  [conn user-id portfolio-name]
  (d/q '[:find ?portfolio .
         :in $ ?user ?name
         :where
         [?portfolio :portfolio/owner ?user]
         [?portfolio :portfolio/name ?name]]
       (d/db conn)
       user-id
       portfolio-name))

(defn find-portfolio-by-email [conn email]
  (d/q '[:find ?portfolio-id ?name
         :in $ ?email
         :where [?user-id :user/email ?email]
         [?portfolio-id :portfolio/owner ?user-id]
         [?portfolio-id :portfolio/name ?name]]
       (d/db conn) email))

(defn find-portfolio-id [conn email portfolio-name]
  (println email)
  (d/q '[:find ?portfolio-id .
         :in $ ?email ?name
         :where
         [?user-id  :user/email ?email]
         [?portfolio-id :portfolio/owner ?user-id]
         [?portfolio-id :portfolio/name ?name]] 
       (d/db conn) email portfolio-name)
  ) 

(defn create-portfolio!
  [conn user-id portfolio-name]
  (if-let [existing-id
           (find-portfolio-id-by-name conn user-id portfolio-name)]
    existing-id
    (let [tempid (d/tempid :db.part/user)
          result @(d/transact
                   conn
                   [{:db/id tempid
                     :portfolio/id (UUID/randomUUID)
                     :portfolio/owner user-id
                     :portfolio/name portfolio-name}])]
      (first (vals (:tempids result))))))


(defn find-position-quantity-history
  [conn portfolio-id asset-id]
  (let [db (d/db conn)
        ;; Pull the full transaction details directly from the query
        transactions
        (d/q '[:find [?tx ...] ; Find a collection of transaction IDs
               :in $ ?portfolio-id ?asset-id
               :where
               [?tx :transaction/portfolio ?portfolio-id]
               [?tx :transaction/asset ?asset-id]]
             db portfolio-id asset-id)
        
        ;; Pull attributes together cleanly
        pulled-txs (d/pull-many db '[:db/id :transaction/action :transaction/quantity :transaction/date] transactions)]
    
    (->> pulled-txs
         (sort-by :transaction/date)
         (reductions
          (fn [state tx]
            (let [action (:transaction/action tx)
                  qty (:transaction/quantity tx)
                  signed-qty (case action :buy qty :sell (- 0M qty) 0M)
                  new-total (+ (:total state) signed-qty)]
              {:total new-total
               :history (conj (:history state)
                              {:transaction-id (:db/id tx)
                               :date (:transaction/date tx)
                               :action action
                               :quantity qty
                               :signed-quantity signed-qty
                               :position-quantity new-total})}))
          {:total 0M :history []})
         last
         :history)))
