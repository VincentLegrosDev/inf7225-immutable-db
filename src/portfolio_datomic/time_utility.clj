(ns portfolio-datomic.time-utility
  (:import [java.time LocalDate ZoneId]
           [java.util Date])) 

(defn str-inst
  [date-str]
  (-> (LocalDate/parse date-str)
      (.atTime 23 59 59)
      (.atZone (ZoneId/systemDefault))
      .toInstant
      Date/from))
  



