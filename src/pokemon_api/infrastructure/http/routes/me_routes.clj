(ns pokemon-api.infrastructure.http.routes.me-routes
  (:require [pokemon-api.infrastructure.http.middleware.authentication :as authentication]
            [pokemon-api.infrastructure.http.schemas.trainer-schema :as trainer]))

(defn routes [secret create-capture release-pokemon]
  [["/api/v1/me/team"

    {:conflicting true
     :middleware [[authentication/wrap-authentication secret]]
     :openapi {:security [{:bearerAuth []}]}}

    ["/catch"
     {:post
      {:parameters {:body trainer/capture-input-schema}
       :responses {201 {:body trainer/capture-response-schema}
                   400 {:body [:map [:error :string]]}
                   401 {:body [:map [:error :string]]}
                   404 {:body [:map [:error :string]]}
                   502 {:body [:map [:error :string]]}}
       :handler
       (fn [request]
         {:status 201
          :body (create-capture (get-in request [:identity :trainer-id])
                                (get-in request [:parameters :body :pokemon-name]))})}}]

    ["/:captureId"
     {:delete
      {:parameters {:path [:map [:captureId :uuid]]}
       :responses {204 {:body :nil}
                   401 {:body [:map [:error :string]]}
                   404 {:body [:map [:error :string]]}}
       :handler
       (fn [request]
         (release-pokemon (get-in request [:identity :trainer-id])
                          (get-in request [:parameters :path :captureId]))
         {:status 204})}}]]])
