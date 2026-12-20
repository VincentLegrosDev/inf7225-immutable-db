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
       (d/db conn) email portfolio-name)) 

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