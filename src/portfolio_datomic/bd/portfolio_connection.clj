(ns portfolio-datomic.bd.portfolio-connection
  (:require [datomic.api :as d]))


(def db-uri "datomic:dev://localhost:4334/portfolio-datomic")