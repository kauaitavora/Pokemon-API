(ns pokemon-api.infrastructure.http.app
  (:require
   [reitit.ring :as ring]
   [reitit.openapi :as openapi]
   [reitit.swagger-ui :as swagger-ui]
   [reitit.coercion.malli :as malli]
   [reitit.ring.coercion :as coercion]
   [reitit.ring.middleware.muuntaja :as muuntaja]
   [reitit.ring.middleware.parameters :as parameters]
   [pokemon-api.infrastructure.http.middleware.error :as error]
   [pokemon-api.infrastructure.http.middleware.security-headers :as security]
   [pokemon-api.infrastructure.http.middleware.cors :as cors]
   [pokemon-api.infrastructure.http.middleware.rate-limit :as rate-limit]
   [muuntaja.core :as m]))

(defn make-app [routes]
  (security/wrap-security-headers
   (cors/wrap-cors
    (rate-limit/wrap-rate-limit
     (ring/ring-handler
      (ring/router
       (conj routes
             ["/api/openapi.json"
              {:get
               {:no-doc true
                :openapi {:info {:title "PokéManager API"
                                 :version "1.0.0"}
                          :components {:securitySchemes
                                       {:bearerAuth {:type "http" :scheme "bearer"
                                                     :bearerFormat "JWT"}}}}
                :handler (openapi/create-openapi-handler)}}])

       {:data
        {:coercion malli/coercion
         :muuntaja m/instance
         :middleware
         [parameters/parameters-middleware
          muuntaja/format-negotiate-middleware
          muuntaja/format-response-middleware
          error/error-middleware
          muuntaja/format-request-middleware
          coercion/coerce-request-middleware
          coercion/coerce-response-middleware]}})

      (ring/routes
       (swagger-ui/create-swagger-ui-handler
        {:path "/api/docs"
         :url "/api/openapi.json"})
       (ring/create-default-handler)))))))
