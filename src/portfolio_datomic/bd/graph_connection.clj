(ns portfolio-datomic.bd.graph-connection
  (:require [datomic.api :as d]))

(def db-uri "datomic:dev://localhost:4334/social")
(defn get-conn [] (d/connect db-uri))






