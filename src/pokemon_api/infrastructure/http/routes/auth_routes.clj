(ns pokemon-api.infrastructure.http.routes.auth-routes
  (:require [pokemon-api.infrastructure.http.schemas.trainer-schema :as trainer]))

(defn routes [register-trainer login-trainer]
  [["/api/v1/auth/register"
    {:post
     {:parameters {:body trainer/registration-input-schema}
      :responses {201 {:body trainer/registration-response-schema}
                  400 {:body [:map [:error :string]]}
                  409 {:body [:map [:error :string]]}}
      :handler
      (fn [request]
        {:status 201
         :body (register-trainer (get-in request [:parameters :body]))})}}]

   ["/api/v1/auth/login"
    {:post
     {:parameters {:body trainer/login-input-schema}
      :responses {200 {:body trainer/login-response-schema}
                  400 {:body [:map [:error :string]]}
                  401 {:body [:map [:error :string]]}
                  429 {:body [:map [:error :string]]}}
      :handler
      (fn [request]
        {:status 200
         :body (login-trainer (get-in request [:parameters :body]))})}}]])
