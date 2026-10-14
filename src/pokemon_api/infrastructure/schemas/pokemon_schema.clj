(def pokemon-type-schema
  [:enum
   "fire" "water" "electric" "grass" "ice" "poison" "flying"])

(def pokemon-input-schema
  [:map
   [:name [:string {:min 1}]]
   [:type [:vector {:min 1} pokemon-type-schema]]
   [:level [:int {:min 1 :max 100}]]
   [:trainerID {:optional true} :uuid]])
