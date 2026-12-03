(ns pokemon-api.infrastructure.database.in-memory-pokemon-repository
  (:require
   [pokemon-api.domain.repositories.pokemon-repository :as repo]
   [pokemon-api.domain.entities.pokemon :as pokemon]))

(defn ensure-pokemon-exists! [pokemons id]
  (when-not (contains? pokemons id)
    (throw
      (ex-info "Pokemon does not exist"
        {:type :pokemon/does-not-exist
          :id id}))))

(defrecord InMemoryPokemonRepository [state]
  repo/PokemonRepository ;implement the protocol

  (list-all-pokemons [this type-filter]
    "list all pokemons (with optional filtering)"
    (let [pokemons (vec (vals @state))]
      (if (nil? type-filter)
        pokemons
        (filterv
          (fn [pokemon]
            (some #(= type-filter %) (:types pokemon)))
          pokemons))))

  (find-pokemon-by-id [this id]
    "find a pokemon by id"
    (get @state id))
  
  (create-pokemon [this pokemon-data]
    "create a new pokemon"
    (let [id (random-uuid)
          new-pokemon (pokemon/map->Pokemon
                       (assoc pokemon-data :id id))]
      (swap! state
        (fn [pokemons]
          (if (contains? pokemons id)
            (throw
              (ex-info "Pokemon ID already exists"
                       {:type :pokemon/already-exists
                        :id id}))
            (assoc pokemons id new-pokemon))))
      new-pokemon))

  (find-or-create-pokemon [_ pokemon-data]
    (let [candidate (pokemon/map->Pokemon (assoc pokemon-data :id (random-uuid)))
          pokemons (swap! state
                          (fn [pokemons]
                            (if (some #(= (:name pokemon-data) (:name %)) (vals pokemons))
                              pokemons
                              (assoc pokemons (:id candidate) candidate))))]
      (first (filter #(= (:name pokemon-data) (:name %)) (vals pokemons)))))

  (update-pokemon [this id pokemon]
    "update existing pokemon"
    (let [updated-pokemon (assoc pokemon :id id)]
      (swap! state
        (fn [pokemons]
          (ensure-pokemon-exists! pokemons id)
          (assoc pokemons id updated-pokemon)))
      updated-pokemon))

  (delete-pokemon [this id]
    "delete existing pokemon"
    (swap! state
      (fn [pokemons]
        (ensure-pokemon-exists! pokemons id)
        (dissoc pokemons id)))
    nil)
)
