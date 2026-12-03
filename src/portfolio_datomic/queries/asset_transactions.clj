(ns portfolio-datomic.queries.asset-transactions
  (:require [datomic.api :as d]) 
  (:import [java.util UUID]))

(defn fetch-portfolio-cost
  [db portfolio-id]
  (d/q '[:find  (sum ?cost) .
         :with ?trxId
         :in $ ?portfolio-id
         :where [?trxId :transaction/action :buy]
         [?trxId :transaction/portfolio ?portfolio-id]
         [?trxId :transaction/price ?price]
         [?trxId :transaction/quantity ?quantity]
         [(* ?price ?quantity) ?cost]]
       db
       portfolio-id)) 

; Cette solution fonctionne uniquement avec le Peet API
(defn fetch-assets-by-performance
  [db portfolio-id comparateur]
  (d/q '[:find ?name ?symbole ?avg-paid-price ?price ?unit-lost
         :in $ ?portfolio-id ?comp
         :with ?asset-id
         ; requête interne calcule le coût moyenne d'une chacun des symboles
         :where [(datomic.api/q '[:find ?asset-id (sum ?buy-qty) (sum ?buy-cost)
                                  :with ?t
                                  :in $ ?portfolio-id
                                  :where
                                  [?t :transaction/portfolio ?portfolio-id]
                                  [?t :transaction/asset ?asset-id]
                                  [?t :transaction/action :buy]
                                  [?t :transaction/price ?price]
                                  [?t :transaction/quantity ?buy-qty]
                                  [(* ?buy-qty ?price) ?buy-cost]]
                                $ ?portfolio-id) [[?asset-id ?buy-qty ?buy-cost] ...]]
         [?asset-id :asset/name ?name]
         [?asset-id :asset/symbol ?symbole]
         [?asset-id :asset/price ?price]
         [(pos? ?buy-qty)]
         [(/ ?buy-cost ?buy-qty) ?avg-paid-price] 
         [(list ?avg-paid-price ?price) ?args]
         [(apply ?comp ?args)]
         [(- ?price ?avg-paid-price) ?unit-lost]]

       db portfolio-id comparateur))


(defn fetch-profitable-assets
  [db portfolio-id] (fetch-assets-by-performance db portfolio-id <))

(defn fetch-profitable-sold-assets
  [db portfolio-id]
  (d/q '[:find ?asset-id ?avg-buy-price ?avg-sell-price
         :in $ ?portfolio-id
         :where
         ;; Le "..." à la fin est indispensable pour déstructurer plusieurs lignes
         [(datomic.api/q '[:find ?asset-id (sum ?buy-qty) (sum ?buy-cost) (sum ?sell-qty) (sum ?sell-rev)
                           :with ?t
                           :in $ ?portfolio-id
                           :where
                           [?t :transaction/portfolio ?portfolio-id]
                           [?t :transaction/asset ?asset-id]
                           [?t :transaction/action ?action]
                           [?t :transaction/quantity ?qty]
                           [?t :transaction/price ?price]
                           (or
                            (and [(= ?action :buy)]
                                 [(identity ?qty) ?buy-qty]
                                 [(* ?qty ?price) ?buy-cost]
                                 [(ground 0M) ?sell-qty]
                                 [(ground 0M) ?sell-rev])
                            (and [(= ?action :sell)]
                                 [(ground 0M) ?buy-qty]
                                 [(ground 0M) ?buy-cost]
                                 [(identity ?qty) ?sell-qty]
                                 [(* ?qty ?price) ?sell-rev]))]
                         $ ?portfolio-id) [[?asset-id ?buy-qty ?buy-cost ?sell-qty ?sell-rev] ...]]

         [(pos? ?buy-qty)]
         [(pos? ?sell-qty)]

         [(double ?buy-cost) ?buy-cost-d]
         [(double ?buy-qty) ?buy-qty-d]
         [(/ ?buy-cost-d ?buy-qty-d) ?avg-buy-price]

         [(double ?sell-rev) ?sell-rev-d]
         [(double ?sell-qty) ?sell-qty-d]
         [(/ ?sell-rev-d ?sell-qty-d) ?avg-sell-price]

         [(> ?avg-sell-price ?avg-buy-price)]]
       db
       portfolio-id))



; The :with ?t clause is necessary because Datomic query results are sets, 
; which automatically eliminate duplicate tuples before applying aggregates like sum. 
; Without :with ?t, if two separate transactions happen to have the exact same dollar amount,
; Datomic drops the duplicate and undercounts your total. 

(defn fetch-portfolio-total-cost
  [db portfolio-id]
  (d/q '[:find  (sum ?total) .
         :with ?t
         :in $ ?portfolio-id
         :where
         [?t :transaction/portfolio ?portfolio-id]
         [?t :transaction/price ?price]
         [?t :transaction/quantity ?qty]
         [?t :transaction/action ?action] 
         [(* ?price ?qty) ?amount]
          (or
           (and [(= ?action :buy)] 
                [(identity ?amount) ?total])
           (and [(= ?action :sell)]
                [(- 0 ?amount) ?total]))]
       db
       portfolio-id)) 


; Every branch inside Datomic's or clause must reference the exact same set of logic variables. 
; or-join lets you explicitly declare only the variables that unify with the rest of the query 
; (?action, ?qty, ?price, ?buy-qty, ?buy-cost, ?sell-qty), relaxing the strict variable-matching check across branches:
(def portfolio-gains-query
  ;représentent le coût moyen global pondéré sur toute la période (parfait pour des statistiques rapides, des filtres gagnants/perdants ou des graphiques
 '[:find ?name ?current-price (sum ?buy-qty) (sum ?buy-cost) (sum ?sell-qty) (sum ?sell-rev)
         :with ?t
         :in $ ?portfolio-id
         :where 
         [?t :transaction/portfolio ?portfolio-id]
         [?t :transaction/asset ?asset-id]
         [?t :transaction/action ?action] 
         [?t :transaction/quantity ?qty]
         [?t :transaction/price ?price]
         [?asset-id :asset/price ?current-price]
         [?asset-id :asset/name ?name]
         (or
                  (and [(= ?action :buy)] 
                       [(identity ?qty) ?buy-qty] 
                       [(* ?qty ?price) ?buy-cost] 
                       [(ground 0M) ?sell-qty]
                       [(ground 0M) ?sell-rev])
                  (and [(= ?action :sell)] 
                       [(ground 0M) ?buy-qty] 
                       [(ground 0M) ?buy-cost]
                       [(identity ?qty) ?sell-qty]
                       [(* ?qty ?price) ?sell-rev]))])


(defn fetch-portfolio-gains
  [db portfolio-id]
  (d/q portfolio-gains-query db portfolio-id)) 

(defn fetch-portfolio-transactions-as-of
  [portfolio-id trxDB priceDB]
  (d/q '[:find ?symbol ?action ?quantity ?price ?total-price ?sell-price ?total-value ?executed-at
         :keys symbol action quantity price total-price sell-price total-value executed-at
         :in $trxDB $priceDB ?portfolio-id
         :where
         [$trxDB ?tx :transaction/portfolio ?portfolio-id]
         [$trxDB ?tx :transaction/asset ?asset]
         [$trxDB ?asset :asset/symbol ?symbol]
         [$trxDB ?tx :transaction/action ?action]
         [$trxDB ?tx :transaction/quantity ?quantity]
         [$trxDB ?tx :transaction/price ?price]
         [$trxDB ?tx :transaction/executed-at ?executed-at] 
         [$priceDB ?asset :asset/price ?sell-price]
         [(* ?quantity ?price ) ?total-price]
         [(* ?quantity ?sell-price) ?total-value]]
       trxDB priceDB portfolio-id))


(defn fetch-portfolio-transactions
  [conn portfolio-id]
  (d/q '[:find ?symbol ?action ?quantity ?price ?total-price ?executed-at 
         :keys symbol action quantity price total-price executed-at
         :in $ ?portfolio-id
         :where
         [?tx :transaction/portfolio ?portfolio-id]
         [?tx :transaction/asset ?asset]
         [?asset :asset/symbol ?symbol]
         [?tx :transaction/action ?action]
         [?tx :transaction/quantity ?quantity]
         [?tx :transaction/price ?price]
         [?tx :transaction/executed-at ?executed-at]
         [(* ?quantity ?price ) ?total-price]]
       (d/db conn)
       portfolio-id))

(defn find-position-quantity
  "Retourne la quantité nette détenue pour un actif dans un portefeuille."
  [conn portfolio-id asset-id]
  (let [result
        (d/q '[:find (sum ?signed-quantity) .
               :in $ ?portfolio-id ?asset-id
               :where
               [?tx :transaction/portfolio ?portfolio-id]
               [?tx :transaction/asset ?asset-id]
               [?tx :transaction/action ?action]
               [?tx :transaction/quantity ?quantity]
               (or
                 (and
                   [(= ?action :buy)]
                   [(identity ?quantity) ?signed-quantity])
                 (and
                   [(= ?action :sell)]
                   [(- 0M ?quantity) ?signed-quantity]))
               ]
             (d/db conn)
             portfolio-id
             asset-id)]
    (or result 0M)))


(defn valuation-pure-datalog
  ;Calcule un coût moyen global sur toute la vie de l'actif plutôt qu'un coût moyen mobile séquentiel.
  [db portfolio-id]
  (d/q '[:find ?symbol ?net-qty ?avg-cost ?sell-price ?market-value ?remaining-cost ?realized-sell
         :keys symbol quantity average-cost sell-price market-value total-cost realized-sell
         :in $ ?portfolio-id
         :where
         ;; 1. Agrégation globale par actif
         [(datomic.api/q '[:find ?symbol ?sell-price
                           (sum ?buy-qty) (sum ?buy-cost)
                           (sum ?sell-qty) (sum ?sell-rev)
                           :with ?t
                           :in $ ?portfolio-id
                           :where
                           [?t :transaction/portfolio ?portfolio-id]
                           [?t :transaction/asset ?asset]
                           [?asset :asset/symbol ?symbol]
                           [?asset :asset/price ?sell-price]
                           [?t :transaction/action ?action]
                           [?t :transaction/quantity ?qty]
                           [?t :transaction/price ?price]
                           (or
                            (and [(= ?action :buy)]
                                 [(identity ?qty) ?buy-qty]
                                 [(* ?qty ?price) ?buy-cost]
                                 [(ground 0M) ?sell-qty]
                                 [(ground 0M) ?sell-rev])
                            (and [(= ?action :sell)]
                                 [(ground 0M) ?buy-qty]
                                 [(ground 0M) ?buy-cost]
                                 [(identity ?qty) ?sell-qty]
                                 [(* ?qty ?price) ?sell-rev]))]
                         $ ?portfolio-id)
          [[?symbol ?sell-price ?buy-qty ?buy-cost ?sell-qty ?realized-sell] ...]]

         ;; 2. Calculs par actif en Datalog pur
         [(pos? ?buy-qty)]
         [(- ?buy-qty ?sell-qty) ?net-qty]
         [(double ?buy-cost) ?buy-cost-d]
         [(double ?buy-qty) ?buy-qty-d]
         [(/ ?buy-cost-d ?buy-qty-d) ?avg-cost]
         [(* ?net-qty ?sell-price) ?market-value]
         [(* ?net-qty ?avg-cost) ?remaining-cost]]
       db
       portfolio-id))


(defn fetch-positions-in-one-query
  ; solution la plus pur de calculé la valuation avec une moyenne mobile
  [db portfolio-id]
  (d/q '[:find ?position
         :in $ ?portfolio-id
         :where
         ;; 1. Récupère et groupe toutes les transactions par symbole via une sous-requête
         [(datomic.api/q '[:find ?symbol (list ?tx-map)
                           :in $ ?portfolio-id
                           :where
                           [?t :transaction/portfolio ?portfolio-id]
                           [?t :transaction/asset ?asset]
                           [?asset :asset/symbol ?symbol]
                           [?asset :asset/price ?sell-price]
                           [?t :transaction/action ?action]
                           [?t :transaction/quantity ?qty]
                           [?t :transaction/price ?price]
                           [?t :transaction/executed-at ?executed-at]
                           [(* ?qty ?price) ?total-price]
                           [(hash-map :action ?action
                                      :quantity ?qty
                                      :total-price ?total-price
                                      :sell-price ?sell-price
                                      :executed-at ?executed-at) ?tx-map]]
                         $ ?portfolio-id) [[?symbol ?tx-maps] ...]]
         ;; 2. Applique votre réduction triée et votre formatage par actif
         [(portfolio-datomic.valuation/reduce-transactions ?tx-maps) ?reduced]
         [(portfolio-datomic.valuation/process ?symbol ?reduced) ?position]]
       db
       portfolio-id))

(defn insert-transaction-data!
  [conn tempid portfolio-id asset-id action quantity price executed-at ]
        @(d/transact conn [{:db/id tempid
                   :transaction/id (UUID/randomUUID)
                   :transaction/portfolio portfolio-id
                   :transaction/asset asset-id
                   :transaction/action action
                   :transaction/quantity quantity
                   :transaction/price price
                   :transaction/executed-at executed-at}]))

       