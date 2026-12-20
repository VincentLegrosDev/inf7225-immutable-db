(ns portfolio-datomic.exemple.excision
  (:require [clojure.pprint :as pprint]
            [datomic.api :as d]
            [portfolio-datomic.bd.portfolio-connection :as conn]
            [portfolio-datomic.queries :as q]))

(defn get-user [db user-id] 
  (d/q '[:find  ?firstname ?lastname, ?email ?tx ?op
         :in $ ?id
         :where [?id :user/firstname ?firstname ?tx ?op]
         [?id :user/lastname ?lastname]
         [?id :user/email ?email]]
       db user-id))

(defn -main []
  (let [user-id (q/create-user! 
                 conn/conn{:firstname "firstname" :lastname "lastname" :email "fl@email.com"})]
    
    @(d/transact conn/conn [{:db/excise user-id
                     :db.excise/attrs [:user/email :user/lastname]}]

    (pprint/pprint (get-user (d/db conn/conn) user-id))
    (pprint/pprint (get-user (d/history (d/db conn/conn)) user-id)))

    (d/shutdown true)
    (System/exit 0))
  )