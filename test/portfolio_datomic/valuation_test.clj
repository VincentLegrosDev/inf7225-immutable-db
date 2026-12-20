(ns portfolio-datomic.valuation-test
  (:require [clojure.test :refer [deftest is testing]] 
            [portfolio-datomic.valuation :as valuation]))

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
          [
           {:symbol "AAPL"
            :action :buy
            :quantity (bigdec "10")
            :price (bigdec "100")
            :total-price (* (bigdec "10") (bigdec "100"))
            :sell-price (bigdec "150")
            :total-value (* (bigdec "10") (bigdec "150"))
            :executed-at (java.time.Instant/parse "2026-01-01T10:00:00Z")}
           {:symbol "AAPL"
            :action :buy
            :quantity (bigdec "8")
            :price (bigdec "100")
            :total-price (* (bigdec "8") (bigdec "100"))
            :sell-price (bigdec "150")
            :total-value (* (bigdec "8") (bigdec "150"))
            :executed-at (java.time.Instant/parse "2026-03-01T10:00:00Z")}]

          positions (valuation/calculate-assets-valuations (group-by :symbol transactions))]
      
      (println positions)

      (is (= 1 (count positions)))
      (is (= "AAPL" (:symbol (first positions))))
      (is (= (bigdec "18") (:quantity (first positions))))
      (is (= (bigdec "1800") (:total-cost (first positions))))
      (is (= (bigdec "100") (:average-cost (first positions))))
      (is (= (bigdec "150") (:sell-price (first positions))))
      (is (= (bigdec "2700") (:market-value (first positions)))))))