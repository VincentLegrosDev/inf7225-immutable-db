(ns portfolio-datomic.queries.graph
  (:require [datomic.api :as d]
            [portfolio-datomic.queries.rules :as rules]))

(defn topics-parent
  [conn topic]
  (d/q '[:find ?parent
         :in $ % ?topic
         :where [?id :interet/nom ?topic]
                 (sub-topics ?id ?parent-id)
                 [?parent-id :interet/nom ?parent]]
       (d/db conn) rules/topics topic)) 

(defn topics-child
  [conn topic]
  (d/q '[:find ?child
         :in $ % ?topic
         :where [?parent-id :interet/nom ?topic]
                 (sub-topics ?child-id ?parent-id)
                 [?child-id :interet/nom ?child]] 
       (d/db conn) rules/topics topic)) 

(defn topics-siblings
  [conn topic]
  (d/q '[:find ?siblings
         :in $ ?topic
         :where [?id :interet/parent ?parent] 
         [?id :interet/nom ?topic] 
         [?id-parent :interet/parent ?parent]
         [?id-parent :interet/nom ?siblings]
         [(not= ?siblings ?topic)]]
       (d/db conn) topic))


(defn find-friends-without-rule [conn nom]
  (d/q '[:find ?ami-nom
         :in $ ?nom
         :where 
         [?id :personne/nom ?nom]
         (or [?id :personne/ami ?id2]
             [?id2 :personne/ami ?id])
         [?id2 :personne/nom ?ami-nom]]
       (d/db conn) 
       nom))

  
(defn find-friends [conn nom]
  (d/q '[:find ?ami-nom
         :in $ % ?nom
         :where [?id personne/nom ?nom]
         (ami ?id ?id2)
         [?id2 personne/nom ?ami-nom]] (d/db conn) rules/friendships nom)) 

