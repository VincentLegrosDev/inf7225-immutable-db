(ns portfolio-datomic.bd.schema.portfolio
  (:require [datomic.api :as d]
            [portfolio-datomic.bd.validation :as validation])) 

(def user-schema 
  [
   {:db/ident :user/id
    :db/valueType :db.type/uuid
    :db/cardinality :db.cardinality/one
    :db/unique :db.unique/identity}
   
   {:db/ident :user/firstname
    :db/valueType :db.type/string 
    :db/cardinality :db.cardinality/one}

   {:db/ident :user/lastname
    :db/valueType :db.type/string
    :db/cardinality :db.cardinality/one}
   
   {:db/ident :user/email
    :db/valueType :db.type/string
    :db/cardinality :db.cardinality/one}
  ])

(def portfolio-schema
  [
   {:db/ident :portfolio/id
    :db/valueType :db.type/uuid
    :db/cardinality :db.cardinality/one
    :db/unique :db.unique/identity} 
   
   {:db/ident :portfolio/owner
    :db/valueType :db.type/ref
    :db/cardinality :db.cardinality/one}
   
   {:db/ident :portfolio/name
    :db/valueType :db.type/string
    :db/cardinality :db.cardinality/one}
  ]
)

(def transaction-schema 
  [{:db/ident :transaction/id
    :db/valueType :db.type/uuid
    :db/cardinality :db.cardinality/one
    :db/unique :db.unique/identity}

   {:db/ident :transaction/portfolio
    :db/valueType :db.type/ref
    :db/cardinality :db.cardinality/one}

   {:db/ident :transaction/asset
    :db/valueType :db.type/ref
    :db/cardinality :db.cardinality/one}

   {:db/ident :transaction/action
    :db/valueType :db.type/keyword
    :db/cardinality :db.cardinality/one}

   {:db/ident :transaction/quantity
    :db/valueType :db.type/bigdec
    :db/cardinality :db.cardinality/one
    :db.attr/preds 'portfolio-datomic.bd.validation/positive-quantity? 
    :db/doc "Quantité acheté ou vendu d'une symbole lors d'une transaction"}

   {:db/ident :transaction/price
    :db/valueType :db.type/bigdec
    :db/cardinality :db.cardinality/one}

   {:db/ident :transaction/executed-at
    :db/valueType :db.type/instant
    :db/cardinality :db.cardinality/one}])

(def asset-schema
  [{:db/ident :asset/symbol
    :db/valueType :db.type/string
    :db/cardinality :db.cardinality/one
    :db/unique :db.unique/identity}
   
   {:db/ident :asset/name
    :db/valueType :db.type/string
    :db/cardinality :db.cardinality/one}
   
   {:db/ident :asset/currency
    :db/valueType :db.type/string
    :db/cardinality :db.cardinality/one}
   
   {:db/ident :asset/price
    :db/valueType :db.type/bigdec
    :db/cardinality :db.cardinality/one}

   {:db/ident :asset/price-date
    :db/valueType :db.type/instant
    :db/cardinality :db.cardinality/one}
   ])


(def schema (reduce into [] 
                    [user-schema 
                     portfolio-schema
                     asset-schema 
                     transaction-schema]))

(defn install-schema! [conn]
  @(d/transact conn schema))
