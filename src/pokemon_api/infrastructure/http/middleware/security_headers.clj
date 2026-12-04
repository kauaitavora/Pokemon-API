(ns pokemon-api.infrastructure.http.middleware.security-headers
  (:require [ring.middleware.x-headers :as headers]
            [ring.util.response :as response]))

(defn wrap-security-headers [handler]
  (-> (fn [request]
        (response/header (handler request) "Referrer-Policy" "no-referrer"))
      (headers/wrap-content-type-options :nosniff)
      (headers/wrap-frame-options :sameorigin)))
