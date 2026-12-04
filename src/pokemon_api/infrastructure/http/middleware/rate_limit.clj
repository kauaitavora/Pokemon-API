(ns pokemon-api.infrastructure.http.middleware.rate-limit
  (:require [io.staticweb.rate-limit.middleware :as rate-limit]
            [io.staticweb.rate-limit.storage :as storage]))

(defn wrap-rate-limit [handler]
  (let [limited-handler
        (rate-limit/wrap-rate-limit handler
          {:storage (storage/local-storage)
           :limit (rate-limit/ip-rate-limit :login 10 (java.time.Duration/ofMinutes 1))})]
    (fn [request]
      (if (and (= :post (:request-method request))
               (= "/api/v1/auth/login" (:uri request)))
        (limited-handler request)
        (handler request)))))
