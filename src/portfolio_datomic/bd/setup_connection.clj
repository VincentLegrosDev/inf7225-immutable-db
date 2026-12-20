(ns portfolio-datomic.bd.setup-connection
  (:require [datomic.api :as d]))


(defn setup-connection [uri,schema]
  (d/create-database uri)
  (let [conn (d/connect uri)]
    @(d/transact conn schema)
    conn))