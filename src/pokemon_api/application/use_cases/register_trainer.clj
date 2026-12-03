(ns pokemon-api.application.use-cases.register-trainer
  (:require [clojure.string :as str]
            [pokemon-api.domain.entities.trainer :as trainer]
            [pokemon-api.domain.repositories.pokemon-repository :as repo]))

(defn register-trainer [repository hash-password data]
  (when-not (trainer/valid-registration-input? data)
    (throw (ex-info "Invalid registration data" {:type :trainer/invalid-data})))
  (let [registered (repo/register-trainer
                    repository
                    {:name (str/trim (:name data))
                     :email (str/lower-case (str/trim (:email data)))
                     :password-hash (hash-password (:password data))})]
    (select-keys registered [:id :name :email])))
