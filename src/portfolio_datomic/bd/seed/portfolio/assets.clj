(ns portfolio-datomic.bd.seed.portfolio.assets 
  (:require
    [portfolio-datomic.queries.assets :refer [create-asset]]))

(defn seed-assets
  "Insère les 20 actifs initiaux et retourne leurs IDs."
  [conn]
  (mapv #(create-asset conn %)
        [{:symbol "AAPL"  :name "Apple Inc."                       :currency "USD"}
         {:symbol "MSFT"  :name "Microsoft Corporation"            :currency "USD"}
         {:symbol "NVDA"  :name "NVIDIA Corporation"                :currency "USD"}
         {:symbol "AMZN"  :name "Amazon.com Inc."                   :currency "USD"}
         {:symbol "GOOGL" :name "Alphabet Inc."                     :currency "USD"}
         {:symbol "META"  :name "Meta Platforms Inc."               :currency "USD"}
         {:symbol "TSLA"  :name "Tesla Inc."                        :currency "USD"}
         {:symbol "AMD"   :name "Advanced Micro Devices Inc."       :currency "USD"}
         {:symbol "ORCL"  :name "Oracle Corporation"                :currency "USD"}
         {:symbol "NFLX"  :name "Netflix Inc."                      :currency "USD"}
         {:symbol "INTC"  :name "Intel Corporation"                 :currency "USD"}
         {:symbol "IBM"   :name "International Business Machines"   :currency "USD"}
         {:symbol "CSCO"  :name "Cisco Systems Inc."                 :currency "USD"}
         {:symbol "CRM"   :name "Salesforce Inc."                   :currency "USD"}
         {:symbol "ADBE"  :name "Adobe Inc."                        :currency "USD"}
         {:symbol "QCOM"  :name "Qualcomm Inc."                     :currency "USD"}
         {:symbol "AVGO"  :name "Broadcom Inc."                     :currency "USD"}
         {:symbol "COST"  :name "Costco Wholesale Corporation"      :currency "USD"}
         {:symbol "JPM"   :name "JPMorgan Chase & Co."              :currency "USD"}
         {:symbol "V"     :name "Visa Inc."                         :currency "USD"}]))

(defn ensure-assets!
  "Garantit que les actifs initiaux existent dans Datomic."
  [conn]
  (seed-assets conn))