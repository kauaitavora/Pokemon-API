(ns pokemon-api.application.use-cases.list-trainer-team
  (:require [pokemon-api.domain.repositories.pokemon-repository :as repo]))

(defn list-trainer-team [repository trainer-id]
  (repo/list-trainer-team repository trainer-id))
