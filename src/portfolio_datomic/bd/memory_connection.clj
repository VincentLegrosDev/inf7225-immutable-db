(ns portfolio-datomic.bd.memory-connection
  (:require [datomic.api :as d]))

(defn uri-memory [] (str "datomic:mem://portfolio-datomic-" (java.util.UUID/randomUUID)))
(defn get-conn [] (d/connect (uri-memory)))