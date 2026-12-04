(ns pokemon-api.infrastructure.database.in-memory-pokemon-repository
  (:require
   [pokemon-api.domain.repositories.pokemon-repository :as repo]
   [pokemon-api.domain.entities.pokemon :as pokemon]))

(defn ensure-pokemon-exists! [pokemons id]
  (when-not (contains? pokemons id)
    (throw
      (ex-info "Pokemon does not exist" {:type :pokemon/does-not-exist :id id}))))

(defrecord InMemoryPokemonRepository [state trainers captures]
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
              (ex-info "Pokemon ID already exists" {:type :pokemon/already-exists :id id}))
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

  (register-trainer [_ data]
    (when (some #(= (:username data) (:username %)) (vals @trainers))
      (throw (ex-info "Username is already registered" {:type :trainer/username-already-exists})))
    (let [trainer (assoc data :id (random-uuid))]
      (swap! trainers assoc (:id trainer) trainer)
      (select-keys trainer [:id :username])))

  (find-trainer-by-username [_ username]
    (first (filter #(= username (:username %)) (vals @trainers))))

  (delete-trainer [_ id]
    (swap! trainers dissoc id)
    nil)

  (create-capture [_ trainer-id pokemon-id]
    (let [capture {:id (random-uuid) :trainer-id trainer-id
                   :pokemon-id pokemon-id :team false}]
      (swap! captures assoc (:id capture) capture)
      {:id (:id capture)}))

  (find-capture-by-id [_ id] (get @captures id))

  (add-pokemon-to-team [_ id]
    (when-not (contains? @captures id)
      (throw (ex-info "Capture does not exist" {:type :capture/does-not-exist})))
    (swap! captures assoc-in [id :team] true)
    {:id id})

  (list-trainer-team [_ trainer-id]
    (->> (vals @captures)
         (filter #(and (= trainer-id (:trainer-id %)) (:team %)))
         (mapv #(get @state (:pokemon-id %)))))

  (delete-capture [_ trainer-id id]
    (when-not (= trainer-id (:trainer-id (get @captures id)))
      (throw (ex-info "capture does not exist" {:type :capture/does-not-exist})))
    (swap! captures dissoc id)
    {:id id})
)

(defn make-repository []
  (->InMemoryPokemonRepository (atom {}) (atom {}) (atom {})))
