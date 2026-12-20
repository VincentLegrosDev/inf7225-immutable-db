(ns portfolio-datomic.init-bd
  (:require [datomic.api :as d]
            [portfolio-datomic.bd.schema.portfolio :as schema]
            [portfolio-datomic.queries :as q]
            [portfolio-datomic.bd.graph-connection :as graph] 
            [portfolio-datomic.bd.portfolio-connection :as portfolio]
            [portfolio-datomic.bd.seed.graph.main :as seed]))


(defn -main
  [& _]
  (d/create-database graph/db-uri)
  (d/create-database portfolio/db-uri)
  (let [conn (d/connect  portfolio/db-uri)]
    (schema/install-schema! conn)
    (println "Schéma Datomic installé avec succès."))
    (system/exit 0))



