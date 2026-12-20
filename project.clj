(defproject portfolio-datomic "0.1.0-SNAPSHOT"
  :description "Projet d'exploration de Datomic"
  :url "https://example.com/FIXME"
  :license {:name "EPL-2.0 OR GPL-2.0-or-later WITH Classpath-exception-2.0"
            :url "https://www.eclipse.org/legal/epl-2.0/"}
  :dependencies [[org.clojure/clojure "1.12.2"]
                 [com.datomic/peer "1.0.7705"]
                 [clj-http "3.13.0"]
                 [cheshire "5.13.0"]
                 [potemkin "0.4.9"] 
                 [org.slf4j/slf4j-nop "2.0.20"]
                 ]  
  :main ^:skip-aot portfolio-datomic.core
  :target-path "target/%s"
  :profiles {:uberjar {:aot :all
                       :jvm-opts ["-Dclojure.compiler.direct-linking=true"]}})
