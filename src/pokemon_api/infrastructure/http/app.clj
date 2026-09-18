(ns pokemon-api.infrastructure.http.app
  (:require
   [reitit.ring :as ring]
   [reitit.openapi :as openapi]
   [reitit.swagger-ui :as swagger-ui]
   [reitit.coercion.malli :as malli]
   [jsonista.core :as json]
   [ring.middleware.params :refer [wrap-params]]
   [pokemon-api.infrastructure.http.routes.catalog-routes :as catalog]))

(defn make-app [handlers]
  (let [generate-docs (openapi/create-openapi-handler)]
    (ring/ring-handler
      (ring/router
        (conj
          (catalog/routes handlers)
          ["/api/openapi.json"
           {:get
            {:no-doc true
             :openapi {:info {:title "PokéManager API"
                              :version "1.0.0"}}
             :handler
             (fn [request]
               (let [response (generate-docs request)]
                 (-> response
                     (assoc-in [:headers "Content-Type"]
                               "application/json")
                     (update :body json/write-value-as-string))))}}])
        {:data {:coercion malli/coercion
                :middleware [wrap-params]}})

      (ring/routes
        (swagger-ui/create-swagger-ui-handler
          {:path "/api/docs"
           :url "/api/openapi.json"})
        (ring/create-default-handler)))))
