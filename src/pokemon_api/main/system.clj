(ns pokemon-api.main.system
  (:require
   [pokemon-api.infrastructure.database.postgres.postgresql-connection :as connection]
   [pokemon-api.infrastructure.database.postgres.honeysql-pokemon-repository :as postgres]
   [pokemon-api.application.use-cases.list-pokemons :as listing]
   [pokemon-api.application.use-cases.create-pokemon :as creation]
   [pokemon-api.application.use-cases.find-pokemon :as finding]
   [pokemon-api.application.use-cases.update-pokemon :as updating]
   [pokemon-api.application.use-cases.delete-pokemon :as deleting]
   [pokemon-api.application.use-cases.create-trainer :as trainer-creation]
   [pokemon-api.application.use-cases.create-capture :as capture-creation]
   [pokemon-api.application.use-cases.add-pokemon-to-team :as team-addition]
   [pokemon-api.application.use-cases.list-trainer-team :as team-listing]
   [pokemon-api.infrastructure.http.routes.catalog-routes :as catalog-routes]
   [pokemon-api.infrastructure.providers.poke-api-gateway :as pokeapi]
   [pokemon-api.application.use-cases.register-trainer :as registration]
   [pokemon-api.infrastructure.security.password :as password]
   [pokemon-api.infrastructure.http.routes.auth-routes :as auth-routes]
   [pokemon-api.infrastructure.http.app :as http]))

(defn make-app []
  (let [datasource (connection/make-datasource)

        repository (postgres/->HoneySQLPokemonRepository datasource)
        
        gateway (pokeapi/->PokeApiGateway)

        routes (catalog-routes/routes
                (partial listing/list-pokemon repository)
                (partial creation/create-pokemon repository)
                (partial finding/find-pokemon repository)
                (partial updating/update-pokemon repository)
                (partial deleting/delete-pokemon repository)
                (partial trainer-creation/create-trainer repository)
                (partial capture-creation/create-capture repository gateway)
                (partial team-addition/add-pokemon-to-team repository)
                (partial team-listing/list-trainer-team repository))]
    
    (http/make-app
     (into routes
           (auth-routes/routes
            (partial registration/register-trainer repository password/hash-password))))))
