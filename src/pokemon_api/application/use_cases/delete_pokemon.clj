(ns pokemon-api.application.use-cases.delete-pokemon
  (:require
   [pokemon-api.domain.repositories.pokemon-repository :as repo]))

(defn delete-pokemon [repository id]
  (repo/delete-pokemon repository id))
