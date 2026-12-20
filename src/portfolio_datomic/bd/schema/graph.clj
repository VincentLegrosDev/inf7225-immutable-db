(ns portfolio-datomic.bd.schema.graph
  (:require [datomic.api :as d]))

(def schema
  [{:db/ident :personne/id
    :db/valueType :db.type/uuid
    :db/cardinality :db.cardinality/one
    :db/unique :db.unique/identity
    :db/doc "Identifant unique d'une personne"}
;
   {:db/ident :personne/nom
    :db/valueType :db.type/string
    :db/cardinality :db.cardinality/one
    :db/doc "Nom d'une personne;"}
   
   {:db/ident :personne/email
    :db/valueType :db.type/string
    :db/cardinality :db.cardinality/one
    :db/unique :db.unique/identity}
   
   {:db/ident :personne/ami
    :db/valueType :db.type/ref
    :db/cardinality :db.cardinality/many
    :db/doc "Relation d'amitié"}

   {:db/ident :personne/interet
    :db/valueType :db.type/ref
    :db/cardinality :db.cardinality/many
    :db/doc "Intérêts d'une personne"}
  
   {:db/ident :interet/nom
    :db/valueType :db.type/string
    :db/cardinality :db.cardinality/one
    :db/unique     :db.unique/identity
    :db/doc "Nom d'une intéret"}
   
   {:db/ident :interet/parent
    :db/valueType :db.type/ref 
    :db/cardinality :db.cardinality/one
    :db/doc "Intérêts plus générale"}]
  )

(defn install-schema!
  [conn]
  (d/transact conn schema))