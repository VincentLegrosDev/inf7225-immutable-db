(ns portfolio-datomic.queries.rules)

(def topics
  '[[(sub-topics ?n ?parent)
     [?n :interet/parent ?parent]]
    [(sub-topics ?n ?parent)
     [?n :interet/parent ?m]
     (sub-topics ?m ?parent)]]
  )

(def friendships
  '[[(ami ?x ?y) 
     [?x :personne/ami ?y]]
    [(ami ?x ?y) 
     [?y :personne/ami ?x]]])

(def profile
  '[[(profile ?name ?ami-nom ?interet) 
     [?d :personne/nom ?name]
     [?d :personne/interet ?interet-id]
     [?interet-id :interet/nom ?interet]
     (ami ?id ?ami-id)
     [?ami-id :personne/nom ?ami-nom]]]) 


(def siblings
  '[[(sibling ?a ?b)
     [?a :interet/parent ?parent]
     [?b :interet/parent ?parent]
     [(not= ?siblings ?topic)]]])  

