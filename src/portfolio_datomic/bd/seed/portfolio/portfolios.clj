(ns portfolio-datomic.bd.seed.portfolio.portfolios
  (:require [portfolio-datomic.queries.users :as users]
            [portfolio-datomic.queries.portfolios :as portfolios]))

(def seed-users
  [{:firstname "Alice"   :lastname "Martin"   :email "alice.martin@example.com"}
   {:firstname "Bob"     :lastname "Tremblay" :email "bob.tremblay@example.com"}
   {:firstname "Claire"  :lastname "Roy"      :email "claire.roy@example.com"}
   {:firstname "David"   :lastname "Gagnon"   :email "david.gagnon@example.com"}
   {:firstname "Emma"    :lastname "Bouchard" :email "emma.bouchard@example.com"}
   {:firstname "Felix"   :lastname "Lavoie"   :email "felix.lavoie@example.com"}
   {:firstname "Gabrielle" :lastname "Fortin" :email "gabrielle.fortin@example.com"}
   {:firstname "Hugo"    :lastname "Gauthier" :email "hugo.gauthier@example.com"}
   {:firstname "Isabelle" :lastname "Morin"   :email "isabelle.morin@example.com"}
   {:firstname "Julien"  :lastname "Pelletier" :email "julien.pelletier@example.com"}])

(defn seed-portfolios!
  "Crée les utilisateurs de démonstration et leurs portefeuilles.
   Retourne les IDs des utilisateurs et des portefeuilles."
  [conn]
  (mapv
   (fn [index user-data]
     (let [user-id (users/create-user! conn user-data)
           portfolio-names
           (if (even? index)
             ["Long terme" "Croissance" "Dividendes"]
             ["Long terme" "Croissance"])
           portfolio-ids
           (mapv #(portfolios/create-portfolio! conn user-id %)
                 portfolio-names)]
       {:user-id user-id
        :email (:email user-data)
        :portfolio-ids portfolio-ids}))
   (range)
   seed-users))