(defproject reservation-validator "0.1.0-SNAPSHOT"
  :description "DeepLarynx reservation validation microservice"
  :dependencies [[org.clojure/clojure "1.11.1"]
                 [ring/ring-core "1.12.2"]
                 [ring/ring-jetty-adapter "1.12.2"]
                 [ring/ring-json "0.5.1"]
                 [compojure "1.7.1"]]
  :main ^:skip-aot reservation-validator.core
  :target-path "target/%s"
  :profiles {:uberjar {:aot :all}})
