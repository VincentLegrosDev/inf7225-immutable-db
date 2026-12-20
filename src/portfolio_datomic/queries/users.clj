(ns portfolio-datomic.queries.users
  (:require [datomic.api :as d])
  (:import [java.util UUID]))

(defn fetch-users [conn] 
  (d/q '[:find ?user-id ?firstname ?lastname ?email
         :where [?user-id :user/firstname ?firstname]
         [?user-id :user/lastname ?lastname]
         [?user-id :user/email ?email]] 
       (d/db conn)))

(defn find-old-email  [conn]
  (d/q '[:find ?email 
         :where [?user-id :user/email ?email _ false] ]
       (d/history (d/db conn))))

(defn find-user-email [conn firstname lastname]
  (d/q '[:find ?email 
         :in $ ?firstname lastname
         :where [?user-id :user/email ?email] 
         [?user-id :user/firstname ?firstname]
         [?yser-id :user/lastname ?lastname]]
       (d/db conn) firstname lastname))

(defn find-user-by-email
  [conn email]
  (d/q '[:find ?id ?user-id ?firstname ?lastname ?email
         :in $ ?email
         :where [?id :user/id ?user-id]
         [?id :user/firstname ?firstname]
         [?id :user/lastname ?lastname]
         [?id :user/email ?email]] 
       (d/db conn) email)) 

(defn find-user-id-by-email
  [conn email]
  (d/q '[:find ?user-id .
         :in $ ?email 
         :where [?user-id :user/email ?email]]
       (d/db conn) 
       email))

(defn find-user-portfolio-by-assets-detail-2
  [conn]
  (d/q '[:find (pull ?portfolio 
                     [:portfolio/name
                      {:portfolio/owner [:user/firstname :user/lastname]}
                      {:transaction/_portfolio 
                       [:transaction/id
                        :transaction/action
                        :transaction/quantity
                        :transaction/price
                        :transaction/executed-at
                        {:transaction/asset [:asset/symbol :asset/name]}]}])
         :where
         [?portfolio :portfolio/name _]]
       (d/db conn)))

(defn create-user! 
  [conn {:keys [firstname lastname email]}] 
  (let [existing-user (find-user-id-by-email conn email)]
    (if existing-user
      existing-user
      (let [user-id (UUID/randomUUID)]
        @(d/transact
          conn 
          [{:db/id (d/tempid :db.part/user)
            :user/id user-id
            :user/firstname firstname
            :user/lastname lastname
            :user/email email}])
        (find-user-id-by-email conn email)))))

(defn update-user-email! [conn user-id new-email]
  (let [existing-user (find-user-id-by-email conn new-email)]
    (if existing-user
      (throw (ex-info "Email already exists." {:email new-email}))
      @(d/transact
        conn 
        [{:db/id user-id
          :user/email new-email}]))))
