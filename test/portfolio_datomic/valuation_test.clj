(ns portfolio-datomic.valuation-test
  (:require [clojure.test :refer [deftest is testing]] 
            [portfolio-datomic.valuation :as valuation]))


(defn transaction
  [action quantity price executed-at]
  {:action action
   :quantity (bigdec quantity)
   :price (bigdec price)
   :total-price (.multiply (bigdec quantity) (bigdec price))
   :executed-at (java.time.Instant/parse executed-at)})

(deftest reconstruct-position-test
  (testing "Two purchases"
    (let [transactions
          [(transaction :buy "10" "100" "2026-01-01T10:00:00Z")
           (transaction :buy "5" "120" "2026-01-02T10:00:00Z")]]
      
      (is (= {:quantity (bigdec "15")
              :total-cost (bigdec "1600")}
             (valuation/reconstruct-position transactions)))))
  (testing "Partial sale reduces quantity and remaining cost"
    (let [transactions
          [(transaction :buy "10" "100" "2026-01-01T10:00:00Z")
           (transaction :sell "4" "130" "2026-01-02T10:00:00Z")]]
      
      (is (= {:quantity (bigdec "6")
              :total-cost (bigdec "600")}
             (valuation/reconstruct-position transactions)))))
  
  (testing "Selling the entire position leaves zero quantity and cost"
    (let [transactions
          [(transaction :buy "10" "100" "2026-01-01T10:00:00Z")
           (transaction :sell "10" "130" "2026-01-02T10:00:00Z")]]
      
      (is (= {:quantity (bigdec "0")
              :total-cost (bigdec "0")}
             (valuation/reconstruct-position transactions)))))
  
  (testing "Selling more than the available quantity throws"
    (let [transactions
          [(transaction :buy "10" "100" "2026-01-01T10:00:00Z")
           (transaction :sell "11" "130" "2026-01-02T10:00:00Z")]]
      
      (is (thrown-with-msg?
           clojure.lang.ExceptionInfo
           #"Sale exceeds available position"
           (valuation/reconstruct-position transactions))))))

(deftest average-cost-test
  (testing "Average cost is total cost is divided by quantity"
    (is (= (bigdec "100")
           (valuation/average-cost
            {:quantity (bigdec "10")
             :total-cost (bigdec "1000")}))))

  (testing "Average cost of an empty position is zero"
    (is (= (bigdec "0")
           (valuation/average-cost
            {:quantity (bigdec "0")
             :total-cost (bigdec "0")})))))


(deftest value-positions-test
  (testing "Calculates market value and unrealzed gain"
    (let [transactions
          [{:symbol "AAPL"
            :action :buy
            :quantity (bigdec "10")
            :price (bigdec "100")
            :total-price (* (bigdec "10") (bigdec "100"))
            :executed-at (java.time.Instant/parse "2026-01-01T10:00:00Z")}]

          symbol-price-map {"AAPL" (bigdec "150")}

          positions (valuation/value-positions symbol-price-map (group-by :symbol transactions))]

      (is (= 1 (count positions)))
      (is (= "AAPL" (:symbol (first positions))))
      (is (= (bigdec "10") (:quantity (first positions))))
      (is (= (bigdec "1000") (:total-cost (first positions))))
      (is (= (bigdec "100") (:average-cost (first positions))))
      (is (= (bigdec "150") (:current-price (first positions))))
      (is (= (bigdec "1500") (:market-value (first positions))))
      (is (= (bigdec "500") (:unrealized-gain (first positions))))))
  
  (testing "Throws when a held asset has no current price"
    (let [transactions
            [{:symbol "AAPL"
              :action :buy
              :quantity (bigdec "10")
              :price (bigdec "100")
              :total-price (* (bigdec "10") (bigdec "100"))
              :executed-at
              (java.time.Instant/parse "2026-01-01T10:00:00Z")}]]

        (is (thrown-with-msg?
             clojure.lang.ExceptionInfo
             #"Current price not found"
             (valuation/value-positions
              {}
              (group-by :symbol transactions)))))))