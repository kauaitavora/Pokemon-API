(ns pokemon-api.application.use-cases.create-trainer
  (:require
   [pokemon-api.domain.entities.trainer :as trainer]
   [pokemon-api.domain.repositories.pokemon-repository :as repo]))

(defn create-trainer [repository data]
  (when-not (trainer/valid-trainer-input? data)
    (throw (ex-info "Invalid trainer data"
      {:type :trainer/invalid-data})))
  (repo/create-trainer repository data))
