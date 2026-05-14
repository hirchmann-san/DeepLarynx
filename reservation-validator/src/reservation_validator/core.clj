(ns reservation-validator.core
  (:gen-class)
  (:require [reservation-validator.handler :refer [app]]
            [ring.adapter.jetty :refer [run-jetty]]))

(def port 8081)

(defn -main [& args]
  (println (str "DeepLarynx reservation validator running on port " port))
  (run-jetty app {:port port
                  :join? true}))
