(ns pokemon-api.application.use-cases.login-trainer
  (:require [clojure.string :as str]
            [buddy.sign.jwt :as jwt]
            [pokemon-api.domain.providers.hash-provider :as hashing]
            [pokemon-api.domain.entities.trainer :as trainer]
            [pokemon-api.domain.repositories.pokemon-repository :as repo]))

(defn login-trainer [repository hash-provider secret data]
  (when-not (trainer/valid-credentials? data)
    (throw (ex-info "Invalid login data" {:type :trainer/invalid-data})))

  (let [trainer (repo/find-trainer-by-username repository (str/trim (:username data)))]
    (when-not (hashing/compareHash hash-provider (:password data) (:password-hash trainer))
      (throw (ex-info "Invalid username or password" {:type :auth/invalid-credentials})))

    (assoc (select-keys trainer [:id :username])
           :access_token (jwt/sign {:sub (str (:id trainer))
                                    :exp (+ (.getEpochSecond (java.time.Instant/now)) 900)}
                                   secret {:alg :hs256}))))
