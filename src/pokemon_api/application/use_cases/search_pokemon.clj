(ns pokemon-api.application.use-cases.search-pokemon
  (:require [clojure.string :as str]
            [pokemon-api.domain.gateways.pokeapi-gateway :as pokeapi]))

(defn search-pokemon [gateway pokemon-name]
  (when (or (not (string? pokemon-name)) (str/blank? pokemon-name))
    (throw (ex-info "Pokemon name is required" {:type :pokemon/invalid-data})))

  (pokeapi/find-pokemon-by-name gateway pokemon-name))
