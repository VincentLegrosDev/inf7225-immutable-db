(ns portfolio-datomic.exemple.retraction
  (:require [portfolio-datomic.bd.memory-connection :as memory-conn]
            [portfolio-datomic.queries :as q]
            [portfolio-datomic.bd.schema.portfolio :as schema]
            [portfolio-datomic.bd.setup-connection :as c]
            [clojure.pprint :as pprint]
            [datomic.api :as d]))


(defn print-user [db user-id] 
  (d/q '[:find  ?firstname ?lastname, ?email ?tx ?op
         :in $ ?id
         :where [?id :user/firstname ?firstname ?tx ?op]
         [?id :user/lastname ?lastname]
         [?id :user/email ?email]]
       db user-id))

(defn -main []
  (let [conn (c/setup-connection (memory-conn/uri-memory) schema/user-schema)
        user-id (q/create-user! 
                 conn {:firstname "firstname" :lastname "lastname" :email "e@example.com"})]
    @(d/transact conn [[:db.fn/retractEntity user-id]])

    (pprint/pprint (print-user (d/db conn) user-id))
    (pprint/pprint (print-user (d/history (d/db conn) )user-id))
    (d/shutdown true)
    (System/exit 0)))