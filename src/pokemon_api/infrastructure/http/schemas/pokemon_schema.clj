(ns pokemon-api.infrastructure.http.schemas.pokemon-schema
  (:require
   [pokemon-api.domain.entities.pokemon :as pokemon]))

(def pokemon-type-schema
  (into [:enum] pokemon/pokemon-types))

(def create-pokemon-schema
  [:map
   [:name [:string {:min 1}]]
   [:types [:vector {:min 1} pokemon-type-schema]]])

(def update-pokemon-schema
  create-pokemon-schema)

(def pokemon-query-schema
  [:map
   [:type {:optional true} pokemon-type-schema]])

(def pokemon-path-schema
  [:map [:id :uuid]])

(def pokemon-response-schema
  (conj create-pokemon-schema [:id :uuid]))

(def pokemon-list-response-schema
  [:vector pokemon-response-schema])
