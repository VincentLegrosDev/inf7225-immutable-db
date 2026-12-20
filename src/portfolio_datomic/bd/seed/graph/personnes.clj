(ns portfolio-datomic.bd.seed.graph.personnes
  (:require [datomic.api :as d]))

(defn uuid-personne
  "UUID déterministe : le même index donne toujours le même identifiant."
  [i]
  (java.util.UUID/nameUUIDFromBytes (.getBytes (str "personne-" i) "UTF-8")))

(def personnes
  [{:id (uuid-personne 0) :nom "Vincent" :interets ["Sludge","Science-fiction", "Doom"] :email "test.investor@example.com"}
   {:id (uuid-personne 1) :nom "Marc" :interets ["Punk"]}
   {:id (uuid-personne 2) :nom "Camille" :interets []}
   {:id (uuid-personne 3) :nom "Damien" :interets []}
   {:id (uuid-personne 4) :nom "Jean" :interets []}
   {:id (uuid-personne 5) :nom "Camille" :interets []}
   {:id (uuid-personne 6) :nom "Caleb" :interets []}
   {:id (uuid-personne 7) :nom "Marc-andré" :interets []}
   {:id (uuid-personne 8) :nom "Nathan" :interets []}])

(def friendships-vincent
  [[(uuid-personne 0) (uuid-personne 2)]
   [(uuid-personne 0) (uuid-personne 6)]
   [(uuid-personne 0) (uuid-personne 7)]]) 

(def friendships-caleb
  [[(uuid-personne 6) (uuid-personne 8)]
   [(uuid-personne 6) (uuid-personne 0)]])

(def friendship-marc-andre
  [[(uuid-personne 7) (uuid-personne 2)]
   [(uuid-personne 7) (uuid-personne 3)]
   [(uuid-personne 7) (uuid-personne 4)]
   [(uuid-personne 7) (uuid-personne 5)]])

(def friendships
  (concat friendship-marc-andre friendships-caleb friendships-vincent))

(defn trx-personnes
  [personnes]
  (mapv (fn [{:keys [id nom interets email]}]
          (cond-> {:personne/id id
                   :personne/nom nom
                   :personne/interet (mapv (fn [i] [:interet/nom i]) interets)}
            email (assoc :personne/email email)))
        personnes))

(defn trx-friendship
  [friendships-data]
    (mapv (fn [[i j]] 
            {:personne/id i 
             :personne/ami [[:personne/id j]]})
          friendships-data))

(defn load-personne-data!
  [conn personnes]
  (->> personnes 
       trx-personnes 
       (d/transact conn)
       deref)) 

(defn load-friendship-data!
  [conn friendships]
  (->> friendships
       trx-friendship
       (d/transact conn)
       deref))
