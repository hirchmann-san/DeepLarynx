(ns reservation-validator.handler
  (:require [reservation-validator.routes :refer [app-routes]]
            [ring.middleware.json :refer [wrap-json-body wrap-json-response]]))

(def app
  (-> app-routes
      (wrap-json-body {:keywords? true})
      wrap-json-response))
