(ns pokemon-api.infrastructure.http.app
  (:require
   [reitit.ring :as ring]
   [reitit.openapi :as openapi]
   [reitit.swagger-ui :as swagger-ui]
   [reitit.coercion.malli :as malli]
   [reitit.ring.coercion :as coercion]
   [reitit.ring.middleware.muuntaja :as muuntaja]
   [reitit.ring.middleware.parameters :as parameters]
   [reitit.ring.middleware.exception :as exception]
   [muuntaja.core :as m]))

(defn make-app [routes]
  (ring/ring-handler
   (ring/router
    (conj routes
          ["/api/openapi.json"
           {:get
            {:no-doc true
             :openapi {:info {:title "PokéManager API"
                              :version "1.0.0"}}
             :handler (openapi/create-openapi-handler)}}])

    {:data
     {:coercion malli/coercion
      :muuntaja m/instance
      :middleware
      [parameters/parameters-middleware
       muuntaja/format-middleware
       (exception/create-exception-middleware
        (assoc exception/default-handlers
               :reitit.coercion/request-coercion
               (fn [error request]
                 (if (= "/api/v1/auth/register" (:uri request))
                   {:status 400 :body {:error "Invalid registration data"}}
                   ((get exception/default-handlers :reitit.coercion/request-coercion)
                    error request)))
               :reitit.coercion/response-coercion
               (fn [_ _]
                 {:status 500 :body {:error "Internal server error"}})))
       coercion/coerce-request-middleware
       coercion/coerce-response-middleware]}})

   (ring/routes
    (swagger-ui/create-swagger-ui-handler
     {:path "/api/docs"
      :url "/api/openapi.json"})
    (ring/create-default-handler))))
