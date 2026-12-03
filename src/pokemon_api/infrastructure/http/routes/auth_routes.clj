(ns pokemon-api.infrastructure.http.routes.auth-routes
  (:require [pokemon-api.infrastructure.schemas.trainer-schema :as trainer]))

(defn routes [register-trainer]
  [["/api/v1/auth/register"
    {:post
     {:parameters {:body trainer/registration-input-schema}
      :responses {201 {:body trainer/registration-response-schema}
                  400 {:body [:map [:error :string]]}
                  409 {:body [:map [:error :string]]}}
      :handler
      (fn [request]
        (try
          {:status 201
           :body (register-trainer (get-in request [:parameters :body]))}
          (catch clojure.lang.ExceptionInfo error
            (case (:type (ex-data error))
              :trainer/invalid-data {:status 400 :body {:error "Invalid registration data"}}
              :trainer/email-already-exists {:status 409 :body {:error "Email is already registered"}}
              (throw error)))))}}]])
