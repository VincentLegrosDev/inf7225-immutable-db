(ns portfolio-datomic.core
  (:require [datomic.api :as d]
            [portfolio-datomic.bd.schema.portfolio :as schema]
            [portfolio-datomic.queries :as q]
            [portfolio-datomic.bd.graph-connection :as graph] 
            [portfolio-datomic.bd.portfolio-connection :as portfolio]
            [portfolio-datomic.bd.seed.graph.main :as seed]))


(def conn (d/connect portfolio/db-uri))
(print (q/fetch-users conn))
(print (q/find-portfolio-by-email conn "test.investor@example.com"))

(defn -main
  [& _]
  (d/create-database graph/db-uri)
  (d/create-database portfolio/db-uri)
  (let [conn (d/connect  portfolio/db-uri)]
    (schema/install-schema! conn)
   ; (seed/-main)
    (println "Schéma Datomic installé avec succès.")))



