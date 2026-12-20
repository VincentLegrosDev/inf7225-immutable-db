(ns portfolio-datomic.exemple.db-as-values
  (:require [portfolio-datomic.bd.memory-connection :as memory-conn]
            [portfolio-datomic.queries :as q]
            [portfolio-datomic.bd.schema.portfolio :as schema]
            [portfolio-datomic.bd.setup-connection :as c]
            [datomic.api :as d]))

(defn printEmail [user-id db] 
    (println (d/q '[:find ?email . 
                    :in $ ?user-id 
                    :where [?user-id :user/email ?email]]
                  db user-id)))

(defn -main []
  (let [conn (c/setup-connection (memory-conn/uri-memory) schema/user-schema)
        user-id (q/create-user!
                 conn
                 {:firstname "firstname",
                  :lastname "lastname"
                  :email "test@example.com"})
        db (d/db conn)]

    @(d/transact
      conn [{:db/id user-id :user/email "newemail@example.com"}])

    (printEmail user-id db)
    (printEmail user-id (d/db conn))

    (d/shutdown true)
    (System/exit 0)))
