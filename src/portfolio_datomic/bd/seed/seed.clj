(ns portfolio-datomic.bd.seed.seed
  (:require [datomic.api :as d]
            [portfolio-datomic.core :as core]
            [portfolio-datomic.bd.schema :as schema]
            [portfolio-datomic.queries.assets :as assets]
            [portfolio-datomic.seed.portfolios :as portfolio-seed]))

(defn -main
  [& _]
  (d/create-database core/db-uri)
  (let [conn (d/connect core/db-uri)]
    (schema/install-schema! conn)
    (let [asset-ids (assets/seed-assets conn)
          portfolio-data (portfolio-seed/seed-portfolios! conn)]
      (println "Seed terminé.")
      (println "Actifs :" (count asset-ids))
      (println "Utilisateurs :" (count portfolio-data))
      (println "Portefeuilles :"
               (reduce + (map #(count (:portfolio-ids %))
                              portfolio-data))))))