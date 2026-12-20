(ns portfolio-datomic.exemple.recursion
  (:require [portfolio-datomic.bd.memory-connection :as memory-conn]
            [portfolio-datomic.bd.schema.graph :as schema]
            [portfolio-datomic.bd.seed.graph.interests :as interests]
            [portfolio-datomic.bd.setup-connection :as c]
            [datomic.api :as d]))

(def regles-recursive
  '[[(sub-topics ?n ?parent)
     [?n :interet/parent ?parent]]
    [(sub-topics ?n ?parent)
     [?n :interet/parent ?m]
     (sub-topics ?m ?parent)]])

(def requete-recursive-enfant
  '[:find ?enfant
    :in $ % 
    :where [?parent-id :interet/nom "Musique"] 
    (sub-topics ?enfant-id ?parent-id) 
    [?enfant-id :interet/nom ?enfant]])

(def requete-recursive-parent
  '[:find ?parent
    :in $ %
    :where [?enfant-id :interet/nom "Apprentissage profond"]
    (sub-topics ?enfant-id ?parent-id)
    [?parent-id :interet/nom ?parent]])

(defn -main []
  (let [conn (c/setup-connection (memory-conn/uri-memory) schema/schema)]
    (interests/load-interest-data! conn interests/graph)
    (let [music-enfant  (d/q requete-recursive-enfant (d/db conn) regles-recursive)
          ia-parent (d/q requete-recursive-parent (d/db conn) regles-recursive)]
      (println music-enfant)
      (println ia-parent)))
  (d/shutdown true)
  (System/exit 0))

