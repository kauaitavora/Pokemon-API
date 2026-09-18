(ns pokemon-api.application.use-cases.find-pokemon
  (:require
   [pokemon-api.domain.repositories.pokemon-repository :as repo]))

(defn find-pokemon [repository id]
  (repo/find-pokemon-by-id repository id))
