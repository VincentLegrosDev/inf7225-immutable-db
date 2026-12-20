(ns portfolio-datomic.bd.seed.graph.main
  [:require [datomic.api :as d]
   [portfolio-datomic.bd.schema.graph :as schema]
   [portfolio-datomic.bd.seed.graph.personnes :as personnes]
   [portfolio-datomic.bd.seed.graph.interests :as interests]
   [portfolio-datomic.bd.memory-connection :as conn]])

(defn -main
  [& _]
  (d/create-database conn/uri-memory)
  (let [conn (d/connect conn/uri-memory)]
    (schema/install-schema! conn)
    (personnes/load-personne-data! conn personnes/personnes)
    (interests/load-interest-data! conn interests/graph)
    (personnes/load-friendship-data! conn personnes/friendships)
    (println "Seed du graphe terminé.")))