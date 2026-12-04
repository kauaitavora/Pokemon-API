(ns pokemon-api.infrastructure.http.middleware.error
  (:require [reitit.ring.middleware.exception :as exception]))

(def error-status
  {:pokemon/invalid-data 400
   :pokemon/invalid-filter 400
   :trainer/invalid-data 400
   :auth/invalid-credentials 401
   :auth/unauthorized 401
   :pokemon/does-not-exist 404
   :trainer/does-not-exist 404
   :capture/does-not-exist 404
   :pokemon/already-exists 409
   :trainer/username-already-exists 409
   :team/full 409
   :pokeapi/unavailable 502
   :pokeapi/invalid-response 502})

(defn handle-error [error _request]
  (if-let [status (get error-status (:type (ex-data error)))]
    (cond-> {:status status :body {:error (.getMessage error)}}
      (= status 401) (assoc :headers {"WWW-Authenticate" "Bearer"}))
    {:status 500 :body {:error "Internal server error"}}))

(defn invalid-request [_error _request]
  {:status 400 :body {:error "Invalid request data"}})

(def error-middleware
  (exception/create-exception-middleware
   (assoc exception/default-handlers
          ::exception/default handle-error
          :reitit.coercion/request-coercion invalid-request
          :muuntaja/decode invalid-request
          :reitit.coercion/response-coercion handle-error)))
