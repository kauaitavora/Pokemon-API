(ns pokemon-api.domain.entities.pokemon)

(defrecord Pokemon [id name types])

(def pokemon-types
  ["normal" "fire" "water" "electric" "grass" "ice"
   "fighting" "poison" "ground" "flying" "psychic" "bug"
   "rock" "ghost" "dragon" "dark" "steel" "fairy"])

(defn valid-pokemon-type? [pokemon-type]
  (boolean (some #{pokemon-type} pokemon-types)))

(defn valid-pokemon-input? [data]
  (and (map? data)
       (string? (:name data))
       (not (empty? (:name data)))
       (vector? (:types data))
       (not (empty? (:types data)))
       (every? valid-pokemon-type? (:types data))))

(defn valid-pokemon-filter? [type-filter]
  (or (nil? type-filter)
      (valid-pokemon-type? type-filter)))
