(ns portfolio-datomic.scenario
  (:require [portfolio-datomic.bd.memory-connection :as memory-conn]
            [clojure.test :refer [deftest is testing use-fixtures]]
            [portfolio-datomic.queries :as q]
            [portfolio-datomic.bd.schema.portfolio :as schema]
            [datomic.api :as d]
            [portfolio-datomic.bd.portfolio-connection :as portfolio]))


(def ^:dynamic *portfolio-conn* nil)

(defn with-portfolio-conn [fn]
  (let  [uri (memory-conn/uri-memory)]
    (d/create-database uri)
    (let [conn (d/connect uri)]
      @(d/transact conn schema/schema)
      (try
        (binding [*portfolio-conn* conn]
          (fn))
        (finally
          (d/delete-database uri))))))  

(use-fixtures :each with-portfolio-conn) 

(deftest change-email-test
  (testing "Change email of a user"
    (let [user-id (q/create-user! *portfolio-conn*  {:firstname "firstname" :lastname "lastname" :email "test@example.com"})
          dbConn (d/db *portfolio-conn*)]
      

      (println user-id)
      (println (d/q '[:find ?email .
                      :in $ ?user-id :where [?user-id :user/email ?email]]
                    dbConn user-id))  
      
      @(d/transact
        *portfolio-conn*
        [{:db/id user-id 
          :user/email "newemail@example.com"}])
      
      (println (d/q '[:find ?email . 
                      :in $ ?user-id
                      :where [?user-id :user/email ?email]]
                    dbConn user-id))
      
      (println (d/q '[:find ?email 
                      :in $ ?user-id             
                      :where [?user-id :user/email ?email _ false]]
                    (d/history (d/db *portfolio-conn*)) user-id))
      

      (is (= "newemail@example.com" (d/q '[:find ?email . :in $ ?user-id :where [?user-id :user/email ?email]] (d/db *portfolio-conn*) user-id)))))) 

