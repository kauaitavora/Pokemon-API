(ns pokemon-api.infrastructure.http.middleware.authentication
  (:require [buddy.sign.jwt :as jwt]))

(defn verify-token [secret token]
  (try
    (let [{:keys [sub exp]} (jwt/unsign token secret {:alg :hs256})
          trainer-id (parse-uuid sub)]

      (when-not (and trainer-id (integer? exp))
        (throw (ex-info "Invalid token" {})))
      {:trainer-id trainer-id})

    (catch Exception _
      (throw (ex-info "Invalid or expired access token" {:type :auth/unauthorized})))))

(defn wrap-authentication [handler secret]
  (fn [request]
    (let [authorization (get-in request [:headers "authorization"])
          token (when (string? authorization)
                  (second (re-matches #"(?i)Bearer ([^\s]+)" authorization)))]

      (when-not token
        (throw (ex-info "Bearer token is required" {:type :auth/unauthorized})))
      (handler (assoc request :identity (verify-token secret token))))))
