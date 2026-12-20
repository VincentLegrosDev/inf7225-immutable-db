(ns portfolio-datomic.bd.seed.portfolio.main
  (:require [datomic.api :as d]
            [portfolio-datomic.bd.schema :as schema]
            [portfolio-datomic.seed.assets :as assets]
            [portfolio-datomic.seed.portfolios :as portfolio-seed]
            [portfolio-datomic.bd.portfolio-connection :as conn]))

(defn -main
  [& _]
  (d/create-database conn/db-uri)
  (let [conn (d/connect conn/db-uri)]
    (schema/install-schema! conn)
    (let [asset-ids (assets/seed-assets conn)
          portfolio-data (portfolio-seed/seed-portfolios! conn)]
      (println "Seed terminé.")
      (println "Actifs :" (count asset-ids))
      (println "Utilisateurs :" (count portfolio-data))
      (println "Portefeuilles :"
               (reduce + (map #(count (:portfolio-ids %))
                              portfolio-data))))))