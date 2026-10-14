(ns pokemon-api.infrastructure.database.postgres.honeysql-pokemon-repository
  (:require
   [honey.sql :as sql]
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

(defn- require-existing [row id]
  (or row
    (throw 
      (ex-info "Pokemon does not exist" 
        {:type :pokemon/does-not-exist :id id}))))


(defrecord HoneySQLPokemonRepository [datasource]
  repo/PokemonRepository


  (list-all-pokemons [_ type-filter]
    (let [query
          (cond-> {:select [:id :name :types] :from [:pokemons]}
            (some? type-filter)
            (assoc :where [:= type-filter [:any :types]]))]
      (mapv row->pokemon (query-all datasource query))))

  (find-pokemon-by-id [_ id]
    (row->pokemon
      (query-one datasource
        {:select [:id :name :types]
         :from [:pokemons]
         :where [:= :id id]})))

  (create-pokemon [_ pokemon-data]
    (row->pokemon
      (query-one datasource
        {:insert-into :pokemons
         :values [{:name (:name pokemon-data) 
                   :types [:array (:types pokemon-data) :text]}]
         :returning [:id :name :types]})))

  (update-pokemon [_ id pokemon-data]
    (let [row
          (query-one datasource
            {:update :pokemons
             :set {:name (:name pokemon-data)
                   :types [:array (:types pokemon-data) :text]}
             :where [:= :id id]
             :returning [:id :name :types]})]
      (row->pokemon (require-existing row id))))

  (delete-pokemon [_ id]
    (let [row
          (query-one datasource
            {:delete-from :pokemons
             :where [:= :id id]
             :returning [:id]})]
      (require-existing row id)
      nil))

  (create-trainer [_ trainer-data]
    (query-one datasource
      {:insert-into :trainers
       :values [{:name (:name trainer-data)}]
       :returning [:*]})))
