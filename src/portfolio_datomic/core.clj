(ns portfolio-datomic.core
  (:require [datomic.api :as d]
            [portfolio-datomic.bd.schema :as schema]
            [portfolio-datomic.queries :as q]))

(def db-uri "datomic:dev://localhost:4334/portfolio-datomic")
(def conn (d/connect db-uri))

(print (q/fetch-users conn))
(print (q/find-portfolio-by-email conn "test.investor@example.com"))

(defn -main
  [& _]
  (d/create-database db-uri)
  (let [conn (d/connect db-uri)]
    (schema/install-schema! conn)
    (println "Schéma Datomic installé avec succès.")))



