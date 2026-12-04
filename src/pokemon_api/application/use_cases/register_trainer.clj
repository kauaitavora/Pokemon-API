(ns pokemon-api.application.use-cases.register-trainer
  (:require [clojure.string :as str]
            [pokemon-api.domain.providers.hash-provider :as hashing]
            [pokemon-api.domain.entities.trainer :as trainer]
            [pokemon-api.domain.repositories.pokemon-repository :as repo]))

(defn register-trainer [repository hash-provider data]
  (when-not (trainer/valid-credentials? data)
    (throw (ex-info "Invalid registration data" {:type :trainer/invalid-data})))

  (let [registered (repo/register-trainer
                    repository
                    {:username (str/trim (:username data))
                     :password-hash (hashing/generateHash hash-provider (:password data))})]
    (select-keys registered [:id :username])))
