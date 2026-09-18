(ns pokemon-api.application.use-cases.list-pokemons
  (:require
   [pokemon-api.domain.repositories.pokemon-repository :as repo]
   [pokemon-api.domain.entities.pokemon :as pokemon]))

(defn list-pokemon [repository type-filter]
  (when-not (pokemon/valid-pokemon-filter? type-filter)
        (throw
      (ex-info "Invalid pokemon filter"
               {:type :pokemon/invalid-filter})))
  (repo/list-all-pokemons repository type-filter))
