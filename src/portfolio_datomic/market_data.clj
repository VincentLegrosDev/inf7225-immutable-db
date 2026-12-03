(ns portfolio-datomic.market-data
  (:require [cheshire.core :as json]
            [clj-http.client :as http]
            [clojure.pprint :as pprint]))


(def api-url "https://www.alphavantage.co/query")

(defn handle-response [response]
  (when-not (= 200 (:status response))
    (throw (ex-info "Erreur HTTP lors de l'appel API" {})))
  (let [body (json/parse-string (:body response) true)
        time-series (get body (keyword "Time Series (Daily)"))]
    (pprint/pprint  (str "time-series: " time-series))
    (if time-series
      time-series
      nil)))

(defn extract-last-time-series [symbol time-series ]
  (->> time-series
       (map (fn [[date values]]
              {:symbol symbol
               :date date
               :close (bigdec (get values (keyword "4. close")))}))
       (sort-by :date)
       last))

(defn call-api [symbole api-key] 
  (try (http/get api-url 
                 {:query-params 
                  {"function" "TIME_SERIES_DAILY" 
                   "symbol" symbole 
                   "apikey" api-key} 
                  :as :text 
                  :throw-exceptions true})
       (catch Exception e :error)))

(defn fetch-daily-close-prices [symbol]
  (let [api-key (System/getenv "ALPHAVANTAGE_API_KEY")]
    (when (or (nil? api-key) (empty? api-key))
      (throw (ex-info "ALPHAVANTAGE_API_KEY n'est pas définie" {})))
    (let [response (call-api symbol api-key)]
      (println response)
      (->> response
           handle-response
           (remove  nil?)
           (extract-last-time-series symbol)))))

(defn fetch-all-daily-close-price  [symbol-list]
  (mapv (fn [symbol] 
          (Thread/sleep 1200)
         (fetch-daily-close-prices symbol)) 
       symbol-list))



