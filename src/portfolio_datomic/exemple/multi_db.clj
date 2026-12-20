(ns portfolio-datomic.exemple.multi-db
  (:require [datomic.api :as d]
            [portfolio-datomic.bd.memory-connection :as graph-conn]
            [portfolio-datomic.bd.portfolio-connection :as portfolio-conn]
            [portfolio-datomic.bd.schema.portfolio :as portfolio-schema]
            [portfolio-datomic.bd.schema.graph :as graph-schema]
            [portfolio-datomic.bd.seed.graph.interests :as interests]
            [portfolio-datomic.bd.seed.graph.personnes :as personnes]
            [portfolio-datomic.bd.setup-connection :as c]))

(defn -main []
  (let [conn1 (c/setup-connection (graph-conn/uri-memory) graph-schema/schema)
        conn2 (c/setup-connection portfolio-conn/db-uri portfolio-schema/schema)]

    (interests/load-interest-data! conn1 interests/graph)
    (personnes/load-personne-data! conn1 personnes/personnes)
    (personnes/load-friendship-data! conn1 personnes/friendships)

    (println 
     (d/q '[:find ?user-id . 
        :where [?user-id :personne/email "test.investor@example.com"]] 
      (d/db conn1)))
    
    (println 
     (d/q '[:find ?user-id . 
        :where [?user-id :user/email "test.investor@example.com"]] 
      (d/db conn2))) 

    (println 
     (d/q '[:find (pull $db2 ?user-id2 [:user/firstname :user/lastname :user/email])
                    (pull $db1 ?user-id [{:personne/ami [:personne/nom :personne/email]}])
                    (pull $db2 ?portfolio-id [:portfolio/name])
                    :keys personne-detail amis portfolios
                    :in $db1 $db2 ?user-email
                    :where [$db1 ?user-id :personne/email ?user-email]
                    [$db2 ?user-id2 :user/email ?user-email]
                   [$db2 ?portfolio-id :portfolio/owner ?user-id2]
                    ]
                  (d/db conn1)
                  (d/db conn2)
                  "test.investor@example.com"))

    (d/shutdown true)
    (System/exit 0)))



