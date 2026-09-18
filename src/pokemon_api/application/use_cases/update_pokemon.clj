(ns pokemon-api.application.use-cases.update-pokemon
  (:require
   [pokemon-api.domain.repositories.pokemon-repository :as repo]
   [pokemon-api.domain.entities.pokemon :as pokemon]))

(defn update-pokemon [repository id pokemon]
  (when-not (pokemon/valid-pokemon-input? pokemon)
      (throw
        (ex-info "Invalid pokemon data"
         {:type :pokemon/invalid-data})))
  (repo/update-pokemon repository id pokemon))
