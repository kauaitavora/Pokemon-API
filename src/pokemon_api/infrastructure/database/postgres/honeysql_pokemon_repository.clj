(ns pokemon-api.infrastructure.database.postgres.honeysql-pokemon-repository
  (:require
   [honey.sql :as sql]
   [honey.sql.helpers :as h]
   [next.jdbc :as jdbc]
   [next.jdbc.result-set :as rs]
   [pokemon-api.domain.entities.pokemon :as pokemon]
   [pokemon-api.domain.repositories.pokemon-repository :as repo]))

(def jdbc-options
  {:builder-fn rs/as-unqualified-lower-maps})

(defn- row->pokemon [row]
  (when row
    (pokemon/map->Pokemon
     (update row :types
             (fn [types]
               (vec (.getArray ^java.sql.Array types)))))))

(defn- query-one [db query]
  (jdbc/execute-one! db (sql/format query) jdbc-options))

(defn- query-all [db query]
  (jdbc/execute! db (sql/format query) jdbc-options))

(defn- require-existing [row id entity]
  (or row
      (throw
       (ex-info (str (name entity) " does not exist")
                {:type (keyword (name entity) "does-not-exist")
                 :id id}))))

(defrecord HoneySQLPokemonRepository [datasource]
  repo/PokemonRepository

  (list-all-pokemons [_ type-filter]
    (let [query
          (cond-> (-> (h/select :id :name :types)
                      (h/from :pokemons))
            (some? type-filter)
            (h/where [:= type-filter [:any :types]]))]
      (mapv row->pokemon (query-all datasource query))))

  (find-pokemon-by-id [_ id]
    (row->pokemon
     (query-one datasource
                (-> (h/select :id :name :types)
                    (h/from :pokemons)
                    (h/where [:= :id id])))))

  (create-pokemon [_ pokemon-data]
    (row->pokemon
     (query-one datasource
                (-> (h/insert-into :pokemons)
                    (h/values [{:name (:name pokemon-data)
                                :types [:array (:types pokemon-data) :text]}])
                    (h/returning :id :name :types)))))

  (find-or-create-pokemon [_ pokemon-data]
    (row->pokemon
     (query-one datasource
                (-> (h/insert-into :pokemons)
                    (h/values [{:name (:name pokemon-data)
                                :types [:array (:types pokemon-data) :text]}])
                    (h/on-conflict :name)
                    (h/do-update-set :name)
                    (h/returning :id :name :types)))))

  (update-pokemon [_ id pokemon-data]
    (let [row
          (query-one datasource
                     (-> (h/update :pokemons)
                         (h/set {:name (:name pokemon-data)
                                 :types [:array (:types pokemon-data) :text]})
                         (h/where [:= :id id])
                         (h/returning :id :name :types)))]
      (row->pokemon (require-existing row id :pokemon))))

  (delete-pokemon [_ id]
    (let [row
          (query-one datasource
                     (-> (h/delete-from :pokemons)
                         (h/where [:= :id id])
                         (h/returning :id)))]
      (require-existing row id :pokemon)
      nil))

  (register-trainer [_ trainer-data]
    (or (query-one datasource
                   (-> (h/insert-into :trainers)
                       (h/values [{:name (:username trainer-data)
                                   :password-hash (:password-hash trainer-data)}])
                       (h/on-conflict :name)
                       (h/do-nothing)
                       (h/returning :id [:name :username])))
        (throw (ex-info "Username is already registered" {:type :trainer/username-already-exists}))))

  (find-trainer-by-username [_ username]
    (when-let [row (query-one datasource
                             (-> (h/select :id :name :password-hash)
                                 (h/from :trainers)
                                 (h/where [:= :name username])))]
      {:id (:id row)
       :username (:name row)
       :password-hash (:password_hash row)}))

  (delete-trainer [_ trainer-id]
    (let [row
          (query-one datasource
                     (-> (h/delete-from :trainers)
                         (h/where [:= :id trainer-id])
                         (h/returning :id)))]
      (require-existing row trainer-id :trainer)
      nil))

  (create-capture [_ trainer-id pokemon-id]
    (query-one datasource
               (-> (h/insert-into :captures)
                   (h/values [{:trainer-id trainer-id
                               :pokemon-id pokemon-id
                               :team false}])
                   (h/returning :id))))

  (delete-capture [_ trainer-id capture-id]
    (let [row
          (query-one datasource
                     (-> (h/delete-from :captures)
                         (h/where [:and [:= :id capture-id]
                                        [:= :trainer-id trainer-id]])
                         (h/returning :id)))]
      (require-existing row capture-id :capture)))

  (find-capture-by-id [_ capture-id]
    (when-let [row (query-one datasource
                             (-> (h/select :id :trainer-id :team)
                                 (h/from :captures)
                                 (h/where [:= :id capture-id])))]
      {:id (:id row) :trainer-id (:trainer_id row) :team (:team row)}))

  (add-pokemon-to-team [_ capture-id]
    (let [row (query-one datasource
                         (-> (h/update :captures)
                             (h/set {:team true})
                             (h/where [:= :id capture-id])
                             (h/returning :id)))]
      (require-existing row capture-id :capture)))

  (list-trainer-team [_ trainer-id]
    (let [query
          (-> (h/select :pokemons.id :pokemons.name :pokemons.types)
              (h/from :captures)
              (h/join :pokemons [:= :captures.pokemon-id :pokemons.id])
              (h/where [:and
                        [:= :captures.trainer-id trainer-id]
                        [:= :captures.team true]]))]
      (mapv row->pokemon (query-all datasource query)))))
