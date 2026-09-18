(ns pokemon-api.main.system
  (:require
   [pokemon-api.infrastructure.database.in-memory-pokemon-repository
    :as memory]
   [pokemon-api.application.use-cases.list-pokemons :as listing]
   [pokemon-api.application.use-cases.create-pokemon :as creation]
   [pokemon-api.application.use-cases.find-pokemon :as finding]
   [pokemon-api.application.use-cases.update-pokemon :as updating]
   [pokemon-api.application.use-cases.delete-pokemon :as deleting]
   [pokemon-api.infrastructure.http.handlers.catalog-handlers
    :as catalog-handlers]
   [pokemon-api.infrastructure.http.app :as http]))

(defn make-app []
  (let [repository
        ;; init repo
        (memory/->InMemoryPokemonRepository (atom {}))
        
        ;; use-cases - begin
        list-fn
        (fn [type-filter]
          (listing/list-pokemon repository type-filter))

        create-fn
        (fn [pokemon-data]
          (creation/create-pokemon repository pokemon-data))

        find-fn
        (fn [id]
          (finding/find-pokemon repository id))

        update-fn
        (fn [id pokemon]
          (updating/update-pokemon repository id pokemon))

        delete-fn
        (fn [id]
          (deleting/delete-pokemon repository id))
        ;; use-cases - end
        
        ;; init handler
        handlers
        (catalog-handlers/make-handlers list-fn create-fn find-fn update-fn delete-fn)]

    (http/make-app handlers)))
