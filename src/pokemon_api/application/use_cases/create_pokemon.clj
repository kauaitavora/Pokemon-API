(ns pokemon-api.application.use-cases.create-pokemon
  (:require
   [pokemon-api.domain.repositories.pokemon-repository :as repo]
   [pokemon-api.domain.entities.pokemon :as pokemon]))

(defn create-pokemon [repository pokemon]
  (when-not (pokemon/valid-pokemon-input? pokemon)
        (throw
      (ex-info "Invalid pokemon data"
               {:type :pokemon/invalid-data})))
  (repo/create-pokemon repository pokemon))
