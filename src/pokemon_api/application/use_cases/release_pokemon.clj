(ns pokemon-api.application.use-cases.release-pokemon
  (:require [pokemon-api.domain.repositories.pokemon-repository :as repo]))

(defn release-pokemon [repository trainer-id capture-id]
  (repo/delete-capture repository trainer-id capture-id))
