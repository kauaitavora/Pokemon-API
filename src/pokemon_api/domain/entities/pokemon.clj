(ns pokemon-api.domain.entities.pokemon
  (:require [malli.core :as m]))

(defrecord Pokemon [id name types])

(def pokemon-type-schema
  [:enum
   "normal" "fire" "water" "electric" "grass" "ice"
   "fighting" "poison" "ground" "flying" "psychic" "bug"
   "rock" "ghost" "dragon" "dark" "steel" "fairy"])

(def pokemon-input-schema
  [:map
   [:name [:string {:min 1}]]
   [:types [:vector {:min 1} pokemon-type-schema]]])

(def pokemon-schema
  (conj pokemon-input-schema [:id :uuid]))

(def pokemon-filter-schema
  [:maybe pokemon-type-schema])

(defn valid-pokemon-input? [data]
  (m/validate pokemon-input-schema data))

(defn valid-pokemon? [data]
  (m/validate pokemon-schema data))

(defn valid-pokemon-filter? [type-filter]
  (m/validate pokemon-filter-schema type-filter))
