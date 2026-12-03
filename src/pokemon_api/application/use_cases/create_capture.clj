(ns pokemon-api.application.use-cases.create-capture
  (:require [clojure.string :as str]
            [pokemon-api.domain.gateways.pokeapi-gateway :as pokeapi]
            [pokemon-api.domain.repositories.pokemon-repository :as repo]))

(defn create-capture [repository gateway trainer-id pokemon-name]
  (when (or (not (string? pokemon-name)) (str/blank? pokemon-name))
    (throw (ex-info "Pokemon name is required" {:type :pokemon/invalid-data})))
  
  (let [data (pokeapi/find-pokemon-by-name gateway pokemon-name)
        pokemon (repo/find-or-create-pokemon repository data)]
    (repo/create-capture repository trainer-id (:id pokemon))))
