(ns portfolio-datomic.format
  (:require [clojure.pprint :as pprint]))

(defn- fmt-money [n]
  (if n
    (format "$%,.2f" (double n))
    "$0.00"))

(defn- fmt-qty [n]
  (if n
    (format "%,.4f" (double n))
    "0"))

(defn print-portfolio-report
  "Formate et affiche le rapport complet du portefeuille à partir de la map valuation."
  [{:keys [positions total-cost total-market-value total-unrealized-gain]}]
  (let [total-realized-sell (reduce + 0M (map #(or (:realized-sell %) 0M) positions))
        rows (->> positions
                  (sort-by :symbol)
                  (map (fn [{:keys [symbol quantity average-cost sell-price
                                    total-cost market-value realized-sell]}]
                         (let [unrealized (- market-value total-cost)]
                           {"Symbole"       symbol
                            "Qté"           (fmt-qty quantity)
                            "Coût Moy."     (fmt-money average-cost)
                            "Prix Actuel"   (fmt-money sell-price)
                            "Coût Total"    (fmt-money total-cost)
                            "Valeur March." (fmt-money market-value)
                            "Gain Latent"   (fmt-money unrealized)
                            "Ventes Réal."  (fmt-money realized-sell)}))))]
    (println "\n=== DÉTAIL DES POSITIONS ===")
    (pprint/print-table ["Symbole" "Qté" "Coût Moy." "Prix Actuel"
                         "Coût Total" "Valeur March." "Gain Latent" "Ventes Réal."]
                        rows)
    (println "\n=== RÉSUMÉ DU PORTEFEUILLE ===")
    (println (format "Coût total investi   : %s" (fmt-money total-cost)))
    (println (format "Valeur marchande     : %s" (fmt-money total-market-value)))
    (println (format "Gain latent total    : %s" (fmt-money total-unrealized-gain)))
    (println (format "Ventes réalisées     : %s" (fmt-money total-realized-sell)))
    (println "==============================\n")))
